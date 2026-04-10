package com.andychen.focus_lite.model

data class TrainingResult(
    val completedAtMillis: Long,
    val durationMillis: Long,
    val errorCount: Int,
) {
    init {
        require(durationMillis > 0) { "durationMillis must be greater than 0" }
        require(errorCount >= 0) { "errorCount must be non-negative" }
    }
}
