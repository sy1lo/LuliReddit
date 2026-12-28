package com.bennybar.luli_for_reddit.feature.settings

import com.bennybar.luli_for_reddit.feature.feed.Tile
import androidx.compose.material.icons.outlined.Title
import com.bennybar.luli_for_reddit.ui.DataTableIcon
import androidx.compose.material.icons.rounded.FiberNew
import com.bennybar.luli_for_reddit.ui.groupRowClip
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.automirrored.rounded.Notes
import com.bennybar.luli_for_reddit.feature.about.UpdateNoticeText
import com.bennybar.luli_for_reddit.feature.about.getUpdate
import com.bennybar.luli_for_reddit.feature.about.updateButtonLabel
import com.bennybar.luli_for_reddit.feature.inbox.InboxNotifications
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PermMedia
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Translate
import com.bennybar.luli_for_reddit.feature.media.findActivity
import com.bennybar.luli_for_reddit.core.AppLock
import com.bennybar.luli_for_reddit.askToUnlock
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.outlined.Folder
import android.provider.DocumentsContract
import com.bennybar.luli_for_reddit.ui.SearchIcon
import androidx.compose.material.icons.outlined.PostAdd
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.AlternateEmail
import com.bennybar.luli_for_reddit.settings.HeaderHeight
import com.bennybar.luli_for_reddit.settings.CornerRoundness
import com.bennybar.luli_for_reddit.settings.HomeFab
import com.bennybar.luli_for_reddit.settings.ThreadFab
import com.bennybar.luli_for_reddit.settings.ThreadFabPosition
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.outlined.ModeComment
import androidx.compose.material.icons.rounded.ViewCarousel
import com.bennybar.luli_for_reddit.ui.PickOneMenu
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.Menu
import com.bennybar.luli_for_reddit.BuildConfig
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.NoAdultContent
import com.bennybar.luli_for_reddit.feature.web.RedditWeb
import androidx.compose.material.icons.rounded.ManageAccounts
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import com.bennybar.luli_for_reddit.feature.feed.BloomTopBar
import com.bennybar.luli_for_reddit.feature.feed.collapsingHeader
import com.bennybar.luli_for_reddit.feature.feed.rememberPageHeader
import com.bennybar.luli_for_reddit.feature.feed.BarSearch
import com.bennybar.luli_for_reddit.feature.feed.rememberBarSearch
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Api
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Merge
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Cached
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Gif
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material.icons.rounded.ViewHeadline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Label
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bennybar.luli_for_reddit.feature.inbox.RedditAppNotifications
import com.bennybar.luli_for_reddit.app
import com.bennybar.luli_for_reddit.auth.SessionState
import com.bennybar.luli_for_reddit.feature.home.ApiKeyNotice
import com.bennybar.luli_for_reddit.core.AppLanguage
import com.bennybar.luli_for_reddit.core.L10n
import com.bennybar.luli_for_reddit.core.tr
import com.bennybar.luli_for_reddit.core.Translate
import com.bennybar.luli_for_reddit.feature.media.clearVideoCache
import com.bennybar.luli_for_reddit.core.Backup
import com.bennybar.luli_for_reddit.core.RedditConstants
import com.bennybar.luli_for_reddit.core.UpdateChecker
import com.bennybar.luli_for_reddit.data.COMMENT_SORTS
import com.bennybar.luli_for_reddit.data.PostSort
import com.bennybar.luli_for_reddit.feature.media.MediaFolderSettingRow
import com.bennybar.luli_for_reddit.nav.LocalNavigator
import com.bennybar.luli_for_reddit.feature.home.LocalSideBar
import com.bennybar.luli_for_reddit.feature.digest.DigestSize
import com.bennybar.luli_for_reddit.feature.digest.DigestOrder
import com.bennybar.luli_for_reddit.feature.digest.DigestNotifications
import com.bennybar.luli_for_reddit.feature.digest.setDigestNotify
import com.bennybar.luli_for_reddit.feature.digest.pickDigestTime
import com.bennybar.luli_for_reddit.feature.digest.digestCommunitiesLabel
import com.bennybar.luli_for_reddit.feature.digest.editDigestCommunities
import com.bennybar.luli_for_reddit.feature.digest.setDigestEnabled
import com.bennybar.luli_for_reddit.feature.digest.showDigestExplainer
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Place
import com.bennybar.luli_for_reddit.feature.home.SideBarButton
import androidx.compose.material.icons.rounded.Reorder
import com.bennybar.luli_for_reddit.nav.Route
import com.bennybar.luli_for_reddit.settings.CommentStyle
import com.bennybar.luli_for_reddit.settings.PostDisplay
import com.bennybar.luli_for_reddit.settings.AppFont
import com.bennybar.luli_for_reddit.settings.Settings
import com.bennybar.luli_for_reddit.settings.SwipeAction
import com.bennybar.luli_for_reddit.settings.ThemeMode
import com.bennybar.luli_for_reddit.settings.TopBarMode
import com.bennybar.luli_for_reddit.settings.TopBarMenuItem
import com.bennybar.luli_for_reddit.settings.ReadDim
import com.bennybar.luli_for_reddit.settings.readDim
import com.bennybar.luli_for_reddit.settings.AutoplayMode
import com.bennybar.luli_for_reddit.settings.autoplayMode
import com.bennybar.luli_for_reddit.settings.topBarMenu
import com.bennybar.luli_for_reddit.ui.switchThumb
import com.bennybar.luli_for_reddit.ui.Overlays
import kotlinx.coroutines.CoroutineScope
import coil3.SingletonImageLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt
import com.bennybar.luli_for_reddit.core.AppIcon
import com.bennybar.luli_for_reddit.feature.post.SummaryPrompts
import com.bennybar.luli_for_reddit.ui.AppIconPreview
import androidx.compose.ui.draw.clip

/** Summary languages: the English name (what the AI is told) to its label. "" = the thread's own. */
private fun summaryLanguages(): List<Pair<String, String>> = listOf(
    "" to tr("Same as the thread", "与帖子语言相同"),
    "English" to "English",
    "Hebrew" to tr("Hebrew · עברית", "希伯来语 · עברית"),
    "Spanish" to tr("Spanish · Español", "西班牙语 · Español"),
    "French" to tr("French · Français", "法语 · Français"),
    "German" to tr("German · Deutsch", "德语 · Deutsch"),
    "Portuguese" to tr("Portuguese · Português", "葡萄牙语 · Português"),
    "Italian" to tr("Italian · Italiano", "意大利语 · Italiano"),
    "Russian" to tr("Russian · Русский", "俄语 · Русский"),
    "Arabic" to tr("Arabic · العربية", "阿拉伯语 · العربية"),
    "Simplified Chinese" to tr("Chinese · 中文", "简体中文 · 中文"),
    "Japanese" to tr("Japanese · 日本語", "日语 · 日本語"),
    "Hindi" to tr("Hindi · हिन्दी", "印地语 · हिन्दी"),
)

private val AI_MODELS = listOf("gpt-6.1-sol", "gpt-5.5", "gpt-5.4-mini", "gpt-5.4-nano")
internal val NAV_STYLES = listOf(
    "Bottom bar" to "The floating bar at the bottom",
    "Side bar" to "The ☰ at the top of each tab opens it, or swipe back from the top of Posts",
    "Both" to "The bottom bar, plus the side bar (☰, or swipe back from the top of Posts)",
)
private fun navStylePair(index: Int): Pair<String, String> = when (index.coerceIn(0, 2)) {
    0 -> tr("Bottom bar", "底部栏") to tr("The floating bar at the bottom", "底部的悬浮导航栏")
    1 -> tr("Side bar", "侧边栏") to tr("The ☰ at the top of each tab opens it, or swipe back from the top of Posts", "点击各标签页顶部的 ☰ 打开，或在帖子顶部右滑返回打开")
    else -> tr("Both", "同时显示") to tr("The bottom bar, plus the side bar (☰, or swipe back from the top of Posts)", "同时保留底部栏与侧边栏（☰ 或在帖子顶部右滑返回）")
}

private fun sectionTitle(en: String): String = when (en) {
    "Feed" -> tr("Feed", "信息流")
    "Read & hidden" -> tr("Read & hidden", "已读与隐藏")
    "Digest" -> tr("Digest", "精选摘要")
    "Appearance" -> tr("Appearance", "外观")
    "Navigation" -> tr("Navigation", "导航")
    "Posts & comments" -> tr("Posts & comments", "帖子与评论")
    "Media" -> tr("Media", "媒体")
    "Notifications" -> tr("Notifications", "通知")
    "Translation" -> tr("Translation", "翻译")
    "AI" -> tr("AI", "AI")
    "Data & storage" -> tr("Data & storage", "数据与存储")
    "Account" -> tr("Account", "账户")
    "About" -> tr("About", "关于")
    else -> en
}

private fun categorySubtitle(en: String): String = when (en) {
    "Feed" -> tr("Home tab feed, For You, sort", "首页信息流、为你推荐、排序")
    "Read & hidden" -> tr("Read posts, history, filters, NSFW", "已读帖子、历史记录、过滤规则、NSFW")
    "Digest" -> tr("The day's notable posts from your communities", "每日来自你订阅社区的精选内容")
    "Appearance" -> tr("Theme, font, text sizes, post layout", "主题、字体、字号、帖子布局")
    "Navigation" -> tr("Bottom bar or side bar, top bar, Back", "底部栏/侧边栏、顶部栏、返回键")
    "Posts & comments" -> tr("Comments, swipes, thread buttons, links", "评论、滑动操作、帖子按钮、链接")
    "Media" -> tr("Autoplay, NSFW blur, saving", "自动播放、NSFW 模糊、保存")
    "Notifications" -> tr("Inbox alerts", "收件箱提醒")
    "Translation" -> tr("Languages and service", "语言与翻译服务")
    "AI" -> tr("Key and model, for summaries and Digest", "用于摘要和精选摘要的密钥与模型")
    "Data & storage" -> tr("Recently visited, cache, backup", "最近访问、缓存、备份")
    "Account" -> tr("Login, app lock, API usage, sign out", "登录、应用锁、API 用量、退出登录")
    "About" -> tr("Version, updates, licenses", "版本、更新、开源许可")
    else -> ""
}

internal fun translationServiceName(id: String): String = when (id) {
    "google" -> tr("Google Translate", "Google 翻译")
    "azure" -> tr("Azure Translator", "Azure 翻译")
    "deepl" -> "DeepL"
    else -> tr("Your AI service", "你的 AI 服务")
}

internal suspend fun pickTranslationService() {
    val current = app.settings.value.translateService
    val picked = pickOption(
        listOf(
            PickOption(
                "google", tr("Google Translate", "Google 翻译"),
                tr(
                    "Free, no API key needed; sends text to translate.googleapis.com",
                    "免费且无需 API 密钥；会将文本发送至 translate.googleapis.com",
                ),
            ),
            // Whatever AI summaries use: OpenAI, or any OpenAI-compatible base URL (#299).
            PickOption(
                "openai", tr("Your AI service", "你的 AI 服务"),
                tr(
                    "Your AI summaries key and base URL: OpenAI, or an OpenAI-compatible one like Grok, Groq or Gemini; each translation costs a little",
                    "使用你的 AI 摘要密钥与接口地址（OpenAI 或兼容接口，如 Grok、Groq、Gemini）；每次翻译会产生少量费用",
                ),
            ),
            PickOption("azure", tr("Azure Translator", "Azure 翻译"), tr("Your Azure key; 2 million characters a month free", "使用你的 Azure 密钥；每月提供 200 万字符免费额度")),
            PickOption("deepl", "DeepL", tr("Your DeepL API key", "使用你的 DeepL API 密钥")),
        ),
        current,
    ) ?: return
    if (picked != current) {
        app.settings.setTranslateService(picked)
        app.navigatorOrNull?.showSnackbar(
            tr("Translation service: ${translationServiceName(picked)}", "已切换翻译服务：${translationServiceName(picked)}"),
        )
    }
}

internal suspend fun pickAppLanguage(context: Context) {
    val current = L10n.language
    val options = AppLanguage.entries.map { lang ->
        val subtitle = when (lang) {
            AppLanguage.SYSTEM -> tr("Use your device's language", "跟随系统语言")
            AppLanguage.ENGLISH -> "English"
            AppLanguage.CHINESE_SIMPLIFIED -> "Simplified Chinese"
        }
        PickOption(lang, lang.displayLabel, subtitle)
    }
    val picked = pickOption(options, current) ?: return
    app.settings.setAppLanguage(picked.tag)
    L10n.apply(context, picked)
}

private const val CUSTOM_MODEL = "\u0000custom"

// Where saved media goes (same prefs keys as the Flutter build). null = the
// gallery's "Ilay" album.

/** The main page's categories (#68), in groups: a section of the list, what's in it, its icon. */
// Each row of Settings lives in one of these (2.0.108's layout): what the Posts tab shows,
// what's read or hidden, how things look, how you get around, then threads and media.
private val SETTINGS_CATEGORIES = listOf(
    listOf(
        Triple("Feed", "Home tab feed, For You, sort", Icons.Outlined.DynamicFeed),
        Triple("Read & hidden", "Read posts, history, filters, NSFW", Icons.Outlined.VisibilityOff),
        Triple("Digest", "The day's notable posts from your communities", Icons.Outlined.Newspaper),
    ),
    // What things look like and how you get around, apart from what you read (#276).
    listOf(
        Triple("Appearance", "Theme, font, text sizes, post layout", Icons.Outlined.Palette),
        Triple("Navigation", "Bottom bar or side bar, top bar, Back", Icons.Outlined.Explore),
        Triple("Posts & comments", "Comments, swipes, thread buttons, links", Icons.Outlined.Forum),
        Triple("Media", "Autoplay, NSFW blur, saving", Icons.Outlined.PermMedia),
    ),
    listOf(
        Triple("Notifications", "Inbox alerts", Icons.Outlined.Notifications),
        Triple("Translation", "Languages and service", Icons.Outlined.Translate),
        Triple("AI", "Key and model, for summaries and Digest", Icons.Outlined.AutoAwesome),
    ),
    listOf(
        Triple("Data & storage", "Recently visited, cache, backup", DataTableIcon),
        Triple("Account", "Login, app lock, API usage, sign out", Icons.Outlined.ManageAccounts),
    ),
    listOf(Triple("About", "Version, updates, licenses", Icons.Outlined.Info)),
)

/** A category on Settings' main page: its icon on a circle, tinted by its group ([group]), from the theme (#540). */
@Composable
private fun CategoryTile(title: String, subtitle: String, icon: ImageVector, group: Int, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val (container, content) = when (group % 3) {
        0 -> cs.primaryContainer to cs.onPrimaryContainer
        1 -> cs.tertiaryContainer to cs.onTertiaryContainer
        else -> cs.secondaryContainer to cs.onSecondaryContainer
    }
    Tile(
        title = { Text(title) },
        subtitle = { Text(subtitle) },
        leading = {
            Box(Modifier.size(40.dp).background(container, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, Modifier.size(22.dp), tint = content)
            }
        },
        onClick = onClick,
    )
}

/** Settings: the categories, or the one [section] (a page of its own). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(section: String? = null) {
    val nav = LocalNavigator.current
    val listState = rememberLazyListState()
    // Opened from the side bar, as a page of its own: the big header with Expandable,
    // as Saved and History (#268). Settings itself pushed from elsewhere (the ⋯ panel, ←) looks
    // the same (#464); one section pushed on its own, the plain bar.
    val sideBar = LocalSideBar.current != null
    val header = rememberPageHeader(listState).takeIf { sideBar || section == null }
    // Search lives in the bar: with the big header a 🔍 that opens a field across it (#247),
    // with the Full bar the tabs' round search bar (#285).
    val queryState = remember { mutableStateOf("") }
    val barSearch = if (section == null) rememberBarSearch(tr("Search settings", "搜索设置"), queryState) else null
    val displayTitle = section?.let(::sectionTitle) ?: tr("Settings", "设置")
    Scaffold(
        Modifier.collapsingHeader(header),
        topBar = {
            if (header != null || barSearch != null) BloomTopBar(displayTitle, collapsing = header, search = barSearch)
            else TopAppBar(
                title = { Text(displayTitle) },
                navigationIcon = {
                    // Opened from the side bar (#111): ☰ instead of ←.
                    if (sideBar) SideBarButton()
                    else IconButton(onClick = { nav.pop() }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr("Back", "返回")) }
                },
            )
        },
    ) { padding ->
        SettingsList(contentPadding = padding, section = section, listState = listState, barSearch = barSearch)
    }
}

/** One row of the settings list; [search] = its title + subtitle, null = not searchable. */
private class Entry(val key: String, val search: String?, val content: @Composable () -> Unit)

/**
 * The settings list — reusable both as the full Settings screen and embedded
 * (e.g. inside the You tab). Pass [embedded] when nesting in a scroll view.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsList(
    modifier: Modifier = Modifier,
    embedded: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(),
    section: String? = null,
    listState: LazyListState = rememberLazyListState(),
    // The bar's search (#247): its text filters the list, and the list's own field goes.
    barSearch: BarSearch? = null,
) {
    val s by app.settings.state.collectAsStateWithLifecycle()
    val ctrl = app.settings
    val digestChosen by app.digest.chosen.collectAsStateWithLifecycle()
    val nav = LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cs = MaterialTheme.colorScheme
    var ownQuery by remember { mutableStateOf("") }
    val query = barSearch?.query ?: ownQuery
    // Appearance's group whose Preview sheet is open ("d:sub-…"), if any.
    var previewGroup by remember { mutableStateOf<String?>(null) }
    // Which mode Appearance's accent card sets with "Different colours in dark mode" (#356).
    val editingDarkColours = remember { mutableStateOf<Boolean?>(null) }

    // Secure-storage state, re-read after edits and account changes.
    var secureVersion by remember { mutableIntStateOf(0) }
    val session by app.session.state.collectAsStateWithLifecycle()
    var aiKeySet by remember { mutableStateOf(false) }
    var giphyKeySet by remember { mutableStateOf(false) }
    var azureKeySet by remember { mutableStateOf(false) }
    var deeplKeySet by remember { mutableStateOf(false) }
    var authMode by remember { mutableStateOf<String?>(null) }
    // Also bumped when the account signed in with an API key moves to the website sign-in.
    val accountsVersion by app.session.accountsVersion.collectAsStateWithLifecycle()
    LaunchedEffect(secureVersion, session, accountsVersion) {
        aiKeySet = !app.secureStore.openaiKey().isNullOrEmpty()
        giphyKeySet = !app.secureStore.giphyKey().isNullOrEmpty()
        azureKeySet = !app.secureStore.azureTranslatorKey().isNullOrEmpty()
        deeplKeySet = !app.secureStore.deeplKey().isNullOrEmpty()
        authMode = runCatching { app.secureStore.authMode() }.getOrNull()
    }
    val web = authMode == "web"
    // Notification access is granted in Android's settings: re-check on return.
    var redditAccess by remember { mutableStateOf(RedditAppNotifications.hasAccess(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { redditAccess = RedditAppNotifications.hasAccess(context) }
    val hiddenSubs by app.hiddenHomeSubs.ids.collectAsStateWithLifecycle()
    val filters by app.contentFilters.state.collectAsStateWithLifecycle()
    // What Ilay keeps in its cache folder: saved pages, images, videos.
    var cacheBytes by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(Unit) { cacheBytes = withContext(Dispatchers.IO) { context.cacheDir.walk().filter { it.isFile }.sumOf { it.length() } } }
    var translationBytes by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(Unit) { translationBytes = withContext(Dispatchers.IO) { Translate.cache.bytes() } }

    val pickBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch { restoreData(context, uri) }
    }
    // Backups go to a folder picked once (#116); picking it (again) then backs up there.
    var backupFolder by remember { mutableStateOf(backupFolder(context)) }
    val pickBackupFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            app.prefs.setString(BACKUP_FOLDER, uri.toString())
            backupFolder = uri
            scope.launch { backupData(context, uri) }
        }
    }

    val all = buildList {
        fun section(title: String) = add(Entry("h:$title", null) { SectionHeader(sectionTitle(title)) })
        fun divider(k: String) = add(Entry("d:$k", null) { Spacer(Modifier.height(12.dp)) })
        fun tile(
            titleEn: String,
            titleZh: String,
            subtitleEn: String? = null,
            subtitleZh: String? = subtitleEn,
            icon: ImageVector? = null,
            enabled: Boolean = true,
            titleColor: Color? = null,
            iconTint: Color? = null,
            leadingSpacer: Boolean = false,
            onClick: (() -> Unit)? = null,
        ) = add(Entry("t:$titleEn", "$titleEn $titleZh ${subtitleEn ?: ""} ${subtitleZh ?: ""}".trim()) {
            SettingTile(
                tr(titleEn, titleZh),
                subtitleEn?.let { tr(it, subtitleZh ?: it) },
                icon, enabled, titleColor, iconTint, leadingSpacer, onClick = onClick,
            )
        })
        fun switch(
            titleEn: String,
            titleZh: String,
            subtitleEn: String?,
            subtitleZh: String? = subtitleEn,
            icon: ImageVector,
            checked: Boolean,
            onChange: ((Boolean) -> Unit)?,
        ) = add(Entry("s:$titleEn", "$titleEn $titleZh ${subtitleEn ?: ""} ${subtitleZh ?: ""}".trim()) {
            SwitchTile(
                tr(titleEn, titleZh),
                subtitleEn?.let { tr(it, subtitleZh ?: it) },
                icon, checked, onChange = onChange,
            )
        })
        fun launch(block: suspend CoroutineScope.() -> Unit): () -> Unit = { scope.launch(block = block) }

        // ---------------------------------------------------------------- Feed
        section("Feed")
        // What the Posts tab shows, and For You.
        tile("Default sort", "默认排序", s.defaultSort.label, icon = Icons.AutoMirrored.Rounded.Sort, onClick = launch {
            pickOption(PostSort.entries.map { PickOption(it, it.label) }, s.defaultSort)?.let(ctrl::setDefaultSort)
        })
        tile(
            "Home feed chips", "首页标签",
            "${s.homeFeedChips.count { it.shown }} shown · reorder or hide chips",
            "已显示 ${s.homeFeedChips.count { it.shown }} 项 · 自定义显示与顺序",
            Icons.Rounded.Reorder,
        ) { showHomeFeedChips() }
        switch(
            "Home tab shows r/all", "首页显示 r/all",
            "Instead of your frontpage, which Explore's All button opens then. For You, Blend and Reddit Home don't apply. Reddit has retired r/all: with the website sign-in it stays empty.",
            "替代你的订阅首页（届时可通过探索页的“全部”打开首页）。为你推荐、混合模式和 Reddit 首页将不再生效。Reddit 已停用 r/all，网页登录模式下会显示为空。",
            Icons.Rounded.Public, s.postsTabAll, ctrl::setPostsTabAll,
        )
        // Which feed the Posts tab shows: the same choice as the chips at its top, and
        // picking here does what tapping one does (saves it and reloads the feed). It
        // was two switches, "Home shows For You / Blend", which read like settings of
        // the Home chip and didn't reload anything.
        val homeOn = s.redditHomeAllowed
        val feedNow = when {
            homeOn && s.redditHomeFeed -> "home"
            homeOn && s.forYouFeed && s.blendHome -> "blend"
            s.forYouFeed -> "foryou"
            else -> "subs"
        }
        val feedOptions = buildList {
            add(PickOption("foryou", tr("For You", "为你推荐"), tr("Ranked on your phone from your subscriptions, what you engage with and more", "在本机根据你的订阅与互动记录等进行智能排序")))
            if (homeOn) add(PickOption("blend", tr("Blend (Beta)", "混合模式（测试版）"), tr("For You, with your Reddit Home's recommendations ranked in", "在“为你推荐”中融入 Reddit 首页推荐")))
            if (homeOn) add(PickOption("home", tr("Reddit Home", "Reddit 首页"), tr("Your reddit.com Home, as Reddit ranks it", "你的 reddit.com 首页，按 Reddit 官方排序显示")))
            add(PickOption("subs", tr("Subscriptions", "订阅"), tr("Your subscriptions, sorted ${s.defaultSort.label}", "你的订阅内容，按${s.defaultSort.label}排序")))
        }
        tile(
            "Home tab feed", "首页信息流",
            if (s.postsTabAll) "r/all, while Home tab shows r/all is on" else feedOptions.first { it.value == feedNow }.label,
            if (s.postsTabAll) "开启“首页显示 r/all”时为 r/all" else feedOptions.first { it.value == feedNow }.label,
            Icons.Rounded.AutoAwesome,
            onClick = launch {
                val pick = pickOption(feedOptions, feedNow) ?: return@launch
                if (pick == feedNow) return@launch
                val front = app.feed.controller("")
                when (pick) {
                    "foryou" -> front.selectForYou()
                    "blend" -> front.selectBlend()
                    "home" -> front.selectRedditHome()
                    else -> front.changeSort(s.defaultSort)
                }
            },
        )
        add(Entry("forYouDiscovery", "For You mix familiar discover new communities 为你推荐 比例 熟悉 发现 新社区") {
            ForYouMixSlider(s.forYouDiscovery, ctrl::setForYouDiscovery)
        })
        tile(
            "Manage \"For You\" subreddits", "管理“为你推荐”社区",
            "Review and undo muted / show-less subreddits", "查看和撤销已静音或减少显示的社区",
            Icons.Rounded.Tune,
        ) {
            nav.push(Route.ManageForYou)
        }
        val homeSubEn = if (web) "Unofficial, against Reddit's terms. Shows your real reddit.com Home" else "Needs website sign-in"
        val homeSubZh = if (web) "非官方功能，违反 Reddit 条款。显示真实的 reddit.com 首页" else "需要网页登录"
        add(Entry("s:redditHome", "Reddit Home (experimental) Reddit 首页 实验性 $homeSubEn $homeSubZh") {
            SwitchTile(
                tr("Reddit Home (experimental)", "Reddit 首页（实验性）"), tr(homeSubEn, homeSubZh), Icons.Rounded.WarningAmber, s.redditHomeAllowed,
                accent = homeAmber(),
                onChange = if (!web && !s.redditHomeAllowed) null else { v ->
                    if (!v) ctrl.setRedditHomeAllowed(false)
                    else scope.launch { if (confirmRedditHome()) ctrl.setRedditHomeAllowed(true) }
                },
            )
        })
        if (s.redditHomeAllowed) {
            if (s.forYouFeed && s.blendHome) {
                val blendLabels = listOf(tr("Mostly Ilay", "以 Ilay 为主"), tr("Balanced", "均衡"), tr("Mostly Reddit", "以 Reddit 为主"))
                val blendHints = listOf(
                    tr("Reddit's picks get a small nudge, no reserved spots", "Reddit 推荐仅获轻微加权，不预留固定位置"),
                    tr("About 1 post in 5 is from your Reddit Home", "约每 5 篇帖子中有 1 篇来自 Reddit 首页"),
                    tr("About 1 in 3 from your Reddit Home, and they count more", "约每 3 篇帖子中有 1 篇来自 Reddit 首页，且权重更高"),
                )
                tile(
                    "Reddit ↔ Ilay", "Reddit ↔ Ilay",
                    "${blendLabels[s.blendReddit]}: ${blendHints[s.blendReddit].replaceFirstChar { it.lowercase() }}",
                    "${blendLabels[s.blendReddit]}：${blendHints[s.blendReddit]}",
                    Icons.Rounded.Merge,
                    onClick = launch {
                        pickOption((0..2).map { PickOption(it, blendLabels[it], blendHints[it]) }, s.blendReddit)?.let(ctrl::setBlendReddit)
                    },
                )
            }
        }
        tile(
            "Keep feed for", "信息流保留时长",
            "Home / For You: ${keepLabelEn(s.feedKeepMinutes)}, then a new feed (pull down to refresh anytime)",
            "首页 / 为你推荐：保留 ${keepLabelZh(s.feedKeepMinutes)}，超时后加载新内容（随时可下拉刷新）",
            Icons.Outlined.Timer,
            onClick = launch {
                pickOption(listOf(10, 30, 60, 180).map { PickOption(it, keepLabel(it)) }, s.feedKeepMinutes)
                    ?.let(ctrl::setFeedKeepMinutes)
            },
        )
        switch(
            "Refresh feed on open", "打开应用时刷新信息流",
            "Home / For You: coming back to Ilay after a minute or more loads new posts, however long the feed is kept",
            "首页 / 为你推荐：离开 Ilay 超过 1 分钟后返回将加载新帖子，不受保留时长限制",
            Icons.Rounded.Refresh, s.refreshFeedOnOpen, ctrl::setRefreshFeedOnOpen,
        )
        tile(
            "Feed activity", "信息流活动记录",
            "When your feeds loaded, and why: copy it into a report if a feed shows old posts",
            "查看信息流的加载时间与原因；如出现旧帖子可复制用于反馈",
            Icons.Outlined.History,
        ) {
            nav.push(Route.FeedActivity)
        }
        switch(
            "\"New posts\" button", "“新帖子”按钮",
            "Back on a feed that has newer posts, offer them with a button at the top. Off: pull down to refresh instead",
            "返回存在新帖子的信息流时，在顶部显示提示按钮。关闭后请下拉刷新",
            Icons.Rounded.ArrowUpward, s.newPostsPill, ctrl::setNewPostsPill,
        )
        switch(
            "Favorites on Home", "在首页显示收藏夹",
            "Pick your favorite communities and custom feeds from Home's title (▾) to show them right there",
            "从首页标题菜单 (▾) 选择常用社区和自定义订阅，直接显示在首页",
            Icons.Rounded.Star, s.favoritesOnHome, ctrl::setFavoritesOnHome,
        )
        divider("feed")

        // ---------------------------------------------------------------- Digest
        section("Digest")
        tile(
            "How Digest works", "精选摘要说明",
            "What it shows, how it picks, where you'll find it", "显示内容、挑选规则以及查看入口",
            Icons.Outlined.Info,
            onClick = launch { showDigestExplainer(ask = false) },
        )
        switch(
            "Digest", "精选摘要",
            "The posts that stood out today in the communities you choose", "汇总你选定社区中今日最值得关注的帖子",
            Icons.Outlined.Newspaper, s.digestEnabled,
        ) { on -> scope.launch { setDigestEnabled(on) } }
        if (s.digestEnabled) {
            tile("Communities", "订阅社区", digestCommunitiesLabel(digestChosen), icon = Icons.Outlined.Groups, onClick = launch { editDigestCommunities() })
            val size = DigestSize.of(s.digestSize)
            tile("Size", "摘要篇数", size.label, icon = Icons.Outlined.Tune, onClick = launch {
                pickOption(DigestSize.entries.map { PickOption(it.ordinal, it.label, it.description) }, s.digestSize)
                    ?.let(ctrl::setDigestSize)
            })
            val places = listOf(
                PickOption(0, tr("Posts chip", "帖子页标签"), tr("A Digest chip at the top of Posts, after your feeds", "在帖子页顶部信息流标签后显示“精选摘要”")),
                PickOption(1, tr("Bottom tab", "底部标签页"), tr("A Digest tab after Explore; Inbox moves into Profile", "在“探索”后添加“精选摘要”标签，收件箱移至个人页")),
                PickOption(2, tr("Menu only", "仅限菜单"), tr("In the side bar and the Profile ⋯ menu", "仅在侧边栏和个人页 ⋯ 菜单中显示")),
            )
            tile("Show Digest in", "摘要显示位置", places.first { it.value == s.digestPlace }.label, icon = Icons.Outlined.Place, onClick = launch {
                val place = pickOption(places, s.digestPlace) ?: return@launch
                // A fifth tab crowds the bar: Inbox moves into Profile, and they're told where it went.
                if (place == 1 && !s.inboxInProfile) {
                    infoDialog(
                        tr("Inbox moves to Profile", "收件箱已移至个人页"),
                        tr(
                            "To keep the bottom bar uncluttered, Digest takes Inbox's place there, and Inbox moves into Profile: " +
                                "the envelope at the top of Profile opens it, with your unread count.\n\n" +
                                "You can bring it back as a tab in Settings › Navigation › Inbox in Profile.",
                            "为保持底部导航栏简洁，精选摘要将接替收件箱的位置，收件箱已移至个人页：点击个人页顶部的信封图标即可查看并显示未读数。\n\n" +
                                "如需恢复底部标签页，请前往“设置 › 导航 › 收件箱移至个人页”。",
                        ),
                        close = tr("Got it", "知道了"),
                    )
                    ctrl.setInboxInProfile(true)
                }
                val leftTab = s.digestPlace == 1 && place != 1
                ctrl.setDigestPlace(place)
                // No Digest tab any more: room for Inbox again, if they want it back.
                if (leftTab && s.inboxInProfile && confirmDialog(
                        tr("Bring Inbox back as a tab?", "恢复收件箱底部标签页？"),
                        tr("Digest no longer has a tab, so there's room for Inbox in the bottom bar again.", "精选摘要已不再占用底部标签页，收件箱可以重新放回底部栏。"),
                        tr("Bring it back", "恢复"), cancel = tr("Keep in Profile", "保留在个人页"),
                    )
                ) ctrl.setInboxInProfile(false)
            })
            val sides = listOf(
                PickOption(0, tr("Left", "左滑"), tr("Swipe left to mark read; right keeps your own swipe", "左滑标为已读；右滑保留自定义操作")),
                PickOption(1, tr("Right", "右滑"), tr("Swipe right to mark read; left keeps your own swipe", "右滑标为已读；左滑保留自定义操作")),
                PickOption(2, tr("Both sides", "双向滑动"), tr("Either way marks read", "向左或向右滑动均可标为已读")),
            )
            tile("Swipe to mark read", "滑动标为已读", sides.first { it.value == s.digestSwipe }.label, icon = Icons.Rounded.DoneAll, onClick = launch {
                pickOption(sides, s.digestSwipe)?.let(ctrl::setDigestSwipe)
            })
            switch(
                "Show read posts", "显示已读帖子",
                "Keep posts you've read in the digest, dimmed", "在精选摘要中保留已读帖子并淡化显示",
                Icons.Outlined.Visibility, s.digestShowRead, ctrl::setDigestShowRead,
            )
            // Never on by itself, even with a key set for summaries (owner's rule).
            switch(
                "Use AI", "使用 AI",
                if (aiKeySet) "Your AI key picks and explains the posts. Sends titles, the start of text posts, their numbers and your top interests to your AI provider"
                else "Needs an AI key: Settings › AI",
                if (aiKeySet) "使用你的 AI 密钥筛选并解读帖子，会将标题、正文开头、互动数据及你的核心兴趣发送给 AI 服务商"
                else "需要 AI 密钥：请前往“设置 › AI”配置",
                Icons.Outlined.AutoAwesome, s.digestAi && aiKeySet, if (aiKeySet || s.digestAi) ctrl::setDigestAi else null,
            )
            if (s.digestAi && aiKeySet) {
                val builds = listOf(
                    PickOption(1, tr("The day's first build", "每日首次生成"), tr("And Rebuild. Refreshes go by the numbers, so they're quick", "及手动重新生成时使用；后续刷新按数据计算，速度更快")),
                    PickOption(0, tr("Every build", "每次生成"), tr("Refreshes ask the AI about the new posts too (slower)", "刷新时也会调用 AI 分析新帖子（较慢）")),
                )
                tile("Use AI for", "AI 使用时机", builds.first { it.value == s.digestAiBuilds }.label, icon = Icons.Outlined.Schedule, onClick = launch {
                    pickOption(builds, s.digestAiBuilds)?.let(ctrl::setDigestAiBuilds)
                })
                switch(
                    "AI picks the posts", "由 AI 筛选帖子",
                    "Off: the numbers pick, and the AI only writes", "关闭后按数据筛选，AI 仅负责撰写解读",
                    Icons.Outlined.AutoAwesome, s.digestAiPick, ctrl::setDigestAiPick,
                )
                switch(
                    "AI explains each post", "由 AI 解读每篇帖子",
                    "Off: the line under a post is the numbers (\"3× a typical post\")", "关闭后帖子下方仅显示数据说明（例如“平时的 3 倍热度”）",
                    Icons.AutoMirrored.Rounded.Notes, s.digestAiWhy, ctrl::setDigestAiWhy,
                )
                switch(
                    "Overview: Today in your communities", "概览：社区今日动态",
                    "A few sentences on what stood out today, on top of the digest", "在精选摘要顶部用几句话总结今日亮点",
                    Icons.AutoMirrored.Rounded.Notes, s.digestOverview, ctrl::setDigestOverview,
                )
                // Its own, or as AI summaries'.
                val sameAsSummaries = "\u0000"
                val langs = listOf(PickOption(sameAsSummaries, tr("Same as AI summaries", "与 AI 摘要语言相同"))) + summaryLanguages().map { PickOption(it.first, it.second) }
                val current = s.digestLanguage ?: sameAsSummaries
                tile("Digest language", "精选摘要语言", langs.firstOrNull { it.value == current }?.label ?: current, icon = Icons.Outlined.Translate, onClick = launch {
                    pickOption(langs, current)?.let { ctrl.setDigestLanguage(it.takeIf { v -> v != sameAsSummaries }) }
                })
            }
            switch(
                "Daily notification", "每日通知",
                "Builds your digest around the time below and tells you it's ready", "在下方设定时间左右生成摘要并通知你",
                Icons.Outlined.Notifications, s.digestNotify,
            ) { on -> scope.launch { setDigestNotify(on) } }
            if (s.digestNotify) {
                tile("Time", "提醒时间", DigestNotifications.timeLabel(context, s.digestTime), icon = Icons.Outlined.Schedule, onClick = launch { pickDigestTime() })
            }
            val orders = DigestOrder.entries.filter { it != DigestOrder.AI || s.digestAi }
            val order = DigestOrder.of(s.digestOrder).let { if (it in orders) it else DigestOrder.NOTABLE }
            tile("Order by", "排序方式", order.label, icon = Icons.AutoMirrored.Rounded.Sort, onClick = launch {
                pickOption(orders.map { PickOption(it.ordinal, it.label, it.description) }, order.ordinal)?.let(ctrl::setDigestOrder)
            })
        }
        divider("digest")

        // ---------------------------------------------------------------- Read & hidden
        section("Read & hidden")
        // What counts as read and what it does, then what's kept out of your feeds.
        switch(
            "Track history", "记录浏览历史",
            if (s.dimRead) "Remember and dim viewed posts (local only)" else "Remember viewed posts (local only)",
            if (s.dimRead) "记住并淡化已查看的帖子（仅本地保存）" else "记住已查看的帖子（仅本地保存）",
            Icons.Outlined.Visibility, s.trackHistory, ctrl::setTrackHistory,
        )
        if (s.trackHistory) {
            switch(
                "Save search history", "保存搜索历史",
                "Keep your recent searches in Search (local only)", "在搜索页保留最近搜索词（仅本地保存）",
                Icons.Rounded.History, s.saveSearchHistory, ctrl::setSaveSearchHistory,
            )
            tile(
                "Dim read posts", "淡化已读帖子",
                when (s.readDim) {
                    ReadDim.OFF -> "Off: read posts look like new ones"
                    ReadDim.CARD -> "Whole card"
                    ReadDim.TEXT -> "Text only: titles and text fade, images stay bright"
                },
                when (s.readDim) {
                    ReadDim.OFF -> "关闭：已读帖子与新帖子外观相同"
                    ReadDim.CARD -> "整张卡片"
                    ReadDim.TEXT -> "仅文字：淡化标题与正文，图片保持明亮"
                },
                Icons.Outlined.Visibility,
                onClick = launch {
                    pickOption(
                        listOf(
                            PickOption(ReadDim.CARD, tr("Whole card", "整张卡片")),
                            PickOption(ReadDim.TEXT, tr("Text only", "仅文字"), tr("Images and videos stay bright", "图片和视频保持明亮")),
                            PickOption(ReadDim.OFF, tr("Off", "关闭"), tr("History is still kept", "仍保留历史记录")),
                        ),
                        s.readDim,
                    )?.let(ctrl::setReadDim)
                },
            )
        }
        // Nothing is marked read without history, so these would hide nothing new: one that's
        // on can still be turned off.
        val needsHistoryEn = "Needs history tracking turned on"
        val needsHistoryZh = "需要先开启“记录浏览历史”"
        switch(
            "Hide read posts", "隐藏已读帖子",
            if (s.trackHistory) "Skip posts you've already read when your front page, For You and custom feeds load or refresh" else needsHistoryEn,
            if (s.trackHistory) "首页、为你推荐和自定义订阅加载或刷新时跳过已读帖子" else needsHistoryZh,
            Icons.Outlined.VisibilityOff, s.hideReadPosts, if (s.trackHistory || s.hideReadPosts) ctrl::setHideReadPosts else null,
        )
        if (s.hideReadPosts) {
            switch(
                "Also in subreddits", "同时应用于社区",
                if (s.trackHistory) "Hide read posts when browsing a single subreddit too" else needsHistoryEn,
                if (s.trackHistory) "浏览单个社区时也隐藏已读帖子" else needsHistoryZh,
                Icons.Outlined.VisibilityOff, s.hideReadInSubreddits, if (s.trackHistory || s.hideReadInSubreddits) ctrl::setHideReadInSubreddits else null,
            )
        }
        switch(
            "Mark read as you scroll", "滚动时自动标为已读",
            if (s.trackHistory) "A post you scroll past counts as read" else needsHistoryEn,
            if (s.trackHistory) "划过的帖子将自动视为已读" else needsHistoryZh,
            Icons.Rounded.DoneAll, s.markReadOnScroll, if (s.trackHistory) ctrl::setMarkReadOnScroll else null,
        )
        switch(
            "Hide opened posts in \"For You\"", "在“为你推荐”中隐藏已打开的帖子",
            if (s.trackHistory) "Posts you've opened or marked read leave For You when it next loads. Off: they stay" else needsHistoryEn,
            if (s.trackHistory) "已打开或已读的帖子在下次加载“为你推荐”时不再出现；关闭则保留" else needsHistoryZh,
            Icons.Outlined.MarkEmailRead, s.autoHideReadForYou, if (s.trackHistory || s.autoHideReadForYou) ctrl::setAutoHideReadForYou else null,
        )
        divider("read-filters")
        tile(
            "Content filters", "内容过滤",
            "Hide posts by keyword, domain, flair or subreddit", "按关键词、域名、标签或社区隐藏帖子",
            Icons.Outlined.FilterAlt,
        ) {
            nav.push(Route.ContentFilters)
        }
        tile(
            "Hide posts for", "隐藏帖子时长",
            "Posts you hide stay out of every feed for ${dayLabelEn(s.hiddenPostDays)}",
            "被隐藏的帖子将在 ${dayLabelZh(s.hiddenPostDays)}内不会出现在任何信息流中",
            Icons.Outlined.VisibilityOff,
            onClick = launch {
                pickOption(listOf(1, 3, 7, 30, 90).map { PickOption(it, dayLabel(it)) }, s.hiddenPostDays)
                    ?.let(ctrl::setHiddenPostDays)
            },
        )
        tile(
            "Hidden subreddits", "已隐藏的社区",
            "Hidden from your front page for 7 days" + (if (hiddenSubs.isEmpty()) " · none now" else " · ${hiddenSubs.size} now"),
            "从首页隐藏 7 天" + (if (hiddenSubs.isEmpty()) " · 当前无" else " · 当前 ${hiddenSubs.size} 个"),
            Icons.Rounded.DoNotDisturbOn,
        ) { showHiddenSubsDialog() }
        // Content filters' switch, here too: beside the blur is where people look for it (#94).
        switch(
            "Hide NSFW posts", "隐藏 NSFW 帖子",
            "Remove them from feeds instead of blurring", "直接从信息流中移除，而非模糊处理",
            Icons.Rounded.NoAdultContent, filters.hideNsfw, app.contentFilters::setHideNsfw,
        )
        if (filters.hideNsfw) {
            switch(
                "Also in search", "同时应用于搜索",
                "Hide NSFW posts and communities from search results too", "同时在搜索结果中隐藏 NSFW 帖子和社区",
                Icons.Rounded.NoAdultContent, filters.hideNsfwInSearch, app.contentFilters::setHideNsfwInSearch,
            )
            switch(
                "Also in communities and custom feeds", "同时应用于社区和自定义订阅",
                "Hide NSFW posts on a community's or custom feed's own page too. Off: only in Home's feeds",
                "同时在社区或自定义订阅页面隐藏 NSFW 帖子。关闭时仅影响首页信息流",
                Icons.Rounded.NoAdultContent, filters.hideNsfwInCommunities, app.contentFilters::setHideNsfwInCommunities,
            )
        }
        divider("read")

        // ---------------------------------------------------------------- Appearance
        section("Appearance")
        // Every choice is made right here, not in a sheet or on another page. A group's
        // Preview opens the sample with that group's options under it (#288): try them there.
        // Ordered by how much each changes a post: layout, colour, text, then the rest.
        val previewable = @Composable { key: String, title: String ->
            SettingsSubheading(title, onPreview = { previewGroup = key })
        }
        add(Entry("d:sub-layout", null) { previewable("d:sub-layout", tr("Layout", "布局")) })
        // How posts look in feeds.
        add(Entry("t:Post display", "Post display ${s.postDisplay.label} layout cards compact calm mini classic default 帖子布局 卡片 紧凑 简洁 迷你 经典 默认") {
            InlineChoice(tr("Post layout", "帖子布局"), null, PostDisplay.entries.map { Choice(it, it.label, it.icon) }, s.postDisplay, onSelect = ctrl::setPostDisplay)
        })
        // Mini cards only (#389): the thumbnail leads, and the buttons slim down, as in Sync.
        if (s.postDisplay == PostDisplay.MINI) switch(
            "Thumbnail on the left", "缩略图居左",
            "Mini cards: the picture before the title, and smaller buttons", "迷你卡片：图片显示在标题左侧，按钮更紧凑",
            Icons.AutoMirrored.Rounded.ViewList, s.miniThumbLeft, ctrl::setMiniThumbLeft,
        )
        // How round posts' cards and media are (#283).
        add(Entry("t:Corner roundness", "Corner roundness ${s.cornerRoundness.label} round medium small square corners 圆角 大小 方形") {
            InlineChoice(tr("Corner roundness", "圆角大小"), null, CornerRoundness.entries.map { Choice(it, it.label) }, s.cornerRoundness, onSelect = ctrl::setCornerRoundness)
        })
        // Icon, its first letter, or nothing (#343): Hidden drops the circle and the name moves left.
        add(Entry("t:Subreddit icons", "Subreddit icons community icon letter hidden hide posts 社区图标 首字母 隐藏") {
            val current = if (s.subredditIconsHidden) 2 else if (s.subredditIcons) 0 else 1
            InlineChoice(
                tr("Subreddit icons", "社区图标"), null,
                listOf(Choice(0, tr("Icon", "图标")), Choice(1, tr("Letter", "首字母")), Choice(2, tr("Hidden", "隐藏"))), current,
                subtitle = when (current) {
                    0 -> tr("Each community's icon on posts", "在帖子上显示各社区的图标")
                    1 -> tr("The community's first letter instead of its icon", "使用社区首字母代替图标")
                    else -> tr("No icon on posts or the post page; the name moves left", "在帖子与详情页隐藏图标，名称左移")
                },
                onSelect = { v ->
                    ctrl.setSubredditIconsHidden(v == 2)
                    if (v != 2) ctrl.setSubredditIcons(v == 0)
                },
            )
        })
        // Post flair (#359): off drops the flair chips from posts and the post page. The NSFW
        // and Spoiler labels aren't flair and stay (an "OC" flair is flair, and goes).
        switch(
            "Post flair", "帖子标签",
            "The community's flair chip on posts and the post page. Off: hidden (NSFW and Spoiler labels stay)",
            "在帖子列表与详情页显示社区标签。关闭后隐藏（NSFW 和剧透标签仍保留）",
            Icons.Rounded.Sell, s.postFlairs, ctrl::setPostFlairs,
        )
        if (!s.subredditIconsHidden) switch(
            "Poster's picture on posts", "在帖子上显示作者头像",
            "A small profile picture on the community's icon. One more Reddit request per page of posts",
            "在社区图标旁叠加作者小头像（每页会额外发起一次 Reddit 请求）",
            Icons.Rounded.AccountCircle, s.postAvatars, ctrl::setPostAvatars,
        )
        switch(
            "r/ and u/ before names", "名称前显示 r/ 和 u/",
            "Show \"r/pics\" and \"u/name\" on posts, comments and lists. Off: just \"pics\" and \"name\"",
            "在帖子、评论和列表中显示“r/pics”和“u/name”。关闭后仅显示“pics”和“name”",
            Icons.Rounded.Tag, s.subredditPrefix, ctrl::setSubredditPrefix,
        )
        // How much of a post's text feeds show (#186).
        add(Entry("t:Post text in feeds", "Post text in feeds layout's default 2 or 3 lines 5 lines 10 lines 信息流正文行数 默认 5行 10行") {
            InlineChoice(
                tr("Post text in feeds", "信息流正文行数"), null,
                listOf(Choice(0, tr("Default", "默认")), Choice(5, tr("5 lines", "5 行")), Choice(10, tr("10 lines", "10 行"))), s.postTextLines,
                subtitle = tr("Default: the layout's 2 or 3 lines", "默认：遵循当前布局的 2 或 3 行"), onSelect = ctrl::setPostTextLines,
            )
        })
        // On posts and the post page alike, and in the Layout preview (#427). Was under Media,
        // for feeds only.
        switch(
            "Gallery carousel", "多图轮播预览",
            "Galleries show a big image with the next ones beside it, on posts and the post page. Off: one image at a time",
            "在帖子和详情页中以大图配侧边预览的方式展示图集。关闭后每次仅显示一张图片",
            Icons.Rounded.ViewCarousel, s.feedGalleryCarousel, ctrl::setFeedGalleryCarousel,
        )
        // Light / dark, AMOLED, wallpaper colours, the accent and the palette style (#114):
        // the Theme & colours page's controls, each a row of its own like the rest (#375).
        add(Entry("d:sub-colour", null) { previewable("d:sub-colour", tr("Colour", "颜色")) })
        add(Entry("t:Mode", "Theme & colours ${themeSummary(s)} mode dark light system 主题 颜色 模式 深色 浅色 跟随系统") {
            InlineChoice(
                tr("Mode", "模式"), null,
                listOf(Choice(ThemeMode.SYSTEM, tr("System", "跟随系统")), Choice(ThemeMode.LIGHT, tr("Light", "浅色")), Choice(ThemeMode.DARK, tr("Dark", "深色"))),
                s.themeMode, onSelect = ctrl::setThemeMode,
            )
        })
        switch("AMOLED black", "AMOLED 纯黑", AMOLED_SUBTITLE, "深色模式下使用纯黑背景", Icons.Rounded.DarkMode, s.amoled, ctrl::setAmoled)
        switch("Different colours in dark mode", "深色模式使用独立配色", SEPARATE_DARK_SUBTITLE, "单独设置深色模式配色，例如浅色用壁纸取色，深色用单色风格", Icons.Rounded.Contrast, s.separateDarkColors, ctrl::setSeparateDarkColors)
        val colourTarget = colourTarget(editingDarkColours)
        // With "Different colours in dark mode", the rows after it set the mode picked here.
        if (s.separateDarkColors) add(Entry("t:Colours for", "Colours for light mode dark mode 配色对象 浅色模式 深色模式") {
            InlineChoice(
                tr("Colours for", "当前编辑配色"), null,
                listOf(Choice(false, tr("Light mode", "浅色模式")), Choice(true, tr("Dark mode", "深色模式"))), colourTarget.editing,
                subtitle = tr("The rows below set this mode's colours", "下方选项将调整该模式的配色"), onSelect = { editingDarkColours.value = it },
            )
        })
        switch("Wallpaper colours", "壁纸取色", WALLPAPER_SUBTITLE, "从系统壁纸中提取配色", Icons.Rounded.Wallpaper, colourTarget.choice.useDynamicColor, colourTarget.setDynamic)
        if (!colourTarget.choice.useDynamicColor) add(Entry("x:themeAccent", "Accent colour color custom hex 强调色 自定义 颜色") {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(colourTarget.accentHeading, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(10.dp))
                ThemeAccentSwatches(editingDarkColours)
            }
        })
        add(Entry("x:themePalette", "Palette style tonal spot vibrant expressive fruit salad rainbow neutral monochrome 配色风格 调色板 单色 中性 鲜艳") {
            Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
                Text(colourTarget.paletteHeading, style = MaterialTheme.typography.bodyLarge)
                ThemePaletteRow(editingDarkColours)
            }
        })
        add(Entry("d:sub-text", null) { previewable("d:sub-text", tr("Text", "文字")) })
        add(Entry("t:App font", "App font ${s.appFont.label} ${AppFont.entries.joinToString(" ") { it.label }} 应用字体 字体") {
            InlineChoice(tr("App font", "应用字体"), Icons.Rounded.FontDownload, AppFont.entries.map { Choice(it, it.label) }, s.appFont, subtitle = s.appFont.description, onSelect = ctrl::setAppFont)
        })
        // One weight for post titles on cards and the post page (#378), or each style's own.
        add(Entry("t:Post titles", "Post titles title weight bold regular font weight post page header 帖子标题 粗体 常规 字重") {
            InlineChoice(
                tr("Post title weight", "帖子标题字重"), Icons.Rounded.FormatBold,
                listOf(Choice(0, tr("Style's own", "跟随样式")), Choice(1, tr("Bold", "粗体")), Choice(2, tr("Regular", "常规"))), s.postTitleWeight,
                subtitle = when (s.postTitleWeight) {
                    1 -> tr("Bold on cards and the post page alike", "卡片与详情页标题均使用粗体")
                    2 -> tr("Regular on cards and the post page alike", "卡片与详情页标题均使用常规字重")
                    else -> tr("As each style draws them: bold on cards; Calm's post page in regular", "遵循各样式默认设置：卡片为粗体，简洁样式详情页为常规")
                },
                onSelect = ctrl::setPostTitleWeight,
            )
        })
        tile("Font size", "字号大小", "${(s.textScale * 100).roundToInt()}% of normal", "标准大小的 ${(s.textScale * 100).roundToInt()}%", Icons.Rounded.FormatSize)
        // Found with its tile: a search for "font size" shows the slider too.
        add(Entry("fontSlider", "Font size 字号大小 ${(s.textScale * 100).roundToInt()}% of normal") {
            val sliderInteraction = remember { MutableInteractionSource() }
            val sliderState = remember { SliderState(s.textScale.toFloat(), 11, 0.8f..1.4f) }
            LaunchedEffect(s.textScale) { sliderState.value = s.textScale.toFloat() }
            Row(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("A", fontSize = 13.sp)
                Slider(
                    state = sliderState,
                    onValueChange = { ctrl.setTextScale((it * 20).roundToInt() / 20.0) },
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    interactionSource = sliderInteraction,
                    // The percentage floats over the thumb while dragging, as in Flutter.
                    thumb = {
                        Label(
                            label = { PlainTooltip { Text("${(s.textScale * 100).roundToInt()}%") } },
                            interactionSource = sliderInteraction,
                        ) { SliderDefaults.Thumb(sliderInteraction) }
                    },
                )
                Text("A", fontSize = 22.sp)
            }
        })
        add(Entry("fontPreview", null) {
            Text(
                tr("The quick brown fox jumps over the lazy dog.", "敏捷的棕色狐狸跃过懒惰的小狗。The quick brown fox."),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            )
        })
        // #234: titles, post text and comments each on top of the app's size.
        add(Entry("t:Post titles size", "Post titles text size font bigger smaller 帖子标题字号 字体 大小") {
            TextScaleRow(tr("Post titles", "帖子标题"), s.titleTextScale, ctrl::setTitleTextScale)
        })
        // #342: the post page draws its title much bigger than a card does; this sizes it on its own.
        add(Entry("t:Post page title size", "Post page title header comments view text size font bigger smaller 详情页标题字号 字体 大小") {
            TextScaleRow(tr("Post page title", "详情页标题"), s.postPageTitleTextScale, ctrl::setPostPageTitleTextScale, 0.6f..1.4f)
        })
        add(Entry("t:Post text size", "Post text body description text size font bigger smaller 帖子正文字号 字体 大小") {
            TextScaleRow(tr("Post text", "帖子正文"), s.postTextScale, ctrl::setPostTextScale)
        })
        val defaultSizes = s.textScale == 1.0 && s.titleTextScale == 1.0 && s.postTextScale == 1.0 && s.commentTextScale == 1.0 && s.postPageTitleTextScale == 1.0
        tile(
            "Reset text sizes", "重置字号",
            if (defaultSizes) "All at their normal size" else "The app's, titles', post text's and comments' back to normal",
            if (defaultSizes) "当前均为默认大小" else "将应用、标题、正文和评论字号恢复为默认",
            Icons.Rounded.RestartAlt,
            enabled = !defaultSizes,
            onClick = ctrl::resetTextScales,
        )
        // Its preview is a sample thread.
        add(Entry("d:sub-comments", null) { previewable("d:sub-comments", tr("Comments", "评论")) })
        add(Entry("t:Comments size", "Comments text size font bigger smaller 评论字号 字体 大小") {
            TextScaleRow(tr("Comment body", "评论正文"), s.commentTextScale, ctrl::setCommentTextScale)
        })
        // How comments look, with their sample thread (#400): moved here from Posts & comments.
        add(Entry("t:Comment style", "Comment style ${s.commentStyle.label} same as posts cards calm comments 评论样式 卡片 简洁") {
            InlineChoice(tr("Comment style", "评论样式"), null, CommentStyle.entries.map { Choice(it, it.label) }, s.commentStyle, onSelect = ctrl::setCommentStyle)
        })
        // How round comments' cards and Calm thread containers are, in every comment style (#331),
        // with Comments so its sample thread shows it (#349).
        add(Entry("t:Comment corner roundness", "Comment corner roundness ${s.commentCornerRoundness.label} round medium small square corners comments 评论圆角") {
            InlineChoice(tr("Comment corner roundness", "评论圆角大小"), null, CornerRoundness.entries.map { Choice(it, it.label) }, s.commentCornerRoundness, onSelect = ctrl::setCommentCornerRoundness)
        })
        // Pictures, the initial, or nothing beside commenters' names (#364, #369):
        // with Comments, a looks setting, so its sample thread shows it (#373).
        add(Entry("t:Profile pictures in comments", "Profile pictures in comments avatar initials none hide commenters 评论头像 首字母 隐藏") {
            val current = if (s.commentAvatarsHidden) 2 else if (s.commentAvatars) 0 else 1
            InlineChoice(
                tr("Profile pictures in comments", "评论区头像"), null,
                listOf(Choice(0, tr("Pictures", "头像")), Choice(1, tr("Initials", "首字母")), Choice(2, tr("None", "无"))), current,
                subtitle = when (current) {
                    0 -> tr("Commenters' profile pictures beside their names. A few more Reddit requests per thread", "在评论者名称旁显示头像（每个帖子会额外发起几次 Reddit 请求）")
                    1 -> tr("The commenter's initial in a coloured circle instead of their picture", "使用彩色圆圈中的首字母代替头像")
                    else -> tr("Nothing beside commenters' names; the name moves left", "评论者名称旁不显示图标，名称左移")
                },
                onSelect = { v ->
                    ctrl.setCommentAvatarsHidden(v == 2)
                    if (v != 2) ctrl.setCommentAvatars(v == 0)
                },
            )
        })
        // Glow (and on the thread's post too), the edge line it replaced, or nothing (#141);
        // was "Mark what you voted on" (#400).
        add(Entry("t:Vote indicator", "Vote indicator mark what you voted on glow edge line off upvote downvote 投票指示 发光 边线 赞同 反对") {
            val current = if (!s.voteEdge) 0 else if (s.voteGlow) 1 else 2
            InlineChoice(
                tr("Vote indicator", "投票指示"), null,
                listOf(Choice(1, tr("Glow", "发光")), Choice(2, tr("Edge line", "边线")), Choice(0, tr("Off", "关闭"))), current,
                subtitle = when (current) {
                    1 -> tr("A soft glow in the vote's color on what you voted on, the post too", "在你投票过的评论及帖子上显示对应颜色的柔和光晕")
                    2 -> tr("A line in the vote's color down the comment's side", "在评论侧边显示对应投票颜色的竖线")
                    else -> tr("Nothing marks what you voted on", "不特别标记已投票内容")
                },
                onSelect = { v ->
                    ctrl.setVoteEdge(v != 0)
                    if (v != 0) ctrl.setVoteGlow(v == 1)
                },
            )
        })
        switch(
            "Comment buttons only on tap", "点击评论才显示操作按钮",
            if (s.tapToCollapse) "Vote, Reply and the rest show when you long-press a comment; the score stays by its time"
            else "Vote, Reply and the rest show when you tap a comment; the score stays by its time",
            if (s.tapToCollapse) "长按评论时显示投票、回复等操作按钮；分数仍保留在时间旁"
            else "点击评论时显示投票、回复等操作按钮；分数仍保留在时间旁",
            Icons.Rounded.TouchApp, s.commentButtonsOnTap, ctrl::setCommentButtonsOnTap,
        )
        // …and theirs the floating chips.
        add(Entry("d:sub-chips", null) { previewable("d:sub-chips", tr("Floating filter chips", "悬浮筛选标签")) })
        switch(
            "Floating filter chips", "悬浮筛选标签",
            "On Home, subreddits and custom feeds, show the chips under the top bar when you scroll back up",
            "在首页、社区和自定义订阅中，向上滑动时在顶部栏下方显示筛选标签",
            Icons.Rounded.FilterList, s.floatingChips, ctrl::setFloatingChips,
        )
        if (s.floatingChips) {
            // #91: the solid top-bar background of 2.0.58, or the outlined chips over the posts as before.
            add(Entry("t:Floating chips background", "Floating chips background transparent solid 悬浮标签背景 透明 实色") {
                InlineChoice(
                    tr("Floating chips background", "悬浮标签背景"), null,
                    listOf(Choice(false, tr("Transparent", "透明")), Choice(true, tr("Solid", "实色"))), s.floatingChipsSolid,
                    subtitle = if (s.floatingChipsSolid) tr("On the top bar's background", "随顶部栏背景显示") else tr("Just the outlined chips, over the posts", "仅显示描边标签并悬浮在帖子上方"),
                    onSelect = ctrl::setFloatingChipsSolid,
                )
            })
        }
        // What a preview can't show, last: no Preview here.
        add(Entry("d:sub-other", null) { SettingsSubheading(tr("Other", "其他")) })
        add(Entry("t:Language", "Language 语言 简体中文 English locale") {
            InlineChoice(
                tr("Language", "语言"), Icons.Rounded.Language,
                AppLanguage.entries.map { Choice(it, it.displayLabel) },
                L10n.language,
                subtitle = tr("App interface language", "应用界面语言"),
                onSelect = { picked ->
                    ctrl.setAppLanguage(picked.tag)
                    L10n.apply(context, picked)
                },
            )
        })
        // A sheet that doesn't leave the page; the launcher icon isn't in the preview.
        add(Entry("appIcon", "App icon launcher home screen colour 应用图标 桌面图标") {
            val current = AppIcon.parse(s.appIcon)
            SettingTile(tr("App icon", "应用图标"), current.label, onClick = {
                scope.launch {
                    val picked = pickAppIcon(current) ?: return@launch
                    if (picked == current) return@launch
                    ctrl.setAppIcon(picked.key)
                    AppIcon.apply(context, picked)
                    nav.showSnackbar(tr("App icon changed. Your home screen can take a few seconds to update.", "应用图标已更换，桌面可能需要几秒钟更新。"))
                }
            }, leading = { AppIconPreview(current, 24.dp) })
        })
        switch(
            "u/ before your name in the side bar", "侧边栏用户名显示 u/ 前缀",
            "Show \"u/you\" at the top of the side bar. Off: just \"you\"",
            "在侧边栏顶部显示“u/用户名”。关闭后仅显示用户名",
            Icons.Rounded.AlternateEmail, s.sideBarUserPrefix, ctrl::setSideBarUserPrefix,
        )
        divider("appearance")

        // ---------------------------------------------------------------- Navigation
        section("Navigation")
        // Bottom bar or side bar, the tabs, and the top bar.
        tile("Navigation", "导航样式", navStylePair(s.navStyle).first, icon = Icons.Rounded.Menu, onClick = launch {
            pickOption((0..2).map { i -> val (l, d) = navStylePair(i); PickOption(i, l, d) }, s.navStyle)?.let(ctrl::setNavStyle)
        })
        if (s.navStyle != 0) {
            tile(
                "Side bar entries", "侧边栏项目",
                s.sideBarItems.filter { it.shown }.joinToString { it.item.label },
                icon = Icons.Rounded.Reorder,
                onClick = ::showSideBarItems,
            )
        }
        tile(
            "Explore sections", "探索版块",
            s.exploreSections.filter { it.shown }.joinToString { it.section.label },
            icon = Icons.Rounded.Explore,
            onClick = ::showExploreSections,
        )
        switch(
            "Inbox in Profile", "收件箱移至个人页",
            "An envelope at the top of Profile shows Inbox right there, instead of Inbox being a tab",
            "在个人页顶部显示信封图标打开收件箱，不再占用底部标签页",
            Icons.Rounded.MailOutline, s.inboxInProfile, ctrl::setInboxInProfile,
        )
        switch(
            "Saved tab in Profile", "个人页显示收藏标签",
            "Off: your saved posts and comments open only from their own page",
            "关闭后，收藏的帖子和评论仅能从独立页面打开",
            Icons.Outlined.BookmarkBorder, s.savedInProfile, ctrl::setSavedInProfile,
        )
        if (s.navStyle != 1) {
            switch(
                "Bottom bar labels", "底部栏文字标签",
                "Show text labels under the navigation icons", "在底部导航图标下方显示文字标签",
                Icons.AutoMirrored.Outlined.Label, s.navLabels, ctrl::setNavLabels,
            )
            switch(
                "Bottom bar outline", "底部栏描边",
                "A thin outline around the bottom bar. Off: just its shadow, Material 3 style",
                "在底部导航栏周围显示细描边。关闭后仅保留 Material 3 风格阴影",
                Icons.Rounded.CropFree, s.navOutline, ctrl::setNavOutline,
            )
        }
        switch(
            "Back scrolls Home to top", "返回键将首页滚动至顶部",
            "On the Home tab, back scrolls the feed to the top", "在首页按返回键时，先将信息流滚动到顶部",
            Icons.Rounded.VerticalAlignTop, s.backScrollsToTop, ctrl::setBackScrollsToTop,
        )
        switch(
            "Back leaves the app", "返回键退出应用",
            "On the Home tab, once there's nothing else for back to do. Off: back never leaves the app",
            "在首页无其他可返回操作时允许退出应用。关闭后返回键不会退出应用",
            Icons.AutoMirrored.Rounded.ExitToApp, s.backLeavesApp, ctrl::setBackLeavesApp,
        )
        divider("navigation-bar")
        tile("Top bar", "顶部栏", s.topBarMode.label, icon = Icons.Rounded.ViewHeadline, onClick = launch {
            pickOption(TopBarMode.entries.map { PickOption(it, it.label, it.description) }, s.topBarMode)
                ?.let(ctrl::setTopBarMode)
        })
        if (s.topBarMode == TopBarMode.EXPANDABLE) {
            tile("Header height", "顶栏高度", s.headerHeight.label, icon = Icons.Rounded.Height, onClick = launch {
                pickOption(HeaderHeight.entries.map { PickOption(it, it.label, it.description) }, s.headerHeight)
                    ?.let(ctrl::setHeaderHeight)
            })
        }
        if (s.topBarMode == TopBarMode.FULL) {
            switch(
                "New post in the top bar", "顶部栏显示发帖按钮",
                "A New post button beside your profile picture", "在头像旁显示新建帖子按钮",
                Icons.Outlined.PostAdd, s.fullBarNewPost, ctrl::setFullBarNewPost,
            )
        }
        tile(
            "Top bar menu", "顶部栏菜单",
            "Choose and order the buttons in the menu " + if (s.topBarMode == TopBarMode.EXPANDABLE) "⋯ opens" else "your profile picture opens",
            "选择并排序点击" + (if (s.topBarMode == TopBarMode.EXPANDABLE) " ⋯ " else "头像") + "时打开的菜单按钮",
            Icons.Rounded.Tune,
        ) { showTopBarMenuSettings(s.topBarMode) }
        tile("Floating button on Home", "首页悬浮按钮", s.homeFab.label, icon = Icons.Rounded.Edit, onClick = launch {
            pickOption(HomeFab.entries.map { PickOption(it, it.label) }, s.homeFab)?.let(ctrl::setHomeFab)
        })
        // Subreddits' own button, or Home's (#300). -1 is "Same as Home" (null is a dismissed picker).
        tile(
            "Floating button in subreddits", "社区悬浮按钮",
            s.subredditFab?.label ?: "Same as Home (${s.homeFab.label})",
            s.subredditFab?.label ?: "与首页相同（${s.homeFab.label}）",
            Icons.Rounded.Edit,
            onClick = launch {
                pickOption(
                    listOf(PickOption(-1, tr("Same as Home", "与首页相同"), s.homeFab.label)) + HomeFab.entries.map { PickOption(it.ordinal, it.label) },
                    s.subredditFab?.ordinal ?: -1,
                )?.let { ctrl.setSubredditFab(HomeFab.entries.getOrNull(it)) }
            },
        )
        switch(
            "Hide the floating button while scrolling", "滚动时隐藏悬浮按钮",
            "It slips away as you scroll down and comes back on the way up, instead of just folding",
            "向下滚动时自动隐藏悬浮按钮，向上滚动时重新显示",
            Icons.Rounded.UnfoldLess, s.fabHideOnScroll, ctrl::setFabHideOnScroll,
        )
        divider("navigation")

        // ---------------------------------------------------------------- Posts & comments
        section("Posts & comments")
        tile(
            "Default comment sort", "默认评论排序",
            COMMENT_SORTS.firstOrNull { it.first == s.defaultCommentSort }?.second ?: s.defaultCommentSort,
            icon = Icons.Outlined.Forum,
            onClick = launch {
                pickOption(COMMENT_SORTS.map { PickOption(it.first, it.second) }, s.defaultCommentSort)
                    ?.let(ctrl::setDefaultCommentSort)
            },
        )
        switch(
            "Join button on posts", "帖子显示加入按钮",
            "The + / ✓ at the top of a post: + joins its community, ✓ leaves it",
            "在帖子顶部显示 + / ✓：点击 + 加入社区，点击 ✓ 退出",
            Icons.Rounded.GroupAdd, s.postJoinButton, ctrl::setPostJoinButton,
        )
        switch(
            "Tap a comment to collapse it", "点击评论以折叠",
            "Otherwise long-press. Comment text can't be selected while this is on",
            "关闭后改为长按折叠。开启时无法直接选中评论文字",
            Icons.Rounded.UnfoldLess, s.tapToCollapse, ctrl::setTapToCollapse,
        )
        switch(
            "Collapse only the replies", "仅折叠子回复",
            "Collapsing a comment keeps its own text and hides its replies",
            "折叠评论时保留该评论本身内容，仅隐藏其回复",
            Icons.Rounded.UnfoldLess, s.collapseRepliesOnly, ctrl::setCollapseRepliesOnly,
        )
        tile(
            "Collapse low-scoring comments", "折叠低分评论",
            s.collapseBelowScore?.let { "Comments below $it points start collapsed" } ?: "Off",
            s.collapseBelowScore?.let { "低于 $it 分的评论默认折叠" } ?: "关闭",
            Icons.Rounded.UnfoldLess,
            onClick = launch {
                val choices = listOf<Int?>(null, 1, 0, -5, -10)
                pickOption(
                    choices.map { PickOption(it ?: Int.MIN_VALUE, if (it == null) tr("Off", "关闭") else tr("Below $it points", "低于 $it 分")) },
                    s.collapseBelowScore ?: Int.MIN_VALUE,
                )?.let { ctrl.setCollapseBelowScore(it.takeIf { v -> v != Int.MIN_VALUE }) }
            },
        )
        // Collapsing AutoModerator and pinned bots (#202): here only, with the other collapse
        // options (it was also in Content filters, which read as a second, different switch).
        switch(
            "Collapse AutoModerator and pinned comments", "折叠 AutoModerator 和置顶评论",
            "Start AutoModerator's comments, and every pinned comment (bots', mods' notes), collapsed",
            "默认折叠 AutoModerator 以及所有置顶评论（如机器人提示、版主公告）",
            Icons.Outlined.SmartToy, filters.collapseAutoMod, app.contentFilters::setCollapseAutoMod,
        )
        switch(
            "Open threads collapsed", "打开帖子时默认折叠评论",
            "Top-level comments show without their replies, each with a \"Show replies\" button",
            "顶级评论默认不展开回复，并显示“显示回复”按钮",
            Icons.Rounded.UnfoldLess, s.collapseTopLevel, ctrl::setCollapseTopLevel,
        )
        switch(
            "Volume keys move between comments", "使用音量键切换评论",
            "In a thread, volume down goes to the next top-level comment, volume up to the previous",
            "在帖子内按音量减键跳转到下一条顶级评论，按音量加键返回上一条",
            Icons.AutoMirrored.Rounded.VolumeUp, s.volumeKeyNavigation, ctrl::setVolumeKeyNavigation,
        )
        switch("Swipe actions", "滑动操作", "Swipe posts and comments sideways", "左右滑动帖子和评论以执行快捷操作", Icons.Rounded.Swipe, s.swipeActions, ctrl::setSwipeActions)
        if (s.swipeActions) {
            tile(
                "Customize swipes", "自定义滑动操作",
                "Posts: ${s.swipePostStart.label} / ${s.swipePostEnd.label} · Comments: ${s.swipeCommentStart.label} / ${s.swipeCommentEnd.label}",
                "帖子：${s.swipePostStart.label} / ${s.swipePostEnd.label} · 评论：${s.swipeCommentStart.label} / ${s.swipeCommentEnd.label}",
                leadingSpacer = true,
            ) { showSwipeSettings() }
        }
        switch(
            "Open links inside the app", "在应用内打开链接",
            "Web links open in an in-app browser tab instead of your browser app",
            "使用应用内浏览器打开网页链接，而非跳转到外部浏览器",
            Icons.Rounded.OpenInBrowser, s.inAppBrowser, ctrl::setInAppBrowser,
        )
        // Android's "Open by default" page for Ilay: where its links are turned on.
        tile(
            "Open reddit links in Ilay", "使用 Ilay 打开 Reddit 链接",
            "Reddit links can open in Ilay from Android's \"Open with\" chooser. Tap to make Ilay their default: turn on its links under Open by default.",
            "点击前往系统设置，在“默认打开”中启用支持链接，即可默认使用 Ilay 打开 Reddit 链接。",
            Icons.Rounded.Link,
        ) {
            runCatching {
                context.startActivity(
                    Intent(android.provider.Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS, Uri.fromParts("package", context.packageName, null)),
                )
            }.onFailure { nav.showSnackbar(tr("Couldn't open Android's settings: ${it.message}", "无法打开系统设置：${it.message}")) }
        }
        divider("posts-threads")
        // The floating buttons in a thread.
        tile("Floating button in threads", "帖子内悬浮按钮", s.threadFab.label, icon = Icons.Outlined.ModeComment, onClick = launch {
            pickOption(ThreadFab.entries.map { PickOption(it, it.label) }, s.threadFab)?.let(ctrl::setThreadFab)
        })
        if (s.threadFab != ThreadFab.OFF) switch(
            "Expand thread button on scroll", "帖子悬浮按钮随滑动展开",
            "Off: keep it as a compact icon button without text labels",
            "关闭后始终保持纯图标紧凑样式，不再随上下滑动展开文字",
            Icons.Rounded.UnfoldLess, s.threadFabExpand, ctrl::setThreadFabExpand,
        )
        tile("Thread buttons position", "帖子按钮位置", s.threadFabPosition.label, icon = Icons.Rounded.KeyboardArrowDown, onClick = launch {
            pickOption(ThreadFabPosition.entries.map { PickOption(it, it.label) }, s.threadFabPosition)?.let(ctrl::setThreadFabPosition)
        })
        switch(
            "AI summarize button in threads", "帖子内 AI 总结按钮",
            "Show the summarize button (sparkles icon) in the floating thread toolbar",
            "在帖子悬浮工具栏中显示 AI 总结按钮（星光图标）",
            Icons.Rounded.AutoAwesome, s.threadAiSummarize, ctrl::setThreadAiSummarize,
        )
        switch(
            "AI ask button in threads", "帖子内 AI 提问按钮",
            "Show the ask button (chat icon) in the floating thread toolbar",
            "在帖子悬浮工具栏中显示围绕此帖提问按钮（气泡图标）",
            Icons.Outlined.Forum, s.threadAiAsk, ctrl::setThreadAiAsk,
        )
        switch(
            "Comment collapse/expand buttons", "评论区折叠/展开按钮",
            "Show the Collapse and Expand buttons on comments. Off: tap, long-press or swipe to toggle",
            "在评论上显示「折叠」和「展开」按钮；关闭后仍可通过点击、长按或滑动来切换",
            Icons.Rounded.UnfoldLess, s.commentCollapseButtons, ctrl::setCommentCollapseButtons,
        )
        switch(
            "Next comment button", "下一条评论按钮",
            "Jump to the next top-level comment in threads (long-press: the previous one)",
            "在帖子内跳转到下一条顶级评论（长按返回上一条）",
            Icons.Rounded.KeyboardArrowDown, s.threadJumpNext, ctrl::setThreadJumpNext,
        )
        switch(
            "Hide thread buttons while scrolling", "滚动时隐藏帖子按钮",
            "They step aside while your finger scrolls a thread and come back when it stops",
            "滑动浏览帖子时自动隐藏操作按钮，停止滚动后重新显示",
            Icons.Rounded.UnfoldLess, s.threadButtonsHideOnScroll, ctrl::setThreadButtonsHideOnScroll,
        )
        switch(
            "Reopen threads where you left off", "恢复上次阅读位置",
            "A thread you read before opens at the comment you were on, with Top to go back up",
            "重新打开已读帖子时跳转至上次阅读的评论位置，并提供回到顶部按钮",
            Icons.Rounded.History, s.resumeThreads, ctrl::setResumeThreads,
        )
        switch(
            "OP's comments button", "作者评论跳转按钮",
            "Show a button in threads to jump between comments by the original poster",
            "在帖子内显示按钮，用于在楼主（OP）的评论之间跳转",
            Icons.Rounded.RecordVoiceOver, s.threadJumpOp, ctrl::setThreadJumpOp,
        )
        switch(
            "Your comments button", "我的评论跳转按钮",
            "Show a button in threads to jump between your own comments",
            "在帖子内显示按钮，用于在你自己的评论之间跳转",
            Icons.Rounded.Person, s.threadJumpMine, ctrl::setThreadJumpMine,
        )
        switch(
            "New comments button", "新评论跳转按钮",
            "In a thread you've read before, the \"X new\" button that steps through the comments added since",
            "在已读过的帖子中显示“X 条新评论”按钮，用于逐条浏览新增评论",
            Icons.Rounded.FiberNew, s.threadJumpNew, ctrl::setThreadJumpNew,
        )
        switch(
            "OP and NEW badges", "OP 与 NEW 标记",
            "Beside commenters' names: the post's author, and a dot on comments added since your last visit",
            "在评论者名称旁标记楼主（OP）以及上次访问后的新增评论",
            Icons.Outlined.Label, s.commentBadges, ctrl::setCommentBadges,
        )
        switch(
            "User flairs in comments", "评论区显示用户标签",
            "A commenter's flair in that community, beside their name",
            "在评论者名称旁显示其在该社区的标签",
            Icons.Outlined.Sell, s.userFlairsComments, ctrl::setUserFlairsComments,
        )
        switch(
            "User flairs on posts", "帖子显示用户标签",
            "The poster's flair beside their name, on post cards and the post page",
            "在帖子卡片和详情页的作者名称旁显示其标签",
            Icons.Outlined.Sell, s.userFlairsPosts, ctrl::setUserFlairsPosts,
        )
        divider("posts")

        // ---------------------------------------------------------------- Media
        section("Media")
        // Off, on Wi-Fi only, or always: the old switch plus the network (Reddit feedback).
        val autoplay = autoplayMode(s.autoplayMedia, s.autoplayWifiOnly)
        tile(
            "Autoplay videos", "自动播放视频",
            when (autoplay) {
                AutoplayMode.OFF -> "Off"
                AutoplayMode.WIFI -> "On Wi-Fi only: play videos${if (s.autoplaySound) "" else " muted"} as you scroll the feed"
                AutoplayMode.ALWAYS -> if (s.autoplaySound) "Play videos as you scroll the feed" else "Play videos muted as you scroll the feed"
            },
            when (autoplay) {
                AutoplayMode.OFF -> "关闭"
                AutoplayMode.WIFI -> "仅在 Wi-Fi 下：浏览信息流时${if (s.autoplaySound) "" else "静音"}自动播放视频"
                AutoplayMode.ALWAYS -> if (s.autoplaySound) "浏览信息流时自动播放视频" else "浏览信息流时静音自动播放视频"
            },
            Icons.Outlined.PlayCircleOutline,
            onClick = launch { pickOption(AutoplayMode.entries.map { PickOption(it, it.label) }, autoplay)?.let(ctrl::setAutoplayMode) },
        )
        if (s.autoplayMedia) {
            switch(
                "Autoplay with sound", "自动播放时开启声音",
                "Feed videos start with sound; tap the speaker to mute one", "信息流视频默认有声播放，点击喇叭图标可静音",
                Icons.AutoMirrored.Rounded.VolumeUp, s.autoplaySound, ctrl::setAutoplaySound,
            )
        }
        switch(
            "Open videos muted", "打开视频时默认静音",
            "Full-screen videos start muted; tap the speaker for sound", "全屏视频默认静音，点击喇叭图标开启声音",
            Icons.AutoMirrored.Rounded.VolumeOff, s.viewerMuted, ctrl::setViewerMuted,
        )
        switch(
            "Open videos without controls", "打开视频时隐藏控制栏",
            "Full-screen videos open showing just the video; tap it for the controls", "全屏打开时仅显示视频画面，轻触以显示控制栏",
            Icons.Rounded.Fullscreen, s.viewerControlsHidden, ctrl::setViewerControlsHidden,
        )
        switch(
            "Loop videos", "循环播放视频",
            "Full-screen videos start over at the end. Off: they stop, with a replay button. GIFs always loop",
            "全屏视频播放完毕后自动重播；关闭后显示重播按钮。GIF 始终循环播放",
            Icons.Rounded.Repeat, s.loopVideos, ctrl::setLoopVideos,
        )
        switch("Blur NSFW media", "模糊 NSFW 媒体", "Tap to reveal blurred images", "轻触模糊的图片即可查看原图", Icons.Rounded.BlurOn, s.blurNsfw, ctrl::setBlurNsfw)
        if (s.blurNsfw) {
            switch(
                "Also in NSFW communities", "在 NSFW 社区内也模糊",
                "Off: media isn't blurred while you're in a community marked NSFW", "关闭后，浏览标记为 NSFW 的社区时不对媒体进行模糊",
                Icons.Rounded.BlurOn, s.blurNsfwInCommunities, ctrl::setBlurNsfwInCommunities,
            )
        }
        switch(
            "Data-saver thumbnails", "省流量缩略图",
            "Load smaller preview images in feeds (faster, less data)", "在信息流中加载较小尺寸的预览图（加载更快、更省流量）",
            Icons.Outlined.Image, s.midResThumbnails, ctrl::setMidResThumbnails,
        )
        add(Entry("mediaFolder", "Save media to folder gallery 保存媒体 文件夹 相册") { MediaFolderSettingRow() })
        divider("media")

        // ---------------------------------------------------------------- Notifications
        section("Notifications")
        switch(
            "Inbox notifications", "收件箱通知",
            "Check for replies & messages in the background and notify you. Ilay checks Reddit itself, on a schedule.",
            "在后台定期检查回复与私信并发送通知（由 Ilay 定时检查 Reddit）。",
            Icons.Outlined.NotificationsActive, s.notifyInbox,
        ) { v -> scope.launch { toggleInboxNotifications(v) } }
        // How often (#188): less often saves battery and Reddit requests.
        if (s.notifyInbox) {
            val every = listOf(15, 30, 60, 180, 360).map { PickOption(it, InboxNotifications.intervalLabel(it)) }
            tile("Check every", "检查频率", InboxNotifications.intervalLabel(s.inboxCheckMinutes), icon = Icons.Outlined.Schedule, onClick = launch {
                pickOption(every, s.inboxCheckMinutes)?.let {
                    ctrl.setInboxCheckMinutes(it)
                    app.inbox.registerPolling()
                }
            })
        }
        switch(
            "Open Reddit app notifications in Ilay", "在 Ilay 中打开 Reddit 官方应用通知",
            when {
                !s.redditAppNotifications -> "Replaces the official Reddit app's notifications with Ilay's, which open here. Needs notification access."
                redditAccess -> "Reddit app notifications now open in Ilay"
                else -> "Needs notification access: turn on Ilay in the next screen. If Android says \"Restricted setting\", open Ilay's App info → ⋮ → Allow restricted settings, then try again."
            },
            when {
                !s.redditAppNotifications -> "用 Ilay 通知替代 Reddit 官方应用通知并在此打开，需要授予通知使用权。"
                redditAccess -> "Reddit 官方应用通知现已在 Ilay 中打开"
                else -> "需要通知使用权：请在下一界面开启 Ilay。若系统提示“受限制的设置”，请前往 Ilay 的应用信息 → ⋮ → 允许受限制的设置后重试。"
            },
            Icons.Outlined.NotificationsActive, s.redditAppNotifications && redditAccess,
        ) { v -> scope.launch { toggleRedditAppNotifications(v) } }
        tile(
            "Notification activity", "通知活动记录",
            "What Ilay notified you about, what it couldn't, and why · Check now",
            "查看已发送和失败的通知记录与原因 · 立即检查",
            Icons.Outlined.History,
        ) {
            nav.push(Route.NotificationActivity)
        }
        divider("notifications")

        // ---------------------------------------------------------------- Translation
        section("Translation")
        tile(
            "Second language", "第二语言",
            s.translateSecondLanguage.ifEmpty { null }?.let { "Translate also offers ${Translate.languageName(it)}" }
                ?: "Off: Translate offers your phone's language only",
            s.translateSecondLanguage.ifEmpty { null }?.let { "翻译同时提供 ${Translate.languageName(it)}" }
                ?: "关闭：翻译仅提供设备系统语言",
            Icons.Rounded.Translate,
            onClick = launch {
                // A code typed before (pt-BR, yue…) stays in the list.
                val codes = (TRANSLATE_LANGUAGES + listOf(s.translateSecondLanguage).filter { it.isNotEmpty() })
                    .distinct().filter { it != Translate.primary }
                val options = listOf(PickOption("", tr("Off", "关闭"))) +
                    codes.map { PickOption(it, Translate.languageName(it), it.takeIf { c -> c !in TRANSLATE_LANGUAGES }) }.sortedBy { it.label } +
                    PickOption(OTHER_LANGUAGE, tr("Other…", "其他…"), tr("Type a language code, e.g. pt-BR, yue, zh-Hant", "输入语言代码，例如 pt-BR、yue、zh-Hant"))
                val picked = pickOption(options, s.translateSecondLanguage) ?: return@launch
                if (picked != OTHER_LANGUAGE) return@launch ctrl.setTranslateSecondLanguage(picked)
                val r = textDialog(
                    tr("Language code", "语言代码"), initial = s.translateSecondLanguage.takeIf { it !in TRANSLATE_LANGUAGES }.orEmpty(),
                    hint = tr("e.g. pt-BR", "例如：pt-BR"),
                    note = tr(
                        "A language code (ISO 639), with a region or script if you want one: pt-BR, es-MX, zh-Hant, yue.",
                        "ISO 639 语言代码，可附带地区或书写系统，如 pt-BR、es-MX、zh-Hant、yue。",
                    ),
                ) as? TextResult.Save ?: return@launch
                val code = Translate.normalizeLanguageCode(r.text)
                    ?: return@launch nav.showSnackbar(tr("\"${r.text.trim()}\" isn't a language code. Try one like pt-BR or yue.", "“${r.text.trim()}”不是有效的语言代码，请尝试如 pt-BR 或 yue。"))
                if (code == Translate.primary) return@launch nav.showSnackbar(tr("That's your phone's language: Translate always offers it.", "这就是你的系统语言，翻译始终会提供该选项。"))
                ctrl.setTranslateSecondLanguage(code)
                // The phone translates only its own list of languages: the rest go to the translation service.
                if (!Translate.phoneCanTranslateInto(context, code)) {
                    nav.showSnackbar(
                        if (Translate.serviceReady()) tr("Your phone can't translate into ${Translate.languageName(code)}: your translation service will.", "设备本地不支持翻译为${Translate.languageName(code)}，将使用你配置的翻译服务。")
                        else tr("Your phone can't translate into ${Translate.languageName(code)}. Set up a translation service below for it.", "设备本地不支持翻译为${Translate.languageName(code)}，请在下方配置翻译服务。"),
                    )
                }
            },
        )
        switch(
            "Auto-translate posts", "自动翻译帖子",
            "Posts in another language open translated", "打开其他语言的帖子时自动翻译",
            Icons.Rounded.Translate, s.autoTranslate, ctrl::setAutoTranslate,
        )
        switch(
            "Auto-translate titles in feeds", "在信息流中自动翻译标题",
            "Titles in another language, as they come on screen. What your phone can't translate goes to your translation service, which may charge for it",
            "屏幕显示其他语言标题时自动翻译。设备本地不支持的语言将交由翻译服务处理，可能会产生费用",
            Icons.Outlined.Title, s.autoTranslateTitles, ctrl::setAutoTranslateTitles,
        )
        if ((s.autoTranslate || s.autoTranslateTitles) && s.translateSecondLanguage.isNotEmpty() && !Translate.sameLanguage(s.translateSecondLanguage, Translate.primary)) {
            val into = listOf(
                PickOption(false, Translate.languageName(Translate.primary), tr("Your phone's language", "设备系统语言")),
                PickOption(true, Translate.languageName(s.translateSecondLanguage), tr("Your second language", "第二语言")),
            )
            tile("Auto-translate into", "自动翻译目标语言", into.first { it.value == s.autoTranslateSecond }.label, icon = Icons.Rounded.Translate, onClick = launch {
                pickOption(into, s.autoTranslateSecond)?.let(ctrl::setAutoTranslateSecond)
            })
        }
        val serviceNameEn = when (s.translateService) {
            "google" -> "Google Translate"
            "azure" -> "Azure Translator"
            "deepl" -> "DeepL"
            else -> "Your AI service"
        }
        val serviceNameZh = when (s.translateService) {
            "google" -> "Google 翻译"
            "azure" -> "Azure 翻译"
            "deepl" -> "DeepL"
            else -> "你的 AI 服务"
        }
        tile(
            "Translation service", "翻译服务",
            "$serviceNameEn · for languages your phone can't translate",
            "$serviceNameZh · 用于设备本地无法翻译的语言",
            Icons.Outlined.Dns,
            onClick = launch { pickTranslationService() },
        )
        // Its key is the AI summaries' one, on the AI page: a way there, as Azure and DeepL have
        // their key here (r/IlayFR: "the 1st one is ticked but there is no set up option").
        if (s.translateService == "openai") {
            tile(
                "AI key", "AI 密钥",
                if (aiKeySet) "Set · change it in Settings › AI" else "Add your AI key in Settings › AI to translate with it",
                if (aiKeySet) "已设置 · 可在“设置 › AI”中修改" else "请在“设置 › AI”中添加密钥以使用此服务翻译",
                Icons.Outlined.Key,
                onClick = { nav.push(Route.SettingsSection("AI")) },
            )
        }
        if (s.translateService == "azure") {
            tile(
                "Azure Translator key", "Azure 翻译密钥",
                if (azureKeySet) "Key set — tap to change or remove" else "Add your Translator resource's key",
                if (azureKeySet) "已设置密钥 — 点击修改或移除" else "添加你的 Azure 翻译资源密钥",
                Icons.Outlined.Key,
                onClick = launch {
                    val r = textDialog(
                        tr("Azure Translator key", "Azure 翻译密钥"), secret = true, removable = azureKeySet,
                        note = tr("Stored securely on this device (never in backups). Translations send the text to Microsoft.", "安全存储于本设备（不包含在备份中）。翻译时会将文本发送给 Microsoft。"),
                    ) ?: return@launch
                    when (r) {
                        TextResult.Remove -> app.secureStore.saveAzureTranslatorKey(null)
                        is TextResult.Save -> if (r.text.isNotBlank()) app.secureStore.saveAzureTranslatorKey(r.text.trim())
                    }
                    secureVersion++
                },
            )
            tile("Azure region", "Azure 区域", s.azureRegion.ifEmpty { "Global" }, s.azureRegion.ifEmpty { "全球（Global）" }, Icons.Rounded.Link, onClick = launch {
                val r = textDialog(
                    tr("Azure region", "Azure 区域"), initial = s.azureRegion, hint = tr("e.g. westeurope", "例如：westeurope"),
                    note = tr("Your Translator resource's location. Leave empty for a global resource.", "你的翻译资源所在位置；若为全局资源请留空。"),
                ) as? TextResult.Save ?: return@launch
                ctrl.setAzureRegion(r.text.trim())
            })
        }
        if (s.translateService == "deepl") {
            tile(
                "DeepL key", "DeepL 密钥",
                if (deeplKeySet) "Key set — tap to change or remove" else "Add your DeepL API key (deepl.com › API)",
                if (deeplKeySet) "已设置密钥 — 点击修改或移除" else "添加你的 DeepL API 密钥（deepl.com › API）",
                Icons.Outlined.Key,
                onClick = launch {
                    val r = textDialog(
                        tr("DeepL key", "DeepL 密钥"), secret = true, removable = deeplKeySet,
                        note = tr("Stored securely on this device (never in backups). Translations send the text to DeepL.", "安全存储于本设备（不包含在备份中）。翻译时会将文本发送给 DeepL。"),
                    ) ?: return@launch
                    when (r) {
                        TextResult.Remove -> app.secureStore.saveDeeplKey(null)
                        is TextResult.Save -> if (r.text.isNotBlank()) app.secureStore.saveDeeplKey(r.text.trim())
                    }
                    secureVersion++
                },
            )
        }
        // Translations already made: reopened threads show them at once, without asking the service again.
        val transSize = translationBytes?.let { b -> if (b < 1 shl 20) "${(b + 1023) / 1024} KB" else "%.1f MB".format(b / 1048576.0) }
        tile(
            "Clear translation cache", "清除翻译缓存",
            transSize?.let { "$it of saved translations · threads you reopen show them at once" },
            transSize?.let { "已缓存 $it 翻译数据 · 重新打开帖子时可立即显示" },
            Icons.Rounded.Cached,
            onClick = launch {
                withContext(Dispatchers.IO) { Translate.cache.clear() }
                translationBytes = 0
                nav.showSnackbar(tr("Translation cache cleared", "翻译缓存已清除"))
            },
        )
        divider("translation")

        // ---------------------------------------------------------------- AI
        section("AI")
        // With a custom endpoint the key is that provider's (Groq, OpenRouter, a LiteLLM key…).
        val keyLabelEn = if (s.aiUseCustomUrl) "API key" else "OpenAI API key"
        val keyLabelZh = if (s.aiUseCustomUrl) "API 密钥" else "OpenAI API 密钥"
        tile(
            keyLabelEn, keyLabelZh,
            if (aiKeySet) "Key set — tap to change or remove" else "Add a key to enable thread summaries",
            if (aiKeySet) "已设置密钥 — 点击修改或移除" else "添加密钥以启用帖子摘要功能",
            Icons.Outlined.Key,
            onClick = launch {
                val r = textDialog(
                    tr(keyLabelEn, keyLabelZh),
                    hint = if (s.aiUseCustomUrl) tr("Your provider's API key", "你的服务商 API 密钥") else "sk-…",
                    secret = true, removable = aiKeySet,
                    note = tr("Stored securely on this device (never in backups). Summaries send the thread text to your AI endpoint.", "安全存储于本设备（不包含在备份中）。生成摘要时会将帖子内容发送至你的 AI 接口。"),
                ) ?: return@launch
                when (r) {
                    TextResult.Remove -> app.secureStore.saveOpenaiKey(null)
                    is TextResult.Save -> if (r.text.isNotBlank()) app.secureStore.saveOpenaiKey(r.text.trim())
                }
                secureVersion++
            },
        )
        tile("Model", "模型", s.aiModel, icon = Icons.Outlined.SmartToy, enabled = aiKeySet, onClick = launch {
            // The presets are OpenAI's; any other provider's model is typed in.
            val presets = (AI_MODELS + listOfNotNull(s.aiModel.takeIf { it !in AI_MODELS })).map { PickOption(it, it) }
            val picked = pickOption(presets + PickOption(CUSTOM_MODEL, tr("Custom model…", "自定义模型…"), tr("Type your provider's model ID", "输入服务商提供的模型 ID")), s.aiModel)
                ?: return@launch
            if (picked != CUSTOM_MODEL) return@launch ctrl.setAiModel(picked)
            val r = textDialog(
                tr("Model ID", "模型 ID"), initial = s.aiModel, hint = "e.g. llama-3.3-70b-versatile",
                note = tr("Exactly as your provider names it.", "请填写与服务商文档完全一致的模型名称。"),
            ) as? TextResult.Save ?: return@launch
            if (r.text.isNotBlank()) ctrl.setAiModel(r.text.trim())
        })
        tile(
            "Summary style", "摘要风格",
            SummaryPrompts.resolve(s.aiSummaryStyle, s.aiSummaryPrompt, s.aiPrompts).name,
            icon = Icons.Rounded.AutoAwesome, enabled = aiKeySet,
            onClick = launch { pickSummaryStyle() },
        )
        // Your own summary prompts (and copies of the built-in ones), kept in backups.
        tile(
            "My prompts", "我的提示词",
            when (s.aiPrompts.size) {
                0 -> "Write your own summary styles, or copy and change a built-in one"
                1 -> "1 prompt · add, edit or delete"
                else -> "${s.aiPrompts.size} prompts · add, edit or delete"
            },
            when (s.aiPrompts.size) {
                0 -> "编写你自己的摘要风格，或复制并修改内置风格"
                else -> "${s.aiPrompts.size} 个提示词 · 添加、编辑或删除"
            },
            Icons.Rounded.Edit, enabled = aiKeySet,
            onClick = launch { manageMyPrompts() },
        )
        val sumLangs = summaryLanguages()
        tile(
            "Summary language", "摘要语言",
            sumLangs.firstOrNull { it.first == s.aiSummaryLanguage }?.second ?: s.aiSummaryLanguage,
            icon = Icons.Rounded.Translate, enabled = aiKeySet,
            onClick = launch {
                pickOption(sumLangs.map { PickOption(it.first, it.second) }, s.aiSummaryLanguage)
                    ?.let(ctrl::setAiSummaryLanguage)
            },
        )
        tile(
            "Max thread size", "最大帖子长度",
            "${(s.aiMaxChars / 1000.0).roundToInt()}k characters (~${(s.aiMaxChars / 4000.0).roundToInt()}k tokens)",
            "${(s.aiMaxChars / 1000.0).roundToInt()}k 字符（约 ${(s.aiMaxChars / 4000.0).roundToInt()}k tokens）",
            Icons.Rounded.Straighten, enabled = aiKeySet,
            onClick = launch {
                pickOption(
                    listOf(50_000, 100_000, 200_000, 400_000).map {
                        PickOption(it, tr("${it / 1000}k characters", "${it / 1000}k 字符"), tr("~${(it / 4000.0).roundToInt()}k tokens", "约 ${(it / 4000.0).roundToInt()}k tokens"))
                    },
                    s.aiMaxChars,
                )?.let(ctrl::setAiMaxChars)
            },
        )
        switch(
            "Custom API base URL", "自定义 API 基础 URL",
            "Advanced — use an OpenAI-compatible endpoint (e.g. Groq, OpenRouter, LiteLLM)",
            "高级选项 — 使用兼容 OpenAI 的接口地址（如 Groq、OpenRouter、LiteLLM）",
            Icons.Rounded.Dns, s.aiUseCustomUrl, ctrl::setAiUseCustomUrl,
        )
        if (s.aiUseCustomUrl) {
            tile("API base URL", "API 基础 URL", s.aiBaseUrl, icon = Icons.Rounded.Link, onClick = launch {
                val r = textDialog(
                    tr("API base URL", "API 基础 URL"), initial = s.aiBaseUrl, hint = "https://api.groq.com/openai/v1", keyboardType = KeyboardType.Uri,
                    note = tr("With or without /v1, as your provider shows it. Then set the Model to one of theirs.", "按服务商说明决定是否包含 /v1，并随后在“模型”中选择对应的模型名称。"),
                ) as? TextResult.Save ?: return@launch
                if (r.text.isNotBlank()) ctrl.setAiBaseUrl(r.text.trim())
            })
        }
        divider("ai")

        // ---------------------------------------------------------------- Data & storage
        section("Data & storage")
        switch(
            "Recently visited", "最近访问",
            "List the subreddits you opened last on Explore and in the side bar", "在探索页和侧边栏中显示最近访问的社区",
            Icons.Rounded.History, s.showRecentlyVisited, ctrl::setShowRecentlyVisited,
        )
        // Its two options, only while it's on.
        if (s.showRecentlyVisited && s.trackHistory) {
            // Like Sync for Reddit's: the subreddits you open most stay on top (#92).
            tile(
                "Recently visited order", "最近访问排序",
                if (s.recentSubsByVisits) "Most visited first" else "Most recent first",
                if (s.recentSubsByVisits) "按访问次数优先" else "按最近时间优先",
                Icons.Rounded.History,
                onClick = launch {
                    pickOption(
                        listOf(
                            PickOption(false, tr("Most recent first", "按最近时间优先")),
                            PickOption(true, tr("Most visited first", "按访问次数优先"), tr("The subreddits you open most stay on top", "最常访问的社区始终排在前面")),
                        ),
                        s.recentSubsByVisits,
                    )?.let(ctrl::setRecentSubsByVisits)
                },
            )
            // How many it lists (#334): it remembers up to 100.
            tile(
                "Recently visited shown", "最近访问显示数量",
                recentShownLabel(s.recentSubsShown), icon = Icons.Rounded.History,
                onClick = launch {
                    pickOption(RecentShownChoices.map { PickOption(it, recentShownLabel(it)) }, s.recentSubsShown)?.let(ctrl::setRecentSubsShown)
                },
            )
        }
        switch(
            "Offline cache", "离线缓存",
            "Show the last loaded content when offline", "离线时显示上次加载的内容",
            Icons.Rounded.CloudOff, s.offlineCache, ctrl::setOfflineCache,
        )
        switch(
            "Cache subscriptions", "缓存订阅列表",
            "Keep your subreddit list in memory to speed up \"For You\"", "在内存中保留社区订阅列表以加快“为你推荐”加载速度",
            Icons.Outlined.Dns, s.subsCacheEnabled, ctrl::setSubsCacheEnabled,
        )
        tile(
            "Subscriptions cache time", "订阅缓存时长",
            "${s.subsCacheMinutes} minutes", "${s.subsCacheMinutes} 分钟",
            Icons.Outlined.Timer, enabled = s.subsCacheEnabled,
            onClick = launch {
                pickOption(listOf(5, 10, 30, 60).map { PickOption(it, tr("$it minutes", "$it 分钟")) }, s.subsCacheMinutes)
                    ?.let(ctrl::setSubsCacheMinutes)
            },
        )
        tile(
            "Image cache size", "图片缓存上限",
            "Up to ${s.imageCacheMb} MB · after restarting Ilay", "最大 ${s.imageCacheMb} MB · 重启 Ilay 后生效",
            Icons.Outlined.Image,
            onClick = launch {
                pickOption(listOf(256, 512, 1024, 2048).map { PickOption(it, "$it MB") }, s.imageCacheMb)
                    ?.let(ctrl::setImageCacheMb)
            },
        )
        tile(
            "Video cache size", "视频缓存上限",
            "Up to ${s.videoCacheMb} MB · after restarting Ilay", "最大 ${s.videoCacheMb} MB · 重启 Ilay 后生效",
            Icons.Outlined.VideoLibrary,
            onClick = launch {
                pickOption(listOf(100, 200, 500, 1000).map { PickOption(it, "$it MB") }, s.videoCacheMb)
                    ?.let(ctrl::setVideoCacheMb)
            },
        )
        tile(
            "Clear cache", "清除缓存",
            cacheBytes?.let { "${it shr 20} MB of saved pages, images and videos" },
            cacheBytes?.let { "已缓存 ${it shr 20} MB 页面、图片和视频" },
            Icons.Rounded.Cached,
            onClick = launch {
                app.client.clearCache()
                withContext(Dispatchers.IO) {
                    SingletonImageLoader.get(context).let { it.memoryCache?.clear(); it.diskCache?.clear() }
                    clearVideoCache(context)
                    cacheBytes = context.cacheDir.walk().filter { it.isFile }.sumOf { it.length() }
                }
                nav.showSnackbar(tr("Cache cleared", "缓存已清除"))
            },
        )
        tile(
            "Back up data", "备份数据",
            "Export settings, For You model & history (no login/keys)", "导出设置、“为你推荐”模型及历史记录（不含登录态与密钥）",
            Icons.Rounded.Backup,
        ) {
            val folder = backupFolder
            if (folder != null) scope.launch { backupData(context, folder) }
            else runCatching { pickBackupFolder.launch(null) }.onFailure { scope.launch { backupData(context, null) } }
        }
        tile(
            "Backup folder", "备份文件夹",
            backupFolder?.let(::folderLabel) ?: "Chosen on your first backup",
            backupFolder?.let(::folderLabel) ?: "首次备份时选择",
            Icons.Outlined.Folder,
        ) {
            runCatching { pickBackupFolder.launch(backupFolder) }.onFailure { nav.showSnackbar(tr("Couldn't open the folder picker: ${it.message}", "无法打开文件夹选择器：${it.message}")) }
        }
        tile(
            "Restore data", "恢复数据",
            "Import a backup file", "导入备份文件",
            Icons.Rounded.Restore,
        ) {
            runCatching { pickBackup.launch(arrayOf("application/json", "application/octet-stream", "text/*")) }
                .onFailure { nav.showSnackbar(tr("Restore failed: ${it.message}", "恢复失败：${it.message}")) }
        }
        divider("data")

        // ---------------------------------------------------------------- Account
        section("Account")
        tile(
            "Login method", "登录方式",
            if (web) "Website session (no API key) — unofficial" else "Reddit API key: Reddit is ending these in 2027",
            if (web) "网页会话（无需 API 密钥）— 非官方" else "Reddit API 密钥：Reddit 将于 2027 年停用",
            if (web) Icons.Rounded.Public else Icons.Rounded.Api,
            onClick = launch { showLoginMethodInfo(web) },
        )
        // Reddit is ending API keys: the way off one, as on the Posts tab's card.
        val username = (session as? SessionState.LoggedIn)?.session?.username
        if (authMode == "oauth" && !username.isNullOrEmpty()) {
            tile(
                "Switch to website sign-in", "切换为网页登录",
                "Reddit is ending API keys: from January 12, 2027, fully in March 2027. Your settings and history stay.",
                "Reddit 将于 2027 年 1 月 12 日起逐步停用 API 密钥（3 月全面停用）。你的设置和历史记录都会保留。",
                Icons.Rounded.Public,
            ) { ApiKeyNotice.switchToWebsite(nav) }
        }
        if (web) {
            tile(
                "Reddit account settings", "Reddit 账户设置",
                "Reddit's own settings: Home recommendations, notifications, muted communities",
                "Reddit 官方设置：首页推荐、通知、已静音社区",
                Icons.Rounded.ManageAccounts,
            ) {
                nav.push(Route.RedditWeb(RedditWeb.SETTINGS, tr("Reddit settings", "Reddit 设置")))
            }
        }
        switch(
            "App lock", "应用锁",
            if (AppLock.available) "Your phone's fingerprint, face or PIN to open Ilay, and again after a minute away"
            else "Set up a screen lock on your phone first",
            if (AppLock.available) "打开 Ilay 或离开超过 1 分钟后，需使用指纹、面部或锁屏密码解锁"
            else "请先在系统设置中配置屏幕锁定",
            Icons.Outlined.Lock, s.appLock,
            // Turning it on asks once: it shows that unlocking works here.
            if (!AppLock.available && !s.appLock) null else { on ->
                if (!on) ctrl.setAppLock(false)
                else context.findActivity()?.askToUnlock(tr("Turn on App lock", "开启应用锁")) { ok ->
                    if (ok) {
                        AppLock.unlock()
                        ctrl.setAppLock(true)
                    }
                }
            },
        )
        tile(
            "Giphy API key", "Giphy API 密钥",
            if (giphyKeySet) "Key set — tap to change or remove" else "Optional — enables the GIF picker",
            if (giphyKeySet) "已设置密钥 — 点击修改或移除" else "可选 — 用于启用 GIF 选择器",
            Icons.Rounded.Gif,
            onClick = launch {
                val r = textDialog(tr("Giphy API key", "Giphy API 密钥"), secret = true, removable = giphyKeySet, note = tr("Stored securely on this device (never in backups).", "安全存储于本设备（不包含在备份中）。"))
                    ?: return@launch
                when (r) {
                    TextResult.Remove -> app.secureStore.saveGiphyKey(null)
                    is TextResult.Save -> if (r.text.isNotBlank()) app.secureStore.saveGiphyKey(r.text.trim())
                }
                secureVersion++
            },
        )
        // Only the Full bar has a search bar to replace.
        if (s.topBarMode == TopBarMode.FULL) {
            switch(
                "Show API usage instead of search", "用 API 用量替换搜索栏",
                "Replace the search bar on the Posts screen with your live Reddit API rate-limit usage",
                "将帖子页顶部搜索栏替换为实时 Reddit API 调用限额显示",
                Icons.Rounded.Speed, s.showApiUsage, ctrl::setShowApiUsage,
            )
        }
        add(Entry("rateLimit", "API usage API 用量 限额") { RateLimitTile() })
        tile(
            "Sign out and delete keys", "退出登录并删除密钥",
            "Signs you out of every account and deletes your saved keys. History and settings stay",
            "退出所有已登录账户并删除已保存的密钥，历史记录和设置将保留",
            Icons.Rounded.DeleteForever,
            titleColor = cs.error, iconTint = cs.error,
            onClick = launch {
                if (confirmDialog(
                        tr("Sign out and delete keys?", "退出登录并删除密钥？"),
                        tr(
                            "This signs you out of every account on this device and deletes your saved keys (AI, Giphy, Azure, DeepL, a Reddit client ID). Your history and settings stay. You'll need to sign in and add the keys again.",
                            "此操作将退出本设备上的所有账户，并删除已保存的密钥（AI、Giphy、Azure、DeepL、Reddit 客户端 ID）。历史记录和设置将保留，之后需要重新登录并填写密钥。",
                        ),
                        tr("Sign out", "退出登录"),
                    )
                ) {
                    app.secureStore.clearAll()
                    app.client.clearCache()
                    app.session.logout()
                }
            },
        )
        divider("account")

        // ---------------------------------------------------------------- About
        section("About")
        tile("What's new", "更新日志", "Ilay ${BuildConfig.VERSION_NAME} · what changed in each release", "Ilay ${BuildConfig.VERSION_NAME} · 查看各版本更新内容", Icons.Rounded.NewReleases) { nav.push(Route.WhatsNew) }
        switch("Check for updates", "检查更新", "Check GitHub releases on launch", "启动时检查 GitHub 发布的新版本", Icons.Rounded.SystemUpdate, s.checkUpdates, ctrl::setCheckUpdates)
        if (s.checkUpdates) {
            switch("Once a week at most", "每周最多检查一次", "Check on launch no more than once every 7 days", "每 7 天内最多在启动时检查一次", Icons.Rounded.SystemUpdate, s.updateCheckWeekly, ctrl::setUpdateCheckWeekly)
        }
        switch("Install updates in the app", "在应用内安装更新", "Ilay downloads the update and Android installs it; off: download it in your browser", "由 Ilay 下载更新并调用系统安装；关闭后将通过浏览器下载", Icons.Rounded.SystemUpdate, s.installUpdatesInApp, ctrl::setInstallUpdatesInApp)
        tile("Check now", "立即检查更新", icon = Icons.Rounded.Update, onClick = launch { checkUpdatesNow() })
        switch(
            "Send anonymous usage stats and crash reports", "发送匿名使用统计与崩溃报告",
            "Screens used, load times, errors and crashes, to Ilay's own server. Never your account or what you read",
            "向 Ilay 自有服务器发送界面使用情况、加载耗时、错误及崩溃信息，绝不含账户或阅读内容",
            Icons.Outlined.Insights, s.analytics, ctrl::setAnalytics,
        )
        val inSub = com.bennybar.luli_for_reddit.feature.home.inIlaySubreddit()
        tile(
            "r/${com.bennybar.luli_for_reddit.feature.home.ILAY_SUBREDDIT}",
            "r/${com.bennybar.luli_for_reddit.feature.home.ILAY_SUBREDDIT}",
            if (inSub) "Ilay's subreddit: news, help and ideas. You're in" else "Ilay's subreddit: news, help and ideas. Tap to join",
            if (inSub) "Ilay 官方社区：动态、帮助与建议（已加入）" else "Ilay 官方社区：动态、帮助与建议（点击加入）",
            Icons.Outlined.Forum,
            onClick = launch { com.bennybar.luli_for_reddit.feature.home.joinIlaySubreddit() },
        )
        tile("Content & conduct policy", "内容与行为准则", icon = Icons.Rounded.Gavel) { nav.push(Route.Policy) }
        tile(
            "Open-source licenses", "开源许可",
            "Fonts: Google Sans, Plus Jakarta Sans, Unbounded (SIL OFL 1.1)",
            "字体：Google Sans、Plus Jakarta Sans、Unbounded（SIL OFL 1.1）",
            Icons.Rounded.Description,
            onClick = launch {
                val text = withContext(Dispatchers.IO) {
                    fun read(f: String) = runCatching { context.assets.open(f).bufferedReader().use { it.readText() } }.getOrDefault("")
                    "Google Sans\n\n" + read("OFL-GoogleSans.txt") + "\n\nPlus Jakarta Sans, Unbounded\n\n" + read("OFL.txt")
                }
                infoDialog(tr("Licenses", "开源许可"), text)
            },
        )
        tile("Version", "版本", RedditConstants.APP_VERSION, icon = Icons.Rounded.Info)
    }

    val q = query.trim().lowercase()
    val sections = all.map { it.key }.filter { it.startsWith("h:") }
    val shown = when {
        q.isNotEmpty() -> all.filter { it.search?.lowercase()?.contains(q) == true }
        // One section's rows.
        section != null -> all.dropWhile { it.key != "h:$section" }.drop(1).takeWhile { !it.key.startsWith("h:") }
        // The main page.
        else -> buildList {
            SETTINGS_CATEGORIES.forEachIndexed { i, group ->
                if (i > 0) add(Entry("d:group$i", null) { Spacer(Modifier.height(12.dp)) })
                for ((title, _, icon) in group) {
                    if ("h:$title" !in sections) continue
                    // Direct Language / 语言 shortcut right above Translation in group 2.
                    if (title == "Translation") {
                        add(Entry("c:Language", "Language 语言 简体中文 English locale") {
                            CategoryTile(
                                tr("Language / 语言", "语言 / Language"),
                                L10n.language.displayLabel,
                                Icons.Rounded.Language,
                                i,
                            ) { scope.launch { pickAppLanguage(context) } }
                        })
                    }
                    add(Entry("c:$title", null) { CategoryTile(sectionTitle(title), categorySubtitle(title), icon, i) { nav.push(Route.SettingsSection(title)) } })
                }
            }
        }
    }

    // Rows sit in rounded containers, joined until a gap ("d:"): a row's outer
    // corners are round only where the container starts or ends (#68).
    val rowOf = @Composable { rows: List<Entry>, i: Int ->
        val e = rows[i]
        if (e.key.startsWith("d:")) {
            e.content()
        } else {
            val first = rows.getOrNull(i - 1)?.key?.startsWith("d:") != false
            val last = rows.getOrNull(i + 1)?.key?.startsWith("d:") != false
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = if (last) 0.dp else 2.dp)
                    .groupRowClip(first, last)
                    .background(cs.surfaceContainerLow),
            ) { e.content() }
        }
    }
    val row = @Composable { i: Int -> rowOf(shown, i) }

    val searchField = @Composable {
        TextField(
            value = query,
            onValueChange = { ownQuery = it },
            singleLine = true,
            placeholder = { Text(tr("Search settings", "搜索设置")) },
            leadingIcon = { Icon(SearchIcon, null) },
            shape = RoundedCornerShape(28.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = cs.surfaceContainerHigh,
                unfocusedContainerColor = cs.surfaceContainerHigh,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 12.dp),
        )
    }
    val noResults = @Composable {
        Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) { Text(tr("No settings found", "未找到匹配的设置")) }
    }

    previewGroup?.let { group ->
        // The sample at true size on top, the group's own options under it: each change shows
        // at once. Built here, in the list's composition, so the rows see the live settings.
        val rows = all.dropWhile { it.key != group }.drop(1).takeWhile { !it.key.startsWith("d:sub-") && !it.key.startsWith("h:") }
        ModalBottomSheet(
            onDismissRequest = { previewGroup = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            AppearancePreview(APPEARANCE_PREVIEWS.getValue(group))
            HorizontalDivider(color = cs.outlineVariant)
            Column(Modifier.verticalScroll(rememberScrollState()).padding(top = 8.dp, bottom = 24.dp)) {
                rows.indices.forEach { rowOf(rows, it) }
            }
        }
    }
    if (embedded) {
        Column(modifier) {
            if (section == null) searchField()
            shown.indices.forEach { row(it) }
            if (q.isNotEmpty() && shown.isEmpty()) noResults()
        }
    } else {
        LazyColumn(modifier.fillMaxSize(), state = listState, contentPadding = contentPadding) {
            if (section == null && barSearch == null) item(key = "search") { searchField() }
            items(shown.size, key = { shown[it].key }) { row(it) }
            if (q.isNotEmpty() && shown.isEmpty()) item(key = "none") { noResults() }
            item(key = "bottom") { Spacer(Modifier.height(24.dp)) }
        }
    }
}

private suspend fun pickAppIcon(current: AppIcon): AppIcon? = Overlays.show { done ->
    OverlaySheet<AppIcon>(done) { close ->
        Text(
            tr("App icon", "应用图标"),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
        )
        FlowRow(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            for (icon in AppIcon.entries) {
                val selected = icon == current
                Column(
                    Modifier.clip(RoundedCornerShape(20.dp)).clickable { close(icon) }.padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        Modifier.border(
                            width = 3.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            shape = CircleShape,
                        ).padding(5.dp),
                    ) { AppIconPreview(icon, 56.dp) }
                    Text(
                        icon.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
        Text(
            tr("Your home screen shows the new icon after a few seconds.", "桌面将在几秒钟后显示新图标。"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 16.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RateLimitTile() {
    val rl by app.rateLimit.collectAsStateWithLifecycle()
    SettingTile(
        tr("API usage", "API 用量"),
        rl?.let { tr("${it.used}/${it.total} used this window · resets in ${it.secondsLeft()}s", "当前窗口已用 ${it.used}/${it.total} · ${it.secondsLeft()} 秒后重置") }
            ?: tr("Reddit allows roughly 100 requests/minute. No data yet.", "Reddit 约允许每分钟 100 次请求，暂无数据。"),
        Icons.Rounded.Speed,
    )
}

/** "Save media to" sheet: true = gallery, false = choose a folder, null = dismissed. */

/**
 * Settings → Top bar menu (#108): which buttons [mode]'s menu panel shows, and their
 * order. Every change applies at once; Settings can't be hidden, so it's never a dead end.
 */
private fun showTopBarMenuSettings(mode: TopBarMode) {
    Overlays.launch { dismiss ->
        OverlaySheet<Unit>(done = { dismiss() }) { _ ->
            val s by app.settings.state.collectAsStateWithLifecycle()
            val entries = s.topBarMenu(mode)
            Text(
                tr("Top bar menu", "顶部栏菜单"),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 4.dp),
            )
            Text(
                if (mode == TopBarMode.EXPANDABLE) tr("The panel the ⋯ button opens", "点击 ⋯ 按钮打开的面板") else tr("The panel your profile picture opens", "点击头像打开的面板"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
            )
            fun move(from: Int, to: Int) {
                app.settings.setTopBarMenu(mode, entries.toMutableList().apply { add(to, removeAt(from)) })
            }
            entries.forEachIndexed { i, e ->
                val always = e.item == TopBarMenuItem.SETTINGS
                SettingTile(
                    e.item.label,
                    when {
                        always -> tr("Always shown", "始终显示")
                        e.item == TopBarMenuItem.PROFILE -> tr("When signed in", "登录后显示")
                        else -> null
                    },
                    e.item.icon,
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { move(i, i - 1) }, enabled = i > 0) { Icon(Icons.Rounded.KeyboardArrowUp, tr("Move up", "上移")) }
                            IconButton(onClick = { move(i, i + 1) }, enabled = i < entries.lastIndex) { Icon(Icons.Rounded.KeyboardArrowDown, tr("Move down", "下移")) }
                            Switch(
                                thumbContent = switchThumb(e.shown),
                                checked = e.shown,
                                enabled = !always,
                                onCheckedChange = { on ->
                                    app.settings.setTopBarMenu(mode, entries.map { if (it.item == e.item) it.copy(shown = on) else it })
                                },
                            )
                        }
                    },
                )
            }
            TextButton(
                onClick = { app.settings.setTopBarMenu(mode, null) },
                modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 12.dp),
            ) { Text(tr("Reset to default", "恢复默认")) }
        }
    }
}

/** Picks what each swipe direction does, for posts and for comments. */
private fun showSwipeSettings() {
    Overlays.launch { dismiss ->
        OverlaySheet<Unit>(done = { dismiss() }) { _ ->
            val s by app.settings.state.collectAsStateWithLifecycle()
            // "Right"/"left" as the user sees them; mirrored in RTL languages.
            val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
            val startLabel = if (rtl) tr("Swipe left", "左滑") else tr("Swipe right", "右滑")
            val endLabel = if (rtl) tr("Swipe right", "右滑") else tr("Swipe left", "左滑")

            @Composable
            fun SwipeRow(label: String, key: String, value: SwipeAction, forPosts: Boolean) {
                val options = SwipeAction.entries.filter {
                    if (forPosts) it != SwipeAction.COLLAPSE
                    else it != SwipeAction.HIDE && it != SwipeAction.DISMISS && it != SwipeAction.HIDE_SUB
                }
                var open by remember { mutableStateOf(false) }
                SettingTile(label, trailing = {
                    Box {
                        TextButton(onClick = { open = true }) {
                            Icon(value.icon, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(value.label)
                            Icon(Icons.Rounded.ExpandMore, null)
                        }
                        PickOneMenu(open, { open = false }, options.map { it to it.label }, value, { a -> app.settings.setSwipeAction(key, a) }, icon = { it.icon })
                    }
                })
            }

            SectionHeader(tr("Posts", "帖子"))
            SwipeRow(startLabel, "swipePostStart", s.swipePostStart, true)
            SwipeRow(endLabel, "swipePostEnd", s.swipePostEnd, true)
            SectionHeader(tr("Comments", "评论"))
            SwipeRow(startLabel, "swipeCommentStart", s.swipeCommentStart, false)
            SwipeRow(endLabel, "swipeCommentEnd", s.swipeCommentEnd, false)
            Spacer(Modifier.height(12.dp))
        }
    }
}

/** Amber for Reddit Home's caution (readable on light and dark surfaces). */
@Composable
internal fun homeAmber(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) Color(0xFF9A6700) else Color(0xFFFFC94D)

/** What Reddit Home is (unofficial, can break) before turning it on. True to turn it on. */
internal suspend fun confirmRedditHome(): Boolean = Overlays.show<Boolean> { done ->
    val amber = homeAmber()
    AlertDialog(
        onDismissRequest = { done(false) },
        icon = { Icon(Icons.Rounded.WarningAmber, null, Modifier.size(40.dp), tint = amber) },
        title = { Text(tr("About Reddit Home", "关于 Reddit 首页"), textAlign = TextAlign.Center) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                val body = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp)
                Text(
                    tr(
                        "Reddit Home shows your real reddit.com Home feed. Ilay loads reddit.com in a hidden browser " +
                            "with your website sign-in and reads which posts it shows.",
                        "Reddit 首页会显示你真实的 reddit.com 首页内容。Ilay 会使用你的网页登录状态在后台浏览器中加载 reddit.com 并读取其中的帖子。",
                    ),
                    style = body,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    tr(
                        "• Unofficial: Reddit's terms don't allow automated use of its site, so use it at your own discretion.",
                        "• 非官方功能：Reddit 服务条款不允许自动化访问其网站，请自行权衡后使用。",
                    ),
                    style = body,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    tr(
                        "• It can stop working when Reddit changes its site. Ilay then shows For You.",
                        "• 当 Reddit 调整网页结构时该功能可能失效，届时将回退显示“为你推荐”。",
                    ),
                    style = body,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    tr(
                        "• Website sign-in only; it talks only to reddit.com.",
                        "• 仅支持网页登录，且仅与 reddit.com 通信。",
                    ),
                    style = body,
                )
            }
        },
        dismissButton = { TextButton(onClick = { done(false) }) { Text(tr("Cancel", "取消")) } },
        confirmButton = { Button(onClick = { done(true) }) { Text(tr("Turn on", "开启")) } },
    )
} == true

private suspend fun showLoginMethodInfo(isWeb: Boolean) = infoDialog(
    tr("Login method", "登录方式"),
    if (isWeb) {
        tr(
            "You're signed in with a website session (no API key).\n\n" +
                "This isn't Reddit's official API. It can stop working if Reddit changes their site, and Reddit may " +
                "consider it against their usage policy and restrict or ban accounts that use it. Use at your own risk.\n\n" +
                "Reddit stopped issuing API keys and is ending them in 2027, so this is the way to sign in to Ilay.",
            "你当前通过网页会话登录（无需 API 密钥）。\n\n" +
                "此方式并非 Reddit 官方 API。若 Reddit 改动网站可能导致失效，且 Reddit 可能认为其违反使用政策而限制或封禁相关账户，请自行承担风险。\n\n" +
                "由于 Reddit 已停止发放 API 密钥并将于 2027 年全面停用，这是目前登录 Ilay 的方式。",
        )
    } else {
        tr(
            "You're signed in with your own Reddit API key.\n\n" +
                "Reddit is ending API keys: from January 12, 2027 it starts turning them off, and in March 2027 they stop " +
                "completely. Switch to the website sign-in (Settings → Account) to keep using Ilay; your settings, history " +
                "and drafts stay.",
            "你当前使用自己的 Reddit API 密钥登录。\n\n" +
                "Reddit 将于 2027 年 1 月 12 日起逐步停用 API 密钥，并于 2027 年 3 月彻底停止支持。请前往“设置 › 账户”切换为网页登录以继续使用 Ilay，你的设置、历史记录和草稿都将保留。",
        )
    },
)

private suspend fun toggleRedditAppNotifications(enable: Boolean) {
    app.settings.setRedditAppNotifications(enable)
    if (!enable) return
    if (!app.inbox.requestPermission()) {
        app.navigatorOrNull?.showSnackbar(tr("Notification permission denied. Enable it in system settings.", "通知权限被拒绝，请在系统设置中开启。"))
        app.settings.setRedditAppNotifications(false)
        return
    }
    val ctx = app.context
    if (!RedditAppNotifications.hasAccess(ctx)) ctx.startActivity(RedditAppNotifications.accessSettingsIntent(ctx))
}

private suspend fun toggleInboxNotifications(enable: Boolean) {
    val nav = app.navigatorOrNull
    if (!enable) {
        app.settings.setNotifyInbox(false)
        app.inbox.cancelPolling()
        return
    }
    if (!app.inbox.requestPermission()) {
        nav?.showSnackbar(tr("Notification permission denied. Enable it in system settings to get inbox alerts.", "通知权限被拒绝，请在系统设置中开启以接收收件箱提醒。"))
        return
    }
    app.settings.setNotifyInbox(true)
    // Prime the "seen" set with current unread so turning this on doesn't fire a
    // notification for every pre-existing item, then start the periodic poll.
    runCatching { app.inbox.pollInbox(notify = false) }
    app.inbox.registerPolling()
    nav?.showSnackbar(
        tr(
            "Inbox notifications on. Reddit is checked about every ${InboxNotifications.intervalLabel(app.settings.value.inboxCheckMinutes)}.",
            "已开启收件箱通知，约每 ${InboxNotifications.intervalLabel(app.settings.value.inboxCheckMinutes)} 检查一次 Reddit。",
        ),
    )
}

private suspend fun checkUpdatesNow() {
    val nav = app.navigatorOrNull ?: return
    nav.showSnackbar(tr("Checking…", "正在检查…"))
    val info = UpdateChecker.check()
    if (info == null) {
        nav.showSnackbar(tr("You're on the latest version (${RedditConstants.APP_VERSION}).", "当前已是最新版本（${RedditConstants.APP_VERSION}）。"))
        return
    }
    nav.snackbar.currentSnackbarData?.dismiss()
    val download = Overlays.show<Boolean> { done ->
        AlertDialog(
            onDismissRequest = { done(false) },
            title = { Text(tr("Update available — v${info.version}", "发现新版本 — v${info.version}")) },
            text = { UpdateNoticeText(tr("A newer version is available on GitHub.", "GitHub 上有新版本可用。"), info.notes) },
            dismissButton = { TextButton(onClick = { done(false) }) { Text(tr("Later", "稍后")) } },
            confirmButton = { Button(onClick = { done(true) }) { Text(updateButtonLabel()) } },
        )
    } == true
    if (download) getUpdate(nav.context, info)
}

private const val BACKUP_FOLDER = "backupFolderUri"

/** The backup folder picked before, while Ilay may still write there. */
private fun backupFolder(context: Context): Uri? {
    val uri = app.prefs.getString(BACKUP_FOLDER)?.let(Uri::parse) ?: return null
    return uri.takeIf { u -> context.contentResolver.persistedUriPermissions.any { it.uri == u && it.isWritePermission } }
}

/** "Download/Ilay" from a picked folder's tree id ("primary:Download/Ilay"). */
private fun folderLabel(uri: Uri): String =
    runCatching { DocumentsContract.getTreeDocumentId(uri).substringAfter(':').ifEmpty { tr("Internal storage", "内部存储") } }.getOrDefault(uri.toString())

/**
 * Writes the prefs backup into [folder] as `ilay-backup-<date>.json` (#116); without
 * one (no folder picker on the device), shares it as `ilay-backup.json` instead.
 */
private suspend fun backupData(context: Context, folder: Uri?) {
    try {
        val json = Backup.export(app.prefs)
        if (folder != null) {
            val name = "ilay-backup-${java.text.SimpleDateFormat("yyyy-MM-dd-HHmm", java.util.Locale.US).format(java.util.Date())}.json"
            withContext(Dispatchers.IO) {
                val dir = DocumentsContract.buildDocumentUriUsingTree(folder, DocumentsContract.getTreeDocumentId(folder))
                val doc = DocumentsContract.createDocument(context.contentResolver, dir, "application/json", name)
                    ?: throw java.io.IOException(tr("Couldn't create the file", "无法创建文件"))
                context.contentResolver.openOutputStream(doc)!!.use { it.write(json.toByteArray()) }
            }
            app.navigatorOrNull?.showSnackbar(tr("Backed up to ${folderLabel(folder)}/$name", "已备份至 ${folderLabel(folder)}/$name"))
            return
        }
        val file = withContext(Dispatchers.IO) {
            File(context.cacheDir, "ilay-backup.json").apply { writeText(json) }
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, tr("Ilay backup", "Ilay 备份"))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        app.navigatorOrNull?.showSnackbar(tr("Backup failed: ${e.message ?: e}", "备份失败：${e.message ?: e}"))
    }
}

internal suspend fun restoreData(context: Context, uri: Uri) {
    try {
        val text = withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
        } ?: return
        val n = Backup.import(app.prefs, text)
        reloadLocalData()
        infoDialog(tr("Restore complete", "恢复完成"), tr("Imported $n settings. Restart Ilay to apply everything.", "已导入 $n 项设置，请重启 Ilay 以应用全部更改。"), close = tr("OK", "确定"))
    } catch (e: Exception) {
        app.navigatorOrNull?.showSnackbar(tr("Restore failed: ${e.message ?: e}", "恢复失败：${e.message ?: e}"))
    }
}

/**
 * Re-reads everything a restore may have changed: settings, every per-account
 * store, and the session. ([com.bennybar.luli_for_reddit.AppContainer.start]
 * must not run twice, so this reloads the stores directly.)
 */
internal fun reloadLocalData() {
    app.settings.reload()
    // A restored icon choice only takes effect once its launcher entry is switched.
    AppIcon.apply(app.context, AppIcon.parse(app.settings.value.appIcon))
    val user = app.session.username
    listOf(
        app.postOverrides, app.commentVotes, app.redditNotifications, app.hiddenPosts, app.dismissedPosts, app.hiddenHomeSubs, app.summaries, app.history, app.threadVisits, app.contentFilters,
        app.offline, app.feed, app.post, app.forYou, app.inbox, app.media,
    ).forEach { it.onUserChanged(user) }
    app.session.reload()
}

/** "Keep feed for" choices: how long Home / For You keep their posts before returning to them loads new ones. */
private fun keepLabelEn(minutes: Int): String = when {
    minutes < 60 -> "$minutes minutes"
    minutes == 60 -> "1 hour"
    else -> "${minutes / 60} hours"
}

private fun keepLabelZh(minutes: Int): String = when {
    minutes < 60 -> "$minutes 分钟"
    else -> "${minutes / 60} 小时"
}

private fun keepLabel(minutes: Int): String = tr(keepLabelEn(minutes), keepLabelZh(minutes))

private fun dayLabelEn(days: Int): String = if (days == 1) "1 day" else "$days days"
private fun dayLabelZh(days: Int): String = "$days 天"
private fun dayLabel(days: Int): String = tr(dayLabelEn(days), dayLabelZh(days))

/** For You's Familiar ↔ Discover mix: how often posts from communities you don't follow come up. */
@Composable
private fun ForYouMixSlider(value: Int, onChange: (Int) -> Unit) {
    val cs = MaterialTheme.colorScheme
    // Filled from the centre (Material 3 Expressive's centred track): 0 is
    // Balanced, so the fill shows which way and how far the mix leans.
    val state = remember { SliderState(value.toFloat(), 3, -2f..2f) }
    LaunchedEffect(value) { state.value = value.toFloat() }
    val v = state.value
    Column(Modifier.fillMaxWidth().padding(start = 56.dp, end = 24.dp, top = 8.dp, bottom = 4.dp)) {
        Text(tr("For You mix", "为你推荐比例"), style = MaterialTheme.typography.bodyLarge)
        Text(
            when (v.roundToInt()) {
                -2 -> tr("Almost only your communities", "几乎仅显示已订阅社区")
                -1 -> tr("Mostly your communities", "以已订阅社区为主")
                1 -> tr("More from communities you don't follow", "更多来自未订阅的新社区")
                2 -> tr("Lots of new communities", "大量推荐新社区内容")
                else -> tr("Balanced: adapts to what you open (next refresh)", "均衡：根据你的阅读偏好自动调整（下次刷新生效）")
            },
            style = MaterialTheme.typography.bodyMedium,
            color = cs.onSurfaceVariant,
        )
        Slider(
            state = state,
            onValueChange = { state.value = it },
            onValueChangeFinished = { onChange(state.value.roundToInt()) },
            track = { SliderDefaults.CenteredTrack(it) },
        )
        Row {
            Text(tr("Familiar", "熟悉"), Modifier.weight(1f), fontSize = 12.sp, color = cs.onSurfaceVariant)
            Text(tr("Discover", "发现"), fontSize = 12.sp, color = cs.onSurfaceVariant)
        }
    }
}

private const val OTHER_LANGUAGE = "\u0000other"

/** Settings → Second language: the languages Ilay can translate into (phone or service). */
private val TRANSLATE_LANGUAGES = listOf(
    "ar", "bn", "de", "en", "es", "fr", "he", "hi", "id", "it", "ja", "ko", "nl", "pl", "pt", "ru", "th", "tr", "uk", "vi", "zh",
)

/** One of #234's text sizes: its name and percentage over a slider, 80% to 160%, in 5% steps. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TextScaleRow(label: String, value: Double, onChange: (Double) -> Unit, range: ClosedFloatingPointRange<Float> = 0.8f..1.6f) {
    // A step every 5%.
    val state = remember { SliderState(value.toFloat(), ((range.endInclusive - range.start) * 20).roundToInt() - 1, range) }
    LaunchedEffect(value) { state.value = value.toFloat() }
    Column(Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Text("${(value * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Slider(state = state, onValueChange = { onChange((it * 20).roundToInt() / 20.0) })
    }
}

/** Appearance's groups that have a Preview, and what it shows for each (#288). */
private val APPEARANCE_PREVIEWS = mapOf(
    "d:sub-layout" to PreviewKind.LAYOUT,
    "d:sub-colour" to PreviewKind.POST,
    "d:sub-text" to PreviewKind.POST,
    "d:sub-comments" to PreviewKind.COMMENTS,
    "d:sub-chips" to PreviewKind.CHIPS,
)

/** Settings › Recently visited shown (#334): 0 lists all it remembers. */
private val RecentShownChoices = listOf(3, 5, 10, 15, 20, 0)

private fun recentShownLabel(n: Int) = if (n <= 0) tr("All", "全部") else "$n"
