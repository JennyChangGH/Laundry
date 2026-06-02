package com.example.laundry.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.laundry.R
import com.example.laundry.data.model.LaundryTransaction
import com.example.laundry.databinding.FragmentOrderListBinding
import com.example.laundry.ui.adapter.TransactionAdapter
import com.example.laundry.ui.viewmodel.LaundryViewModel

class OrderListFragment : Fragment() {
    private var _binding: FragmentOrderListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LaundryViewModel by viewModels()
    private var allTransactionsList = listOf<LaundryTransaction>()
    private var currentFilterStatus = "Semua"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentOrderListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = TransactionAdapter(
            onItemClick = { transaction ->
                val bundle = Bundle().apply { putParcelable("transaction", transaction) }
                findNavController().navigate(R.id.action_orderListFragment_to_orderDetailFragment, bundle)
            },
            onEditClick = { transaction ->
                val bundle = Bundle().apply { putParcelable("transaction", transaction) }
                findNavController().navigate(R.id.action_orderListFragment_to_orderFormFragment, bundle)
            },
            onDeleteClick = { transaction -> showDeleteConfirmation(transaction) }
        )

        binding.rvOrders.adapter = adapter

        viewModel.allTransactions.observe(viewLifecycleOwner) { transactions ->
            allTransactionsList = transactions ?: emptyList()
            applyFilters(adapter)
        }

        binding.etSearch.addTextChangedListener { applyFilters(adapter) }

        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            currentFilterStatus = when (checkedIds.firstOrNull()) {
                R.id.chipNew -> "Baru"
                R.id.chipProcess -> "Proses"
                R.id.chipReady -> "Siap Ambil"
                R.id.chipDone -> "Selesai"
                else -> "Semua"
            }
            applyFilters(adapter)
        }

        binding.fabAddOrder.setOnClickListener {
            findNavController().navigate(R.id.action_orderListFragment_to_orderFormFragment)
        }
    }

    private fun applyFilters(adapter: TransactionAdapter) {
        val query = binding.etSearch.text.toString()
        val filtered = allTransactionsList.filter { trans ->
            // Filter 1: Status (Chips)
            val matchesStatus = currentFilterStatus == "Semua" || trans.status == currentFilterStatus
            
            // Filter 2: Search (Query)
            val matchesSearch = trans.customerName.contains(query, ignoreCase = true) ||
                               trans.id.contains(query, ignoreCase = true) ||
                               trans.serviceType.contains(query, ignoreCase = true)
            
            matchesStatus && matchesSearch
        }
        binding.emptyState.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        adapter.submitList(filtered)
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
