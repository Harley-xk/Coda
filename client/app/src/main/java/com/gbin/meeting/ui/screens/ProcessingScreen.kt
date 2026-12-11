/*
 * 作者: gbin
 * 创建: 2026-12-10
 *
 * 描述: 会后处理页：展示重聚类与纪要生成步骤（原型用假进度驱动）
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gbin.meeting.R
import com.gbin.meeting.domain.model.ProcessingStep
import com.gbin.meeting.ui.theme.MeetingTheme

@Composable
fun ProcessingScreen(steps: List<ProcessingStep>) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.processing_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = stringResource(R.string.processing_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.size(24.dp))
            steps.forEach { step ->
                StepRow(step = step)
                Spacer(modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun StepRow(step: ProcessingStep) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when {
            step.done -> {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }

            step.active -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                )
            }

            else -> {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = step.title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = step.detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProcessingScreenPreview() {
    MeetingTheme {
        ProcessingScreen(
            steps = listOf(
                ProcessingStep("转写整理", "整场音频分句与时间戳校准", done = true),
                ProcessingStep("声纹提取", "逐句 CAM++ 提取声纹向量", active = true),
                ProcessingStep("说话人聚类", "整场 AHC + VBx 重聚类，覆盖会中标签"),
                ProcessingStep("生成纪要", "云端 LLM 结构化输出并校验引用"),
            ),
        )
    }
}
