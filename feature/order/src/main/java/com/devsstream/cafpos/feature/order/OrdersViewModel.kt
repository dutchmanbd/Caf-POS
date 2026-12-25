package com.devsstream.cafpos.feature.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devsstream.cafpos.domain.orders.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrdersViewModel @Inject constructor(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrdersUiState())
    val uiState: StateFlow<OrdersUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            orderRepository.observeAllOrders().collect { orders ->
                _uiState.update { it.copy(orders = orders) }
            }
        }
    }

    fun onEvent(event: OrdersEvent) {
        when (event) {
            OrdersEvent.SyncNow -> {
                viewModelScope.launch {
                    _uiState.update { it.copy(isSyncingNow = true) }
                    orderRepository.syncPendingOrders()
                    _uiState.update { it.copy(isSyncingNow = false) }
                }
            }
            is OrdersEvent.RetryFailedOrder -> {
                viewModelScope.launch {
                    orderRepository.retryFailedOrder(event.clientOrderId)
                }
            }
        }
    }
}
