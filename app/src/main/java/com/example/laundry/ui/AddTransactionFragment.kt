package com.example.laundry.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.laundry.data.model.Customer
import com.example.laundry.data.model.LaundryTransaction
import com.example.laundry.databinding.FragmentAddTransactionBinding
import com.example.laundry.ui.viewmodel.LaundryViewModel
import java.text.NumberFormat
import java.util.*

class AddTransactionFragment : Fragment() {

    private var _binding: FragmentAddTransactionBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LaundryViewModel by viewModels()
    private var customers: List<Customer> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddTransactionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.allCustomers.observe(viewLifecycleOwner) { customerList ->
            customers = customerList
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, customers)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerCustomer.adapter = adapter
        }

        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                calculateTotal()
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        binding.etWeight.addTextChangedListener(textWatcher)
        binding.etPricePerKg.addTextChangedListener(textWatcher)

        binding.btnSaveTransaction.setOnClickListener {
            saveTransaction()
        }
    }

    private fun calculateTotal() {
        val weight = binding.etWeight.text.toString().toDoubleOrNull() ?: 0.0
        val pricePerKg = binding.etPricePerKg.text.toString().toDoubleOrNull() ?: 0.0
        val total = weight * pricePerKg
        val currencyFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        binding.tvTotalCalculated.text = "Total Harga: ${currencyFormat.format(total)}"
    }

    private fun saveTransaction() {
        val selectedCustomer = binding.spinnerCustomer.selectedItem as? Customer
        val weight = binding.etWeight.text.toString().toDoubleOrNull()
        val pricePerKg = binding.etPricePerKg.text.toString().toDoubleOrNull()

        if (selectedCustomer == null || weight == null || pricePerKg == null) {
            Toast.makeText(context, "Mohon lengkapi semua data", Toast.LENGTH_SHORT).show()
            return
        }

        // PERBAIKAN: Menyesuaikan dengan model data LaundryTransaction yang baru
        val transaction = LaundryTransaction(
            customerName = selectedCustomer.name,
            serviceType = "Cuci Reguler",
            weight = weight,
            totalPrice = weight * pricePerKg,
            status = LaundryTransaction.STATUS_NEW,
            pickupAddress = selectedCustomer.address,
            notes = ""
        )

        viewModel.insertTransaction(transaction)
        Toast.makeText(context, "Transaksi berhasil disimpan", Toast.LENGTH_SHORT).show()
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}