/*
 * 作者: gbin
 * 创建: 2026-12-10
 *
 * 描述: 原型阶段使用的核心数据模型（会议、转写、说话人、纪要）
 */
package com.gbin.meeting.domain.model

/** 会议列表项 */
data class MeetingSummary(
    val id: String,
    val title: String,
    val dateLabel: String,
    val durationLabel: String,
    val speakerCount: Int,
)

/** 实时字幕行 */
data class TranscriptLine(
    val id: Int,
    val timeLabel: String,
    val text: String,
)

/** 会后说话人簇（原型中为 A/B/C 临时标签） */
data class SpeakerCluster(
    val id: String,
    val label: String,
    val durationLabel: String,
    val sampleQuote: String,
    /** 用户主动绑定或纠正后的姓名，优先于声纹预填 */
    val boundName: String? = null,
    /** 声纹库预填姓名：仅作草稿，整体确认后才写入绑定 */
    val matchedName: String? = null,
    /** 声纹匹配相似度（0–1），低于阈值时不预填 */
    val matchConfidence: Float? = null,
    /** 与其他簇匹配到同一姓名，需用户处理 */
    val hasConflict: Boolean = false,
) {
    /** 页面展示名：用户修改优先，其次是声纹库预填，均为空即待确认 */
    val displayName: String?
        get() = boundName ?: matchedName
}

/** 纪要分区 */
enum class SummarySection(val title: String) {
    TOPIC("议题"),
    DECISION("决议"),
    TODO("待办"),
}

/** 纪要条目：必须携带原文时间戳引用（产品红线） */
data class SummaryItem(
    val section: SummarySection,
    val text: String,
    val timestamp: String,
    val speaker: String,
    val owner: String? = null,
    val due: String? = null,
    val quote: String,
)

/** 会后处理步骤 */
data class ProcessingStep(
    val title: String,
    val detail: String,
    val done: Boolean = false,
    val active: Boolean = false,
)
