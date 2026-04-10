package com.andychen.focus_lite

import com.andychen.focus_lite.data.history.HistoryDataSource
import com.andychen.focus_lite.data.history.HistoryRepository
import com.andychen.focus_lite.model.TrainingResult
import com.andychen.focus_lite.ui.AppDestination
import com.andychen.focus_lite.ui.MainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MainViewModelTrainingTest {
    @Test
    fun `start session creates ordered Schulte session and navigates to training`() {
        val viewModel = createViewModel()

        viewModel.navigateToSchulte()

        assertEquals(AppDestination.Schulte, viewModel.currentDestination.value)
        assertEquals((1..25).toList(), viewModel.schulteSession.value.numbers)
        assertEquals(1, viewModel.schulteSession.value.nextExpectedNumber)
        assertTrue(viewModel.schulteSession.value.isRunning)
    }

    @Test
    fun `complete session records result and navigates to result screen`() {
        var now = 1_000L
        val viewModel = createViewModel(clock = { now })

        viewModel.navigateToSchulte()
        for (number in 1..24) {
            viewModel.onSchulteNumberClick(number)
        }
        now = 3_500L

        viewModel.onSchulteNumberClick(25)

        assertEquals(AppDestination.Result, viewModel.currentDestination.value)
        assertNotNull(viewModel.resultState.value)
        assertEquals(2_500L, viewModel.resultState.value?.durationMillis)
        assertEquals(0, viewModel.resultState.value?.errorCount)
        assertEquals(1, viewModel.homeUiState.value.recentResults.size)
    }

    private fun createViewModel(
        clock: () -> Long = { 1_000L },
    ): MainViewModel {
        return MainViewModel(
            historyRepository = HistoryRepository(FakeHistoryDataSource()),
            clock = clock,
            shuffledNumbersProvider = { (1..25).toList() },
        )
    }
}

private class FakeHistoryDataSource(
    private var storedResults: List<TrainingResult> = emptyList(),
) : HistoryDataSource {
    override fun readResults(): List<TrainingResult> = storedResults

    override fun writeResults(results: List<TrainingResult>) {
        storedResults = results
    }
}
