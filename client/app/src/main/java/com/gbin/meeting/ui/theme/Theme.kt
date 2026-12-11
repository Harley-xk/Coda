/*
 * 作者: gbin
 * 创建: 2026-12-10
 *
 * 描述: 应用主题入口，组合颜色、字体、形状与业务语义色
 */
package com.gbin.meeting.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun MeetingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val meetingColors = if (darkTheme) DarkMeetingColors else LightMeetingColors

    CompositionLocalProvider(LocalMeetingColors provides meetingColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MeetingTypography,
            shapes = MeetingShapes,
            content = content,
        )
    }
}
