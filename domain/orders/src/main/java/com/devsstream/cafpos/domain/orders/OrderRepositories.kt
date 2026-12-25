package com.devsstream.cafpos.domain.orders

import com.devsstream.cafpos.core.model.Catalog
import com.devsstream.cafpos.core.model.DailySalesSummary
import com.devsstream.cafpos.core.model.OrderRecord
import com.devsstream.cafpos.core.model.PaymentRecord
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate

interface CatalogRepository {
    val catalogFlow: Flow<Catalog?>
    suspend fun refreshCatalog(): Result<Catalog>
    suspend fun getCachedCatalog(): Catalog?
}

interface ServerClockProvider {
    suspend fun now(): Instant
    suspend fun currentBusinessDate(): LocalDate
    suspend fun updateFromServerTime(serverEpochMs: Long)
}

interface SyncScheduler {
    fun scheduleSync()
}

interface OrderRepository {
    fun observeAllOrders(): Flow<List<OrderRecord>>
    fun observeDailySummary(businessDate: String): Flow<DailySalesSummary>
    suspend fun getPendingPaymentOrder(): OrderRecord?
    suspend fun savePendingPaymentOrder(order: OrderRecord)
    suspend fun updateOrderPayment(payment: PaymentRecord)
    suspend fun finalizePaidOrder(order: OrderRecord): OrderRecord
    suspend fun getUnsyncedOrdersInCreationOrder(): List<OrderRecord>
    suspend fun syncPendingOrders(): Int
    suspend fun retryFailedOrder(clientOrderId: String)
    suspend fun seedAppendixBIfEmpty()
}
