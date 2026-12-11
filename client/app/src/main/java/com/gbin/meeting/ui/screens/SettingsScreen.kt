/*
 * 作者: gbin
 * 创建: 2026-12-10
 *
 * 描述: 设置页：声纹库开关、纪要模型、保留策略与合规说明（原型）
 */
package com.gbin.meeting.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gbin.meeting.R
import com.gbin.meeting.ui.theme.MeetingTheme

private val LLM_MODELS = listOf("DeepSeek", "豆包", "通义")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onVoiceprintToggled: (Boolean) -> Unit,
    onExportVoiceprints: () -> Unit,
    onVoiceprintDataCleared: () -> Unit,
    onClearData: () -> Unit,
) {
    var voiceprintEnabled by rememberSaveable { mutableStateOf(false) }
    var showConsentDialog by rememberSaveable { mutableStateOf(false) }
    var showDisableDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteVoiceprintDialog by rememberSaveable { mutableStateOf(false) }
    var selectedModel by rememberSaveable { mutableStateOf(LLM_MODELS.first()) }
    var modelMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.settings_voiceprint_title),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = voiceprintEnabled,
                            // 开启前必须先走独立同意流程，不能由开关直接生效
                            onCheckedChange = { desired ->
                                if (desired) showConsentDialog = true else showDisableDialog = true
                            },
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.settings_voiceprint_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (voiceprintEnabled) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.settings_voiceprint_status),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.settings_voiceprint_count),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row {
                            TextButton(onClick = onExportVoiceprints) {
                                Text(stringResource(R.string.settings_voiceprint_export))
                            }
                            TextButton(onClick = { showDeleteVoiceprintDialog = true }) {
                                Text(
                                    text = stringResource(R.string.settings_voiceprint_delete),
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.settings_llm_title),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Box {
                        TextButton(onClick = { modelMenuExpanded = true }) {
                            Text(selectedModel)
                        }
                        DropdownMenu(
                            expanded = modelMenuExpanded,
                            onDismissRequest = { modelMenuExpanded = false },
                        ) {
                            LLM_MODELS.forEach { model ->
                                DropdownMenuItem(
                                    text = { Text(model) },
                                    onClick = {
                                        selectedModel = model
                                        modelMenuExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.settings_retention_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.settings_retention_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.settings_compliance_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.settings_compliance_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            OutlinedButton(
                onClick = onClearData,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.settings_clear))
            }

            Text(
                text = "${stringResource(R.string.settings_version)} 0.1.0-prototype",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (showConsentDialog) {
        AlertDialog(
            onDismissRequest = { showConsentDialog = false },
            title = { Text(stringResource(R.string.settings_voiceprint_consent_title)) },
            text = { Text(stringResource(R.string.settings_voiceprint_consent_desc)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConsentDialog = false
                        voiceprintEnabled = true
                        onVoiceprintToggled(true)
                    },
                ) {
                    Text(stringResource(R.string.settings_voiceprint_consent_agree))
                }
            },
            dismissButton = {
                TextButton(onClick = { showConsentDialog = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            },
        )
    }

    if (showDisableDialog) {
        AlertDialog(
            onDismissRequest = { showDisableDialog = false },
            title = { Text(stringResource(R.string.settings_voiceprint_disable_title)) },
            text = { Text(stringResource(R.string.settings_voiceprint_disable_desc)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDisableDialog = false
                        voiceprintEnabled = false
                        onVoiceprintToggled(false)
                        onVoiceprintDataCleared()
                    },
                ) {
                    Text(
                        text = stringResource(R.string.settings_voiceprint_disable_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { showDisableDialog = false }) {
                        Text(stringResource(R.string.common_cancel))
                    }
                    TextButton(
                        onClick = {
                            showDisableDialog = false
                            voiceprintEnabled = false
                            onVoiceprintToggled(false)
                        },
                    ) {
                        Text(stringResource(R.string.settings_voiceprint_disable_only))
                    }
                }
            },
        )
    }

    if (showDeleteVoiceprintDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteVoiceprintDialog = false },
            title = { Text(stringResource(R.string.settings_voiceprint_delete_title)) },
            text = { Text(stringResource(R.string.settings_voiceprint_delete_desc)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteVoiceprintDialog = false
                        onVoiceprintDataCleared()
                    },
                ) {
                    Text(
                        text = stringResource(R.string.settings_voiceprint_delete_confirm),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteVoiceprintDialog = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    MeetingTheme {
        SettingsScreen(
            onBack = {},
            onVoiceprintToggled = {},
            onExportVoiceprints = {},
            onVoiceprintDataCleared = {},
            onClearData = {},
        )
    }
}
