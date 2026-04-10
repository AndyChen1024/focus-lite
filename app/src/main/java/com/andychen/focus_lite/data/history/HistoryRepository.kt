package com.andychen.focus_lite.data.history

import com.andychen.focus_lite.model.TrainingResult
import com.andychen.focus_lite.ui.home.HomeUiState

interface HistoryDataSource {
    fun readResults(): List<TrainingResult>
    fun writeResults(results: List<TrainingResult>)
}

class HistoryRepository(
    private val dataSource: HistoryDataSource,
) {
    fun getRecentResults(): List<TrainingResult> = dataSource.readResults()
        .sortedByDescending { it.completedAtMillis }
        .take(MAX_RECENT_RESULTS)

    fun getLatestResult(): TrainingResult? = getRecentResults().firstOrNull()

    fun getHomeUiState(): HomeUiState = HomeUiState(
        latestResult = getLatestResult(),
        recentResults = getRecentResults(),
        canStartTraining = true,
    )

    fun saveCompletedResult(result: TrainingResult) {
        val updatedResults = (dataSource.readResults() + result)
            .sortedByDescending { it.completedAtMillis }
            .take(MAX_RECENT_RESULTS)
        dataSource.writeResults(updatedResults)
    }

    companion object {
        const val MAX_RECENT_RESULTS: Int = 7
    }
}
