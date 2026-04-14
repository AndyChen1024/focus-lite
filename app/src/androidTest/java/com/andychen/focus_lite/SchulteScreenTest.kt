package com.andychen.focus_lite

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.andychen.focus_lite.model.SchulteSession
import com.andychen.focus_lite.ui.schulte.SchulteScreen
import com.andychen.focus_lite.ui.theme.FocusliteTheme
import org.junit.Rule
import org.junit.Test

class SchulteScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun incorrectTapFeedbackRemainsVisibleWithoutBlockingTraining() {
        val session = SchulteSession.start(
            numbers = (1..25).toList(),
            startedAtMillis = 1_000L,
        ).withIncorrectTap(clickedNumber = 5)

        composeTestRule.setContent {
            FocusliteTheme {
                SchulteScreen(
                    session = session,
                    onNumberClick = {},
                    onExitTraining = {},
                )
            }
        }

        composeTestRule.onNodeWithText("刚刚点错了，继续按顺序找下一个数字。")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("当前应点击：1")
            .assertIsDisplayed()
    }
}
