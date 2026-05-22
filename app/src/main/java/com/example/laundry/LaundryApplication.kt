package com.example.laundry

import android.app.Application
import com.google.firebase.FirebaseApp

class LaundryApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Inisialisasi Firebase secara standar
        FirebaseApp.initializeApp(this)
    }
}
