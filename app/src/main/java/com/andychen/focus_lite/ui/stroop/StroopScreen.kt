package com.andychen.focus_lite.ui.stroop

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.andychen.focus_lite.model.StroopAnswerStatus
import com.andychen.focus_lite.model.StroopColor
import com.andychen.focus_lite.model.StroopSession
import com.andychen.focus_lite.model.StroopSessionStatus
import kotlinx.coroutines.delay

@Composable
fun StroopScreen(
    session: StroopSession,
    promptTimeLimitMillis: Long,
    onAnswer: (StroopColor) -> Unit,
    onPromptTimeout: (Int) -> Unit,
    onExitTraining: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (session.status == StroopSessionStatus.IDLE) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(text = "训练尚未开始")
        }
        return
    }

    LaunchedEffect(session.currentPromptIndex, session.status) {
        if (session.isRunning) {
            delay(promptTimeLimitMillis)
            onPromptTimeout(session.currentPromptIndex)
        }
    }

    val prompt = session.currentPrompt ?: return
    var showExitDialog by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        Text(
            text = "Stroop 训练",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "看字体颜色，不看文字内容。",
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = "例如：字是“红”，但显示为蓝色时，应点“蓝”。",
            modifier = Modifier.padding(top = 6.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = "第 ${session.currentPromptIndex + 1} / ${session.totalPrompts} 题 · 限时 ${promptTimeLimitMillis / 1000} 秒",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedButton(
            onClick = { showExitDialog = true },
            modifier = Modifier.padding(top = 12.dp),
        ) {
            Text(text = "退出训练")
        }
        session.lastAnswerStatus?.let { answerStatus ->
            if (answerStatus != StroopAnswerStatus.CORRECT) {
                Text(
                    text = if (answerStatus == StroopAnswerStatus.TIMEOUT) {
                        "上一题已超时，继续下一题。"
                    } else {
                        "上一题答错了，继续下一题。"
                    },
                    modifier = Modifier.padding(top = 8.dp),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Text(
            text = prompt.word.label,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp),
            color = prompt.inkColor.toComposeColor(),
            style = MaterialTheme.typography.displayMedium,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StroopColor.entries.chunked(2).forEach { rowColors ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowColors.forEach { color ->
                        Button(
                            onClick = { onAnswer(color) },
                            modifier = Modifier
                                .weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = color.toComposeColor(),
                                contentColor = Color.White,
                            ),
                        ) {
                            Text(text = color.label)
                        }
                    }
                }
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        onExitTraining()
                    },
                ) {
                    Text(text = "确认退出")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showExitDialog = false }) {
                    Text(text = "继续训练")
                }
            },
            title = {
                Text(text = "退出本轮训练？")
            },
            text = {
                Text(text = "退出后本次训练不会计入成绩，也不会进入历史记录。")
            },
        )
    }
}

private fun StroopColor.toComposeColor(): Color = when (this) {
    StroopColor.RED -> Color(0xFFD32F2F)
    StroopColor.BLUE -> Color(0xFF1976D2)
    StroopColor.GREEN -> Color(0xFF388E3C)
    StroopColor.YELLOW -> Color(0xFFF9A825)
}
