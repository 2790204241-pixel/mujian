package com.edufy.mujian.util

import android.content.Context
import android.provider.Settings
import okhttp3.OkHttpClient
import java.net.InetSocketAddress
import java.net.Proxy
import java.util.concurrent.TimeUnit

/**
 * 网络客户端统一入口。
 *
 * 除了统一超时与 User-Agent 之外，还会读取系统全局 HTTP 代理（模拟器/抓包调试时很实用）。
 * 真机没有设置代理时保持直连。
 */
object Net {
    const val USER_AGENT = "MujianCourse/1.0 (Android course project; student 202405100114)"

    fun okHttp(context: Context): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(request)
            }

        // 读取系统级代理，例如 adb shell settings put global http_proxy 10.0.2.2:7890
        runCatching {
            val raw = Settings.Global.getString(context.contentResolver, "http_proxy")
            if (!raw.isNullOrBlank() && raw.contains(":")) {
                val host = raw.substringBeforeLast(':').trim()
                val port = raw.substringAfterLast(':').toIntOrNull()
                if (host.isNotEmpty() && port != null && port in 1..65535) {
                    builder.proxy(Proxy(Proxy.Type.HTTP, InetSocketAddress(host, port)))
                }
            }
        }
        return builder.build()
    }
}
