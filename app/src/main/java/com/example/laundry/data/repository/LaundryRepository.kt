package com.example.laundry.data.repository

import androidx.lifecycle.LiveData
import com.example.laundry.data.model.Customer
import com.example.laundry.data.model.LaundryTransaction
import com.example.laundry.data.remote.FirestoreService

class LaundryRepository(
    private val firestoreService: FirestoreService
) {
    val allCustomers: LiveData<List<Customer>> = firestoreService.getAllCustomers()
    val allTransactions: LiveData<List<LaundryTransaction>> = firestoreService.getAllTransactions()

    fun insertCustomer(customer: Customer) = firestoreService.saveCustomer(customer)
    fun updateCustomer(customer: Customer) = firestoreService.saveCustomer(customer)
    fun deleteCustomer(customer: Customer) = firestoreService.deleteCustomer(customer.id)

    fun insertTransaction(transaction: LaundryTransaction) = firestoreService.saveTransaction(transaction)
    fun updateTransaction(transaction: LaundryTransaction) = firestoreService.saveTransaction(transaction)
    fun deleteTransaction(transactionId: String) = firestoreService.deleteTransaction(transactionId)
}