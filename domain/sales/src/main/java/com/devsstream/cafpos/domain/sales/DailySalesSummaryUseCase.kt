package com.devsstream.cafpos.domain.sales

import com.devsstream.cafpos.core.model.DailySalesSummary
import com.devsstream.cafpos.core.model.OrderRecord
import com.devsstream.cafpos.core.model.OrderStatus
import com.devsstream.cafpos.core.model.PaymentMethod
import com.devsstream.cafpos.core.model.PaymentStatus
import com.devsstream.cafpos.domain.orders.OrderRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Pure Kotlin daily sales summary aggregator (Part E).
 * Free bakery units count as sold; split payments are counted by their parts.
 */
fun computeDailySalesSummary(
    businessDate: String,
    orders: List<OrderRecord>
): DailySalesSummary {
    val paidOrders = orders.filter { it.status != OrderStatus.PENDING_PAYMENT }

    val totalPayable = paidOrders.sumOf { it.breakdown.payablePoisha }
    val orderCount = paidOrders.size

    val unitsByProduct = linkedMapOf<String, Int>()
    for (order in paidOrders) {
        for (line in order.breakdown.lines) {
            unitsByProduct[line.productName] =
                (unitsByProduct[line.productName] ?: 0) + line.quantity
        }
    }
    val topEntry = unitsByProduct.maxByOrNull { it.value }

    var cashTotal = 0L
    var cardTotal = 0L
    for (order in paidOrders) {
        for (payment in order.payments) {
            if (payment.status != PaymentStatus.APPROVED) continue
            when (payment.method) {
                PaymentMethod.CASH -> cashTotal += payment.amountPoisha
                PaymentMethod.CARD -> cardTotal += payment.amountPoisha
            }
        }
    }

    val unsyncedCount = paidOrders.count { it.status != OrderStatus.SYNCED }

    return DailySalesSummary(
        businessDate = businessDate,
        totalPayablePoisha = totalPayable,
        orderCount = orderCount,
        topItemName = topEntry?.key,
        topItemUnits = topEntry?.value ?: 0,
        cashTotalPoisha = cashTotal,
        cardTotalPoisha = cardTotal,
        unsyncedCount = unsyncedCount
    )
}

class ComputeDailySalesSummaryUseCase @Inject constructor() {
    operator fun invoke(
        businessDate: String,
        orders: List<OrderRecord>
    ): DailySalesSummary = computeDailySalesSummary(businessDate, orders)
}

class ObserveDailySalesSummaryUseCase @Inject constructor(
    private val orderRepository: OrderRepository
) {
    operator fun invoke(businessDate: String): Flow<DailySalesSummary> =
        orderRepository.observeDailySummary(businessDate)
}
