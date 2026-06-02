package com.example.laundry.data.remote

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.laundry.data.model.Customer
import com.example.laundry.data.model.LaundryTransaction
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class FirestoreService {
    private val db = FirebaseFirestore.getInstance()
    private val customersCollection = db.collection("customers")
    private val transactionsCollection = db.collection("transactions")

    fun getAllCustomers(): LiveData<List<Customer>> {
        val liveData = MutableLiveData<List<Customer>>()
        customersCollection.orderBy("name", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Log.e("FirestoreService", "Listen customers failed.", e)
                    return@addSnapshotListener
                }
                val customers = snapshot?.toObjects(Customer::class.java) ?: emptyList()
                liveData.value = customers
            }
        return liveData
    }

    fun getAllTransactions(): LiveData<List<LaundryTransaction>> {
        val liveData = MutableLiveData<List<LaundryTransaction>>()
        transactionsCollection.orderBy("orderDate", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Log.e("FirestoreService", "Listen transactions failed.", e)
                    return@addSnapshotListener
                }
                val transactions = snapshot?.toObjects(LaundryTransaction::class.java) ?: emptyList()
                liveData.value = transactions
            }
        return liveData
    }

    fun saveCustomer(customer: Customer) {
        val docRef = if (customer.id.isEmpty()) {
            customersCollection.document()
        } else {
            customersCollection.document(customer.id)
        }
        docRef.set(customer)
    }

    fun deleteCustomer(customerId: String) {
        if (customerId.isNotEmpty()) {
            customersCollection.document(customerId).delete()
        }
    }

    fun saveTransaction(transaction: LaundryTransaction) {
        val docRef = if (transaction.id.isEmpty()) {
            transactionsCollection.document()
        } else {
            transactionsCollection.document(transaction.id)
        }
        docRef.set(transaction)
            .addOnSuccessListener { Log.d("FirestoreService", "Transaction saved!") }
            .addOnFailureListener { e -> Log.e("FirestoreService", "Save failed", e) }
    }

    fun deleteTransaction(transactionId: String) {
        if (transactionId.isNotEmpty()) {
            transactionsCollection.document(transactionId).delete()
        }
    }
}