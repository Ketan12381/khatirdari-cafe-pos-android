package com.khatirdaricafe.pos.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.khatirdaricafe.pos.data.dao.CustomerDao
import com.khatirdaricafe.pos.data.dao.InvoiceDao
import com.khatirdaricafe.pos.data.dao.MenuItemDao
import com.khatirdaricafe.pos.data.entity.CustomerEntity
import com.khatirdaricafe.pos.data.entity.InvoiceEntity
import com.khatirdaricafe.pos.data.entity.MenuItemEntity

@Database(
    entities = [MenuItemEntity::class, CustomerEntity::class, InvoiceEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun menuItemDao(): MenuItemDao
    abstract fun customerDao(): CustomerDao
    abstract fun invoiceDao(): InvoiceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "khatirdari_cafe.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
