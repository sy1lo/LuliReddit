package com.bennybar.luli_for_reddit.feature.settings

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bennybar.luli_for_reddit.app
import com.bennybar.luli_for_reddit.core.tr
import com.bennybar.luli_for_reddit.settings.HomeFeedChip
import com.bennybar.luli_for_reddit.ui.Overlays
import com.bennybar.luli_for_reddit.ui.switchThumb

/**
 * Settings › Feed › Home feed chips: which chips show at the top of Home,
 * and in what order. At least one available chip must stay shown.
 */
internal fun showHomeFeedChips() {
    Overlays.launch { dismiss ->
        OverlaySheet<Unit>(done = { dismiss() }) { _ ->
            val s by app.settings.state.collectAsStateWithLifecycle()
            val items = s.homeFeedChips
            val signedIn = app.session.session?.anonymous == false
            fun available(chip: HomeFeedChip) = when (chip) {
                HomeFeedChip.BLEND, HomeFeedChip.HOME -> s.redditHomeAllowed
                HomeFeedChip.DIGEST -> s.digestEnabled && s.digestPlace == 0 && signedIn
                else -> true
            }
            val visibleCount = items.count { it.shown && available(it.chip) }

            SectionHeader(
                tr("Home feed chips", "首页标签"),
                tr("Shown at the top of Home, in this order (keep at least one)", "按此顺序显示在首页顶部（至少保留一项）"),
            )
            items.forEachIndexed { i, entry ->
                key(entry.chip) {
                    val isAvailable = available(entry.chip)
                    val locked = entry.shown && isAvailable && visibleCount <= 1
                    SettingTile(
                        entry.chip.label,
                        subtitle = when {
                            locked -> tr("At least one chip must stay shown", "至少保留一个可见标签")
                            (entry.chip == HomeFeedChip.BLEND || entry.chip == HomeFeedChip.HOME) && !s.redditHomeAllowed ->
                                tr("Enable Reddit Home (experimental) in Feed settings to use this", "需先在信息流设置中开启“Reddit 首页（实验性）”")
                            entry.chip == HomeFeedChip.DIGEST && !(s.digestEnabled && s.digestPlace == 0 && signedIn) ->
                                tr("Shown when Digest is enabled and placed as a Home chip", "仅在开启精选摘要且显示位置设为首页标签时生效")
                            else -> null
                        },
                        trailing = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { app.settings.setHomeFeedChips(items.toMutableList().apply { add(i - 1, removeAt(i)) }) },
                                    enabled = i > 0,
                                ) { Icon(Icons.Rounded.KeyboardArrowUp, tr("Move up", "上移")) }
                                IconButton(
                                    onClick = { app.settings.setHomeFeedChips(items.toMutableList().apply { add(i + 1, removeAt(i)) }) },
                                    enabled = i < items.lastIndex,
                                ) { Icon(Icons.Rounded.KeyboardArrowDown, tr("Move down", "下移")) }
                                Switch(
                                    checked = entry.shown,
                                    onCheckedChange = { v ->
                                        app.settings.setHomeFeedChips(items.toMutableList().apply { set(i, entry.copy(shown = v)) })
                                    },
                                    enabled = !locked,
                                    thumbContent = switchThumb(entry.shown),
                                )
                            }
                        },
                    )
                }
            }
            TextButton(onClick = { app.settings.setHomeFeedChips(null) }, Modifier.padding(start = 12.dp)) {
                Text(tr("Reset to default", "恢复默认"))
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
