package com.devsstream.cafpos.core.model

import java.time.LocalTime

enum class ProductCategory {
    BEVERAGE,
    FOOD,
    BAKERY
}

data class ProductSize(
    val id: String,
    val name: String,
    val priceDeltaPoisha: Long
)

data class ModifierOption(
    val id: String,
    val name: String,
    val pricePoisha: Long,
    val maxQuantity: Int = 1
)

data class ModifierGroup(
    val id: String,
    val name: String,
    val maxTotalUnits: Int? = null,
    val maxDistinctOptions: Int? = null,
    val maxPerOption: Int? = null,
    val options: List<ModifierOption>
)

enum class RuleType {
    REQUIRES,
    EXCLUDES
}

data class CatalogRule(
    val id: String,
    val type: RuleType,
    val triggerOptionId: String,
    val targetOptionIds: List<String>,
    val description: String
)

data class Product(
    val id: String,
    val name: String,
    val category: ProductCategory,
    val basePricePoisha: Long,
    val sizes: List<ProductSize>,
    val modifierGroupIds: List<String>
)

data class BakeryPromoConfig(
    val id: String,
    val category: ProductCategory,
    val buyQuantity: Int,
    val freeQuantity: Int
)

data class HappyHourPromoConfig(
    val id: String,
    val category: ProductCategory,
    val discountPercent: Int,
    val startTime: LocalTime,
    val endTimeExclusive: LocalTime,
    val zoneId: String
)

data class ThresholdDiscountConfig(
    val id: String,
    val minSubtotalPoisha: Long,
    val discountAmountPoisha: Long
)

data class CouponPromoConfig(
    val id: String,
    val code: String,
    val discountPercent: Int,
    val maxDiscountPoisha: Long,
    val expiresAtEpochMs: Long
)

data class PromotionsConfig(
    val bakeryPromo: BakeryPromoConfig?,
    val happyHourPromo: HappyHourPromoConfig?,
    val thresholdDiscount: ThresholdDiscountConfig?,
    val coupons: List<CouponPromoConfig>,
    val vatPercent: Int = 5
)

data class Catalog(
    val version: Int,
    val products: List<Product>,
    val modifierGroups: List<ModifierGroup>,
    val rules: List<CatalogRule>,
    val promotions: PromotionsConfig
) {
    fun findProduct(productId: String): Product? = products.firstOrNull { it.id == productId }

    fun findGroup(groupId: String): ModifierGroup? = modifierGroups.firstOrNull { it.id == groupId }

    fun findOptionWithGroup(optionId: String): Pair<ModifierGroup, ModifierOption>? {
        for (group in modifierGroups) {
            val opt = group.options.firstOrNull { it.id == optionId }
            if (opt != null) return group to opt
        }
        return null
    }
}
