package com.andychen.focus_lite

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import com.andychen.focus_lite.ui.FocusLiteApp
import com.andychen.focus_lite.ui.MainViewModel
import com.andychen.focus_lite.ui.theme.FocusliteTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val currentDestination by viewModel.currentDestination.collectAsState()
            val schulteUiState by viewModel.schulteUiState.collectAsState()
            val resultState by viewModel.resultState.collectAsState()

            FocusliteTheme {
                FocusLiteApp(
                    currentDestination = currentDestination,
                    schulteUiState = schulteUiState,
                    resultState = resultState,
                    onNavigateToSchulte = viewModel::navigateToSchulte,
                    onSchulteNumberClick = viewModel::onSchulteNumberClick,
                    onNavigateToHome = viewModel::navigateToHome,
                )
            }
        }
    }
}
