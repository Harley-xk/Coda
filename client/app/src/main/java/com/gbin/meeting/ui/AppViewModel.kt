/*
 * 作者: gbin
 * 创建: 2026-12-10
 *
 * 描述: 原型阶段的共享状态容器，用假数据模拟录音、会后处理与说话人确认流程
 */
package com.gbin.meeting.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gbin.meeting.data.FakeMeetingRepository
import com.gbin.meeting.domain.model.MeetingSummary
import com.gbin.meeting.domain.model.ProcessingStep
import com.gbin.meeting.domain.model.SpeakerCluster
import com.gbin.meeting.domain.model.SummaryItem
import com.gbin.meeting.domain.model.TranscriptLine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppViewModel : ViewModel() {

    private val repository = FakeMeetingRepository

    val meetings: List<MeetingSummary> = repository.meetings

    // ---- 录音状态 ----

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _elapsedSeconds = MutableStateFlow(0)
    val elapsedSeconds: StateFlow<Int> = _elapsedSeconds.asStateFlow()

    private val _transcript = MutableStateFlow<List<TranscriptLine>>(emptyList())
    val transcript: StateFlow<List<TranscriptLine>> = _transcript.asStateFlow()

    private var sampleIndex = 0

    fun startRecording() {
        _isRecording.value = true
        _elapsedSeconds.value = 0
        _transcript.value = emptyList()
        sampleIndex = 0
    }

    /** 由页面每秒驱动一次，模拟流式字幕 */
    fun recordingTick() {
        if (!_isRecording.value) return
        _elapsedSeconds.value += 1
        if (_elapsedSeconds.value % 3 == 0 && sampleIndex < repository.transcriptSamples.size) {
            _transcript.value = _transcript.value + repository.transcriptSamples[sampleIndex]
            sampleIndex += 1
        }
    }

    fun stopRecording() {
        _isRecording.value = false
    }

    // ---- 会后处理 ----

    private val _steps = MutableStateFlow(initialSteps())
    val steps: StateFlow<List<ProcessingStep>> = _steps.asStateFlow()

    private var processingJob: Job? = null

    fun runProcessing(onFinished: () -> Unit) {
        if (processingJob?.isActive == true) return
        processingJob = viewModelScope.launch {
            _steps.value = initialSteps()
            _steps.value.indices.forEach { index ->
                _steps.value = _steps.value.mapIndexed { i, step ->
                    step.copy(done = i < index, active = i == index)
                }
                delay(900)
            }
            _steps.value = _steps.value.map { it.copy(done = true, active = false) }
            onFinished()
        }
    }

    // ---- 声纹与首次引导 ----

    // 原型阶段保存在内存中，重启后重置；后续由 DataStore 持久化
    private val _voiceprintEnabled = MutableStateFlow(false)
    val voiceprintEnabled: StateFlow<Boolean> = _voiceprintEnabled.asStateFlow()

    private val _onboardingCompleted = MutableStateFlow(false)
    val onboardingCompleted: StateFlow<Boolean> = _onboardingCompleted.asStateFlow()

    fun setVoiceprintEnabled(enabled: Boolean) {
        _voiceprintEnabled.value = enabled
    }

    fun completeOnboarding() {
        _onboardingCompleted.value = true
    }

    // ---- 说话人 ----

    private val _clusters = MutableStateFlow(repository.clusters())
    val clusters: StateFlow<List<SpeakerCluster>> = _clusters.asStateFlow()

    fun bindSpeaker(clusterId: String, name: String?) {
        _clusters.value = _clusters.value.map { cluster ->
            if (cluster.id == clusterId) cluster.copy(boundName = name) else cluster
        }
    }

    /** 原型演示：合并前两个簇 */
    fun mergeFirstTwoClusters() {
        val current = _clusters.value
        if (current.size < 2) return
        val first = current[0]
        val second = current[1]
        val merged = first.copy(
            label = "${first.label}+${second.label}",
            boundName = first.boundName ?: second.boundName,
            matchedName = first.matchedName ?: second.matchedName,
            matchConfidence = maxOf(first.matchConfidence ?: 0f, second.matchConfidence ?: 0f),
            hasConflict = false,
        )
        _clusters.value = buildList {
            add(merged)
            addAll(current.drop(2))
        }
    }

    /** 原型演示：拆分出一个新簇 */
    fun splitLastCluster() {
        val current = _clusters.value
        val extra = SpeakerCluster(
            id = "c-split-${current.size}",
            label = "D",
            durationLabel = "03:10",
            sampleQuote = "拆分出的新说话人（原型演示）",
        )
        _clusters.value = current + extra
    }

    // ---- 纪要 ----

    val summaryItems: List<SummaryItem> = repository.summaryItems()

    private fun initialSteps(): List<ProcessingStep> = listOf(
        ProcessingStep("转写整理", "整场音频分句与时间戳校准"),
        ProcessingStep("声纹提取", "逐句 CAM++ 提取声纹向量"),
        ProcessingStep("说话人聚类", "整场 AHC + VBx 重聚类，覆盖会中标签"),
        ProcessingStep("生成纪要", "云端 LLM 结构化输出并校验引用"),
    )
}
