package com.andychen.focus_lite

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import com.andychen.focus_lite.data.history.HistoryRepository
import com.andychen.focus_lite.data.history.SharedPrefsHistoryDataSource
import com.andychen.focus_lite.ui.FocusLiteApp
import com.andychen.focus_lite.ui.MainViewModel
import com.andychen.focus_lite.ui.MainViewModelFactory
import com.andychen.focus_lite.ui.theme.FocusliteTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels {
        MainViewModelFactory(
            historyRepository = HistoryRepository(
                dataSource = SharedPrefsHistoryDataSource(
                    sharedPreferences = getSharedPreferences(
                        SharedPrefsHistoryDataSource.PREFERENCES_NAME,
                        Context.MODE_PRIVATE,
                    ),
                ),
            ),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val currentDestination by viewModel.currentDestination.collectAsState()
            val homeUiState by viewModel.homeUiState.collectAsState()
            val preStartUiState by viewModel.preStartUiState.collectAsState()
            val schulteSession by viewModel.schulteSession.collectAsState()
            val stroopSession by viewModel.stroopSession.collectAsState()
            val showStroopFirstUseGuidance by viewModel.showStroopFirstUseGuidance.collectAsState()
            val resultState by viewModel.resultState.collectAsState()

            FocusliteTheme {
                FocusLiteApp(
                    currentDestination = currentDestination,
                    homeUiState = homeUiState,
                    preStartUiState = preStartUiState,
                    schulteSession = schulteSession,
                    stroopSession = stroopSession,
                    showStroopFirstUseGuidance = showStroopFirstUseGuidance,
                    resultState = resultState,
                    onNavigateToSchulte = viewModel::navigateToSchulte,
                    onNavigateToStroop = viewModel::navigateToStroop,
                    onStartTraining = viewModel::beginTraining,
                    onSchulteNumberClick = viewModel::onSchulteNumberClick,
                    onStroopAnswer = viewModel::onStroopAnswer,
                    onStroopPromptTimeout = viewModel::onStroopPromptTimeout,
                    onReplaySchulte = viewModel::replaySchulte,
                    onReplayStroop = viewModel::replayStroop,
                    onNavigateToHome = viewModel::navigateToHome,
                )
            }
        }
    }
}
