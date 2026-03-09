package com.example.iwash.ui.manager.adapter

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.iwash.data.remote.model.EmployeeResponse
import com.example.iwash.databinding.ItemEmployeeManageBinding

class EmployeeManageAdapter(
    private val onEditClick: (EmployeeResponse) -> Unit,
    private val onDeleteClick: (EmployeeResponse) -> Unit
) : ListAdapter<EmployeeResponse, EmployeeManageAdapter.EmployeeViewHolder>(EmployeeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EmployeeViewHolder {
        val binding = ItemEmployeeManageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EmployeeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EmployeeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class EmployeeViewHolder(
        private val binding: ItemEmployeeManageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(employee: EmployeeResponse) {
            binding.apply {
                tvEmployeeName.text = employee.full_name
                tvEmployeePosition.text = employee.position
                tvEmployeePhone.text = employee.phone

                // Avatar initial
                if (employee.full_name.isNotEmpty()) {
                    tvEmployeeInitial.text = employee.full_name.first().toString()
                }

                // Status badge
                val isActive = employee.status == "Active"
                tvEmployeeStatus.text = if (isActive) "Active" else "Inactive"
                val bgColor = if (isActive) 0xFFC8E6C9.toInt() else 0xFFFFCDD2.toInt()
                val textColor = if (isActive) 0xFF2E7D32.toInt() else 0xFFC62828.toInt()
                tvEmployeeStatus.setTextColor(textColor)
                val bgDrawable = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 16f
                    setColor(bgColor)
                }
                tvEmployeeStatus.background = bgDrawable

                btnEditEmployee.setOnClickListener { onEditClick(employee) }
                btnDeleteEmployee.setOnClickListener { onDeleteClick(employee) }
            }
        }
    }

    private class EmployeeDiffCallback : DiffUtil.ItemCallback<EmployeeResponse>() {
        override fun areItemsTheSame(oldItem: EmployeeResponse, newItem: EmployeeResponse): Boolean {
            return oldItem.employee_id == newItem.employee_id
        }

        override fun areContentsTheSame(oldItem: EmployeeResponse, newItem: EmployeeResponse): Boolean {
            return oldItem == newItem
        }
    }
}
