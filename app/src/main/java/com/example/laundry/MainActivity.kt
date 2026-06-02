package com.example.laundry

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.laundry.databinding.ActivityMainBinding
import com.example.laundry.utils.ThemeHelper

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        // Terapkan tema sebelum super.onCreate
        ThemeHelper.applyTheme(this)

        super.onCreate(savedInstanceState)
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Gunakan post untuk memastikan View sudah terpasang sepenuhnya sebelum inisialisasi NavHost
        binding.root.post {
            setupNavigation()
        }
    }

    private fun setupNavigation() {
        try {
            val navHostFragment = supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
            val navController = navHostFragment?.navController

            if (navController != null) {
                binding.bottomNavigation.setupWithNavController(navController)

                navController.addOnDestinationChangedListener { _, destination, _ ->
                    when (destination.id) {
                        R.id.loginFragment, 
                        R.id.registerFragment,
                        R.id.orderFormFragment,
                        R.id.customerFormFragment,
                        R.id.orderDetailFragment -> {
                            binding.bottomNavigation.visibility = View.GONE
                        }
                        else -> {
                            binding.bottomNavigation.visibility = View.VISIBLE
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
