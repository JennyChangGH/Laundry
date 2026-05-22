package com.example.laundry.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.laundry.data.local.dao.CustomerDao
import com.example.laundry.data.local.dao.TransactionDao
import com.example.laundry.data.model.Customer
import com.example.laundry.data.model.LaundryTransaction

// PERBAIKAN: Versi dinaikkan ke 3 untuk memastikan pembersihan total data lama
@Database(entities = [Customer::class, LaundryTransaction::class], version = 3, exportSchema = false)
abstract class LaundryDatabase : RoomDatabase() {

    abstract fun customerDao(): CustomerDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: LaundryDatabase? = null

        fun getDatabase(context: Context): LaundryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LaundryDatabase::class.java,
                    "laundry_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}