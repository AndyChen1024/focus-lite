package com.andychen.focus_lite.model

enum class SchulteSessionStatus {
    IDLE,
    RUNNING,
    COMPLETED,
    ABANDONED,
}

data class SchulteSession(
    val numbers: List<Int>,
    val nextExpectedNumber: Int,
    val startedAtMillis: Long,
    val errorCount: Int,
    val status: SchulteSessionStatus,
    val lastTappedNumber: Int? = null,
    val lastTapWasIncorrect: Boolean = false,
) {
    val isRunning: Boolean
        get() = status == SchulteSessionStatus.RUNNING

    fun withCorrectTap(clickedNumber: Int): SchulteSession = copy(
        nextExpectedNumber = nextExpectedNumber + 1,
        lastTappedNumber = clickedNumber,
        lastTapWasIncorrect = false,
    )

    fun withIncorrectTap(clickedNumber: Int): SchulteSession = copy(
        errorCount = errorCount + 1,
        lastTappedNumber = clickedNumber,
        lastTapWasIncorrect = true,
    )

    fun complete(lastTappedNumber: Int): SchulteSession = copy(
        status = SchulteSessionStatus.COMPLETED,
        lastTappedNumber = lastTappedNumber,
        lastTapWasIncorrect = false,
    )

    fun abandon(): SchulteSession = copy(
        status = SchulteSessionStatus.ABANDONED,
        lastTapWasIncorrect = false,
    )

    companion object {
        fun idle(): SchulteSession = SchulteSession(
            numbers = emptyList(),
            nextExpectedNumber = 1,
            startedAtMillis = 0L,
            errorCount = 0,
            status = SchulteSessionStatus.IDLE,
        )

        fun start(
            numbers: List<Int>,
            startedAtMillis: Long,
        ): SchulteSession {
            require(numbers.size == 25) { "numbers must contain 25 values" }
            require(numbers.toSet() == (1..25).toSet()) { "numbers must be a shuffled list of 1..25" }
            return SchulteSession(
                numbers = numbers,
                nextExpectedNumber = 1,
                startedAtMillis = startedAtMillis,
                errorCount = 0,
                status = SchulteSessionStatus.RUNNING,
            )
        }
    }
}
