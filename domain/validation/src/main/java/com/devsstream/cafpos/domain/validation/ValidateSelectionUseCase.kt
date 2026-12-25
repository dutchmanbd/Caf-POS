package com.devsstream.cafpos.domain.validation

import com.devsstream.cafpos.core.model.Catalog
import com.devsstream.cafpos.core.model.ItemSelection
import com.devsstream.cafpos.core.model.Product
import com.devsstream.cafpos.core.model.RuleType
import com.devsstream.cafpos.core.model.ValidationViolation
import javax.inject.Inject

/**
 * Pure Kotlin validation function for Part A.
 * Returns ALL violations (not just the first), each with the group/rule id and a readable message.
 */
fun validate(
    selection: ItemSelection,
    product: Product,
    catalog: Catalog
): List<ValidationViolation> {
    val violations = mutableListOf<ValidationViolation>()

    // 1. Size rule: products that have sizes need exactly one valid size.
    if (product.sizes.isNotEmpty()) {
        val validSize = selection.sizeId != null && product.sizes.any { it.id == selection.sizeId }
        if (!validSize) {
            violations += ValidationViolation(
                ruleOrGroupId = "size",
                message = "A size is required for ${product.name}"
            )
        }
    }

    val activeModifiers = selection.modifierQuantities.filterValues { it > 0 }
    val allowedGroupIds = product.modifierGroupIds.toSet()

    // 2. Applicability rule: a modifier group only applies to products that list it.
    for ((optionId, _) in activeModifiers) {
        val pair = catalog.findOptionWithGroup(optionId)
        if (pair == null) {
            violations += ValidationViolation(
                ruleOrGroupId = optionId,
                message = "Unknown modifier option: $optionId"
            )
        } else {
            val (group, option) = pair
            if (group.id !in allowedGroupIds) {
                violations += ValidationViolation(
                    ruleOrGroupId = group.id,
                    message = "${group.name} (${option.name}) does not apply to ${product.name}"
                )
            }
        }
    }

    // 3. Group limits: max (total units), maxDistinct (different options), maxPerOption.
    for (groupId in product.modifierGroupIds) {
        val group = catalog.findGroup(groupId) ?: continue
        val groupOptionIds = group.options.map { it.id }.toSet()
        val selectedInGroup = activeModifiers.filterKeys { it in groupOptionIds }

        val totalUnits = selectedInGroup.values.sum()
        val maxTotal = group.maxTotalUnits
        if (maxTotal != null && totalUnits > maxTotal) {
            violations += ValidationViolation(
                ruleOrGroupId = group.id,
                message = "${group.name} max $maxTotal"
            )
        }

        val distinctCount = selectedInGroup.size
        val maxDistinct = group.maxDistinctOptions
        if (maxDistinct != null && distinctCount > maxDistinct) {
            violations += ValidationViolation(
                ruleOrGroupId = group.id,
                message = "${group.name} at most $maxDistinct different"
            )
        }

        val maxPerOption = group.maxPerOption
        if (maxPerOption != null) {
            for ((optionId, qty) in selectedInGroup) {
                if (qty > maxPerOption) {
                    val optName = group.options.firstOrNull { it.id == optionId }?.name ?: optionId
                    violations += ValidationViolation(
                        ruleOrGroupId = group.id,
                        message = "$optName max $maxPerOption per option"
                    )
                }
            }
        }
    }

    // 4. Cross-option rules: requires & excludes.
    val selectedOptionIds = activeModifiers.keys
    for (rule in catalog.rules) {
        if (rule.triggerOptionId !in selectedOptionIds) continue
        when (rule.type) {
            RuleType.REQUIRES -> {
                val satisfied = rule.targetOptionIds.any { it in selectedOptionIds }
                if (!satisfied) {
                    violations += ValidationViolation(
                        ruleOrGroupId = rule.id,
                        message = rule.description
                    )
                }
            }
            RuleType.EXCLUDES -> {
                val conflict = rule.targetOptionIds.any { it in selectedOptionIds }
                if (conflict) {
                    violations += ValidationViolation(
                        ruleOrGroupId = rule.id,
                        message = rule.description
                    )
                }
            }
        }
    }

    return violations
}

class ValidateSelectionUseCase @Inject constructor() {
    operator fun invoke(
        selection: ItemSelection,
        product: Product,
        catalog: Catalog
    ): List<ValidationViolation> = validate(selection, product, catalog)
}
