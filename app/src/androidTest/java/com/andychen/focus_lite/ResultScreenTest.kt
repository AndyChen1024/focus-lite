package com.andychen.focus_lite

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.andychen.focus_lite.model.TrainingResult
import com.andychen.focus_lite.ui.result.ResultScreen
import com.andychen.focus_lite.ui.theme.FocusliteTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ResultScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun resultScreenShowsMetricsAndActions() {
        var replayClicked = false
        var homeClicked = false

        composeTestRule.setContent {
            FocusliteTheme {
                ResultScreen(
                    resultState = TrainingResult.schulte(
                        completedAtMillis = 1_000L,
                        durationMillis = 12_000L,
                        errorCount = 2,
                    ),
                    onReplay = { replayClicked = true },
                    onBackHome = { homeClicked = true },
                )
            }
        }

        composeTestRule.onNodeWithText("本次结果").assertIsDisplayed()
        composeTestRule.onNodeWithText("耗时：12.0 秒").assertIsDisplayed()
        composeTestRule.onNodeWithText("错误次数：2").assertIsDisplayed()
        composeTestRule.onNodeWithText("再来一次").performClick()
        composeTestRule.onNodeWithText("返回首页").performClick()

        assertTrue(replayClicked)
        assertTrue(homeClicked)
    }

    @Test
    fun stroopResultScreenShowsMetrics() {
        composeTestRule.setContent {
            FocusliteTheme {
                ResultScreen(
                    resultState = TrainingResult.stroop(
                        completedAtMillis = 1_000L,
                        accuracyPercent = 80f,
                        averageReactionTimeMillis = 850L,
                        errorCount = 2,
                    ),
                    onReplay = {},
                    onBackHome = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Stroop 训练").assertIsDisplayed()
        composeTestRule.onNodeWithText("正确率：80%").assertIsDisplayed()
        composeTestRule.onNodeWithText("平均反应时间：850 ms").assertIsDisplayed()
        composeTestRule.onNodeWithText("返回首页").assertIsDisplayed()
    }
}
