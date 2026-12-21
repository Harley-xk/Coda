/*
 * 作者: gbin
 * 创建: 2026-12-21
 *
 * 描述: 应用统一协程调度器，便于测试替换
 */
package com.gbin.meeting.common

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

data class AppDispatchers(
    val io: CoroutineDispatcher = Dispatchers.IO,
    val computation: CoroutineDispatcher = Dispatchers.Default,
    val main: CoroutineDispatcher = Dispatchers.Main,
)
