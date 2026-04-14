package com.andychen.focus_lite.data.history

import com.andychen.focus_lite.model.TrainingResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HistoryRepositoryTest {
    @Test
    fun `saveCompletedResult keeps only latest seven results in descending order`() {
        val dataSource = FakeHistoryDataSource()
        val repository = HistoryRepository(dataSource)

        (1L..9L).forEach { value ->
            repository.saveCompletedResult(
                if (value % 2L == 0L) {
                    TrainingResult.stroop(
                        completedAtMillis = value,
                        accuracyPercent = 70f + value,
                        averageReactionTimeMillis = value * 100,
                        errorCount = value.toInt() % 3,
                    )
                } else {
                    TrainingResult.schulte(
                        completedAtMillis = value,
                        durationMillis = value * 1_000,
                        errorCount = value.toInt() % 3,
                    )
                },
            )
        }

        val stored = repository.getRecentResults()
        assertEquals(7, stored.size)
        assertEquals(9L, stored.first().completedAtMillis)
        assertEquals(3L, stored.last().completedAtMillis)
    }

    @Test
    fun `getHomeUiState returns empty latest result when no history exists`() {
        val repository = HistoryRepository(FakeHistoryDataSource())

        val uiState = repository.getHomeUiState()

        assertNull(uiState.latestResult)
        assertEquals(emptyList<TrainingResult>(), uiState.recentResults)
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
