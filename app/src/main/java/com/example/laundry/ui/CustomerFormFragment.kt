package com.example.laundry.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.laundry.databinding.FragmentCustomerFormBinding

class CustomerFormFragment : Fragment() {

    private var _binding: FragmentCustomerFormBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCustomerFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString()
            if (name.isEmpty()) {
                Toast.makeText(context, "Nama wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Logic simpan ke Database (Room) bisa ditambahkan di sini via ViewModel
            Toast.makeText(context, "Pelanggan berhasil disimpan", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.civPhoto.setOnClickListener {
            Toast.makeText(context, "Fitur unggah foto akan segera hadir", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}