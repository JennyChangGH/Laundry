package com.example.laundry.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.laundry.data.model.Customer
import com.example.laundry.databinding.ItemCustomerBinding

class CustomerAdapter(
    private val onItemClick: (Customer) -> Unit,
    private val onEditClick: (Customer) -> Unit,
    private val onDeleteClick: (Customer) -> Unit,
    private val onInstagramClick: (Customer) -> Unit
) : ListAdapter<Customer, CustomerAdapter.CustomerViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomerViewHolder {
        return CustomerViewHolder(
            ItemCustomerBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: CustomerViewHolder, position: Int) {
        val current = getItem(position)
        holder.itemView.setOnClickListener { onItemClick(current) }
        holder.bind(current, onEditClick, onDeleteClick, onInstagramClick)
    }

    class CustomerViewHolder(private val binding: ItemCustomerBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(
            customer: Customer,
            onEdit: (Customer) -> Unit,
            onDelete: (Customer) -> Unit,
            onInstagram: (Customer) -> Unit
        ) {
            binding.tvName.text = customer.name
            binding.tvPhone.text = customer.phoneNumber
            binding.tvAddress.text = customer.address
            
            // Generate dummy instagram dari nama
            binding.tvInstagram.text = "@${customer.name.lowercase().replace(" ", "_")}"

            // Hubungkan tombol aksi dengan listener
            binding.btnEdit.setOnClickListener { onEdit(customer) }
            binding.btnDelete.setOnClickListener { onDelete(customer) }
            binding.btnInstagram.setOnClickListener { onInstagram(customer) }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<Customer>() {
            override fun areItemsTheSame(oldItem: Customer, newItem: Customer): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: Customer, newItem: Customer): Boolean {
                return oldItem == newItem
            }
        }
    }
}