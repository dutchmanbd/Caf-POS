package com.devsstream.cafpos.feature.order

import com.devsstream.cafpos.core.model.OrderRecord

data class OrdersUiState(
    val orders: List<OrderRecord> = emptyList(),
    val isSyncingNow: Boolean = false
)

sealed interface OrdersEvent {
    data object SyncNow : OrdersEvent
    data class RetryFailedOrder(val clientOrderId: String) : OrdersEvent
}
