package com.possatstack.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.possatstack.app.ui.theme.PosTheme
import com.possatstack.app.ui.wallet.seedphrase.BackupQuiz
import com.possatstack.app.ui.wallet.seedphrase.BackupQuizContent
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BackupQuizScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun wrongWordIsRefusedAndTheRightOnesPass() {
        val quiz = BackupQuiz.of(List(12) { "word${it + 1}" })
        var solved = 0
        compose.setContent { PosTheme { BackupQuizContent(quiz, onSolved = { solved++ }, onShowWords = {}) } }

        quiz.questions.forEach { question ->
            compose.onNodeWithText(context.getString(R.string.backup_quiz_question, question.position))
                .assertIsDisplayed()
            compose.onNodeWithText(question.options.first { it != question.answer }).performClick()
            compose.onNodeWithText(context.getString(R.string.backup_quiz_mistake)).performScrollTo()
                .assertIsDisplayed()
            assertEquals(0, solved)
            compose.onNodeWithText(question.answer).performScrollTo().performClick()
            compose.waitForIdle()
        }
        assertEquals(1, solved)
    }
}
