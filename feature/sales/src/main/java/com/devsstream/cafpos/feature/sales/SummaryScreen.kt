package com.devsstream.cafpos.feature.sales

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.devsstream.cafpos.core.common.formatWholeBdt

@Composable
fun SummaryScreen(
    viewModel: SummaryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SummaryContent(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun SummaryContent(
    state: SummaryUiState,
    onEvent: (SummaryEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Daily Sales Summary (Asia/Dhaka)", style = MaterialTheme.typography.titleLarge)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.selectedDate == SummaryViewModel.SEED_BUSINESS_DATE,
                onClick = { onEvent(SummaryEvent.SelectBusinessDate(SummaryViewModel.SEED_BUSINESS_DATE)) },
                label = { Text("20 Nov 2026 (Seed)") }
            )
            if (state.todayServerDate != SummaryViewModel.SEED_BUSINESS_DATE) {
                FilterChip(
                    selected = state.selectedDate == state.todayServerDate,
                    onClick = { onEvent(SummaryEvent.SelectBusinessDate(state.todayServerDate)) },
                    label = { Text("Today (${state.todayServerDate})") }
                )
            }
        }

        val summary = state.summary
        if (summary != null) {
            MetricCard("Total Payable", "${formatWholeBdt(summary.totalPayablePoisha)} BDT")
            MetricCard("Orders", "${summary.orderCount}")
            MetricCard(
                "Top Item (by units)",
                if (summary.topItemName != null) "${summary.topItemName} (${summary.topItemUnits} units)" else "—"
            )
            MetricCard(
                "Cash vs Card",
                "Cash: ${formatWholeBdt(summary.cashTotalPoisha)} BDT  •  Card: ${formatWholeBdt(summary.cardTotalPoisha)} BDT"
            )
            MetricCard("Unsynced Orders", "${summary.unsyncedCount}")
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun MetricCard(label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
