/*
 * 作者: gbin
 * 创建: 2026-12-10
 *
 * 描述: 时长与时间戳格式化工具
 */
package com.gbin.meeting.common

import java.util.Locale

/** 将秒数格式化为 mm:ss 或 hh:mm:ss */
fun formatDuration(totalSeconds: Int): String {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.ROOT, "%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.ROOT, "%02d:%02d", minutes, seconds)
    }
}
