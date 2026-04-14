package com.andychen.focus_lite.ui

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import com.andychen.focus_lite.data.history.HistoryRepository
import com.andychen.focus_lite.model.SchulteSession
import com.andychen.focus_lite.model.StroopColor
import com.andychen.focus_lite.model.StroopPrompt
import com.andychen.focus_lite.model.StroopSession
import com.andychen.focus_lite.model.StroopSessionStatus
import com.andychen.focus_lite.model.TrainingResult
import com.andychen.focus_lite.ui.home.HomeUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToLong
import kotlin.random.Random

enum class AppDestination {
    Home,
    Schulte,
    Stroop,
    Result,
}

class MainViewModel(
    private val historyRepository: HistoryRepository,
    private val wallClock: () -> Long = { System.currentTimeMillis() },
    private val elapsedRealtimeClock: () -> Long = { SystemClock.elapsedRealtime() },
    private val shuffledNumbersProvider: () -> List<Int> = {
        (1..25).shuffled(Random(wallClock()))
    },
    private val stroopPromptsProvider: () -> List<StroopPrompt> = {
        defaultStroopPrompts(Random(wallClock()))
    },
    private val stroopPromptTimeLimitMillis: Long = DEFAULT_STROOP_PROMPT_TIME_LIMIT_MILLIS,
) : ViewModel() {
    private val _currentDestination = MutableStateFlow(AppDestination.Home)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _homeUiState = MutableStateFlow(historyRepository.getHomeUiState())
    val homeUiState: StateFlow<HomeUiState> = _homeUiState.asStateFlow()

    private val _schulteSession = MutableStateFlow(SchulteSession.idle())
    val schulteSession: StateFlow<SchulteSession> = _schulteSession.asStateFlow()

    private val _stroopSession = MutableStateFlow(StroopSession.idle())
    val stroopSession: StateFlow<StroopSession> = _stroopSession.asStateFlow()

    private val _resultState = MutableStateFlow<TrainingResult?>(null)
    val resultState: StateFlow<TrainingResult?> = _resultState.asStateFlow()

    fun navigateToSchulte() {
        _resultState.value = null
        _stroopSession.value = StroopSession.idle()
        _schulteSession.value = SchulteSession.start(
            numbers = shuffledNumbersProvider(),
            startedAtMillis = elapsedRealtimeClock(),
        )
        _currentDestination.value = AppDestination.Schulte
    }

    fun navigateToStroop() {
        _resultState.value = null
        _schulteSession.value = SchulteSession.idle()
        _stroopSession.value = StroopSession.start(
            prompts = stroopPromptsProvider(),
            startedAtMillis = elapsedRealtimeClock(),
        )
        _currentDestination.value = AppDestination.Stroop
    }

    fun replaySchulte() {
        navigateToSchulte()
    }

    fun replayStroop() {
        navigateToStroop()
    }

    fun onSchulteNumberClick(number: Int) {
        val currentSession = _schulteSession.value
        if (_currentDestination.value != AppDestination.Schulte || !currentSession.isRunning) {
            return
        }

        if (number == currentSession.nextExpectedNumber) {
            if (number == 25) {
                val completedResult = TrainingResult.schulte(
                    completedAtMillis = wallClock(),
                    durationMillis = elapsedRealtimeClock() - currentSession.startedAtMillis,
                    errorCount = currentSession.errorCount,
                )
                _schulteSession.value = currentSession.complete(lastTappedNumber = number)
                showCompletedResult(completedResult)
                return
            }

            _schulteSession.value = currentSession.withCorrectTap(clickedNumber = number)
            return
        }

        _schulteSession.value = currentSession.withIncorrectTap(clickedNumber = number)
    }

    fun onStroopAnswer(selectedColor: StroopColor) {
        val currentSession = _stroopSession.value
        if (_currentDestination.value != AppDestination.Stroop || !currentSession.isRunning) {
            return
        }

        val answeredAtMillis = elapsedRealtimeClock()
        val elapsedForPrompt = answeredAtMillis - currentSession.promptStartedAtMillis
        if (elapsedForPrompt > stroopPromptTimeLimitMillis) {
            finishOrAdvanceStroop(
                currentSession.timeout(currentSession.promptStartedAtMillis + stroopPromptTimeLimitMillis),
            )
            return
        }

        finishOrAdvanceStroop(currentSession.answer(selectedColor, answeredAtMillis))
    }

    fun onStroopPromptTimeout(promptIndex: Int) {
        val currentSession = _stroopSession.value
        if (_currentDestination.value != AppDestination.Stroop || !currentSession.isRunning) {
            return
        }
        if (currentSession.currentPromptIndex != promptIndex) {
            return
        }

        finishOrAdvanceStroop(
            currentSession.timeout(currentSession.promptStartedAtMillis + stroopPromptTimeLimitMillis),
        )
    }

    fun navigateToHome() {
        if (_currentDestination.value == AppDestination.Schulte && _schulteSession.value.isRunning) {
            _schulteSession.value = _schulteSession.value.abandon()
        }
        if (_currentDestination.value == AppDestination.Stroop && _stroopSession.value.isRunning) {
            _stroopSession.value = _stroopSession.value.abandon()
        }
        refreshHomeState()
        _currentDestination.value = AppDestination.Home
    }

    private fun finishOrAdvanceStroop(updatedSession: StroopSession) {
        _stroopSession.value = updatedSession
        if (updatedSession.status != StroopSessionStatus.COMPLETED) {
            return
        }

        val averageReactionTimeMillis = updatedSession.reactionTimesMillis
            .average()
            .roundToLong()
        val accuracyPercent = if (updatedSession.totalPrompts == 0) {
            0f
        } else {
            updatedSession.correctCount * 100f / updatedSession.totalPrompts
        }
        showCompletedResult(
            TrainingResult.stroop(
                completedAtMillis = wallClock(),
                accuracyPercent = accuracyPercent,
                averageReactionTimeMillis = averageReactionTimeMillis,
                errorCount = updatedSession.errorCount,
            ),
        )
    }

    private fun showCompletedResult(result: TrainingResult) {
        historyRepository.saveCompletedResult(result)
        _resultState.value = result
        refreshHomeState()
        _currentDestination.value = AppDestination.Result
    }

    private fun refreshHomeState() {
        _homeUiState.value = historyRepository.getHomeUiState()
    }

    companion object {
        const val DEFAULT_STROOP_PROMPT_COUNT: Int = 10
        const val DEFAULT_STROOP_PROMPT_TIME_LIMIT_MILLIS: Long = 2_000L

        private fun defaultStroopPrompts(random: Random): List<StroopPrompt> {
            val colors = StroopColor.entries
            return List(DEFAULT_STROOP_PROMPT_COUNT) {
                StroopPrompt(
                    word = colors[random.nextInt(colors.size)],
                    inkColor = colors[random.nextInt(colors.size)],
                )
            }
        }
    }
}
