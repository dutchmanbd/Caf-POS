package com.devsstream.cafpos.core.database

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "orders",
    indices = [
        Index(value = ["receiptNo"], unique = true),
        Index(value = ["businessDate"]),
        Index(value = ["status"])
    ]
)
data class OrderEntity(
    @PrimaryKey
    val clientOrderId: String,
    val receiptNo: String,
    val serverOrderNo: String?,
    val businessDate: String,
    val serverTimestampMs: Long,
    val catalogVersion: Int,
    val couponCode: String?,
    val rawLinesTotalPoisha: Long,
    val p1BakeryDiscountPoisha: Long,
    val p2HappyHourDiscountPoisha: Long,
    val subtotalPoisha: Long,
    val orderDiscountType: String,
    val orderDiscountLabel: String?,
    val orderDiscountPoisha: Long,
    val discountedSubtotalPoisha: Long,
    val vatPoisha: Long,
    val exactTotalPoisha: Long,
    val payablePoisha: Long,
    val status: String,
    val syncAttempts: Int,
    val lastError: String?,
    val createdAtSeq: Long
)

@Entity(
    tableName = "order_lines",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["clientOrderId"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["orderId"])]
)
data class OrderLineEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val orderId: String,
    val productId: String,
    val productName: String,
    val category: String,
    val sizeId: String?,
    val sizeName: String?,
    val modifiersJson: String,
    val unitPricePoisha: Long,
    val quantity: Int,
    val lineTotalPoisha: Long
)

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["clientOrderId"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["orderId"]),
        Index(value = ["cardRef"], unique = true)
    ]
)
data class PaymentEntity(
    @PrimaryKey
    val id: String,
    val orderId: String,
    val method: String,
    val amountPoisha: Long,
    val tenderedPoisha: Long,
    val changePoisha: Long,
    val cardRef: String?,
    val authCode: String?,
    val status: String
)

@Entity(tableName = "receipt_sequences")
data class ReceiptSequenceEntity(
    @PrimaryKey
    val businessDate: String,
    val lastSeq: Int
)

@Entity(tableName = "server_clock_anchor")
data class ServerClockAnchorEntity(
    @PrimaryKey
    val id: Int = 1,
    val serverEpochMs: Long,
    val elapsedRealtimeMs: Long
)

@Entity(tableName = "cached_catalog")
data class CachedCatalogEntity(
    @PrimaryKey
    val id: Int = 1,
    val version: Int,
    val catalogJson: String
)

data class OrderWithDetails(
    @Embedded val order: OrderEntity,
    @Relation(parentColumn = "clientOrderId", entityColumn = "orderId")
    val lines: List<OrderLineEntity>,
    @Relation(parentColumn = "clientOrderId", entityColumn = "orderId")
    val payments: List<PaymentEntity>
)
