package com.andychen.focus_lite

import com.andychen.focus_lite.data.history.HistoryDataSource
import com.andychen.focus_lite.data.history.HistoryRepository
import com.andychen.focus_lite.model.TrainingResult
import com.andychen.focus_lite.model.TrainingMode
import com.andychen.focus_lite.ui.AppDestination
import com.andychen.focus_lite.ui.MainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MainViewModelHistoryTest {
    @Test
    fun `home state hydrates from repository on initialization`() {
        val seededResult = TrainingResult.schulte(
            completedAtMillis = 5_000L,
            durationMillis = 20_000L,
            errorCount = 1,
        )
        val newerResult = TrainingResult.stroop(
            completedAtMillis = 8_000L,
            accuracyPercent = 80f,
            averageReactionTimeMillis = 900L,
            errorCount = 2,
        )
        val viewModel = MainViewModel(
            historyRepository = HistoryRepository(
                SeededHistoryDataSource(listOf(seededResult, newerResult)),
            ),
            wallClock = { 10_000L },
            elapsedRealtimeClock = { 10_000L },
            shuffledNumbersProvider = { (1..25).toList() },
        )

        assertEquals(newerResult, viewModel.homeUiState.value.latestResult)
        assertEquals(listOf(newerResult, seededResult), viewModel.homeUiState.value.recentResults)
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

    @Test
    fun `navigate home from running stroop session abandons without persisting`() {
        val dataSource = SeededHistoryDataSource()
        val viewModel = MainViewModel(
            historyRepository = HistoryRepository(dataSource),
            wallClock = { 1_000L },
            elapsedRealtimeClock = { 1_000L },
            shuffledNumbersProvider = { (1..25).toList() },
            stroopPromptsProvider = {
                listOf(
                    com.andychen.focus_lite.model.StroopPrompt(
                        word = com.andychen.focus_lite.model.StroopColor.RED,
                        inkColor = com.andychen.focus_lite.model.StroopColor.BLUE,
                    ),
                )
            },
        )
        viewModel.navigateToStroop()
        viewModel.beginStroopRound()

        viewModel.navigateToHome()

        assertEquals(AppDestination.Home, viewModel.currentDestination.value)
        assertEquals(0, dataSource.readResults().size)
        assertTrue(viewModel.homeUiState.value.recentResults.isEmpty())
    }

    @Test
    fun `navigate home after completed result keeps latest history visible`() {
        var wallNow = 1_000L
        var elapsedNow = 5_000L
        val dataSource = SeededHistoryDataSource()
        val viewModel = MainViewModel(
            historyRepository = HistoryRepository(dataSource),
            wallClock = { wallNow },
            elapsedRealtimeClock = { elapsedNow },
            shuffledNumbersProvider = { (1..25).toList() },
            stroopPromptsProvider = {
                listOf(
                    com.andychen.focus_lite.model.StroopPrompt(
                        word = com.andychen.focus_lite.model.StroopColor.RED,
                        inkColor = com.andychen.focus_lite.model.StroopColor.BLUE,
                    ),
                    com.andychen.focus_lite.model.StroopPrompt(
                        word = com.andychen.focus_lite.model.StroopColor.GREEN,
                        inkColor = com.andychen.focus_lite.model.StroopColor.GREEN,
                    ),
                )
            },
        )
        viewModel.navigateToStroop()
        viewModel.beginStroopRound()

        elapsedNow = 5_500L
        viewModel.onStroopAnswer(com.andychen.focus_lite.model.StroopColor.BLUE)
        elapsedNow = 6_200L
        wallNow = 2_000L
        viewModel.onStroopAnswer(com.andychen.focus_lite.model.StroopColor.GREEN)

        viewModel.navigateToHome()

        assertEquals(AppDestination.Home, viewModel.currentDestination.value)
        assertEquals(1, viewModel.homeUiState.value.recentResults.size)
        assertEquals(TrainingMode.STROOP, viewModel.homeUiState.value.latestResult?.mode)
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
