package com.possatstack.app.wallet.dollar

import com.possatstack.app.store.StoreSettings
import com.possatstack.app.util.AppLogger
import com.possatstack.app.wallet.payout.PayoutCoordinator
import com.possatstack.app.wallet.send.SendCoordinator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PendingDollarChoice internal constructor(
    private val connector: StablecoinConnector,
    private val settings: StoreSettings,
    private val sends: SendCoordinator,
    private val payouts: PayoutCoordinator,
    private val scope: CoroutineScope,
) {
    @Inject
    constructor(
        connector: StablecoinConnector,
        settings: StoreSettings,
        sends: SendCoordinator,
        payouts: PayoutCoordinator,
    ) : this(connector, settings, sends, payouts, CoroutineScope(SupervisorJob() + Dispatchers.IO))

    private val hasStarted = AtomicBoolean(false)

    fun start() {
        if (!hasStarted.compareAndSet(false, true)) return
        scope.launch {
            combine(settings.isDollarPending, connector.state) { isPending, _ -> isPending }
                .collect { isPending -> if (isPending) apply() }
        }
    }

    private suspend fun apply() {
        while (settings.isDollarPending.value) {
            val state = connector.state.value as? DollarState.Available ?: return
            if (state.isOn || activated()) {
                settings.setDollarPending(false)
                return
            }
            delay(RETRY_MS)
        }
    }

    private suspend fun activated(): Boolean =
        try {
            val canActivate = !sends.hasPending() && !payouts.hasPending()
            if (canActivate) connector.activate()
            canActivate
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            AppLogger.warning(TAG, "Could not turn dollars on yet: ${exception.javaClass.simpleName}")
            false
        }

    internal companion object {
        private const val TAG = "PendingDollarChoice"
        const val RETRY_MS = 15_000L
    }
}
