package com.example.laundry.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.laundry.R
import com.example.laundry.data.model.Customer
import com.example.laundry.databinding.FragmentCustomerListBinding
import com.example.laundry.ui.adapter.CustomerAdapter
import com.example.laundry.ui.viewmodel.LaundryViewModel

class CustomerListFragment : Fragment() {

    private var _binding: FragmentCustomerListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LaundryViewModel by viewModels()
    private var allCustomersList = listOf<Customer>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCustomerListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = CustomerAdapter(
            onItemClick = { customer ->
                // Navigasi ke detail pelanggan jika diperlukan
            },
            onEditClick = { customer ->
                val bundle = Bundle().apply { putParcelable("customer", customer) }
                findNavController().navigate(R.id.action_customerListFragment_to_customerFormFragment, bundle)
            },
            onDeleteClick = { customer ->
                showDeleteConfirmation(customer)
            }
        )
        
        binding.rvCustomers.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCustomers.adapter = adapter

        viewModel.allCustomers.observe(viewLifecycleOwner) { customers ->
            allCustomersList = customers ?: emptyList()
            filterList(binding.etSearch.text.toString(), adapter)
        }

        binding.etSearch.addTextChangedListener { s ->
            filterList(s.toString(), adapter)
        }

        binding.fabAddCustomer.setOnClickListener {
            findNavController().navigate(R.id.action_customerListFragment_to_customerFormFragment)
        }
    }

    private fun showDeleteConfirmation(customer: Customer) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Hapus Pelanggan")
            .setMessage("Apakah Anda yakin ingin menghapus pelanggan ${customer.name}?")
            .setPositiveButton("Hapus") { _, _ ->
                checkAndReportDeletion(customer)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun checkAndReportDeletion(customer: Customer) {
        val activeOrders = viewModel.allTransactions.value?.filter { 
            it.customerName == customer.name && it.status != "Selesai"
        } ?: emptyList()

        if (activeOrders.isNotEmpty()) {
            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Gagal Menghapus")
                .setMessage("Pelanggan ${customer.name} tidak bisa dihapus karena masih memiliki ${activeOrders.size} pesanan yang belum selesai.")
                .setPositiveButton("OK", null)
                .show()
        } else {
            viewModel.deleteCustomer(customer)
            Toast.makeText(context, "Pelanggan ${customer.name} berhasil dihapus", Toast.LENGTH_SHORT).show()
        }
    }

    private fun filterList(query: String, adapter: CustomerAdapter) {
        val filteredList = if (query.isEmpty()) {
            allCustomersList
        } else {
            allCustomersList.filter { 
                it.name.contains(query, ignoreCase = true) || 
                it.phoneNumber.contains(query) 
            }
        }
        binding.tvEmpty.visibility = if (filteredList.isEmpty()) View.VISIBLE else View.GONE
        adapter.submitList(filteredList)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}