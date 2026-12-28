package com.bennybar.luli_for_reddit.feature.feed

import androidx.compose.material3.LocalContentColor
import com.bennybar.luli_for_reddit.ui.Loading
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bennybar.luli_for_reddit.app
import com.bennybar.luli_for_reddit.core.tr
import com.bennybar.luli_for_reddit.feature.home.createMulti
import com.bennybar.luli_for_reddit.model.Multireddit
import com.bennybar.luli_for_reddit.ui.Overlays
import com.bennybar.luli_for_reddit.ui.friendlyError
import kotlinx.coroutines.launch

/**
 * Add r/[subreddit] to one of your custom feeds (or take it out): your feeds,
 * ticked where it's already in (so it can't be added twice), and New feed,
 * which starts one with it. From a post's ⋮ menu and a community's top bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
suspend fun showAddToCustomFeed(subreddit: String) {
    Overlays.show<Unit> { done ->
        val cs = MaterialTheme.colorScheme
        val scope = rememberCoroutineScope()
        val multis by app.feed.multireddits.collectAsStateWithLifecycle()
        LaunchedEffect(Unit) { app.feed.loadMultireddits() }
        // The feed being changed right now (its row shows a spinner).
        var busy by remember { mutableStateOf<String?>(null) }

        fun contains(m: Multireddit) = m.subreddits.any { it.equals(subreddit, ignoreCase = true) }

        fun toggle(m: Multireddit) {
            if (busy != null) return
            busy = m.path
            val add = !contains(m)
            scope.launch {
                try {
                    if (add) app.repository.addSubredditToMulti(m.path.trimEnd('/'), subreddit)
                    else app.repository.removeSubredditFromMulti(m.path.trimEnd('/'), subreddit)
                    app.feed.loadMultireddits(force = true)
                    app.navigatorOrNull?.showSnackbar(
                        if (add) tr("Added r/$subreddit to ${m.displayName}", "已将 r/$subreddit 添加到 ${m.displayName}") else tr("Removed r/$subreddit from ${m.displayName}", "已将 r/$subreddit 从 ${m.displayName} 移除"),
                    )
                } catch (e: Exception) {
                    app.navigatorOrNull?.showSnackbar(tr("Couldn't change ${m.displayName}: ${friendlyError(e)}", "无法更改 ${m.displayName}：${friendlyError(e)}"))
                } finally {
                    busy = null
                }
            }
        }

        ModalBottomSheet(onDismissRequest = { done(null) }) {
            Column(Modifier.navigationBarsPadding().verticalScroll(rememberScrollState()).padding(bottom = 8.dp)) {
                Text(
                    tr("Add r/$subreddit to a custom feed", "将 r/$subreddit 添加到自定义订阅"),
                    Modifier.padding(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 8.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
                when (val m = multis) {
                    Async.Loading -> Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        Loading()
                    }
                    is Async.Error -> Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Text(tr("Couldn't load your custom feeds: ${friendlyError(m.error)}", "无法加载你的自定义订阅：${friendlyError(m.error)}"))
                        androidx.compose.material3.TextButton(onClick = { app.feed.loadMultireddits(force = true) }) { Text(tr("Retry", "重试")) }
                    }
                    is Async.Data -> for (multi in m.value) {
                        val inIt = contains(multi)
                        Tile(
                            title = { Text(multi.displayName) },
                            subtitle = { Text(if (inIt) tr("Has r/$subreddit · tap to remove", "已包含 r/$subreddit · 点击移除") else tr("${multi.subreddits.size} communities", "${multi.subreddits.size} 个社区")) },
                            leading = { Icon(Icons.Rounded.DynamicFeed, null, tint = cs.tertiary) },
                            trailing = {
                                when {
                                    busy == multi.path -> Loading(Modifier.size(24.dp), color = LocalContentColor.current)
                                    inIt -> Icon(Icons.Rounded.CheckCircle, tr("In this feed", "已在此订阅中"), tint = cs.primary)
                                }
                            },
                            onClick = { toggle(multi) },
                        )
                    }
                }
                Tile(
                    title = { Text(tr("New feed", "新建订阅")) },
                    subtitle = { Text(tr("Starts with r/$subreddit", "从 r/$subreddit 开始创建")) },
                    leading = { Icon(Icons.Rounded.Add, null) },
                    onClick = {
                        scope.launch {
                            if (createMulti(app.session.username, listOf(subreddit))) {
                                app.navigatorOrNull?.showSnackbar(tr("Created a feed with r/$subreddit", "已创建包含 r/$subreddit 的订阅"))
                                done(null)
                            }
                        }
                    },
                )
            }
        }
    }
}
