package com.andychen.focus_lite.ui.home

import com.andychen.focus_lite.model.TrainingResult

data class HomeUiState(
    val latestResult: TrainingResult? = null,
    val recentResults: List<TrainingResult> = emptyList(),
    val canStartTraining: Boolean = true,
    val emphasizePrimaryActions: Boolean = true,
    val primaryEntryTitle: String = "先选一种训练，马上开始",
    val primaryEntryHint: String = "舒尔特：找数字顺序；Stroop：按字体颜色作答。",
)
