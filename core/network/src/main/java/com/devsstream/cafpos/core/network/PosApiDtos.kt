package com.devsstream.cafpos.core.network

import kotlinx.serialization.Serializable

@Serializable
data class ProductSizeDto(
    val id: String,
    val name: String,
    val priceDeltaPoisha: Long
)

@Serializable
data class ModifierOptionDto(
    val id: String,
    val name: String,
    val pricePoisha: Long,
    val maxQuantity: Int = 1
)

@Serializable
data class ModifierGroupDto(
    val id: String,
    val name: String,
    val maxTotalUnits: Int? = null,
    val maxDistinctOptions: Int? = null,
    val maxPerOption: Int? = null,
    val options: List<ModifierOptionDto>
)

@Serializable
data class CatalogRuleDto(
    val id: String,
    val type: String,
    val triggerOptionId: String,
    val targetOptionIds: List<String>,
    val description: String
)

@Serializable
data class ProductDto(
    val id: String,
    val name: String,
    val category: String,
    val basePricePoisha: Long,
    val sizes: List<ProductSizeDto>,
    val modifierGroupIds: List<String>
)

@Serializable
data class BakeryPromoDto(
    val id: String,
    val category: String,
    val buyQuantity: Int,
    val freeQuantity: Int
)

@Serializable
data class HappyHourPromoDto(
    val id: String,
    val category: String,
    val discountPercent: Int,
    val startTimeIso: String,
    val endTimeExclusiveIso: String,
    val zoneId: String
)

@Serializable
data class ThresholdDiscountDto(
    val id: String,
    val minSubtotalPoisha: Long,
    val discountAmountPoisha: Long
)

@Serializable
data class CouponPromoDto(
    val id: String,
    val code: String,
    val discountPercent: Int,
    val maxDiscountPoisha: Long,
    val expiresAtEpochMs: Long
)

@Serializable
data class PromotionsConfigDto(
    val bakeryPromo: BakeryPromoDto?,
    val happyHourPromo: HappyHourPromoDto?,
    val thresholdDiscount: ThresholdDiscountDto?,
    val coupons: List<CouponPromoDto>,
    val vatPercent: Int = 5
)

@Serializable
data class CatalogDto(
    val version: Int,
    val products: List<ProductDto>,
    val modifierGroups: List<ModifierGroupDto>,
    val rules: List<CatalogRuleDto>,
    val promotions: PromotionsConfigDto
)

@Serializable
data class CatalogResponseDto(
    val version: Int,
    val serverTimeMs: Long,
    val catalog: CatalogDto
)

@Serializable
data class OrderLineModifierSyncDto(
    val optionId: String,
    val optionName: String,
    val unitPricePoisha: Long,
    val quantity: Int
)

@Serializable
data class OrderLineSyncDto(
    val productId: String,
    val productName: String,
    val category: String,
    val sizeId: String?,
    val sizeName: String?,
    val modifiers: List<OrderLineModifierSyncDto>,
    val unitPricePoisha: Long,
    val quantity: Int,
    val lineTotalPoisha: Long
)

@Serializable
data class OrderPaymentSyncDto(
    val method: String,
    val amountPoisha: Long,
    val tenderedPoisha: Long,
    val changePoisha: Long,
    val cardRef: String?,
    val authCode: String?
)

@Serializable
data class OrderSyncDto(
    val clientOrderId: String,
    val receiptNo: String,
    val businessDate: String,
    val serverTimestampMs: Long,
    val catalogVersion: Int,
    val couponCode: String?,
    val lines: List<OrderLineSyncDto>,
    val p1BakeryDiscountPoisha: Long,
    val p2HappyHourDiscountPoisha: Long,
    val subtotalPoisha: Long,
    val orderDiscountType: String,
    val orderDiscountPoisha: Long,
    val vatPoisha: Long,
    val payablePoisha: Long,
    val payments: List<OrderPaymentSyncDto>
)

@Serializable
data class PostOrderResponseDto(
    val serverOrderNo: String,
    val serverTimeMs: Long,
    val duplicate: Boolean
)
