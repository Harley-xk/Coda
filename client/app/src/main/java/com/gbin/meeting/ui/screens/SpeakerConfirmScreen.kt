/*
 * 作者: gbin
 * 创建: 2026-12-10
 *
 * 描述: 说话人确认页：试听采样、绑定姓名、合并与拆分（原型）
 */
package com.gbin.meeting.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gbin.meeting.R
import com.gbin.meeting.data.FakeMeetingRepository
import com.gbin.meeting.domain.model.SpeakerCluster
import com.gbin.meeting.ui.theme.MeetingTheme

private val BIND_CANDIDATES = listOf("张三", "李四", "王五")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeakerConfirmScreen(
    clusters: List<SpeakerCluster>,
    onListen: () -> Unit,
    onBind: (clusterId: String, name: String?) -> Unit,
    onMerge: () -> Unit,
    onSplit: () -> Unit,
    onConfirm: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.speakers_title)) },
                navigationIcon = {
                    IconButton(onClick = {}) {
                        // 原型不打断流程，确认前不允许返回
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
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
                .padding(horizontal = 16.dp),
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text(
                        text = stringResource(R.string.speakers_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(clusters, key = { it.id }) { cluster ->
                    SpeakerCard(
                        cluster = cluster,
                        onListen = onListen,
                        onBind = { name -> onBind(cluster.id, name) },
                        onMerge = onMerge,
                        onSplit = onSplit,
                    )
                }
            }

            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
            ) {
                Text(stringResource(R.string.speakers_confirm))
            }
        }
    }
}

@Composable
private fun SpeakerCard(
    cluster: SpeakerCluster,
    onListen: () -> Unit,
    onBind: (String?) -> Unit,
    onMerge: () -> Unit,
    onSplit: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = cluster.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cluster.boundName ?: stringResource(R.string.speakers_unbound),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "说话人 ${cluster.label} · ${cluster.durationLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(onClick = onListen) {
                    Text(stringResource(R.string.speakers_listen))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "“${cluster.sampleQuote}”",
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    TextButton(onClick = { menuExpanded = true }) {
                        Text(stringResource(R.string.speakers_bind))
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.speakers_unbound)) },
                            onClick = {
                                menuExpanded = false
                                onBind(null)
                            },
                        )
                        BIND_CANDIDATES.forEach { name ->
                            DropdownMenuItem(
                                text = { Text(name) },
                                onClick = {
                                    menuExpanded = false
                                    onBind(name)
                                },
                            )
                        }
                    }
                }
                TextButton(onClick = onMerge) {
                    Text(stringResource(R.string.speakers_merge))
                }
                TextButton(onClick = onSplit) {
                    Text(stringResource(R.string.speakers_split))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SpeakerConfirmScreenPreview() {
    MeetingTheme {
        SpeakerConfirmScreen(
            clusters = FakeMeetingRepository.clusters(),
            onListen = {},
            onBind = { _, _ -> },
            onMerge = {},
            onSplit = {},
            onConfirm = {},
        )
    }
}
