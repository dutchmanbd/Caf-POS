package com.devsstream.cafpos.domain.pricing

import com.devsstream.cafpos.core.model.Catalog
import com.devsstream.cafpos.core.model.CouponRejection
import com.devsstream.cafpos.core.model.OrderDiscountType
import com.devsstream.cafpos.core.model.OrderLineInput
import com.devsstream.cafpos.core.model.OrderPriceBreakdown
import com.devsstream.cafpos.core.model.PricedLine
import com.devsstream.cafpos.core.model.PricedModifier
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

/**
 * Pure Kotlin pricing engine for Part B (zero Android dependencies).
 * All money is Long poisha (1 BDT = 100 poisha).
 */
fun priceOrder(
    lines: List<OrderLineInput>,
    catalog: Catalog,
    coupon: String?,
    serverTime: Instant
): OrderPriceBreakdown {
    val promotions = catalog.promotions

    // Step 1: Unit price = base + size + sum(option price * option qty); Line total = unit price * qty
    val pricedLines = lines.map { line ->
        val product = requireNotNull(catalog.findProduct(line.selection.productId)) {
            "Product not found in catalog: ${line.selection.productId}"
        }
        val size = line.selection.sizeId?.let { sizeId ->
            product.sizes.firstOrNull { it.id == sizeId }
        }
        val pricedModifiers = line.selection.modifierQuantities
            .filterValues { it > 0 }
            .mapNotNull { (optionId, qty) ->
                val (_, option) = catalog.findOptionWithGroup(optionId) ?: return@mapNotNull null
                PricedModifier(
                    optionId = option.id,
                    optionName = option.name,
                    unitPricePoisha = option.pricePoisha,
                    quantity = qty
                )
            }
        val modifiersTotal = pricedModifiers.sumOf { it.unitPricePoisha * it.quantity }
        val unitPrice = product.basePricePoisha + (size?.priceDeltaPoisha ?: 0L) + modifiersTotal
        val lineTotal = unitPrice * line.quantity

        PricedLine(
            productId = product.id,
            productName = product.name,
            category = product.category,
            sizeId = size?.id,
            sizeName = size?.name,
            modifiers = pricedModifiers,
            unitPricePoisha = unitPrice,
            quantity = line.quantity,
            lineTotalPoisha = lineTotal
        )
    }

    val rawLinesTotal = pricedLines.sumOf { it.lineTotalPoisha }

    // Step 2: P1 Bakery 3-for-2 (whole order): floor(bakeryUnits / 3) cheapest units free
    val p1Discount = promotions.bakeryPromo?.let { bakeryPromo ->
        val bakeryUnitPrices = mutableListOf<Long>()
        for (line in pricedLines) {
            if (line.category == bakeryPromo.category) {
                repeat(line.quantity) {
                    bakeryUnitPrices += line.unitPricePoisha
                }
            }
        }
        val freeCount = (bakeryUnitPrices.size / bakeryPromo.buyQuantity) * bakeryPromo.freeQuantity
        if (freeCount > 0) {
            bakeryUnitPrices.sorted().take(freeCount).sum()
        } else {
            0L
        }
    } ?: 0L

    // Step 3: P2 Happy hour: 10% off every BEVERAGE line total if 15:00:00 <= time < 17:00:00 (Asia/Dhaka)
    val p2Discount = promotions.happyHourPromo?.let { happyHour ->
        val localTime = serverTime.atZone(ZoneId.of(happyHour.zoneId)).toLocalTime()
        val inHappyHour = !localTime.isBefore(happyHour.startTime) &&
            localTime.isBefore(happyHour.endTimeExclusive)
        if (inHappyHour) {
            pricedLines
                .filter { it.category == happyHour.category }
                .sumOf { percentHalfUp(it.lineTotalPoisha, happyHour.discountPercent) }
        } else {
            0L
        }
    } ?: 0L

    // Step 4: Subtotal = sum of line totals - P1 - P2
    val subtotal = (rawLinesTotal - p1Discount - p2Discount).coerceAtLeast(0L)

    // Step 5: Order discount — pick larger; on tie pick T1
    val t1Discount = promotions.thresholdDiscount?.let { threshold ->
        if (subtotal >= threshold.minSubtotalPoisha) threshold.discountAmountPoisha else 0L
    } ?: 0L

    var c1Discount = 0L
    var couponRejection: CouponRejection? = null
    val normalizedCoupon = coupon?.trim()?.takeIf { it.isNotEmpty() }
    if (normalizedCoupon != null) {
        val matchedCoupon = promotions.coupons.firstOrNull {
            it.code.equals(normalizedCoupon, ignoreCase = true)
        }
        if (matchedCoupon == null) {
            couponRejection = CouponRejection(normalizedCoupon, "Invalid coupon code")
        } else if (serverTime.toEpochMilli() >= matchedCoupon.expiresAtEpochMs) {
            couponRejection = CouponRejection(matchedCoupon.code, "Coupon expired")
        } else {
            val rawCouponDiscount = percentHalfUp(subtotal, matchedCoupon.discountPercent)
            c1Discount = rawCouponDiscount.coerceAtMost(matchedCoupon.maxDiscountPoisha)
        }
    }

    val (orderDiscountType, orderDiscountLabel, orderDiscountAmount) = when {
        t1Discount == 0L && c1Discount == 0L -> Triple(OrderDiscountType.NONE, null, 0L)
        c1Discount > t1Discount -> Triple(OrderDiscountType.COUPON_C1, "Coupon $normalizedCoupon", c1Discount)
        else -> Triple(OrderDiscountType.THRESHOLD_T1, "Order Discount T1", t1Discount)
    }

    val discountedSubtotal = (subtotal - orderDiscountAmount).coerceAtLeast(0L)

    // Step 6: VAT 5% on discounted subtotal (half-up to nearest poisha); Payable rounded half-up to whole BDT
    val vat = percentHalfUp(discountedSubtotal, promotions.vatPercent)
    val exactTotal = discountedSubtotal + vat
    val payable = roundHalfUpToWholeBdt(exactTotal)

    return OrderPriceBreakdown(
        lines = pricedLines,
        rawLinesTotalPoisha = rawLinesTotal,
        p1BakeryDiscountPoisha = p1Discount,
        p2HappyHourDiscountPoisha = p2Discount,
        subtotalPoisha = subtotal,
        orderDiscountType = orderDiscountType,
        orderDiscountLabel = orderDiscountLabel,
        orderDiscountPoisha = orderDiscountAmount,
        couponRejection = couponRejection,
        discountedSubtotalPoisha = discountedSubtotal,
        vatPoisha = vat,
        exactTotalPoisha = exactTotal,
        payablePoisha = payable
    )
}

/** Computes percentage of a non-negative poisha amount with half-up rounding to the nearest poisha. */
fun percentHalfUp(amountPoisha: Long, percent: Int): Long {
    require(amountPoisha >= 0L) { "Amount must be non-negative" }
    return (amountPoisha * percent + 50L) / 100L
}

/** Rounds a non-negative poisha amount half-up to the nearest whole BDT (100 poisha). */
fun roundHalfUpToWholeBdt(amountPoisha: Long): Long {
    require(amountPoisha >= 0L) { "Amount must be non-negative" }
    return ((amountPoisha + 50L) / 100L) * 100L
}

class PriceOrderUseCase @Inject constructor() {
    operator fun invoke(
        lines: List<OrderLineInput>,
        catalog: Catalog,
        coupon: String?,
        serverTime: Instant
    ): OrderPriceBreakdown = priceOrder(lines, catalog, coupon, serverTime)
}
