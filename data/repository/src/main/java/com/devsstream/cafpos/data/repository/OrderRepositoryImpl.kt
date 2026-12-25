package com.devsstream.cafpos.data.repository

import com.devsstream.cafpos.core.common.CafPosTime
import com.devsstream.cafpos.core.database.CafPosDao
import com.devsstream.cafpos.core.model.DailySalesSummary
import com.devsstream.cafpos.core.model.ItemSelection
import com.devsstream.cafpos.core.model.OrderLineInput
import com.devsstream.cafpos.core.model.OrderRecord
import com.devsstream.cafpos.core.model.OrderStatus
import com.devsstream.cafpos.core.model.PaymentMethod
import com.devsstream.cafpos.core.model.PaymentRecord
import com.devsstream.cafpos.core.model.PaymentStatus
import com.devsstream.cafpos.core.network.AppendixACatalogFactory
import com.devsstream.cafpos.core.network.PosApiService
import com.devsstream.cafpos.core.network.toDomain
import com.devsstream.cafpos.domain.orders.OrderRepository
import com.devsstream.cafpos.domain.orders.ServerClockProvider
import com.devsstream.cafpos.domain.orders.SyncScheduler
import com.devsstream.cafpos.domain.pricing.PriceOrderUseCase
import com.devsstream.cafpos.domain.sales.ComputeDailySalesSummaryUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepositoryImpl @Inject constructor(
    private val dao: CafPosDao,
    private val api: PosApiService,
    private val serverClockProvider: ServerClockProvider,
    private val priceOrderUseCase: PriceOrderUseCase,
    private val computeDailySalesSummaryUseCase: ComputeDailySalesSummaryUseCase,
    private val syncScheduler: SyncScheduler
) : OrderRepository {

    override fun observeAllOrders(): Flow<List<OrderRecord>> =
        dao.observeAllOrdersWithDetails().map { list -> list.map { it.toDomain() } }

    override fun observeDailySummary(businessDate: String): Flow<DailySalesSummary> =
        dao.observeOrdersForDate(businessDate).map { list ->
            computeDailySalesSummaryUseCase(
                businessDate = businessDate,
                orders = list.map { it.toDomain() }
            )
        }

    override suspend fun getPendingPaymentOrder(): OrderRecord? =
        dao.getPendingPaymentOrder()?.toDomain()

    override suspend fun savePendingPaymentOrder(order: OrderRecord) {
        val (receiptNo, seq) = if (order.receiptNo.isBlank()) {
            dao.nextReceiptNumberAndSeq(order.businessDate)
        } else {
            order.receiptNo to (if (order.createdAtSeq == 0L) dao.getMaxCreatedAtSeq() + 1L else order.createdAtSeq)
        }
        val persisted = order.copy(
            receiptNo = receiptNo,
            status = OrderStatus.PENDING_PAYMENT,
            createdAtSeq = seq
        )
        dao.saveOrderAtomically(
            order = persisted.toEntity(),
            lines = persisted.breakdown.lines.map { it.toEntity(persisted.clientOrderId) },
            payments = persisted.payments.map { it.toEntity() }
        )
    }

    override suspend fun updateOrderPayment(payment: PaymentRecord) {
        dao.upsertPayment(payment.toEntity())
    }

    override suspend fun finalizePaidOrder(order: OrderRecord): OrderRecord {
        val (receiptNo, seq) = if (order.receiptNo.isBlank()) {
            dao.nextReceiptNumberAndSeq(order.businessDate)
        } else {
            order.receiptNo to (if (order.createdAtSeq == 0L) dao.getMaxCreatedAtSeq() + 1L else order.createdAtSeq)
        }
        val finalized = order.copy(
            receiptNo = receiptNo,
            status = OrderStatus.PENDING_SYNC,
            createdAtSeq = seq
        )
        dao.saveOrderAtomically(
            order = finalized.toEntity(),
            lines = finalized.breakdown.lines.map { it.toEntity(finalized.clientOrderId) },
            payments = finalized.payments.map { it.toEntity() }
        )
        syncScheduler.scheduleSync()
        return finalized
    }

    override suspend fun getUnsyncedOrdersInCreationOrder(): List<OrderRecord> =
        dao.getUnsyncedOrdersInCreationOrder().map { it.toDomain() }

    override suspend fun syncPendingOrders(): Int {
        val pending = getUnsyncedOrdersInCreationOrder()
        var remainingPending = 0

        for (order in pending) {
            dao.updateSyncState(
                clientOrderId = order.clientOrderId,
                status = OrderStatus.SYNCING.name,
                serverOrderNo = order.serverOrderNo,
                syncAttempts = order.syncAttempts,
                lastError = order.lastError
            )
            try {
                val response = api.postOrder(order.toSyncDto())
                serverClockProvider.updateFromServerTime(response.serverTimeMs)
                dao.updateSyncState(
                    clientOrderId = order.clientOrderId,
                    status = OrderStatus.SYNCED.name,
                    serverOrderNo = response.serverOrderNo,
                    syncAttempts = order.syncAttempts,
                    lastError = null
                )
            } catch (e: Exception) {
                val nextAttempts = order.syncAttempts + 1
                val nextStatus = if (nextAttempts >= MAX_SYNC_ATTEMPTS) {
                    OrderStatus.FAILED
                } else {
                    remainingPending++
                    OrderStatus.PENDING_SYNC
                }
                dao.updateSyncState(
                    clientOrderId = order.clientOrderId,
                    status = nextStatus.name,
                    serverOrderNo = order.serverOrderNo,
                    syncAttempts = nextAttempts,
                    lastError = e.message ?: "Sync error"
                )
            }
        }
        return remainingPending
    }

    override suspend fun retryFailedOrder(clientOrderId: String) {
        dao.resetFailedOrderForRetry(clientOrderId)
        syncScheduler.scheduleSync()
    }

    override suspend fun seedAppendixBIfEmpty() {
        if (dao.countOrders() > 0) return

        val catalog = AppendixACatalogFactory.create(1).toDomain()
        val dhaka = CafPosTime.DHAKA_ZONE
        val businessDate = "2026-11-20"

        data class SeedSpec(
            val id: String,
            val hour: Int,
            val minute: Int,
            val lines: List<OrderLineInput>,
            val coupon: String?,
            val paymentKind: String
        )

        val specs = listOf(
            SeedSpec(
                id = "seed-O1",
                hour = 8, minute = 40,
                lines = listOf(
                    OrderLineInput(ItemSelection("americano", "regular"), 1),
                    OrderLineInput(ItemSelection("croissant"), 1)
                ),
                coupon = null,
                paymentKind = "CASH"
            ),
            SeedSpec(
                id = "seed-O2",
                hour = 15, minute = 10,
                lines = listOf(
                    OrderLineInput(ItemSelection("latte", "large", mapOf("oat" to 1)), 2),
                    OrderLineInput(ItemSelection("brownie"), 3)
                ),
                coupon = null,
                paymentKind = "CARD"
            ),
            SeedSpec(
                id = "seed-O3",
                hour = 16, minute = 59,
                lines = listOf(
                    OrderLineInput(ItemSelection("iced_tea", "large"), 3),
                    OrderLineInput(ItemSelection("chicken_sandwich"), 2)
                ),
                coupon = "DEVS10",
                paymentKind = "SPLIT_CARD_500"
            ),
            SeedSpec(
                id = "seed-O4",
                hour = 17, minute = 0,
                lines = listOf(
                    OrderLineInput(
                        ItemSelection(
                            "americano",
                            "large",
                            mapOf("oat" to 1, "extra_shot" to 2, "hazelnut" to 1)
                        ),
                        1
                    ),
                    OrderLineInput(ItemSelection("veg_wrap"), 2),
                    OrderLineInput(ItemSelection("brownie"), 1),
                    OrderLineInput(ItemSelection("croissant"), 2)
                ),
                coupon = null,
                paymentKind = "CARD"
            ),
            SeedSpec(
                id = "seed-O5",
                hour = 11, minute = 20,
                lines = listOf(
                    OrderLineInput(ItemSelection("latte", "regular", mapOf("almond" to 1)), 1),
                    OrderLineInput(ItemSelection("veg_wrap"), 1)
                ),
                coupon = "DEVS10",
                paymentKind = "CASH"
            ),
            SeedSpec(
                id = "seed-O6",
                hour = 15, minute = 45,
                lines = listOf(
                    OrderLineInput(ItemSelection("croissant"), 6),
                    OrderLineInput(ItemSelection("americano", "regular"), 2)
                ),
                coupon = null,
                paymentKind = "CASH"
            )
        )

        for (spec in specs) {
            val serverInstant = ZonedDateTime.of(2026, 11, 20, spec.hour, spec.minute, 0, 0, dhaka).toInstant()
            val breakdown = priceOrderUseCase(spec.lines, catalog, spec.coupon, serverInstant)
            val (receiptNo, seq) = dao.nextReceiptNumberAndSeq(businessDate)

            val payments = when (spec.paymentKind) {
                "CASH" -> listOf(
                    PaymentRecord(
                        id = "${spec.id}-cash",
                        orderId = spec.id,
                        method = PaymentMethod.CASH,
                        amountPoisha = breakdown.payablePoisha,
                        tenderedPoisha = breakdown.payablePoisha,
                        changePoisha = 0L,
                        status = PaymentStatus.APPROVED
                    )
                )
                "CARD" -> listOf(
                    PaymentRecord(
                        id = "${spec.id}-card",
                        orderId = spec.id,
                        method = PaymentMethod.CARD,
                        amountPoisha = breakdown.payablePoisha,
                        tenderedPoisha = breakdown.payablePoisha,
                        changePoisha = 0L,
                        cardRef = "SEED-REF-${spec.id}",
                        authCode = "SEED-AUTH-${spec.id}",
                        status = PaymentStatus.APPROVED
                    )
                )
                "SPLIT_CARD_500" -> {
                    val cardAmount = 50_000L
                    val cashAmount = (breakdown.payablePoisha - cardAmount).coerceAtLeast(0L)
                    listOf(
                        PaymentRecord(
                            id = "${spec.id}-card",
                            orderId = spec.id,
                            method = PaymentMethod.CARD,
                            amountPoisha = cardAmount,
                            tenderedPoisha = cardAmount,
                            changePoisha = 0L,
                            cardRef = "SEED-REF-${spec.id}",
                            authCode = "SEED-AUTH-${spec.id}",
                            status = PaymentStatus.APPROVED
                        ),
                        PaymentRecord(
                            id = "${spec.id}-cash",
                            orderId = spec.id,
                            method = PaymentMethod.CASH,
                            amountPoisha = cashAmount,
                            tenderedPoisha = cashAmount,
                            changePoisha = 0L,
                            status = PaymentStatus.APPROVED
                        )
                    )
                }
                else -> emptyList()
            }

            val record = OrderRecord(
                clientOrderId = spec.id,
                receiptNo = receiptNo,
                serverOrderNo = "SRV-${spec.id.uppercase()}",
                businessDate = businessDate,
                serverTimestampMs = serverInstant.toEpochMilli(),
                catalogVersion = catalog.version,
                couponCode = spec.coupon,
                breakdown = breakdown,
                payments = payments,
                status = OrderStatus.SYNCED,
                syncAttempts = 0,
                lastError = null,
                createdAtSeq = seq
            )

            dao.saveOrderAtomically(
                order = record.toEntity(),
                lines = record.breakdown.lines.map { it.toEntity(record.clientOrderId) },
                payments = record.payments.map { it.toEntity() }
            )
        }
    }

    companion object {
        const val MAX_SYNC_ATTEMPTS = 5
    }
}
