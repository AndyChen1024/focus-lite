package com.andychen.focus_lite

import com.andychen.focus_lite.data.history.HistoryDataSource
import com.andychen.focus_lite.data.history.HistoryRepository
import com.andychen.focus_lite.model.TrainingResult
import com.andychen.focus_lite.ui.AppDestination
import com.andychen.focus_lite.ui.MainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MainViewModelHistoryTest {
    @Test
    fun `home state hydrates from repository on initialization`() {
        val seededResult = TrainingResult(
            completedAtMillis = 5_000L,
            durationMillis = 20_000L,
            errorCount = 1,
        )
        val viewModel = MainViewModel(
            historyRepository = HistoryRepository(
                SeededHistoryDataSource(listOf(seededResult)),
            ),
            wallClock = { 10_000L },
            elapsedRealtimeClock = { 10_000L },
            shuffledNumbersProvider = { (1..25).toList() },
        )

        assertEquals(seededResult, viewModel.homeUiState.value.latestResult)
        assertEquals(listOf(seededResult), viewModel.homeUiState.value.recentResults)
    }

    @Test
    fun `navigate home from running session abandons without persisting`() {
        val dataSource = SeededHistoryDataSource()
        val viewModel = MainViewModel(
            historyRepository = HistoryRepository(dataSource),
            wallClock = { 1_000L },
            elapsedRealtimeClock = { 1_000L },
            shuffledNumbersProvider = { (1..25).toList() },
        )
        viewModel.navigateToSchulte()

        viewModel.navigateToHome()

        assertEquals(AppDestination.Home, viewModel.currentDestination.value)
        assertEquals(0, dataSource.readResults().size)
        assertTrue(viewModel.homeUiState.value.recentResults.isEmpty())
    }
}

private class SeededHistoryDataSource(
    private var storedResults: List<TrainingResult> = emptyList(),
) : HistoryDataSource {
    override fun readResults(): List<TrainingResult> = storedResults

    override fun writeResults(results: List<TrainingResult>) {
        storedResults = results
    }
}
