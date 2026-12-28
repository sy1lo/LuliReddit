package com.bennybar.luli_for_reddit.feature.settings

import com.bennybar.luli_for_reddit.ui.subredditName
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bennybar.luli_for_reddit.app
import com.bennybar.luli_for_reddit.core.tr
import com.bennybar.luli_for_reddit.feature.foryou.subLifts
import com.bennybar.luli_for_reddit.nav.LocalNavigator
import com.bennybar.luli_for_reddit.ui.Overlays
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

/**
 * Everything that shapes the "For You" feed, visible and undoable:
 * explicit choices, mutes, learned topics and communities, and a full reset.
 * All local and per-account. Long-press the title for local metrics.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ManageForYouScreen() {
    val nav = LocalNavigator.current
    val m = app.forYou
    val scope = rememberCoroutineScope()
    val cs = MaterialTheme.colorScheme
    val explicit by m.explicit.state.collectAsStateWithLifecycle()
    val mutedSet by m.muted.state.collectAsStateWithLifecycle()
    val weights by m.interest.state.collectAsStateWithLifecycle()
    val keywords by m.keywords.state.collectAsStateWithLifecycle()
    val subStats by m.subStats.state.collectAsStateWithLifecycle()
    @Suppress("UNUSED_VARIABLE")
    val docFreq by m.docFreq.state.collectAsStateWithLifecycle() // re-rank topics as rarity changes
    val df = m.docFreq

    val muted = mutedSet.sorted()
    // Learned topics, by how much they actually matter: weight × rarity.
    val topics = keywords.entries.filter { abs(it.value) >= 1 }
        .sortedByDescending { abs(it.value) * df.idf(it.key) }
        .take(20)
    val more = weights.entries.filter { it.value >= 3 }.sortedByDescending { it.value }
    // Also the communities you open under half as often as the rest (a lift of −0.7 or
    // less): that demotes them as much as downvotes do, and nothing here showed or undid it.
    val less = weights.entries.filter { it.value < 0 }.sortedBy { it.value }.map { it.key } +
        subLifts(subStats).filter { (sub, lift) -> lift <= -0.7 && (weights[sub] ?: 0.0) in 0.0..<3.0 }.keys
    val empty = explicit.isEmpty && muted.isEmpty() && topics.isEmpty() && less.isEmpty() && more.isEmpty()

    @Composable
    fun Sign(v: Int) = Icon(
        if (v > 0) Icons.Outlined.ThumbUp else Icons.Outlined.ThumbDown,
        null,
        tint = if (v > 0) cs.primary else cs.error,
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        tr("Manage For You", "管理为你推荐"),
                        Modifier.combinedClickable(onClick = {}, onLongClick = { scope.launch { showMetrics() } }),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { nav.pop() }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr("Back", "返回")) }
                },
            )
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(
            top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + 32.dp,
        )) {
            if (empty) item("empty") { EmptyState() }
            if (!explicit.isEmpty) {
                item("h:choices") { SectionHeader(tr("Your choices", "你的偏好"), tr("What you asked for with More / Less — these don't fade", "通过“更多 / 更少”设置的偏好 — 这些不会随时间衰减")) }
                for ((sub, v) in explicit.subs) {
                    item("sub:$sub") {
                        LeadingTile(
                            leading = { Sign(v) },
                            title = subredditName(sub),
                            subtitle = if (v > 0) tr("More from here", "多显示此社区") else tr("Less from here", "少显示此社区"),
                        ) { TextButton(onClick = { m.explicit.setSub(sub, 0) }) { Text(tr("Remove", "移除")) } }
                    }
                }
                for ((topic, v) in explicit.topics) {
                    item("topic:$topic") {
                        LeadingTile(
                            leading = { Sign(v) },
                            title = "“$topic”",
                            subtitle = if (v > 0) tr("More about this", "多显示此话题") else tr("Less about this", "少显示此话题"),
                        ) { TextButton(onClick = { m.explicit.setTopic(topic, 0) }) { Text(tr("Remove", "移除")) } }
                    }
                }
            }
            if (muted.isNotEmpty()) {
                item("h:muted") { SectionHeader(tr("Muted", "已静音"), tr("Hidden from For You entirely", "在“为你推荐”中完全隐藏")) }
                for (sub in muted) {
                    item("muted:$sub") {
                        SettingTile(
                            subredditName(sub), icon = Icons.AutoMirrored.Rounded.VolumeOff,
                            trailing = { TextButton(onClick = { m.muted.toggle(sub) }) { Text(tr("Unmute", "取消静音")) } },
                        )
                    }
                }
            }
            if (topics.isNotEmpty()) {
                item("h:topics") { SectionHeader(tr("Topics", "话题"), tr("Learned from the titles you engage with", "根据你互动过的帖子标题学习")) }
                for (e in topics) {
                    item("kw:${e.key}") {
                        SettingTile(
                            "“${e.key}”",
                            icon = if (e.value > 0) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Rounded.TrendingDown,
                            trailing = {
                                Row {
                                    TextButton(onClick = { m.keywords.reset(e.key) }) { Text(tr("Reset", "重置")) }
                                    TextButton(onClick = {
                                        m.keywords.reset(e.key)
                                        m.explicit.setTopic(e.key, -1)
                                    }) { Text(tr("Less", "减少")) } // it demotes, as "Less about this" (it said Block)
                                }
                            },
                        )
                    }
                }
            }
            if (less.isNotEmpty()) {
                item("h:less") { SectionHeader(tr("Showing less", "减少显示"), tr("Learned from what you skip or downvote", "根据你跳过或反对的内容学习")) }
                for (sub in less) {
                    item("less:$sub") {
                        SettingTile(
                            subredditName(sub), icon = Icons.Outlined.ThumbDown,
                            trailing = {
                                TextButton(onClick = {
                                    m.interest.reset(sub)
                                    m.subStats.reset(sub)
                                }) { Text(tr("Reset", "重置")) }
                            },
                        )
                    }
                }
            }
            if (more.isNotEmpty()) {
                item("h:more") { SectionHeader(tr("Showing more", "更多显示"), tr("Learned favourites — reset to forget", "学习到的偏好社区 — 重置以清除")) }
                for (e in more) {
                    item("more:${e.key}") {
                        SettingTile(
                            subredditName(e.key), icon = Icons.Outlined.ThumbUp,
                            trailing = {
                                TextButton(onClick = {
                                    m.interest.reset(e.key)
                                    m.subStats.reset(e.key)
                                }) { Text(tr("Reset", "重置")) }
                            },
                        )
                    }
                }
            }
            item("reset") {
                Column(Modifier.padding(top = 12.dp)) {
                    OutlinedButton(
                        onClick = { scope.launch { confirmReset() } },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    ) {
                        Icon(Icons.Rounded.RestartAlt, null, Modifier.size(18.dp))
                        Spacer(Modifier.size(8.dp))
                        Text(tr("Reset For You", "重置为你推荐"))
                    }
                    Text(
                        tr(
                            "Learned signals fade by half in about two weeks; your explicit choices and mutes don't. " +
                                "Everything here stays on this device.",
                            "学习到的信号大约每两周衰减一半；你的主动偏好和静音设置不会衰减。所有数据仅保存在本设备。",
                        ),
                        fontSize = 12.5.sp,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp),
                    )
                }
            }
        }
    }
}

/** A tile whose leading slot is arbitrary content (the explicit-topic thumbs). */
@Composable
private fun LeadingTile(
    leading: @Composable () -> Unit,
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit,
) {
    androidx.compose.material3.ListItem(
        colors = androidx.compose.material3.ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
        leadingContent = leading,
        content = { Text(title) },
        supportingContent = { Text(subtitle) },
        trailingContent = trailing,
    )
}

@Composable
private fun EmptyState() {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().padding(start = 32.dp, top = 48.dp, end = 32.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(Icons.Rounded.Tune, null, Modifier.size(48.dp), tint = cs.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        Text(tr("Nothing to manage yet", "暂无可管理内容"), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            tr(
                "Long-press a For You post to tune it, or use its ⋯ menu. Your choices and what For You learns will show up here.",
                "长按“为你推荐”中的帖子或使用其 ⋯ 菜单来调整偏好。你的选择以及推荐算法学习到的内容会显示在这里。",
            ),
            textAlign = TextAlign.Center,
            color = cs.onSurfaceVariant,
        )
    }
}

private suspend fun confirmReset() {
    if (!confirmDialog(
            tr("Reset For You?", "重置为你推荐？"),
            tr("Forgets everything For You learned and your More / Less choices. Mutes are kept.", "这将清除“为你推荐”学习到的所有内容以及你的“更多 / 更少”偏好。已静音的社区会保留。"),
            tr("Reset", "重置"),
        )
    ) return
    val m = app.forYou
    m.interest.clear()
    m.keywords.clear()
    m.impressions.clear()
    m.explicit.clear()
    m.subStats.clear()
    m.typeStats.clear()
}

/** Local, never-uploaded counters for judging For You changes. */
private suspend fun showMetrics() {
    val m = app.forYou.metrics
    val t = m.totals()
    fun n(k: String) = t[k] ?: 0
    fun rate(opens: String, impr: String): String {
        val i = n(impr)
        return if (i == 0) "–" else String.format(Locale.ROOT, "%.1f%%", 100.0 * n(opens) / i)
    }
    val rows = buildList {
        add(tr("Seen (primary / discovery)", "已浏览（主要 / 发现）") to "${n("impr.primary")} / ${n("impr.discovery")}")
        add(tr("Open rate (primary)", "打开率（主要）") to rate("open.primary", "impr.primary"))
        add(tr("Open rate (discovery)", "打开率（发现）") to rate("open.discovery", "impr.discovery"))
        add(tr("Read 30s+ (primary / discovery)", "阅读 30秒以上（主要 / 发现）") to "${n("read30.primary")} / ${n("read30.discovery")}")
        add(tr("Votes", "投票数") to "${n("vote.primary") + n("vote.discovery")}")
        add(tr("More / Less taps", "更多 / 更少点击") to "${n("more")} / ${n("less")}")
        add(tr("Discovery appetite", "发现倾向") to String.format(Locale.ROOT, "%.2f", m.discoveryAppetite()))
        for (e in t.entries.filter { it.key.startsWith("src.ranked.") }.sortedByDescending { it.value }) {
            add(tr("Placed from ${e.key.substring(11)}", "来自 ${e.key.substring(11)} 的推荐") to "${e.value}")
        }
        // Per source and per feed slot, as rates per impression.
        fun rates(k: String) = listOf("open", "eng", "read30", "hide").joinToString(" · ") { rate("$it.$k", "imp.$k") }
        add(tr("Per source and slot", "按来源与位置") to tr("open · engaged · 30s+ · hidden", "打开 · 互动 · 30s+ · 隐藏"))
        for (e in t.entries.filter { it.key.startsWith("imp.src.") }.sortedByDescending { it.value }) {
            add(tr("${e.key.substring(8)} (${e.value} seen)", "${e.key.substring(8)}（浏览 ${e.value}）") to rates("src.${e.key.substring(8)}"))
        }
        for (b in listOf("0-9", "10-29", "30+")) add(tr("Slots $b (${n("imp.slot.$b")} seen)", "位置 $b（浏览 ${n("imp.slot.$b")}）") to rates("slot.$b"))
    }
    Overlays.show<Unit> { done ->
        AlertDialog(
            onDismissRequest = { done(null) },
            title = { Text(tr("For You · last 7 days", "为你推荐 · 最近 7 天")) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    for ((k, v) in rows) {
                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(k, Modifier.weight(1f))
                            Text(v, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(tr("On this device only. Never uploaded.", "仅保存在本设备，绝不上传。"), style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { done(null) }) { Text(tr("Close", "关闭")) } },
        )
    }
}
