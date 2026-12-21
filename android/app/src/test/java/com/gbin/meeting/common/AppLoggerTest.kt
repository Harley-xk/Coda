package com.gbin.meeting.common

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class AppLoggerTest {
    @Test
    fun `关闭调试时应丢弃 debug 日志但保留信息日志`() {
        val sink = RecordingSink()
        val logger = AppLogger(sink, debugEnabled = false)

        logger.debug("App", "debug")
        logger.info("App", "info")

        assertThat(sink.entries).hasSize(1)
        assertThat(sink.entries.single().level).isEqualTo(LogLevel.INFO)
    }

    @Test
    fun `开启调试时应输出 debug 日志`() {
        val sink = RecordingSink()
        val logger = AppLogger(sink, debugEnabled = true)

        logger.debug("App", "debug")

        assertThat(sink.entries.map { it.level }).containsExactly(LogLevel.DEBUG).inOrder()
    }

    @Test
    fun `警告与错误日志应透传异常`() {
        val sink = RecordingSink()
        val logger = AppLogger(sink, debugEnabled = false)
        val cause = IllegalStateException("boom")

        logger.warn("App", "warn", cause)
        logger.error("App", "error", cause)

        assertThat(sink.entries).hasSize(2)
        assertThat(sink.entries.map { it.throwable }).containsExactly(cause, cause).inOrder()
    }

    private class RecordingSink : LogSink {
        val entries = mutableListOf<LogEntry>()

        override fun write(level: LogLevel, tag: String, message: String, throwable: Throwable?) {
            entries += LogEntry(level, tag, message, throwable)
        }
    }

    private data class LogEntry(
        val level: LogLevel,
        val tag: String,
        val message: String,
        val throwable: Throwable?,
    )
}
