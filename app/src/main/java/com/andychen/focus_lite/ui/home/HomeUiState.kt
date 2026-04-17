package com.andychen.focus_lite.ui.home

import com.andychen.focus_lite.model.TrainingMode
import com.andychen.focus_lite.model.TrainingResult

data class HomeUiState(
    val latestResult: TrainingResult? = null,
    val recentResults: List<TrainingResult> = emptyList(),
    val canStartTraining: Boolean = true,
    val trainingEntries: List<HomeTrainingEntryUiState> = defaultTrainingEntries(canStartTraining),
    val recentResultItems: List<HomeRecentResultUiState> = emptyList(),
    val emphasizePrimaryActions: Boolean = true,
    val primaryEntryTitle: String = "先选一种训练，马上开始",
    val primaryEntryHint: String = "舒尔特：找数字顺序；Stroop：按字体颜色作答。",
)

data class HomeTrainingEntryUiState(
    val mode: TrainingMode,
    val title: String,
    val subtitle: String,
    val isEnabled: Boolean,
)

data class HomeRecentResultUiState(
    val completedAtMillis: Long,
    val title: String,
    val summary: String,
    val errorText: String,
)

private fun defaultTrainingEntries(canStartTraining: Boolean): List<HomeTrainingEntryUiState> = listOf(
    HomeTrainingEntryUiState(
        mode = TrainingMode.SCHULTE,
        title = "舒尔特训练",
        subtitle = "视觉搜索",
        isEnabled = canStartTraining,
    ),
    HomeTrainingEntryUiState(
        mode = TrainingMode.STROOP,
        title = "Stroop 训练",
        subtitle = "颜色判断",
        isEnabled = canStartTraining,
    ),
)
