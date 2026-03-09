package com.example.iwash.ui.user.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.iwash.data.local.entity.Service
import com.example.iwash.databinding.ItemServiceSelectionBinding

class ServiceSelectionAdapter(
    private val onServiceChecked: (Service, Boolean) -> Unit
) : ListAdapter<Service, ServiceSelectionAdapter.ServiceViewHolder>(ServiceDiffCallback()) {

    private val selectedServices = mutableSetOf<Int>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServiceViewHolder {
        val binding = ItemServiceSelectionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ServiceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ServiceViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    fun clearSelection() {
        selectedServices.clear()
        notifyDataSetChanged()
    }

    inner class ServiceViewHolder(
        private val binding: ItemServiceSelectionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(service: Service) {
            binding.apply {
                cbService.text = service.serviceName
                tvServiceDescription.text = service.description
                tvServicePrice.text = "${service.price} บาท"
                tvServiceDuration.text = "${service.durationMinutes} นาที"

                cbService.isChecked = selectedServices.contains(service.serviceId)

                cbService.setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        selectedServices.add(service.serviceId)
                    } else {
                        selectedServices.remove(service.serviceId)
                    }
                    onServiceChecked(service, isChecked)
                }
            }
        }
    }

    private class ServiceDiffCallback : DiffUtil.ItemCallback<Service>() {
        override fun areItemsTheSame(oldItem: Service, newItem: Service): Boolean {
            return oldItem.serviceId == newItem.serviceId
        }

        override fun areContentsTheSame(oldItem: Service, newItem: Service): Boolean {
            return oldItem == newItem
        }
    }
}