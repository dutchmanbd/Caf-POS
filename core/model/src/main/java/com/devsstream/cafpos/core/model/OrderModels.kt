package com.devsstream.cafpos.core.model

data class ItemSelection(
    val productId: String,
    val sizeId: String? = null,
    val modifierQuantities: Map<String, Int> = emptyMap()
)

data class ValidationViolation(
    val ruleOrGroupId: String,
    val message: String
)

data class OrderLineInput(
    val selection: ItemSelection,
    val quantity: Int
)

data class PricedModifier(
    val optionId: String,
    val optionName: String,
    val unitPricePoisha: Long,
    val quantity: Int
)

data class PricedLine(
    val productId: String,
    val productName: String,
    val category: ProductCategory,
    val sizeId: String?,
    val sizeName: String?,
    val modifiers: List<PricedModifier>,
    val unitPricePoisha: Long,
    val quantity: Int,
    val lineTotalPoisha: Long
)

enum class OrderDiscountType {
    NONE,
    THRESHOLD_T1,
    COUPON_C1
}

data class CouponRejection(
    val code: String,
    val reason: String
)

data class OrderPriceBreakdown(
    val lines: List<PricedLine>,
    val rawLinesTotalPoisha: Long,
    val p1BakeryDiscountPoisha: Long,
    val p2HappyHourDiscountPoisha: Long,
    val subtotalPoisha: Long,
    val orderDiscountType: OrderDiscountType,
    val orderDiscountLabel: String?,
    val orderDiscountPoisha: Long,
    val couponRejection: CouponRejection?,
    val discountedSubtotalPoisha: Long,
    val vatPoisha: Long,
    val exactTotalPoisha: Long,
    val payablePoisha: Long
)

enum class OrderStatus {
    PENDING_PAYMENT,
    PENDING_SYNC,
    SYNCING,
    SYNCED,
    FAILED
}

enum class PaymentMethod {
    CASH,
    CARD
}

enum class PaymentStatus {
    PENDING,
    APPROVED,
    DECLINED
}

data class PaymentRecord(
    val id: String,
    val orderId: String,
    val method: PaymentMethod,
    val amountPoisha: Long,
    val tenderedPoisha: Long,
    val changePoisha: Long,
    val cardRef: String? = null,
    val authCode: String? = null,
    val status: PaymentStatus
)

data class OrderRecord(
    val clientOrderId: String,
    val receiptNo: String,
    val serverOrderNo: String? = null,
    val businessDate: String,
    val serverTimestampMs: Long,
    val catalogVersion: Int,
    val couponCode: String? = null,
    val breakdown: OrderPriceBreakdown,
    val payments: List<PaymentRecord>,
    val status: OrderStatus,
    val syncAttempts: Int = 0,
    val lastError: String? = null,
    val createdAtSeq: Long = 0L
)

data class DailySalesSummary(
    val businessDate: String,
    val totalPayablePoisha: Long,
    val orderCount: Int,
    val topItemName: String?,
    val topItemUnits: Int,
    val cashTotalPoisha: Long,
    val cardTotalPoisha: Long,
    val unsyncedCount: Int
)

sealed interface CardPaymentResult {
    data class Approved(val authCode: String, val ref: String) : CardPaymentResult
    data class Declined(val reason: String, val ref: String) : CardPaymentResult
    data class Unknown(val ref: String) : CardPaymentResult
}
