package com.andychen.focus_lite.model

enum class TrainingMode {
    SCHULTE,
    STROOP,
}

data class TrainingResult(
    val mode: TrainingMode,
    val completedAtMillis: Long,
    val errorCount: Int,
    val durationMillis: Long? = null,
    val accuracyPercent: Float? = null,
    val averageReactionTimeMillis: Long? = null,
) {
    init {
        require(errorCount >= 0) { "errorCount must be non-negative" }
        when (mode) {
            TrainingMode.SCHULTE -> {
                require(durationMillis != null && durationMillis > 0) {
                    "Schulte results must include a positive durationMillis"
                }
                require(accuracyPercent == null) {
                    "Schulte results must not include accuracyPercent"
                }
                require(averageReactionTimeMillis == null) {
                    "Schulte results must not include averageReactionTimeMillis"
                }
            }

            TrainingMode.STROOP -> {
                require(accuracyPercent != null && accuracyPercent in 0f..100f) {
                    "Stroop results must include accuracyPercent between 0 and 100"
                }
                require(averageReactionTimeMillis != null && averageReactionTimeMillis >= 0L) {
                    "Stroop results must include a non-negative averageReactionTimeMillis"
                }
            }
        }
    }

    companion object {
        fun schulte(
            completedAtMillis: Long,
            durationMillis: Long,
            errorCount: Int,
        ): TrainingResult = TrainingResult(
            mode = TrainingMode.SCHULTE,
            completedAtMillis = completedAtMillis,
            errorCount = errorCount,
            durationMillis = durationMillis,
        )

        fun stroop(
            completedAtMillis: Long,
            accuracyPercent: Float,
            averageReactionTimeMillis: Long,
            errorCount: Int,
        ): TrainingResult = TrainingResult(
            mode = TrainingMode.STROOP,
            completedAtMillis = completedAtMillis,
            errorCount = errorCount,
            accuracyPercent = accuracyPercent,
            averageReactionTimeMillis = averageReactionTimeMillis,
        )
    }
}
