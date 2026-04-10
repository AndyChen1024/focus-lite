package com.andychen.focus_lite.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.andychen.focus_lite.model.SchulteSession
import com.andychen.focus_lite.model.TrainingResult
import com.andychen.focus_lite.ui.home.HomeScreen
import com.andychen.focus_lite.ui.home.HomeUiState
import com.andychen.focus_lite.ui.result.ResultScreen
import com.andychen.focus_lite.ui.schulte.SchulteScreen

@Composable
fun FocusLiteApp(
    currentDestination: AppDestination,
    homeUiState: HomeUiState,
    schulteSession: SchulteSession,
    resultState: TrainingResult?,
    onNavigateToSchulte: () -> Unit,
    onSchulteNumberClick: (Int) -> Unit,
    onReplaySchulte: () -> Unit,
    onNavigateToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        when (currentDestination) {
            AppDestination.Home -> HomeScreen(
                uiState = homeUiState,
                onStartSchulte = onNavigateToSchulte,
                modifier = Modifier.padding(innerPadding),
            )

            AppDestination.Schulte -> SchulteScreen(
                session = schulteSession,
                onNumberClick = onSchulteNumberClick,
                modifier = Modifier.padding(innerPadding),
            )

            AppDestination.Result -> ResultScreen(
                resultState = resultState,
                onReplay = onReplaySchulte,
                onBackHome = onNavigateToHome,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}
