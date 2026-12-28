package com.bennybar.luli_for_reddit.feature.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bennybar.luli_for_reddit.app
import com.bennybar.luli_for_reddit.core.tr
import com.bennybar.luli_for_reddit.feature.post.copyToClipboard

/**
 * Settings › Feed › Feed activity (#470): the frontpage's loads, newest first, to copy into
 * a "the feed didn't refresh" report.
 */
@Composable
fun FeedActivityScreen() {
    val cs = MaterialTheme.colorScheme
    val lines by FeedLog.lines.collectAsStateWithLifecycle()
    val s by app.settings.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { FeedLog.open() }
    val settingsLine = tr(
        "Keep feed for ${s.feedKeepMinutes} min · Refresh feed on open ${if (s.refreshFeedOnOpen) "on" else "off"}",
        "保留信息流 ${s.feedKeepMinutes} 分钟 · 打开时刷新：${if (s.refreshFeedOnOpen) "开" else "关"}",
    )

    Scaffold(
        topBar = {
            BloomTopBar(tr("Feed activity", "信息流活动"), actions = {
                if (lines.isNotEmpty()) {
                    TextButton(onClick = {
                        copyToClipboard("Ilay ${com.bennybar.luli_for_reddit.BuildConfig.VERSION_NAME} · $settingsLine\n" + lines.joinToString("\n"))
                    }) { Text(tr("Copy", "复制")) }
                    TextButton(onClick = { FeedLog.clear() }) { Text(tr("Clear", "清空")) }
                }
            })
        },
        containerColor = cs.surface,
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(top = padding.calculateTopPadding()),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 130.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            item(key = "about") {
                Text(
                    tr(
                        "When your feeds loaded (Home, For You, communities), what started it and what came back. If a feed shows " +
                            "old posts when you open Ilay, tap Copy and paste it into your report.\n\n$settingsLine",
                        "记录你的信息流（首页、为你推荐、社区）何时加载、由什么触发以及返回了什么结果。如果打开 Ilay 时信息流仍显示旧帖子，" +
                            "请点击“复制”并粘贴到问题反馈中。\n\n$settingsLine",
                    ),
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .background(cs.surfaceContainerLow, RoundedCornerShape(28.dp))
                        .padding(16.dp),
                    fontSize = 14.sp,
                    color = cs.onSurfaceVariant,
                )
            }
            if (lines.isEmpty()) {
                item(key = "empty") {
                    Text(tr("Nothing yet: loads will be listed here.", "暂无记录：加载记录会显示在这里。"), Modifier.padding(vertical = 16.dp), color = cs.onSurfaceVariant)
                }
            }
            itemsIndexed(lines, key = { i, _ -> i }) { _, line ->
                Text(line, fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 16.sp, color = cs.onSurface)
            }
        }
    }
}
