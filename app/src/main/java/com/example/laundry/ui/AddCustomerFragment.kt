package com.example.laundry.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.laundry.data.model.Customer
import com.example.laundry.databinding.FragmentAddCustomerBinding
import com.example.laundry.ui.viewmodel.LaundryViewModel

class AddCustomerFragment : Fragment() {

    private var _binding: FragmentAddCustomerBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LaundryViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddCustomerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString()
            val phone = binding.etPhone.text.toString()
            val address = binding.etAddress.text.toString()

            if (name.isBlank() || phone.isBlank()) {
                Toast.makeText(context, "Nama dan No Telepon harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val customer = Customer(name = name, phoneNumber = phone, address = address)
            viewModel.insertCustomer(customer)
            Toast.makeText(context, "Pelanggan berhasil disimpan", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}