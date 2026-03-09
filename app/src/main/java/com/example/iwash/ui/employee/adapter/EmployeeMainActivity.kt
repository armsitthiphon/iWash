package com.example.iwash.ui.employee

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.iwash.data.local.entity.Booking
import com.example.iwash.data.remote.ApiClient
import com.example.iwash.data.remote.model.UpdateStatusRequest
import com.example.iwash.databinding.ActivityEmployeeMainBinding
import com.example.iwash.ui.auth.LoginActivity
import com.example.iwash.ui.employee.adapter.EmployeeTaskAdapter
import com.example.iwash.util.Constants
import com.example.iwash.util.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EmployeeMainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "EmployeeMainActivity"
    }

    private lateinit var binding: ActivityEmployeeMainBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var taskAdapter: EmployeeTaskAdapter
    private var isLoading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ปิด edge-to-edge เพื่อให้ปุ่มกดทำงานถูกต้อง
        WindowCompat.setDecorFitsSystemWindows(window, true)

        binding = ActivityEmployeeMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        setupToolbar()
        setupRecyclerView()
        setupListeners()

        loadTasks()
    }

    private fun setupToolbar() {
        binding.toolbar.title = "งานของฉัน"
    }

    private fun setupRecyclerView() {
        taskAdapter = EmployeeTaskAdapter { booking ->
            updateBookingStatus(booking.bookingId, Constants.STATUS_IN_PROGRESS)
        }
        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = taskAdapter
    }

    private fun loadTasks() {
        if (isLoading) return
        isLoading = true

        // TODO: Get actual employee_id from session when available
        val employeeId = 1

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.getBookingsByEmployeeId(employeeId)
                }

                isLoading = false
                if (response.isSuccessful && response.body() != null) {
                    val apiBookings = response.body()!!.data ?: emptyList()
                    val bookings = apiBookings.map { br ->
                        Booking(
                            bookingId = br.booking_id,
                            bookingDate = parseDate(br.booking_date),
                            bookingTime = br.booking_time,
                            status = br.status,
                            carId = br.car_id,
                            employeeId = br.employee_id
                        )
                    }
                    taskAdapter.submitList(bookings)
                    Log.d(TAG, "Loaded ${bookings.size} tasks")
                } else {
                    Log.e(TAG, "API error: ${response.code()}")
                }
            } catch (e: Exception) {
                isLoading = false
                Log.e(TAG, "Failed to load tasks: ${e.message}", e)
            }
        }
    }

    private fun updateBookingStatus(bookingId: Int, newStatus: String) {
        if (isLoading) return
        isLoading = true

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.updateBookingStatus(
                        bookingId,
                        UpdateStatusRequest(newStatus)
                    )
                }
                isLoading = false
                if (response.isSuccessful) {
                    Toast.makeText(this@EmployeeMainActivity, "เริ่มทำงาน", Toast.LENGTH_SHORT).show()
                    loadTasks()
                } else {
                    Toast.makeText(this@EmployeeMainActivity, "อัปเดตสถานะล้มเหลว", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                isLoading = false
                Log.e(TAG, "Failed to update status: ${e.message}", e)
                Toast.makeText(this@EmployeeMainActivity, "เกิดข้อผิดพลาด", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun parseDate(dateStr: String): Long {
        return try {
            val cleanDate = dateStr.substringBefore("T")
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            sdf.parse(cleanDate)?.time ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    private fun setupListeners() {
        binding.btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }
    }

    private fun showLogoutConfirmation() {
        MaterialAlertDialogBuilder(this)
            .setTitle("ออกจากระบบ")
            .setMessage("คุณต้องการออกจากระบบหรือไม่?")
            .setPositiveButton("ออกจากระบบ") { _, _ ->
                logout()
            }
            .setNegativeButton("ยกเลิก", null)
            .show()
    }

    private fun logout() {
        sessionManager.clearSession()

        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
