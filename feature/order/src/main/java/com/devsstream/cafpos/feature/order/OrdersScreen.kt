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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.devsstream.cafpos.core.common.formatWholeBdt
import com.devsstream.cafpos.core.model.OrderStatus

@Composable
fun OrdersScreen(
    viewModel: OrdersViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    OrdersContent(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun OrdersContent(
    state: OrdersUiState,
    onEvent: (OrdersEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Orders & Sync Queue", style = MaterialTheme.typography.titleLarge)
            Button(
                onClick = { onEvent(OrdersEvent.SyncNow) },
                enabled = !state.isSyncingNow
            ) {
                Text(if (state.isSyncingNow) "Syncing…" else "Sync Now")
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.orders, key = { it.clientOrderId }) { order ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = order.receiptNo.ifBlank { order.clientOrderId.take(8) },
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = order.status.name,
                                color = when (order.status) {
                                    OrderStatus.SYNCED -> MaterialTheme.colorScheme.primary
                                    OrderStatus.FAILED -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.secondary
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "Date: ${order.businessDate} • Payable: ${formatWholeBdt(order.breakdown.payablePoisha)} BDT • Catalog v${order.catalogVersion}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        order.serverOrderNo?.let { srv ->
                            Text(
                                text = "Server Order: $srv",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (order.syncAttempts > 0) {
                            Text(
                                text = "Sync attempts: ${order.syncAttempts} • ${order.lastError ?: ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        if (order.status == OrderStatus.FAILED) {
                            OutlinedButton(
                                onClick = { onEvent(OrdersEvent.RetryFailedOrder(order.clientOrderId)) }
                            ) {
                                Text("Retry")
                            }
                        }
                    }
                }
            }
        }
    }
}
