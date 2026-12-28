package com.bennybar.luli_for_reddit.feature.foryou

import com.bennybar.luli_for_reddit.core.tr
import com.bennybar.luli_for_reddit.model.Post
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.util.Locale
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

/** A post fetched for For You, and the request it came from. */
data class Candidate(
    val post: Post,
    val source: String, // best / rising / popular / favourite / interest / community / explore / home / carry
    /** Blend: where Reddit placed it in your Home batch, 0 = top … 1 = bottom. */
    val homePos: Double = 1.0,
)

/**
 * Interest at or above this counts a subreddit as one you engage with — for
 * both primary membership and the "Because you engage" label (they used to
 * disagree: 2 vs 4).
 */
const val K_ENGAGED_INTEREST = 2.0

/**
 * Everything the ranker knows about the user, snapshotted from the local
 * stores. Pure data, so ranking is deterministic and unit-testable.
 */
data class RankInputs(
    val favourites: Set<String> = emptySet(), // lowercase
    val subscribed: Set<String> = emptySet(), // lowercase
    val interest: Map<String, Double> = emptyMap(),
    val subStats: Map<String, Pair<Double, Double>> = emptyMap(), // sub → (seen, engaged)
    val explicit: ExplicitPrefs = ExplicitPrefs(),
    val keywordScore: ((String) -> Double)? = null, // idf-weighted, −6…8
    val topKeyword: ((String) -> String?)? = null,
    val muted: Set<String> = emptySet(),
    val openedAt: Map<String, Long> = emptyMap(), // post id → millis
    val impressions: ((String) -> Double)? = null, // faded count
    val previousTop: Set<String> = emptySet(), // the top 10 before this refresh
    val previousTitles: List<String> = emptyList(), // titles already on earlier pages
    val readTitles: List<String> = emptyList(), // titles of posts opened in the last 36h
    val discoveryAppetite: Double = 1.0, // discovery vs primary open rate
    val discoveryMix: Int = 0, // Settings → Familiar (-2) ↔ Discover (+2)
    val typeStats: Map<String, Pair<Double, Double>> = emptyMap(), // post type (postTypeKey) → (seen, engaged)
    val blendReddit: Int = 1, // Blend: Reddit ↔ Ilay — 0 mostly Ilay, 1 balanced, 2 mostly Reddit
    val now: Long = System.currentTimeMillis(), // millis
) {
    /** The same inputs once the subscription list has arrived. */
    fun withSubscriptions(favourites: Set<String>, subscribed: Set<String>) =
        copy(favourites = favourites, subscribed = subscribed)
}

class RankResult(
    val ranked: List<Post>,
    val leftovers: List<Candidate>, // carried into the next page's pool
    val meta: Map<String, ForYouMeta>,
)

// Identity semantics on purpose (pools and the dropped set compare by instance).
private class Scored(
    val c: Candidate,
    val score: Double,
    val discovery: Boolean,
    val reason: String,
    val why: List<String>,
    val story: Set<String>, // title keywords, for same-story detection
    val topical: Double, // keyword match, freshness-discounted: what a discovery slot picks by first
) {
    // Which story it is ([stories] index, -1 = none yet) and how many stories it has
    // been checked against: stories are only ever added, so each check carries on
    // from there instead of starting over for every slot.
    var storyK = -1
    var storyScan = 0
}

private class Story(val words: Set<String>, var count: Int, var lastPos: Int)

/**
 * "For You" ranking.
 *
 * score = additive · community · affinity · explicit · keywords · quality ·
 *         fatigue — every factor positive, so nothing can flip sign (a
 *         negative keyword sum used to turn the multipliers upside down:
 *         opened posts and favourites ranking *below* others).
 */
fun rankForYou(pool: List<Candidate>, i: RankInputs, pageSize: Int = 50): RankResult {
    // Global open rate, the baseline each subreddit's rate is compared with.
    var seenAll = 0.0
    var engAll = 0.0
    for (v in i.subStats.values) {
        seenAll += v.first
        engAll += v.second
    }
    val globalCtr = (engAll + 1) / (seenAll + 6)

    fun ageHours(p: Post): Double = max(((i.now - p.createdUtc) / 60_000L) / 60.0, 1.0)
    // A Reddit Home card whose date didn't parse has createdUtc 0: its age is
    // unknown, not 56 years. It gets neutral recency and velocity (0.5) and
    // stays out of the percentiles, instead of ranking as ancient and flat.
    val dated = pool.filter { it.post.createdUtc > 0 }

    // Per-subreddit velocity percentile, so small communities aren't drowned
    // out by raw point counts ("a top post *for this sub*" is what matters).
    val vels = HashMap<String, MutableList<Double>>()
    for (c in dated) vels.getOrPut(c.post.subreddit) { ArrayList() }.add(c.post.score / ageHours(c.post))
    vels.values.forEach { it.sort() }
    fun velPct(p: Post): Double {
        if (p.createdUtc <= 0) return 0.5
        val v = vels[p.subreddit]!!
        if (v.size == 1) return 0.5
        val x = p.score / ageHours(p)
        // Average rank among equals: ties (a sub's brand-new posts, all at
        // 1 point) used to share the lowest percentile, 0.
        var lo = 0
        while (lo < v.size && v[lo] < x) lo++
        var hi = lo
        while (hi < v.size && v[hi] == x) hi++
        val rank = (lo + maxOf(hi - 1, lo)) / 2.0
        val raw = rank / (v.size - 1)
        // A sub with few candidates says little about how good a post is for
        // it: pulled toward the middle (a single candidate is 0.5, was 0.7).
        val trust = (v.size - 1) / (v.size + 2.0)
        return 0.5 + (raw - 0.5) * trust
    }

    // How often you engage with each kind of post (image, video, text…) that
    // For You shows, against your overall rate: learns what you like to see.
    var typeSeen = 0.0
    var typeEng = 0.0
    for (v in i.typeStats.values) {
        typeSeen += v.first
        typeEng += v.second
    }
    val typeCtr = (typeEng + 1) / (typeSeen + 6)
    fun typeMult(p: Post): Double {
        val st = i.typeStats[postTypeKey(p)] ?: return 1.0
        if (st.first < 8) return 1.0
        val lift = ln(((st.second + 1) / (st.first + 6)) / typeCtr).coerceIn(-0.5, 0.5)
        return exp(0.6 * lift) // ×0.74 … ×1.35
    }

    // Discussion: comments per hour, as a percentile in this pool (a busy
    // thread and a silent one used to rank alike).
    val talk = dated.map { it.post.numComments / ageHours(it.post) }.sorted()
    fun talkPct(p: Post): Double {
        if (talk.size < 2 || p.createdUtc <= 0) return 0.5
        val x = p.numComments / ageHours(p)
        var lo = 0
        while (lo < talk.size && talk[lo] < x) lo++
        return lo.toDouble() / (talk.size - 1)
    }

    // Points per hour as a percentile across the whole pool: how big a post is
    // on Reddit right now, whatever its community (velPct is within one).
    val speed = dated.map { it.post.score / ageHours(it.post) }.sorted()
    fun speedPct(p: Post): Double {
        if (speed.size < 2 || p.createdUtc <= 0) return 0.5
        val x = p.score / ageHours(p)
        var lo = 0
        while (lo < speed.size && speed[lo] < x) lo++
        return lo.toDouble() / (speed.size - 1)
    }

    // Blend presets: how strong Reddit's pick counts, and how often a Home
    // post gets a guaranteed slot (0 = never; it then competes on score alone).
    val homeBoost = listOf(1.1, 1.25, 1.5)[i.blendReddit.coerceIn(0, 2)]
    val homeEvery = listOf(0, 5, 3)[i.blendReddit.coerceIn(0, 2)]

    // Stories you opened in the last 36h: another post about one is demoted
    // (×0.3), not dropped — a follow-up can still matter.
    val readStories = i.readTitles.map { titleKeywords(it).toSet() }.filter { it.size >= 3 }

    fun pct(f: Double): String {
        val digits = if (f >= 10) 0 else if (f >= 1) 1 else 2
        return "×" + String.format(Locale.ROOT, "%.${digits}f", f)
    }

    fun score(c: Candidate): Scored? {
        val p = c.post
        val sub = p.subreddit.lowercase()
        if (p.stickied || sub in i.muted) return null
        val opened = i.openedAt[p.id]
        // Opened more than 12h ago: done with it.
        if (opened != null && i.now - opened > 12 * 3600 * 1000L) return null

        val fav = sub in i.favourites
        val subd = sub in i.subscribed
        val explicitSub = i.explicit.subs[sub] ?: 0

        // Affinity: learned interest plus how often you actually open this
        // subreddit compared with everything else (rate, not count).
        var lift = 0.0
        val st = i.subStats[sub]
        if (st != null && st.first >= 3) {
            val ctr = (st.second + 1) / (st.first + 6)
            lift = ln(ctr / globalCtr).coerceIn(-1.5, 1.5)
        }
        val a = (i.interest[sub] ?: 0.0) + 4 * lift
        // Two-sided and non-saturating: "less" and downvotes now demote (they
        // were clamped away), heavy use keeps ordering instead of capping out.
        val wInterest = if (a >= 0) 1 + 0.6 * ln(1 + a / 3) else exp(a / 4)

        // Blend: a post from your Reddit Home is Reddit's own pick for you. That
        // boosts it (one bounded multiplier, set by Reddit ↔ Ilay, plus up to 30%
        // for being near the top of your Home: Reddit's order counts; it was 10%,
        // which barely moved anything) but doesn't make its community
        // familiar: Reddit's picks from communities you don't follow stay
        // discovery, under Familiar ↔ Discover. (It used to be primary with a
        // higher base too — ~4.6× plain discovery.)
        // Discovery's base grows with how fast the post is rising across the
        // pool (0.4 … 1.2): a flat 0.4 was 6–10× under what you follow, so only
        // the forced discovery slots ever showed anything new.
        // A community you engage with but don't follow starts above discovery,
        // growing with your engagement up to a subscription's 2.5: it counted as
        // primary yet kept a stranger's base, so it lost to everything you follow.
        val fromHome = c.source == "home"
        val primary = fav || subd || a >= K_ENGAGED_INTEREST || explicitSub > 0
        val discoveryBase = 0.4 + 0.8 * speedPct(p)
        val base = if (fav) 4.0 else if (subd || explicitSub > 0) 2.5
        else if (a >= K_ENGAGED_INTEREST) max(discoveryBase, minOf(2.5, 0.8 + 0.25 * a)) else discoveryBase
        val homeMult = if (fromHome) homeBoost * (1 + 0.3 * (1 - c.homePos.coerceIn(0.0, 1.0))) else 1.0
        val eSub = if (explicitSub > 0) 1.6 else if (explicitSub < 0) 0.3 else 1.0

        val kw = i.keywordScore?.invoke(p.title) ?: 0.0
        // Keywords lead discovery (×0.41 … ×3.3 there): in a community you don't
        // follow, the topic is what makes a post yours, not its points.
        val kwMult = exp((if (primary) 0.08 else 0.15) * kw) // ×0.62 … ×1.9
        val words = titleKeywords(p.title)
        val story = words.toSet()
        var likedTopic: String? = null
        var dislikedTopic: String? = null
        for (w in words) {
            val v = i.explicit.topics[w]
            if (v != null && v < 0) dislikedTopic = dislikedTopic ?: w
            if (v != null && v > 0) likedTopic = likedTopic ?: w
        }
        val eTopic = if (dislikedTopic != null) 0.3 else if (likedTopic != null) 1.6 else 1.0

        val vp = velPct(p)
        val age = ageHours(p)
        val recency = if (p.createdUtc > 0) 1 / (1 + age / 24) else 0.5
        val additive = max(1.0, vp * 30 + recency * 30 + 15)
        // A missing ratio (Home page cards, GraphQL without it) counts as a
        // typical post's: read as 0 it cost Blend's Home posts ×0.35.
        val quality = 0.5 + (p.upvoteRatio ?: 0.9)

        // Freshness: each faded impression (one per feed build it was seen in)
        // costs 45% — at 20% a post seen three times still led the feed; opened
        // posts mostly go; posts in the last top 10 (kept across launches) make
        // room on refresh.
        val shown = i.impressions?.invoke(p.id) ?: 0.0
        val fatigue = 0.55.pow(shown)
        val openedPen = if (opened != null) 0.15 else 1.0
        val churn = if (p.id in i.previousTop) 0.7 else 1.0
        // Same story as one you opened lately (the post itself is "opened" above).
        val alreadyRead = opened == null && story.size >= 3 && readStories.any { sameStory(it, story) }
        val readPen = if (alreadyRead) 0.3 else 1.0

        val tMult = typeMult(p)
        val tp = talkPct(p)
        val discussion = 0.92 + 0.16 * tp // ×0.92 … ×1.08

        val s = additive * base * wInterest * eSub * kwMult * eTopic * quality * fatigue * openedPen * churn * tMult * discussion * homeMult * readPen

        // Explanation from what actually moved the score.
        val topKw = i.topKeyword?.invoke(p.title)
        val drivers = buildList {
            if (likedTopic != null) add(ln(1.6) to tr("You asked for more about “$likedTopic”", "你希望多看关于“$likedTopic”的内容"))
            if (explicitSub > 0) add(ln(1.6) to tr("You asked for more from r/${p.subreddit}", "你希望多看 r/${p.subreddit} 的内容"))
            if (fav) add(ln(4 / 2.5) to tr("★ Favourite · r/${p.subreddit}", "★ 收藏 · r/${p.subreddit}"))
            if (a >= K_ENGAGED_INTEREST) add(ln(wInterest) to tr("From r/${p.subreddit}", "来自 r/${p.subreddit}"))
            if (topKw != null && kw > 0) add(ln(kwMult) to tr("Because you read about “$topKw”", "因为你看过关于“$topKw”的内容"))
        }.sortedByDescending { it.first }
        val reason = when {
            alreadyRead -> tr("You read about this already", "你已看过相关内容")
            drivers.isNotEmpty() && drivers.first().first > ln(1.15) -> drivers.first().second
            age < 6 && p.score > 1000 && vp > 0.8 -> tr("Trending on Reddit", "Reddit 热门趋势")
            // Blend: say it came from your Reddit Home (yours, or Reddit's pick).
            fromHome && subd -> tr("In your Reddit Home · r/${p.subreddit}", "来自你的 Reddit 主页 · r/${p.subreddit}")
            fromHome -> tr("Recommended by Reddit · r/${p.subreddit}", "Reddit 推荐 · r/${p.subreddit}")
            subd -> tr("Subscribed · r/${p.subreddit}", "已订阅 · r/${p.subreddit}")
            c.source == "community" -> tr("Discover · r/${p.subreddit}, near communities you visit", "发现 · r/${p.subreddit}，与你常看的社区相关")
            else -> tr("Discover · r/${p.subreddit}", "发现 · r/${p.subreddit}")
        }

        val why = buildList {
            add(
                when {
                    fav -> tr("r/${p.subreddit} is one of your favourites", "r/${p.subreddit} 是你收藏的社区")
                    subd -> tr("You're subscribed to r/${p.subreddit}", "你已订阅 r/${p.subreddit}")
                    a >= K_ENGAGED_INTEREST -> tr("Because you engage with r/${p.subreddit} (you don't follow it)", "因为你经常在 r/${p.subreddit} 互动（未订阅）")
                    fromHome -> tr("Reddit recommends r/${p.subreddit} to you (you don't follow it)", "Reddit 向你推荐了 r/${p.subreddit}（未订阅）")
                    else -> tr("Discovery: you don't follow r/${p.subreddit}", "发现：你未订阅 r/${p.subreddit}")
                },
            )
            if (fromHome) add(tr("In your Reddit Home${p.feedReason?.let { ": “$it”" } ?: ""} (${pct(homeMult)})", "来自你的 Reddit 主页${p.feedReason?.let { "：“$it”" } ?: ""}（${pct(homeMult)}）"))
            if (explicitSub != 0) {
                add(
                    if (explicitSub > 0) tr("You asked for more from r/${p.subreddit} (${pct(eSub)})", "你希望多看 r/${p.subreddit}（${pct(eSub)}）")
                    else tr("You asked for less from r/${p.subreddit} (${pct(eSub)})", "你希望少看 r/${p.subreddit}（${pct(eSub)}）"),
                )
            }
            if (kotlin.math.abs(wInterest - 1) > 0.05) add(tr("Your activity in r/${p.subreddit} (${pct(wInterest)})", "你在 r/${p.subreddit} 的活跃度（${pct(wInterest)}）"))
            if (likedTopic != null) add(tr("You asked for more about “$likedTopic” (×1.6)", "你希望多看关于“$likedTopic”的内容（×1.6）"))
            if (dislikedTopic != null) add(tr("You asked for less about “$dislikedTopic” (×0.3)", "你希望少看关于“$dislikedTopic”的内容（×0.3）"))
            if (kotlin.math.abs(kwMult - 1) > 0.05) {
                add(tr("Topics you read${if (topKw != null) ", like “$topKw”" else ""} (${pct(kwMult)})", "你常看的主题${if (topKw != null) "，例如“$topKw”" else ""}（${pct(kwMult)}）"))
            }
            if (vp > 0.8) add(tr("Doing well in r/${p.subreddit} right now", "当前在 r/${p.subreddit} 热度很高"))
            if (kotlin.math.abs(tMult - 1) > 0.05) {
                add(
                    if (tMult > 1) tr("You often open ${postTypeLabel(p)} posts (${pct(tMult)})", "你经常打开${postTypeLabel(p)}帖子（${pct(tMult)}）")
                    else tr("You rarely open ${postTypeLabel(p)} posts (${pct(tMult)})", "你很少打开${postTypeLabel(p)}帖子（${pct(tMult)}）"),
                )
            }
            if (tp > 0.85 && p.numComments >= 20) add(tr("Lively discussion: ${p.numComments} comments (${pct(discussion)})", "讨论热烈：${p.numComments} 条评论（${pct(discussion)}）"))
            if (shown >= 0.5) add(tr("Seen ${shown.roundToInt()}× before (${pct(fatigue)})", "之前已看过 ${shown.roundToInt()} 次（${pct(fatigue)}）"))
            if (opened != null) add(tr("You already opened it (×0.15)", "你已打开过（×0.15）"))
            if (alreadyRead) add(tr("You read about this already (×0.3)", "你已看过相关内容（×0.3）"))
            add(tr("Source: ${sourceLabel(c.source)}", "来源：${sourceLabel(c.source)}"))
        }

        val topical = max(0.0, kw) * fatigue * openedPen * eSub * eTopic * readPen
        return Scored(c, s, !primary, reason, why, story, topical)
    }

    val scored = pool.mapNotNull(::score).sortedByDescending { it.score }

    // Same link in several places (crossposts, the same article): keep the
    // best-scoring one.
    val byUrl = HashSet<String>()
    val unique = ArrayList<Scored>()
    for (s in scored) {
        val key = normalisedUrl(s.c.post)
        if (key == null || byUrl.add(key)) unique.add(s)
    }

    // Same story told in different subreddits: the second copy is allowed at
    // least 15 slots after the first, a third never. Stories from earlier
    // pages count.
    val stories = ArrayList<Story>()
    fun storyOf(words: Set<String>): Int? {
        if (words.size < 3) return null
        for (k in stories.indices) if (sameStory(stories[k].words, words)) return k
        return null
    }
    // The same answer as storyOf(s.story), remembered per candidate: comparing every
    // candidate with every story for each of the 50 slots made a later page (with
    // 100 earlier titles) ~4× slower to rank than the first.
    fun storyOf(s: Scored): Int? {
        if (s.story.size < 3) return null
        if (s.storyK >= 0) return s.storyK
        for (k in s.storyScan until stories.size) {
            if (sameStory(stories[k].words, s.story)) {
                s.storyK = k
                return k
            }
        }
        s.storyScan = stories.size
        return null
    }
    // Earlier pages, newest first: copies of one story count together (each
    // used to be its own story, so a third copy got through), and the newest
    // keeps its real distance (j + 1 slots before this page) for the spacing.
    for ((j, t) in i.previousTitles.withIndex()) {
        val w = titleKeywords(t).toSet()
        if (w.size < 3) continue
        val k = storyOf(w)
        if (k != null) stories[k].count += 1 else stories.add(Story(w, 1, -(j + 1)))
    }

    // Greedy placement: each slot takes the best remaining post after a
    // diversity discount (same subreddit in the last 8, same media type in
    // the last 4), alternating in discovery at an adaptive rate.
    val primaryPool = unique.filter { !it.discovery }.toMutableList()
    val discoveryPool = unique.filter { it.discovery }.toMutableList()
    // A discovery post every ~6 slots, adapted to how often you open them;
    // the Familiar ↔ Discover setting scales that (Familiar: ~1 in 15, a
    // floor so the feed never closes in on itself; Discover: ~1 in 3). The
    // middle keeps the adaptive 4–10 range.
    val mix = listOf(0.3, 0.6, 1.0, 1.4, 2.0)[i.discoveryMix.coerceIn(-2, 2) + 2]
    val every = if (i.discoveryMix == 0) (6 / i.discoveryAppetite.coerceIn(0.6, 1.5)).roundToInt().coerceIn(4, 10)
    else (6 / (i.discoveryAppetite.coerceIn(0.6, 1.5) * mix)).roundToInt().coerceIn(3, 15)
    val placed = ArrayList<Scored>()
    val dropped = HashSet<Scored>()

    // A discovery slot goes to the best keyword match first, then the best
    // score (velocity, freshness): a topical post in a niche community beats a
    // generic r/popular hit there.
    fun pick(from: List<Scored>, topicalFirst: Boolean = false): Scored? {
        var best: Scored? = null
        var bestT = -1.0
        var bestV = -1.0
        val recentSubs = placed.asReversed().take(8).map { it.c.post.subreddit }
        val recentTypes = placed.asReversed().take(4).map { it.c.post.type }
        for (s in from) {
            if (s in dropped) continue
            val k = storyOf(s)
            if (k != null && (stories[k].count >= 2 || placed.size - stories[k].lastPos < 15)) {
                if (stories[k].count >= 2) dropped.add(s)
                continue
            }
            val sameSub = recentSubs.count { it == s.c.post.subreddit }
            val sameType = recentTypes.count { it == s.c.post.type }
            val diversity = 0.6.pow(sameSub) * 0.85.pow(sameType)
            val v = s.score * diversity
            val t = if (topicalFirst) s.topical * diversity else 0.0
            if (t > bestT || (t == bestT && v > bestV)) {
                bestT = t
                bestV = v
                best = s
            }
        }
        return best
    }

    while (placed.size < pageSize) {
        val wantDiscovery = (placed.size + 1) % every == 0
        // Blend: every homeEvery-th slot goes to the best Reddit Home post —
        // one from a community you don't follow only if Familiar ↔ Discover
        // isn't at its most familiar.
        val wantHome = !wantDiscovery && homeEvery > 0 && (placed.size + 1) % homeEvery == 0
        val s = (if (wantHome) pick(primaryPool.filter { it.c.source == "home" } +
                if (i.discoveryMix > -2) discoveryPool.filter { it.c.source == "home" } else emptyList()) else null)
            ?: (if (wantDiscovery) pick(discoveryPool, topicalFirst = true) else null)
            ?: pick(primaryPool)
            ?: pick(discoveryPool)
            ?: break
        (if (s.discovery) discoveryPool else primaryPool).remove(s)
        val k = storyOf(s)
        if (k != null) {
            stories[k].count += 1
            stories[k].lastPos = placed.size
        } else if (s.story.size >= 3) {
            stories.add(Story(s.story, 1, placed.size))
        }
        placed.add(s)
    }

    // Unplaced posts aren't thrown away: the best carry over to the next page
    // (the per-subreddit cap used to discard them for good).
    val leftovers = (primaryPool + discoveryPool)
        .filter { it !in dropped }
        .sortedByDescending { it.score }
        .take(120)
        .map { it.c }

    val meta = LinkedHashMap<String, ForYouMeta>()
    val ranked = ArrayList<Post>(placed.size)
    for ((k, s) in placed.withIndex()) {
        ranked.add(s.c.post.copy(feedReason = s.reason))
        meta[s.c.post.id] = ForYouMeta(source = s.c.source, discovery = s.discovery, position = k, why = s.why)
    }
    return RankResult(ranked, leftovers, meta)
}

/** Same story: at least 3 shared title keywords, half of both titles' keywords (For You, Digest). */
internal fun sameStory(a: Set<String>, b: Set<String>): Boolean {
    val shared = a.intersect(b).size
    return shared >= 3 && shared.toDouble() / (a union b).size >= 0.5
}

private fun sourceLabel(source: String): String = when (source) {
    "best" -> tr("your subscriptions (Best)", "你的订阅（最佳）")
    "rising" -> tr("rising in your subscriptions", "你订阅的社区中热度上升")
    "popular" -> "r/popular"
    "favourite" -> tr("a favourite community", "收藏的社区")
    "interest" -> tr("a community you engage with", "你经常互动的社区")
    "community" -> tr("a community you've visited", "你访问过的社区")
    "explore" -> tr("today's top posts across Reddit", "今日全站热门帖子")
    "carry" -> tr("held over from the previous page", "上一页保留")
    "home" -> tr("your Reddit Home (Blend)", "你的 Reddit 主页（混合推荐）")
    else -> source
}

/**
 * A link post's URL without scheme, `www.`, tracking parameters or
 * fragment — to spot the same link posted in several places. Null for text
 * posts (their URL is their own permalink).
 */
internal fun normalisedUrl(p: Post): String? {
    if (p.isSelf || p.url.isEmpty()) return null
    val u = p.url.toHttpUrlOrNull() ?: return null
    if (u.host.isEmpty()) return null
    val host = u.host.lowercase().replaceFirst(Regex("^www\\."), "")
    val names = u.queryParameterNames.filter { !it.startsWith("utm_") }.sorted()
    val q = names.joinToString("&") { "$it=${u.queryParameterValues(it).lastOrNull()}" }
    return "$host${u.encodedPath}${if (q.isEmpty()) "" else "?$q"}"
}

/** The kind of post, for learning which kinds you open (galleries count as images, GIFs as videos). */
fun postTypeKey(p: Post): String = when (p.type) {
    com.bennybar.luli_for_reddit.model.PostType.IMAGE, com.bennybar.luli_for_reddit.model.PostType.GALLERY -> "image"
    com.bennybar.luli_for_reddit.model.PostType.VIDEO, com.bennybar.luli_for_reddit.model.PostType.GIF -> "video"
    com.bennybar.luli_for_reddit.model.PostType.LINK -> "link"
    com.bennybar.luli_for_reddit.model.PostType.SELF -> "text"
}

private fun postTypeLabel(p: Post) = when (postTypeKey(p)) {
    "image" -> tr("image", "图片")
    "video" -> tr("video", "视频")
    "link" -> tr("link", "链接")
    else -> tr("text", "文字")
}
