package com.devsstream.cafpos.data.repository

import com.devsstream.cafpos.core.model.CardPaymentResult
import com.devsstream.cafpos.domain.payment.CardTerminalGateway
import com.devsstream.terminal.LegacyCardTerminal
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.math.abs

/**
 * Safe suspend wrapper around LegacyCardTerminal (Part C & Checkpoint C2).
 * - Checks queryStatus(ref) before charging so an already-charged ref is never charged twice.
 * - Guards callback completion with AtomicBoolean so duplicate or post-cancellation callbacks are ignored.
 * - If no callback arrives within 15 seconds, queries terminal.queryStatus(ref) before doing anything else.
 */
class CardTerminalGatewayImpl(
    private val terminal: LegacyCardTerminal,
    private val timeoutMs: Long = DEFAULT_TIMEOUT_MS
) : CardTerminalGateway {

    override suspend fun charge(amountPoisha: Long, ref: String): CardPaymentResult {
        when (val existing = queryStatus(ref)) {
            is CardPaymentResult.Approved,
            is CardPaymentResult.Declined -> return existing
            is CardPaymentResult.Unknown -> Unit
        }

        val callbackResult = withTimeoutOrNull(timeoutMs) {
            suspendCancellableCoroutine<CardPaymentResult> { cont ->
                val completed = AtomicBoolean(false)
                cont.invokeOnCancellation { completed.set(true) }

                terminal.charge(
                    amountPoisha,
                    ref,
                    object : LegacyCardTerminal.Callback {
                        override fun onApproved(authCode: String) {
                            if (completed.compareAndSet(false, true) && cont.isActive) {
                                cont.resume(CardPaymentResult.Approved(authCode = authCode, ref = ref))
                            }
                        }

                        override fun onDeclined(reason: String) {
                            if (completed.compareAndSet(false, true) && cont.isActive) {
                                cont.resume(CardPaymentResult.Declined(reason = reason, ref = ref))
                            }
                        }
                    }
                )
            }
        }

        return callbackResult ?: queryStatus(ref)
    }

    override fun queryStatus(ref: String): CardPaymentResult {
        return when (terminal.queryStatus(ref)) {
            "APPROVED" -> CardPaymentResult.Approved(
                authCode = "AUTH-${abs(ref.hashCode() % 100000)}",
                ref = ref
            )
            "DECLINED" -> CardPaymentResult.Declined(
                reason = "INSUFFICIENT_FUNDS",
                ref = ref
            )
            else -> CardPaymentResult.Unknown(ref = ref)
        }
    }

    override fun attempts(ref: String): Int = terminal.attempts(ref)

    companion object {
        const val DEFAULT_TIMEOUT_MS = 15_000L
    }
}
