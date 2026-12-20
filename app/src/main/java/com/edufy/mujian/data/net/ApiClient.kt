package com.edufy.mujian.data.net

import android.content.Context
import com.edufy.mujian.util.Net
import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    const val BASE_URL = "https://api.bgm.tv/"

    fun create(context: Context): BgmApi {
        val gson = GsonBuilder().setLenient().create()
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(Net.okHttp(context))
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(BgmApi::class.java)
    }
}
