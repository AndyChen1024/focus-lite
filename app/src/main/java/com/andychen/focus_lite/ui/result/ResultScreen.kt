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
import androidx.compose.ui.text.style.TextAlign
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
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "本次结果",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = resultState?.mode.toResultTitle(),
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.titleMedium,
        )
        when (resultState?.mode) {
            TrainingMode.STROOP -> {
                Text(
                    text = "正确率：${resultState.accuracyPercent.toReadablePercent()}",
                    modifier = Modifier.padding(top = 16.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "平均反应时间：${resultState.averageReactionTimeMillis ?: 0L} ms",
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "错误次数：${resultState.errorCount}",
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }

            else -> {
                Text(
                    text = "耗时：${resultState?.durationMillis?.toReadableSeconds() ?: "0.0 秒"}",
                    modifier = Modifier.padding(top = 16.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "错误次数：${resultState?.errorCount ?: 0}",
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        Text(
            text = resultState.toEncouragementCopy(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )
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

private fun TrainingResult?.toEncouragementCopy(): String {
    if (this == null) {
        return "完成训练后，这里会给你一个简单的反馈。"
    }
    return when {
        mode == TrainingMode.SCHULTE && errorCount == 0 -> "很好，整轮没有出错，继续保持。"
        mode == TrainingMode.SCHULTE && (durationMillis ?: Long.MAX_VALUE) <= 30_000 -> "这次完成得很快，再练一次试试看。"
        mode == TrainingMode.STROOP && (accuracyPercent ?: 0f) >= 80f -> "颜色识别很稳，继续保持这个节奏。"
        mode == TrainingMode.STROOP -> "已经完成一轮训练，再来一次会更有感觉。"
        else -> "已顺利完成，坚持练习就是进步。"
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
