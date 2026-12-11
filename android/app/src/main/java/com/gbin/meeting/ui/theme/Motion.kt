/*
 * 作者: gbin
 * 创建: 2026-12-11
 *
 * 描述: 应用动效时长、缓动与弹簧参数 token
 */
package com.gbin.meeting.ui.theme

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring

object MeetingMotion {
    const val standardDurationMillis = 220
    const val emphasizedDurationMillis = 400

    val standardEasing: Easing = FastOutSlowInEasing

    const val springDampingRatio = 0.8f
    val springStiffness = Spring.StiffnessMedium
}
