package com.andychen.focus_lite.ui.home

import com.andychen.focus_lite.model.TrainingResult

data class HomeUiState(
    val latestResult: TrainingResult? = null,
    val recentResults: List<TrainingResult> = emptyList(),
    val canStartTraining: Boolean = true,
)
