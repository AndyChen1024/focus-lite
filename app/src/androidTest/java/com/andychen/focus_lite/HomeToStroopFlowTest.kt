package com.andychen.focus_lite

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class HomeToStroopFlowTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun startButtonNavigatesToStroopScreen() {
        composeTestRule.onNodeWithText("开始 Stroop 训练")
            .assertIsDisplayed()
            .performClick()

        composeTestRule.onNodeWithText("Stroop 训练")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("看字体颜色，不看文字内容。")
            .assertIsDisplayed()
    }

    @Test
    fun exitTrainingReturnsToHomeWithoutCompletingSession() {
        composeTestRule.onNodeWithText("开始 Stroop 训练")
            .assertIsDisplayed()
            .performClick()

        composeTestRule.onNodeWithText("退出训练")
            .assertIsDisplayed()
            .performClick()

        composeTestRule.onNodeWithText("退出后本次训练不会计入成绩，也不会进入历史记录。")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("确认退出")
            .performClick()

        composeTestRule.onNodeWithText("今日训练")
            .assertIsDisplayed()
    }
}
