package com.bennybar.luli_for_reddit.settings

import androidx.compose.runtime.Immutable
import com.bennybar.luli_for_reddit.core.tr

/**
 * A filter chip at the top of the Home feed. Persisted by [id] (never change one) in
 * [PREFS_KEY]: their order, a hidden one as "-id".
 */
enum class HomeFeedChip(val id: String, private val labelEn: String, private val labelZh: String) {
    FOR_YOU("forYou", "For You", "为你推荐"),
    BLEND("blend", "Blend · Beta", "混合推荐 · 测试版"),
    HOME("home", "Home", "首页"),
    DIGEST("digest", "Digest", "精选摘要"),
    BEST("best", "Best", "最佳"),
    HOT("hot", "Hot", "热门"),
    NEW("new", "New", "最新"),
    TOP("top", "Top", "最热"),
    RISING("rising", "Rising", "上升"),
    ;

    val label: String get() = tr(labelEn, labelZh)

    companion object {
        const val PREFS_KEY = "homeFeedChips"

        /**
         * The stored order: unknown ids are dropped, missing chips are appended shown
         * in their default order, and at least one chip stays shown.
         */
        fun parse(stored: List<String>?): List<HomeFeedChipEntry> {
            val out = mutableListOf<HomeFeedChipEntry>()
            for (raw in stored.orEmpty()) {
                val chip = entries.firstOrNull { it.id == raw.removePrefix("-") } ?: continue
                if (out.none { it.chip == chip }) out += HomeFeedChipEntry(chip, !raw.startsWith("-"))
            }
            for (chip in entries) if (out.none { it.chip == chip }) out += HomeFeedChipEntry(chip, true)
            if (out.none { it.shown }) out[0] = out[0].copy(shown = true)
            return out
        }

        fun toPrefs(entries: List<HomeFeedChipEntry>): List<String> =
            entries.map { if (it.shown) it.chip.id else "-${it.chip.id}" }
    }
}

@Immutable
data class HomeFeedChipEntry(val chip: HomeFeedChip, val shown: Boolean)
