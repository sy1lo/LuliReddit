package com.bennybar.luli_for_reddit.data

import com.bennybar.luli_for_reddit.core.tr

/** Sort options for post listings. Order matters: persisted by index (`defaultSort`). */
enum class PostSort(val path: String, private val labelEn: String, private val labelZh: String) {
    BEST("best", "Best", "最佳"),
    HOT("hot", "Hot", "热门"),
    NEWEST("new", "New", "最新"),
    TOP("top", "Top", "最热"),
    RISING("rising", "Rising", "上升");

    val label: String get() = tr(labelEn, labelZh)
    val needsTime: Boolean get() = this == TOP
}

enum class TopTime(val param: String, private val labelEn: String, private val labelZh: String) {
    HOUR("hour", "Now", "过去一小时"),
    DAY("day", "Today", "今天"),
    WEEK("week", "This week", "本周"),
    MONTH("month", "This month", "本月"),
    YEAR("year", "This year", "今年"),
    ALL("all", "All time", "全部时间");

    val label: String get() = tr(labelEn, labelZh)
}

/** Reddit comment sorts: id → label. */
val COMMENT_SORTS: List<Pair<String, String>>
    get() = listOf(
        "confidence" to tr("Best", "最佳"),
        "top" to tr("Top", "高赞"),
        "new" to tr("New", "最新"),
        "controversial" to tr("Controversial", "争议"),
        "old" to tr("Old", "最早"),
        "qa" to tr("Q&A", "问答"),
    )
