package com.example.laundry.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.laundry.data.model.LaundryTransaction
import com.example.laundry.databinding.ItemActiveOrderBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class TransactionAdapter(
    private val onItemClick: (LaundryTransaction) -> Unit
) : ListAdapter<LaundryTransaction, TransactionAdapter.TransactionViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        return TransactionViewHolder(
            ItemActiveOrderBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val current = getItem(position)
        holder.itemView.setOnClickListener { onItemClick(current) }
        holder.bind(current)
    }

    class TransactionViewHolder(private val binding: ItemActiveOrderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(transaction: LaundryTransaction) {
            val formatter = NumberFormat.getInstance(Locale("id", "ID"))
            val timeFormatter = SimpleDateFormat("HH:mm", Locale("id", "ID"))
            val dateFormatter = SimpleDateFormat("dd MMM", Locale("id", "ID"))
            
            binding.tvOrderId.text = "#LN-${transaction.id}"
            binding.tvCustomerName.text = transaction.customerName
            
            // Logika penentuan satuan (Kg atau Pcs)
            val unit = if (transaction.serviceType.lowercase().contains("pcs")) "Pcs" else "Kg"
            val serviceNameOnly = transaction.serviceType.split(" (")[0]
            binding.tvOrderService.text = "$serviceNameOnly · ${transaction.weight} $unit"
            
            binding.tvStatusBadge.text = transaction.status
            binding.tvOrderPrice.text = formatter.format(transaction.totalPrice.toInt())
            
            // Format waktu: Tanggal dan Jam
            val date = Date(transaction.orderDate)
            binding.tvOrderTime.text = "${dateFormatter.format(date)}, ${timeFormatter.format(date)}"
            
            // Tombol aksi
            binding.btnEdit.setOnClickListener { /* Fitur Edit */ }
            binding.btnDelete.setOnClickListener { /* Fitur Delete */ }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<LaundryTransaction>() {
            override fun areItemsTheSame(oldItem: LaundryTransaction, newItem: LaundryTransaction): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: LaundryTransaction, newItem: LaundryTransaction): Boolean {
                return oldItem == newItem
            }
        }
    }
}
