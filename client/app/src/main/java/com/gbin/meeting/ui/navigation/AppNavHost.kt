/*
 * 作者: gbin
 * 创建: 2026-12-10
 *
 * 描述: 原型阶段的导航图与全局 Snackbar，连接页面与共享状态
 */
package com.gbin.meeting.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gbin.meeting.R
import com.gbin.meeting.ui.AppViewModel
import com.gbin.meeting.ui.screens.HomeScreen
import com.gbin.meeting.ui.screens.OnboardingScreen
import com.gbin.meeting.ui.screens.ProcessingScreen
import com.gbin.meeting.ui.screens.RecordingScreen
import com.gbin.meeting.ui.screens.SettingsScreen
import com.gbin.meeting.ui.screens.SpeakerConfirmScreen
import com.gbin.meeting.ui.screens.SummaryScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AppNavHost(viewModel: AppViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // 首次启动进入引导页；完成状态只在启动时读取一次，避免运行中导航图重建
    val startDestination = remember {
        if (viewModel.onboardingCompleted.value) "home" else "welcome"
    }

    val listenMessage = stringResource(R.string.speakers_listen_toast)
    val mergeMessage = stringResource(R.string.speakers_merge_toast)
    val splitMessage = stringResource(R.string.speakers_split_toast)
    val voiceprintOnMessage = stringResource(R.string.settings_voiceprint_enabled)
    val voiceprintOffMessage = stringResource(R.string.settings_voiceprint_disabled)
    val voiceprintExportMessage = stringResource(R.string.settings_voiceprint_export_toast)
    val voiceprintClearedMessage = stringResource(R.string.settings_voiceprint_cleared_toast)
    val clearMessage = stringResource(R.string.settings_clear_toast)
    val exportMessage = stringResource(R.string.summary_export_toast)

    fun showMessage(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable("welcome") {
                OnboardingScreen(
                    onEnableVoiceprint = {
                        viewModel.setVoiceprintEnabled(true)
                        viewModel.completeOnboarding()
                        showMessage(voiceprintOnMessage)
                        navController.navigate("home") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    },
                    onSkip = {
                        viewModel.completeOnboarding()
                        navController.navigate("home") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    },
                )
            }

            composable("home") {
                HomeScreen(
                    meetings = viewModel.meetings,
                    onStartMeeting = { navController.navigate("recording") },
                    onOpenSettings = { navController.navigate("settings") },
                )
            }

            composable("recording") {
                val isRecording by viewModel.isRecording.collectAsStateWithLifecycle()
                val elapsedSeconds by viewModel.elapsedSeconds.collectAsStateWithLifecycle()
                val transcript by viewModel.transcript.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) { viewModel.startRecording() }
                LaunchedEffect(isRecording) {
                    while (isRecording) {
                        delay(1000)
                        viewModel.recordingTick()
                    }
                }

                RecordingScreen(
                    elapsedSeconds = elapsedSeconds,
                    transcript = transcript,
                    onFinish = {
                        viewModel.stopRecording()
                        navController.navigate("processing")
                    },
                    onBack = {
                        viewModel.stopRecording()
                        navController.popBackStack()
                    },
                )
            }

            composable("processing") {
                val steps by viewModel.steps.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) {
                    viewModel.runProcessing {
                        navController.navigate("speakers") {
                            popUpTo("recording") { inclusive = true }
                        }
                    }
                }
                ProcessingScreen(steps = steps)
            }

            composable("speakers") {
                val clusters by viewModel.clusters.collectAsStateWithLifecycle()
                SpeakerConfirmScreen(
                    clusters = clusters,
                    onListen = { showMessage(listenMessage) },
                    onBind = viewModel::bindSpeaker,
                    onMerge = {
                        viewModel.mergeFirstTwoClusters()
                        showMessage(mergeMessage)
                    },
                    onSplit = {
                        viewModel.splitLastCluster()
                        showMessage(splitMessage)
                    },
                    onConfirm = { navController.navigate("summary") },
                )
            }

            composable("summary") {
                SummaryScreen(
                    items = viewModel.summaryItems,
                    onExport = { showMessage(exportMessage) },
                    onDone = {
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    },
                )
            }

            composable("settings") {
                val voiceprintEnabled by viewModel.voiceprintEnabled.collectAsStateWithLifecycle()
                SettingsScreen(
                    voiceprintEnabled = voiceprintEnabled,
                    onBack = { navController.popBackStack() },
                    onVoiceprintToggled = { enabled ->
                        viewModel.setVoiceprintEnabled(enabled)
                        showMessage(if (enabled) voiceprintOnMessage else voiceprintOffMessage)
                    },
                    onExportVoiceprints = { showMessage(voiceprintExportMessage) },
                    onVoiceprintDataCleared = { showMessage(voiceprintClearedMessage) },
                    onClearData = { showMessage(clearMessage) },
                )
            }
        }
    }
}
