package com.devsstream.cafpos.feature.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devsstream.cafpos.core.common.CafPosTime
import com.devsstream.cafpos.core.common.formatWholeBdt
import com.devsstream.cafpos.core.model.CardPaymentResult
import com.devsstream.cafpos.core.model.ItemSelection
import com.devsstream.cafpos.core.model.OrderLineInput
import com.devsstream.cafpos.core.model.OrderRecord
import com.devsstream.cafpos.core.model.OrderStatus
import com.devsstream.cafpos.core.model.PaymentMethod
import com.devsstream.cafpos.core.model.PaymentRecord
import com.devsstream.cafpos.core.model.PaymentStatus
import com.devsstream.cafpos.core.model.Product
import com.devsstream.cafpos.domain.orders.CatalogRepository
import com.devsstream.cafpos.domain.orders.OrderRepository
import com.devsstream.cafpos.domain.orders.ServerClockProvider
import com.devsstream.cafpos.domain.payment.CardTerminalGateway
import com.devsstream.cafpos.domain.pricing.PriceOrderUseCase
import com.devsstream.cafpos.domain.validation.ValidateSelectionUseCase
import com.devsstream.cafpos.feature.catalog.CustomizingItemState
import com.devsstream.cafpos.feature.payment.PaymentDialogState
import com.devsstream.cafpos.feature.payment.PaymentMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class PosViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository,
    private val orderRepository: OrderRepository,
    private val serverClockProvider: ServerClockProvider,
    private val cardTerminalGateway: CardTerminalGateway,
    private val validateSelectionUseCase: ValidateSelectionUseCase,
    private val priceOrderUseCase: PriceOrderUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PosUiState())
    val uiState: StateFlow<PosUiState> = _uiState.asStateFlow()

    private val _effects = Channel<PosEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private val dhakaZone = CafPosTime.DHAKA_ZONE
    private val timeFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")

    init {
        viewModelScope.launch {
            orderRepository.seedAppendixBIfEmpty()
            loadInitialCatalog()
            recoverPendingCardPaymentIfAny()
        }
    }

    fun onEvent(event: PosEvent) {
        when (event) {
            PosEvent.RefreshCatalog -> refreshCatalog()
            is PosEvent.SelectCategory -> _uiState.update { it.copy(selectedCategory = event.category) }
            is PosEvent.OpenProductCustomizer -> openCustomizer(event.product)
            PosEvent.DismissCustomizer -> _uiState.update { it.copy(customizingItem = null) }
            is PosEvent.SelectSize -> updateCustomizingSelection { it.copy(sizeId = event.sizeId) }
            is PosEvent.UpdateModifierQuantity -> updateModifierQty(event.optionId, event.delta)
            is PosEvent.UpdateCustomizingQuantity -> {
                _uiState.update { state ->
                    val current = state.customizingItem ?: return@update state
                    state.copy(customizingItem = current.copy(quantity = (current.quantity + event.delta).coerceAtLeast(1)))
                }
            }
            PosEvent.AddCustomizedItemToCart -> addCustomizedItem()
            is PosEvent.UpdateCartLineQuantity -> updateCartLineQty(event.index, event.delta)
            is PosEvent.RemoveCartLine -> removeCartLine(event.index)
            is PosEvent.UpdateCouponInput -> {
                _uiState.update { it.copy(couponInput = event.code) }
                recalculateBreakdown()
            }
            PosEvent.ClearCart -> {
                _uiState.update { it.copy(cartLines = emptyList(), couponInput = "", breakdown = null) }
            }
            PosEvent.OpenCheckout -> openCheckout()
            PosEvent.DismissCheckout -> {
                val dlg = _uiState.value.paymentDialog
                if (dlg?.isProcessingCard == true) return
                _uiState.update { it.copy(paymentDialog = null) }
            }
            is PosEvent.SelectPaymentMode -> {
                _uiState.update { state ->
                    val dlg = state.paymentDialog ?: return@update state
                    if (dlg.isProcessingCard || dlg.approvedCardPayment != null) return@update state
                    state.copy(paymentDialog = dlg.copy(mode = event.mode, errorMessage = null))
                }
            }
            is PosEvent.UpdateCashTendered -> {
                _uiState.update { state ->
                    val dlg = state.paymentDialog ?: return@update state
                    state.copy(paymentDialog = dlg.copy(cashTenderedInput = event.value, errorMessage = null))
                }
            }
            is PosEvent.UpdateSplitCardAmount -> {
                _uiState.update { state ->
                    val dlg = state.paymentDialog ?: return@update state
                    state.copy(paymentDialog = dlg.copy(splitCardAmountInput = event.value, errorMessage = null))
                }
            }
            PosEvent.SubmitCashPayment -> submitCashPayment()
            PosEvent.SubmitCardCharge -> submitCardCharge()
            PosEvent.SubmitSplitCashRemainder -> submitSplitCashRemainder()
            PosEvent.DismissReceipt -> _uiState.update { it.copy(completedReceipt = null) }
        }
    }

    private suspend fun loadInitialCatalog() {
        val cached = catalogRepository.getCachedCatalog()
        _uiState.update { it.copy(catalog = cached, isLoadingCatalog = true) }
        updateServerTimeDisplay()
        val result = catalogRepository.refreshCatalog()
        val latest = result.getOrNull() ?: cached
        _uiState.update {
            it.copy(
                catalog = latest,
                isLoadingCatalog = false,
                statusBanner = if (result.isFailure) "Offline — using cached catalog v${latest?.version ?: 1}" else null
            )
        }
        updateServerTimeDisplay()
        recalculateBreakdown()
    }

    private fun refreshCatalog() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCatalog = true) }
            val result = catalogRepository.refreshCatalog()
            val catalog = result.getOrNull() ?: _uiState.value.catalog
            _uiState.update {
                it.copy(
                    catalog = catalog,
                    isLoadingCatalog = false,
                    statusBanner = if (result.isFailure) "Offline — using cached catalog v${catalog?.version ?: 1}" else "Catalog v${catalog?.version ?: 1} synced"
                )
            }
            updateServerTimeDisplay()
            recalculateBreakdown()
        }
    }

    private suspend fun recoverPendingCardPaymentIfAny() {
        val pendingOrder = orderRepository.getPendingPaymentOrder() ?: return
        val pendingCard = pendingOrder.payments.firstOrNull {
            it.method == PaymentMethod.CARD && it.status == PaymentStatus.PENDING && it.cardRef != null
        }
        if (pendingCard != null) {
            val ref = pendingCard.cardRef!!
            when (val status = cardTerminalGateway.queryStatus(ref)) {
                is CardPaymentResult.Approved -> {
                    val approvedCard = pendingCard.copy(
                        status = PaymentStatus.APPROVED,
                        authCode = status.authCode
                    )
                    orderRepository.updateOrderPayment(approvedCard)
                    val updatedPayments = pendingOrder.payments.map {
                        if (it.id == approvedCard.id) approvedCard else it
                    }
                    val totalApproved = updatedPayments
                        .filter { it.status == PaymentStatus.APPROVED }
                        .sumOf { it.amountPoisha }
                    if (totalApproved >= pendingOrder.breakdown.payablePoisha) {
                        val finalized = orderRepository.finalizePaidOrder(
                            pendingOrder.copy(payments = updatedPayments)
                        )
                        _uiState.update { it.copy(completedReceipt = finalized, paymentDialog = null) }
                        _effects.send(PosEffect.ShowMessage("Recovered approved card payment (${finalized.receiptNo})"))
                    } else {
                        _uiState.update {
                            it.copy(
                                paymentDialog = PaymentDialogState(
                                    mode = PaymentMode.SPLIT,
                                    clientOrderId = pendingOrder.clientOrderId,
                                    payablePoisha = pendingOrder.breakdown.payablePoisha,
                                    approvedCardPayment = approvedCard
                                )
                            )
                        }
                        _effects.send(PosEffect.ShowMessage("Card portion approved — collect remaining cash"))
                    }
                }
                is CardPaymentResult.Declined -> {
                    orderRepository.updateOrderPayment(pendingCard.copy(status = PaymentStatus.DECLINED))
                    _effects.send(PosEffect.ShowMessage("Previous card charge was declined (${status.reason})"))
                }
                is CardPaymentResult.Unknown -> {
                    _effects.send(PosEffect.ShowMessage("Pending card ref $ref status unknown — verify before retrying"))
                }
            }
        }
    }

    private fun openCustomizer(product: Product) {
        val catalog = _uiState.value.catalog ?: return
        val selection = ItemSelection(productId = product.id)
        val violations = validateSelectionUseCase(selection, product, catalog)
        _uiState.update {
            it.copy(
                customizingItem = CustomizingItemState(
                    product = product,
                    selection = selection,
                    quantity = 1,
                    violations = violations
                )
            )
        }
    }

    private fun updateCustomizingSelection(transform: (ItemSelection) -> ItemSelection) {
        val catalog = _uiState.value.catalog ?: return
        _uiState.update { state ->
            val current = state.customizingItem ?: return@update state
            val updated = transform(current.selection)
            val violations = validateSelectionUseCase(updated, current.product, catalog)
            state.copy(customizingItem = current.copy(selection = updated, violations = violations))
        }
    }

    private fun updateModifierQty(optionId: String, delta: Int) {
        updateCustomizingSelection { sel ->
            val currentQty = sel.modifierQuantities[optionId] ?: 0
            val nextQty = (currentQty + delta).coerceAtLeast(0)
            val nextMap = sel.modifierQuantities.toMutableMap()
            if (nextQty == 0) nextMap.remove(optionId) else nextMap[optionId] = nextQty
            sel.copy(modifierQuantities = nextMap)
        }
    }

    private fun addCustomizedItem() {
        val custom = _uiState.value.customizingItem ?: return
        if (!custom.canAddToOrder) return
        _uiState.update { state ->
            state.copy(
                cartLines = state.cartLines + OrderLineInput(custom.selection, custom.quantity),
                customizingItem = null
            )
        }
        recalculateBreakdown()
    }

    private fun updateCartLineQty(index: Int, delta: Int) {
        _uiState.update { state ->
            if (index !in state.cartLines.indices) return@update state
            val mutable = state.cartLines.toMutableList()
            val updatedQty = mutable[index].quantity + delta
            if (updatedQty <= 0) mutable.removeAt(index)
            else mutable[index] = mutable[index].copy(quantity = updatedQty)
            state.copy(cartLines = mutable)
        }
        recalculateBreakdown()
    }

    private fun removeCartLine(index: Int) {
        _uiState.update { state ->
            if (index !in state.cartLines.indices) return@update state
            val mutable = state.cartLines.toMutableList().apply { removeAt(index) }
            state.copy(cartLines = mutable)
        }
        recalculateBreakdown()
    }

    private fun recalculateBreakdown() {
        val catalog = _uiState.value.catalog ?: return
        val lines = _uiState.value.cartLines
        if (lines.isEmpty()) {
            _uiState.update { it.copy(breakdown = null) }
            return
        }
        viewModelScope.launch {
            val serverTime = serverClockProvider.now()
            val breakdown = priceOrderUseCase(lines, catalog, _uiState.value.couponInput, serverTime)
            _uiState.update {
                it.copy(
                    breakdown = breakdown,
                    serverTimeDisplay = serverTime.atZone(dhakaZone).format(timeFormatter)
                )
            }
        }
    }

    private suspend fun updateServerTimeDisplay() {
        val now = serverClockProvider.now()
        _uiState.update { it.copy(serverTimeDisplay = now.atZone(dhakaZone).format(timeFormatter)) }
    }

    private fun openCheckout() {
        val breakdown = _uiState.value.breakdown ?: return
        if (breakdown.lines.isEmpty()) return
        _uiState.update {
            it.copy(
                paymentDialog = PaymentDialogState(
                    mode = PaymentMode.CASH,
                    clientOrderId = UUID.randomUUID().toString(),
                    payablePoisha = breakdown.payablePoisha
                )
            )
        }
    }

    private fun submitCashPayment() {
        val dlg = _uiState.value.paymentDialog ?: return
        val breakdown = _uiState.value.breakdown ?: return
        val catalog = _uiState.value.catalog ?: return

        val tenderedBdt = dlg.cashTenderedInput.trim().toDoubleOrNull()
        if (tenderedBdt == null || tenderedBdt <= 0.0) {
            _uiState.update { it.copy(paymentDialog = dlg.copy(errorMessage = "Enter a valid cash amount")) }
            return
        }
        val tenderedPoisha = Math.round(tenderedBdt * 100.0)
        if (tenderedPoisha < breakdown.payablePoisha) {
            _uiState.update {
                it.copy(
                    paymentDialog = dlg.copy(
                        errorMessage = "Tendered amount must cover ${formatWholeBdt(breakdown.payablePoisha)} BDT"
                    )
                )
            }
            return
        }

        val changePoisha = tenderedPoisha - breakdown.payablePoisha
        viewModelScope.launch {
            val serverNow = serverClockProvider.now()
            val businessDate = serverNow.atZone(dhakaZone).toLocalDate().toString()
            val payment = PaymentRecord(
                id = UUID.randomUUID().toString(),
                orderId = dlg.clientOrderId,
                method = PaymentMethod.CASH,
                amountPoisha = breakdown.payablePoisha,
                tenderedPoisha = tenderedPoisha,
                changePoisha = changePoisha,
                status = PaymentStatus.APPROVED
            )
            val order = OrderRecord(
                clientOrderId = dlg.clientOrderId,
                receiptNo = "",
                businessDate = businessDate,
                serverTimestampMs = serverNow.toEpochMilli(),
                catalogVersion = catalog.version,
                couponCode = _uiState.value.couponInput.trim().takeIf { it.isNotEmpty() },
                breakdown = breakdown,
                payments = listOf(payment),
                status = OrderStatus.PENDING_SYNC
            )
            val saved = orderRepository.finalizePaidOrder(order)
            _uiState.update {
                it.copy(
                    cartLines = emptyList(),
                    couponInput = "",
                    breakdown = null,
                    paymentDialog = null,
                    completedReceipt = saved
                )
            }
        }
    }

    private fun submitCardCharge() {
        val dlg = _uiState.value.paymentDialog ?: return
        if (dlg.isProcessingCard) return
        val breakdown = _uiState.value.breakdown ?: return
        val catalog = _uiState.value.catalog ?: return

        val cardAmountPoisha = if (dlg.mode == PaymentMode.SPLIT) {
            val splitBdt = dlg.splitCardAmountInput.trim().toDoubleOrNull()
            if (splitBdt == null || splitBdt <= 0.0) {
                _uiState.update { it.copy(paymentDialog = dlg.copy(errorMessage = "Enter a valid card amount")) }
                return
            }
            val poisha = Math.round(splitBdt * 100.0)
            if (poisha >= breakdown.payablePoisha) {
                _uiState.update {
                    it.copy(paymentDialog = dlg.copy(errorMessage = "Split card amount must be less than total payable"))
                }
                return
            }
            poisha
        } else {
            breakdown.payablePoisha
        }

        val cardRef = UUID.randomUUID().toString()
        val paymentId = UUID.randomUUID().toString()

        viewModelScope.launch {
            val serverNow = serverClockProvider.now()
            val businessDate = serverNow.atZone(dhakaZone).toLocalDate().toString()
            val pendingCardPayment = PaymentRecord(
                id = paymentId,
                orderId = dlg.clientOrderId,
                method = PaymentMethod.CARD,
                amountPoisha = cardAmountPoisha,
                tenderedPoisha = cardAmountPoisha,
                changePoisha = 0L,
                cardRef = cardRef,
                status = PaymentStatus.PENDING
            )
            val pendingOrder = OrderRecord(
                clientOrderId = dlg.clientOrderId,
                receiptNo = "",
                businessDate = businessDate,
                serverTimestampMs = serverNow.toEpochMilli(),
                catalogVersion = catalog.version,
                couponCode = _uiState.value.couponInput.trim().takeIf { it.isNotEmpty() },
                breakdown = breakdown,
                payments = listOf(pendingCardPayment),
                status = OrderStatus.PENDING_PAYMENT
            )

            orderRepository.savePendingPaymentOrder(pendingOrder)

            _uiState.update {
                it.copy(
                    paymentDialog = dlg.copy(
                        isProcessingCard = true,
                        activeCardRef = cardRef,
                        errorMessage = null
                    )
                )
            }

            when (val result = cardTerminalGateway.charge(cardAmountPoisha, cardRef)) {
                is CardPaymentResult.Approved -> {
                    val approvedPayment = pendingCardPayment.copy(
                        authCode = result.authCode,
                        status = PaymentStatus.APPROVED
                    )
                    orderRepository.updateOrderPayment(approvedPayment)
                    if (dlg.mode == PaymentMode.CARD) {
                        val persisted = orderRepository.getPendingPaymentOrder() ?: pendingOrder
                        val finalized = orderRepository.finalizePaidOrder(
                            persisted.copy(payments = listOf(approvedPayment))
                        )
                        _uiState.update {
                            it.copy(
                                cartLines = emptyList(),
                                couponInput = "",
                                breakdown = null,
                                paymentDialog = null,
                                completedReceipt = finalized
                            )
                        }
                    } else {
                        _uiState.update { state ->
                            val cur = state.paymentDialog ?: return@update state
                            state.copy(
                                paymentDialog = cur.copy(
                                    isProcessingCard = false,
                                    approvedCardPayment = approvedPayment,
                                    errorMessage = null
                                )
                            )
                        }
                    }
                }
                is CardPaymentResult.Declined -> {
                    orderRepository.updateOrderPayment(pendingCardPayment.copy(status = PaymentStatus.DECLINED))
                    _uiState.update { state ->
                        val cur = state.paymentDialog ?: return@update state
                        state.copy(
                            paymentDialog = cur.copy(
                                isProcessingCard = false,
                                activeCardRef = null,
                                errorMessage = "Card declined: ${result.reason}. Choose another tender or retry."
                            )
                        )
                    }
                }
                is CardPaymentResult.Unknown -> {
                    _uiState.update { state ->
                        val cur = state.paymentDialog ?: return@update state
                        state.copy(
                            paymentDialog = cur.copy(
                                isProcessingCard = false,
                                errorMessage = "Terminal status UNKNOWN for ref $cardRef. Do not double-charge."
                            )
                        )
                    }
                }
            }
        }
    }

    private fun submitSplitCashRemainder() {
        val dlg = _uiState.value.paymentDialog ?: return
        val approvedCard = dlg.approvedCardPayment ?: return
        val remainingDue = dlg.remainingCashDuePoisha

        val tenderedBdt = dlg.cashTenderedInput.trim().toDoubleOrNull()
        if (tenderedBdt == null || tenderedBdt <= 0.0) {
            _uiState.update { it.copy(paymentDialog = dlg.copy(errorMessage = "Enter a valid cash amount")) }
            return
        }
        val tenderedPoisha = Math.round(tenderedBdt * 100.0)
        if (tenderedPoisha < remainingDue) {
            _uiState.update {
                it.copy(
                    paymentDialog = dlg.copy(
                        errorMessage = "Cash tendered must cover remaining ${formatWholeBdt(remainingDue)} BDT"
                    )
                )
            }
            return
        }

        val changePoisha = tenderedPoisha - remainingDue
        viewModelScope.launch {
            val cashPayment = PaymentRecord(
                id = UUID.randomUUID().toString(),
                orderId = dlg.clientOrderId,
                method = PaymentMethod.CASH,
                amountPoisha = remainingDue,
                tenderedPoisha = tenderedPoisha,
                changePoisha = changePoisha,
                status = PaymentStatus.APPROVED
            )
            val persisted = orderRepository.getPendingPaymentOrder()
            val breakdown = persisted?.breakdown ?: _uiState.value.breakdown ?: return@launch
            val catalogVersion = persisted?.catalogVersion ?: _uiState.value.catalog?.version ?: 1
            val serverNow = serverClockProvider.now()
            val businessDate = persisted?.businessDate ?: serverNow.atZone(dhakaZone).toLocalDate().toString()

            val order = (persisted ?: OrderRecord(
                clientOrderId = dlg.clientOrderId,
                receiptNo = "",
                businessDate = businessDate,
                serverTimestampMs = serverNow.toEpochMilli(),
                catalogVersion = catalogVersion,
                couponCode = _uiState.value.couponInput.trim().takeIf { it.isNotEmpty() },
                breakdown = breakdown,
                payments = emptyList(),
                status = OrderStatus.PENDING_SYNC
            )).copy(payments = listOf(approvedCard, cashPayment))

            val saved = orderRepository.finalizePaidOrder(order)
            _uiState.update {
                it.copy(
                    cartLines = emptyList(),
                    couponInput = "",
                    breakdown = null,
                    paymentDialog = null,
                    completedReceipt = saved
                )
            }
        }
    }
}
