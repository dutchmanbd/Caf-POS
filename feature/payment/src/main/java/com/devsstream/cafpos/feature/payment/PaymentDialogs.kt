package com.devsstream.cafpos.feature.payment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.devsstream.cafpos.core.common.formatPoisha
import com.devsstream.cafpos.core.common.formatWholeBdt
import com.devsstream.cafpos.core.model.OrderRecord
import com.devsstream.cafpos.core.model.PaymentMethod
import com.devsstream.cafpos.core.model.PaymentRecord

enum class PaymentMode {
    CASH,
    CARD,
    SPLIT
}

data class PaymentDialogState(
    val mode: PaymentMode = PaymentMode.CASH,
    val clientOrderId: String,
    val payablePoisha: Long,
    val cashTenderedInput: String = "",
    val splitCardAmountInput: String = "",
    val approvedCardPayment: PaymentRecord? = null,
    val isProcessingCard: Boolean = false,
    val activeCardRef: String? = null,
    val errorMessage: String? = null
) {
    val remainingCashDuePoisha: Long
        get() = (payablePoisha - (approvedCardPayment?.amountPoisha ?: 0L)).coerceAtLeast(0L)
}

@Composable
fun PaymentDialog(
    state: PaymentDialogState,
    onDismiss: () -> Unit,
    onSelectMode: (PaymentMode) -> Unit,
    onUpdateCashTendered: (String) -> Unit,
    onUpdateSplitCardAmount: (String) -> Unit,
    onSubmitCashPayment: () -> Unit,
    onSubmitCardCharge: () -> Unit,
    onSubmitSplitCashRemainder: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Payment — ${formatWholeBdt(state.payablePoisha)} BDT") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PaymentMode.entries.forEach { mode ->
                        FilterChip(
                            selected = state.mode == mode,
                            onClick = { onSelectMode(mode) },
                            enabled = !state.isProcessingCard && state.approvedCardPayment == null,
                            label = { Text(mode.name) }
                        )
                    }
                }

                when (state.mode) {
                    PaymentMode.CASH -> {
                        OutlinedTextField(
                            value = state.cashTenderedInput,
                            onValueChange = onUpdateCashTendered,
                            label = { Text("Cash tendered (BDT)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        val tendered = state.cashTenderedInput.toDoubleOrNull()?.let { Math.round(it * 100.0) }
                        if (tendered != null && tendered >= state.payablePoisha) {
                            Text(
                                text = "Change: ${formatPoisha(tendered - state.payablePoisha)} BDT",
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    PaymentMode.CARD -> {
                        Text("Charge ${formatWholeBdt(state.payablePoisha)} BDT to card terminal.")
                        if (state.isProcessingCard) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.width(24.dp).height(24.dp))
                                Spacer(Modifier.width(12.dp))
                                Text("Waiting for terminal (auto-checks after 15s)…")
                            }
                        }
                    }

                    PaymentMode.SPLIT -> {
                        if (state.approvedCardPayment == null) {
                            Text("Step 1: Charge card first (Decision D4)")
                            OutlinedTextField(
                                value = state.splitCardAmountInput,
                                onValueChange = onUpdateSplitCardAmount,
                                label = { Text("Card amount (BDT)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                enabled = !state.isProcessingCard,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (state.isProcessingCard) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.width(24.dp).height(24.dp))
                                    Spacer(Modifier.width(12.dp))
                                    Text("Processing card…")
                                }
                            }
                        } else {
                            Text(
                                text = "Card approved: ${formatWholeBdt(state.approvedCardPayment.amountPoisha)} BDT (${state.approvedCardPayment.authCode})",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text("Step 2: Collect remaining cash (${formatWholeBdt(state.remainingCashDuePoisha)} BDT)")
                            OutlinedTextField(
                                value = state.cashTenderedInput,
                                onValueChange = onUpdateCashTendered,
                                label = { Text("Cash tendered (BDT)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            val tendered = state.cashTenderedInput.toDoubleOrNull()?.let { Math.round(it * 100.0) }
                            if (tendered != null && tendered >= state.remainingCashDuePoisha) {
                                Text(
                                    text = "Change: ${formatPoisha(tendered - state.remainingCashDuePoisha)} BDT",
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                state.errorMessage?.let { err ->
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            when (state.mode) {
                PaymentMode.CASH -> Button(onClick = onSubmitCashPayment) {
                    Text("Complete Cash Sale")
                }
                PaymentMode.CARD -> Button(
                    onClick = onSubmitCardCharge,
                    enabled = !state.isProcessingCard
                ) {
                    Text("Charge Card")
                }
                PaymentMode.SPLIT -> {
                    if (state.approvedCardPayment == null) {
                        Button(
                            onClick = onSubmitCardCharge,
                            enabled = !state.isProcessingCard
                        ) {
                            Text("Charge Card Part")
                        }
                    } else {
                        Button(onClick = onSubmitSplitCashRemainder) {
                            Text("Complete Split Sale")
                        }
                    }
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !state.isProcessingCard
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ReceiptDoneDialog(
    order: OrderRecord,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Done — ${order.receiptNo}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Saved locally (${order.status.name})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                PriceBreakdownSection(breakdown = order.breakdown)
                HorizontalDivider()
                order.payments.forEach { p ->
                    val detail = when (p.method) {
                        PaymentMethod.CASH -> "Cash: ${formatWholeBdt(p.amountPoisha)} BDT (tendered ${formatWholeBdt(p.tenderedPoisha)}, change ${formatPoisha(p.changePoisha)})"
                        PaymentMethod.CARD -> "Card: ${formatWholeBdt(p.amountPoisha)} BDT (${p.authCode ?: ""})"
                    }
                    Text(detail, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}
