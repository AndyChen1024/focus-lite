package com.andychen.focus_lite.data.history

import android.content.SharedPreferences
import com.andychen.focus_lite.model.TrainingMode
import com.andychen.focus_lite.model.TrainingResult
import org.json.JSONArray
import org.json.JSONObject

class SharedPrefsHistoryDataSource(
    private val sharedPreferences: SharedPreferences,
) : HistoryDataSource {
    override fun readResults(): List<TrainingResult> {
        val storedPayload = sharedPreferences.getString(STORAGE_KEY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(storedPayload)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    runCatching {
                        item.toTrainingResult()
                    }.getOrNull()?.let(::add)
                }
            }
        }.getOrDefault(emptyList())
    }

    override fun writeResults(results: List<TrainingResult>) {
        val payload = JSONArray().apply {
            results.forEach { result ->
                put(
                    JSONObject().apply {
                        put(MODE_KEY, result.mode.name)
                        put(COMPLETED_AT_KEY, result.completedAtMillis)
                        put(ERROR_COUNT_KEY, result.errorCount)
                        result.durationMillis?.let { put(DURATION_KEY, it) }
                        result.accuracyPercent?.let { put(ACCURACY_PERCENT_KEY, it.toDouble()) }
                        result.averageReactionTimeMillis?.let { put(AVERAGE_REACTION_TIME_KEY, it) }
                    },
                )
            }
        }
        sharedPreferences.edit()
            .putString(STORAGE_KEY, payload.toString())
            .commit()
    }

    companion object {
        const val PREFERENCES_NAME: String = "focus_lite_history"
        private const val STORAGE_KEY: String = "training_results"
        private const val MODE_KEY: String = "mode"
        private const val COMPLETED_AT_KEY: String = "completedAtMillis"
        private const val DURATION_KEY: String = "durationMillis"
        private const val ERROR_COUNT_KEY: String = "errorCount"
        private const val ACCURACY_PERCENT_KEY: String = "accuracyPercent"
        private const val AVERAGE_REACTION_TIME_KEY: String = "averageReactionTimeMillis"
    }
}

private fun JSONObject.toTrainingResult(): TrainingResult {
    val completedAtMillis = getLong("completedAtMillis")
    val errorCount = getInt("errorCount")
    val mode = optString("mode", TrainingMode.SCHULTE.name)
        .let(TrainingMode::valueOf)
    return when (mode) {
        TrainingMode.SCHULTE -> TrainingResult.schulte(
            completedAtMillis = completedAtMillis,
            durationMillis = getLong("durationMillis"),
            errorCount = errorCount,
        )

        TrainingMode.STROOP -> TrainingResult.stroop(
            completedAtMillis = completedAtMillis,
            accuracyPercent = optDouble("accuracyPercent").toFloat(),
            averageReactionTimeMillis = getLong("averageReactionTimeMillis"),
            errorCount = errorCount,
        )
    }
}
