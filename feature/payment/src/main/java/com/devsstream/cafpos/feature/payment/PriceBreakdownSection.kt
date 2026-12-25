package com.devsstream.cafpos.feature.payment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devsstream.cafpos.core.common.formatPoisha
import com.devsstream.cafpos.core.common.formatWholeBdt
import com.devsstream.cafpos.core.model.OrderPriceBreakdown

@Composable
fun PriceBreakdownSection(
    breakdown: OrderPriceBreakdown,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        breakdown.lines.forEach { line ->
            val mods = buildString {
                if (line.sizeName != null) append(line.sizeName)
                if (line.modifiers.isNotEmpty()) {
                    if (isNotEmpty()) append(", ")
                    append(line.modifiers.joinToString(", ") { m ->
                        if (m.quantity > 1) "${m.optionName} x${m.quantity}" else m.optionName
                    })
                }
            }
            val label = if (mods.isNotEmpty()) "${line.productName} ($mods) x${line.quantity}"
            else "${line.productName} x${line.quantity}"
            BreakdownRow(label, "${formatPoisha(line.lineTotalPoisha)} BDT")
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        if (breakdown.p1BakeryDiscountPoisha > 0L) {
            BreakdownRow(
                "P1 Bakery 3-for-2",
                "-${formatPoisha(breakdown.p1BakeryDiscountPoisha)} BDT",
                isDiscount = true
            )
        }
        if (breakdown.p2HappyHourDiscountPoisha > 0L) {
            BreakdownRow(
                "P2 Happy Hour (10%)",
                "-${formatPoisha(breakdown.p2HappyHourDiscountPoisha)} BDT",
                isDiscount = true
            )
        }
        BreakdownRow("Subtotal", "${formatPoisha(breakdown.subtotalPoisha)} BDT")

        if (breakdown.orderDiscountPoisha > 0L) {
            BreakdownRow(
                breakdown.orderDiscountLabel ?: "Order Discount",
                "-${formatPoisha(breakdown.orderDiscountPoisha)} BDT",
                isDiscount = true
            )
        }
        breakdown.couponRejection?.let { rej ->
            Text(
                text = "Coupon ${rej.code}: ${rej.reason}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        BreakdownRow("VAT (5%)", "${formatPoisha(breakdown.vatPoisha)} BDT")

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Payable",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${formatWholeBdt(breakdown.payablePoisha)} BDT",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun BreakdownRow(
    label: String,
    value: String,
    isDiscount: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = if (isDiscount) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
