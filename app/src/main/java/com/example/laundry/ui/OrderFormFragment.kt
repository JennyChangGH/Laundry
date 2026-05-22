package com.example.laundry.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.laundry.data.model.LaundryTransaction
import com.example.laundry.databinding.FragmentOrderFormBinding
import com.example.laundry.ui.viewmodel.LaundryViewModel
import java.text.NumberFormat
import java.util.Locale

class OrderFormFragment : Fragment() {

    private var _binding: FragmentOrderFormBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LaundryViewModel by viewModels()

    // Daftar Harga Berdasarkan Satuan
    private val servicePrices = mapOf(
        "Cuci Kering (6rb/kg)" to 6000.0,
        "Setrika Aja (3rb/kg)" to 3000.0,
        "Cuci Kering Setrika (8rb/kg)" to 8000.0,
        "Bed Cover (20rb/pcs)" to 20000.0,
        "Selimut (15rb/pcs)" to 15000.0,
        "Sprei (5rb/pcs)" to 5000.0
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentOrderFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupDropdowns()
        
        // Listener Hitung Otomatis
        binding.actvService.setOnItemClickListener { _, _, _, _ -> 
            updateUnitHint()
            calculateTotal() 
        }
        binding.etWeight.addTextChangedListener { calculateTotal() }

        binding.btnSave.setOnClickListener { saveOrder() }
        binding.btnCancel.setOnClickListener { findNavController().navigateUp() }
        
        // Terima data jika dilempar dari Home (klik menu layanan)
        arguments?.getString("selectedService")?.let { serviceName ->
            binding.actvService.setText(serviceName, false)
            updateUnitHint()
            calculateTotal()
        }
    }

    private fun setupDropdowns() {
        val adapterService = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, servicePrices.keys.toList())
        binding.actvService.setAdapter(adapterService)

        val statuses = arrayOf("Baru", "Proses", "Siap Ambil", "Selesai")
        binding.actvStatus.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, statuses))
        binding.actvStatus.setText("Baru", false)
    }

    private fun updateUnitHint() {
        val selectedService = binding.actvService.text.toString()
        if (selectedService.contains("/kg")) {
            binding.tilWeight.hint = "Berat (Kg)"
        } else if (selectedService.contains("/pcs")) {
            binding.tilWeight.hint = "Jumlah (Pcs)"
        } else {
            binding.tilWeight.hint = "Jumlah"
        }
    }

    private fun calculateTotal() {
        val selectedService = binding.actvService.text.toString()
        val amount = binding.etWeight.text.toString().toDoubleOrNull() ?: 0.0
        val pricePerUnit = servicePrices[selectedService] ?: 0.0
        
        val total = amount * pricePerUnit
        if (total > 0) {
            val formatter = NumberFormat.getInstance(Locale("id", "ID"))
            binding.etPrice.setText(formatter.format(total.toInt()))
        } else {
            binding.etPrice.setText("")
        }
    }

    private fun saveOrder() {
        val name = binding.etCustomerName.text.toString()
        val service = binding.actvService.text.toString()
        val weightStr = binding.etWeight.text.toString()
        val priceStr = binding.etPrice.text.toString().replace(".", "").replace(",", "")

        if (name.isEmpty() || service.isEmpty() || weightStr.isEmpty()) {
            Toast.makeText(context, "Mohon lengkapi data pesanan", Toast.LENGTH_SHORT).show()
            return
        }

        val weight = weightStr.toDoubleOrNull() ?: 0.0
        val price = priceStr.toDoubleOrNull() ?: 0.0

        val transaction = LaundryTransaction(
            customerName = name,
            serviceType = service,
            weight = weight,
            totalPrice = price,
            status = binding.actvStatus.text.toString(),
            pickupAddress = binding.etAddress.text.toString(),
            notes = binding.etNotes.text.toString()
        )

        viewModel.insertTransaction(transaction)
        Toast.makeText(context, "Pesanan Berhasil Disimpan", Toast.LENGTH_SHORT).show()
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
