package com.example.laundry.data.local.dao

// Dao dinonaktifkan karena beralih ke Firebase
/*
import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.laundry.data.model.LaundryTransaction

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY orderDate DESC")
    fun getAllTransactions(): LiveData<List<LaundryTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: LaundryTransaction)

    @Update
    suspend fun update(transaction: LaundryTransaction)

    @Delete
    suspend fun delete(transaction: LaundryTransaction)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Int): LaundryTransaction?
}
*/
