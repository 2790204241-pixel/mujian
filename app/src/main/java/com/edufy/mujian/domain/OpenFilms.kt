package com.edufy.mujian.domain

/**
 * 应用内置的离线示例短片（assets 下自带的演示 MP4），用于展示“放映厅”的播放与续播能力。
 * 这是随课设项目生成的演示素材，不涉及任何第三方版权内容。
 */
data class OpenFilm(
    val id: String,
    val title: String,
    val originalTitle: String,
    val description: String,
    val assetName: String,
    val durationLabel: String
)

object OpenFilms {
    val all: List<OpenFilm> = listOf(
        OpenFilm(
            id = "light",
            title = "光束之间",
            originalTitle = "LIGHT BETWEEN",
            description = "一束暖光穿过暗房，尘埃在光束里缓慢移动。没有台词，只有光、影与呼吸感，用来测试放映厅的色彩与续播。",
            assetName = "film_light.mp4",
            durationLabel = "00:20"
        ),
        OpenFilm(
            id = "city",
            title = "城市漫游",
            originalTitle = "CITY WALK",
            description = "夜晚的城市被抽象成流动的色块，镜头从街角一路滑向天台。内置演示短片，离线也能播放。",
            assetName = "film_city.mp4",
            durationLabel = "00:20"
        ),
        OpenFilm(
            id = "sea",
            title = "海风来信",
            originalTitle = "LETTER FROM THE SEA",
            description = "潮汐一层层推上来，像一封读不完的信。慢节奏的蓝绿色画面，适合在“继续观看”里留下进度。",
            assetName = "film_sea.mp4",
            durationLabel = "00:20"
        )
    )

    fun byId(id: String): OpenFilm? = all.firstOrNull { it.id == id }
}
