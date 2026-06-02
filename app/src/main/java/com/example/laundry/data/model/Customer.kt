package com.example.laundry.data.model

import android.os.Parcelable
import com.google.firebase.firestore.DocumentId
import kotlinx.parcelize.Parcelize

@Parcelize
data class Customer(
    @DocumentId val id: String = "",
    val name: String = "",
    val phoneNumber: String = "",
    val address: String = "",
    val imageUrl: String = ""
) : Parcelable {
    override fun toString(): String = name
}