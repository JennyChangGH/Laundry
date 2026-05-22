package com.example.laundry.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.laundry.R
import com.example.laundry.databinding.FragmentHomeBinding
import com.example.laundry.ui.adapter.TransactionAdapter
import com.example.laundry.ui.viewmodel.LaundryViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LaundryViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupDashboardStats()
        setupServiceMenus()
        setupRecyclerView()
        
        binding.btnNotification.setOnClickListener { /* Fitur Notifikasi */ }

        // Fungsi tombol + (FAB) agar tetap melayang dan bisa diklik
        binding.fabAdd.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_orderFormFragment)
        }
    }

    private fun setupDashboardStats() {
        viewModel.allTransactions.observe(viewLifecycleOwner) { transactions ->
            if (transactions == null) return@observe
            
            val processing = transactions.count { it.status == "Proses" || it.status == "Baru" }
            val finished = transactions.count { it.status == "Selesai" || it.status == "Siap Ambil" }
            
            binding.statProses.tvStatValue.text = processing.toString()
            binding.statSelesai.tvStatValue.text = finished.toString()
            binding.statRating.tvStatValue.text = "4.9"
            
            binding.statSelesai.tvStatLabel.text = "Selesai"
            binding.statRating.tvStatLabel.text = "Rating"
        }
        
        binding.statSelesai.viewIndicator.setBackgroundResource(R.drawable.circle_indicator_green)
        binding.statRating.viewIndicator.setBackgroundResource(R.drawable.circle_indicator_blue)
    }

    private fun setupServiceMenus() {
        // Daftar menu layanan sesuai ID yang ada di fragment_home.xml
        val menus = listOf(
            binding.menuCuci.root,
            binding.menuKering.root,
            binding.menuSetrika.root,
            binding.menuExpress.root
        )

        menus.forEach { menu ->
            menu.setOnClickListener {
                findNavController().navigate(R.id.action_homeFragment_to_orderFormFragment)
            }
        }
    }

    private fun setupRecyclerView() {
        val adapter = TransactionAdapter { 
            findNavController().navigate(R.id.action_homeFragment_to_orderDetailFragment)
        }
        binding.rvActiveOrders.adapter = adapter
        viewModel.allTransactions.observe(viewLifecycleOwner) { 
            if (it != null) adapter.submitList(it) 
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
