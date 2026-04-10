package com.andychen.focus_lite.ui.schulte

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.andychen.focus_lite.model.SchulteSession
import com.andychen.focus_lite.model.SchulteSessionStatus

@Composable
fun SchulteScreen(
    session: SchulteSession,
    onNumberClick: (Int) -> Unit,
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
        if (session.lastTapWasIncorrect) {
            Text(
                text = "刚刚点击错误，请继续按顺序点击。",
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
}
