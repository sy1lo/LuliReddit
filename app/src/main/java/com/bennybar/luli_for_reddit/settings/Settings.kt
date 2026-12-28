package com.bennybar.luli_for_reddit.settings

import androidx.compose.material.icons.rounded.Translate
import com.bennybar.luli_for_reddit.ui.SearchIcon
import com.bennybar.luli_for_reddit.feature.post.SummaryPrompt
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.PostAdd
import androidx.compose.material.icons.outlined.Settings as SettingsIcon // not to shadow [Settings]
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.ViewDay
import androidx.compose.material.icons.rounded.TableRows
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarViewDay
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.bennybar.luli_for_reddit.core.tr
import com.bennybar.luli_for_reddit.data.PostSort
import com.bennybar.luli_for_reddit.data.TopTime

/** The app's typeface (Settings → App font). Persisted by [key] (`appFont`). */
enum class AppFont(val key: String, private val labelEn: String, private val labelZh: String, private val descEn: String, private val descZh: String) {
    ROBOTO("roboto", "Default", "默认", "Your phone's own font", "使用手机系统字体"), // was "Roboto" (#245); the key stays
    GOOGLE_SANS("googlesans", "Google Sans", "Google Sans", "The typeface of Google's own apps", "Google 应用使用的字体"),
    GOOGLE_SANS_FLEX("googlesansflex", "Google Sans Flex", "Google Sans Flex", "Material 3 Expressive's: rounded titles, plain text to read", "Material 3 Expressive 字体：圆润标题，清晰正文"),
    JAKARTA("jakarta", "Plus Jakarta Sans", "Plus Jakarta Sans", "Rounder, with Unbounded for headlines", "更圆润，标题使用 Unbounded");

    val label: String get() = tr(labelEn, labelZh)
    val description: String get() = tr(descEn, descZh)

    companion object {
        fun parse(key: String?, fallback: AppFont) = entries.firstOrNull { it.key == key } ?: fallback
    }
}

/** Order matters: persisted by index (`themeMode`), same as Flutter's ThemeMode. */
/** Feed autoplay: off, only on an unmetered network (Wi-Fi), or always. */
enum class AutoplayMode(private val labelEn: String, private val labelZh: String) {
    OFF("Off", "关闭"),
    WIFI("On Wi-Fi only", "仅 Wi-Fi"),
    ALWAYS("Always", "始终开启");

    val label: String get() = tr(labelEn, labelZh)
}

/**
 * The mode from its two prefs: the old switch (`autoplayMedia`) and, added
 * later, `autoplayWifiOnly`, so a stored on is Always and off is Off.
 */
fun autoplayMode(media: Boolean, wifiOnly: Boolean) = when {
    !media -> AutoplayMode.OFF
    wifiOnly -> AutoplayMode.WIFI
    else -> AutoplayMode.ALWAYS
}

/** Whether feed videos play now: on, and on Wi-Fi when that's asked for. */
fun autoplayAllowed(mode: AutoplayMode, unmetered: Boolean) =
    mode == AutoplayMode.ALWAYS || (mode == AutoplayMode.WIFI && unmetered)

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Material's palette styles: how a colour becomes the app's colours (#114). Persisted by index (`paletteStyle`). */
enum class PaletteStyle(private val labelEn: String, private val labelZh: String) {
    TONAL_SPOT("Tonal spot", "色调点缀"),
    EXPRESSIVE("Expressive", "丰富表现"),
    VIBRANT("Vibrant", "鲜艳"),
    FRUIT_SALAD("Fruit salad", "果盘"),
    RAINBOW("Rainbow", "彩虹"),
    NEUTRAL("Neutral", "中性"),
    MONOCHROME("Monochrome", "单色");

    val label: String get() = tr(labelEn, labelZh)
}

/** Where the Posts-screen actions (search, new post, profile) live. Persisted by index. */
enum class TopBarMode(private val labelEn: String, private val labelZh: String, private val descEn: String, private val descZh: String) {
    FULL("Full top bar", "完整顶栏", "Search, new post and profile across the top (current)", "顶部显示搜索、发帖和个人资料按钮"),
    EXPANDABLE("Expandable", "可折叠大标题", "A big title that shrinks into the bar as you scroll, with search and ⋯ beside it", "随滚动收起的大标题，右侧带搜索和 ⋯ 按钮");

    val label: String get() = tr(labelEn, labelZh)
    val description: String get() = tr(descEn, descZh)
}

/** How tall the Expandable top bar's header opens (#240). Persisted by index (never reorder). */
enum class HeaderHeight(private val labelEn: String, private val labelZh: String, private val descEn: String, private val descZh: String) {
    FOLDED("Folded", "收起", "Always the small bar, the title in it", "始终显示紧凑顶栏和标题"),
    MEDIUM("Medium", "中等", "The big title under the bar's buttons", "按钮下方显示大标题"),
    TALL("Tall", "高", "More room above the big title, as in 2.0.96", "大标题上方留出更多空间（同 2.0.96）");

    val label: String get() = tr(labelEn, labelZh)
    val description: String get() = tr(descEn, descZh)
}

/**
 * How round feed posts' cards and media are (#283): [factor] scales each corner's radius.
 * Persisted by index (never reorder).
 */
enum class CornerRoundness(private val labelEn: String, private val labelZh: String, private val descEn: String, private val descZh: String, val factor: Float) {
    ROUND("Round", "圆润", "Soft, round corners, as designed", "默认柔和圆角", 1f),
    MEDIUM("Medium", "中等", "Less round", "适中圆角", 0.6f),
    SMALL("Small", "小", "Slightly rounded: photos keep more of their corners", "轻微圆角，保留更多图片边角", 0.3f),
    SQUARE("Square", "直角", "No rounding", "无圆角", 0f);

    val label: String get() = tr(labelEn, labelZh)
    val description: String get() = tr(descEn, descZh)
}

/**
 * A button in the top bar's menu panel (#108). Persisted by [id] (never change one) in
 * `topBarMenuExpandable` / `topBarMenuFull`: the panel's order, a hidden one as "-id".
 * [half]: two in a row share it, like New post / Settings always did.
 */
enum class TopBarMenuItem(val id: String, private val labelEn: String, private val labelZh: String, val icon: ImageVector, val half: Boolean = false) {
    SEARCH("search", "Search Reddit", "搜索 Reddit", SearchIcon),
    PROFILE("profile", "Your profile", "个人资料", Icons.Outlined.AccountCircle, half = true),
    NEW_POST("newPost", "New post", "发帖", Icons.Outlined.PostAdd, half = true),
    SETTINGS("settings", "Settings", "设置", Icons.Outlined.SettingsIcon, half = true),
    BROWSE_MEDIA("browseMedia", "Browse media", "浏览媒体", Icons.Outlined.VideoLibrary),
    LAYOUT("layout", "Layout", "布局", Icons.Outlined.ViewAgenda),
    AUTOPLAY("autoplay", "Autoplay media", "自动播放媒体", Icons.Outlined.PlayCircleOutline),
    // Quick switches for two settings people flip often (#370).
    DARK_MODE("darkMode", "Dark mode", "深色模式", Icons.Rounded.DarkMode),
    HIDE_READ("hideRead", "Hide read posts", "隐藏已读帖子", Icons.Rounded.VisibilityOff),
    ;

    val label: String get() = tr(labelEn, labelZh)

    companion object {
        /** Each mode's panel as it was before #108. The Full bar has search in the bar itself (#78). */
        fun defaults(mode: TopBarMode): List<TopBarMenuItem> = when (mode) {
            TopBarMode.EXPANDABLE -> listOf(SEARCH, NEW_POST, SETTINGS, BROWSE_MEDIA, LAYOUT, AUTOPLAY, DARK_MODE, HIDE_READ)
            TopBarMode.FULL -> listOf(PROFILE, SETTINGS, BROWSE_MEDIA, LAYOUT, AUTOPLAY, DARK_MODE, HIDE_READ)
        }

        fun prefsKey(mode: TopBarMode) = if (mode == TopBarMode.EXPANDABLE) "topBarMenuExpandable" else "topBarMenuFull"

        /**
         * The stored order for [mode]: ids it doesn't know (or this mode doesn't offer) are
         * dropped, and items missing from it are added, shown, in their default order, so
         * buttons added later still appear. Settings is always shown: the way back in.
         */
        fun parse(stored: List<String>?, mode: TopBarMode): List<TopBarMenuEntry> {
            val offered = defaults(mode)
            val entries = mutableListOf<TopBarMenuEntry>()
            for (raw in stored.orEmpty()) {
                val item = offered.firstOrNull { it.id == raw.removePrefix("-") } ?: continue
                if (entries.none { it.item == item }) entries += TopBarMenuEntry(item, !raw.startsWith("-") || item == SETTINGS)
            }
            for (item in offered) if (entries.none { it.item == item }) entries += TopBarMenuEntry(item, true)
            return entries
        }

        fun toPrefs(entries: List<TopBarMenuEntry>): List<String> = entries.map { if (it.shown) it.item.id else "-${it.item.id}" }
    }
}

@Immutable
data class TopBarMenuEntry(val item: TopBarMenuItem, val shown: Boolean)

/**
 * Settings → Dim read posts (#106). Stored as `dimRead` (off: nothing fades, history
 * is still kept) plus `dimReadTextOnly`, which keeps its meaning from before Off existed.
 */
enum class ReadDim { OFF, CARD, TEXT }

/**
 * The feeds' floating button, on Home (#62) and in subreddits (#90). Persisted
 * by index (`homeFab`, its key from when it was Home's only), so new ones go at the end.
 */
enum class HomeFab(private val labelEn: String, private val labelZh: String) {
    OFF("Off", "关闭"),
    NEW_POST("New post", "发帖"),
    SEARCH("Search", "搜索"),
    SCROLL_TOP("Scroll to top", "回到顶部"),
    REFRESH("Refresh", "刷新"),
    HIDE_READ("Hide read posts", "隐藏已读帖子"), // takes the posts you've read off the list on screen (#99)
    BROWSE_MEDIA("Browse media", "浏览媒体"); // one tap into Browse media (#465)

    val label: String get() = tr(labelEn, labelZh)
}

/** Which media posts Browse media shows (#468). Persisted by index (`browseMediaKind`). */
enum class BrowseMediaKind(private val labelEn: String, private val labelZh: String) {
    ALL("All media", "全部媒体"),
    IMAGES("Images", "图片"),
    VIDEOS("Videos & GIFs", "视频和 GIF");

    val label: String get() = tr(labelEn, labelZh)
}

/** The floating button in a thread (#90). Persisted by index (`threadFab`), so new ones go at the end. */
enum class ThreadFab(private val labelEn: String, private val labelZh: String) {
    NEW_COMMENT("New comment", "发表评论"),
    SCROLL_TOP("Scroll to top", "回到顶部"),
    OFF("Off", "关闭");

    val label: String get() = tr(labelEn, labelZh)
}

/** Horizontal position of the floating toolbar in a thread. Persisted by index (`threadFabPosition`). */
enum class ThreadFabPosition(private val labelEn: String, private val labelZh: String) {
    LEFT("Left", "左侧"),
    MIDDLE("Middle", "居中"),
    RIGHT("Right", "右侧");

    val label: String get() = tr(labelEn, labelZh)
}

/** How posts are laid out in feeds. Persisted by index (`postDisplay`). */
enum class PostDisplay(private val labelEn: String, private val labelZh: String, val icon: ImageVector) {
    LARGE("Classic", "经典", Icons.Outlined.ViewAgenda), // was "Default" (#350): no longer the default; stored by index
    CARD("Cards", "卡片", Icons.Rounded.CalendarViewDay),
    MINI("Mini cards", "迷你卡片", Icons.AutoMirrored.Rounded.ViewList),
    CALM("Calm", "简洁", Icons.Rounded.Spa),
    CALM_CARDS("Calm cards", "简洁卡片", Icons.Outlined.Spa),
    // #284, after Sync for Reddit: appended, as the setting is stored by index.
    COMPACT("Compact", "紧凑", Icons.Rounded.TableRows),
    COMPACT_CARDS("Compact cards", "紧凑卡片", Icons.Outlined.ViewDay),
    ;

    val label: String get() = tr(labelEn, labelZh)

    /** Both Calm layouts share the Calm post view and the ⋮-sheet read toggle. */
    val isCalm: Boolean get() = this == CALM || this == CALM_CARDS

    /** The card has its own read toggle; the others offer it in the ⋮ sheet. */
    val readToggleOnCard: Boolean get() = this == LARGE || this == CARD || this == MINI

    /** Shows the poster's picture, so it asks for posters' pictures (as Settings › Poster's picture). */
    val showsPosters: Boolean get() = this == COMPACT_CARDS
}

/** What a swipe on a post or comment does. Persisted by [key] (Flutter's enum name). */
enum class SwipeAction(val key: String, private val labelEn: String, private val labelZh: String, val icon: ImageVector) {
    NONE("none", "Nothing", "无操作", Icons.Rounded.Block),
    UPVOTE("upvote", "Upvote", "赞同", Icons.Rounded.ArrowUpward),
    DOWNVOTE("downvote", "Downvote", "反对", Icons.Rounded.ArrowDownward),
    SAVE("save", "Save", "收藏", Icons.Rounded.Bookmark),
    REPLY("reply", "Reply", "回复", Icons.AutoMirrored.Rounded.Reply),
    HIDE("hide", "Hide", "隐藏", Icons.Rounded.VisibilityOff), // posts only
    DISMISS("dismiss", "Dismiss (Home / For You)", "忽略（首页/为你推荐）", Icons.Rounded.Close), // posts only; local, 24h
    HIDE_SUB("hideSub", "Hide subreddit 7 days (front page)", "在首页隐藏该社区 7 天", Icons.Rounded.DoNotDisturbOn), // posts only; local
    COLLAPSE("collapse", "Collapse", "折叠", Icons.Rounded.UnfoldLess), // comments only
    TRANSLATE("translate", "Translate", "翻译", Icons.Rounded.Translate); // Translate / Show original (comments #466, posts r/IlayFR)

    val label: String get() = tr(labelEn, labelZh)

    companion object {
        fun parse(key: String?, fallback: SwipeAction) = entries.firstOrNull { it.key == key } ?: fallback
    }
}

/** How comments look (#54): only two layouts, so "same as posts" follows Calm or not. Persisted by index. */
enum class CommentStyle(private val labelEn: String, private val labelZh: String) {
    SAME("Same as posts", "同帖子样式"),
    CARDS("Cards", "卡片"),
    CALM("Calm", "简洁");

    val label: String get() = tr(labelEn, labelZh)
}

/** A subreddit's own default sort (#60). Persisted in `subredditSorts` as "name|sort|time". */
@Immutable
data class SubredditSort(val sort: PostSort, val time: TopTime)

/** Every user setting. Keys/defaults match the Flutter build exactly. */
@Immutable
data class Settings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val amoled: Boolean = false,
    /** Default off so the Bloom palette shows out of the box. */
    val useDynamicColor: Boolean = false,
    val paletteStyle: PaletteStyle = PaletteStyle.TONAL_SPOT, // how the accent (or wallpaper) colour becomes the scheme (#114)
    val jakartaFont: Boolean = false, // legacy switch, mirrored from appFont (Flutter backups)
    val appFont: AppFont = AppFont.GOOGLE_SANS, // the app's typeface (Google Sans by default from v2)
    val inAppBrowser: Boolean = false, // open web links in a Custom Tab, not the browser app
    val tapToCollapse: Boolean = false, // tap a comment to collapse it (else long-press)
    val collapseRepliesOnly: Boolean = false, // collapsing keeps the comment's own text, hides its replies
    val commentButtonsOnTap: Boolean = false, // a comment's buttons show only when it's tapped (#239)
    val voteEdge: Boolean = true, // comments you voted on are marked in the vote's color
    val voteGlow: Boolean = true, // ...with a soft glow (and the thread's post too); false: the edge line (#141)
    val commentAvatars: Boolean = true, // commenters' profile pictures (website sign-in, #133)
    val commentAvatarsHidden: Boolean = false, // no picture or initial at all beside commenters' names (#369)
    val autoTranslate: Boolean = false, // posts in neither translation language open translated
    val autoTranslateTitles: Boolean = false, // ...and their titles in the feeds, as they come on screen (#547)
    val autoTranslateSecond: Boolean = false, // both into the second language, not the phone's (#547)
    val translateSecondLanguage: String = "", // language code Translate also offers ("" = none)
    val translateService: String = "google", // for what the phone can't translate: "google", "openai" (the AI key), "azure" or "deepl"
    val azureRegion: String = "", // the Azure Translator resource's region ("" = global)
    val volumeKeyNavigation: Boolean = false, // in a thread, volume keys jump between top-level comments
    val collapseBelowScore: Int? = null, // comments scoring below this start collapsed (null = off)
    val collapseTopLevel: Boolean = false, // threads open with top-level comments' replies collapsed
    val hideReadPosts: Boolean = false, // skip already-read posts when feeds load
    val hideReadInSubreddits: Boolean = false, // …in single subreddits too (else front page / custom feeds only)
    val recentSubsByVisits: Boolean = false, // "Recently visited" lists the most visited first (#92), else the newest
    val recentSubsShown: Int = 5, // how many "Recently visited" lists (#334); 0 = all it remembers
    val dimReadTextOnly: Boolean = false, // read posts: dim only title / text (images stay bright), else the whole card
    val dimRead: Boolean = true, // read posts dim at all (#106); off: history is still kept, nothing fades
    val subredditIcons: Boolean = true, // cards show the subreddit's icon (else its first letter)
    val postFlairs: Boolean = true, // posts' flair chips on cards and the post page; off hides them (#359)
    val subredditIconsHidden: Boolean = false, // no community icon at all in posts' headers; the name moves left (#343)
    val postAvatars: Boolean = false, // the poster's picture on the subreddit icon (#270): one more request per page
    val postJoinButton: Boolean = true, // the post page's + / ✓ button to join or leave its community (#383)
    val miniThumbLeft: Boolean = false, // Mini cards: the thumbnail on the left and slimmer buttons, like Sync (#389)
    val subredditPrefix: Boolean = true, // subreddit and user names show as "r/name" and "u/name" (else just "name", #97, #289); display only
    val sideBarUserPrefix: Boolean = true, // the side bar shows your name as "u/name" (else just "name", #167)
    val markReadOnScroll: Boolean = false, // a post scrolled past counts as read
    // What swiping does: "start" = from the start edge (rightward in LTR).
    val swipePostStart: SwipeAction = SwipeAction.UPVOTE,
    val swipePostEnd: SwipeAction = SwipeAction.DOWNVOTE,
    val swipeCommentStart: SwipeAction = SwipeAction.UPVOTE,
    val swipeCommentEnd: SwipeAction = SwipeAction.DOWNVOTE,
    val seedColor: Long = DEFAULT_SEED, // ARGB
    val customSeedColor: Long? = null, // ARGB: the last colour picked with "Custom" (#84), kept for its swatch
    // Dark mode's own colours (#356). Off: the colours above apply in both modes, as before.
    val separateDarkColors: Boolean = false,
    val darkUseDynamicColor: Boolean = false,
    val darkPaletteStyle: PaletteStyle = PaletteStyle.TONAL_SPOT,
    val darkSeedColor: Long = DEFAULT_SEED, // ARGB
    val blurNsfw: Boolean = true,
    val blurNsfwInCommunities: Boolean = true, // off: not while in a community marked NSFW (#535)
    val defaultSort: PostSort = PostSort.BEST,
    val subredditSorts: Map<String, SubredditSort> = emptyMap(), // by lowercase name; overrides defaultSort there
    val defaultCommentSort: String = "confidence", // reddit comment sort id
    val postDisplay: PostDisplay = PostDisplay.CALM,
    val postTextLines: Int = 0, // a post's text in feeds, in lines (#186); 0: the layout's own (2–3)
    val postTitleWeight: Int = 0, // post titles on cards and the post page (#378): 0 the style's own, 1 bold, 2 regular
    val commentStyle: CommentStyle = CommentStyle.SAME,
    val swipeActions: Boolean = true,
    val floatingChips: Boolean = true, // feeds: filter chips float under the top bar past the list's own
    val floatingChipsSolid: Boolean = true, // the floating chips sit on the top bar's background; off: transparent, as before 2.0.58 (#91)
    val fullBarNewPost: Boolean = true, // Full top bar: a New post button beside your avatar
    val trackHistory: Boolean = true,
    val appLock: Boolean = false, // the phone's fingerprint, face or PIN to open Ilay (r/IlayFR)
    val saveSearchHistory: Boolean = true, // Search keeps your recent searches; off: none kept or shown (#302)
    val newPostsPill: Boolean = true, // a stale feed's fresh posts wait behind a "New posts" pill (#292)
    val showRecentlyVisited: Boolean = true, // Explore and the side bar list the subreddits you opened last
    val offlineCache: Boolean = true,
    val checkUpdates: Boolean = true,
    val updateCheckWeekly: Boolean = false, // the launch check runs at most once a week (#303)
    val installUpdatesInApp: Boolean = true, // Update downloads the APK and opens Android's installer; off: the browser downloads it
    val analytics: Boolean = true, // anonymous usage stats and crash reports (our Countly server)
    val forYouFeed: Boolean = false, // frontpage uses the "For You" feed
    val postsTabAll: Boolean = false, // the Posts tab shows r/all instead of the frontpage, which Explore's All button opens then
    val blendHome: Boolean = false, // with forYouFeed + Reddit Home allowed: "Blend (Beta)", For You ranking over your Reddit Home too
    val blendReddit: Int = 1, // Blend: Reddit ↔ Ilay — 0 mostly Ilay, 1 balanced, 2 mostly Reddit
    // The Digest (docs/digest-spec.md). Its communities are per account (DigestModule).
    val digestEnabled: Boolean = false,
    val digestSize: Int = 1, // DigestSize index: 0 Brief, 1 Standard, 2 Everything notable
    val digestPlace: Int = 0, // 0 a chip on Posts, 1 a bottom tab, 2 menu only
    val digestShowRead: Boolean = false, // the Digest keeps read posts (dimmed) instead of hiding them
    val digestAi: Boolean = false, // the AI picks and explains (never on unless the user turns it on)
    val digestOverview: Boolean = false, // with the AI: a paragraph about the day on top
    val digestAiBuilds: Int = 1, // which builds use the AI: 0 every build, 1 the day's first and Rebuild (refreshes stay quick)
    val digestAiPick: Boolean = true, // with the AI: it picks the posts (off: the numbers pick)
    val digestAiWhy: Boolean = true, // with the AI: it writes each post's "why"
    val digestLanguage: String? = null, // the AI's language for the Digest; null = as AI summaries
    val digestNotify: Boolean = false, // a daily notification at digestTime
    val digestTime: Int = 480, // minutes after midnight, local (08:00)
    val digestSwipe: Int = 0, // which swipe marks read in the Digest: 0 left, 1 right, 2 both
    val digestOrder: Int = 0, // DigestOrder index: 0 Most notable, 1 Most upvoted, 2 Newest, 3 AI's assessment
    // Experimental Reddit Home: the user accepted its risk warning (allowed),
    // and the frontpage currently shows it (feed).
    val redditHomeAllowed: Boolean = false,
    val redditHomeFeed: Boolean = false,
    val autoHideReadForYou: Boolean = false, // hide already-read items in For You
    val forYouDiscovery: Int = 0, // For You's Familiar (-2) ↔ Discover (+2) slider; 0 = adaptive default
    val midResThumbnails: Boolean = true, // load smaller preview images in feeds
    val subsCacheEnabled: Boolean = true, // cache subscription list in memory
    val subsCacheMinutes: Int = 10, // how long to keep the subs cache
    val imageCacheMb: Int = 512, // image disk cache (Coil); applies on the next start
    val videoCacheMb: Int = 200, // played-video cache (Media3); applies on the next start
    val feedKeepMinutes: Int = 30, // how long the frontpage keeps its posts before returning to it reloads
    val favoritesOnHome: Boolean = false, // Home: a row of your favorite communities and custom feeds under the chips; one shows here (#311)
    val refreshFeedOnOpen: Boolean = false, // back in the app after a minute or more, Home / For You load new posts whatever the keep time (#312)
    val hiddenPostDays: Int = 7, // how long Ilay keeps posts you hid out of every feed (Reddit hides them too)
    val textScale: Double = 1.0, // global text size multiplier (0.8–1.4)
    // #234: on top of textScale, for post titles, post text (feed previews and the post's
    // body) and comment text; 1.0 = as before.
    val titleTextScale: Double = 1.0,
    val postTextScale: Double = 1.0,
    val commentTextScale: Double = 1.0,
    // #342: the post page's title, on top of titleTextScale (it's drawn much bigger than a card's).
    val postPageTitleTextScale: Double = 1.0,
    val autoplayMedia: Boolean = true, // autoplay videos/GIFs in feeds
    val autoplayWifiOnly: Boolean = false, // ...only on an unmetered network (Wi-Fi); see [autoplayMode]
    val autoplaySound: Boolean = false, // feed videos start unmuted (#23)
    val viewerMuted: Boolean = false, // full-screen videos start muted (#51)
    val browseMediaKind: BrowseMediaKind = BrowseMediaKind.ALL, // which posts Browse media pages through (#468)
    val viewerControlsHidden: Boolean = false, // full-screen videos open with their controls hidden; a tap shows them (#365)
    val loopVideos: Boolean = true, // full-screen and Browse media videos start over at the end; off: they stop, with a replay button (#156). GIFs always loop
    val feedGalleryCarousel: Boolean = true, // galleries in feeds as the M3 carousel (else one image at a time)
    val showApiUsage: Boolean = false, // show API usage instead of search on Posts screen
    val notifyInbox: Boolean = false, // background-poll the inbox + local notifications
    val inboxCheckMinutes: Int = 15, // how often (#188): 15 is Android's shortest
    val redditAppNotifications: Boolean = false, // take over the Reddit app's notifications (needs notification access)
    val homeFab: HomeFab = HomeFab.NEW_POST, // floating button on Home and in subreddits (#90)
    val subredditFab: HomeFab? = null, // subreddits' own floating button; null: the same as Home's (#300)
    val fabHideOnScroll: Boolean = false, // the feeds' floating button hides as you scroll down, not just folds (#301)
    val threadFab: ThreadFab = ThreadFab.NEW_COMMENT, // floating button in a thread (#90)
    val threadFabPosition: ThreadFabPosition = ThreadFabPosition.RIGHT, // horizontal position of the thread toolbar
    val threadJumpOp: Boolean = true, // show OP comments jump button in thread toolbar
    val threadJumpMine: Boolean = true, // show your comments jump button in thread toolbar
    val threadJumpNew: Boolean = true, // the thread toolbar's "X new" comments stepper (#401)
    val threadAiSummarize: Boolean = true, // show AI summarize button in thread toolbar
    val threadAiAsk: Boolean = true, // show AI ask button in thread toolbar
    val threadFabExpand: Boolean = true, // thread floating button expands to show its label while scrolling
    val commentCollapseButtons: Boolean = true, // show Collapse/Expand buttons on comments
    val commentBadges: Boolean = true, // OP and NEW beside commenters' names (#412)
    val userFlairsComments: Boolean = true, // commenters' flairs beside their names (#415)
    val userFlairsPosts: Boolean = true, // posters' flairs on post cards and the post page (#415)
    val threadJumpNext: Boolean = true, // the thread toolbar's next top-level comment button (#121)
    val threadButtonsHideOnScroll: Boolean = false, // the thread's buttons step aside while you scroll (#210)
    val resumeThreads: Boolean = true, // reopening a thread scrolls back to where you left off (#179); off: from the top (#269)
    val topBarMode: TopBarMode = TopBarMode.EXPANDABLE, // Posts-screen action layout
    val headerHeight: HeaderHeight = HeaderHeight.MEDIUM, // the Expandable bar's open header (#240)
    val cornerRoundness: CornerRoundness = CornerRoundness.ROUND, // feed posts' cards and media (#283)
    val commentCornerRoundness: CornerRoundness = CornerRoundness.ROUND, // comment cards and Calm thread containers, each style's own radius at Round (#331)
    // The top bar menu panel's buttons and order, per mode (#108).
    val topBarMenuExpandable: List<TopBarMenuEntry> = TopBarMenuItem.parse(null, TopBarMode.EXPANDABLE),
    val topBarMenuFull: List<TopBarMenuEntry> = TopBarMenuItem.parse(null, TopBarMode.FULL),
    val navLabels: Boolean = true, // show text labels on the bottom nav bar
    val navStyle: Int = 0, // 0 bottom bar, 1 side bar, 2 both (#25)
    val inboxInProfile: Boolean = false, // Inbox opens from Profile's top bar instead of being a tab
    val savedInProfile: Boolean = true, // your Profile shows a Saved tab; off: Saved only from its own page (#330)
    val sideBarItems: List<SideBarEntry> = SideBarItem.parse(null), // the side bar's entries under its tabs, and their order (#109)
    val exploreSections: List<ExploreEntry> = ExploreSection.parse(null), // Explore's sections, and their order (#161)
    val homeFeedChips: List<HomeFeedChipEntry> = HomeFeedChip.parse(null), // Home's filter chips visibility and order
    val navOutline: Boolean = true, // thin outline around the floating bottom bar (#29)
    val backScrollsToTop: Boolean = true, // back on the Posts tab scrolls the feed to top
    val backLeavesApp: Boolean = false, // back on Posts, with nothing left to do, leaves the app (#206)
    val aiModel: String = "gpt-5.4-mini", // OpenAI(-compatible) model id for summaries
    val aiSummaryStyle: Int = 1, // index into SummaryStyle (Key points)
    val aiPrompts: List<SummaryPrompt> = emptyList(), // the user's own summary prompts (Settings › AI › My prompts)
    val aiSummaryPrompt: String = "", // id of the own prompt summaries use; "" = the built-in aiSummaryStyle
    val aiSummaryLanguage: String = "", // English name of the language summaries are written in; "" = the thread's own
    val aiMaxChars: Int = 100_000, // max thread text sent to the model
    val aiUseCustomUrl: Boolean = false, // use a custom API base URL
    val aiBaseUrl: String = "https://api.openai.com", // custom base URL (when enabled)
    val appIcon: String = "violet", // launcher icon colour (AppIcon key)
    val appLanguage: String = "system", // UI language tag: "system", "en", "zh-CN"
) {
    companion object {
        /** Bloom primary — the default accent. */
        const val DEFAULT_SEED: Long = 0xFF6750A4
    }
}

/** The colour choices that make a scheme: wallpaper colours or an accent, through a palette style. */
data class ColorChoice(val useDynamicColor: Boolean, val seedColor: Long, val paletteStyle: PaletteStyle)

/**
 * The colours in effect in light or [dark] mode (#356): dark mode's own set when
 * "Different colours in dark mode" is on; otherwise one set for both, as before.
 */
fun Settings.colorChoice(dark: Boolean): ColorChoice =
    if (dark && separateDarkColors) ColorChoice(darkUseDynamicColor, darkSeedColor, darkPaletteStyle)
    else ColorChoice(useDynamicColor, seedColor, paletteStyle)

/** Calm comment rows instead of cards. */
val Settings.calmComments: Boolean
    get() = when (commentStyle) {
        CommentStyle.SAME -> postDisplay.isCalm
        CommentStyle.CARDS -> false
        CommentStyle.CALM -> true
    }

val Settings.readDim: ReadDim
    get() = if (!dimRead) ReadDim.OFF else if (dimReadTextOnly) ReadDim.TEXT else ReadDim.CARD

fun Settings.topBarMenu(mode: TopBarMode): List<TopBarMenuEntry> =
    if (mode == TopBarMode.EXPANDABLE) topBarMenuExpandable else topBarMenuFull

/** The Posts tab's feed key: the frontpage, or r/all with [Settings.postsTabAll]. */
val Settings.postsTabKey: String get() = if (postsTabAll) "all" else ""

/** Commenters' pictures are shown (and fetched): Pictures, not Initials or None (#369). */
val Settings.showsCommentPictures: Boolean get() = commentAvatars && !commentAvatarsHidden
