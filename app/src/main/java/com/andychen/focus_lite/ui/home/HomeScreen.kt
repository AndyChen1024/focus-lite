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
import androidx.compose.ui.text.style.TextAlign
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
            style = MaterialTheme.typography.headlineMedium,
        )
        if (uiState.emphasizePrimaryActions) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = uiState.primaryEntryTitle,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = uiState.primaryEntryHint,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        textAlign = TextAlign.Start,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }

        TrainingEntryCard(
            title = "舒尔特训练",
            description = "按 1 到 25 顺序点击，快速进入一轮专注训练。",
            buttonLabel = "开始舒尔特训练",
            enabled = uiState.canStartTraining,
            onClick = onStartSchulte,
            modifier = Modifier.padding(top = 16.dp),
        )
        TrainingEntryCard(
            title = "Stroop 训练",
            description = "按字体颜色作答，训练抑制控制和切换节奏。",
            buttonLabel = "开始 Stroop 训练",
            enabled = uiState.canStartTraining,
            onClick = onStartStroop,
            modifier = Modifier.padding(top = 12.dp),
        )

        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = "最近表现",
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(12.dp))

        LatestResultCard(latestResult = uiState.latestResult)

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "最近 7 次记录",
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(12.dp))
        if (uiState.recentResults.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "还没有训练记录。先开始一轮训练，最近记录会显示在这里。",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        } else {
            uiState.recentResults.forEach { result ->
                RecentResultItem(result = result)
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun TrainingEntryCard(
    title: String,
    description: String,
    buttonLabel: String,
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
                text = description,
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(
                onClick = onClick,
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            ) {
                Text(text = buttonLabel)
            }
        }
    }
}

@Composable
private fun LatestResultCard(latestResult: TrainingResult?) {
    Card(modifier = Modifier.fillMaxWidth()) {
        if (latestResult == null) {
            Text(
                text = "完成第一次训练后，这里会显示你刚刚完成的结果。",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "最近一次：${latestResult.mode.toDisplayName()} · ${latestResult.toPrimarySummary()}",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = latestResult.toSecondarySummary(),
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = formatDateTime(latestResult.completedAtMillis),
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodySmall,
                )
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

private fun formatReactionTime(reactionTimeMillis: Long): String {
    return "$reactionTimeMillis ms"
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

private fun TrainingResult.toSecondarySummary(): String = when (mode) {
    TrainingMode.SCHULTE -> "错误次数：$errorCount"
    TrainingMode.STROOP -> "平均反应：${formatReactionTime(averageReactionTimeMillis ?: 0L)} · 错误次数：$errorCount"
}
