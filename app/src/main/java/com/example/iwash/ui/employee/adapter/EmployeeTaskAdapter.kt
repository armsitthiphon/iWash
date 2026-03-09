package com.example.iwash.ui.employee.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.iwash.data.local.entity.Booking
import com.example.iwash.databinding.ItemEmployeeTaskBinding
import com.example.iwash.util.Constants
import java.text.SimpleDateFormat
import java.util.*

class EmployeeTaskAdapter(
    private val onSelectTask: (Booking) -> Unit
) : ListAdapter<Booking, EmployeeTaskAdapter.TaskViewHolder>(BookingDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemEmployeeTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(
        private val binding: ItemEmployeeTaskBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(booking: Booking) {
            binding.apply {
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("th", "TH"))
                tvTaskId.text = "งาน #${booking.bookingId}"
                tvTaskDate.text = "${sdf.format(Date(booking.bookingDate))} ${booking.bookingTime}"
                tvTaskStatus.text = when (booking.status.lowercase()) {
                    "pending" -> "รอดำเนินการ"
                    "confirmed" -> "ยืนยัน"
                    "washing" -> "ล้างอยู่"
                    "in_progress" -> "กำลังซัก"
                    "completed" -> "เสร็จสิ้น"
                    else -> booking.status.ifEmpty { "รอดำเนินการ" }
                }

                // แสดงปุ่ม "เลือก" เฉพาะเมื่อสถานะเป็น "รอดำเนินการ"
                if (booking.status == Constants.STATUS_PENDING) {
                    btnSelectTask.visibility = View.VISIBLE
                } else {
                    btnSelectTask.visibility = View.GONE
                }

                btnSelectTask.setOnClickListener {
                    onSelectTask(booking)
                }
            }
        }
    }

    private class BookingDiffCallback : DiffUtil.ItemCallback<Booking>() {
        override fun areItemsTheSame(oldItem: Booking, newItem: Booking): Boolean {
            return oldItem.bookingId == newItem.bookingId
        }

        override fun areContentsTheSame(oldItem: Booking, newItem: Booking): Boolean {
            return oldItem == newItem
        }
    }
}