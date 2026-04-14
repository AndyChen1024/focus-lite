package com.andychen.focus_lite.ui.schulte

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.andychen.focus_lite.model.SchulteSession
import com.andychen.focus_lite.model.SchulteSessionStatus

@Composable
fun SchulteScreen(
    session: SchulteSession,
    onNumberClick: (Int) -> Unit,
    onExitTraining: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (session.status == SchulteSessionStatus.IDLE) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "训练尚未开始")
        }
        return
    }

    val feedbackColor by animateColorAsState(
        targetValue = if (session.lastTapWasIncorrect) {
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.32f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
        },
        label = "schulte_feedback_color",
    )
    val feedbackBorderColor by animateColorAsState(
        targetValue = if (session.lastTapWasIncorrect) {
            MaterialTheme.colorScheme.error.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        label = "schulte_feedback_border_color",
    )
    var showExitDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(
            text = "按顺序点击 1 到 25",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = "当前应点击：${session.nextExpectedNumber}",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = "错误次数：${session.errorCount}",
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
        OutlinedButton(
            onClick = { showExitDialog = true },
            modifier = Modifier.padding(top = 12.dp),
        ) {
            Text(text = "退出训练")
        }
        if (session.lastTapWasIncorrect) {
            Text(
                text = "刚刚点错了，继续按顺序找下一个数字。",
                modifier = Modifier.padding(top = 8.dp),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(
                    color = feedbackColor,
                    shape = RoundedCornerShape(20.dp),
                )
                .border(
                    width = 2.dp,
                    color = feedbackBorderColor,
                    shape = RoundedCornerShape(20.dp),
                )
                .padding(8.dp)
                .padding(top = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            userScrollEnabled = false,
        ) {
            items(session.numbers) { number ->
                val isCompletedNumber = number < session.nextExpectedNumber
                Button(
                    onClick = { onNumberClick(number) },
                    enabled = !isCompletedNumber,
                    modifier = Modifier.aspectRatio(1f),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                ) {
                    Text(
                        text = if (isCompletedNumber) "" else number.toString(),
                        style = MaterialTheme.typography.titleMedium,
                    )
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
