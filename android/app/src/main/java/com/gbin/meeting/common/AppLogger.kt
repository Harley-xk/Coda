/*
 * 作者: gbin
 * 创建: 2026-12-21
 *
 * 描述: 统一日志入口，按构建类型控制调试输出
 */
package com.gbin.meeting.common

/**
 * 应用内唯一日志入口。
 *
 * 禁止向日志写入音频内容、转写原文、声纹向量 / 样本、姓名与手机号等敏感信息；
 * 调用方只允许传入会议 ID、说话人 ID 等脱敏标识。发布构建通过 [debugEnabled] 关闭 debug 输出。
 */
class AppLogger(
    private val sink: LogSink,
    private val debugEnabled: Boolean,
) {
    fun debug(tag: String, message: String) {
        if (!debugEnabled) return
        sink.write(LogLevel.DEBUG, tag, message, null)
    }

    fun info(tag: String, message: String) {
        sink.write(LogLevel.INFO, tag, message, null)
    }

    fun warn(tag: String, message: String, throwable: Throwable? = null) {
        sink.write(LogLevel.WARN, tag, message, throwable)
    }

    fun error(tag: String, message: String, throwable: Throwable? = null) {
        sink.write(LogLevel.ERROR, tag, message, throwable)
    }
}
