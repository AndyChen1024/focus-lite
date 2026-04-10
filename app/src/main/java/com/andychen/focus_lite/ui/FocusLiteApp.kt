package com.andychen.focus_lite.ui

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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.andychen.focus_lite.ui.theme.FocusliteTheme

@Composable
fun FocusLiteApp(
    currentDestination: AppDestination,
    schulteUiState: SchulteUiState,
    resultState: SchulteUiState.Completed?,
    onNavigateToSchulte: () -> Unit,
    onSchulteNumberClick: (Int) -> Unit,
    onNavigateToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        when (currentDestination) {
            AppDestination.Home -> HomeScreen(
                onStartSchulte = onNavigateToSchulte,
                modifier = Modifier.padding(innerPadding),
            )

            AppDestination.Schulte -> SchulteScreen(
                uiState = schulteUiState,
                onNumberClick = onSchulteNumberClick,
                modifier = Modifier.padding(innerPadding),
            )

            AppDestination.Result -> ResultScreen(
                resultState = resultState,
                onBackHome = onNavigateToHome,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

@Composable
private fun HomeScreen(
    onStartSchulte: () -> Unit,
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
            text = "Home",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "点击开始，进入舒尔特训练。",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
        )
        Button(
            onClick = onStartSchulte,
            modifier = Modifier.padding(top = 24.dp),
        ) {
            Text(text = "开始舒尔特训练")
        }
    }
}

@Composable
private fun SchulteScreen(
    uiState: SchulteUiState,
    onNumberClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (uiState) {
        SchulteUiState.Idle -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "训练尚未开始")
        }

        is SchulteUiState.Completed -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "训练已完成，正在跳转结果页")
        }

        is SchulteUiState.Running -> Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            Text(
                text = "当前应点击：${uiState.nextExpectedNumber}",
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = "错误次数：${uiState.errorCount}",
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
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
                items(uiState.numbers) { number ->
                    val isCompletedNumber = number < uiState.nextExpectedNumber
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
}

@Composable
private fun ResultScreen(
    resultState: SchulteUiState.Completed?,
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
            text = "Result",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "耗时：${resultState?.durationMillis ?: 0} ms",
            modifier = Modifier.padding(top = 16.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = "错误次数：${resultState?.errorCount ?: 0}",
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
        Button(
            onClick = onBackHome,
            modifier = Modifier.padding(top = 24.dp),
        ) {
            Text(text = "返回首页")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomePreview() {
    FocusliteTheme {
        FocusLiteApp(
            currentDestination = AppDestination.Home,
            schulteUiState = SchulteUiState.Idle,
            resultState = null,
            onNavigateToSchulte = {},
            onSchulteNumberClick = {},
            onNavigateToHome = {},
        )
    }
}
