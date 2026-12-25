package com.devsstream.cafpos.domain.pricing

import com.devsstream.cafpos.core.common.CafPosTime
import com.devsstream.cafpos.core.common.formatPoisha
import com.devsstream.cafpos.core.common.formatWholeBdt
import com.devsstream.cafpos.core.model.ItemSelection
import com.devsstream.cafpos.core.model.OrderDiscountType
import com.devsstream.cafpos.core.model.OrderLineInput
import com.devsstream.cafpos.core.network.AppendixACatalogFactory
import com.devsstream.cafpos.core.network.toDomain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.time.Instant
import java.time.ZonedDateTime

/**
 * Section 8 Acceptance Tests: TC-05 through TC-08 (Pure Kotlin pricing engine).
 * Runs in pure Kotlin JVM module :domain:pricing (zero Android dependencies).
 */
class PriceOrderUseCaseTest {

    private val catalog = AppendixACatalogFactory.create(1).toDomain()
    private val dhaka = CafPosTime.DHAKA_ZONE

    private val selectionX = ItemSelection(
        productId = "latte",
        sizeId = "large",
        modifierQuantities = mapOf("oat" to 1, "extra_shot" to 1, "vanilla" to 1)
    )
    private val selectionY = ItemSelection(
        productId = "americano",
        sizeId = "regular",
        modifierQuantities = mapOf("extra_shot" to 2, "caramel" to 1)
    )
    private val selectionZ = ItemSelection(
        productId = "iced_tea",
        sizeId = "large",
        modifierQuantities = mapOf("vanilla" to 1)
    )

    private fun dhakaInstant(year: Int, month: Int, day: Int, hour: Int, minute: Int, second: Int = 0): Instant =
        ZonedDateTime.of(year, month, day, hour, minute, second, 0, dhaka).toInstant()

    @Test
    fun `TC-05 Unit prices of X, Y, Z are exact`() {
        val time = dhakaInstant(2026, 11, 20, 10, 0)
        val breakdown = priceOrder(
            lines = listOf(
                OrderLineInput(selectionX, 1),
                OrderLineInput(selectionY, 1),
                OrderLineInput(selectionZ, 1)
            ),
            catalog = catalog,
            coupon = null,
            serverTime = time
        )
        assertEquals(41_000L, breakdown.lines[0].unitPricePoisha)
        assertEquals(31_000L, breakdown.lines[1].unitPricePoisha)
        assertEquals(18_000L, breakdown.lines[2].unitPricePoisha)
    }

    @Test
    fun `TC-06 Order X x2, Croissant x2, Brownie x2 at 20 Nov 15_30 with DEVS10`() {
        val lines = listOf(
            OrderLineInput(selectionX, 2),
            OrderLineInput(ItemSelection("croissant"), 2),
            OrderLineInput(ItemSelection("brownie"), 2)
        )
        val breakdown = priceOrder(
            lines = lines,
            catalog = catalog,
            coupon = "DEVS10",
            serverTime = dhakaInstant(2026, 11, 20, 15, 30)
        )
        assertEquals(12_000L, breakdown.p1BakeryDiscountPoisha)
        assertEquals(8_200L, breakdown.p2HappyHourDiscountPoisha)
        assertEquals(115_800L, breakdown.subtotalPoisha)
        assertEquals(OrderDiscountType.COUPON_C1, breakdown.orderDiscountType)
        assertEquals(11_580L, breakdown.orderDiscountPoisha)
        assertEquals(5_211L, breakdown.vatPoisha)
        assertEquals(109_400L, breakdown.payablePoisha)

        val q6 = priceOrder(
            lines = listOf(
                OrderLineInput(selectionX, 2),
                OrderLineInput(ItemSelection("croissant"), 2),
                OrderLineInput(ItemSelection("brownie"), 3)
            ),
            catalog = catalog,
            coupon = "DEVS10",
            serverTime = dhakaInstant(2026, 11, 20, 15, 30)
        )
        println(
            "Q6 -> P1=${formatPoisha(q6.p1BakeryDiscountPoisha)}, " +
                "P2=${formatPoisha(q6.p2HappyHourDiscountPoisha)}, " +
                "Subtotal=${formatPoisha(q6.subtotalPoisha)}, " +
                "Discount=${q6.orderDiscountType} ${formatPoisha(q6.orderDiscountPoisha)}, " +
                "VAT=${formatPoisha(q6.vatPoisha)}, " +
                "Exact=${formatPoisha(q6.exactTotalPoisha)}, " +
                "Payable=${formatWholeBdt(q6.payablePoisha)}"
        )
    }

    @Test
    fun `TC-07 Same order at 17_00_00 has no happy hour and C1 capped at 120`() {
        val lines = listOf(
            OrderLineInput(selectionX, 2),
            OrderLineInput(ItemSelection("croissant"), 2),
            OrderLineInput(ItemSelection("brownie"), 2)
        )
        val breakdown = priceOrder(
            lines = lines,
            catalog = catalog,
            coupon = "DEVS10",
            serverTime = dhakaInstant(2026, 11, 20, 17, 0, 0)
        )
        assertEquals(0L, breakdown.p2HappyHourDiscountPoisha)
        assertEquals(124_000L, breakdown.subtotalPoisha)
        assertEquals(OrderDiscountType.COUPON_C1, breakdown.orderDiscountType)
        assertEquals(12_000L, breakdown.orderDiscountPoisha)
        assertEquals(5_600L, breakdown.vatPoisha)
        assertEquals(117_600L, breakdown.payablePoisha)
    }

    @Test
    fun `TC-08 Same order on 1 Dec 2026 at 15_30 with DEVS10 rejects expired coupon and uses T1`() {
        val lines = listOf(
            OrderLineInput(selectionX, 2),
            OrderLineInput(ItemSelection("croissant"), 2),
            OrderLineInput(ItemSelection("brownie"), 2)
        )
        val breakdown = priceOrder(
            lines = lines,
            catalog = catalog,
            coupon = "DEVS10",
            serverTime = dhakaInstant(2026, 12, 1, 15, 30)
        )
        assertNotNull(breakdown.couponRejection)
        assertEquals(OrderDiscountType.THRESHOLD_T1, breakdown.orderDiscountType)
        assertEquals(8_000L, breakdown.orderDiscountPoisha)
        assertEquals(5_390L, breakdown.vatPoisha)
        assertEquals(113_200L, breakdown.payablePoisha)
    }
}
