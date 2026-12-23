package com.possatstack.app.wallet.dollar

import com.possatstack.app.store.FakeStoreSettings
import com.possatstack.app.wallet.lightning.FakeLightningEngine
import com.possatstack.app.wallet.payout.fakePayoutCoordinator
import com.possatstack.app.wallet.send.FakeSendRecordStore
import com.possatstack.app.wallet.send.fakeSendCoordinator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PendingDollarChoiceTest {
    private val connector = FakeStablecoinConnector(DollarState.Unavailable)
    private val settings = FakeStoreSettings(isDollarPending = true)
    private val sends = FakeSendRecordStore()

    private fun TestScope.start() {
        PendingDollarChoice(
            connector,
            settings,
            fakeSendCoordinator(FakeLightningEngine(), sends),
            fakePayoutCoordinator(),
            backgroundScope,
        ).start()
        runCurrent()
    }

    private fun TestScope.connect(isOn: Boolean = false) {
        connector.state.value = DollarState.Available(isOn)
        runCurrent()
    }

    @Test
    fun `waits for the connection and turns dollars on once`() =
        runTest {
            start()
            assertTrue(connector.calls.isEmpty())
            assertTrue(settings.isDollarPending.value)

            connect()
            assertEquals(listOf("activate"), connector.calls)
            assertFalse(settings.isDollarPending.value)

            connect(isOn = false)
            assertEquals(listOf("activate"), connector.calls)
        }

    @Test
    fun `whoever chose bitcoin stays in bitcoin`() =
        runTest {
            settings.setDollarPending(false)
            start()
            connect()
            assertTrue(connector.calls.isEmpty())
        }

    @Test
    fun `a choice made after the connection is applied right away`() =
        runTest {
            settings.setDollarPending(false)
            start()
            connect()
            settings.setDollarPending(true)
            runCurrent()
            assertEquals(listOf("activate"), connector.calls)
        }

    @Test
    fun `keeps the choice when it fails and tries again`() =
        runTest {
            connector.goOffline()
            start()
            connect()
            assertTrue(connector.calls.isEmpty())
            assertTrue(settings.isDollarPending.value)

            connector.failure = null
            advanceTimeBy(PendingDollarChoice.RETRY_MS + 1)
            assertEquals(listOf("activate"), connector.calls)
            assertFalse(settings.isDollarPending.value)
        }

    @Test
    fun `gives up when the choice is dropped while waiting to try again`() =
        runTest {
            connector.goOffline()
            start()
            connect()
            settings.setDollarPending(false)
            connector.failure = null
            advanceTimeBy(PendingDollarChoice.RETRY_MS * 3)
            assertTrue(connector.calls.isEmpty())
        }

    @Test
    fun `does nothing when dollars are already on`() =
        runTest {
            start()
            connect(isOn = true)
            assertTrue(connector.calls.isEmpty())
            assertFalse(settings.isDollarPending.value)
        }
}
