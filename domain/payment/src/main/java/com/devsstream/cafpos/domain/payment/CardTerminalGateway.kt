package com.devsstream.cafpos.domain.payment

import com.devsstream.cafpos.core.model.CardPaymentResult

interface CardTerminalGateway {
    suspend fun charge(amountPoisha: Long, ref: String): CardPaymentResult
    fun queryStatus(ref: String): CardPaymentResult
    fun attempts(ref: String): Int
}
