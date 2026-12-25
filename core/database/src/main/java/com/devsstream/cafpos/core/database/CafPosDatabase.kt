package com.devsstream.cafpos.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        OrderEntity::class,
        OrderLineEntity::class,
        PaymentEntity::class,
        ReceiptSequenceEntity::class,
        ServerClockAnchorEntity::class,
        CachedCatalogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CafPosDatabase : RoomDatabase() {
    abstract fun cafPosDao(): CafPosDao
}
