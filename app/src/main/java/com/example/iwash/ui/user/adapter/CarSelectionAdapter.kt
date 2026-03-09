package com.example.iwash.ui.user.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.iwash.R
import com.example.iwash.data.local.entity.Car
import com.example.iwash.databinding.ItemCarSelectionBinding

class CarSelectionAdapter(
    private val onCarSelected: (Car) -> Unit
) : ListAdapter<Car, CarSelectionAdapter.CarViewHolder>(CarDiffCallback()) {

    private var selectedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarViewHolder {
        val binding = ItemCarSelectionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CarViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
        holder.bind(getItem(position), position == selectedPosition)
    }

    fun clearSelection() {
        val oldPosition = selectedPosition
        selectedPosition = -1
        notifyItemChanged(oldPosition)
    }

    inner class CarViewHolder(
        private val binding: ItemCarSelectionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(car: Car, isSelected: Boolean) {
            binding.apply {
                tvLicensePlate.text = car.licensePlate
                tvCarDetails.text = "${car.brand} ${car.model}"

                // Highlight selected item
                if (isSelected) {
                    root.setCardBackgroundColor(
                        ContextCompat.getColor(root.context, R.color.primary_light)
                    )
                } else {
                    root.setCardBackgroundColor(
                        ContextCompat.getColor(root.context, android.R.color.white)
                    )
                }

                root.setOnClickListener {
                    val oldPosition = selectedPosition
                    selectedPosition = bindingAdapterPosition
                    notifyItemChanged(oldPosition)
                    notifyItemChanged(selectedPosition)
                    onCarSelected(car)
                }
            }
        }
    }

    private class CarDiffCallback : DiffUtil.ItemCallback<Car>() {
        override fun areItemsTheSame(oldItem: Car, newItem: Car): Boolean {
            return oldItem.carId == newItem.carId
        }

        override fun areContentsTheSame(oldItem: Car, newItem: Car): Boolean {
            return oldItem == newItem
        }
    }
}