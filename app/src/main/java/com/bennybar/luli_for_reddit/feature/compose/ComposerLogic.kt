package com.bennybar.luli_for_reddit.feature.compose

import com.bennybar.luli_for_reddit.core.AppJson
import com.bennybar.luli_for_reddit.core.get
import com.bennybar.luli_for_reddit.core.int
import com.bennybar.luli_for_reddit.core.net.RedditApiException
import com.bennybar.luli_for_reddit.core.str
import com.bennybar.luli_for_reddit.core.tr
import com.bennybar.luli_for_reddit.data.PostRules
import com.bennybar.luli_for_reddit.data.RedditFormException
import kotlinx.serialization.json.JsonElement

/**
 * The New post screen's post types. Images is one type, as in the official app: one
 * picture goes up as an image post, two or more as a gallery.
 */
enum class PostType {
    TEXT, LINK, IMAGES, VIDEO;

    val label: String
        get() = when (this) {
            TEXT -> tr("Text", "文本")
            LINK -> tr("Link", "链接")
            IMAGES -> tr("Images", "图片")
            VIDEO -> tr("Video", "视频")
        }
}

/**
 * A saved post draft's type: "type" since Image and Gallery became one; older drafts
 * kept the five tabs' position in "kind" (Text, Link, Image, Gallery, Video).
 */
fun draftPostType(json: JsonElement?): PostType {
    json["type"].str()?.let { t -> PostType.entries.firstOrNull { it.name.equals(t, ignoreCase = true) }?.let { return it } }
    return when (json["kind"].int()) {
        1 -> PostType.LINK
        2, 3 -> PostType.IMAGES
        4 -> PostType.VIDEO
        else -> PostType.TEXT
    }
}

/** A community name as typed: without "r/" and spaces. */
fun bareSubreddit(name: String): String = name.trim().removePrefix("/").removePrefix("r/").removePrefix("R/").trim()

/** The drafts key before drafts were per community, and still the one for a post with no community yet. */
const val POST_DRAFT_KEY = "compose_post"

/**
 * Each community has its own post draft, so a half-written post never moves to another
 * community: a post with no community yet is kept under [POST_DRAFT_KEY].
 */
fun postDraftKey(subreddit: String): String =
    bareSubreddit(subreddit).lowercase().let { if (it.isEmpty()) POST_DRAFT_KEY else "${POST_DRAFT_KEY}_$it" }

/**
 * The draft New post opens with, as its key and saved JSON: [opened]'s own draft. A
 * draft saved before drafts were per community comes along only when it's for the same
 * community (or when no community was given). Null: start empty.
 */
fun draftToRestore(opened: String?, read: (String) -> String?): Pair<String, String>? {
    val name = bareSubreddit(opened.orEmpty())
    if (name.isNotEmpty()) read(postDraftKey(name))?.let { return postDraftKey(name) to it }
    val legacy = read(POST_DRAFT_KEY) ?: return null
    if (name.isEmpty()) return POST_DRAFT_KEY to legacy
    val legacySub = runCatching { AppJson.parseToJsonElement(legacy)["sr"].str() }.getOrNull()
    return if (bareSubreddit(legacySub.orEmpty()).equals(name, ignoreCase = true)) POST_DRAFT_KEY to legacy else null
}

/** Where a problem is, so the screen can point at it. */
enum class PostField { SUBREDDIT, TITLE, BODY, URL, MEDIA, FLAIR, TYPE }

data class PostProblem(val field: PostField, val message: String)

/** What's being posted, for checking against a community's rules. */
data class PostDraftCheck(
    val type: PostType,
    val title: String,
    val body: String,
    val url: String,
    val images: Int,
    val hasVideo: Boolean,
    val hasFlair: Boolean,
)

private fun quoted(list: List<String>) = list.joinToString(", ") { "\"$it\"" }

/** The text a rule applies to holds one of [words] (case aside). */
private fun containsAny(text: String, words: List<String>) = words.any { text.contains(it, ignoreCase = true) }

/**
 * What stands between this post and [rules] (null: rules not known), as you'd fix it,
 * first things first. Reddit's own limits (title and body length) are checked here too.
 * Empty: nothing found (Reddit may still refuse it; its answer shows then).
 */
fun postProblems(p: PostDraftCheck, rules: PostRules?): List<PostProblem> {
    val out = mutableListOf<PostProblem>()
    val r = rules ?: PostRules()
    val title = p.title.trim()
    val body = p.body.trim()
    val allowed = when (p.type) {
        PostType.TEXT -> r.text
        PostType.LINK -> r.link
        PostType.IMAGES -> r.images || r.galleries
        PostType.VIDEO -> r.videos
    }
    if (!allowed) out += PostProblem(
        PostField.TYPE,
        tr("This community doesn't take ${p.type.label.lowercase()} posts.", "此社区不支持${p.type.label}帖子。"),
    )
    val titleLength = redditLength(title)
    when {
        title.isEmpty() -> out += PostProblem(PostField.TITLE, tr("Add a title.", "请添加标题。"))
        titleLength > minOf(TITLE_LIMIT, r.titleMax ?: TITLE_LIMIT) -> {
            val max = minOf(TITLE_LIMIT, r.titleMax ?: TITLE_LIMIT)
            out += PostProblem(PostField.TITLE, tr("The title is too long: the most it can be here is $max characters.", "标题过长：此处最多允许 $max 个字符。"))
        }
        r.titleMin != null && titleLength < r.titleMin ->
            out += PostProblem(PostField.TITLE, tr("The title is too short: this community wants at least ${r.titleMin} characters.", "标题过短：此社区要求至少 ${r.titleMin} 个字符。"))
    }
    if (title.isNotEmpty()) {
        r.titleBanned.firstOrNull { title.contains(it, ignoreCase = true) }?.let {
            out += PostProblem(PostField.TITLE, tr("This community doesn't allow \"$it\" in titles.", "此社区不允许在标题中包含“$it”。"))
        }
        if (r.titleRequired.isNotEmpty() && !containsAny(title, r.titleRequired)) {
            out += PostProblem(PostField.TITLE, tr("The title needs one of: ${quoted(r.titleRequired)}.", "标题必须包含以下内容之一：${quoted(r.titleRequired)}。"))
        }
    }
    val bodyLength = redditLength(body)
    if (bodyLength > POST_BODY_LIMIT) out += PostProblem(PostField.BODY, tr("The text is too long: the most Reddit takes is $POST_BODY_LIMIT characters.", "正文过长：Reddit 最多允许 $POST_BODY_LIMIT 个字符。"))
    when {
        r.bodyPolicy == "required" && body.isEmpty() -> out += PostProblem(PostField.BODY, tr("This community needs text in the post.", "此社区要求帖子包含正文。"))
        r.bodyPolicy == "notAllowed" && body.isNotEmpty() -> out += PostProblem(PostField.BODY, tr("This community doesn't allow text with this post. Remove it.", "此社区不允许此帖子包含正文，请删除正文。"))
        body.isNotEmpty() && r.bodyMin != null && bodyLength < r.bodyMin ->
            out += PostProblem(PostField.BODY, tr("The text is too short: this community wants at least ${r.bodyMin} characters.", "正文过短：此社区要求至少 ${r.bodyMin} 个字符。"))
        r.bodyMax != null && bodyLength > r.bodyMax ->
            out += PostProblem(PostField.BODY, tr("The text is too long: the most this community takes is ${r.bodyMax} characters.", "正文过长：此社区最多允许 ${r.bodyMax} 个字符。"))
    }
    if (body.isNotEmpty()) {
        r.bodyBanned.firstOrNull { body.contains(it, ignoreCase = true) }?.let {
            out += PostProblem(PostField.BODY, tr("This community doesn't allow \"$it\" in posts.", "此社区不允许在帖子中包含“$it”。"))
        }
        if (r.bodyRequired.isNotEmpty() && !containsAny(body, r.bodyRequired)) {
            out += PostProblem(PostField.BODY, tr("The text needs one of: ${quoted(r.bodyRequired)}.", "正文必须包含以下内容之一：${quoted(r.bodyRequired)}。"))
        }
    }
    when (p.type) {
        PostType.LINK -> {
            val url = p.url.trim()
            if (url.isEmpty()) {
                out += PostProblem(PostField.URL, tr("Add the link.", "请添加链接。"))
            } else {
                val host = linkHost(url)
                if (host == null) {
                    out += PostProblem(PostField.URL, tr("That link doesn't look right: it should start with https://", "链接格式不正确：应以 https:// 开头"))
                } else {
                    if (r.domainsAllowed.isNotEmpty() && r.domainsAllowed.none { onDomain(host, it) }) {
                        out += PostProblem(PostField.URL, tr("This community only takes links to ${r.domainsAllowed.joinToString(", ")}.", "此社区仅允许指向以下域名的链接：${r.domainsAllowed.joinToString(", ")}。"))
                    }
                    r.domainsBanned.firstOrNull { onDomain(host, it) }?.let {
                        out += PostProblem(PostField.URL, tr("This community doesn't take links to $it.", "此社区不允许指向 $it 的链接。"))
                    }
                }
            }
        }
        PostType.IMAGES -> when {
            p.images == 0 -> out += PostProblem(PostField.MEDIA, tr("Add a picture.", "请添加图片。"))
            p.images == 1 && !r.images && r.galleries -> out += PostProblem(PostField.MEDIA, tr("This community takes pictures as galleries only: add another one.", "此社区仅支持以图集形式发布图片：请再添加一张。"))
            p.images > 1 && !r.galleries && r.images -> out += PostProblem(PostField.MEDIA, tr("This community takes one picture per post, not galleries.", "此社区每篇帖子仅支持一张图片，不支持图集。"))
            p.images > 1 && r.galleryMin != null && p.images < r.galleryMin -> out += PostProblem(PostField.MEDIA, tr("Galleries here need at least ${r.galleryMin} pictures.", "此社区的图集至少需要 ${r.galleryMin} 张图片。"))
            p.images > minOf(20, r.galleryMax ?: 20) -> {
                val max = minOf(20, r.galleryMax ?: 20)
                out += PostProblem(PostField.MEDIA, tr("A gallery can have at most $max pictures.", "图集最多只能包含 $max 张图片。"))
            }
        }
        PostType.VIDEO -> if (!p.hasVideo) out += PostProblem(PostField.MEDIA, tr("Add a video.", "请添加视频。"))
        PostType.TEXT -> {}
    }
    if (r.flairRequired && !p.hasFlair) out += PostProblem(PostField.FLAIR, tr("This community needs a flair on posts: pick one.", "此社区要求帖子必须选择标签。"))
    return out
}

/** A link's host (lowercase, without "www."), or null when it isn't an http(s) link. */
internal fun linkHost(url: String): String? {
    val m = Regex("""^https?://([^/?#:\s]+)""", RegexOption.IGNORE_CASE).find(url.trim()) ?: return null
    return m.groupValues[1].lowercase().removePrefix("www.").takeIf { it.contains('.') }
}

private fun onDomain(host: String, domain: String): Boolean {
    val d = domain.removePrefix("www.")
    return host == d || host.endsWith(".$d")
}

/**
 * Reddit's answer to a post as something to do about it: a plain sentence, and the
 * field it's about when there is one. Unknown codes keep Reddit's own message.
 */
fun submitErrorText(e: Throwable): PostProblem? {
    if (e !is RedditFormException) return null
    val code = e.code.uppercase()
    val field = e.field?.lowercase()
    val msg = e.message.orEmpty()
    return when {
        code == "SUBMIT_VALIDATION_FLAIR_REQUIRED" || (code.contains("FLAIR") && code.contains("REQUIRED")) ->
            PostProblem(PostField.FLAIR, tr("This community needs a flair on posts: pick one.", "此社区要求帖子必须选择标签。"))
        code == "RATELIMIT" -> PostProblem(PostField.SUBREDDIT, rateLimitText(msg))
        // "That was a tricky one. Why don't you try that again.": Reddit asks a new or
        // low-karma account for a captcha, which only its own site and app can show.
        code == "BAD_CAPTCHA" -> PostProblem(
            PostField.TYPE,
            tr(
                "Reddit wants a captcha before this account can post, and only its own site and app can show one. It asks new and low-karma accounts: post from reddit.com or the Reddit app for now.",
                "Reddit 要求此账号在发帖前完成人机验证，但仅官方网页和客户端支持显示。新账号或低 karma 账号可能会遇到此限制，请暂通过 reddit.com 或 Reddit 官方应用发帖。",
            ),
        )
        code == "SUBREDDIT_NOEXIST" -> PostProblem(PostField.SUBREDDIT, tr("There's no community by that name.", "不存在该名称的社区。"))
        code.startsWith("SUBREDDIT_NOTALLOWED") ->
            PostProblem(PostField.SUBREDDIT, tr("You can't post in this community (it's restricted, or you're banned there).", "你无法在此社区发帖（该社区受限，或你已被封禁）。"))
        code == "SUBREDDIT_REQUIRED" -> PostProblem(PostField.SUBREDDIT, tr("Choose a community.", "请选择一个社区。"))
        code == "NO_SELFS" -> PostProblem(PostField.TYPE, tr("This community doesn't take text posts.", "此社区不支持文本帖子。"))
        code == "NO_LINKS" -> PostProblem(PostField.TYPE, tr("This community doesn't take link posts.", "此社区不支持链接帖子。"))
        code.contains("NO_IMAGES") || code == "IMAGES_NOT_ALLOWED" -> PostProblem(PostField.TYPE, tr("This community doesn't take pictures.", "此社区不支持图片帖子。"))
        code.contains("NO_VIDEOS") || code == "VIDEOS_NOT_ALLOWED" -> PostProblem(PostField.TYPE, tr("This community doesn't take videos.", "此社区不支持视频帖子。"))
        code.contains("GALLER") -> PostProblem(PostField.MEDIA, msg.ifBlank { tr("This community doesn't take galleries.", "此社区不支持图集帖子。") })
        code == "ALREADY_SUB" -> PostProblem(PostField.URL, tr("That link was already posted in this community.", "该链接已在此社区发布过。"))
        code == "BAD_URL" -> PostProblem(PostField.URL, tr("That link doesn't look right.", "链接格式不正确。"))
        code == "DOMAIN_BANNED" -> PostProblem(PostField.URL, tr("This community doesn't take links to that site.", "此社区不允许指向该网站的链接。"))
        code == "NO_TEXT" && field == "title" -> PostProblem(PostField.TITLE, tr("Add a title.", "请添加标题。"))
        code == "TOO_LONG" && field == "title" -> PostProblem(PostField.TITLE, tr("The title is too long.", "标题过长。"))
        code == "TOO_LONG" && field == "text" -> PostProblem(PostField.BODY, tr("The text is too long.", "正文过长。"))
        code.startsWith("SUBMIT_VALIDATION_TITLE") || field == "title" -> PostProblem(PostField.TITLE, tr("This community doesn't accept this title: $msg", "此社区不接受该标题：$msg"))
        code.startsWith("SUBMIT_VALIDATION_BODY") || field == "text" -> PostProblem(PostField.BODY, tr("This community doesn't accept this text: $msg", "此社区不接受该正文：$msg"))
        code.startsWith("SUBMIT_VALIDATION") -> PostProblem(PostField.TYPE, msg)
        else -> null
    }
}

/** Reddit's "take a break for 5 minutes" as how long to wait. */
internal fun rateLimitText(message: String): String {
    val m = Regex("""(\d+)\s+(minute|second|hour)s?""", RegexOption.IGNORE_CASE).find(message)
        ?: return tr("Reddit wants you to wait a little before posting again.", "Reddit 要求你稍后再发帖。")
    val n = m.groupValues[1].toInt()
    val unit = m.groupValues[2].lowercase()
    val zhUnit = when (unit) {
        "minute" -> "分钟"
        "second" -> "秒"
        "hour" -> "小时"
        else -> unit
    }
    return tr(
        "Reddit wants you to wait $n $unit${if (n == 1) "" else "s"} before posting again.",
        "Reddit 要求你等待 $n $zhUnit 后再发帖。",
    )
}

/** Any error for display: Reddit's form errors in plain words, others as before ([errorText]). */
fun postErrorText(e: Throwable): String =
    submitErrorText(e)?.message ?: if (e is RedditApiException) errorText(e) else (e.message ?: e.toString()).removePrefix("Exception: ")

/** [list] with the item at [from] moved to [to] (both clamped). */
fun <T> List<T>.moved(from: Int, to: Int): List<T> {
    if (from !in indices) return this
    val m = toMutableList()
    val item = m.removeAt(from)
    m.add(to.coerceIn(0, m.size), item)
    return m
}
