package com.example.laundry.data.model

import android.os.Parcelable
import com.google.firebase.firestore.DocumentId
import kotlinx.parcelize.Parcelize

@Parcelize
data class LaundryTransaction(
    @DocumentId val id: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val serviceType: String = "",
    val weight: Double = 0.0,
    val totalPrice: Double = 0.0,
    val status: String = STATUS_NEW,
    val pickupAddress: String = "",
    val notes: String = "",
    val imageUrl: String = "",
    val orderDate: Long = System.currentTimeMillis()
) : Parcelable {
    companion object {
        const val STATUS_NEW = "Baru"
        const val STATUS_PROCESSING = "Diproses"
        const val STATUS_FINISHED = "Selesai"
        const val STATUS_PICKED_UP = "Siap Ambil"
    }
}