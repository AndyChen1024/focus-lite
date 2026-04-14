package com.andychen.focus_lite.data.history

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import com.andychen.focus_lite.model.TrainingResult
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SharedPrefsHistoryDataSourceTest {
    private val context: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun setUp() {
        preferences().edit().clear().commit()
    }

    @After
    fun tearDown() {
        preferences().edit().clear().commit()
    }

    @Test
    fun writeResultsPersistsHistoryForNextDatasourceInstance() {
        val storedResults = listOf(
            TrainingResult.schulte(
                completedAtMillis = 2_000L,
                durationMillis = 4_500L,
                errorCount = 1,
            ),
            TrainingResult.stroop(
                completedAtMillis = 3_000L,
                accuracyPercent = 80f,
                averageReactionTimeMillis = 900L,
                errorCount = 2,
            ),
        )

        SharedPrefsHistoryDataSource(preferences()).writeResults(storedResults)

        val restoredResults = SharedPrefsHistoryDataSource(preferences()).readResults()

        assertEquals(storedResults, restoredResults)
    }

    @Test
    fun readResultsSupportsLegacySchultePayloadWithoutMode() {
        preferences().edit()
            .putString(
                "training_results",
                """[{"completedAtMillis":1000,"durationMillis":3200,"errorCount":1}]""",
            )
            .commit()

        val restoredResults = SharedPrefsHistoryDataSource(preferences()).readResults()

        assertEquals(
            listOf(
                TrainingResult.schulte(
                    completedAtMillis = 1_000L,
                    durationMillis = 3_200L,
                    errorCount = 1,
                ),
            ),
            restoredResults,
        )
    }

    private fun preferences() = context.getSharedPreferences(
        SharedPrefsHistoryDataSource.PREFERENCES_NAME,
        Context.MODE_PRIVATE,
    )
}
