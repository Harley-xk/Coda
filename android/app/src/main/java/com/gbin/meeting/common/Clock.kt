/*
 * 作者: gbin
 * 创建: 2026-12-21
 *
 * 描述: 可注入的时钟抽象，便于测试控制时间
 */
package com.gbin.meeting.common

fun interface Clock {
    fun nowMillis(): Long
}

object SystemWallClock : Clock {
    override fun nowMillis(): Long = System.currentTimeMillis()
}
