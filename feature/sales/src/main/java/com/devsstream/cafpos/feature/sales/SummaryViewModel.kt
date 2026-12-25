package com.devsstream.cafpos.feature.sales

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devsstream.cafpos.domain.orders.ServerClockProvider
import com.devsstream.cafpos.domain.sales.ObserveDailySalesSummaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SummaryViewModel @Inject constructor(
    private val observeDailySalesSummaryUseCase: ObserveDailySalesSummaryUseCase,
    private val serverClockProvider: ServerClockProvider
) : ViewModel() {

    private val selectedDateFlow = MutableStateFlow(SEED_BUSINESS_DATE)

    private val _uiState = MutableStateFlow(SummaryUiState(selectedDate = SEED_BUSINESS_DATE))
    val uiState: StateFlow<SummaryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val today = serverClockProvider.currentBusinessDate().toString()
            _uiState.update { it.copy(todayServerDate = today) }
        }
        viewModelScope.launch {
            selectedDateFlow
                .flatMapLatest { date -> observeDailySalesSummaryUseCase(date) }
                .collect { summary ->
                    _uiState.update { it.copy(summary = summary) }
                }
        }
    }

    fun onEvent(event: SummaryEvent) {
        when (event) {
            is SummaryEvent.SelectBusinessDate -> {
                selectedDateFlow.value = event.dateIso
                _uiState.update { it.copy(selectedDate = event.dateIso) }
            }
        }
    }

    companion object {
        const val SEED_BUSINESS_DATE = "2026-11-20"
    }
}
