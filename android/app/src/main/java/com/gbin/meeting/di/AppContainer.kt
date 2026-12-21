/*
 * 作者: gbin
 * 创建: 2026-12-21
 *
 * 描述: 应用级手工依赖注入容器
 */
package com.gbin.meeting.di

import com.gbin.meeting.BuildConfig
import com.gbin.meeting.common.AndroidLogSink
import com.gbin.meeting.common.AppDispatchers
import com.gbin.meeting.common.AppLogger
import com.gbin.meeting.common.Clock
import com.gbin.meeting.common.SystemWallClock

/**
 * 手工依赖注入容器（见 ADR-002）。
 *
 * 业务能力通过构造函数注入，禁止在业务代码中直接实例化具体实现。ASR、声纹、LLM 等 Provider
 * 随对应模块的设计文档落地后在此注册；页面与 ViewModel 不直接持有本容器。
 */
class AppContainer(
    val logger: AppLogger = AppLogger(AndroidLogSink(), BuildConfig.DEBUG),
    val clock: Clock = SystemWallClock,
    val dispatchers: AppDispatchers = AppDispatchers(),
)
