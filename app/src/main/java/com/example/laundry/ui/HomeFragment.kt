package com.example.laundry.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.laundry.R
import com.example.laundry.data.model.LaundryTransaction
import com.example.laundry.databinding.FragmentHomeBinding
import com.example.laundry.ui.adapter.TransactionAdapter
import com.example.laundry.ui.viewmodel.LaundryViewModel
import com.example.laundry.utils.ThemeHelper
import java.text.NumberFormat
import java.util.*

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
        
        binding.btnDarkMode.setOnClickListener {
            val nextMode = !ThemeHelper.isDarkMode(requireContext())
            ThemeHelper.setDarkMode(requireContext(), nextMode)
        }

        binding.fabAdd.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_orderFormFragment)
        }
    }

    private fun setupDashboardStats() {
        val formatter = NumberFormat.getInstance(Locale("id", "ID"))
        
        viewModel.allTransactions.observe(viewLifecycleOwner) { transactions ->
            if (transactions == null) return@observe
            
            val processing = transactions.count { it.status != "Selesai" }
            val finished = transactions.count { it.status == "Selesai" }
            
            binding.statProses.tvStatValue.text = processing.toString()
            binding.statSelesai.tvStatValue.text = finished.toString()
            
            binding.statSelesai.tvStatLabel.text = "Selesai"
            binding.statProses.tvStatLabel.text = "Aktif"

            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val startOfToday = calendar.timeInMillis
            
            val incomeToday = transactions
                .filter { it.orderDate >= startOfToday && it.status == "Selesai" }
                .sumOf { it.totalPrice }
            
            binding.tvIncomeToday.text = "Rp ${formatter.format(incomeToday.toInt())}"
        }
        
        binding.statSelesai.viewIndicator.setBackgroundResource(R.drawable.circle_indicator_green)
        binding.statProses.viewIndicator.setBackgroundResource(R.drawable.circle_indicator_blue)
    }

    private fun setupServiceMenus() {
        binding.menuCuciKering.tvServiceName.text = "Cuci Kering"
        binding.menuCuciKering.root.setOnClickListener { navigateToForm("Cuci Kering (6rb/kg)") }

        binding.menuSetrika.tvServiceName.text = "Setrika"
        binding.menuSetrika.root.setOnClickListener { navigateToForm("Setrika Aja (3rb/kg)") }

        binding.menuCuciSetrika.tvServiceName.text = "Cuci Setrika"
        binding.menuCuciSetrika.root.setOnClickListener { navigateToForm("Cuci Kering Setrika (8rb/kg)") }

        binding.menuBedCover.tvServiceName.text = "Bed Cover"
        binding.menuBedCover.root.setOnClickListener { navigateToForm("Bed Cover (20rb/pcs)") }

        binding.menuSelimut.tvServiceName.text = "Selimut"
        binding.menuSelimut.root.setOnClickListener { navigateToForm("Selimut (15rb/pcs)") }

        binding.menuSprei.tvServiceName.text = "Sprei"
        binding.menuSprei.root.setOnClickListener { navigateToForm("Sprei (5rb/pcs)") }
    }

    private fun navigateToForm(serviceName: String) {
        val bundle = Bundle().apply { putString("selectedService", serviceName) }
        findNavController().navigate(R.id.action_homeFragment_to_orderFormFragment, bundle)
    }

    private fun setupRecyclerView() {
        val adapter = TransactionAdapter(
            onItemClick = { transaction ->
                val bundle = Bundle().apply { putParcelable("transaction", transaction) }
                findNavController().navigate(R.id.action_homeFragment_to_orderDetailFragment, bundle)
            },
            onEditClick = { transaction ->
                val bundle = Bundle().apply { putParcelable("transaction", transaction) }
                findNavController().navigate(R.id.action_homeFragment_to_orderFormFragment, bundle)
            },
            onDeleteClick = { transaction ->
                showDeleteConfirmation(transaction)
            }
        )
        binding.rvActiveOrders.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())
        binding.rvActiveOrders.adapter = adapter
        viewModel.allTransactions.observe(viewLifecycleOwner) { transactions ->
            if (transactions != null) {
                val activeOrders = transactions.filter { it.status != "Selesai" }
                adapter.submitList(activeOrders) 
            }
        }
    }

    private fun showDeleteConfirmation(transaction: LaundryTransaction) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Hapus Pesanan")
            .setMessage("Apakah Anda yakin ingin menghapus pesanan #LN-${transaction.id.takeLast(5)}?")
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.deleteTransaction(transaction)
                Toast.makeText(context, "Pesanan berhasil dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}