package com.andychen.focus_lite.data.history

import android.content.SharedPreferences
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
                        TrainingResult(
                            completedAtMillis = item.getLong(COMPLETED_AT_KEY),
                            durationMillis = item.getLong(DURATION_KEY),
                            errorCount = item.getInt(ERROR_COUNT_KEY),
                        )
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
                        put(COMPLETED_AT_KEY, result.completedAtMillis)
                        put(DURATION_KEY, result.durationMillis)
                        put(ERROR_COUNT_KEY, result.errorCount)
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
        private const val COMPLETED_AT_KEY: String = "completedAtMillis"
        private const val DURATION_KEY: String = "durationMillis"
        private const val ERROR_COUNT_KEY: String = "errorCount"
    }
}
