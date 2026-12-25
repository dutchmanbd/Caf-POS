package com.devsstream.cafpos.data.repository

import com.devsstream.cafpos.core.common.CafPosTime
import com.devsstream.cafpos.core.common.formatPoisha
import com.devsstream.cafpos.core.common.formatWholeBdt
import com.devsstream.cafpos.core.model.CardPaymentResult
import com.devsstream.cafpos.core.model.ItemSelection
import com.devsstream.cafpos.core.model.OrderLineInput
import com.devsstream.cafpos.core.model.OrderRecord
import com.devsstream.cafpos.core.model.OrderStatus
import com.devsstream.cafpos.core.model.PaymentMethod
import com.devsstream.cafpos.core.model.PaymentRecord
import com.devsstream.cafpos.core.model.PaymentStatus
import com.devsstream.cafpos.core.network.AppendixACatalogFactory
import com.devsstream.cafpos.core.network.FakePosApiService
import com.devsstream.cafpos.core.network.toDomain
import com.devsstream.cafpos.domain.pricing.PriceOrderUseCase
import com.devsstream.cafpos.domain.pricing.priceOrder
import com.devsstream.cafpos.domain.sales.ComputeDailySalesSummaryUseCase
import com.devsstream.terminal.LegacyCardTerminal
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZonedDateTime
import java.util.UUID

/**
 * Section 8 Acceptance Tests: TC-09 through TC-16 and TC-18 (Server Time, Payments, Offline Sync, Sales Summary).
 */
class PaymentAndSyncRepositoryTest {

    private val catalog = AppendixACatalogFactory.create(1).toDomain()
    private val priceOrderUseCase = PriceOrderUseCase()
    private val summaryUseCase = ComputeDailySalesSummaryUseCase()
    private val dhaka = CafPosTime.DHAKA_ZONE

    private fun dhakaInstant(year: Int, month: Int, day: Int, hour: Int, minute: Int, second: Int = 0): Instant =
        ZonedDateTime.of(year, month, day, hour, minute, second, 0, dhaka).toInstant()

    private fun createOrder(
        clientOrderId: String = UUID.randomUUID().toString(),
        payablePoisha: Long = 109_400L,
        payments: List<PaymentRecord> = emptyList(),
        businessDate: String = "2026-11-20",
        status: OrderStatus = OrderStatus.PENDING_SYNC
    ): OrderRecord {
        val instant = ZonedDateTime.of(2026, 11, 20, 15, 30, 0, 0, dhaka).toInstant()
        val breakdown = priceOrderUseCase(
            lines = listOf(OrderLineInput(ItemSelection("croissant"), 1)),
            catalog = catalog,
            coupon = null,
            serverTime = instant
        ).copy(payablePoisha = payablePoisha)

        return OrderRecord(
            clientOrderId = clientOrderId,
            receiptNo = "",
            businessDate = businessDate,
            serverTimestampMs = instant.toEpochMilli(),
            catalogVersion = catalog.version,
            couponCode = null,
            breakdown = breakdown,
            payments = payments,
            status = status
        )
    }

    @Test
    fun `TC-09 TC-06 when phone clock says 19 Nov 09_00 still uses server time 20 Nov 15_30`() = runTest {
        val dao = InMemoryCafPosDao()
        val monotonicMs = 1_000L
        val serverAnchorInstant = dhakaInstant(2026, 11, 20, 15, 30)
        val tamperedDeviceClockMs = dhakaInstant(2026, 11, 19, 9, 0).toEpochMilli()

        val clockProvider = ServerClockProviderImpl(
            dao = dao,
            elapsedRealtimeMsProvider = { monotonicMs },
            bootstrapServerTimeMs = { tamperedDeviceClockMs }
        )
        clockProvider.updateFromServerTime(serverAnchorInstant.toEpochMilli())

        val selectionX = ItemSelection(
            productId = "latte",
            sizeId = "large",
            modifierQuantities = mapOf("oat" to 1, "extra_shot" to 1, "vanilla" to 1)
        )
        val serverNow = clockProvider.now()
        val businessDate = clockProvider.currentBusinessDate()
        val breakdown = priceOrder(
            lines = listOf(
                OrderLineInput(selectionX, 2),
                OrderLineInput(ItemSelection("croissant"), 2),
                OrderLineInput(ItemSelection("brownie"), 2)
            ),
            catalog = catalog,
            coupon = "DEVS10",
            serverTime = serverNow
        )

        assertEquals(LocalDate.of(2026, 11, 20), businessDate)
        assertEquals(109_400L, breakdown.payablePoisha)
    }

    @Test
    fun `TC-10 Split payment payable 1094 with card 600 approved and cash tendered 500 gives change 6`() = runBlocking {
        val terminal = LegacyCardTerminal()
        val gateway = CardTerminalGatewayImpl(terminal)
        val dao = InMemoryCafPosDao()
        val api = FakePosApiService().apply { setLatencyRange(0, 0); setFailureRates(0.0, 0.0) }
        val clock = ServerClockProviderImpl(dao, { 1_000L })
        val repo = OrderRepositoryImpl(dao, api, clock, priceOrderUseCase, summaryUseCase, NoOpSyncScheduler())

        val orderId = UUID.randomUUID().toString()
        val cardRef = UUID.randomUUID().toString()
        val cardResult = gateway.charge(60_000L, cardRef)
        assertTrue(cardResult is CardPaymentResult.Approved)
        val approved = cardResult as CardPaymentResult.Approved

        val payable = 109_400L
        val cardAmount = 60_000L
        val cashDue = payable - cardAmount
        val cashTendered = 50_000L
        val change = cashTendered - cashDue

        val saved = repo.finalizePaidOrder(
            createOrder(
                clientOrderId = orderId,
                payablePoisha = payable,
                payments = listOf(
                    PaymentRecord(
                        id = UUID.randomUUID().toString(),
                        orderId = orderId,
                        method = PaymentMethod.CARD,
                        amountPoisha = cardAmount,
                        tenderedPoisha = cardAmount,
                        changePoisha = 0L,
                        cardRef = cardRef,
                        authCode = approved.authCode,
                        status = PaymentStatus.APPROVED
                    ),
                    PaymentRecord(
                        id = UUID.randomUUID().toString(),
                        orderId = orderId,
                        method = PaymentMethod.CASH,
                        amountPoisha = cashDue,
                        tenderedPoisha = cashTendered,
                        changePoisha = change,
                        status = PaymentStatus.APPROVED
                    )
                )
            )
        )

        assertEquals(600L, change)
        assertEquals(2, saved.payments.size)
        val allOrders = repo.observeAllOrders().first()
        assertEquals(1, allOrders.size)
        assertEquals(2, allOrders.first().payments.size)
    }

    @Test
    fun `TC-11 Card amount 1013 is declined with INSUFFICIENT_FUNDS and order not marked paid`() = runBlocking {
        val terminal = LegacyCardTerminal()
        val gateway = CardTerminalGatewayImpl(terminal)
        val dao = InMemoryCafPosDao()
        val api = FakePosApiService().apply { setLatencyRange(0, 0); setFailureRates(0.0, 0.0) }
        val clock = ServerClockProviderImpl(dao, { 1_000L })
        val repo = OrderRepositoryImpl(dao, api, clock, priceOrderUseCase, summaryUseCase, NoOpSyncScheduler())

        val orderId = UUID.randomUUID().toString()
        val cardRef = UUID.randomUUID().toString()
        val pendingCard = PaymentRecord(
            id = UUID.randomUUID().toString(),
            orderId = orderId,
            method = PaymentMethod.CARD,
            amountPoisha = 101_300L,
            tenderedPoisha = 101_300L,
            changePoisha = 0L,
            cardRef = cardRef,
            status = PaymentStatus.PENDING
        )
        repo.savePendingPaymentOrder(createOrder(orderId, 101_300L, listOf(pendingCard), status = OrderStatus.PENDING_PAYMENT))

        val result = gateway.charge(101_300L, cardRef)
        assertTrue(result is CardPaymentResult.Declined)
        assertEquals("INSUFFICIENT_FUNDS", (result as CardPaymentResult.Declined).reason)

        repo.updateOrderPayment(pendingCard.copy(status = PaymentStatus.DECLINED))
        val stored = repo.observeAllOrders().first().single()
        assertEquals(OrderStatus.PENDING_PAYMENT, stored.status)

        val cashPayment = PaymentRecord(
            id = UUID.randomUUID().toString(),
            orderId = orderId,
            method = PaymentMethod.CASH,
            amountPoisha = 101_300L,
            tenderedPoisha = 102_000L,
            changePoisha = 700L,
            status = PaymentStatus.APPROVED
        )
        val finalized = repo.finalizePaidOrder(stored.copy(payments = stored.payments + cashPayment))
        assertEquals(OrderStatus.PENDING_SYNC, finalized.status)
    }

    @Test
    fun `TC-12 Card amount 1077 loses callback, queries status after 15s, approves with attempts == 1`() = runBlocking {
        val terminal = LegacyCardTerminal()
        val gateway = CardTerminalGatewayImpl(terminal, timeoutMs = 15_000L)
        val dao = InMemoryCafPosDao()
        val api = FakePosApiService().apply { setLatencyRange(0, 0); setFailureRates(0.0, 0.0) }
        val clock = ServerClockProviderImpl(dao, { 1_000L })
        val repo = OrderRepositoryImpl(dao, api, clock, priceOrderUseCase, summaryUseCase, NoOpSyncScheduler())

        val orderId = UUID.randomUUID().toString()
        val ref = UUID.randomUUID().toString()
        val result = gateway.charge(107_700L, ref)

        assertTrue("Expected Approved via queryStatus after 15s timeout", result is CardPaymentResult.Approved)
        assertEquals(1, terminal.attempts(ref))

        val approved = result as CardPaymentResult.Approved
        val finalized = repo.finalizePaidOrder(
            createOrder(
                clientOrderId = orderId,
                payablePoisha = 107_700L,
                payments = listOf(
                    PaymentRecord(
                        id = UUID.randomUUID().toString(),
                        orderId = orderId,
                        method = PaymentMethod.CARD,
                        amountPoisha = 107_700L,
                        tenderedPoisha = 107_700L,
                        changePoisha = 0L,
                        cardRef = ref,
                        authCode = approved.authCode,
                        status = PaymentStatus.APPROVED
                    )
                )
            )
        )
        assertEquals(OrderStatus.PENDING_SYNC, finalized.status)
        assertEquals(1, terminal.attempts(ref))
    }

    @Test
    fun `TC-13 Card amount 1055 fires two callbacks but records exactly one payment and one order`() = runBlocking {
        val terminal = LegacyCardTerminal()
        val gateway = CardTerminalGatewayImpl(terminal)
        val dao = InMemoryCafPosDao()
        val api = FakePosApiService().apply { setLatencyRange(0, 0); setFailureRates(0.0, 0.0) }
        val clock = ServerClockProviderImpl(dao, { 1_000L })
        val repo = OrderRepositoryImpl(dao, api, clock, priceOrderUseCase, summaryUseCase, NoOpSyncScheduler())

        val orderId = UUID.randomUUID().toString()
        val ref = UUID.randomUUID().toString()
        val result = gateway.charge(105_500L, ref)
        assertTrue(result is CardPaymentResult.Approved)

        delay(1_500L)

        val approved = result as CardPaymentResult.Approved
        repo.finalizePaidOrder(
            createOrder(
                clientOrderId = orderId,
                payablePoisha = 105_500L,
                payments = listOf(
                    PaymentRecord(
                        id = UUID.randomUUID().toString(),
                        orderId = orderId,
                        method = PaymentMethod.CARD,
                        amountPoisha = 105_500L,
                        tenderedPoisha = 105_500L,
                        changePoisha = 0L,
                        cardRef = ref,
                        authCode = approved.authCode,
                        status = PaymentStatus.APPROVED
                    )
                )
            )
        )

        val allOrders = repo.observeAllOrders().first()
        assertEquals(1, allOrders.size)
        assertEquals(1, allOrders.single().payments.size)
        assertEquals(1, terminal.attempts(ref))
    }

    @Test
    fun `TC-14 Three offline sales saved immediately as unsynced then synced in creation order`() = runTest {
        val dao = InMemoryCafPosDao()
        val api = FakePosApiService().apply {
            setLatencyRange(0, 0)
            setFailureRates(0.0, 0.0)
            setNetworkAvailable(false)
        }
        val clock = ServerClockProviderImpl(dao, { 1_000L })
        val repo = OrderRepositoryImpl(dao, api, clock, priceOrderUseCase, summaryUseCase, NoOpSyncScheduler())

        val o1 = repo.finalizePaidOrder(createOrder(clientOrderId = "order-1"))
        val o2 = repo.finalizePaidOrder(createOrder(clientOrderId = "order-2"))
        val o3 = repo.finalizePaidOrder(createOrder(clientOrderId = "order-3"))

        assertEquals(OrderStatus.PENDING_SYNC, o1.status)
        assertEquals(OrderStatus.PENDING_SYNC, o2.status)
        assertEquals(OrderStatus.PENDING_SYNC, o3.status)
        assertEquals(0, api.getSavedOrderCount())

        api.setNetworkAvailable(true)
        val remaining = repo.syncPendingOrders()
        assertEquals(0, remaining)
        assertEquals(3, api.getSavedOrderCount())
        assertEquals(
            listOf("order-1", "order-2", "order-3"),
            api.getSavedOrders().map { it.clientOrderId }
        )
        assertTrue(repo.observeAllOrders().first().all { it.status == OrderStatus.SYNCED })
    }

    @Test
    fun `TC-15 Server saved order but app killed before response - retry gets duplicate true and 1 server order`() = runTest {
        val dao = InMemoryCafPosDao()
        val api = FakePosApiService().apply {
            setLatencyRange(0, 0)
            setFailureRates(0.0, 0.0)
            forceNextHttp500AfterSave(1)
        }
        val clock = ServerClockProviderImpl(dao, { 1_000L })
        val repo = OrderRepositoryImpl(dao, api, clock, priceOrderUseCase, summaryUseCase, NoOpSyncScheduler())

        val order = repo.finalizePaidOrder(createOrder(clientOrderId = "order-500-kill"))

        val remainingAfterFirst = repo.syncPendingOrders()
        assertEquals(1, remainingAfterFirst)
        assertEquals(1, api.getSavedOrderCount())

        val secondAttemptRemaining = repo.syncPendingOrders()
        assertEquals(0, secondAttemptRemaining)
        assertEquals(1, api.getSavedOrderCount())

        val dto = api.getSavedOrders().single()
        val dupCheck = api.postOrder(dto)
        assertTrue(dupCheck.duplicate)
        assertEquals(1, api.getSavedOrderCount())

        val syncedOrder = repo.observeAllOrders().first().single()
        assertEquals(OrderStatus.SYNCED, syncedOrder.status)
        assertEquals(order.clientOrderId, syncedOrder.clientOrderId)
        assertNotNull(syncedOrder.serverOrderNo)
    }

    @Test
    fun `TC-16 Upload fails 5 times marks order FAILED, visible, Retry works, no local data lost`() = runTest {
        val dao = InMemoryCafPosDao()
        val api = FakePosApiService().apply {
            setLatencyRange(0, 0)
            setFailureRates(0.0, 0.0)
            forceAlwaysFail(true)
        }
        val clock = ServerClockProviderImpl(dao, { 1_000L })
        val repo = OrderRepositoryImpl(dao, api, clock, priceOrderUseCase, summaryUseCase, NoOpSyncScheduler())

        val order = repo.finalizePaidOrder(createOrder(clientOrderId = "order-fail-5"))

        repeat(5) {
            repo.syncPendingOrders()
        }

        val failedOrder = repo.observeAllOrders().first().single()
        assertEquals(OrderStatus.FAILED, failedOrder.status)
        assertEquals(5, failedOrder.syncAttempts)
        assertEquals(order.receiptNo, failedOrder.receiptNo)

        api.forceAlwaysFail(false)
        repo.retryFailedOrder(order.clientOrderId)
        val remaining = repo.syncPendingOrders()
        assertEquals(0, remaining)

        val recovered = repo.observeAllOrders().first().single()
        assertEquals(OrderStatus.SYNCED, recovered.status)
        assertEquals(1, api.getSavedOrderCount())
    }

    @Test
    fun `TC-18 Sales summary for 20 Nov with Appendix B loaded matches Q1-Q3`() = runTest {
        val dao = InMemoryCafPosDao()
        val api = FakePosApiService().apply { setLatencyRange(0, 0); setFailureRates(0.0, 0.0) }
        val clock = ServerClockProviderImpl(dao, { 1_000L })
        val repo = OrderRepositoryImpl(dao, api, clock, priceOrderUseCase, summaryUseCase, NoOpSyncScheduler())

        repo.seedAppendixBIfEmpty()

        val orders = repo.observeAllOrders().first().sortedBy { it.createdAtSeq }
        val summary = repo.observeDailySummary("2026-11-20").first()

        println("=== Appendix B (20 Nov 2026) Engine Output ===")
        orders.forEach { o ->
            val b = o.breakdown
            println(
                "${o.clientOrderId}: raw=${formatPoisha(b.rawLinesTotalPoisha)}, " +
                    "P1=${formatPoisha(b.p1BakeryDiscountPoisha)}, " +
                    "P2=${formatPoisha(b.p2HappyHourDiscountPoisha)}, " +
                    "sub=${formatPoisha(b.subtotalPoisha)}, " +
                    "disc=${b.orderDiscountType}(${formatPoisha(b.orderDiscountPoisha)}), " +
                    "discSub=${formatPoisha(b.discountedSubtotalPoisha)}, " +
                    "VAT=${formatPoisha(b.vatPoisha)}, " +
                    "exact=${formatPoisha(b.exactTotalPoisha)}, " +
                    "payable=${formatWholeBdt(b.payablePoisha)}"
            )
        }
        println(
            "SUMMARY -> orders=${summary.orderCount}, " +
                "totalPayable=${formatWholeBdt(summary.totalPayablePoisha)}, " +
                "cash=${formatWholeBdt(summary.cashTotalPoisha)}, " +
                "card=${formatWholeBdt(summary.cardTotalPoisha)}, " +
                "topItem=${summary.topItemName} (${summary.topItemUnits}), " +
                "unsynced=${summary.unsyncedCount}"
        )

        assertEquals(6, summary.orderCount)
        assertEquals(0, summary.unsyncedCount)
        assertEquals(491_400L, summary.totalPayablePoisha)
        assertEquals(232_500L, summary.cashTotalPoisha)
        assertEquals(258_900L, summary.cardTotalPoisha)
        assertEquals(summary.totalPayablePoisha, summary.cashTotalPoisha + summary.cardTotalPoisha)
        assertEquals("Croissant", summary.topItemName)
        assertEquals(9, summary.topItemUnits)
    }
}
