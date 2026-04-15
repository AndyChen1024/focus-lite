package com.andychen.focus_lite.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.andychen.focus_lite.model.SchulteSession
import com.andychen.focus_lite.model.StroopColor
import com.andychen.focus_lite.model.StroopSession
import com.andychen.focus_lite.model.TrainingMode
import com.andychen.focus_lite.model.TrainingResult
import com.andychen.focus_lite.ui.home.HomeScreen
import com.andychen.focus_lite.ui.home.HomeUiState
import com.andychen.focus_lite.ui.prestart.PreStartScreen
import com.andychen.focus_lite.ui.prestart.PreStartUiState
import com.andychen.focus_lite.ui.result.ResultScreen
import com.andychen.focus_lite.ui.schulte.SchulteScreen
import com.andychen.focus_lite.ui.stroop.StroopScreen

@Composable
fun FocusLiteApp(
    currentDestination: AppDestination,
    homeUiState: HomeUiState,
    preStartUiState: PreStartUiState,
    schulteSession: SchulteSession,
    stroopSession: StroopSession,
    showStroopFirstUseGuidance: Boolean,
    resultState: TrainingResult?,
    onNavigateToSchulte: () -> Unit,
    onNavigateToStroop: () -> Unit,
    onStartTraining: () -> Unit,
    onSchulteNumberClick: (Int) -> Unit,
    onStroopAnswer: (StroopColor) -> Unit,
    onStroopPromptTimeout: (Int) -> Unit,
    onReplaySchulte: () -> Unit,
    onReplayStroop: () -> Unit,
    onNavigateToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        when (currentDestination) {
            AppDestination.Home -> HomeScreen(
                uiState = homeUiState,
                onStartSchulte = onNavigateToSchulte,
                onStartStroop = onNavigateToStroop,
                modifier = Modifier.padding(innerPadding),
            )

            AppDestination.PreStart -> PreStartScreen(
                uiState = preStartUiState,
                onStartTraining = onStartTraining,
                onBack = onNavigateToHome,
                modifier = Modifier.padding(innerPadding),
            )

            AppDestination.Schulte -> SchulteScreen(
                session = schulteSession,
                onNumberClick = onSchulteNumberClick,
                onExitTraining = onNavigateToHome,
                modifier = Modifier.padding(innerPadding),
            )

            AppDestination.Stroop -> StroopScreen(
                session = stroopSession,
                showFirstUseGuidance = showStroopFirstUseGuidance,
                promptTimeLimitMillis = MainViewModel.DEFAULT_STROOP_PROMPT_TIME_LIMIT_MILLIS,
                onStartRound = onStartTraining,
                onAnswer = onStroopAnswer,
                onPromptTimeout = onStroopPromptTimeout,
                onExitTraining = onNavigateToHome,
                modifier = Modifier.padding(innerPadding),
            )

            AppDestination.Result -> ResultScreen(
                resultState = resultState,
                onReplay = when (resultState?.mode) {
                    TrainingMode.STROOP -> onReplayStroop
                    else -> onReplaySchulte
                },
                onBackHome = onNavigateToHome,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}
