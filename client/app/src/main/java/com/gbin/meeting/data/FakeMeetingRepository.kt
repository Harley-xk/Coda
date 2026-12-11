/*
 * 作者: gbin
 * 创建: 2026-12-10
 *
 * 描述: 原型阶段的假数据仓库，后续由 Room 数据层替换
 */
package com.gbin.meeting.data

import com.gbin.meeting.domain.model.MeetingSummary
import com.gbin.meeting.domain.model.SpeakerCluster
import com.gbin.meeting.domain.model.SummaryItem
import com.gbin.meeting.domain.model.SummarySection
import com.gbin.meeting.domain.model.TranscriptLine

object FakeMeetingRepository {

    val meetings: List<MeetingSummary> = listOf(
        MeetingSummary(
            id = "m-2026-1209",
            title = "移动端方案评审",
            dateLabel = "12 月 9 日 14:00",
            durationLabel = "58 分钟",
            speakerCount = 4,
        ),
        MeetingSummary(
            id = "m-2026-1208",
            title = "项目周会",
            dateLabel = "12 月 8 日 10:00",
            durationLabel = "32 分钟",
            speakerCount = 6,
        ),
    )

    val transcriptSamples: List<TranscriptLine> = listOf(
        TranscriptLine(1, "00:03", "今天主要过一下移动端方案的三个问题。"),
        TranscriptLine(2, "00:11", "端侧模型能不能跑，得先做真机验证。"),
        TranscriptLine(3, "00:24", "我建议 M0 先跑两小时连续录音，看看功耗发热。"),
        TranscriptLine(4, "00:31", "纪要的引用校验必须放在客户端，不能指望模型自觉。"),
        TranscriptLine(5, "00:45", "导出先做 Word，飞书集成放到 V1。"),
        TranscriptLine(6, "00:52", "那就把决策记下来，下周出 M0 结论。"),
    )

    fun clusters(): List<SpeakerCluster> = listOf(
        SpeakerCluster(
            id = "c-1",
            label = "A",
            durationLabel = "18:42",
            sampleQuote = "今天主要过一下移动端方案的三个问题。",
            matchedName = "张三",
            matchConfidence = 0.92f,
        ),
        SpeakerCluster(
            id = "c-2",
            label = "B",
            durationLabel = "12:05",
            sampleQuote = "我建议 M0 先跑两小时连续录音，看看功耗发热。",
            matchedName = "李四",
            matchConfidence = 0.86f,
        ),
        SpeakerCluster(
            id = "c-3",
            label = "C",
            durationLabel = "09:30",
            sampleQuote = "导出先做 Word，飞书集成放到 V1。",
            // 相似度低于阈值：不预填，标「待确认」
        ),
    )

    fun summaryItems(): List<SummaryItem> = listOf(
        SummaryItem(
            section = SummarySection.TOPIC,
            text = "移动端方案落地路径评审",
            timestamp = "00:03",
            speaker = "说话人 A",
            quote = "今天主要过一下移动端方案的三个问题。",
        ),
        SummaryItem(
            section = SummarySection.TOPIC,
            text = "端侧模型真机验证：功耗与准确率",
            timestamp = "00:11",
            speaker = "说话人 A",
            quote = "端侧模型能不能跑，得先做真机验证。",
        ),
        SummaryItem(
            section = SummarySection.DECISION,
            text = "M0 阶段先做两小时连续录音与功耗压测",
            timestamp = "00:24",
            speaker = "说话人 B",
            quote = "我建议 M0 先跑两小时连续录音，看看功耗发热。",
        ),
        SummaryItem(
            section = SummarySection.DECISION,
            text = "纪要引用校验放在客户端实现",
            timestamp = "00:31",
            speaker = "说话人 B",
            quote = "纪要的引用校验必须放在客户端，不能指望模型自觉。",
        ),
        SummaryItem(
            section = SummarySection.TODO,
            text = "输出 M0 验证结论",
            timestamp = "00:52",
            speaker = "说话人 C",
            owner = "王五",
            due = "12 月 17 日",
            quote = "那就把决策记下来，下周出 M0 结论。",
        ),
        SummaryItem(
            section = SummarySection.TODO,
            text = "完成 Word 导出原型",
            timestamp = "00:45",
            speaker = "说话人 C",
            owner = "李四",
            due = "12 月 15 日",
            quote = "导出先做 Word，飞书集成放到 V1。",
        ),
    )
}
