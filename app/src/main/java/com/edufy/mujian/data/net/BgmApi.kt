package com.edufy.mujian.data.net

import com.edufy.mujian.data.model.BgmCalendarDay
import com.edufy.mujian.data.model.BgmEpisodesResponse
import com.edufy.mujian.data.model.BgmSearchBody
import com.edufy.mujian.data.model.BgmSearchResponse
import com.edufy.mujian.data.model.BgmSubject
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Bangumi 开放 API（https://api.bgm.tv）。只使用无需登录的公开只读接口。
 */
interface BgmApi {
    @GET("calendar")
    suspend fun calendar(): List<BgmCalendarDay>

    @POST("v0/search/subjects")
    suspend fun searchSubjects(
        @Query("limit") limit: Int = 24,
        @Query("offset") offset: Int = 0,
        @Body body: BgmSearchBody
    ): BgmSearchResponse

    @GET("v0/subjects/{id}")
    suspend fun subject(@Path("id") id: Int): BgmSubject

    @GET("v0/episodes")
    suspend fun episodes(
        @Query("subject_id") subjectId: Int,
        @Query("type") type: Int = 0,
        @Query("limit") limit: Int = 200,
        @Query("offset") offset: Int = 0
    ): BgmEpisodesResponse
}
