package com.example.laundry.ui

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import coil.load
import com.example.laundry.data.model.LaundryTransaction
import com.example.laundry.databinding.FragmentOrderFormBinding
import com.example.laundry.ui.viewmodel.LaundryViewModel
import com.example.laundry.utils.ImageUtils
import java.text.NumberFormat
import java.util.Locale
import android.util.Base64
import android.content.Intent

class OrderFormFragment : Fragment() {

    private var _binding: FragmentOrderFormBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LaundryViewModel by viewModels()
    private var transactionToEdit: LaundryTransaction? = null
    private var base64Image: String = ""
    private var selectedCustomerPhone: String = ""

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            val base64 = ImageUtils.uriToBase64(requireContext(), it)
            if (base64 != null) {
                base64Image = base64
                val imageBytes = Base64.decode(base64Image, Base64.DEFAULT)
                binding.ivSelectedPhoto.load(imageBytes)
                binding.ivSelectedPhoto.visibility = View.VISIBLE
                binding.layoutPhotoPlaceholder.visibility = View.GONE
            } else {
                Toast.makeText(context, "Gagal memproses gambar", Toast.LENGTH_SHORT).show()
            }
        }
    }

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
        setupCustomerSelection()
        
        transactionToEdit = arguments?.getParcelable("transaction")
        transactionToEdit?.let {
            binding.actvCustomerName.setText(it.customerName, false)
            binding.actvService.setText(it.serviceType, false)
            binding.etWeight.setText(it.weight.toString())
            binding.actvStatus.setText(it.status, false)
            binding.etAddress.setText(it.pickupAddress)
            binding.etNotes.setText(it.notes)
            selectedCustomerPhone = it.customerPhone
            binding.btnSave.text = "UPDATE PESANAN"
            
            if (it.imageUrl.isNotEmpty()) {
                base64Image = it.imageUrl
                val imageBytes = Base64.decode(base64Image, Base64.DEFAULT)
                binding.ivSelectedPhoto.load(imageBytes)
                binding.ivSelectedPhoto.visibility = View.VISIBLE
                binding.layoutPhotoPlaceholder.visibility = View.GONE
            }
            
            updateUnitHint()
            calculateTotal()
        }

        binding.btnUploadPhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.btnPickLocation.setOnClickListener {
            val address = binding.etAddress.text.toString()
            val gmmIntentUri = if (address.isNotEmpty()) {
                Uri.parse("geo:0,0?q=${Uri.encode(address)}")
            } else {
                Uri.parse("geo:0,0?q=Laundry")
            }
            
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")
            
            try {
                startActivity(mapIntent)
                Toast.makeText(context, "Cari lokasi pelanggan di Maps dan salin alamatnya", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=Laundry"))
                startActivity(webIntent)
            }
        }

        binding.actvService.setOnItemClickListener { _, _, _, _ -> 
            updateUnitHint()
            calculateTotal() 
        }
        binding.etWeight.addTextChangedListener { calculateTotal() }

        binding.btnSave.setOnClickListener { 
            saveOrder()
        }
        binding.btnCancel.setOnClickListener { findNavController().navigateUp() }
        
        arguments?.getString("selectedService")?.let { serviceName ->
            binding.actvService.setText(serviceName, false)
            updateUnitHint()
            calculateTotal()
        }
    }

    private fun setupCustomerSelection() {
        viewModel.allCustomers.observe(viewLifecycleOwner) { customers ->
            if (customers == null) return@observe
            val sortedCustomers = customers.sortedBy { it.name }
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, sortedCustomers)
            binding.actvCustomerName.setAdapter(adapter)
            binding.actvCustomerName.threshold = 1
            
            binding.actvCustomerName.setOnItemClickListener { _, _, _, _ ->
                val selectedName = binding.actvCustomerName.text.toString()
                val selectedCustomer = sortedCustomers.find { it.name == selectedName }
                selectedCustomer?.let {
                    binding.etAddress.setText(it.address)
                    selectedCustomerPhone = it.phoneNumber
                }
            }
        }
    }

    private fun setupDropdowns() {
        val adapterService = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, servicePrices.keys.toList())
        binding.actvService.setAdapter(adapterService)

        val statuses = arrayOf("Baru", "Proses", "Siap Ambil", "Selesai")
        binding.actvStatus.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, statuses))
        if (transactionToEdit == null) {
            binding.actvStatus.setText("Baru", false)
        }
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
        val name = binding.actvCustomerName.text.toString()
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
            id = transactionToEdit?.id ?: "",
            customerName = name,
            customerPhone = selectedCustomerPhone,
            serviceType = service,
            weight = weight,
            totalPrice = price,
            status = binding.actvStatus.text.toString(),
            pickupAddress = binding.etAddress.text.toString(),
            notes = binding.etNotes.text.toString(),
            imageUrl = base64Image,
            orderDate = transactionToEdit?.orderDate ?: System.currentTimeMillis()
        )

        if (transactionToEdit == null) {
            viewModel.insertTransaction(transaction)
            Toast.makeText(context, "Pesanan Berhasil Disimpan", Toast.LENGTH_SHORT).show()
        } else {
            viewModel.updateTransaction(transaction)
            Toast.makeText(context, "Pesanan Berhasil Diperbarui", Toast.LENGTH_SHORT).show()
        }
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}