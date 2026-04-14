package com.andychen.focus_lite

import com.andychen.focus_lite.data.history.HistoryDataSource
import com.andychen.focus_lite.data.history.HistoryRepository
import com.andychen.focus_lite.model.TrainingMode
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

        assertTrue(viewModel.homeUiState.value.emphasizePrimaryActions)
        assertEquals("先选一种训练，马上开始", viewModel.homeUiState.value.primaryEntryTitle)

        viewModel.navigateToSchulte()

        assertEquals(AppDestination.Schulte, viewModel.currentDestination.value)
        assertEquals((1..25).toList(), viewModel.schulteSession.value.numbers)
        assertEquals(1, viewModel.schulteSession.value.nextExpectedNumber)
        assertTrue(viewModel.schulteSession.value.isRunning)
    }

    @Test
    fun `complete session records result and navigates to result screen`() {
        var wallNow = 1_000L
        var elapsedNow = 5_000L
        val viewModel = createViewModel(
            wallClock = { wallNow },
            elapsedRealtimeClock = { elapsedNow },
        )

        viewModel.navigateToSchulte()
        for (number in 1..24) {
            viewModel.onSchulteNumberClick(number)
        }
        wallNow = 3_500L
        elapsedNow = 7_500L

        viewModel.onSchulteNumberClick(25)

        assertEquals(AppDestination.Result, viewModel.currentDestination.value)
        assertNotNull(viewModel.resultState.value)
        assertEquals(TrainingMode.SCHULTE, viewModel.resultState.value?.mode)
        assertEquals(2_500L, viewModel.resultState.value?.durationMillis)
        assertEquals(0, viewModel.resultState.value?.errorCount)
        assertEquals(1, viewModel.homeUiState.value.recentResults.size)
    }

    @Test
    fun `home state keeps primary entry guidance visible`() {
        val viewModel = createViewModel()

        assertTrue(viewModel.homeUiState.value.emphasizePrimaryActions)
        assertEquals("舒尔特：找数字顺序；Stroop：按字体颜色作答。", viewModel.homeUiState.value.primaryEntryHint)
    }

    @Test
    fun `complete session uses elapsed realtime when wall clock jumps`() {
        var wallNow = 1_000L
        var elapsedNow = 10_000L
        val viewModel = createViewModel(
            wallClock = { wallNow },
            elapsedRealtimeClock = { elapsedNow },
        )

        viewModel.navigateToSchulte()
        for (number in 1..24) {
            viewModel.onSchulteNumberClick(number)
        }
        wallNow = 20_001_000L
        elapsedNow = 12_500L

        viewModel.onSchulteNumberClick(25)

        assertEquals(2_500L, viewModel.resultState.value?.durationMillis)
        assertEquals(20_001_000L, viewModel.resultState.value?.completedAtMillis)
    }

    private fun createViewModel(
        wallClock: () -> Long = { 1_000L },
        elapsedRealtimeClock: () -> Long = { 1_000L },
    ): MainViewModel {
        return MainViewModel(
            historyRepository = HistoryRepository(FakeHistoryDataSource()),
            wallClock = wallClock,
            elapsedRealtimeClock = elapsedRealtimeClock,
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
