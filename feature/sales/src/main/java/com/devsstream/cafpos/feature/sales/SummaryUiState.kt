package com.devsstream.cafpos.feature.sales

import com.devsstream.cafpos.core.model.DailySalesSummary

data class SummaryUiState(
    val selectedDate: String = "2026-11-20",
    val todayServerDate: String = "2026-11-20",
    val summary: DailySalesSummary? = null
)

sealed interface SummaryEvent {
    data class SelectBusinessDate(val dateIso: String) : SummaryEvent
}
