package com.bennybar.luli_for_reddit.feature.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bennybar.luli_for_reddit.app
import com.bennybar.luli_for_reddit.core.tr
import com.bennybar.luli_for_reddit.feature.feed.MenuGroup
import com.bennybar.luli_for_reddit.feature.feed.MenuLabel
import com.bennybar.luli_for_reddit.ui.Overlays
import kotlinx.coroutines.launch

/** When 2.0.152 came out (2026-12-07 12:23 UTC): its menus ran every action as they opened (#414). */
private const val BUG_FROM = 1796646203000L
private const val DONE_KEY = "menuBugRepairDone"

private data class Repair(val homeSubs: Set<String>, val posts: Set<String>, val filters: Set<String>, val muted: Set<String>)

/**
 * Once, after 2.0.153: undo what 2.0.152's menus did by themselves (#414, #410, #411).
 * Each post ⋯ opened then hid the post (here and on Reddit), hid its community from the
 * front page for 7 days and filtered it out for good; For You's menu muted it. Shown only
 * when something was hidden since 2.0.152 came out, the sign of it. The time-stamped
 * hides are ticked; filters and mutes, which may be yours, are listed to pick.
 */
@OptIn(ExperimentalMaterial3Api::class)
suspend fun maybeRepairMenuBug() {
    val prefs = app.prefs
    if (prefs.getBool(DONE_KEY) == true) return
    prefs.setBool(DONE_KEY, true)
    val homeSubs = app.hiddenHomeSubs.addedSince(BUG_FROM)
    val posts = app.hiddenPosts.addedSince(BUG_FROM)
    if (homeSubs.isEmpty() && posts.isEmpty()) return
    val filters = app.contentFilters.value.subreddits.toSet()
    val muted = app.forYou.muted.value
    val picked = Overlays.show<Repair> { done ->
        val cs = MaterialTheme.colorScheme
        val subsOn = remember { mutableStateListOf<String>().apply { addAll(homeSubs) } }
        val postsOn = remember { mutableStateListOf(posts.isNotEmpty()) }
        val filtersOn = remember { mutableStateListOf<String>() }
        val mutedOn = remember { mutableStateListOf<String>() }

        @Composable
        fun Section(label: String, icon: ImageVector, items: Collection<String>, on: MutableList<String>) {
            if (items.isEmpty()) return
            Row(Modifier.fillMaxWidth().padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { MenuLabel(label) }
                TextButton(onClick = { if (on.size == items.size) on.clear() else { on.clear(); on.addAll(items) } }) {
                    Text(if (on.size == items.size) tr("Select none", "取消全选") else tr("Select all", "全选"))
                }
            }
            MenuGroup {
                for (s in items.sorted()) {
                    item("r/$s", icon, trailing = { Checkbox(s in on, onCheckedChange = null) }) {
                        if (s in on) on.remove(s) else on.add(s)
                    }
                }
            }
        }

        ModalBottomSheet(onDismissRequest = { done(null) }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            Column(Modifier.navigationBarsPadding().verticalScroll(rememberScrollState()).padding(bottom = 16.dp)) {
                Text(
                    tr("Undo 2.0.152's menu bug", "撤销 2.0.152 版本的菜单故障操作"),
                    Modifier.padding(horizontal = 20.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    tr(
                        "In 2.0.152 opening a menu ran its actions by itself: a post's ⋯ hid the post, hid its community " +
                            "from your front page and filtered it out, and For You's menu muted it. Pick what to undo. " +
                            "Filters and mutes you made yourself are listed too, so only the ones you tick are removed.",
                        "在 2.0.152 版本中，打开菜单会自动触发其操作：帖子菜单（⋯）会隐藏该帖子、将其社区从首页隐藏并加入过滤，而为你推荐菜单会将其静音。请选择要撤销的项目。你手动添加的过滤和静音也会一并列出，仅会移除你勾选的项。",
                    ),
                    Modifier.padding(start = 20.dp, top = 6.dp, end = 20.dp, bottom = 12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant,
                )
                if (posts.isNotEmpty()) {
                    MenuGroup {
                        item(
                            tr("Unhide ${posts.size} post${if (posts.size == 1) "" else "s"}", "取消隐藏 ${posts.size} 篇帖子"),
                            Icons.Outlined.VisibilityOff,
                            tr("Hidden since Dec 7, here and on Reddit", "自 12 月 7 日起隐藏（本地和 Reddit 均会恢复）"),
                            trailing = { Checkbox(postsOn[0], onCheckedChange = null) },
                        ) { postsOn[0] = !postsOn[0] }
                    }
                }
                Section(tr("Hidden from your front page for 7 days", "从首页隐藏 7 天"), Icons.Rounded.DoNotDisturbOn, homeSubs, subsOn)
                Section(tr("Filtered out (Content filters)", "已过滤（内容过滤）"), Icons.Outlined.FilterAlt, filters, filtersOn)
                Section(tr("Muted in For You", "已在为你推荐中静音"), Icons.AutoMirrored.Rounded.VolumeOff, muted, mutedOn)
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { done(null) }, Modifier.weight(1f)) { Text(tr("Keep as is", "保持原样")) }
                    Button(
                        onClick = { done(Repair(subsOn.toSet(), if (postsOn[0]) posts else emptySet(), filtersOn.toSet(), mutedOn.toSet())) },
                        Modifier.weight(1f),
                    ) { Text(tr("Undo selected", "撤销所选")) }
                }
            }
        }
    } ?: return
    picked.homeSubs.forEach(app.hiddenHomeSubs::remove)
    picked.filters.forEach { app.contentFilters.remove("subreddit", it) }
    picked.muted.forEach { if (app.forYou.muted.contains(it)) app.forYou.muted.toggle(it) }
    picked.posts.forEach(app.hiddenPosts::remove)
    app.navigatorOrNull?.showSnackbar(tr("Undone. Pull to refresh to see the posts.", "已撤销，下拉刷新即可查看这些帖子。"))
    // Reddit hid them too: unhide there, one at a time (best effort).
    if (picked.posts.isNotEmpty()) app.scope.launch {
        for (id in picked.posts) runCatching { app.repository.setHidden("t3_$id", false) }
    }
}
