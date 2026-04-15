package com.andychen.focus_lite.ui.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.andychen.focus_lite.model.TrainingMode
import com.andychen.focus_lite.model.TrainingResult
import java.util.Locale

@Composable
fun ResultScreen(
    resultState: TrainingResult?,
    onReplay: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val result = resultState ?: return

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = result.mode.toResultTitle(),
            style = MaterialTheme.typography.headlineMedium,
        )
        when (result.mode) {
            TrainingMode.STROOP -> {
                Text(
                    text = "正确率：${result.accuracyPercent.toReadablePercent()}",
                    modifier = Modifier.padding(top = 16.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "平均反应时间：${result.averageReactionTimeMillis ?: 0L} ms",
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "错误次数：${result.errorCount}",
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }

            else -> {
                Text(
                    text = "耗时：${result.durationMillis?.toReadableSeconds() ?: "0.0 秒"}",
                    modifier = Modifier.padding(top = 16.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "错误次数：${result.errorCount}",
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        Button(
            onClick = onReplay,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
        ) {
            Text(text = "再来一次")
        }
        OutlinedButton(
            onClick = onBackHome,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        ) {
            Text(text = "返回首页")
        }
    }
}

private fun TrainingMode?.toResultTitle(): String = when (this) {
    TrainingMode.SCHULTE -> "舒尔特训练"
    TrainingMode.STROOP -> "Stroop 训练"
    null -> "训练结果"
}

private fun Long.toReadableSeconds(): String {
    return String.format(Locale.getDefault(), "%.1f 秒", this / 1000f)
}

private fun Float?.toReadablePercent(): String {
    return String.format(Locale.getDefault(), "%.0f%%", this ?: 0f)
}
