package com.devsstream.cafpos.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import java.util.Locale

@Dao
interface CafPosDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLines(lines: List<OrderLineEntity>)

    @Query("DELETE FROM order_lines WHERE orderId = :orderId")
    suspend fun deleteLinesForOrder(orderId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPayments(payments: List<PaymentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPayment(payment: PaymentEntity)

    @Query("SELECT * FROM receipt_sequences WHERE businessDate = :businessDate")
    suspend fun getReceiptSequence(businessDate: String): ReceiptSequenceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReceiptSequence(seq: ReceiptSequenceEntity)

    @Query("SELECT COALESCE(MAX(createdAtSeq), 0) FROM orders")
    suspend fun getMaxCreatedAtSeq(): Long

    @Transaction
    suspend fun nextReceiptNumberAndSeq(businessDate: String): Pair<String, Long> {
        val current = getReceiptSequence(businessDate)?.lastSeq ?: 0
        val next = current + 1
        upsertReceiptSequence(ReceiptSequenceEntity(businessDate, next))
        val compactDate = businessDate.replace("-", "")
        val receiptNo = "T1-$compactDate-${String.format(Locale.US, "%04d", next)}"
        val createdAtSeq = getMaxCreatedAtSeq() + 1L
        return receiptNo to createdAtSeq
    }

    @Transaction
    suspend fun saveOrderAtomically(
        order: OrderEntity,
        lines: List<OrderLineEntity>,
        payments: List<PaymentEntity>
    ) {
        upsertOrder(order)
        deleteLinesForOrder(order.clientOrderId)
        insertLines(lines)
        upsertPayments(payments)
    }

    @Transaction
    @Query("SELECT * FROM orders ORDER BY createdAtSeq DESC")
    fun observeAllOrdersWithDetails(): Flow<List<OrderWithDetails>>

    @Transaction
    @Query("SELECT * FROM orders WHERE businessDate = :businessDate ORDER BY createdAtSeq ASC")
    fun observeOrdersForDate(businessDate: String): Flow<List<OrderWithDetails>>

    @Transaction
    @Query("SELECT * FROM orders WHERE status = 'PENDING_PAYMENT' ORDER BY createdAtSeq DESC LIMIT 1")
    suspend fun getPendingPaymentOrder(): OrderWithDetails?

    @Transaction
    @Query("SELECT * FROM orders WHERE status IN ('PENDING_SYNC', 'SYNCING') ORDER BY createdAtSeq ASC")
    suspend fun getUnsyncedOrdersInCreationOrder(): List<OrderWithDetails>

    @Query(
        """
        UPDATE orders
        SET status = :status,
            serverOrderNo = COALESCE(:serverOrderNo, serverOrderNo),
            syncAttempts = :syncAttempts,
            lastError = :lastError
        WHERE clientOrderId = :clientOrderId
        """
    )
    suspend fun updateSyncState(
        clientOrderId: String,
        status: String,
        serverOrderNo: String?,
        syncAttempts: Int,
        lastError: String?
    )

    @Query(
        """
        UPDATE orders
        SET status = 'PENDING_SYNC',
            syncAttempts = 0,
            lastError = NULL
        WHERE clientOrderId = :clientOrderId AND status = 'FAILED'
        """
    )
    suspend fun resetFailedOrderForRetry(clientOrderId: String)

    @Query("SELECT COUNT(*) FROM orders")
    suspend fun countOrders(): Int

    @Query("SELECT * FROM server_clock_anchor WHERE id = 1")
    suspend fun getClockAnchor(): ServerClockAnchorEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertClockAnchor(anchor: ServerClockAnchorEntity)

    @Query("SELECT * FROM cached_catalog WHERE id = 1")
    suspend fun getCachedCatalog(): CachedCatalogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCachedCatalog(catalog: CachedCatalogEntity)
}
