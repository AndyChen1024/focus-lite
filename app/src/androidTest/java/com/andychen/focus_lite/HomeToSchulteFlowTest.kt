package com.andychen.focus_lite

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class HomeToSchulteFlowTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun startButtonNavigatesToSchulteScreen() {
        composeTestRule.onNodeWithText("先选一种训练，马上开始")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("舒尔特：找数字顺序；Stroop：按字体颜色作答。")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("舒尔特训练")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("开始舒尔特训练")
            .assertIsDisplayed()
            .performClick()

        composeTestRule.onNodeWithText("当前应点击：1")
            .assertIsDisplayed()
    }
}
