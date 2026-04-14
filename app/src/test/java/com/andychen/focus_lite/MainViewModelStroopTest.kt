package com.andychen.focus_lite

import com.andychen.focus_lite.data.history.HistoryDataSource
import com.andychen.focus_lite.data.history.HistoryRepository
import com.andychen.focus_lite.model.StroopColor
import com.andychen.focus_lite.model.StroopPrompt
import com.andychen.focus_lite.model.TrainingMode
import com.andychen.focus_lite.model.TrainingResult
import com.andychen.focus_lite.ui.AppDestination
import com.andychen.focus_lite.ui.MainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MainViewModelStroopTest {
    @Test
    fun `start stroop session navigates to stroop screen`() {
        val viewModel = createViewModel()

        viewModel.navigateToStroop()

        assertEquals(AppDestination.Stroop, viewModel.currentDestination.value)
        assertEquals(0, viewModel.stroopSession.value.currentPromptIndex)
        assertFalse(viewModel.stroopSession.value.isRunning)
        assertTrue(viewModel.showStroopFirstUseGuidance.value)
    }

    @Test
    fun `begin stroop round starts session and clears intro guidance`() {
        val viewModel = createViewModel()

        viewModel.navigateToStroop()
        viewModel.beginStroopRound()

        assertEquals(AppDestination.Stroop, viewModel.currentDestination.value)
        assertEquals(0, viewModel.stroopSession.value.currentPromptIndex)
        assertTrue(viewModel.stroopSession.value.isRunning)
        assertFalse(viewModel.showStroopFirstUseGuidance.value)
    }

    @Test
    fun `complete stroop session records stroop result`() {
        var wallNow = 1_000L
        var elapsedNow = 5_000L
        val viewModel = createViewModel(
            wallClock = { wallNow },
            elapsedRealtimeClock = { elapsedNow },
        )

        viewModel.navigateToStroop()
        viewModel.beginStroopRound()
        elapsedNow = 5_500L
        viewModel.onStroopAnswer(StroopColor.BLUE)
        elapsedNow = 6_700L
        wallNow = 2_000L
        viewModel.onStroopAnswer(StroopColor.GREEN)

        assertEquals(AppDestination.Result, viewModel.currentDestination.value)
        assertEquals(TrainingMode.STROOP, viewModel.resultState.value?.mode)
        assertEquals(100f, viewModel.resultState.value?.accuracyPercent)
        assertEquals(850L, viewModel.resultState.value?.averageReactionTimeMillis)
        assertEquals(0, viewModel.resultState.value?.errorCount)
    }

    @Test
    fun `stroop timeout increments error count and advances prompt`() {
        val viewModel = createViewModel()
        viewModel.navigateToStroop()
        viewModel.beginStroopRound()

        viewModel.onStroopPromptTimeout(promptIndex = 0)

        assertEquals(1, viewModel.stroopSession.value.currentPromptIndex)
        assertEquals(1, viewModel.stroopSession.value.errorCount)
        assertTrue(viewModel.stroopSession.value.isRunning)
        assertTrue(viewModel.showStroopFirstUseGuidance.value)
    }

    @Test
    fun `second stroop round skips intro after first begin`() {
        var elapsedNow = 5_000L
        val viewModel = createViewModel(
            elapsedRealtimeClock = { elapsedNow },
        )

        viewModel.navigateToStroop()
        viewModel.beginStroopRound()
        elapsedNow = 5_400L
        viewModel.onStroopAnswer(StroopColor.BLUE)
        elapsedNow = 6_000L
        viewModel.onStroopAnswer(StroopColor.GREEN)

        assertFalse(viewModel.showStroopFirstUseGuidance.value)

        viewModel.replayStroop()

        assertTrue(viewModel.stroopSession.value.isRunning)
        assertFalse(viewModel.showStroopFirstUseGuidance.value)
    }

    private fun createViewModel(
        wallClock: () -> Long = { 1_000L },
        elapsedRealtimeClock: () -> Long = { 5_000L },
    ): MainViewModel {
        return MainViewModel(
            historyRepository = HistoryRepository(FakeStroopHistoryDataSource()),
            wallClock = wallClock,
            elapsedRealtimeClock = elapsedRealtimeClock,
            shuffledNumbersProvider = { (1..25).toList() },
            stroopPromptsProvider = {
                listOf(
                    StroopPrompt(word = StroopColor.RED, inkColor = StroopColor.BLUE),
                    StroopPrompt(word = StroopColor.GREEN, inkColor = StroopColor.GREEN),
                )
            },
        )
    }
}

private class FakeStroopHistoryDataSource(
    private var storedResults: List<TrainingResult> = emptyList(),
) : HistoryDataSource {
    override fun readResults(): List<TrainingResult> = storedResults

    override fun writeResults(results: List<TrainingResult>) {
        storedResults = results
    }
}
