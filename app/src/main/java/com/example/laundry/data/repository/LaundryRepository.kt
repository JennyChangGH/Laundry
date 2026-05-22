package com.example.laundry.data.repository

import androidx.lifecycle.LiveData
import com.example.laundry.data.local.dao.CustomerDao
import com.example.laundry.data.local.dao.TransactionDao
import com.example.laundry.data.model.Customer
import com.example.laundry.data.model.LaundryTransaction
import com.example.laundry.data.remote.FirestoreService

class LaundryRepository(
    private val customerDao: CustomerDao,
    private val transactionDao: TransactionDao,
    private val firestoreService: FirestoreService // Tambahkan service remote
) {
    val allCustomers: LiveData<List<Customer>> = customerDao.getAllCustomers()
    val allTransactions: LiveData<List<LaundryTransaction>> = transactionDao.getAllTransactions()

    // CRUD Customer dengan sinkronisasi ke Firebase
    suspend fun insertCustomer(customer: Customer) {
        customerDao.insert(customer)
        firestoreService.saveCustomer(customer) // Simpan juga ke cloud
    }

    suspend fun updateCustomer(customer: Customer) {
        customerDao.update(customer)
        firestoreService.saveCustomer(customer)
    }

    suspend fun deleteCustomer(customer: Customer) = customerDao.delete(customer)

    // CRUD Transaction
    suspend fun insertTransaction(transaction: LaundryTransaction) {
        transactionDao.insert(transaction)
        // firestoreService.saveTransaction(transaction) // Implementasikan di FirestoreService nanti
    }

    suspend fun updateTransaction(transaction: LaundryTransaction) = transactionDao.update(transaction)
    suspend fun deleteTransaction(transaction: LaundryTransaction) = transactionDao.delete(transaction)
}