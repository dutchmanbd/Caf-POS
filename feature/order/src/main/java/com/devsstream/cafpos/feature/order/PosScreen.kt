package com.devsstream.cafpos.feature.order

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.devsstream.cafpos.core.common.formatWholeBdt
import com.devsstream.cafpos.feature.catalog.CategoryFilterBar
import com.devsstream.cafpos.feature.catalog.ItemCustomizerDialog
import com.devsstream.cafpos.feature.catalog.ProductCatalogCard
import com.devsstream.cafpos.feature.payment.PaymentDialog
import com.devsstream.cafpos.feature.payment.PriceBreakdownSection
import com.devsstream.cafpos.feature.payment.ReceiptDoneDialog

@Composable
fun PosScreen(
    viewModel: PosViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is PosEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    PosContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent
    )
}

@Composable
fun PosContent(
    state: PosUiState,
    snackbarHostState: SnackbarHostState,
    onEvent: (PosEvent) -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Café POS  •  v${state.catalog?.version ?: "-"}",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Server (Asia/Dhaka): ${state.serverTimeDisplay}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                IconButton(onClick = { onEvent(PosEvent.RefreshCatalog) }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh catalog")
                }
            }

            state.statusBanner?.let { banner ->
                Text(
                    text = banner,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            CategoryFilterBar(
                selectedCategory = state.selectedCategory,
                onSelectCategory = { onEvent(PosEvent.SelectCategory(it)) },
                modifier = Modifier.padding(vertical = 4.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val products = state.catalog?.products.orEmpty().filter {
                    state.selectedCategory == null || it.category == state.selectedCategory
                }

                items(products, key = { it.id }) { product ->
                    ProductCatalogCard(
                        product = product,
                        onClick = { onEvent(PosEvent.OpenProductCustomizer(product)) }
                    )
                }

                if (state.cartLines.isNotEmpty() && state.breakdown != null) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Current Order", style = MaterialTheme.typography.titleMedium)
                            TextButton(onClick = { onEvent(PosEvent.ClearCart) }) {
                                Text("Clear")
                            }
                        }
                    }

                    itemsIndexed(state.breakdown.lines) { index, line ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = buildString {
                                        append(line.productName)
                                        if (line.sizeName != null) append(" (${line.sizeName})")
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                if (line.modifiers.isNotEmpty()) {
                                    Text(
                                        text = line.modifiers.joinToString(", ") {
                                            if (it.quantity > 1) "${it.optionName} x${it.quantity}" else it.optionName
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            IconButton(onClick = { onEvent(PosEvent.UpdateCartLineQuantity(index, -1)) }) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease")
                            }
                            Text("${line.quantity}")
                            IconButton(onClick = { onEvent(PosEvent.UpdateCartLineQuantity(index, +1)) }) {
                                Icon(Icons.Default.Add, contentDescription = "Increase")
                            }
                            IconButton(onClick = { onEvent(PosEvent.RemoveCartLine(index)) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove")
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = state.couponInput,
                            onValueChange = { onEvent(PosEvent.UpdateCouponInput(it)) },
                            label = { Text("Coupon code (e.g. DEVS10)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            PriceBreakdownSection(
                                breakdown = state.breakdown,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { onEvent(PosEvent.OpenCheckout) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Charge ${formatWholeBdt(state.breakdown.payablePoisha)} BDT")
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }

    val customItem = state.customizingItem
    val catalog = state.catalog
    if (customItem != null && catalog != null) {
        ItemCustomizerDialog(
            state = customItem,
            catalog = catalog,
            onDismiss = { onEvent(PosEvent.DismissCustomizer) },
            onSelectSize = { onEvent(PosEvent.SelectSize(it)) },
            onUpdateModifierQuantity = { optId, delta -> onEvent(PosEvent.UpdateModifierQuantity(optId, delta)) },
            onUpdateQuantity = { onEvent(PosEvent.UpdateCustomizingQuantity(it)) },
            onConfirmAdd = { onEvent(PosEvent.AddCustomizedItemToCart) }
        )
    }

    val paymentDialog = state.paymentDialog
    if (paymentDialog != null) {
        PaymentDialog(
            state = paymentDialog,
            onDismiss = { onEvent(PosEvent.DismissCheckout) },
            onSelectMode = { onEvent(PosEvent.SelectPaymentMode(it)) },
            onUpdateCashTendered = { onEvent(PosEvent.UpdateCashTendered(it)) },
            onUpdateSplitCardAmount = { onEvent(PosEvent.UpdateSplitCardAmount(it)) },
            onSubmitCashPayment = { onEvent(PosEvent.SubmitCashPayment) },
            onSubmitCardCharge = { onEvent(PosEvent.SubmitCardCharge) },
            onSubmitSplitCashRemainder = { onEvent(PosEvent.SubmitSplitCashRemainder) }
        )
    }

    val receipt = state.completedReceipt
    if (receipt != null) {
        ReceiptDoneDialog(
            order = receipt,
            onDismiss = { onEvent(PosEvent.DismissReceipt) }
        )
    }
}
