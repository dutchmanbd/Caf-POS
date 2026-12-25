package com.devsstream.cafpos.core.network

import java.time.ZoneId
import java.time.ZonedDateTime

object AppendixACatalogFactory {

    private val DHAKA_ZONE = ZoneId.of("Asia/Dhaka")

    fun create(version: Int = 1): CatalogDto {
        val latteBasePoisha = if (version >= 2) 24_000L else 22_000L
        val couponExpiryMs = ZonedDateTime.of(2026, 12, 1, 0, 0, 0, 0, DHAKA_ZONE)
            .toInstant()
            .toEpochMilli()

        val beverageGroups = listOf("milk", "shots", "syrup")
        return CatalogDto(
            version = version,
            products = listOf(
                ProductDto(
                    id = "americano",
                    name = "Americano",
                    category = "BEVERAGE",
                    basePricePoisha = 18_000L,
                    sizes = listOf(
                        ProductSizeDto("regular", "Regular", 0L),
                        ProductSizeDto("large", "Large", 4_000L)
                    ),
                    modifierGroupIds = beverageGroups
                ),
                ProductDto(
                    id = "latte",
                    name = "Latte",
                    category = "BEVERAGE",
                    basePricePoisha = latteBasePoisha,
                    sizes = listOf(
                        ProductSizeDto("regular", "Regular", 0L),
                        ProductSizeDto("large", "Large", 5_000L)
                    ),
                    modifierGroupIds = beverageGroups
                ),
                ProductDto(
                    id = "iced_tea",
                    name = "Iced Tea",
                    category = "BEVERAGE",
                    basePricePoisha = 12_000L,
                    sizes = listOf(
                        ProductSizeDto("regular", "Regular", 0L),
                        ProductSizeDto("large", "Large", 3_000L)
                    ),
                    modifierGroupIds = listOf("syrup")
                ),
                ProductDto(
                    id = "chicken_sandwich",
                    name = "Chicken Sandwich",
                    category = "FOOD",
                    basePricePoisha = 32_000L,
                    sizes = emptyList(),
                    modifierGroupIds = emptyList()
                ),
                ProductDto(
                    id = "veg_wrap",
                    name = "Veg Wrap",
                    category = "FOOD",
                    basePricePoisha = 26_000L,
                    sizes = emptyList(),
                    modifierGroupIds = emptyList()
                ),
                ProductDto(
                    id = "croissant",
                    name = "Croissant",
                    category = "BAKERY",
                    basePricePoisha = 15_000L,
                    sizes = emptyList(),
                    modifierGroupIds = emptyList()
                ),
                ProductDto(
                    id = "brownie",
                    name = "Brownie",
                    category = "BAKERY",
                    basePricePoisha = 12_000L,
                    sizes = emptyList(),
                    modifierGroupIds = emptyList()
                )
            ),
            modifierGroups = listOf(
                ModifierGroupDto(
                    id = "milk",
                    name = "Milk",
                    maxTotalUnits = 1,
                    maxDistinctOptions = null,
                    maxPerOption = 1,
                    options = listOf(
                        ModifierOptionDto("oat", "Oat", 6_000L, maxQuantity = 1),
                        ModifierOptionDto("almond", "Almond", 7_000L, maxQuantity = 1)
                    )
                ),
                ModifierGroupDto(
                    id = "shots",
                    name = "Shots",
                    maxTotalUnits = 2,
                    maxDistinctOptions = null,
                    maxPerOption = null,
                    options = listOf(
                        ModifierOptionDto("extra_shot", "Extra shot", 5_000L, maxQuantity = 2)
                    )
                ),
                ModifierGroupDto(
                    id = "syrup",
                    name = "Syrup",
                    maxTotalUnits = null,
                    maxDistinctOptions = 2,
                    maxPerOption = 1,
                    options = listOf(
                        ModifierOptionDto("vanilla", "Vanilla", 3_000L, maxQuantity = 1),
                        ModifierOptionDto("caramel", "Caramel", 3_000L, maxQuantity = 1),
                        ModifierOptionDto("hazelnut", "Hazelnut", 3_500L, maxQuantity = 1)
                    )
                )
            ),
            rules = listOf(
                CatalogRuleDto(
                    id = "R1",
                    type = "REQUIRES",
                    triggerOptionId = "hazelnut",
                    targetOptionIds = listOf("oat", "almond"),
                    description = "Hazelnut requires Oat or Almond (R1)"
                ),
                CatalogRuleDto(
                    id = "R2",
                    type = "EXCLUDES",
                    triggerOptionId = "almond",
                    targetOptionIds = listOf("caramel"),
                    description = "Almond excludes Caramel (R2)"
                )
            ),
            promotions = PromotionsConfigDto(
                bakeryPromo = BakeryPromoDto(
                    id = "P1",
                    category = "BAKERY",
                    buyQuantity = 3,
                    freeQuantity = 1
                ),
                happyHourPromo = HappyHourPromoDto(
                    id = "P2",
                    category = "BEVERAGE",
                    discountPercent = 10,
                    startTimeIso = "15:00:00",
                    endTimeExclusiveIso = "17:00:00",
                    zoneId = "Asia/Dhaka"
                ),
                thresholdDiscount = ThresholdDiscountDto(
                    id = "T1",
                    minSubtotalPoisha = 100_000L,
                    discountAmountPoisha = 8_000L
                ),
                coupons = listOf(
                    CouponPromoDto(
                        id = "C1",
                        code = "DEVS10",
                        discountPercent = 10,
                        maxDiscountPoisha = 12_000L,
                        expiresAtEpochMs = couponExpiryMs
                    )
                ),
                vatPercent = 5
            )
        )
    }
}
