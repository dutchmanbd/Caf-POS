package com.devsstream.cafpos.core.database

import androidx.collection.ArrayMap
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.appendPlaceholders
import androidx.room.util.getColumnIndex
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performInTransactionSuspending
import androidx.room.util.performSuspending
import androidx.room.util.recursiveFetchArrayMap
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.Pair
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlin.text.StringBuilder
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class CafPosDao_Impl(
  __db: RoomDatabase,
) : CafPosDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfOrderEntity: EntityInsertAdapter<OrderEntity>

  private val __insertAdapterOfOrderLineEntity: EntityInsertAdapter<OrderLineEntity>

  private val __insertAdapterOfPaymentEntity: EntityInsertAdapter<PaymentEntity>

  private val __insertAdapterOfReceiptSequenceEntity: EntityInsertAdapter<ReceiptSequenceEntity>

  private val __insertAdapterOfServerClockAnchorEntity: EntityInsertAdapter<ServerClockAnchorEntity>

  private val __insertAdapterOfCachedCatalogEntity: EntityInsertAdapter<CachedCatalogEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfOrderEntity = object : EntityInsertAdapter<OrderEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `orders` (`clientOrderId`,`receiptNo`,`serverOrderNo`,`businessDate`,`serverTimestampMs`,`catalogVersion`,`couponCode`,`rawLinesTotalPoisha`,`p1BakeryDiscountPoisha`,`p2HappyHourDiscountPoisha`,`subtotalPoisha`,`orderDiscountType`,`orderDiscountLabel`,`orderDiscountPoisha`,`discountedSubtotalPoisha`,`vatPoisha`,`exactTotalPoisha`,`payablePoisha`,`status`,`syncAttempts`,`lastError`,`createdAtSeq`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: OrderEntity) {
        statement.bindText(1, entity.clientOrderId)
        statement.bindText(2, entity.receiptNo)
        val _tmpServerOrderNo: String? = entity.serverOrderNo
        if (_tmpServerOrderNo == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpServerOrderNo)
        }
        statement.bindText(4, entity.businessDate)
        statement.bindLong(5, entity.serverTimestampMs)
        statement.bindLong(6, entity.catalogVersion.toLong())
        val _tmpCouponCode: String? = entity.couponCode
        if (_tmpCouponCode == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmpCouponCode)
        }
        statement.bindLong(8, entity.rawLinesTotalPoisha)
        statement.bindLong(9, entity.p1BakeryDiscountPoisha)
        statement.bindLong(10, entity.p2HappyHourDiscountPoisha)
        statement.bindLong(11, entity.subtotalPoisha)
        statement.bindText(12, entity.orderDiscountType)
        val _tmpOrderDiscountLabel: String? = entity.orderDiscountLabel
        if (_tmpOrderDiscountLabel == null) {
          statement.bindNull(13)
        } else {
          statement.bindText(13, _tmpOrderDiscountLabel)
        }
        statement.bindLong(14, entity.orderDiscountPoisha)
        statement.bindLong(15, entity.discountedSubtotalPoisha)
        statement.bindLong(16, entity.vatPoisha)
        statement.bindLong(17, entity.exactTotalPoisha)
        statement.bindLong(18, entity.payablePoisha)
        statement.bindText(19, entity.status)
        statement.bindLong(20, entity.syncAttempts.toLong())
        val _tmpLastError: String? = entity.lastError
        if (_tmpLastError == null) {
          statement.bindNull(21)
        } else {
          statement.bindText(21, _tmpLastError)
        }
        statement.bindLong(22, entity.createdAtSeq)
      }
    }
    this.__insertAdapterOfOrderLineEntity = object : EntityInsertAdapter<OrderLineEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `order_lines` (`id`,`orderId`,`productId`,`productName`,`category`,`sizeId`,`sizeName`,`modifiersJson`,`unitPricePoisha`,`quantity`,`lineTotalPoisha`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: OrderLineEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.orderId)
        statement.bindText(3, entity.productId)
        statement.bindText(4, entity.productName)
        statement.bindText(5, entity.category)
        val _tmpSizeId: String? = entity.sizeId
        if (_tmpSizeId == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmpSizeId)
        }
        val _tmpSizeName: String? = entity.sizeName
        if (_tmpSizeName == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmpSizeName)
        }
        statement.bindText(8, entity.modifiersJson)
        statement.bindLong(9, entity.unitPricePoisha)
        statement.bindLong(10, entity.quantity.toLong())
        statement.bindLong(11, entity.lineTotalPoisha)
      }
    }
    this.__insertAdapterOfPaymentEntity = object : EntityInsertAdapter<PaymentEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `payments` (`id`,`orderId`,`method`,`amountPoisha`,`tenderedPoisha`,`changePoisha`,`cardRef`,`authCode`,`status`) VALUES (?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PaymentEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.orderId)
        statement.bindText(3, entity.method)
        statement.bindLong(4, entity.amountPoisha)
        statement.bindLong(5, entity.tenderedPoisha)
        statement.bindLong(6, entity.changePoisha)
        val _tmpCardRef: String? = entity.cardRef
        if (_tmpCardRef == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmpCardRef)
        }
        val _tmpAuthCode: String? = entity.authCode
        if (_tmpAuthCode == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmpAuthCode)
        }
        statement.bindText(9, entity.status)
      }
    }
    this.__insertAdapterOfReceiptSequenceEntity = object :
        EntityInsertAdapter<ReceiptSequenceEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `receipt_sequences` (`businessDate`,`lastSeq`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ReceiptSequenceEntity) {
        statement.bindText(1, entity.businessDate)
        statement.bindLong(2, entity.lastSeq.toLong())
      }
    }
    this.__insertAdapterOfServerClockAnchorEntity = object :
        EntityInsertAdapter<ServerClockAnchorEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `server_clock_anchor` (`id`,`serverEpochMs`,`elapsedRealtimeMs`) VALUES (?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ServerClockAnchorEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindLong(2, entity.serverEpochMs)
        statement.bindLong(3, entity.elapsedRealtimeMs)
      }
    }
    this.__insertAdapterOfCachedCatalogEntity = object : EntityInsertAdapter<CachedCatalogEntity>()
        {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `cached_catalog` (`id`,`version`,`catalogJson`) VALUES (?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CachedCatalogEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindLong(2, entity.version.toLong())
        statement.bindText(3, entity.catalogJson)
      }
    }
  }

  public override suspend fun upsertOrder(order: OrderEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __insertAdapterOfOrderEntity.insert(_connection, order)
  }

  public override suspend fun insertLines(lines: List<OrderLineEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfOrderLineEntity.insert(_connection, lines)
  }

  public override suspend fun upsertPayments(payments: List<PaymentEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfPaymentEntity.insert(_connection, payments)
  }

  public override suspend fun upsertPayment(payment: PaymentEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfPaymentEntity.insert(_connection, payment)
  }

  public override suspend fun upsertReceiptSequence(seq: ReceiptSequenceEntity): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfReceiptSequenceEntity.insert(_connection, seq)
  }

  public override suspend fun upsertClockAnchor(anchor: ServerClockAnchorEntity): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfServerClockAnchorEntity.insert(_connection, anchor)
  }

  public override suspend fun upsertCachedCatalog(catalog: CachedCatalogEntity): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfCachedCatalogEntity.insert(_connection, catalog)
  }

  public override suspend fun nextReceiptNumberAndSeq(businessDate: String): Pair<String, Long> =
      performInTransactionSuspending(__db) {
    super@CafPosDao_Impl.nextReceiptNumberAndSeq(businessDate)
  }

  public override suspend fun saveOrderAtomically(
    order: OrderEntity,
    lines: List<OrderLineEntity>,
    payments: List<PaymentEntity>,
  ): Unit = performInTransactionSuspending(__db) {
    super@CafPosDao_Impl.saveOrderAtomically(order, lines, payments)
  }

  public override suspend fun getReceiptSequence(businessDate: String): ReceiptSequenceEntity? {
    val _sql: String = "SELECT * FROM receipt_sequences WHERE businessDate = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, businessDate)
        val _columnIndexOfBusinessDate: Int = getColumnIndexOrThrow(_stmt, "businessDate")
        val _columnIndexOfLastSeq: Int = getColumnIndexOrThrow(_stmt, "lastSeq")
        val _result: ReceiptSequenceEntity?
        if (_stmt.step()) {
          val _tmpBusinessDate: String
          _tmpBusinessDate = _stmt.getText(_columnIndexOfBusinessDate)
          val _tmpLastSeq: Int
          _tmpLastSeq = _stmt.getLong(_columnIndexOfLastSeq).toInt()
          _result = ReceiptSequenceEntity(_tmpBusinessDate,_tmpLastSeq)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getMaxCreatedAtSeq(): Long {
    val _sql: String = "SELECT COALESCE(MAX(createdAtSeq), 0) FROM orders"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Long
        if (_stmt.step()) {
          val _tmp: Long
          _tmp = _stmt.getLong(0)
          _result = _tmp
        } else {
          _result = 0L
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllOrdersWithDetails(): Flow<List<OrderWithDetails>> {
    val _sql: String = "SELECT * FROM orders ORDER BY createdAtSeq DESC"
    return createFlow(__db, true, arrayOf("order_lines", "payments", "orders")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfClientOrderId: Int = getColumnIndexOrThrow(_stmt, "clientOrderId")
        val _columnIndexOfReceiptNo: Int = getColumnIndexOrThrow(_stmt, "receiptNo")
        val _columnIndexOfServerOrderNo: Int = getColumnIndexOrThrow(_stmt, "serverOrderNo")
        val _columnIndexOfBusinessDate: Int = getColumnIndexOrThrow(_stmt, "businessDate")
        val _columnIndexOfServerTimestampMs: Int = getColumnIndexOrThrow(_stmt, "serverTimestampMs")
        val _columnIndexOfCatalogVersion: Int = getColumnIndexOrThrow(_stmt, "catalogVersion")
        val _columnIndexOfCouponCode: Int = getColumnIndexOrThrow(_stmt, "couponCode")
        val _columnIndexOfRawLinesTotalPoisha: Int = getColumnIndexOrThrow(_stmt,
            "rawLinesTotalPoisha")
        val _columnIndexOfP1BakeryDiscountPoisha: Int = getColumnIndexOrThrow(_stmt,
            "p1BakeryDiscountPoisha")
        val _columnIndexOfP2HappyHourDiscountPoisha: Int = getColumnIndexOrThrow(_stmt,
            "p2HappyHourDiscountPoisha")
        val _columnIndexOfSubtotalPoisha: Int = getColumnIndexOrThrow(_stmt, "subtotalPoisha")
        val _columnIndexOfOrderDiscountType: Int = getColumnIndexOrThrow(_stmt, "orderDiscountType")
        val _columnIndexOfOrderDiscountLabel: Int = getColumnIndexOrThrow(_stmt,
            "orderDiscountLabel")
        val _columnIndexOfOrderDiscountPoisha: Int = getColumnIndexOrThrow(_stmt,
            "orderDiscountPoisha")
        val _columnIndexOfDiscountedSubtotalPoisha: Int = getColumnIndexOrThrow(_stmt,
            "discountedSubtotalPoisha")
        val _columnIndexOfVatPoisha: Int = getColumnIndexOrThrow(_stmt, "vatPoisha")
        val _columnIndexOfExactTotalPoisha: Int = getColumnIndexOrThrow(_stmt, "exactTotalPoisha")
        val _columnIndexOfPayablePoisha: Int = getColumnIndexOrThrow(_stmt, "payablePoisha")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfSyncAttempts: Int = getColumnIndexOrThrow(_stmt, "syncAttempts")
        val _columnIndexOfLastError: Int = getColumnIndexOrThrow(_stmt, "lastError")
        val _columnIndexOfCreatedAtSeq: Int = getColumnIndexOrThrow(_stmt, "createdAtSeq")
        val _collectionLines: ArrayMap<String, MutableList<OrderLineEntity>> =
            ArrayMap<String, MutableList<OrderLineEntity>>()
        val _collectionPayments: ArrayMap<String, MutableList<PaymentEntity>> =
            ArrayMap<String, MutableList<PaymentEntity>>()
        while (_stmt.step()) {
          val _tmpKey: String
          _tmpKey = _stmt.getText(_columnIndexOfClientOrderId)
          if (!_collectionLines.containsKey(_tmpKey)) {
            _collectionLines.put(_tmpKey, mutableListOf())
          }
          val _tmpKey_1: String
          _tmpKey_1 = _stmt.getText(_columnIndexOfClientOrderId)
          if (!_collectionPayments.containsKey(_tmpKey_1)) {
            _collectionPayments.put(_tmpKey_1, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshiporderLinesAscomDevsstreamCafposCoreDatabaseOrderLineEntity(_connection,
            _collectionLines)
        __fetchRelationshippaymentsAscomDevsstreamCafposCoreDatabasePaymentEntity(_connection,
            _collectionPayments)
        val _result: MutableList<OrderWithDetails> = mutableListOf()
        while (_stmt.step()) {
          val _item: OrderWithDetails
          val _tmpOrder: OrderEntity
          val _tmpClientOrderId: String
          _tmpClientOrderId = _stmt.getText(_columnIndexOfClientOrderId)
          val _tmpReceiptNo: String
          _tmpReceiptNo = _stmt.getText(_columnIndexOfReceiptNo)
          val _tmpServerOrderNo: String?
          if (_stmt.isNull(_columnIndexOfServerOrderNo)) {
            _tmpServerOrderNo = null
          } else {
            _tmpServerOrderNo = _stmt.getText(_columnIndexOfServerOrderNo)
          }
          val _tmpBusinessDate: String
          _tmpBusinessDate = _stmt.getText(_columnIndexOfBusinessDate)
          val _tmpServerTimestampMs: Long
          _tmpServerTimestampMs = _stmt.getLong(_columnIndexOfServerTimestampMs)
          val _tmpCatalogVersion: Int
          _tmpCatalogVersion = _stmt.getLong(_columnIndexOfCatalogVersion).toInt()
          val _tmpCouponCode: String?
          if (_stmt.isNull(_columnIndexOfCouponCode)) {
            _tmpCouponCode = null
          } else {
            _tmpCouponCode = _stmt.getText(_columnIndexOfCouponCode)
          }
          val _tmpRawLinesTotalPoisha: Long
          _tmpRawLinesTotalPoisha = _stmt.getLong(_columnIndexOfRawLinesTotalPoisha)
          val _tmpP1BakeryDiscountPoisha: Long
          _tmpP1BakeryDiscountPoisha = _stmt.getLong(_columnIndexOfP1BakeryDiscountPoisha)
          val _tmpP2HappyHourDiscountPoisha: Long
          _tmpP2HappyHourDiscountPoisha = _stmt.getLong(_columnIndexOfP2HappyHourDiscountPoisha)
          val _tmpSubtotalPoisha: Long
          _tmpSubtotalPoisha = _stmt.getLong(_columnIndexOfSubtotalPoisha)
          val _tmpOrderDiscountType: String
          _tmpOrderDiscountType = _stmt.getText(_columnIndexOfOrderDiscountType)
          val _tmpOrderDiscountLabel: String?
          if (_stmt.isNull(_columnIndexOfOrderDiscountLabel)) {
            _tmpOrderDiscountLabel = null
          } else {
            _tmpOrderDiscountLabel = _stmt.getText(_columnIndexOfOrderDiscountLabel)
          }
          val _tmpOrderDiscountPoisha: Long
          _tmpOrderDiscountPoisha = _stmt.getLong(_columnIndexOfOrderDiscountPoisha)
          val _tmpDiscountedSubtotalPoisha: Long
          _tmpDiscountedSubtotalPoisha = _stmt.getLong(_columnIndexOfDiscountedSubtotalPoisha)
          val _tmpVatPoisha: Long
          _tmpVatPoisha = _stmt.getLong(_columnIndexOfVatPoisha)
          val _tmpExactTotalPoisha: Long
          _tmpExactTotalPoisha = _stmt.getLong(_columnIndexOfExactTotalPoisha)
          val _tmpPayablePoisha: Long
          _tmpPayablePoisha = _stmt.getLong(_columnIndexOfPayablePoisha)
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          val _tmpSyncAttempts: Int
          _tmpSyncAttempts = _stmt.getLong(_columnIndexOfSyncAttempts).toInt()
          val _tmpLastError: String?
          if (_stmt.isNull(_columnIndexOfLastError)) {
            _tmpLastError = null
          } else {
            _tmpLastError = _stmt.getText(_columnIndexOfLastError)
          }
          val _tmpCreatedAtSeq: Long
          _tmpCreatedAtSeq = _stmt.getLong(_columnIndexOfCreatedAtSeq)
          _tmpOrder =
              OrderEntity(_tmpClientOrderId,_tmpReceiptNo,_tmpServerOrderNo,_tmpBusinessDate,_tmpServerTimestampMs,_tmpCatalogVersion,_tmpCouponCode,_tmpRawLinesTotalPoisha,_tmpP1BakeryDiscountPoisha,_tmpP2HappyHourDiscountPoisha,_tmpSubtotalPoisha,_tmpOrderDiscountType,_tmpOrderDiscountLabel,_tmpOrderDiscountPoisha,_tmpDiscountedSubtotalPoisha,_tmpVatPoisha,_tmpExactTotalPoisha,_tmpPayablePoisha,_tmpStatus,_tmpSyncAttempts,_tmpLastError,_tmpCreatedAtSeq)
          val _tmpLinesCollection: MutableList<OrderLineEntity>
          val _tmpKey_2: String
          _tmpKey_2 = _stmt.getText(_columnIndexOfClientOrderId)
          _tmpLinesCollection = _collectionLines.getValue(_tmpKey_2)
          val _tmpPaymentsCollection: MutableList<PaymentEntity>
          val _tmpKey_3: String
          _tmpKey_3 = _stmt.getText(_columnIndexOfClientOrderId)
          _tmpPaymentsCollection = _collectionPayments.getValue(_tmpKey_3)
          _item = OrderWithDetails(_tmpOrder,_tmpLinesCollection,_tmpPaymentsCollection)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeOrdersForDate(businessDate: String): Flow<List<OrderWithDetails>> {
    val _sql: String = "SELECT * FROM orders WHERE businessDate = ? ORDER BY createdAtSeq ASC"
    return createFlow(__db, true, arrayOf("order_lines", "payments", "orders")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, businessDate)
        val _columnIndexOfClientOrderId: Int = getColumnIndexOrThrow(_stmt, "clientOrderId")
        val _columnIndexOfReceiptNo: Int = getColumnIndexOrThrow(_stmt, "receiptNo")
        val _columnIndexOfServerOrderNo: Int = getColumnIndexOrThrow(_stmt, "serverOrderNo")
        val _columnIndexOfBusinessDate: Int = getColumnIndexOrThrow(_stmt, "businessDate")
        val _columnIndexOfServerTimestampMs: Int = getColumnIndexOrThrow(_stmt, "serverTimestampMs")
        val _columnIndexOfCatalogVersion: Int = getColumnIndexOrThrow(_stmt, "catalogVersion")
        val _columnIndexOfCouponCode: Int = getColumnIndexOrThrow(_stmt, "couponCode")
        val _columnIndexOfRawLinesTotalPoisha: Int = getColumnIndexOrThrow(_stmt,
            "rawLinesTotalPoisha")
        val _columnIndexOfP1BakeryDiscountPoisha: Int = getColumnIndexOrThrow(_stmt,
            "p1BakeryDiscountPoisha")
        val _columnIndexOfP2HappyHourDiscountPoisha: Int = getColumnIndexOrThrow(_stmt,
            "p2HappyHourDiscountPoisha")
        val _columnIndexOfSubtotalPoisha: Int = getColumnIndexOrThrow(_stmt, "subtotalPoisha")
        val _columnIndexOfOrderDiscountType: Int = getColumnIndexOrThrow(_stmt, "orderDiscountType")
        val _columnIndexOfOrderDiscountLabel: Int = getColumnIndexOrThrow(_stmt,
            "orderDiscountLabel")
        val _columnIndexOfOrderDiscountPoisha: Int = getColumnIndexOrThrow(_stmt,
            "orderDiscountPoisha")
        val _columnIndexOfDiscountedSubtotalPoisha: Int = getColumnIndexOrThrow(_stmt,
            "discountedSubtotalPoisha")
        val _columnIndexOfVatPoisha: Int = getColumnIndexOrThrow(_stmt, "vatPoisha")
        val _columnIndexOfExactTotalPoisha: Int = getColumnIndexOrThrow(_stmt, "exactTotalPoisha")
        val _columnIndexOfPayablePoisha: Int = getColumnIndexOrThrow(_stmt, "payablePoisha")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfSyncAttempts: Int = getColumnIndexOrThrow(_stmt, "syncAttempts")
        val _columnIndexOfLastError: Int = getColumnIndexOrThrow(_stmt, "lastError")
        val _columnIndexOfCreatedAtSeq: Int = getColumnIndexOrThrow(_stmt, "createdAtSeq")
        val _collectionLines: ArrayMap<String, MutableList<OrderLineEntity>> =
            ArrayMap<String, MutableList<OrderLineEntity>>()
        val _collectionPayments: ArrayMap<String, MutableList<PaymentEntity>> =
            ArrayMap<String, MutableList<PaymentEntity>>()
        while (_stmt.step()) {
          val _tmpKey: String
          _tmpKey = _stmt.getText(_columnIndexOfClientOrderId)
          if (!_collectionLines.containsKey(_tmpKey)) {
            _collectionLines.put(_tmpKey, mutableListOf())
          }
          val _tmpKey_1: String
          _tmpKey_1 = _stmt.getText(_columnIndexOfClientOrderId)
          if (!_collectionPayments.containsKey(_tmpKey_1)) {
            _collectionPayments.put(_tmpKey_1, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshiporderLinesAscomDevsstreamCafposCoreDatabaseOrderLineEntity(_connection,
            _collectionLines)
        __fetchRelationshippaymentsAscomDevsstreamCafposCoreDatabasePaymentEntity(_connection,
            _collectionPayments)
        val _result: MutableList<OrderWithDetails> = mutableListOf()
        while (_stmt.step()) {
          val _item: OrderWithDetails
          val _tmpOrder: OrderEntity
          val _tmpClientOrderId: String
          _tmpClientOrderId = _stmt.getText(_columnIndexOfClientOrderId)
          val _tmpReceiptNo: String
          _tmpReceiptNo = _stmt.getText(_columnIndexOfReceiptNo)
          val _tmpServerOrderNo: String?
          if (_stmt.isNull(_columnIndexOfServerOrderNo)) {
            _tmpServerOrderNo = null
          } else {
            _tmpServerOrderNo = _stmt.getText(_columnIndexOfServerOrderNo)
          }
          val _tmpBusinessDate: String
          _tmpBusinessDate = _stmt.getText(_columnIndexOfBusinessDate)
          val _tmpServerTimestampMs: Long
          _tmpServerTimestampMs = _stmt.getLong(_columnIndexOfServerTimestampMs)
          val _tmpCatalogVersion: Int
          _tmpCatalogVersion = _stmt.getLong(_columnIndexOfCatalogVersion).toInt()
          val _tmpCouponCode: String?
          if (_stmt.isNull(_columnIndexOfCouponCode)) {
            _tmpCouponCode = null
          } else {
            _tmpCouponCode = _stmt.getText(_columnIndexOfCouponCode)
          }
          val _tmpRawLinesTotalPoisha: Long
          _tmpRawLinesTotalPoisha = _stmt.getLong(_columnIndexOfRawLinesTotalPoisha)
          val _tmpP1BakeryDiscountPoisha: Long
          _tmpP1BakeryDiscountPoisha = _stmt.getLong(_columnIndexOfP1BakeryDiscountPoisha)
          val _tmpP2HappyHourDiscountPoisha: Long
          _tmpP2HappyHourDiscountPoisha = _stmt.getLong(_columnIndexOfP2HappyHourDiscountPoisha)
          val _tmpSubtotalPoisha: Long
          _tmpSubtotalPoisha = _stmt.getLong(_columnIndexOfSubtotalPoisha)
          val _tmpOrderDiscountType: String
          _tmpOrderDiscountType = _stmt.getText(_columnIndexOfOrderDiscountType)
          val _tmpOrderDiscountLabel: String?
          if (_stmt.isNull(_columnIndexOfOrderDiscountLabel)) {
            _tmpOrderDiscountLabel = null
          } else {
            _tmpOrderDiscountLabel = _stmt.getText(_columnIndexOfOrderDiscountLabel)
          }
          val _tmpOrderDiscountPoisha: Long
          _tmpOrderDiscountPoisha = _stmt.getLong(_columnIndexOfOrderDiscountPoisha)
          val _tmpDiscountedSubtotalPoisha: Long
          _tmpDiscountedSubtotalPoisha = _stmt.getLong(_columnIndexOfDiscountedSubtotalPoisha)
          val _tmpVatPoisha: Long
          _tmpVatPoisha = _stmt.getLong(_columnIndexOfVatPoisha)
          val _tmpExactTotalPoisha: Long
          _tmpExactTotalPoisha = _stmt.getLong(_columnIndexOfExactTotalPoisha)
          val _tmpPayablePoisha: Long
          _tmpPayablePoisha = _stmt.getLong(_columnIndexOfPayablePoisha)
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          val _tmpSyncAttempts: Int
          _tmpSyncAttempts = _stmt.getLong(_columnIndexOfSyncAttempts).toInt()
          val _tmpLastError: String?
          if (_stmt.isNull(_columnIndexOfLastError)) {
            _tmpLastError = null
          } else {
            _tmpLastError = _stmt.getText(_columnIndexOfLastError)
          }
          val _tmpCreatedAtSeq: Long
          _tmpCreatedAtSeq = _stmt.getLong(_columnIndexOfCreatedAtSeq)
          _tmpOrder =
              OrderEntity(_tmpClientOrderId,_tmpReceiptNo,_tmpServerOrderNo,_tmpBusinessDate,_tmpServerTimestampMs,_tmpCatalogVersion,_tmpCouponCode,_tmpRawLinesTotalPoisha,_tmpP1BakeryDiscountPoisha,_tmpP2HappyHourDiscountPoisha,_tmpSubtotalPoisha,_tmpOrderDiscountType,_tmpOrderDiscountLabel,_tmpOrderDiscountPoisha,_tmpDiscountedSubtotalPoisha,_tmpVatPoisha,_tmpExactTotalPoisha,_tmpPayablePoisha,_tmpStatus,_tmpSyncAttempts,_tmpLastError,_tmpCreatedAtSeq)
          val _tmpLinesCollection: MutableList<OrderLineEntity>
          val _tmpKey_2: String
          _tmpKey_2 = _stmt.getText(_columnIndexOfClientOrderId)
          _tmpLinesCollection = _collectionLines.getValue(_tmpKey_2)
          val _tmpPaymentsCollection: MutableList<PaymentEntity>
          val _tmpKey_3: String
          _tmpKey_3 = _stmt.getText(_columnIndexOfClientOrderId)
          _tmpPaymentsCollection = _collectionPayments.getValue(_tmpKey_3)
          _item = OrderWithDetails(_tmpOrder,_tmpLinesCollection,_tmpPaymentsCollection)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getPendingPaymentOrder(): OrderWithDetails? {
    val _sql: String =
        "SELECT * FROM orders WHERE status = 'PENDING_PAYMENT' ORDER BY createdAtSeq DESC LIMIT 1"
    return performSuspending(__db, true, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfClientOrderId: Int = getColumnIndexOrThrow(_stmt, "clientOrderId")
        val _columnIndexOfReceiptNo: Int = getColumnIndexOrThrow(_stmt, "receiptNo")
        val _columnIndexOfServerOrderNo: Int = getColumnIndexOrThrow(_stmt, "serverOrderNo")
        val _columnIndexOfBusinessDate: Int = getColumnIndexOrThrow(_stmt, "businessDate")
        val _columnIndexOfServerTimestampMs: Int = getColumnIndexOrThrow(_stmt, "serverTimestampMs")
        val _columnIndexOfCatalogVersion: Int = getColumnIndexOrThrow(_stmt, "catalogVersion")
        val _columnIndexOfCouponCode: Int = getColumnIndexOrThrow(_stmt, "couponCode")
        val _columnIndexOfRawLinesTotalPoisha: Int = getColumnIndexOrThrow(_stmt,
            "rawLinesTotalPoisha")
        val _columnIndexOfP1BakeryDiscountPoisha: Int = getColumnIndexOrThrow(_stmt,
            "p1BakeryDiscountPoisha")
        val _columnIndexOfP2HappyHourDiscountPoisha: Int = getColumnIndexOrThrow(_stmt,
            "p2HappyHourDiscountPoisha")
        val _columnIndexOfSubtotalPoisha: Int = getColumnIndexOrThrow(_stmt, "subtotalPoisha")
        val _columnIndexOfOrderDiscountType: Int = getColumnIndexOrThrow(_stmt, "orderDiscountType")
        val _columnIndexOfOrderDiscountLabel: Int = getColumnIndexOrThrow(_stmt,
            "orderDiscountLabel")
        val _columnIndexOfOrderDiscountPoisha: Int = getColumnIndexOrThrow(_stmt,
            "orderDiscountPoisha")
        val _columnIndexOfDiscountedSubtotalPoisha: Int = getColumnIndexOrThrow(_stmt,
            "discountedSubtotalPoisha")
        val _columnIndexOfVatPoisha: Int = getColumnIndexOrThrow(_stmt, "vatPoisha")
        val _columnIndexOfExactTotalPoisha: Int = getColumnIndexOrThrow(_stmt, "exactTotalPoisha")
        val _columnIndexOfPayablePoisha: Int = getColumnIndexOrThrow(_stmt, "payablePoisha")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfSyncAttempts: Int = getColumnIndexOrThrow(_stmt, "syncAttempts")
        val _columnIndexOfLastError: Int = getColumnIndexOrThrow(_stmt, "lastError")
        val _columnIndexOfCreatedAtSeq: Int = getColumnIndexOrThrow(_stmt, "createdAtSeq")
        val _collectionLines: ArrayMap<String, MutableList<OrderLineEntity>> =
            ArrayMap<String, MutableList<OrderLineEntity>>()
        val _collectionPayments: ArrayMap<String, MutableList<PaymentEntity>> =
            ArrayMap<String, MutableList<PaymentEntity>>()
        while (_stmt.step()) {
          val _tmpKey: String
          _tmpKey = _stmt.getText(_columnIndexOfClientOrderId)
          if (!_collectionLines.containsKey(_tmpKey)) {
            _collectionLines.put(_tmpKey, mutableListOf())
          }
          val _tmpKey_1: String
          _tmpKey_1 = _stmt.getText(_columnIndexOfClientOrderId)
          if (!_collectionPayments.containsKey(_tmpKey_1)) {
            _collectionPayments.put(_tmpKey_1, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshiporderLinesAscomDevsstreamCafposCoreDatabaseOrderLineEntity(_connection,
            _collectionLines)
        __fetchRelationshippaymentsAscomDevsstreamCafposCoreDatabasePaymentEntity(_connection,
            _collectionPayments)
        val _result: OrderWithDetails?
        if (_stmt.step()) {
          val _tmpOrder: OrderEntity
          val _tmpClientOrderId: String
          _tmpClientOrderId = _stmt.getText(_columnIndexOfClientOrderId)
          val _tmpReceiptNo: String
          _tmpReceiptNo = _stmt.getText(_columnIndexOfReceiptNo)
          val _tmpServerOrderNo: String?
          if (_stmt.isNull(_columnIndexOfServerOrderNo)) {
            _tmpServerOrderNo = null
          } else {
            _tmpServerOrderNo = _stmt.getText(_columnIndexOfServerOrderNo)
          }
          val _tmpBusinessDate: String
          _tmpBusinessDate = _stmt.getText(_columnIndexOfBusinessDate)
          val _tmpServerTimestampMs: Long
          _tmpServerTimestampMs = _stmt.getLong(_columnIndexOfServerTimestampMs)
          val _tmpCatalogVersion: Int
          _tmpCatalogVersion = _stmt.getLong(_columnIndexOfCatalogVersion).toInt()
          val _tmpCouponCode: String?
          if (_stmt.isNull(_columnIndexOfCouponCode)) {
            _tmpCouponCode = null
          } else {
            _tmpCouponCode = _stmt.getText(_columnIndexOfCouponCode)
          }
          val _tmpRawLinesTotalPoisha: Long
          _tmpRawLinesTotalPoisha = _stmt.getLong(_columnIndexOfRawLinesTotalPoisha)
          val _tmpP1BakeryDiscountPoisha: Long
          _tmpP1BakeryDiscountPoisha = _stmt.getLong(_columnIndexOfP1BakeryDiscountPoisha)
          val _tmpP2HappyHourDiscountPoisha: Long
          _tmpP2HappyHourDiscountPoisha = _stmt.getLong(_columnIndexOfP2HappyHourDiscountPoisha)
          val _tmpSubtotalPoisha: Long
          _tmpSubtotalPoisha = _stmt.getLong(_columnIndexOfSubtotalPoisha)
          val _tmpOrderDiscountType: String
          _tmpOrderDiscountType = _stmt.getText(_columnIndexOfOrderDiscountType)
          val _tmpOrderDiscountLabel: String?
          if (_stmt.isNull(_columnIndexOfOrderDiscountLabel)) {
            _tmpOrderDiscountLabel = null
          } else {
            _tmpOrderDiscountLabel = _stmt.getText(_columnIndexOfOrderDiscountLabel)
          }
          val _tmpOrderDiscountPoisha: Long
          _tmpOrderDiscountPoisha = _stmt.getLong(_columnIndexOfOrderDiscountPoisha)
          val _tmpDiscountedSubtotalPoisha: Long
          _tmpDiscountedSubtotalPoisha = _stmt.getLong(_columnIndexOfDiscountedSubtotalPoisha)
          val _tmpVatPoisha: Long
          _tmpVatPoisha = _stmt.getLong(_columnIndexOfVatPoisha)
          val _tmpExactTotalPoisha: Long
          _tmpExactTotalPoisha = _stmt.getLong(_columnIndexOfExactTotalPoisha)
          val _tmpPayablePoisha: Long
          _tmpPayablePoisha = _stmt.getLong(_columnIndexOfPayablePoisha)
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          val _tmpSyncAttempts: Int
          _tmpSyncAttempts = _stmt.getLong(_columnIndexOfSyncAttempts).toInt()
          val _tmpLastError: String?
          if (_stmt.isNull(_columnIndexOfLastError)) {
            _tmpLastError = null
          } else {
            _tmpLastError = _stmt.getText(_columnIndexOfLastError)
          }
          val _tmpCreatedAtSeq: Long
          _tmpCreatedAtSeq = _stmt.getLong(_columnIndexOfCreatedAtSeq)
          _tmpOrder =
              OrderEntity(_tmpClientOrderId,_tmpReceiptNo,_tmpServerOrderNo,_tmpBusinessDate,_tmpServerTimestampMs,_tmpCatalogVersion,_tmpCouponCode,_tmpRawLinesTotalPoisha,_tmpP1BakeryDiscountPoisha,_tmpP2HappyHourDiscountPoisha,_tmpSubtotalPoisha,_tmpOrderDiscountType,_tmpOrderDiscountLabel,_tmpOrderDiscountPoisha,_tmpDiscountedSubtotalPoisha,_tmpVatPoisha,_tmpExactTotalPoisha,_tmpPayablePoisha,_tmpStatus,_tmpSyncAttempts,_tmpLastError,_tmpCreatedAtSeq)
          val _tmpLinesCollection: MutableList<OrderLineEntity>
          val _tmpKey_2: String
          _tmpKey_2 = _stmt.getText(_columnIndexOfClientOrderId)
          _tmpLinesCollection = _collectionLines.getValue(_tmpKey_2)
          val _tmpPaymentsCollection: MutableList<PaymentEntity>
          val _tmpKey_3: String
          _tmpKey_3 = _stmt.getText(_columnIndexOfClientOrderId)
          _tmpPaymentsCollection = _collectionPayments.getValue(_tmpKey_3)
          _result = OrderWithDetails(_tmpOrder,_tmpLinesCollection,_tmpPaymentsCollection)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getUnsyncedOrdersInCreationOrder(): List<OrderWithDetails> {
    val _sql: String =
        "SELECT * FROM orders WHERE status IN ('PENDING_SYNC', 'SYNCING') ORDER BY createdAtSeq ASC"
    return performSuspending(__db, true, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfClientOrderId: Int = getColumnIndexOrThrow(_stmt, "clientOrderId")
        val _columnIndexOfReceiptNo: Int = getColumnIndexOrThrow(_stmt, "receiptNo")
        val _columnIndexOfServerOrderNo: Int = getColumnIndexOrThrow(_stmt, "serverOrderNo")
        val _columnIndexOfBusinessDate: Int = getColumnIndexOrThrow(_stmt, "businessDate")
        val _columnIndexOfServerTimestampMs: Int = getColumnIndexOrThrow(_stmt, "serverTimestampMs")
        val _columnIndexOfCatalogVersion: Int = getColumnIndexOrThrow(_stmt, "catalogVersion")
        val _columnIndexOfCouponCode: Int = getColumnIndexOrThrow(_stmt, "couponCode")
        val _columnIndexOfRawLinesTotalPoisha: Int = getColumnIndexOrThrow(_stmt,
            "rawLinesTotalPoisha")
        val _columnIndexOfP1BakeryDiscountPoisha: Int = getColumnIndexOrThrow(_stmt,
            "p1BakeryDiscountPoisha")
        val _columnIndexOfP2HappyHourDiscountPoisha: Int = getColumnIndexOrThrow(_stmt,
            "p2HappyHourDiscountPoisha")
        val _columnIndexOfSubtotalPoisha: Int = getColumnIndexOrThrow(_stmt, "subtotalPoisha")
        val _columnIndexOfOrderDiscountType: Int = getColumnIndexOrThrow(_stmt, "orderDiscountType")
        val _columnIndexOfOrderDiscountLabel: Int = getColumnIndexOrThrow(_stmt,
            "orderDiscountLabel")
        val _columnIndexOfOrderDiscountPoisha: Int = getColumnIndexOrThrow(_stmt,
            "orderDiscountPoisha")
        val _columnIndexOfDiscountedSubtotalPoisha: Int = getColumnIndexOrThrow(_stmt,
            "discountedSubtotalPoisha")
        val _columnIndexOfVatPoisha: Int = getColumnIndexOrThrow(_stmt, "vatPoisha")
        val _columnIndexOfExactTotalPoisha: Int = getColumnIndexOrThrow(_stmt, "exactTotalPoisha")
        val _columnIndexOfPayablePoisha: Int = getColumnIndexOrThrow(_stmt, "payablePoisha")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfSyncAttempts: Int = getColumnIndexOrThrow(_stmt, "syncAttempts")
        val _columnIndexOfLastError: Int = getColumnIndexOrThrow(_stmt, "lastError")
        val _columnIndexOfCreatedAtSeq: Int = getColumnIndexOrThrow(_stmt, "createdAtSeq")
        val _collectionLines: ArrayMap<String, MutableList<OrderLineEntity>> =
            ArrayMap<String, MutableList<OrderLineEntity>>()
        val _collectionPayments: ArrayMap<String, MutableList<PaymentEntity>> =
            ArrayMap<String, MutableList<PaymentEntity>>()
        while (_stmt.step()) {
          val _tmpKey: String
          _tmpKey = _stmt.getText(_columnIndexOfClientOrderId)
          if (!_collectionLines.containsKey(_tmpKey)) {
            _collectionLines.put(_tmpKey, mutableListOf())
          }
          val _tmpKey_1: String
          _tmpKey_1 = _stmt.getText(_columnIndexOfClientOrderId)
          if (!_collectionPayments.containsKey(_tmpKey_1)) {
            _collectionPayments.put(_tmpKey_1, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshiporderLinesAscomDevsstreamCafposCoreDatabaseOrderLineEntity(_connection,
            _collectionLines)
        __fetchRelationshippaymentsAscomDevsstreamCafposCoreDatabasePaymentEntity(_connection,
            _collectionPayments)
        val _result: MutableList<OrderWithDetails> = mutableListOf()
        while (_stmt.step()) {
          val _item: OrderWithDetails
          val _tmpOrder: OrderEntity
          val _tmpClientOrderId: String
          _tmpClientOrderId = _stmt.getText(_columnIndexOfClientOrderId)
          val _tmpReceiptNo: String
          _tmpReceiptNo = _stmt.getText(_columnIndexOfReceiptNo)
          val _tmpServerOrderNo: String?
          if (_stmt.isNull(_columnIndexOfServerOrderNo)) {
            _tmpServerOrderNo = null
          } else {
            _tmpServerOrderNo = _stmt.getText(_columnIndexOfServerOrderNo)
          }
          val _tmpBusinessDate: String
          _tmpBusinessDate = _stmt.getText(_columnIndexOfBusinessDate)
          val _tmpServerTimestampMs: Long
          _tmpServerTimestampMs = _stmt.getLong(_columnIndexOfServerTimestampMs)
          val _tmpCatalogVersion: Int
          _tmpCatalogVersion = _stmt.getLong(_columnIndexOfCatalogVersion).toInt()
          val _tmpCouponCode: String?
          if (_stmt.isNull(_columnIndexOfCouponCode)) {
            _tmpCouponCode = null
          } else {
            _tmpCouponCode = _stmt.getText(_columnIndexOfCouponCode)
          }
          val _tmpRawLinesTotalPoisha: Long
          _tmpRawLinesTotalPoisha = _stmt.getLong(_columnIndexOfRawLinesTotalPoisha)
          val _tmpP1BakeryDiscountPoisha: Long
          _tmpP1BakeryDiscountPoisha = _stmt.getLong(_columnIndexOfP1BakeryDiscountPoisha)
          val _tmpP2HappyHourDiscountPoisha: Long
          _tmpP2HappyHourDiscountPoisha = _stmt.getLong(_columnIndexOfP2HappyHourDiscountPoisha)
          val _tmpSubtotalPoisha: Long
          _tmpSubtotalPoisha = _stmt.getLong(_columnIndexOfSubtotalPoisha)
          val _tmpOrderDiscountType: String
          _tmpOrderDiscountType = _stmt.getText(_columnIndexOfOrderDiscountType)
          val _tmpOrderDiscountLabel: String?
          if (_stmt.isNull(_columnIndexOfOrderDiscountLabel)) {
            _tmpOrderDiscountLabel = null
          } else {
            _tmpOrderDiscountLabel = _stmt.getText(_columnIndexOfOrderDiscountLabel)
          }
          val _tmpOrderDiscountPoisha: Long
          _tmpOrderDiscountPoisha = _stmt.getLong(_columnIndexOfOrderDiscountPoisha)
          val _tmpDiscountedSubtotalPoisha: Long
          _tmpDiscountedSubtotalPoisha = _stmt.getLong(_columnIndexOfDiscountedSubtotalPoisha)
          val _tmpVatPoisha: Long
          _tmpVatPoisha = _stmt.getLong(_columnIndexOfVatPoisha)
          val _tmpExactTotalPoisha: Long
          _tmpExactTotalPoisha = _stmt.getLong(_columnIndexOfExactTotalPoisha)
          val _tmpPayablePoisha: Long
          _tmpPayablePoisha = _stmt.getLong(_columnIndexOfPayablePoisha)
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          val _tmpSyncAttempts: Int
          _tmpSyncAttempts = _stmt.getLong(_columnIndexOfSyncAttempts).toInt()
          val _tmpLastError: String?
          if (_stmt.isNull(_columnIndexOfLastError)) {
            _tmpLastError = null
          } else {
            _tmpLastError = _stmt.getText(_columnIndexOfLastError)
          }
          val _tmpCreatedAtSeq: Long
          _tmpCreatedAtSeq = _stmt.getLong(_columnIndexOfCreatedAtSeq)
          _tmpOrder =
              OrderEntity(_tmpClientOrderId,_tmpReceiptNo,_tmpServerOrderNo,_tmpBusinessDate,_tmpServerTimestampMs,_tmpCatalogVersion,_tmpCouponCode,_tmpRawLinesTotalPoisha,_tmpP1BakeryDiscountPoisha,_tmpP2HappyHourDiscountPoisha,_tmpSubtotalPoisha,_tmpOrderDiscountType,_tmpOrderDiscountLabel,_tmpOrderDiscountPoisha,_tmpDiscountedSubtotalPoisha,_tmpVatPoisha,_tmpExactTotalPoisha,_tmpPayablePoisha,_tmpStatus,_tmpSyncAttempts,_tmpLastError,_tmpCreatedAtSeq)
          val _tmpLinesCollection: MutableList<OrderLineEntity>
          val _tmpKey_2: String
          _tmpKey_2 = _stmt.getText(_columnIndexOfClientOrderId)
          _tmpLinesCollection = _collectionLines.getValue(_tmpKey_2)
          val _tmpPaymentsCollection: MutableList<PaymentEntity>
          val _tmpKey_3: String
          _tmpKey_3 = _stmt.getText(_columnIndexOfClientOrderId)
          _tmpPaymentsCollection = _collectionPayments.getValue(_tmpKey_3)
          _item = OrderWithDetails(_tmpOrder,_tmpLinesCollection,_tmpPaymentsCollection)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun countOrders(): Int {
    val _sql: String = "SELECT COUNT(*) FROM orders"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getClockAnchor(): ServerClockAnchorEntity? {
    val _sql: String = "SELECT * FROM server_clock_anchor WHERE id = 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfServerEpochMs: Int = getColumnIndexOrThrow(_stmt, "serverEpochMs")
        val _columnIndexOfElapsedRealtimeMs: Int = getColumnIndexOrThrow(_stmt, "elapsedRealtimeMs")
        val _result: ServerClockAnchorEntity?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpServerEpochMs: Long
          _tmpServerEpochMs = _stmt.getLong(_columnIndexOfServerEpochMs)
          val _tmpElapsedRealtimeMs: Long
          _tmpElapsedRealtimeMs = _stmt.getLong(_columnIndexOfElapsedRealtimeMs)
          _result = ServerClockAnchorEntity(_tmpId,_tmpServerEpochMs,_tmpElapsedRealtimeMs)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getCachedCatalog(): CachedCatalogEntity? {
    val _sql: String = "SELECT * FROM cached_catalog WHERE id = 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfVersion: Int = getColumnIndexOrThrow(_stmt, "version")
        val _columnIndexOfCatalogJson: Int = getColumnIndexOrThrow(_stmt, "catalogJson")
        val _result: CachedCatalogEntity?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpVersion: Int
          _tmpVersion = _stmt.getLong(_columnIndexOfVersion).toInt()
          val _tmpCatalogJson: String
          _tmpCatalogJson = _stmt.getText(_columnIndexOfCatalogJson)
          _result = CachedCatalogEntity(_tmpId,_tmpVersion,_tmpCatalogJson)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteLinesForOrder(orderId: String) {
    val _sql: String = "DELETE FROM order_lines WHERE orderId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, orderId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateSyncState(
    clientOrderId: String,
    status: String,
    serverOrderNo: String?,
    syncAttempts: Int,
    lastError: String?,
  ) {
    val _sql: String = """
        |
        |        UPDATE orders
        |        SET status = ?,
        |            serverOrderNo = COALESCE(?, serverOrderNo),
        |            syncAttempts = ?,
        |            lastError = ?
        |        WHERE clientOrderId = ?
        |        
        """.trimMargin()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, status)
        _argIndex = 2
        if (serverOrderNo == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, serverOrderNo)
        }
        _argIndex = 3
        _stmt.bindLong(_argIndex, syncAttempts.toLong())
        _argIndex = 4
        if (lastError == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, lastError)
        }
        _argIndex = 5
        _stmt.bindText(_argIndex, clientOrderId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun resetFailedOrderForRetry(clientOrderId: String) {
    val _sql: String = """
        |
        |        UPDATE orders
        |        SET status = 'PENDING_SYNC',
        |            syncAttempts = 0,
        |            lastError = NULL
        |        WHERE clientOrderId = ? AND status = 'FAILED'
        |        
        """.trimMargin()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, clientOrderId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  private
      fun __fetchRelationshiporderLinesAscomDevsstreamCafposCoreDatabaseOrderLineEntity(_connection: SQLiteConnection,
      _map: ArrayMap<String, MutableList<OrderLineEntity>>) {
    val __mapKeySet: Set<String> = _map.keys
    if (__mapKeySet.isEmpty()) {
      return
    }
    if (_map.size > 999) {
      recursiveFetchArrayMap(_map, true) { _tmpMap ->
        __fetchRelationshiporderLinesAscomDevsstreamCafposCoreDatabaseOrderLineEntity(_connection,
            _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`orderId`,`productId`,`productName`,`category`,`sizeId`,`sizeName`,`modifiersJson`,`unitPricePoisha`,`quantity`,`lineTotalPoisha` FROM `order_lines` WHERE `orderId` IN (")
    val _inputSize: Int = __mapKeySet.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (_item: String in __mapKeySet) {
      _stmt.bindText(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "orderId")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfOrderId: Int = 1
      val _columnIndexOfProductId: Int = 2
      val _columnIndexOfProductName: Int = 3
      val _columnIndexOfCategory: Int = 4
      val _columnIndexOfSizeId: Int = 5
      val _columnIndexOfSizeName: Int = 6
      val _columnIndexOfModifiersJson: Int = 7
      val _columnIndexOfUnitPricePoisha: Int = 8
      val _columnIndexOfQuantity: Int = 9
      val _columnIndexOfLineTotalPoisha: Int = 10
      while (_stmt.step()) {
        val _tmpKey: String
        _tmpKey = _stmt.getText(_itemKeyIndex)
        val _tmpRelation: MutableList<OrderLineEntity>? = _map.get(_tmpKey)
        if (_tmpRelation != null) {
          val _item_1: OrderLineEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpOrderId: String
          _tmpOrderId = _stmt.getText(_columnIndexOfOrderId)
          val _tmpProductId: String
          _tmpProductId = _stmt.getText(_columnIndexOfProductId)
          val _tmpProductName: String
          _tmpProductName = _stmt.getText(_columnIndexOfProductName)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpSizeId: String?
          if (_stmt.isNull(_columnIndexOfSizeId)) {
            _tmpSizeId = null
          } else {
            _tmpSizeId = _stmt.getText(_columnIndexOfSizeId)
          }
          val _tmpSizeName: String?
          if (_stmt.isNull(_columnIndexOfSizeName)) {
            _tmpSizeName = null
          } else {
            _tmpSizeName = _stmt.getText(_columnIndexOfSizeName)
          }
          val _tmpModifiersJson: String
          _tmpModifiersJson = _stmt.getText(_columnIndexOfModifiersJson)
          val _tmpUnitPricePoisha: Long
          _tmpUnitPricePoisha = _stmt.getLong(_columnIndexOfUnitPricePoisha)
          val _tmpQuantity: Int
          _tmpQuantity = _stmt.getLong(_columnIndexOfQuantity).toInt()
          val _tmpLineTotalPoisha: Long
          _tmpLineTotalPoisha = _stmt.getLong(_columnIndexOfLineTotalPoisha)
          _item_1 =
              OrderLineEntity(_tmpId,_tmpOrderId,_tmpProductId,_tmpProductName,_tmpCategory,_tmpSizeId,_tmpSizeName,_tmpModifiersJson,_tmpUnitPricePoisha,_tmpQuantity,_tmpLineTotalPoisha)
          _tmpRelation.add(_item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private
      fun __fetchRelationshippaymentsAscomDevsstreamCafposCoreDatabasePaymentEntity(_connection: SQLiteConnection,
      _map: ArrayMap<String, MutableList<PaymentEntity>>) {
    val __mapKeySet: Set<String> = _map.keys
    if (__mapKeySet.isEmpty()) {
      return
    }
    if (_map.size > 999) {
      recursiveFetchArrayMap(_map, true) { _tmpMap ->
        __fetchRelationshippaymentsAscomDevsstreamCafposCoreDatabasePaymentEntity(_connection,
            _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`orderId`,`method`,`amountPoisha`,`tenderedPoisha`,`changePoisha`,`cardRef`,`authCode`,`status` FROM `payments` WHERE `orderId` IN (")
    val _inputSize: Int = __mapKeySet.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (_item: String in __mapKeySet) {
      _stmt.bindText(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "orderId")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfOrderId: Int = 1
      val _columnIndexOfMethod: Int = 2
      val _columnIndexOfAmountPoisha: Int = 3
      val _columnIndexOfTenderedPoisha: Int = 4
      val _columnIndexOfChangePoisha: Int = 5
      val _columnIndexOfCardRef: Int = 6
      val _columnIndexOfAuthCode: Int = 7
      val _columnIndexOfStatus: Int = 8
      while (_stmt.step()) {
        val _tmpKey: String
        _tmpKey = _stmt.getText(_itemKeyIndex)
        val _tmpRelation: MutableList<PaymentEntity>? = _map.get(_tmpKey)
        if (_tmpRelation != null) {
          val _item_1: PaymentEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpOrderId: String
          _tmpOrderId = _stmt.getText(_columnIndexOfOrderId)
          val _tmpMethod: String
          _tmpMethod = _stmt.getText(_columnIndexOfMethod)
          val _tmpAmountPoisha: Long
          _tmpAmountPoisha = _stmt.getLong(_columnIndexOfAmountPoisha)
          val _tmpTenderedPoisha: Long
          _tmpTenderedPoisha = _stmt.getLong(_columnIndexOfTenderedPoisha)
          val _tmpChangePoisha: Long
          _tmpChangePoisha = _stmt.getLong(_columnIndexOfChangePoisha)
          val _tmpCardRef: String?
          if (_stmt.isNull(_columnIndexOfCardRef)) {
            _tmpCardRef = null
          } else {
            _tmpCardRef = _stmt.getText(_columnIndexOfCardRef)
          }
          val _tmpAuthCode: String?
          if (_stmt.isNull(_columnIndexOfAuthCode)) {
            _tmpAuthCode = null
          } else {
            _tmpAuthCode = _stmt.getText(_columnIndexOfAuthCode)
          }
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          _item_1 =
              PaymentEntity(_tmpId,_tmpOrderId,_tmpMethod,_tmpAmountPoisha,_tmpTenderedPoisha,_tmpChangePoisha,_tmpCardRef,_tmpAuthCode,_tmpStatus)
          _tmpRelation.add(_item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
