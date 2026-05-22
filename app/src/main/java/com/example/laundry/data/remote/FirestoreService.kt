package com.example.laundry.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.example.laundry.data.model.Customer
import com.example.laundry.data.model.LaundryTransaction

class FirestoreService {
    // Gunakan lazy agar tidak crash saat startup jika Firebase belum siap
    private val db by lazy { FirebaseFirestore.getInstance() }

    fun saveCustomer(customer: Customer) {
        db.collection("customers")
            .document(customer.id.toString())
            .set(customer)
    }

    fun getTransactions(onSuccess: (List<LaundryTransaction>) -> Unit) {
        db.collection("transactions")
            .get()
            .addOnSuccessListener { result ->
                val list = result.toObjects(LaundryTransaction::class.java)
                onSuccess(list)
            }
    }
}
