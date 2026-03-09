package com.example.iwash.ui.manager.adapter

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.iwash.data.local.entity.Booking
import com.example.iwash.databinding.ItemManagerBookingBinding
import com.example.iwash.util.Constants
import java.text.SimpleDateFormat
import java.util.*

class ManagerBookingAdapter(
    private val onAssignClick: (Booking) -> Unit,
    private val onStatusClick: (Booking, String) -> Unit
) : ListAdapter<Booking, ManagerBookingAdapter.BookingViewHolder>(BookingDiffCallback()) {

    private var employeeNameMap: Map<Int, String> = emptyMap()

    fun setEmployeeNames(map: Map<Int, String>) {
        employeeNameMap = map
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val binding = ItemManagerBookingBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BookingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BookingViewHolder(
        private val binding: ItemManagerBookingBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(booking: Booking) {
            binding.apply {
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("th", "TH"))
                tvBookingId.text = "Booking #${booking.bookingId}"
                tvBookingDate.text = "${sdf.format(Date(booking.bookingDate))} ${booking.bookingTime}"

                // Status chip - dynamic color with Thai display
                tvBookingStatus.text = getStatusDisplayText(booking.status)
                val (bgColor, textColor) = getStatusColors(booking.status)
                tvBookingStatus.setTextColor(textColor)
                val bgDrawable = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 28f
                    setColor(bgColor)
                }
                tvBookingStatus.background = bgDrawable

                // Assigned employee
                val empName = booking.employeeId?.let { employeeNameMap[it] }
                tvAssignedEmployee.text = if (empName != null) {
                    "พนักงาน: $empName"
                } else {
                    "พนักงาน: ยังไม่ได้มอบหมาย"
                }

                btnAssignEmployee.setOnClickListener { onAssignClick(booking) }
                btnStatusPending.setOnClickListener { onStatusClick(booking, Constants.STATUS_PENDING) }
                btnStatusWashing.setOnClickListener { onStatusClick(booking, Constants.STATUS_WASHING) }
                btnStatusConfirm.setOnClickListener { onStatusClick(booking, Constants.STATUS_COMPLETED) }
            }
        }

        private fun getStatusDisplayText(status: String): String {
            return when (status.lowercase()) {
                "pending" -> "รอดำเนินการ"
                "washing", "in_progress" -> "กำลังล้าง"
                "completed", "confirmed" -> "ล้างเสร็จ"
                else -> status.ifEmpty { "รอดำเนินการ" }
            }
        }

        private fun getStatusColors(status: String): Pair<Int, Int> {
            return when (status.lowercase()) {
                "pending" -> Pair(0xFFFFE0B2.toInt(), 0xFFE65100.toInt())
                "confirmed" -> Pair(0xFFBBDEFB.toInt(), 0xFF1565C0.toInt())
                "washing", "in_progress" -> Pair(0xFFB2EBF2.toInt(), 0xFF00695C.toInt())
                "completed" -> Pair(0xFFC8E6C9.toInt(), 0xFF2E7D32.toInt())
                else -> Pair(0xFFFFE0B2.toInt(), 0xFFE65100.toInt())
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
