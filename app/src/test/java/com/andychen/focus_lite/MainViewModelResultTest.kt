package com.andychen.focus_lite

import com.andychen.focus_lite.data.history.HistoryDataSource
import com.andychen.focus_lite.data.history.HistoryRepository
import com.andychen.focus_lite.model.TrainingResult
import com.andychen.focus_lite.model.TrainingMode
import com.andychen.focus_lite.ui.AppDestination
import com.andychen.focus_lite.ui.MainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MainViewModelResultTest {
    @Test
    fun `incorrect tap increments error count and keeps session running`() {
        val viewModel = createViewModel()
        viewModel.navigateToSchulte()

        viewModel.onSchulteNumberClick(5)

        assertEquals(1, viewModel.schulteSession.value.errorCount)
        assertTrue(viewModel.schulteSession.value.lastTapWasIncorrect)
        assertEquals(AppDestination.Schulte, viewModel.currentDestination.value)
    }

    @Test
    fun `replay from result starts a fresh session and clears previous result`() {
        var wallNow = 1_000L
        var elapsedNow = 1_000L
        val viewModel = createViewModel(
            wallClock = { wallNow },
            elapsedRealtimeClock = { elapsedNow },
        )
        viewModel.navigateToSchulte()
        for (number in 1..24) {
            viewModel.onSchulteNumberClick(number)
        }
        wallNow = 2_000L
        elapsedNow = 2_000L
        viewModel.onSchulteNumberClick(25)

        viewModel.replaySchulte()

        assertEquals(AppDestination.Schulte, viewModel.currentDestination.value)
        assertEquals(1, viewModel.schulteSession.value.nextExpectedNumber)
        assertFalse(viewModel.schulteSession.value.lastTapWasIncorrect)
        assertNull(viewModel.resultState.value)
    }

    @Test
    fun `seeded result preserves training mode in result state consumers`() {
        val result = TrainingResult.schulte(
            completedAtMillis = 1_000L,
            durationMillis = 2_000L,
            errorCount = 1,
        )

        assertEquals(TrainingMode.SCHULTE, result.mode)
    }

    private fun createViewModel(
        wallClock: () -> Long = { 1_000L },
        elapsedRealtimeClock: () -> Long = { 1_000L },
    ): MainViewModel {
        return MainViewModel(
            historyRepository = HistoryRepository(FakeResultHistoryDataSource()),
            wallClock = wallClock,
            elapsedRealtimeClock = elapsedRealtimeClock,
            shuffledNumbersProvider = { (1..25).toList() },
        )
    }
}

private class FakeResultHistoryDataSource(
    private var storedResults: List<TrainingResult> = emptyList(),
) : HistoryDataSource {
    override fun readResults(): List<TrainingResult> = storedResults

    override fun writeResults(results: List<TrainingResult>) {
        storedResults = results
    }
}
