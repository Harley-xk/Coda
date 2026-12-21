/*
 * 作者: gbin
 * 创建: 2026-12-21
 *
 * 描述: 日志输出目标接口与 Android Log 实现
 */
package com.gbin.meeting.common

import android.util.Log

enum class LogLevel {
    DEBUG,
    INFO,
    WARN,
    ERROR,
}

fun interface LogSink {
    fun write(level: LogLevel, tag: String, message: String, throwable: Throwable?)
}

class AndroidLogSink : LogSink {
    override fun write(level: LogLevel, tag: String, message: String, throwable: Throwable?) {
        when (level) {
            LogLevel.DEBUG -> Log.d(tag, message, throwable)
            LogLevel.INFO -> Log.i(tag, message, throwable)
            LogLevel.WARN -> Log.w(tag, message, throwable)
            LogLevel.ERROR -> Log.e(tag, message, throwable)
        }
    }
}
