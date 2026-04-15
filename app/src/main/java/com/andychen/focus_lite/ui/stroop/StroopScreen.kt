package com.andychen.focus_lite.ui.stroop

import android.os.SystemClock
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
import com.andychen.focus_lite.model.StroopColor
import com.andychen.focus_lite.model.StroopSession
import com.andychen.focus_lite.model.StroopSessionStatus
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun StroopScreen(
    session: StroopSession,
    showFirstUseGuidance: Boolean,
    promptTimeLimitMillis: Long,
    onStartRound: () -> Unit,
    onAnswer: (StroopColor) -> Unit,
    onPromptTimeout: (Int) -> Unit,
    onExitTraining: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (showFirstUseGuidance && session.status == StroopSessionStatus.IDLE) {
        Column(
            modifier = modifier.fillMaxSize(),
        ) {}
        return
    }

    if (session.status == StroopSessionStatus.IDLE) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
        ) {}
        return
    }

    LaunchedEffect(session.currentPromptIndex, session.status) {
        if (session.isRunning) {
            delay(promptTimeLimitMillis)
            onPromptTimeout(session.currentPromptIndex)
        }
    }

    val prompt = session.currentPrompt ?: return
    var remainingTimeMillis by remember(
        session.currentPromptIndex,
        session.promptStartedAtMillis,
        session.status,
    ) { mutableStateOf(promptTimeLimitMillis) }
    var showExitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(session.currentPromptIndex, session.promptStartedAtMillis, session.status) {
        if (!session.isRunning) {
            remainingTimeMillis = promptTimeLimitMillis
            return@LaunchedEffect
        }

        while (session.isRunning) {
            val elapsed = SystemClock.elapsedRealtime() - session.promptStartedAtMillis
            remainingTimeMillis = (promptTimeLimitMillis - elapsed).coerceAtLeast(0L)
            if (remainingTimeMillis == 0L) {
                break
            }
            delay(100L)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        Text(
            text = "${session.currentPromptIndex + 1}/${session.totalPrompts} · ${String.format(Locale.getDefault(), "%.1f", remainingTimeMillis / 1000f)} 秒",
            style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedButton(
            onClick = { showExitDialog = true },
            modifier = Modifier.padding(top = 12.dp),
        ) {
            Text(text = "退出训练")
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
                .padding(top = 28.dp),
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
                            modifier = Modifier.weight(1f),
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
                Text(text = "退出训练？")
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
