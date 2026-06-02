package com.example.laundry.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.laundry.data.model.Customer
import com.example.laundry.databinding.FragmentCustomerFormBinding
import com.example.laundry.ui.viewmodel.LaundryViewModel
import kotlinx.coroutines.*
import androidx.activity.result.contract.ActivityResultContracts
import coil.load
import com.example.laundry.utils.ImageUtils
import android.util.Base64

class CustomerFormFragment : Fragment() {

    private var _binding: FragmentCustomerFormBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LaundryViewModel by viewModels()
    private var customerToEdit: Customer? = null
    private var base64Image: String = ""

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            val base64 = ImageUtils.uriToBase64(requireContext(), it)
            if (base64 != null) {
                base64Image = base64
                val imageBytes = Base64.decode(base64Image, Base64.DEFAULT)
                binding.civPhoto.load(imageBytes)
            } else {
                Toast.makeText(context, "Gagal memproses gambar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCustomerFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        customerToEdit = arguments?.getParcelable("customer")
        customerToEdit?.let {
            binding.etName.setText(it.name)
            binding.etPhone.setText(it.phoneNumber)
            binding.etAddress.setText(it.address)
            binding.btnSave.text = "Update Pelanggan"
            if (it.imageUrl.isNotEmpty()) {
                base64Image = it.imageUrl
                val imageBytes = Base64.decode(base64Image, Base64.DEFAULT)
                binding.civPhoto.load(imageBytes)
            }
        }

        binding.civPhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.btnPickLocation.setOnClickListener {
            val address = binding.etAddress.text.toString()
            val gmmIntentUri = if (address.isNotEmpty()) {
                Uri.parse("geo:0,0?q=${Uri.encode(address)}")
            } else {
                Uri.parse("geo:0,0?q=Laundry")
            }
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
                setPackage("com.google.android.apps.maps")
            }
            try {
                startActivity(mapIntent)
            } catch (e: Exception) {
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=Laundry"))
                startActivity(webIntent)
            }
        }

        binding.btnSave.setOnClickListener {
            saveWithFeedback()
        }

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }
    }

    private fun saveWithFeedback() {
        val name = binding.etName.text.toString()
        val phone = binding.etPhone.text.toString()
        val address = binding.etAddress.text.toString()

        if (name.isEmpty()) {
            Toast.makeText(context, "Nama wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnSave.isEnabled = false

        val customer = Customer(
            id = customerToEdit?.id ?: "",
            name = name,
            phoneNumber = phone,
            address = address,
            imageUrl = base64Image
        )

        GlobalScope.launch(Dispatchers.Main) {
            delay(800) 
            if (customerToEdit == null) {
                viewModel.insertCustomer(customer)
                Toast.makeText(context, "Pelanggan berhasil disimpan", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.updateCustomer(customer)
                Toast.makeText(context, "Pelanggan berhasil diperbarui", Toast.LENGTH_SHORT).show()
            }
            binding.progressBar.visibility = View.GONE
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}