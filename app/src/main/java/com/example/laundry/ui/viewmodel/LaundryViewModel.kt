package com.example.laundry.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.laundry.data.local.LaundryDatabase
import com.example.laundry.data.model.Customer
import com.example.laundry.data.model.LaundryTransaction
import com.example.laundry.data.remote.FirestoreService
import com.example.laundry.data.repository.LaundryRepository
import kotlinx.coroutines.launch
import java.util.Calendar

class LaundryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: LaundryRepository
    val allCustomers: LiveData<List<Customer>>
    val allTransactions: LiveData<List<LaundryTransaction>>
    val todayTransactionsCount: LiveData<Int>

    init {
        val database = LaundryDatabase.getDatabase(application)
        repository = LaundryRepository(
            database.customerDao(),
            database.transactionDao(),
            FirestoreService()
        )
        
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
    fun insertCustomer(customer: Customer) = viewModelScope.launch { repository.insertCustomer(customer) }
    fun updateCustomer(customer: Customer) = viewModelScope.launch { repository.updateCustomer(customer) }
    fun deleteCustomer(customer: Customer) = viewModelScope.launch { repository.deleteCustomer(customer) }

    // Transaction CRUD
    fun insertTransaction(transaction: LaundryTransaction) = viewModelScope.launch { repository.insertTransaction(transaction) }
    fun updateTransaction(transaction: LaundryTransaction) = viewModelScope.launch { repository.updateTransaction(transaction) }
    fun deleteTransaction(transaction: LaundryTransaction) = viewModelScope.launch { repository.deleteTransaction(transaction) }
}
