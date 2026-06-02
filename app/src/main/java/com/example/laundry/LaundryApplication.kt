package com.example.laundry

import android.app.Application
import com.google.firebase.FirebaseApp

class LaundryApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Firebase akan diinisialisasi secara otomatis oleh plugin google-services
    }
}
