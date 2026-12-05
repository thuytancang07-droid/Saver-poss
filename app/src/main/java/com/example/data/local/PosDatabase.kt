package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        ProductEntity::class,
        OrderEntity::class,
        StockLogEntity::class,
        StoreSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(PosConverters::class)
abstract class PosDatabase : RoomDatabase() {
    abstract fun posDao(): PosDao

    companion object {
        @Volatile
        private var INSTANCE: PosDatabase? = null

        fun getInstance(context: Context): PosDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PosDatabase::class.java,
                    "saver_pos.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
