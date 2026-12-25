package com.devsstream.cafpos.feature.order

import com.devsstream.cafpos.core.model.Product
import com.devsstream.cafpos.core.model.ProductCategory
import com.devsstream.cafpos.feature.payment.PaymentMode

sealed interface PosEvent {
    data object RefreshCatalog : PosEvent
    data class SelectCategory(val category: ProductCategory?) : PosEvent
    data class OpenProductCustomizer(val product: Product) : PosEvent
    data object DismissCustomizer : PosEvent
    data class SelectSize(val sizeId: String) : PosEvent
    data class UpdateModifierQuantity(val optionId: String, val delta: Int) : PosEvent
    data class UpdateCustomizingQuantity(val delta: Int) : PosEvent
    data object AddCustomizedItemToCart : PosEvent
    data class UpdateCartLineQuantity(val index: Int, val delta: Int) : PosEvent
    data class RemoveCartLine(val index: Int) : PosEvent
    data class UpdateCouponInput(val code: String) : PosEvent
    data object ClearCart : PosEvent

    data object OpenCheckout : PosEvent
    data object DismissCheckout : PosEvent
    data class SelectPaymentMode(val mode: PaymentMode) : PosEvent
    data class UpdateCashTendered(val value: String) : PosEvent
    data class UpdateSplitCardAmount(val value: String) : PosEvent
    data object SubmitCashPayment : PosEvent
    data object SubmitCardCharge : PosEvent
    data object SubmitSplitCashRemainder : PosEvent
    data object DismissReceipt : PosEvent
}
