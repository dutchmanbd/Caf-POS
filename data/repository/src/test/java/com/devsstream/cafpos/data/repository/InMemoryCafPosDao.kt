package com.devsstream.cafpos.data.repository

import com.devsstream.cafpos.core.database.CachedCatalogEntity
import com.devsstream.cafpos.core.database.CafPosDao
import com.devsstream.cafpos.core.database.OrderEntity
import com.devsstream.cafpos.core.database.OrderLineEntity
import com.devsstream.cafpos.core.database.OrderWithDetails
import com.devsstream.cafpos.core.database.PaymentEntity
import com.devsstream.cafpos.core.database.ReceiptSequenceEntity
import com.devsstream.cafpos.core.database.ServerClockAnchorEntity
import com.devsstream.cafpos.domain.orders.SyncScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.Locale

class NoOpSyncScheduler : SyncScheduler {
    var scheduledCount: Int = 0
        private set

    override fun scheduleSync() {
        scheduledCount++
    }
}

class InMemoryCafPosDao : CafPosDao {

    private val orders = linkedMapOf<String, OrderEntity>()
    private val lines = mutableListOf<OrderLineEntity>()
    private val payments = linkedMapOf<String, PaymentEntity>()
    private val receiptSeqs = mutableMapOf<String, ReceiptSequenceEntity>()
    private var clockAnchor: ServerClockAnchorEntity? = null
    private var cachedCatalog: CachedCatalogEntity? = null

    private val snapshotFlow = MutableStateFlow<List<OrderWithDetails>>(emptyList())

    private fun emitSnapshot() {
        val list = orders.values
            .sortedByDescending { it.createdAtSeq }
            .map { order ->
                OrderWithDetails(
                    order = order,
                    lines = lines.filter { it.orderId == order.clientOrderId },
                    payments = payments.values.filter { it.orderId == order.clientOrderId }
                )
            }
        snapshotFlow.value = list
    }

    override suspend fun upsertOrder(order: OrderEntity) {
        orders[order.clientOrderId] = order
        emitSnapshot()
    }

    override suspend fun insertLines(lines: List<OrderLineEntity>) {
        var nextId = (this.lines.maxOfOrNull { it.id } ?: 0L) + 1L
        lines.forEach { l ->
            this.lines += if (l.id == 0L) l.copy(id = nextId++) else l
        }
        emitSnapshot()
    }

    override suspend fun deleteLinesForOrder(orderId: String) {
        lines.removeAll { it.orderId == orderId }
        emitSnapshot()
    }

    override suspend fun upsertPayments(payments: List<PaymentEntity>) {
        payments.forEach { this.payments[it.id] = it }
        emitSnapshot()
    }

    override suspend fun upsertPayment(payment: PaymentEntity) {
        payments[payment.id] = payment
        emitSnapshot()
    }

    override suspend fun getReceiptSequence(businessDate: String): ReceiptSequenceEntity? =
        receiptSeqs[businessDate]

    override suspend fun upsertReceiptSequence(seq: ReceiptSequenceEntity) {
        receiptSeqs[seq.businessDate] = seq
    }

    override suspend fun getMaxCreatedAtSeq(): Long =
        orders.values.maxOfOrNull { it.createdAtSeq } ?: 0L

    override suspend fun nextReceiptNumberAndSeq(businessDate: String): Pair<String, Long> {
        val current = receiptSeqs[businessDate]?.lastSeq ?: 0
        val next = current + 1
        receiptSeqs[businessDate] = ReceiptSequenceEntity(businessDate, next)
        val compactDate = businessDate.replace("-", "")
        val receiptNo = "T1-$compactDate-${String.format(Locale.US, "%04d", next)}"
        val seq = getMaxCreatedAtSeq() + 1L
        return receiptNo to seq
    }

    override suspend fun saveOrderAtomically(
        order: OrderEntity,
        lines: List<OrderLineEntity>,
        payments: List<PaymentEntity>
    ) {
        orders[order.clientOrderId] = order
        this.lines.removeAll { it.orderId == order.clientOrderId }
        var nextId = (this.lines.maxOfOrNull { it.id } ?: 0L) + 1L
        lines.forEach { l ->
            this.lines += if (l.id == 0L) l.copy(id = nextId++) else l
        }
        payments.forEach { this.payments[it.id] = it }
        emitSnapshot()
    }

    override fun observeAllOrdersWithDetails(): Flow<List<OrderWithDetails>> = snapshotFlow

    override fun observeOrdersForDate(businessDate: String): Flow<List<OrderWithDetails>> =
        snapshotFlow.map { list ->
            list.filter { it.order.businessDate == businessDate }
                .sortedBy { it.order.createdAtSeq }
        }

    override suspend fun getPendingPaymentOrder(): OrderWithDetails? =
        snapshotFlow.value.firstOrNull { it.order.status == "PENDING_PAYMENT" }

    override suspend fun getUnsyncedOrdersInCreationOrder(): List<OrderWithDetails> =
        snapshotFlow.value
            .filter { it.order.status == "PENDING_SYNC" || it.order.status == "SYNCING" }
            .sortedBy { it.order.createdAtSeq }

    override suspend fun updateSyncState(
        clientOrderId: String,
        status: String,
        serverOrderNo: String?,
        syncAttempts: Int,
        lastError: String?
    ) {
        val existing = orders[clientOrderId] ?: return
        orders[clientOrderId] = existing.copy(
            status = status,
            serverOrderNo = serverOrderNo ?: existing.serverOrderNo,
            syncAttempts = syncAttempts,
            lastError = lastError
        )
        emitSnapshot()
    }

    override suspend fun resetFailedOrderForRetry(clientOrderId: String) {
        val existing = orders[clientOrderId] ?: return
        if (existing.status == "FAILED") {
            orders[clientOrderId] = existing.copy(
                status = "PENDING_SYNC",
                syncAttempts = 0,
                lastError = null
            )
            emitSnapshot()
        }
    }

    override suspend fun countOrders(): Int = orders.size

    override suspend fun getClockAnchor(): ServerClockAnchorEntity? = clockAnchor

    override suspend fun upsertClockAnchor(anchor: ServerClockAnchorEntity) {
        clockAnchor = anchor
    }

    override suspend fun getCachedCatalog(): CachedCatalogEntity? = cachedCatalog

    override suspend fun upsertCachedCatalog(catalog: CachedCatalogEntity) {
        cachedCatalog = catalog
    }
}
