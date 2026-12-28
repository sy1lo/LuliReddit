package com.bennybar.luli_for_reddit.settings

import androidx.compose.runtime.Immutable
import com.bennybar.luli_for_reddit.core.tr

/**
 * A section of the Explore tab (#161). Persisted by [id] (never change one) in
 * [PREFS_KEY]: their order, a hidden one as "-id". Your communities aren't one:
 * they stay last, with the filter and sort.
 */
enum class ExploreSection(val id: String, private val labelEn: String, private val labelZh: String) {
    POPULAR("popular", "Popular", "热门"),
    ALL("all", "All", "全部"), // its own section since #171; "popular" was both before
    CUSTOM_FEEDS("customFeeds", "Custom feeds", "自定义订阅"),
    RECENTLY_VISITED("recentlyVisited", "Recently visited", "最近访问"),
    RECOMMENDED("recommended", "Recommended for you", "为你推荐"),
    POPULAR_COMMUNITIES("popularCommunities", "Popular communities", "热门社区"),
    FAVORITES("favorites", "Favorites", "收藏社区"),
    FOLLOWING("following", "Following", "关注"),
    ;

    val label: String get() = tr(labelEn, labelZh)

    /** A list of your communities: these sit under the filter, and give way to its results. */
    val isCommunityList get() = this == RECENTLY_VISITED || this == RECOMMENDED || this == FAVORITES || this == FOLLOWING

    companion object {
        const val PREFS_KEY = "exploreSections"

        /**
         * The stored order: ids it doesn't know are dropped, and sections missing from it
         * are added, shown, in their default order (the enum's: Explore before #161), so
         * sections added later still appear.
         */
        fun parse(stored: List<String>?): List<ExploreEntry> {
            val out = mutableListOf<ExploreEntry>()
            for (raw in stored.orEmpty()) {
                val section = ExploreSection.entries.firstOrNull { it.id == raw.removePrefix("-") } ?: continue
                if (out.none { it.section == section }) out += ExploreEntry(section, !raw.startsWith("-"))
            }
            // Stored before All had its own section (#171): "popular" was both, so All goes
            // right after it, shown or hidden as it was, not to the end.
            val popular = out.indexOfFirst { it.section == POPULAR }
            if (popular >= 0 && out.none { it.section == ALL }) out.add(popular + 1, ExploreEntry(ALL, out[popular].shown))
            for (section in ExploreSection.entries) if (out.none { it.section == section }) out += ExploreEntry(section, true)
            return out
        }

        fun toPrefs(entries: List<ExploreEntry>): List<String> = entries.map { if (it.shown) it.section.id else "-${it.section.id}" }
    }
}

@Immutable
data class ExploreEntry(val section: ExploreSection, val shown: Boolean)
