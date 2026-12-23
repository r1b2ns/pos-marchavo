package com.possatstack.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import com.possatstack.app.ui.onboarding.OnboardingScreen
import com.possatstack.app.ui.onboarding.SetupProgress
import com.possatstack.app.ui.theme.PosTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class OnboardingScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private var progress by mutableStateOf(SetupProgress())
    private val prepared = mutableListOf<Pair<String, Boolean>>()
    private var backups = 0
    private var restores = 0
    private var finishes = 0

    private fun string(
        id: Int,
        vararg arguments: Any,
    ) = context.getString(id, *arguments)

    private fun tap(id: Int) = compose.onNodeWithText(string(id)).performClick()

    private fun waitFor(text: String) =
        compose.waitUntil(15_000L) { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }

    private fun show() =
        compose.setContent {
            PosTheme(darkTheme = false, dynamicColor = false) {
                OnboardingScreen(
                    initialName = "",
                    progress = progress,
                    onPrepare = { name, keepsInDollars -> prepared += name to keepsInDollars },
                    onRestore = { restores++ },
                    onBackup = { backups++ },
                    onFinish = { finishes++ },
                )
            }
        }

    private fun answer(option: Int) {
        compose.onNodeWithText(string(R.string.send_continue)).assertIsNotEnabled()
        compose.onNodeWithText(string(R.string.store_name)).performTextInput("  Bakery ")
        tap(R.string.send_continue)
        compose.onNodeWithText(string(R.string.onboarding_money_choose)).assertIsNotEnabled()
        compose.onNodeWithText(string(option)).performScrollTo().performClick()
    }

    @Test
    fun choosingDollarsAndLeavingTheCodeForLater() {
        show()
        answer(R.string.onboarding_dollar_title)
        tap(R.string.onboarding_money_keep_dollar)
        tap(R.string.onboarding_backup_later)
        compose.waitForIdle()
        assertEquals(listOf("Bakery" to true), prepared)

        progress = SetupProgress(hasWallet = true, isReceiving = true, isInDollars = true)
        waitFor(string(R.string.onboarding_ready_title, "Bakery"))
        compose.onNodeWithText(string(R.string.onboarding_ready_dollar)).assertExists()
        compose.onNodeWithText(string(R.string.onboarding_ready_no_backup)).assertExists()
        assertEquals(0, backups)
        tap(R.string.onboarding_first_charge)
        assertEquals(1, finishes)
    }

    @Test
    fun choosingBitcoinAndWritingTheCodeNow() {
        show()
        answer(R.string.onboarding_bitcoin_title)
        tap(R.string.onboarding_money_keep_bitcoin)
        tap(R.string.backup_write_now)
        compose.waitForIdle()
        assertEquals(listOf("Bakery" to false), prepared)
        assertEquals(0, backups)

        progress = SetupProgress(hasWallet = true, isReceiving = true, isBackupConfirmed = true)
        waitFor(string(R.string.onboarding_ready_bitcoin))
        assertEquals(1, backups)
        compose.onNodeWithText(string(R.string.onboarding_ready_backup)).assertExists()
    }

    @Test
    fun withoutInternetItStillFinishesAndSaysWhatIsMissing() {
        show()
        answer(R.string.onboarding_dollar_title)
        tap(R.string.onboarding_money_keep_dollar)
        tap(R.string.onboarding_backup_later)
        progress = SetupProgress(hasWallet = true, isReceivingLate = true)
        waitFor(string(R.string.onboarding_first_charge))
        assertEquals(2, compose.onAllNodes(hasText(string(R.string.onboarding_when_online))).fetchSemanticsNodes().size)
    }

    @Test
    fun aFailureCanBeTriedAgain() {
        show()
        answer(R.string.onboarding_dollar_title)
        tap(R.string.onboarding_money_keep_dollar)
        tap(R.string.onboarding_backup_later)
        progress = SetupProgress(hasFailed = true)
        waitFor(string(R.string.create_wallet_failed))
        tap(R.string.try_again)
        assertEquals(listOf("Bakery" to true, "Bakery" to true), prepared)
    }

    @Test
    fun whoAlreadyUsedTheAppGoesToRestore() {
        show()
        waitFor(string(R.string.onboarding_restore))
        tap(R.string.onboarding_restore)
        assertEquals(1, restores)
    }
}
