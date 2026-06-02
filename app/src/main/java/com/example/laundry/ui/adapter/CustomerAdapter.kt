package com.example.laundry.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.laundry.data.model.Customer
import com.example.laundry.databinding.ItemCustomerBinding
import android.util.Base64
import com.example.laundry.R

class CustomerAdapter(
    private val onItemClick: (Customer) -> Unit,
    private val onEditClick: (Customer) -> Unit,
    private val onDeleteClick: (Customer) -> Unit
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
        holder.bind(current, onEditClick, onDeleteClick)
    }

    class CustomerViewHolder(private val binding: ItemCustomerBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(
            customer: Customer,
            onEdit: (Customer) -> Unit,
            onDelete: (Customer) -> Unit
        ) {
            binding.tvName.text = customer.name
            binding.tvPhone.text = customer.phoneNumber
            binding.tvAddress.text = customer.address

            if (customer.imageUrl.isNotEmpty()) {
                try {
                    val imageBytes = Base64.decode(customer.imageUrl, Base64.DEFAULT)
                    binding.civPhoto.load(imageBytes)
                } catch (e: Exception) {
                    binding.civPhoto.setImageResource(R.drawable.ic_person_placeholder)
                }
            } else {
                binding.civPhoto.setImageResource(R.drawable.ic_person_placeholder)
            }
            
            binding.btnEdit.setOnClickListener { onEdit(customer) }
            binding.btnDelete.setOnClickListener { onDelete(customer) }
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