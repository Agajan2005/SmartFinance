package com.example.smartfinance

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class ExampleInstrumentedTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainScreenAndAddTransaction_workCorrectly() {
        // 1. Проверяем, что главный экран загрузился и отображает текущий баланс
        composeTestRule.onAllNodesWithText("Баланс", substring = true, ignoreCase = true)
            .onFirst()
            .assertIsDisplayed()

        // 2. Нажимаем на кнопку добавления операции
        composeTestRule.onNodeWithContentDescription("Добавить", substring = true, ignoreCase = true)
            .performClick()

        composeTestRule.waitForIdle()

        // 3. Находим активное поле ввода суммы в открывшемся окне и вводим "50"
        composeTestRule.onAllNodes(hasSetTextAction())
            .onFirst()
            .performTextInput("50")
    }
}