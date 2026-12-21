/*
 * 作者: gbin
 * 创建: 2026-12-21
 *
 * 描述: 应用入口，初始化手工依赖注入容器
 */
package com.gbin.meeting

import android.app.Application
import com.gbin.meeting.di.AppContainer

class MeetingApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer()
    }
}
