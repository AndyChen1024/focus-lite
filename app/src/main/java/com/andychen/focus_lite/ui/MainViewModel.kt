package com.andychen.focus_lite.ui

import androidx.lifecycle.ViewModel
import com.andychen.focus_lite.data.history.HistoryRepository
import com.andychen.focus_lite.model.SchulteSession
import com.andychen.focus_lite.model.TrainingResult
import com.andychen.focus_lite.ui.home.HomeUiState
import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

enum class AppDestination {
    Home,
    Schulte,
    Result,
}

class MainViewModel(
    private val historyRepository: HistoryRepository,
    private val wallClock: () -> Long = { System.currentTimeMillis() },
    private val elapsedRealtimeClock: () -> Long = { SystemClock.elapsedRealtime() },
    private val shuffledNumbersProvider: () -> List<Int> = {
        (1..25).shuffled(Random(wallClock()))
    },
) : ViewModel() {
    private val _currentDestination = MutableStateFlow(AppDestination.Home)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _homeUiState = MutableStateFlow(historyRepository.getHomeUiState())
    val homeUiState: StateFlow<HomeUiState> = _homeUiState.asStateFlow()

    private val _schulteSession = MutableStateFlow(SchulteSession.idle())
    val schulteSession: StateFlow<SchulteSession> = _schulteSession.asStateFlow()

    private val _resultState = MutableStateFlow<TrainingResult?>(null)
    val resultState: StateFlow<TrainingResult?> = _resultState.asStateFlow()

    fun navigateToSchulte() {
        _resultState.value = null
        _schulteSession.value = SchulteSession.start(
            numbers = shuffledNumbersProvider(),
            startedAtMillis = elapsedRealtimeClock(),
        )
        _currentDestination.value = AppDestination.Schulte
    }

    fun replaySchulte() {
        navigateToSchulte()
    }

    fun onSchulteNumberClick(number: Int) {
        val currentSession = _schulteSession.value
        if (_currentDestination.value != AppDestination.Schulte || !currentSession.isRunning) {
            return
        }

        if (number == currentSession.nextExpectedNumber) {
            if (number == 25) {
                val completedResult = TrainingResult(
                    completedAtMillis = wallClock(),
                    durationMillis = elapsedRealtimeClock() - currentSession.startedAtMillis,
                    errorCount = currentSession.errorCount,
                )
                _schulteSession.value = currentSession.complete(lastTappedNumber = number)
                historyRepository.saveCompletedResult(completedResult)
                _resultState.value = completedResult
                refreshHomeState()
                _currentDestination.value = AppDestination.Result
                return
            }

            _schulteSession.value = currentSession.withCorrectTap(clickedNumber = number)
            return
        }

        _schulteSession.value = currentSession.withIncorrectTap(clickedNumber = number)
    }

    fun navigateToHome() {
        if (_currentDestination.value == AppDestination.Schulte && _schulteSession.value.isRunning) {
            _schulteSession.value = _schulteSession.value.abandon()
        }
        refreshHomeState()
        _currentDestination.value = AppDestination.Home
    }

    private fun refreshHomeState() {
        _homeUiState.value = historyRepository.getHomeUiState()
    }
}
