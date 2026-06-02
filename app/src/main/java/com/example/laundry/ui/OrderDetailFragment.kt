package com.example.laundry.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import coil.load
import com.example.laundry.R
import com.example.laundry.data.model.LaundryTransaction
import com.example.laundry.databinding.FragmentOrderDetailBinding
import com.example.laundry.ui.viewmodel.LaundryViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class OrderDetailFragment : Fragment() {

    private var _binding: FragmentOrderDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LaundryViewModel by viewModels()
    private var currentTransaction: LaundryTransaction? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentTransaction = arguments?.getParcelable<LaundryTransaction>("transaction")
        currentTransaction?.let { trans ->
            displayDetails(trans)
            setupStepper(trans.status)
            
            binding.tvStatus.setOnClickListener {
                showStatusUpdateDialog(trans)
            }

            binding.btnOpenMaps.setOnClickListener {
                if (trans.pickupAddress.isNotEmpty()) {
                    val query = Uri.encode(trans.pickupAddress)
                    val gmmIntentUri = Uri.parse("geo:0,0?q=$query")
                    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                    mapIntent.setPackage("com.google.android.apps.maps")
                    try {
                        startActivity(mapIntent)
                    } catch (e: Exception) {
                        val webIntent = Intent(Intent.ACTION_VIEW, 
                            Uri.parse("https://www.google.com/maps/search/?api=1&query=$query"))
                        startActivity(webIntent)
                    }
                } else {
                    Toast.makeText(context, "Alamat tidak tersedia", Toast.LENGTH_SHORT).show()
                }
            }

            binding.btnWhatsApp.setOnClickListener { sendWhatsAppNotification(trans) }
            binding.btnShareReceipt.setOnClickListener { shareReceipt(trans) }
        }

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }
    }

    private fun showStatusUpdateDialog(transaction: LaundryTransaction) {
        val statuses = arrayOf("Baru", "Proses", "Siap Ambil", "Selesai")
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Update Status Pesanan")
            .setItems(statuses) { _, which ->
                val newStatus = statuses[which]
                val updatedTrans = transaction.copy(status = newStatus)
                viewModel.updateTransaction(updatedTrans)
                displayDetails(updatedTrans)
                setupStepper(newStatus)
                Toast.makeText(context, "Status diperbarui ke $newStatus", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun setupStepper(status: String) {
        binding.stepBaru.setBackgroundResource(R.drawable.circle_indicator_gray)
        binding.stepProses.setBackgroundResource(R.drawable.circle_indicator_gray)
        binding.stepSiap.setBackgroundResource(R.drawable.circle_indicator_gray)
        binding.stepSelesai.setBackgroundResource(R.drawable.circle_indicator_gray)

        when (status) {
            "Baru" -> {
                binding.stepBaru.setBackgroundResource(R.drawable.circle_indicator_blue)
            }
            "Proses", "Diproses" -> {
                binding.stepBaru.setBackgroundResource(R.drawable.circle_indicator_green)
                binding.stepProses.setBackgroundResource(R.drawable.circle_indicator_blue)
            }
            "Siap Ambil", "Siap" -> {
                binding.stepBaru.setBackgroundResource(R.drawable.circle_indicator_green)
                binding.stepProses.setBackgroundResource(R.drawable.circle_indicator_green)
                binding.stepSiap.setBackgroundResource(R.drawable.circle_indicator_blue)
            }
            "Selesai" -> {
                binding.stepBaru.setBackgroundResource(R.drawable.circle_indicator_green)
                binding.stepProses.setBackgroundResource(R.drawable.circle_indicator_green)
                binding.stepSiap.setBackgroundResource(R.drawable.circle_indicator_green)
                binding.stepSelesai.setBackgroundResource(R.drawable.circle_indicator_green)
            }
        }
    }

    private fun shareReceipt(transaction: LaundryTransaction) {
        val formatter = NumberFormat.getInstance(Locale("id", "ID"))
        val price = formatter.format(transaction.totalPrice.toInt())
        val date = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(transaction.orderDate))
        val unit = if (transaction.serviceType.lowercase().contains("pcs")) "Pcs" else "Kg"

        val receiptText = """
            ===========================
                  LAUNDRY NOW STRUK
            ===========================
            ID Pesanan : #LN-${transaction.id.takeLast(5)}
            Tanggal    : $date
            Pelanggan  : ${transaction.customerName}
            ---------------------------
            Layanan    : ${transaction.serviceType}
            Berat/Jml  : ${transaction.weight} $unit
            Status     : ${transaction.status}
            ---------------------------
            TOTAL      : Rp $price
            ===========================
        """.trimIndent()

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, receiptText)
        }
        startActivity(Intent.createChooser(shareIntent, "Bagikan Struk Melalui"))
    }

    private fun sendWhatsAppNotification(transaction: LaundryTransaction) {
        val phone = transaction.customerPhone
        if (phone.isEmpty()) {
            Toast.makeText(context, "Nomor telepon tidak tersedia", Toast.LENGTH_SHORT).show()
            return
        }
        var formattedPhone = phone.replace("+", "").replace(" ", "").replace("-", "")
        if (formattedPhone.startsWith("0")) formattedPhone = "62" + formattedPhone.substring(1)

        val message = "Halo Kak ${transaction.customerName}, pesanan *#LN-${transaction.id.takeLast(5)}* saat ini berstatus: *${transaction.status}*."
        val uri = Uri.parse("https://api.whatsapp.com/send?phone=$formattedPhone&text=${Uri.encode(message)}")
        startActivity(Intent(Intent.ACTION_VIEW, uri))
    }

    private fun displayDetails(transaction: LaundryTransaction) {
        val formatter = NumberFormat.getInstance(Locale("id", "ID"))
        val unit = if (transaction.serviceType.lowercase().contains("pcs")) "Pcs" else "Kg"
        binding.apply {
            tvStatus.text = transaction.status
            tvCustomerName.text = transaction.customerName
            tvService.text = transaction.serviceType
            tvWeight.text = "${transaction.weight} $unit"
            tvPrice.text = "Rp ${formatter.format(transaction.totalPrice.toInt())}"
            tvAddress.text = transaction.pickupAddress
            tvNotes.text = transaction.notes
            if (transaction.imageUrl.isNotEmpty()) {
                try {
                    val imageBytes = Base64.decode(transaction.imageUrl, Base64.DEFAULT)
                    ivOrderImage.load(imageBytes) 
                } catch (e: Exception) {}
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}