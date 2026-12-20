package com.edufy.mujian.data.model

import com.google.gson.annotations.SerializedName

data class BgmImages(
    val large: String? = null,
    val common: String? = null,
    val medium: String? = null,
    val small: String? = null,
    val grid: String? = null
) {
    fun best(): String? = large ?: common ?: medium ?: small ?: grid
}

data class BgmRating(
    val total: Int = 0,
    val score: Double = 0.0,
    @SerializedName("rank") val rank: Int? = null
)

data class BgmTag(
    val name: String? = null,
    val count: Int = 0
)

data class BgmSubject(
    val id: Int = 0,
    val type: Int = 0,
    val name: String? = null,
    @SerializedName("name_cn") val nameCn: String? = null,
    val summary: String? = null,
    val date: String? = null,
    @SerializedName("air_date") val airDate: String? = null,
    @SerializedName("air_weekday") val airWeekday: Int? = null,
    val eps: Int = 0,
    @SerializedName("total_episodes") val totalEpisodes: Int = 0,
    val platform: String? = null,
    val images: BgmImages? = null,
    val rating: BgmRating? = null,
    val rank: Int? = null,
    val tags: List<BgmTag>? = null,
    @SerializedName("meta_tags") val metaTags: List<String>? = null,
    val url: String? = null
) {
    val safeName: String get() = name?.takeIf { it.isNotBlank() } ?: "未命名"
    val displayName: String get() = nameCn?.takeIf { it.isNotBlank() } ?: safeName
    val showOriginal: Boolean get() = !nameCn.isNullOrBlank() && !name.isNullOrBlank() && nameCn != name
    val poster: String? get() = images?.best()?.replaceFirst("http://", "https://")
    val safeScore: Double get() = rating?.score ?: 0.0
    val ratingTotal: Int get() = rating?.total ?: 0
    val safeRank: Int? get() = rating?.rank ?: rank
    val year: String get() = (date ?: airDate ?: "").take(4)
    val episodeTotal: Int get() = when {
        totalEpisodes > 0 -> totalEpisodes
        eps > 0 -> eps
        else -> 0
    }
    val tagsList: List<String>
        get() = (metaTags ?: emptyList())
            .filter { it.isNotBlank() }
            .ifEmpty { tags?.mapNotNull { it.name }?.filter { it.isNotBlank() }?.take(6) ?: emptyList() }
            .take(8)
    val kindLabel: String get() = when (type) {
        2 -> "动画"
        6 -> "三次元"
        else -> "影视"
    }
    val cleanSummary: String
        get() = (summary ?: "")
            .replace(Regex("\\[(/?)(b|i|u|url|color|size|img|quote|code|mask)[^\\]]*]"), "")
            .replace("\r", "")
            .trim()
}

data class BgmWeekday(
    val en: String? = null,
    val cn: String? = null,
    val ja: String? = null,
    val id: Int = 0
)

data class BgmCalendarDay(
    val weekday: BgmWeekday? = null,
    val items: List<BgmSubject> = emptyList()
)

data class BgmFilter(val type: List<Int>? = null)

data class BgmSearchBody(
    val keyword: String,
    val sort: String = "match",
    val filter: BgmFilter? = null
)

data class BgmSearchResponse(
    val data: List<BgmSubject> = emptyList(),
    val total: Int = 0,
    val limit: Int = 0,
    val offset: Int = 0
)

data class BgmEpisode(
    val id: Int = 0,
    val type: Int = 0,
    val name: String? = null,
    @SerializedName("name_cn") val nameCn: String? = null,
    val sort: Double = 0.0,
    val ep: Double? = null,
    val airdate: String? = null,
    val duration: String? = null,
    val desc: String? = null
)

data class BgmEpisodesResponse(
    val data: List<BgmEpisode> = emptyList(),
    val total: Int = 0,
    val limit: Int = 0,
    val offset: Int = 0
)
