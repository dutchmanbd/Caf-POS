package com.devsstream.cafpos.feature.catalog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devsstream.cafpos.core.common.formatWholeBdt
import com.devsstream.cafpos.core.model.Catalog
import com.devsstream.cafpos.core.model.ItemSelection
import com.devsstream.cafpos.core.model.Product
import com.devsstream.cafpos.core.model.ProductCategory
import com.devsstream.cafpos.core.model.ValidationViolation

data class CustomizingItemState(
    val product: Product,
    val selection: ItemSelection,
    val quantity: Int = 1,
    val violations: List<ValidationViolation> = emptyList()
) {
    val canAddToOrder: Boolean get() = violations.isEmpty() && quantity > 0
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryFilterBar(
    selectedCategory: ProductCategory?,
    onSelectCategory: (ProductCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        FilterChip(
            selected = selectedCategory == null,
            onClick = { onSelectCategory(null) },
            label = { Text("All") }
        )
        ProductCategory.entries.forEach { cat ->
            FilterChip(
                selected = selectedCategory == cat,
                onClick = { onSelectCategory(cat) },
                label = { Text(cat.name) }
            )
        }
    }
}

@Composable
fun ProductCatalogCard(
    product: Product,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = product.category.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Text(
                text = "${formatWholeBdt(product.basePricePoisha)} BDT",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun ItemCustomizerDialog(
    state: CustomizingItemState,
    catalog: Catalog,
    onDismiss: () -> Unit,
    onSelectSize: (String) -> Unit,
    onUpdateModifierQuantity: (optionId: String, delta: Int) -> Unit,
    onUpdateQuantity: (delta: Int) -> Unit,
    onConfirmAdd: () -> Unit
) {
    val product = state.product
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Customize ${product.name}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (product.sizes.isNotEmpty()) {
                    Text("Size (required)", fontWeight = FontWeight.SemiBold)
                    product.sizes.forEach { size ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectSize(size.id) }
                        ) {
                            RadioButton(
                                selected = state.selection.sizeId == size.id,
                                onClick = { onSelectSize(size.id) }
                            )
                            Text("${size.name} (+${formatWholeBdt(size.priceDeltaPoisha)} BDT)")
                        }
                    }
                }

                product.modifierGroupIds.forEach { groupId ->
                    val group = catalog.findGroup(groupId) ?: return@forEach
                    HorizontalDivider()
                    Text(group.name, fontWeight = FontWeight.SemiBold)
                    group.options.forEach { option ->
                        val qty = state.selection.modifierQuantities[option.id] ?: 0
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${option.name} (+${formatWholeBdt(option.pricePoisha)})")
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onUpdateModifierQuantity(option.id, -1) },
                                    enabled = qty > 0
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Less")
                                }
                                Text("$qty")
                                IconButton(
                                    onClick = { onUpdateModifierQuantity(option.id, +1) }
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "More")
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Quantity", fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onUpdateQuantity(-1) },
                            enabled = state.quantity > 1
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease quantity")
                        }
                        Text("${state.quantity}")
                        IconButton(onClick = { onUpdateQuantity(+1) }) {
                            Icon(Icons.Default.Add, contentDescription = "Increase quantity")
                        }
                    }
                }

                if (state.violations.isNotEmpty()) {
                    HorizontalDivider()
                    state.violations.forEach { v ->
                        Text(
                            text = "• [${v.ruleOrGroupId}] ${v.message}",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmAdd,
                enabled = state.canAddToOrder
            ) {
                Text("Add to Order")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
