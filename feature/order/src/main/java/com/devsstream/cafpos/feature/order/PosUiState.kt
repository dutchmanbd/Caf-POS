package com.devsstream.cafpos.feature.order

import com.devsstream.cafpos.core.model.Catalog
import com.devsstream.cafpos.core.model.OrderLineInput
import com.devsstream.cafpos.core.model.OrderPriceBreakdown
import com.devsstream.cafpos.core.model.OrderRecord
import com.devsstream.cafpos.core.model.ProductCategory
import com.devsstream.cafpos.feature.catalog.CustomizingItemState
import com.devsstream.cafpos.feature.payment.PaymentDialogState

data class PosUiState(
    val catalog: Catalog? = null,
    val isLoadingCatalog: Boolean = false,
    val serverTimeDisplay: String = "",
    val selectedCategory: ProductCategory? = null,
    val cartLines: List<OrderLineInput> = emptyList(),
    val couponInput: String = "",
    val breakdown: OrderPriceBreakdown? = null,
    val customizingItem: CustomizingItemState? = null,
    val paymentDialog: PaymentDialogState? = null,
    val completedReceipt: OrderRecord? = null,
    val statusBanner: String? = null
)

sealed interface PosEffect {
    data class ShowMessage(val message: String) : PosEffect
}
