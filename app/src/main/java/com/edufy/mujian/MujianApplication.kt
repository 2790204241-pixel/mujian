package com.edufy.mujian

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.edufy.mujian.data.local.MujianDatabase
import com.edufy.mujian.data.net.ApiClient
import com.edufy.mujian.companion.WidgetRefreshScheduler
import com.edufy.mujian.data.repo.MujianRepository
import com.edufy.mujian.util.Net
import com.edufy.mujian.work.ReminderScheduler

class MujianApplication : Application(), ImageLoaderFactory {

    val database: MujianDatabase by lazy { MujianDatabase.get(this) }
    val api by lazy { ApiClient.create(this) }
    val repository: MujianRepository by lazy { MujianRepository(this, database, api) }

    override fun onCreate() {
        super.onCreate()
        // 幂等同步：已有排期时不打断
        ReminderScheduler.sync(this, reschedule = false)
        // 伴生小组件的保底刷新（每 30 分钟一次；数据变化时还有即时刷新）
        WidgetRefreshScheduler.ensureScheduled(this)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .callFactory(Net.okHttp(this))
            .crossfade(true)
            .build()
    }
}
