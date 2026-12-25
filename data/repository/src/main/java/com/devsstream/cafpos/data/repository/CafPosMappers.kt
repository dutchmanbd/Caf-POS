package com.devsstream.cafpos.data.repository

import com.devsstream.cafpos.core.database.OrderEntity
import com.devsstream.cafpos.core.database.OrderLineEntity
import com.devsstream.cafpos.core.database.OrderWithDetails
import com.devsstream.cafpos.core.database.PaymentEntity
import com.devsstream.cafpos.core.model.OrderDiscountType
import com.devsstream.cafpos.core.model.OrderPriceBreakdown
import com.devsstream.cafpos.core.model.OrderRecord
import com.devsstream.cafpos.core.model.OrderStatus
import com.devsstream.cafpos.core.model.PaymentMethod
import com.devsstream.cafpos.core.model.PaymentRecord
import com.devsstream.cafpos.core.model.PaymentStatus
import com.devsstream.cafpos.core.model.PricedLine
import com.devsstream.cafpos.core.model.PricedModifier
import com.devsstream.cafpos.core.model.ProductCategory
import com.devsstream.cafpos.core.network.OrderLineModifierSyncDto
import com.devsstream.cafpos.core.network.OrderLineSyncDto
import com.devsstream.cafpos.core.network.OrderPaymentSyncDto
import com.devsstream.cafpos.core.network.OrderSyncDto
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

fun OrderRecord.toEntity(): OrderEntity = OrderEntity(
    clientOrderId = clientOrderId,
    receiptNo = receiptNo,
    serverOrderNo = serverOrderNo,
    businessDate = businessDate,
    serverTimestampMs = serverTimestampMs,
    catalogVersion = catalogVersion,
    couponCode = couponCode,
    rawLinesTotalPoisha = breakdown.rawLinesTotalPoisha,
    p1BakeryDiscountPoisha = breakdown.p1BakeryDiscountPoisha,
    p2HappyHourDiscountPoisha = breakdown.p2HappyHourDiscountPoisha,
    subtotalPoisha = breakdown.subtotalPoisha,
    orderDiscountType = breakdown.orderDiscountType.name,
    orderDiscountLabel = breakdown.orderDiscountLabel,
    orderDiscountPoisha = breakdown.orderDiscountPoisha,
    discountedSubtotalPoisha = breakdown.discountedSubtotalPoisha,
    vatPoisha = breakdown.vatPoisha,
    exactTotalPoisha = breakdown.exactTotalPoisha,
    payablePoisha = breakdown.payablePoisha,
    status = status.name,
    syncAttempts = syncAttempts,
    lastError = lastError,
    createdAtSeq = createdAtSeq
)

fun PricedLine.toEntity(orderId: String): OrderLineEntity {
    val modifierDtos = modifiers.map {
        OrderLineModifierSyncDto(it.optionId, it.optionName, it.unitPricePoisha, it.quantity)
    }
    return OrderLineEntity(
        orderId = orderId,
        productId = productId,
        productName = productName,
        category = category.name,
        sizeId = sizeId,
        sizeName = sizeName,
        modifiersJson = json.encodeToString(modifierDtos),
        unitPricePoisha = unitPricePoisha,
        quantity = quantity,
        lineTotalPoisha = lineTotalPoisha
    )
}

fun PaymentRecord.toEntity(): PaymentEntity = PaymentEntity(
    id = id,
    orderId = orderId,
    method = method.name,
    amountPoisha = amountPoisha,
    tenderedPoisha = tenderedPoisha,
    changePoisha = changePoisha,
    cardRef = cardRef,
    authCode = authCode,
    status = status.name
)

fun OrderWithDetails.toDomain(): OrderRecord {
    val domainLines = lines.map { line ->
        val modifierDtos: List<OrderLineModifierSyncDto> =
            if (line.modifiersJson.isBlank()) emptyList()
            else json.decodeFromString(line.modifiersJson)
        PricedLine(
            productId = line.productId,
            productName = line.productName,
            category = ProductCategory.valueOf(line.category),
            sizeId = line.sizeId,
            sizeName = line.sizeName,
            modifiers = modifierDtos.map {
                PricedModifier(it.optionId, it.optionName, it.unitPricePoisha, it.quantity)
            },
            unitPricePoisha = line.unitPricePoisha,
            quantity = line.quantity,
            lineTotalPoisha = line.lineTotalPoisha
        )
    }
    val breakdown = OrderPriceBreakdown(
        lines = domainLines,
        rawLinesTotalPoisha = order.rawLinesTotalPoisha,
        p1BakeryDiscountPoisha = order.p1BakeryDiscountPoisha,
        p2HappyHourDiscountPoisha = order.p2HappyHourDiscountPoisha,
        subtotalPoisha = order.subtotalPoisha,
        orderDiscountType = OrderDiscountType.valueOf(order.orderDiscountType),
        orderDiscountLabel = order.orderDiscountLabel,
        orderDiscountPoisha = order.orderDiscountPoisha,
        couponRejection = null,
        discountedSubtotalPoisha = order.discountedSubtotalPoisha,
        vatPoisha = order.vatPoisha,
        exactTotalPoisha = order.exactTotalPoisha,
        payablePoisha = order.payablePoisha
    )
    val domainPayments = payments.map { p ->
        PaymentRecord(
            id = p.id,
            orderId = p.orderId,
            method = PaymentMethod.valueOf(p.method),
            amountPoisha = p.amountPoisha,
            tenderedPoisha = p.tenderedPoisha,
            changePoisha = p.changePoisha,
            cardRef = p.cardRef,
            authCode = p.authCode,
            status = PaymentStatus.valueOf(p.status)
        )
    }
    return OrderRecord(
        clientOrderId = order.clientOrderId,
        receiptNo = order.receiptNo,
        serverOrderNo = order.serverOrderNo,
        businessDate = order.businessDate,
        serverTimestampMs = order.serverTimestampMs,
        catalogVersion = order.catalogVersion,
        couponCode = order.couponCode,
        breakdown = breakdown,
        payments = domainPayments,
        status = OrderStatus.valueOf(order.status),
        syncAttempts = order.syncAttempts,
        lastError = order.lastError,
        createdAtSeq = order.createdAtSeq
    )
}

fun OrderRecord.toSyncDto(): OrderSyncDto = OrderSyncDto(
    clientOrderId = clientOrderId,
    receiptNo = receiptNo,
    businessDate = businessDate,
    serverTimestampMs = serverTimestampMs,
    catalogVersion = catalogVersion,
    couponCode = couponCode,
    lines = breakdown.lines.map { line ->
        OrderLineSyncDto(
            productId = line.productId,
            productName = line.productName,
            category = line.category.name,
            sizeId = line.sizeId,
            sizeName = line.sizeName,
            modifiers = line.modifiers.map { m ->
                OrderLineModifierSyncDto(m.optionId, m.optionName, m.unitPricePoisha, m.quantity)
            },
            unitPricePoisha = line.unitPricePoisha,
            quantity = line.quantity,
            lineTotalPoisha = line.lineTotalPoisha
        )
    },
    p1BakeryDiscountPoisha = breakdown.p1BakeryDiscountPoisha,
    p2HappyHourDiscountPoisha = breakdown.p2HappyHourDiscountPoisha,
    subtotalPoisha = breakdown.subtotalPoisha,
    orderDiscountType = breakdown.orderDiscountType.name,
    orderDiscountPoisha = breakdown.orderDiscountPoisha,
    vatPoisha = breakdown.vatPoisha,
    payablePoisha = breakdown.payablePoisha,
    payments = payments
        .filter { it.status == PaymentStatus.APPROVED }
        .map { p ->
            OrderPaymentSyncDto(
                method = p.method.name,
                amountPoisha = p.amountPoisha,
                tenderedPoisha = p.tenderedPoisha,
                changePoisha = p.changePoisha,
                cardRef = p.cardRef,
                authCode = p.authCode
            )
        }
)
