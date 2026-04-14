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
        composeTestRule.onNodeWithText("Stroop 训练")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("开始 Stroop 训练")
            .assertIsDisplayed()
            .performClick()

        composeTestRule.onNodeWithText("Stroop 训练")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("开始前先记住：按字体颜色作答，不看文字内容。")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("例如：字是“红”，但显示为蓝色时，应点“蓝”。")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("开始第一题")
            .assertIsDisplayed()
            .performClick()

        composeTestRule.onNodeWithText("第 1 / 2 题 · 限时 2 秒")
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
