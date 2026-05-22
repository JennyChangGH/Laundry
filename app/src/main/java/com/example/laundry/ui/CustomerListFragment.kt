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
import com.example.laundry.databinding.FragmentCustomerListBinding
import com.example.laundry.ui.adapter.CustomerAdapter
import com.example.laundry.ui.viewmodel.LaundryViewModel

class CustomerListFragment : Fragment() {

    private var _binding: FragmentCustomerListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LaundryViewModel by viewModels()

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
                Toast.makeText(context, "Edit ${customer.name}", Toast.LENGTH_SHORT).show()
            },
            onDeleteClick = { customer ->
                viewModel.deleteCustomer(customer)
                Toast.makeText(context, "Pelanggan dihapus", Toast.LENGTH_SHORT).show()
            },
            onInstagramClick = { customer ->
                Toast.makeText(context, "Buka Instagram @${customer.name}", Toast.LENGTH_SHORT).show()
            }
        )
        
        binding.rvCustomers.adapter = adapter

        viewModel.allCustomers.observe(viewLifecycleOwner) { customers ->
            binding.tvEmpty.visibility = if (customers.isEmpty()) View.VISIBLE else View.GONE
            adapter.submitList(customers)
        }

        binding.fabAddCustomer.setOnClickListener {
            // PERBAIKAN: Gunakan ID action yang sesuai dengan nav_graph.xml
            findNavController().navigate(R.id.action_customerListFragment_to_customerFormFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}