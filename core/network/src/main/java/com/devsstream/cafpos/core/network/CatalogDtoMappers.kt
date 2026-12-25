package com.devsstream.cafpos.core.network

import com.devsstream.cafpos.core.model.BakeryPromoConfig
import com.devsstream.cafpos.core.model.Catalog
import com.devsstream.cafpos.core.model.CatalogRule
import com.devsstream.cafpos.core.model.CouponPromoConfig
import com.devsstream.cafpos.core.model.HappyHourPromoConfig
import com.devsstream.cafpos.core.model.ModifierGroup
import com.devsstream.cafpos.core.model.ModifierOption
import com.devsstream.cafpos.core.model.Product
import com.devsstream.cafpos.core.model.ProductCategory
import com.devsstream.cafpos.core.model.ProductSize
import com.devsstream.cafpos.core.model.PromotionsConfig
import com.devsstream.cafpos.core.model.RuleType
import com.devsstream.cafpos.core.model.ThresholdDiscountConfig
import java.time.LocalTime

fun CatalogDto.toDomain(): Catalog = Catalog(
    version = version,
    products = products.map { it.toDomain() },
    modifierGroups = modifierGroups.map { it.toDomain() },
    rules = rules.map { it.toDomain() },
    promotions = promotions.toDomain()
)

fun ProductDto.toDomain(): Product = Product(
    id = id,
    name = name,
    category = ProductCategory.valueOf(category),
    basePricePoisha = basePricePoisha,
    sizes = sizes.map { ProductSize(it.id, it.name, it.priceDeltaPoisha) },
    modifierGroupIds = modifierGroupIds
)

fun ModifierGroupDto.toDomain(): ModifierGroup = ModifierGroup(
    id = id,
    name = name,
    maxTotalUnits = maxTotalUnits,
    maxDistinctOptions = maxDistinctOptions,
    maxPerOption = maxPerOption,
    options = options.map { ModifierOption(it.id, it.name, it.pricePoisha, it.maxQuantity) }
)

fun CatalogRuleDto.toDomain(): CatalogRule = CatalogRule(
    id = id,
    type = RuleType.valueOf(type),
    triggerOptionId = triggerOptionId,
    targetOptionIds = targetOptionIds,
    description = description
)

fun PromotionsConfigDto.toDomain(): PromotionsConfig = PromotionsConfig(
    bakeryPromo = bakeryPromo?.let {
        BakeryPromoConfig(it.id, ProductCategory.valueOf(it.category), it.buyQuantity, it.freeQuantity)
    },
    happyHourPromo = happyHourPromo?.let {
        HappyHourPromoConfig(
            id = it.id,
            category = ProductCategory.valueOf(it.category),
            discountPercent = it.discountPercent,
            startTime = LocalTime.parse(it.startTimeIso),
            endTimeExclusive = LocalTime.parse(it.endTimeExclusiveIso),
            zoneId = it.zoneId
        )
    },
    thresholdDiscount = thresholdDiscount?.let {
        ThresholdDiscountConfig(it.id, it.minSubtotalPoisha, it.discountAmountPoisha)
    },
    coupons = coupons.map {
        CouponPromoConfig(it.id, it.code, it.discountPercent, it.maxDiscountPoisha, it.expiresAtEpochMs)
    },
    vatPercent = vatPercent
)
