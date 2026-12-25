package com.devsstream.cafpos.presentation.feature.pos

import androidx.lifecycle.viewModelScope
import com.devsstream.cafpos.core.model.OrderStatus
import com.devsstream.cafpos.core.network.FakePosApiService
import com.devsstream.cafpos.data.repository.CardTerminalGatewayImpl
import com.devsstream.cafpos.data.repository.CatalogRepositoryImpl
import com.devsstream.cafpos.data.repository.OrderRepositoryImpl
import com.devsstream.cafpos.data.repository.ServerClockProviderImpl
import com.devsstream.cafpos.domain.pricing.PriceOrderUseCase
import com.devsstream.cafpos.domain.sales.ComputeDailySalesSummaryUseCase
import com.devsstream.cafpos.domain.validation.ValidateSelectionUseCase
import com.devsstream.cafpos.fake.InMemoryCafPosDao
import com.devsstream.cafpos.fake.NoOpSyncScheduler
import com.devsstream.cafpos.feature.order.PosEvent
import com.devsstream.cafpos.feature.order.PosViewModel
import com.devsstream.cafpos.feature.payment.PaymentMode
import com.devsstream.cafpos.util.MainDispatcherRule
import com.devsstream.terminal.LegacyCardTerminal
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

/**
 * Section 8 Acceptance Test: TC-17 (Rotate & kill process while waiting for the card).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PosViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `TC-17 Rotate and kill process while waiting for card - order survives and card never charged twice`() = runBlocking {
        val dao = InMemoryCafPosDao()
        val api = FakePosApiService().apply { setLatencyRange(0, 0); setFailureRates(0.0, 0.0) }
        val clock = ServerClockProviderImpl(dao, { 1_000L })
        val catalogRepo = CatalogRepositoryImpl(api, dao, clock)
        val priceUseCase = PriceOrderUseCase()
        val validateUseCase = ValidateSelectionUseCase()
        val summaryUseCase = ComputeDailySalesSummaryUseCase()
        val orderRepo = OrderRepositoryImpl(dao, api, clock, priceUseCase, summaryUseCase, NoOpSyncScheduler())
        val terminal = LegacyCardTerminal()
        val gateway = CardTerminalGatewayImpl(terminal)

        val vm1 = PosViewModel(
            catalogRepository = catalogRepo,
            orderRepository = orderRepo,
            serverClockProvider = clock,
            cardTerminalGateway = gateway,
            validateSelectionUseCase = validateUseCase,
            priceOrderUseCase = priceUseCase
        )
        delay(100L)

        val croissant = vm1.uiState.value.catalog!!.findProduct("croissant")!!
        vm1.onEvent(PosEvent.OpenProductCustomizer(croissant))
        vm1.onEvent(PosEvent.AddCustomizedItemToCart)
        vm1.onEvent(PosEvent.OpenCheckout)
        vm1.onEvent(PosEvent.SelectPaymentMode(PaymentMode.CARD))
        vm1.onEvent(PosEvent.SubmitCardCharge)

        delay(200L)
        val pendingBeforeDeath = orderRepo.getPendingPaymentOrder()
        assertNotNull("Pending payment order must be persisted before process death", pendingBeforeDeath)
        val cardRef = pendingBeforeDeath!!.payments.single().cardRef!!
        assertEquals(1, terminal.attempts(cardRef))

        vm1.viewModelScope.cancel()
        delay(2_200L)

        val vm2 = PosViewModel(
            catalogRepository = catalogRepo,
            orderRepository = orderRepo,
            serverClockProvider = clock,
            cardTerminalGateway = gateway,
            validateSelectionUseCase = validateUseCase,
            priceOrderUseCase = priceUseCase
        )
        delay(200L)

        assertEquals(1, terminal.attempts(cardRef))
        assertNotNull("Completed receipt should be shown on recovery", vm2.uiState.value.completedReceipt)
        val persistedOrder = orderRepo.observeAllOrders().first().first {
            it.clientOrderId == pendingBeforeDeath.clientOrderId
        }
        assertEquals(OrderStatus.PENDING_SYNC, persistedOrder.status)
    }
}
