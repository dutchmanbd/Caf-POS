package com.devsstream.cafpos.core.database

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class CafPosDatabase_Impl : CafPosDatabase() {
  private val _cafPosDao: Lazy<CafPosDao> = lazy {
    CafPosDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1,
        "966ba2bf61984d69df85f395798a47a1", "6542f559d8fe6764f5eda1924533854d") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `orders` (`clientOrderId` TEXT NOT NULL, `receiptNo` TEXT NOT NULL, `serverOrderNo` TEXT, `businessDate` TEXT NOT NULL, `serverTimestampMs` INTEGER NOT NULL, `catalogVersion` INTEGER NOT NULL, `couponCode` TEXT, `rawLinesTotalPoisha` INTEGER NOT NULL, `p1BakeryDiscountPoisha` INTEGER NOT NULL, `p2HappyHourDiscountPoisha` INTEGER NOT NULL, `subtotalPoisha` INTEGER NOT NULL, `orderDiscountType` TEXT NOT NULL, `orderDiscountLabel` TEXT, `orderDiscountPoisha` INTEGER NOT NULL, `discountedSubtotalPoisha` INTEGER NOT NULL, `vatPoisha` INTEGER NOT NULL, `exactTotalPoisha` INTEGER NOT NULL, `payablePoisha` INTEGER NOT NULL, `status` TEXT NOT NULL, `syncAttempts` INTEGER NOT NULL, `lastError` TEXT, `createdAtSeq` INTEGER NOT NULL, PRIMARY KEY(`clientOrderId`))")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_orders_receiptNo` ON `orders` (`receiptNo`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_orders_businessDate` ON `orders` (`businessDate`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_orders_status` ON `orders` (`status`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `order_lines` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `orderId` TEXT NOT NULL, `productId` TEXT NOT NULL, `productName` TEXT NOT NULL, `category` TEXT NOT NULL, `sizeId` TEXT, `sizeName` TEXT, `modifiersJson` TEXT NOT NULL, `unitPricePoisha` INTEGER NOT NULL, `quantity` INTEGER NOT NULL, `lineTotalPoisha` INTEGER NOT NULL, FOREIGN KEY(`orderId`) REFERENCES `orders`(`clientOrderId`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_order_lines_orderId` ON `order_lines` (`orderId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `payments` (`id` TEXT NOT NULL, `orderId` TEXT NOT NULL, `method` TEXT NOT NULL, `amountPoisha` INTEGER NOT NULL, `tenderedPoisha` INTEGER NOT NULL, `changePoisha` INTEGER NOT NULL, `cardRef` TEXT, `authCode` TEXT, `status` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`orderId`) REFERENCES `orders`(`clientOrderId`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_payments_orderId` ON `payments` (`orderId`)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_payments_cardRef` ON `payments` (`cardRef`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `receipt_sequences` (`businessDate` TEXT NOT NULL, `lastSeq` INTEGER NOT NULL, PRIMARY KEY(`businessDate`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `server_clock_anchor` (`id` INTEGER NOT NULL, `serverEpochMs` INTEGER NOT NULL, `elapsedRealtimeMs` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `cached_catalog` (`id` INTEGER NOT NULL, `version` INTEGER NOT NULL, `catalogJson` TEXT NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '966ba2bf61984d69df85f395798a47a1')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `orders`")
        connection.execSQL("DROP TABLE IF EXISTS `order_lines`")
        connection.execSQL("DROP TABLE IF EXISTS `payments`")
        connection.execSQL("DROP TABLE IF EXISTS `receipt_sequences`")
        connection.execSQL("DROP TABLE IF EXISTS `server_clock_anchor`")
        connection.execSQL("DROP TABLE IF EXISTS `cached_catalog`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsOrders: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsOrders.put("clientOrderId", TableInfo.Column("clientOrderId", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("receiptNo", TableInfo.Column("receiptNo", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("serverOrderNo", TableInfo.Column("serverOrderNo", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("businessDate", TableInfo.Column("businessDate", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("serverTimestampMs", TableInfo.Column("serverTimestampMs", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("catalogVersion", TableInfo.Column("catalogVersion", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("couponCode", TableInfo.Column("couponCode", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("rawLinesTotalPoisha", TableInfo.Column("rawLinesTotalPoisha", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("p1BakeryDiscountPoisha", TableInfo.Column("p1BakeryDiscountPoisha",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("p2HappyHourDiscountPoisha",
            TableInfo.Column("p2HappyHourDiscountPoisha", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("subtotalPoisha", TableInfo.Column("subtotalPoisha", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("orderDiscountType", TableInfo.Column("orderDiscountType", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("orderDiscountLabel", TableInfo.Column("orderDiscountLabel", "TEXT",
            false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("orderDiscountPoisha", TableInfo.Column("orderDiscountPoisha", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("discountedSubtotalPoisha", TableInfo.Column("discountedSubtotalPoisha",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("vatPoisha", TableInfo.Column("vatPoisha", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("exactTotalPoisha", TableInfo.Column("exactTotalPoisha", "INTEGER", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("payablePoisha", TableInfo.Column("payablePoisha", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("status", TableInfo.Column("status", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("syncAttempts", TableInfo.Column("syncAttempts", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("lastError", TableInfo.Column("lastError", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("createdAtSeq", TableInfo.Column("createdAtSeq", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysOrders: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesOrders: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesOrders.add(TableInfo.Index("index_orders_receiptNo", true, listOf("receiptNo"),
            listOf("ASC")))
        _indicesOrders.add(TableInfo.Index("index_orders_businessDate", false,
            listOf("businessDate"), listOf("ASC")))
        _indicesOrders.add(TableInfo.Index("index_orders_status", false, listOf("status"),
            listOf("ASC")))
        val _infoOrders: TableInfo = TableInfo("orders", _columnsOrders, _foreignKeysOrders,
            _indicesOrders)
        val _existingOrders: TableInfo = read(connection, "orders")
        if (!_infoOrders.equals(_existingOrders)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |orders(com.devsstream.cafpos.core.database.OrderEntity).
              | Expected:
              |""".trimMargin() + _infoOrders + """
              |
              | Found:
              |""".trimMargin() + _existingOrders)
        }
        val _columnsOrderLines: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsOrderLines.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOrderLines.put("orderId", TableInfo.Column("orderId", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOrderLines.put("productId", TableInfo.Column("productId", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOrderLines.put("productName", TableInfo.Column("productName", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOrderLines.put("category", TableInfo.Column("category", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOrderLines.put("sizeId", TableInfo.Column("sizeId", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOrderLines.put("sizeName", TableInfo.Column("sizeName", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOrderLines.put("modifiersJson", TableInfo.Column("modifiersJson", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrderLines.put("unitPricePoisha", TableInfo.Column("unitPricePoisha", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrderLines.put("quantity", TableInfo.Column("quantity", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOrderLines.put("lineTotalPoisha", TableInfo.Column("lineTotalPoisha", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysOrderLines: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysOrderLines.add(TableInfo.ForeignKey("orders", "CASCADE", "NO ACTION",
            listOf("orderId"), listOf("clientOrderId")))
        val _indicesOrderLines: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesOrderLines.add(TableInfo.Index("index_order_lines_orderId", false,
            listOf("orderId"), listOf("ASC")))
        val _infoOrderLines: TableInfo = TableInfo("order_lines", _columnsOrderLines,
            _foreignKeysOrderLines, _indicesOrderLines)
        val _existingOrderLines: TableInfo = read(connection, "order_lines")
        if (!_infoOrderLines.equals(_existingOrderLines)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |order_lines(com.devsstream.cafpos.core.database.OrderLineEntity).
              | Expected:
              |""".trimMargin() + _infoOrderLines + """
              |
              | Found:
              |""".trimMargin() + _existingOrderLines)
        }
        val _columnsPayments: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPayments.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPayments.put("orderId", TableInfo.Column("orderId", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPayments.put("method", TableInfo.Column("method", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPayments.put("amountPoisha", TableInfo.Column("amountPoisha", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPayments.put("tenderedPoisha", TableInfo.Column("tenderedPoisha", "INTEGER", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPayments.put("changePoisha", TableInfo.Column("changePoisha", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPayments.put("cardRef", TableInfo.Column("cardRef", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPayments.put("authCode", TableInfo.Column("authCode", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPayments.put("status", TableInfo.Column("status", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPayments: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysPayments.add(TableInfo.ForeignKey("orders", "CASCADE", "NO ACTION",
            listOf("orderId"), listOf("clientOrderId")))
        val _indicesPayments: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesPayments.add(TableInfo.Index("index_payments_orderId", false, listOf("orderId"),
            listOf("ASC")))
        _indicesPayments.add(TableInfo.Index("index_payments_cardRef", true, listOf("cardRef"),
            listOf("ASC")))
        val _infoPayments: TableInfo = TableInfo("payments", _columnsPayments, _foreignKeysPayments,
            _indicesPayments)
        val _existingPayments: TableInfo = read(connection, "payments")
        if (!_infoPayments.equals(_existingPayments)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |payments(com.devsstream.cafpos.core.database.PaymentEntity).
              | Expected:
              |""".trimMargin() + _infoPayments + """
              |
              | Found:
              |""".trimMargin() + _existingPayments)
        }
        val _columnsReceiptSequences: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsReceiptSequences.put("businessDate", TableInfo.Column("businessDate", "TEXT", true,
            1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReceiptSequences.put("lastSeq", TableInfo.Column("lastSeq", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysReceiptSequences: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesReceiptSequences: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoReceiptSequences: TableInfo = TableInfo("receipt_sequences",
            _columnsReceiptSequences, _foreignKeysReceiptSequences, _indicesReceiptSequences)
        val _existingReceiptSequences: TableInfo = read(connection, "receipt_sequences")
        if (!_infoReceiptSequences.equals(_existingReceiptSequences)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |receipt_sequences(com.devsstream.cafpos.core.database.ReceiptSequenceEntity).
              | Expected:
              |""".trimMargin() + _infoReceiptSequences + """
              |
              | Found:
              |""".trimMargin() + _existingReceiptSequences)
        }
        val _columnsServerClockAnchor: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsServerClockAnchor.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsServerClockAnchor.put("serverEpochMs", TableInfo.Column("serverEpochMs", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsServerClockAnchor.put("elapsedRealtimeMs", TableInfo.Column("elapsedRealtimeMs",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysServerClockAnchor: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesServerClockAnchor: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoServerClockAnchor: TableInfo = TableInfo("server_clock_anchor",
            _columnsServerClockAnchor, _foreignKeysServerClockAnchor, _indicesServerClockAnchor)
        val _existingServerClockAnchor: TableInfo = read(connection, "server_clock_anchor")
        if (!_infoServerClockAnchor.equals(_existingServerClockAnchor)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |server_clock_anchor(com.devsstream.cafpos.core.database.ServerClockAnchorEntity).
              | Expected:
              |""".trimMargin() + _infoServerClockAnchor + """
              |
              | Found:
              |""".trimMargin() + _existingServerClockAnchor)
        }
        val _columnsCachedCatalog: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCachedCatalog.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedCatalog.put("version", TableInfo.Column("version", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedCatalog.put("catalogJson", TableInfo.Column("catalogJson", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCachedCatalog: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesCachedCatalog: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoCachedCatalog: TableInfo = TableInfo("cached_catalog", _columnsCachedCatalog,
            _foreignKeysCachedCatalog, _indicesCachedCatalog)
        val _existingCachedCatalog: TableInfo = read(connection, "cached_catalog")
        if (!_infoCachedCatalog.equals(_existingCachedCatalog)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |cached_catalog(com.devsstream.cafpos.core.database.CachedCatalogEntity).
              | Expected:
              |""".trimMargin() + _infoCachedCatalog + """
              |
              | Found:
              |""".trimMargin() + _existingCachedCatalog)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "orders", "order_lines",
        "payments", "receipt_sequences", "server_clock_anchor", "cached_catalog")
  }

  public override fun clearAllTables() {
    super.performClear(true, "orders", "order_lines", "payments", "receipt_sequences",
        "server_clock_anchor", "cached_catalog")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(CafPosDao::class, CafPosDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun cafPosDao(): CafPosDao = _cafPosDao.value
}
