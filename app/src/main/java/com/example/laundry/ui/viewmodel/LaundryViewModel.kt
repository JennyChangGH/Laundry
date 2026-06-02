package com.example.laundry.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.example.laundry.data.model.Customer
import com.example.laundry.data.model.LaundryTransaction
import com.example.laundry.data.remote.FirestoreService
import com.example.laundry.data.repository.LaundryRepository
import java.util.Calendar

class LaundryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: LaundryRepository
    val allCustomers: LiveData<List<Customer>>
    val allTransactions: LiveData<List<LaundryTransaction>>
    val todayTransactionsCount: LiveData<Int>

    init {
        repository = LaundryRepository(FirestoreService())
        
        allCustomers = repository.allCustomers
        allTransactions = repository.allTransactions

        todayTransactionsCount = allTransactions.map { transactions ->
            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val startOfToday = calendar.timeInMillis
            transactions?.count { it.orderDate >= startOfToday } ?: 0
        }
    }

    // Customer CRUD
    fun insertCustomer(customer: Customer) = repository.insertCustomer(customer)
    fun updateCustomer(customer: Customer) = repository.updateCustomer(customer)
    fun deleteCustomer(customer: Customer) = repository.deleteCustomer(customer)

    // Transaction CRUD
    fun insertTransaction(transaction: LaundryTransaction) = repository.insertTransaction(transaction)
    fun updateTransaction(transaction: LaundryTransaction) = repository.updateTransaction(transaction)
    fun deleteTransaction(transaction: LaundryTransaction) = repository.deleteTransaction(transaction.id)
}
