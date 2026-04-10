package com.andychen.focus_lite.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

enum class AppDestination {
    Home,
    Schulte,
    Result,
}

sealed interface SchulteUiState {
    data object Idle : SchulteUiState

    data class Running(
        val numbers: List<Int>,
        val nextExpectedNumber: Int,
        val startTimeMillis: Long,
        val errorCount: Int,
    ) : SchulteUiState

    data class Completed(
        val durationMillis: Long,
        val errorCount: Int,
    ) : SchulteUiState
}

class MainViewModel : ViewModel() {
    private val _currentDestination = MutableStateFlow(AppDestination.Home)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _schulteUiState = MutableStateFlow<SchulteUiState>(SchulteUiState.Idle)
    val schulteUiState: StateFlow<SchulteUiState> = _schulteUiState.asStateFlow()

    private val _resultState = MutableStateFlow<SchulteUiState.Completed?>(null)
    val resultState: StateFlow<SchulteUiState.Completed?> = _resultState.asStateFlow()

    fun navigateToSchulte() {
        _resultState.value = null
        _schulteUiState.value = SchulteUiState.Running(
            numbers = (1..25).shuffled(Random(System.currentTimeMillis())),
            nextExpectedNumber = 1,
            startTimeMillis = System.currentTimeMillis(),
            errorCount = 0,
        )
        _currentDestination.value = AppDestination.Schulte
    }

    fun onSchulteNumberClick(number: Int) {
        val currentState = _schulteUiState.value as? SchulteUiState.Running ?: return

        if (number == currentState.nextExpectedNumber) {
            if (number == 25) {
                val completedState = SchulteUiState.Completed(
                    durationMillis = System.currentTimeMillis() - currentState.startTimeMillis,
                    errorCount = currentState.errorCount,
                )
                _schulteUiState.value = completedState
                _resultState.value = completedState
                _currentDestination.value = AppDestination.Result
                return
            }

            _schulteUiState.value = currentState.copy(
                nextExpectedNumber = currentState.nextExpectedNumber + 1,
            )
            return
        }

        _schulteUiState.value = currentState.copy(
            errorCount = currentState.errorCount + 1,
        )
    }

    fun navigateToHome() {
        _currentDestination.value = AppDestination.Home
    }
}
