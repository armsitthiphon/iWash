package com.example.iwash.ui.user.adapter

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.iwash.data.remote.model.BookingResponse
import com.example.iwash.databinding.ItemBookingHistoryBinding
import com.example.iwash.util.Constants
import java.text.SimpleDateFormat
import java.util.*

class BookingHistoryAdapter : ListAdapter<BookingResponse, BookingHistoryAdapter.BookingViewHolder>(BookingDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val binding = ItemBookingHistoryBinding.inflate(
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
        private val binding: ItemBookingHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(booking: BookingResponse) {
            binding.apply {
                // Status badge
                setupStatusBadge(booking.status)

                // Car info
                val carInfo = buildString {
                    if (!booking.license_plate.isNullOrEmpty()) append(booking.license_plate)
                    if (!booking.brand.isNullOrEmpty() || !booking.model.isNullOrEmpty()) {
                        append(" - ")
                        if (!booking.brand.isNullOrEmpty()) append(booking.brand)
                        if (!booking.model.isNullOrEmpty()) append(" ${booking.model}")
                    }
                }
                tvCarInfo.text = if (carInfo.isNotEmpty()) carInfo else "รถ ID: ${booking.car_id}"

                // Service
                val serviceName = booking.service_name
                    ?: booking.services?.firstOrNull()?.service_name
                    ?: "ล้างรถ"
                tvService.text = serviceName

                // Date/Time
                tvDateTime.text = formatDateTime(booking.booking_date, booking.booking_time)

                // Price
                val totalPrice = booking.total_price
                    ?: booking.services?.sumOf { it.sub_total ?: it.price ?: 0.0 }
                    ?: 0.0
                tvPrice.text = if (totalPrice > 0) String.format("฿%,.0f", totalPrice) else "฿-"
            }
        }

        private fun setupStatusBadge(status: String) {
            binding.apply {
                val (bgColor, textColor, displayText) = getStatusStyle(status)

                tvStatusBadge.text = displayText
                tvStatusBadge.setTextColor(textColor)
                val bgDrawable = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 20f
                    setColor(bgColor)
                }
                tvStatusBadge.background = bgDrawable

                // Show second badge for combined statuses
                val (bgColor2, textColor2, displayText2) = getSecondBadge(status)
                if (displayText2 != null) {
                    tvStatusBadge2.visibility = android.view.View.VISIBLE
                    tvStatusBadge2.text = displayText2
                    tvStatusBadge2.setTextColor(textColor2)
                    val bgDrawable2 = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = 20f
                        setColor(bgColor2)
                    }
                    tvStatusBadge2.background = bgDrawable2
                } else {
                    tvStatusBadge2.visibility = android.view.View.GONE
                }
            }
        }

        private fun getStatusStyle(status: String): Triple<Int, Int, String> {
            return when (status.trim().lowercase()) {
                "pending" -> Triple(0xFFFFE0B2.toInt(), 0xFFE65100.toInt(), "รอดำเนินการ")
                "washing", "in_progress" -> Triple(0xFFB2EBF2.toInt(), 0xFF00695C.toInt(), "กำลังล้าง")
                "completed", "confirmed" -> Triple(0xFFC8E6C9.toInt(), 0xFF2E7D32.toInt(), "ล้างเสร็จ")
                else -> Triple(0xFFFFE0B2.toInt(), 0xFFE65100.toInt(), status.ifEmpty { "รอดำเนินการ" })
            }
        }

        private fun getSecondBadge(status: String): Triple<Int, Int, String?> {
            return Triple(0, 0, null)
        }

        private fun formatDateTime(dateStr: String, time: String): String {
            return try {
                // Handle ISO date format "2026-03-10T17:00:00.000Z" or "2026-03-10"
                val cleanDate = dateStr.substringBefore("T")
                val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val outputFormat = SimpleDateFormat("dd MMMM yyyy", Locale("th", "TH"))
                val date = inputFormat.parse(cleanDate)
                val formattedDate = if (date != null) outputFormat.format(date) else dateStr
                "$formattedDate - $time น."
            } catch (e: Exception) {
                "$dateStr - $time"
            }
        }
    }

    private class BookingDiffCallback : DiffUtil.ItemCallback<BookingResponse>() {
        override fun areItemsTheSame(oldItem: BookingResponse, newItem: BookingResponse): Boolean {
            return oldItem.booking_id == newItem.booking_id
        }

        override fun areContentsTheSame(oldItem: BookingResponse, newItem: BookingResponse): Boolean {
            return oldItem == newItem
        }
    }
}
