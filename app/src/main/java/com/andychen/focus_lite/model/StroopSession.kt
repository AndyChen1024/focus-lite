package com.andychen.focus_lite.model

enum class StroopColor(
    val label: String,
) {
    RED("红"),
    BLUE("蓝"),
    GREEN("绿"),
    YELLOW("黄"),
}

data class StroopPrompt(
    val word: StroopColor,
    val inkColor: StroopColor,
)

enum class StroopSessionStatus {
    IDLE,
    RUNNING,
    COMPLETED,
    ABANDONED,
}

enum class StroopAnswerStatus {
    CORRECT,
    INCORRECT,
    TIMEOUT,
}

data class StroopSession(
    val prompts: List<StroopPrompt>,
    val currentPromptIndex: Int,
    val startedAtMillis: Long,
    val promptStartedAtMillis: Long,
    val correctCount: Int,
    val errorCount: Int,
    val reactionTimesMillis: List<Long>,
    val status: StroopSessionStatus,
    val lastAnswerStatus: StroopAnswerStatus? = null,
) {
    val isRunning: Boolean
        get() = status == StroopSessionStatus.RUNNING

    val totalPrompts: Int
        get() = prompts.size

    val currentPrompt: StroopPrompt?
        get() = prompts.getOrNull(currentPromptIndex)

    fun answer(
        selectedColor: StroopColor,
        answeredAtMillis: Long,
    ): StroopSession {
        val prompt = currentPrompt ?: return this
        val answerStatus = if (selectedColor == prompt.inkColor) {
            StroopAnswerStatus.CORRECT
        } else {
            StroopAnswerStatus.INCORRECT
        }
        return advance(
            answerStatus = answerStatus,
            reactionTimeMillis = (answeredAtMillis - promptStartedAtMillis).coerceAtLeast(0L),
            nextPromptStartedAtMillis = answeredAtMillis,
        )
    }

    fun timeout(timeoutAtMillis: Long): StroopSession = advance(
        answerStatus = StroopAnswerStatus.TIMEOUT,
        reactionTimeMillis = (timeoutAtMillis - promptStartedAtMillis).coerceAtLeast(0L),
        nextPromptStartedAtMillis = timeoutAtMillis,
    )

    fun abandon(): StroopSession = copy(
        status = StroopSessionStatus.ABANDONED,
        lastAnswerStatus = null,
    )

    private fun advance(
        answerStatus: StroopAnswerStatus,
        reactionTimeMillis: Long,
        nextPromptStartedAtMillis: Long,
    ): StroopSession {
        val nextPromptIndex = currentPromptIndex + 1
        val updatedSession = copy(
            currentPromptIndex = nextPromptIndex,
            promptStartedAtMillis = nextPromptStartedAtMillis,
            correctCount = correctCount + if (answerStatus == StroopAnswerStatus.CORRECT) 1 else 0,
            errorCount = errorCount + if (answerStatus == StroopAnswerStatus.CORRECT) 0 else 1,
            reactionTimesMillis = reactionTimesMillis + reactionTimeMillis,
            lastAnswerStatus = answerStatus,
        )
        return if (nextPromptIndex >= prompts.size) {
            updatedSession.copy(status = StroopSessionStatus.COMPLETED)
        } else {
            updatedSession
        }
    }

    companion object {
        fun idle(): StroopSession = StroopSession(
            prompts = emptyList(),
            currentPromptIndex = 0,
            startedAtMillis = 0L,
            promptStartedAtMillis = 0L,
            correctCount = 0,
            errorCount = 0,
            reactionTimesMillis = emptyList(),
            status = StroopSessionStatus.IDLE,
        )

        fun start(
            prompts: List<StroopPrompt>,
            startedAtMillis: Long,
        ): StroopSession {
            require(prompts.isNotEmpty()) { "prompts must not be empty" }
            return StroopSession(
                prompts = prompts,
                currentPromptIndex = 0,
                startedAtMillis = startedAtMillis,
                promptStartedAtMillis = startedAtMillis,
                correctCount = 0,
                errorCount = 0,
                reactionTimesMillis = emptyList(),
                status = StroopSessionStatus.RUNNING,
            )
        }
    }
}
