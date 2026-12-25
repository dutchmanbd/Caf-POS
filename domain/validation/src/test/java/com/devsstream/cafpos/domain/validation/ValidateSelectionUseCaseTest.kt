package com.devsstream.cafpos.domain.validation

import com.devsstream.cafpos.core.model.ItemSelection
import com.devsstream.cafpos.core.network.AppendixACatalogFactory
import com.devsstream.cafpos.core.network.toDomain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Section 8 Acceptance Tests: TC-01 through TC-04 (Catalog & item validation rules).
 * Runs in pure Kotlin JVM module :domain:validation (zero Android dependencies).
 */
class ValidateSelectionUseCaseTest {

    private val catalog = AppendixACatalogFactory.create(1).toDomain()

    @Test
    fun `TC-01 Latte with no size is blocked because a size is required`() {
        val latte = catalog.findProduct("latte")!!
        val violations = validate(
            selection = ItemSelection(productId = "latte", sizeId = null),
            product = latte,
            catalog = catalog
        )
        assertEquals(1, violations.size)
        assertEquals("size", violations[0].ruleOrGroupId)
        assertTrue(violations[0].message.contains("size is required", ignoreCase = true))
    }

    @Test
    fun `TC-02 Americano Regular with Extra shot x3 is blocked by shots max 2`() {
        val americano = catalog.findProduct("americano")!!
        val violations = validate(
            selection = ItemSelection(
                productId = "americano",
                sizeId = "regular",
                modifierQuantities = mapOf("extra_shot" to 3)
            ),
            product = americano,
            catalog = catalog
        )
        assertEquals(1, violations.size)
        assertEquals("shots", violations[0].ruleOrGroupId)
        assertTrue(violations[0].message.contains("max 2", ignoreCase = true))
    }

    @Test
    fun `TC-03 Latte Regular with Hazelnut and no milk is blocked by R1`() {
        val latte = catalog.findProduct("latte")!!
        val violations = validate(
            selection = ItemSelection(
                productId = "latte",
                sizeId = "regular",
                modifierQuantities = mapOf("hazelnut" to 1)
            ),
            product = latte,
            catalog = catalog
        )
        assertEquals(1, violations.size)
        assertEquals("R1", violations[0].ruleOrGroupId)
        assertTrue(violations[0].message.contains("Hazelnut requires Oat or Almond", ignoreCase = true))
    }

    @Test
    fun `TC-04 Latte Large with Almond, Caramel, Hazelnut, Vanilla reports both syrup maxDistinct and R2`() {
        val latte = catalog.findProduct("latte")!!
        val violations = validate(
            selection = ItemSelection(
                productId = "latte",
                sizeId = "large",
                modifierQuantities = mapOf(
                    "almond" to 1,
                    "caramel" to 1,
                    "hazelnut" to 1,
                    "vanilla" to 1
                )
            ),
            product = latte,
            catalog = catalog
        )
        assertEquals(2, violations.size)
        val ids = violations.map { it.ruleOrGroupId }.toSet()
        assertTrue("Expected syrup group violation", "syrup" in ids)
        assertTrue("Expected R2 rule violation", "R2" in ids)
    }
}
