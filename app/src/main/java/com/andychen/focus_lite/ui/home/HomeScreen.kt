package com.andychen.focus_lite.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.andychen.focus_lite.model.TrainingMode
import com.andychen.focus_lite.model.TrainingResult
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onStartSchulte: () -> Unit,
    onStartStroop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        Text(
            text = "今日训练",
            style = MaterialTheme.typography.titleMedium,
        )

        TrainingEntryCard(
            title = "舒尔特训练",
            subtitle = "视觉搜索",
            enabled = uiState.canStartTraining,
            onClick = onStartSchulte,
            modifier = Modifier.padding(top = 16.dp),
        )
        TrainingEntryCard(
            title = "Stroop 训练",
            subtitle = "颜色判断",
            enabled = uiState.canStartTraining,
            onClick = onStartStroop,
            modifier = Modifier.padding(top = 12.dp),
        )

        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = "最近记录",
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.recentResults.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "暂无记录",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        } else {
            uiState.recentResults.take(7).forEachIndexed { index, result ->
                RecentResultItem(result = result)
                if (index != uiState.recentResults.take(7).lastIndex) {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun TrainingEntryCard(
    title: String,
    subtitle: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = subtitle,
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(
                onClick = onClick,
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            ) {
                Text(text = "开始")
            }
        }
    }
}

@Composable
private fun RecentResultItem(result: TrainingResult) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = formatDateTime(result.completedAtMillis),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = "${result.mode.toDisplayName()} · ${result.toPrimarySummary()} · 错误 ${result.errorCount} 次",
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

private fun formatDuration(durationMillis: Long): String {
    val seconds = durationMillis / 1000f
    return String.format(Locale.getDefault(), "%.1f 秒", seconds)
}

private fun formatAccuracy(accuracyPercent: Float): String {
    return String.format(Locale.getDefault(), "%.0f%%", accuracyPercent)
}

private fun formatDateTime(timestampMillis: Long): String {
    return DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
        .format(Date(timestampMillis))
}

private fun TrainingMode.toDisplayName(): String = when (this) {
    TrainingMode.SCHULTE -> "舒尔特"
    TrainingMode.STROOP -> "Stroop"
}

private fun TrainingResult.toPrimarySummary(): String = when (mode) {
    TrainingMode.SCHULTE -> "用时 ${formatDuration(durationMillis ?: 0L)}"
    TrainingMode.STROOP -> "正确率 ${formatAccuracy(accuracyPercent ?: 0f)}"
}
