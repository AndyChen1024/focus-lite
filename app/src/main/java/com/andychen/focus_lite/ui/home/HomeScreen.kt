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
import com.andychen.focus_lite.model.TrainingResult
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onStartSchulte: () -> Unit,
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
        Text(
            text = "每天花 3~5 分钟，马上开始一次舒尔特训练。",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            textAlign = TextAlign.Start,
            style = MaterialTheme.typography.bodyLarge,
        )
        Button(
            onClick = onStartSchulte,
            enabled = uiState.canStartTraining,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
        ) {
            Text(text = "开始舒尔特训练")
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "最近表现",
            style = MaterialTheme.typography.titleLarge,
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
                    text = "还没有训练记录。先完成一轮训练，结果会显示在这里。",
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
private fun LatestResultCard(latestResult: TrainingResult?) {
    Card(modifier = Modifier.fillMaxWidth()) {
        if (latestResult == null) {
            Text(
                text = "首次使用时，这里会显示你刚刚完成训练的结果。",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "最近一次：${formatDuration(latestResult.durationMillis)}",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "错误次数：${latestResult.errorCount}",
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
                text = "用时 ${formatDuration(result.durationMillis)} · 错误 ${result.errorCount} 次",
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

private fun formatDateTime(timestampMillis: Long): String {
    return DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
        .format(Date(timestampMillis))
}
