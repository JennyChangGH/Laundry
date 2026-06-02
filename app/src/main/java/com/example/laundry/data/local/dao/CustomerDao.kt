package com.example.laundry.data.local.dao

// Dao dinonaktifkan karena beralih ke Firebase
/*
import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.laundry.data.model.Customer

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun getAllCustomers(): LiveData<List<Customer>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(customer: Customer)

    @Update
    suspend fun update(customer: Customer)

    @Delete
    suspend fun delete(customer: Customer)
}
*/
