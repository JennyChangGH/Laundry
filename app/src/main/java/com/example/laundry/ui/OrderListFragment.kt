package com.example.laundry.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.laundry.R
import com.example.laundry.databinding.FragmentOrderListBinding
import com.example.laundry.ui.adapter.TransactionAdapter
import com.example.laundry.ui.viewmodel.LaundryViewModel

class OrderListFragment : Fragment() {
    private var _binding: FragmentOrderListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LaundryViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentOrderListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = TransactionAdapter { transaction ->
            // Navigasi ke detail atau edit jika perlu
        }

        binding.rvOrders.adapter = adapter

        viewModel.allTransactions.observe(viewLifecycleOwner) { transactions ->
            binding.emptyState.visibility = if (transactions.isEmpty()) View.VISIBLE else View.GONE
            adapter.submitList(transactions)
        }

        binding.fabAddOrder.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_orderFormFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
