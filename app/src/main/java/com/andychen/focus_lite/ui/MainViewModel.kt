package com.andychen.focus_lite.ui

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import com.andychen.focus_lite.data.history.HistoryRepository
import com.andychen.focus_lite.model.SchulteSession
import com.andychen.focus_lite.model.StroopColor
import com.andychen.focus_lite.model.StroopPrompt
import com.andychen.focus_lite.model.StroopSession
import com.andychen.focus_lite.model.StroopSessionStatus
import com.andychen.focus_lite.model.TrainingMode
import com.andychen.focus_lite.model.TrainingResult
import com.andychen.focus_lite.ui.home.HomeRecentResultUiState
import com.andychen.focus_lite.ui.home.HomeTrainingEntryUiState
import com.andychen.focus_lite.ui.home.HomeUiState
import com.andychen.focus_lite.ui.prestart.PreStartUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.DateFormat
import java.util.Date
import kotlin.math.roundToLong
import kotlin.random.Random

enum class AppDestination {
    Home,
    PreStart,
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
    private var pendingStroopPrompts: List<StroopPrompt> = emptyList()
    private var pendingTrainingMode: TrainingMode? = null

    private val _currentDestination = MutableStateFlow(AppDestination.Home)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _homeUiState = MutableStateFlow(buildHomeUiState())
    val homeUiState: StateFlow<HomeUiState> = _homeUiState.asStateFlow()

    private val _schulteSession = MutableStateFlow(SchulteSession.idle())
    val schulteSession: StateFlow<SchulteSession> = _schulteSession.asStateFlow()

    private val _stroopSession = MutableStateFlow(StroopSession.idle())
    val stroopSession: StateFlow<StroopSession> = _stroopSession.asStateFlow()

    private val _showStroopFirstUseGuidance = MutableStateFlow(false)
    val showStroopFirstUseGuidance: StateFlow<Boolean> = _showStroopFirstUseGuidance.asStateFlow()

    private val _preStartUiState = MutableStateFlow(PreStartUiState())
    val preStartUiState: StateFlow<PreStartUiState> = _preStartUiState.asStateFlow()

    private val _resultState = MutableStateFlow<TrainingResult?>(null)
    val resultState: StateFlow<TrainingResult?> = _resultState.asStateFlow()

    fun navigateToSchulte() {
        _resultState.value = null
        _stroopSession.value = StroopSession.idle()
        pendingStroopPrompts = emptyList()
        _showStroopFirstUseGuidance.value = false
        pendingTrainingMode = TrainingMode.SCHULTE
        _preStartUiState.value = PreStartUiState(
            title = "舒尔特训练",
            rule = "按顺序点击数字",
        )
        _currentDestination.value = AppDestination.PreStart
    }

    fun navigateToStroop() {
        _resultState.value = null
        _schulteSession.value = SchulteSession.idle()
        pendingStroopPrompts = stroopPromptsProvider()
        _showStroopFirstUseGuidance.value = false
        pendingTrainingMode = TrainingMode.STROOP
        _preStartUiState.value = PreStartUiState(
            title = "Stroop 训练",
            rule = "按颜色作答，题目自动推进",
        )
        _currentDestination.value = AppDestination.PreStart
    }

    fun beginTraining() {
        when (pendingTrainingMode) {
            TrainingMode.SCHULTE -> {
                _showStroopFirstUseGuidance.value = false
                _schulteSession.value = SchulteSession.start(
                    numbers = shuffledNumbersProvider(),
                    startedAtMillis = elapsedRealtimeClock(),
                )
                _currentDestination.value = AppDestination.Schulte
            }

            TrainingMode.STROOP -> {
                if (pendingStroopPrompts.isEmpty()) {
                    pendingStroopPrompts = stroopPromptsProvider()
                }
                _showStroopFirstUseGuidance.value = false
                _stroopSession.value = StroopSession.start(
                    prompts = pendingStroopPrompts,
                    startedAtMillis = elapsedRealtimeClock(),
                )
                _currentDestination.value = AppDestination.Stroop
            }

            null -> return
        }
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
        if (_currentDestination.value == AppDestination.PreStart) {
            _schulteSession.value = SchulteSession.idle()
            _stroopSession.value = StroopSession.idle()
        }
        pendingStroopPrompts = emptyList()
        pendingTrainingMode = null
        _showStroopFirstUseGuidance.value = false
        _preStartUiState.value = PreStartUiState()
        refreshHomeState()
        _currentDestination.value = AppDestination.Home
    }

    private fun finishOrAdvanceStroop(updatedSession: StroopSession) {
        _stroopSession.value = updatedSession
        _showStroopFirstUseGuidance.value = false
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
        pendingStroopPrompts = emptyList()
        pendingTrainingMode = null
        _showStroopFirstUseGuidance.value = false
        _preStartUiState.value = PreStartUiState()
        refreshHomeState()
        _currentDestination.value = AppDestination.Result
    }

    private fun refreshHomeState() {
        _homeUiState.value = buildHomeUiState()
    }

    private fun buildHomeUiState(): HomeUiState {
        val baseState = historyRepository.getHomeUiState()
        return baseState.copy(
            trainingEntries = buildTrainingEntries(baseState.canStartTraining),
            recentResultItems = baseState.recentResults.map { result ->
                HomeRecentResultUiState(
                    completedAtMillis = result.completedAtMillis,
                    title = formatDateTime(result.completedAtMillis),
                    summary = "${result.mode.toDisplayName()} · ${result.toPrimarySummary()}",
                    errorText = "错误 ${result.errorCount} 次",
                )
            },
        )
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

private fun buildTrainingEntries(canStartTraining: Boolean): List<HomeTrainingEntryUiState> = listOf(
    HomeTrainingEntryUiState(
        mode = TrainingMode.SCHULTE,
        title = "舒尔特训练",
        subtitle = "视觉搜索",
        isEnabled = canStartTraining,
    ),
    HomeTrainingEntryUiState(
        mode = TrainingMode.STROOP,
        title = "Stroop 训练",
        subtitle = "颜色判断",
        isEnabled = canStartTraining,
    ),
)

private fun formatDateTime(timestampMillis: Long): String {
    return DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
        .format(Date(timestampMillis))
}

private fun TrainingMode.toDisplayName(): String = when (this) {
    TrainingMode.SCHULTE -> "舒尔特"
    TrainingMode.STROOP -> "Stroop"
}

private fun TrainingResult.toPrimarySummary(): String = when (mode) {
    TrainingMode.SCHULTE -> "用时 ${formatDuration(durationMillis ?: 0L)}"
    TrainingMode.STROOP -> "正确率 ${formatAccuracy(accuracyPercent ?: 0f)}"
}

private fun formatDuration(durationMillis: Long): String {
    val seconds = durationMillis / 1000f
    return String.format("%.1f 秒", seconds)
}

private fun formatAccuracy(accuracyPercent: Float): String {
    return String.format("%.0f%%", accuracyPercent)
}
