package com.bennybar.luli_for_reddit.feature.digest

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bennybar.luli_for_reddit.app
import com.bennybar.luli_for_reddit.core.tr
import com.bennybar.luli_for_reddit.model.Subreddit
import com.bennybar.luli_for_reddit.ui.Overlays
import com.bennybar.luli_for_reddit.ui.subredditName

/** "How Digest works" (the same words on both apps; keep them true to what's built). */
private fun digestExplained() = listOf(
    tr("What it is", "什么是精选摘要") to tr(
        "The posts that stood out in the last 24 hours in the communities you choose, in one short list.",
        "精选过去 24 小时内你所选社区中最突出的帖子，汇成一份简短清单。",
    ),
    tr("How it picks", "筛选方式") to tr(
        "By how unusual a post is for its own community: its points and comments against what's " +
            "typical there. A small community's big day counts as much as a big one's, and a quiet day gives a short digest.",
        "根据帖子在其所属社区中的突出程度：将赞同数和评论数与该社区的平时水平对比。小社区的大事件与大社区同等重要，平淡的日子摘要也会更短。",
    ),
    tr("What AI adds", "AI 的作用") to tr(
        "With \"Use AI\" on, your own AI key picks and explains the posts, and can add a short overview. " +
            "One small request per digest, fewer on refresh since only new posts are sent. Post titles, the start of " +
            "text posts and the topics you read go to the AI provider you set up. Nothing is sent unless you turn it on.",
        "开启“使用 AI”后，将使用你自己的 AI 密钥来挑选和点评帖子，并可生成简短概览。每期精选摘要只需一次小请求，刷新时仅发送新帖子。帖子标题、正文开头及你常看的主题会发送给你配置的 AI 服务商。未开启时不会发送任何数据。",
    ),
    tr("Your communities", "你的社区") to tr(
        "Your starred favourites, or up to ${DigestModule.MAX_COMMUNITIES} you choose.",
        "你加星收藏的社区，或手动选择最多 ${DigestModule.MAX_COMMUNITIES} 个社区。",
    ),
    tr("When it's built", "生成时机") to tr(
        "When you open it, if it's more than 12 hours old, or daily at your time with the notification on " +
            "(on iPhone: a reminder at that time, built when you open it). Pull down for what's new: it only adds " +
            "posts, nothing already there goes away.",
        "打开时若距上次超过 12 小时会自动生成；开启通知后也会每天在你设定的时间左右生成（iPhone 上为定时提醒，打开时生成）。下拉刷新可获取新帖子：只会新增，已有的帖子不会被移除。",
    ),
    tr("Where you'll find it", "入口位置") to tr(
        "A Digest chip at the top of Posts, a tab in the bottom bar, or only the side bar and the Profile menu: your choice.",
        "可按你的喜好放在帖子页顶部的“精选摘要”标签、底部导航栏标签页，或仅放在侧边栏与个人菜单中。",
    ),
    tr("Reading it", "阅读方式") to tr(
        "Swipe a post to mark it read (left, unless you change the side). A post you saw in one digest isn't repeated in the next. Digests stay on this phone for 7 days.",
        "滑动帖子即可标记为已读（默认向左滑，可更改方向）。已出现在某期摘要中的帖子不会在下一期重复出现。摘要在本机保留 7 天。",
    ),
)

/**
 * The explainer. [ask]: before Digest is first turned on, with Turn on / Not now
 * (true when turned on); otherwise just Close.
 */
suspend fun showDigestExplainer(ask: Boolean): Boolean = Overlays.show<Boolean> { done ->
    AlertDialog(
        onDismissRequest = { done(false) },
        icon = { Icon(Icons.Outlined.Newspaper, null, Modifier.size(36.dp), tint = MaterialTheme.colorScheme.primary) },
        title = { Text(tr("How Digest works", "精选摘要说明"), textAlign = TextAlign.Center) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                for ((i, part) in digestExplained().withIndex()) {
                    if (i > 0) Spacer(Modifier.height(10.dp))
                    Text(part.first, style = MaterialTheme.typography.titleSmall)
                    Text(part.second, style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp))
                }
            }
        },
        dismissButton = if (ask) ({ TextButton(onClick = { done(false) }) { Text(tr("Not now", "暂不")) } }) else null,
        confirmButton = {
            if (ask) Button(onClick = { done(true) }) { Text(tr("Turn on", "开启")) }
            else TextButton(onClick = { done(false) }) { Text(tr("Close", "关闭")) }
        },
    )
} == true

/** Turning the Digest on: the explainer first, the first time. */
suspend fun setDigestEnabled(on: Boolean) {
    if (on && app.prefs.getBool(EXPLAINED_KEY) != true) {
        if (!showDigestExplainer(ask = true)) return
        app.prefs.setBool(EXPLAINED_KEY, true)
    }
    app.settings.setDigestEnabled(on)
    DigestNotifications.reschedule(app.context)
}

/** The daily notification: needs notifications allowed; scheduled (or cancelled) at once. */
suspend fun setDigestNotify(on: Boolean) {
    if (on && !app.inbox.requestPermission()) {
        app.navigator.showSnackbar(tr("Allow Ilay's notifications to get your digest", "请允许 Ilay 发送通知以接收每日精选摘要"))
        return
    }
    app.settings.setDigestNotify(on)
    DigestNotifications.reschedule(app.context)
}

suspend fun pickDigestTime() {
    val t = DigestNotifications.pickTime(app.settings.value.digestTime) ?: return
    app.settings.setDigestTime(t)
    DigestNotifications.reschedule(app.context)
}

private const val EXPLAINED_KEY = "digestExplained"

/**
 * The communities editor: your subscriptions, favourites first, as a checklist of at
 * most [DigestModule.MAX_COMMUNITIES]; "Use my favourites", under the list, follows your
 * favourites again.
 */
suspend fun editDigestCommunities() {
    // A second tap while it loads or shows does nothing (it opened twice).
    if (editingCommunities) return
    editingCommunities = true
    try {
        editCommunities()
    } finally {
        editingCommunities = false
    }
}

@Volatile private var editingCommunities = false

private suspend fun editCommunities() {
    val subs = runCatching { app.repository.loadedSubscriptions ?: app.repository.getSubscribedSubreddits() }.getOrElse {
        app.navigator.showActionError(tr("load your subscriptions", "加载你的订阅"), it)
        return
    }
    val sorted = subs.sortedWith(compareBy<Subreddit>({ !it.userHasFavorited }, { it.name.lowercase() }))
    val start = app.digest.chosen.value ?: sorted.filter { it.userHasFavorited }.map { it.name.lowercase() }.take(DigestModule.MAX_COMMUNITIES)
    // Some(list): save it; Some(null): follow favourites; null: cancelled.
    val result = Overlays.show<Pair<List<String>?, Unit>> { done ->
        var picked by remember { mutableStateOf(start.toSet()) }
        val full = picked.size >= DigestModule.MAX_COMMUNITIES
        AlertDialog(
            onDismissRequest = { done(null) },
            title = { Text(tr("Digest communities", "精选摘要社区")) },
            text = {
                Column {
                    Text(
                        if (full) tr("That's ${DigestModule.MAX_COMMUNITIES}, the most a digest takes.", "已达上限（最多 ${DigestModule.MAX_COMMUNITIES} 个社区）。")
                        else tr("${picked.size} of up to ${DigestModule.MAX_COMMUNITIES}", "已选 ${picked.size} / ${DigestModule.MAX_COMMUNITIES}"),
                        fontSize = 13.sp,
                        color = if (full) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    if (sorted.isEmpty()) Text(tr("You haven't joined any communities yet.", "你尚未加入任何社区。"))
                    // Its share of what's left: on a short screen the button below stays in view.
                    LazyColumn(Modifier.weight(1f, fill = false).heightIn(max = 420.dp)) {
                        items(sorted, key = { it.name.lowercase() }) { s ->
                            val k = s.name.lowercase()
                            val on = k in picked
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = on || !full) { picked = if (on) picked - k else picked + k }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(on, null, enabled = on || !full)
                                Text(subredditName(s.name), Modifier.weight(1f).padding(start = 8.dp), fontWeight = if (on) FontWeight.Medium else null)
                                if (s.userHasFavorited) Icon(Icons.Rounded.Star, tr("Favourite", "收藏"), Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    // In the content, not where Cancel belongs: there it threw the list away
                    // for anyone backing out.
                    TextButton(onClick = { done(null to Unit) }) { Text(tr("Use my favourites", "使用我的收藏")) }
                }
            },
            dismissButton = { TextButton(onClick = { done(null) }) { Text(tr("Cancel", "取消")) } },
            // In the list's order, and without communities you've left since choosing them.
            confirmButton = { Button(onClick = { done(sorted.map { it.name.lowercase() }.filter { it in picked } to Unit) }) { Text(tr("Save", "保存")) } },
        )
    } ?: return
    app.digest.setCommunities(result.first)
}

/** The Communities row's subtitle. */
fun digestCommunitiesLabel(chosen: List<String>?): String = when {
    chosen == null -> tr("Your favourites", "你的收藏")
    chosen.isEmpty() -> tr("None chosen", "未选择")
    chosen.size <= 3 -> chosen.joinToString { subredditName(it) }
    else -> tr("${chosen.size} communities", "${chosen.size} 个社区")
}
