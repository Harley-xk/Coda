/*
 * 作者: gbin
 * 创建: 2026-12-11
 *
 * 描述: 应用颜色 token，含浅色 / 深色方案与纪要章节语义色
 */
package com.gbin.meeting.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

internal val LightColors =
    lightColorScheme(
        primary = Color(0xFF2F6B5E),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFB7E4D6),
        onPrimaryContainer = Color(0xFF00201A),
        secondary = Color(0xFF4B635C),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFCEE9E0),
        onSecondaryContainer = Color(0xFF07201A),
        background = Color(0xFFF6F8F5),
        onBackground = Color(0xFF141C19),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF141C19),
        surfaceVariant = Color(0xFFDBE5E0),
        onSurfaceVariant = Color(0xFF4F625B),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF2F7F4),
        surfaceContainer = Color(0xFFECF2EF),
        surfaceContainerHigh = Color(0xFFE6EDE9),
        surfaceContainerHighest = Color(0xFFE0E8E4),
        outline = Color(0xFF7D8F88),
        outlineVariant = Color(0xFFDCE5E0),
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
    )

internal val DarkColors =
    darkColorScheme(
        primary = Color(0xFF6FBFA9),
        onPrimary = Color(0xFF00201A),
        primaryContainer = Color(0xFF1F4A40),
        onPrimaryContainer = Color(0xFFB7E4D6),
        secondary = Color(0xFFA9B8B2),
        onSecondary = Color(0xFF173029),
        secondaryContainer = Color(0xFF2B3A35),
        onSecondaryContainer = Color(0xFFCEE9E0),
        background = Color(0xFF0E1412),
        onBackground = Color(0xFFE6EEE9),
        surface = Color(0xFF151C19),
        onSurface = Color(0xFFE6EEE9),
        surfaceVariant = Color(0xFF1C2521),
        onSurfaceVariant = Color(0xFFA9B8B2),
        surfaceContainerLowest = Color(0xFF090D0C),
        surfaceContainerLow = Color(0xFF111815),
        surfaceContainer = Color(0xFF151C19),
        surfaceContainerHigh = Color(0xFF1C2521),
        surfaceContainerHighest = Color(0xFF222D28),
        outline = Color(0xFF7D8F88),
        outlineVariant = Color(0xFF2B3733),
        error = Color(0xFFFF6B6B),
        onError = Color(0xFF3A0A0A),
    )

/**
 * Material 颜色方案之外的业务语义色。
 *
 * 页面不要直接使用十六进制颜色，统一从 [LocalMeetingColors] 读取。
 */
@Immutable
data class MeetingColors(
    val recording: Color,
    val recordingContainer: Color,
    val sectionTopic: Color,
    val sectionTopicContainer: Color,
    val sectionDecision: Color,
    val sectionDecisionContainer: Color,
    val sectionTodo: Color,
    val sectionTodoContainer: Color,
    val waveform: Color,
    val cardBorder: Color,
)

internal val LightMeetingColors =
    MeetingColors(
        recording = Color(0xFFC43F3F),
        recordingContainer = Color(0xFFFBE4E4),
        sectionTopic = Color(0xFF3D6FA8),
        sectionTopicContainer = Color(0xFFE8F0F8),
        sectionDecision = Color(0xFF2F6B5E),
        sectionDecisionContainer = Color(0xFFE3F0EB),
        sectionTodo = Color(0xFFB26A00),
        sectionTodoContainer = Color(0xFFFBF0DC),
        waveform = Color(0xFF2F6B5E),
        cardBorder = Color(0xFFDCE5E0),
    )

internal val DarkMeetingColors =
    MeetingColors(
        recording = Color(0xFFFF6B6B),
        recordingContainer = Color(0xFF3A1A1A),
        sectionTopic = Color(0xFF7FA8D8),
        sectionTopicContainer = Color(0xFF1B2A3A),
        sectionDecision = Color(0xFF6FBFA9),
        sectionDecisionContainer = Color(0xFF173029),
        sectionTodo = Color(0xFFE0A24A),
        sectionTodoContainer = Color(0xFF33260F),
        waveform = Color(0xFF6FBFA9),
        cardBorder = Color(0xFF2B3733),
    )

internal val LocalMeetingColors = staticCompositionLocalOf { LightMeetingColors }

/**
 * 读取业务语义色，用法与 [MaterialTheme.colorScheme] 对齐。
 */
val MaterialTheme.meetingColors: MeetingColors
    @Composable
    @ReadOnlyComposable
    get() = LocalMeetingColors.current
