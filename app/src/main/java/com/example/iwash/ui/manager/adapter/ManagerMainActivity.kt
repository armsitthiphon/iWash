package com.example.iwash.ui.manager

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import com.example.iwash.data.local.entity.Booking
import com.example.iwash.data.local.entity.Employee
import com.example.iwash.data.remote.ApiClient
import com.example.iwash.data.remote.model.AssignEmployeeRequest
import com.example.iwash.data.remote.model.EmployeeRequest
import com.example.iwash.data.remote.model.EmployeeResponse
import com.example.iwash.data.remote.model.UpdateStatusRequest
import com.example.iwash.databinding.ActivityManagerMainBinding
import com.example.iwash.databinding.DialogAddEditEmployeeBinding
import com.example.iwash.databinding.DialogAssignEmployeeBinding
import com.example.iwash.ui.auth.LoginActivity
import com.example.iwash.ui.manager.adapter.EmployeeManageAdapter
import com.example.iwash.ui.manager.adapter.ManagerBookingAdapter
import com.example.iwash.util.Constants
import com.example.iwash.util.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ManagerMainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "ManagerMainActivity"
    }

    private lateinit var binding: ActivityManagerMainBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var bookingAdapter: ManagerBookingAdapter
    private lateinit var employeeAdapter: EmployeeManageAdapter

    private var activeEmployees = listOf<EmployeeResponse>()
    private var isLoading = false
    private var isLoadingEmployees = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ปิด edge-to-edge เพื่อให้ปุ่มกดทำงานถูกต้อง
        WindowCompat.setDecorFitsSystemWindows(window, true)

        binding = ActivityManagerMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        setupRecyclerViews()
        setupTabs()
        setupListeners()

        // Load data
        loadBookings()
        loadEmployees()
    }

    private fun setupRecyclerViews() {
        // Booking adapter
        bookingAdapter = ManagerBookingAdapter(
            onAssignClick = { booking ->
                showAssignEmployeeDialog(booking.bookingId)
            },
            onStatusClick = { booking, newStatus ->
                updateBookingStatus(booking.bookingId, newStatus)
            }
        )
        binding.rvBookings.layoutManager = LinearLayoutManager(this)
        binding.rvBookings.adapter = bookingAdapter

        // Employee adapter
        employeeAdapter = EmployeeManageAdapter(
            onEditClick = { employee ->
                showAddEditEmployeeDialog(employee)
            },
            onDeleteClick = { employee ->
                toggleEmployeeStatus(employee)
            }
        )
        binding.rvEmployees.layoutManager = LinearLayoutManager(this)
        binding.rvEmployees.adapter = employeeAdapter
    }

    private fun setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {
                        binding.sectionBookings.visibility = View.VISIBLE
                        binding.sectionEmployees.visibility = View.GONE
                        // Refresh bookings + employee names when switching back
                        loadBookings()
                    }
                    1 -> {
                        binding.sectionBookings.visibility = View.GONE
                        binding.sectionEmployees.visibility = View.VISIBLE
                        loadEmployees() // Refresh
                    }
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupListeners() {
        binding.btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }

        binding.fabAddEmployee.setOnClickListener {
            showAddEditEmployeeDialog(null)
        }
    }

    // ==================== BOOKING MANAGEMENT ====================

    private fun loadBookings() {
        if (isLoading) return
        isLoading = true

        lifecycleScope.launch {
            try {
                // Fetch bookings and employees in parallel
                val bookingsDeferred = withContext(Dispatchers.IO) {
                    ApiClient.apiService.getAllBookings()
                }
                val employeesDeferred = withContext(Dispatchers.IO) {
                    ApiClient.apiService.getEmployees()
                }

                if (bookingsDeferred.isSuccessful && bookingsDeferred.body() != null) {
                    val bookingResponses = bookingsDeferred.body()!!.data ?: emptyList()
                    val bookings = bookingResponses.map { br ->
                        Booking(
                            bookingId = br.booking_id,
                            bookingDate = parseDate(br.booking_date),
                            bookingTime = br.booking_time,
                            status = br.status,
                            carId = br.car_id,
                            employeeId = br.employee_id
                        )
                    }
                    bookingAdapter.submitList(bookings)
                }

                if (employeesDeferred.isSuccessful && employeesDeferred.body() != null) {
                    val employees = employeesDeferred.body()!!.data ?: emptyList()
                    activeEmployees = employees.filter { it.status == "Active" }
                    val nameMap = employees.associate { it.employee_id to it.full_name }
                    bookingAdapter.setEmployeeNames(nameMap)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load bookings: ${e.message}", e)
            } finally {
                isLoading = false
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
                    Toast.makeText(this@ManagerMainActivity, "อัปเดตสถานะสำเร็จ", Toast.LENGTH_SHORT).show()
                    loadBookings() // Refresh
                } else {
                    Toast.makeText(this@ManagerMainActivity, "อัปเดตสถานะล้มเหลว", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                isLoading = false
                Log.e(TAG, "Failed to update status: ${e.message}", e)
                Toast.makeText(this@ManagerMainActivity, "เกิดข้อผิดพลาด", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showAssignEmployeeDialog(bookingId: Int) {
        if (activeEmployees.isEmpty()) {
            Toast.makeText(this, "ไม่มีพนักงานที่พร้อมใช้งาน", Toast.LENGTH_SHORT).show()
            return
        }

        val dialogBinding = DialogAssignEmployeeBinding.inflate(layoutInflater)
        val employeeNames = activeEmployees.map { it.full_name }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, employeeNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dialogBinding.spinnerEmployee.adapter = adapter

        MaterialAlertDialogBuilder(this)
            .setTitle("มอบหมายพนักงาน")
            .setView(dialogBinding.root)
            .setPositiveButton("มอบหมาย") { _, _ ->
                val selectedIndex = dialogBinding.spinnerEmployee.selectedItemPosition
                val selectedEmployee = activeEmployees[selectedIndex]
                assignEmployee(bookingId, selectedEmployee.employee_id)
            }
            .setNegativeButton("ยกเลิก", null)
            .show()
    }

    private fun assignEmployee(bookingId: Int, employeeId: Int) {
        if (isLoading) return
        isLoading = true

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.assignEmployee(
                        bookingId,
                        AssignEmployeeRequest(employeeId)
                    )
                }
                isLoading = false
                if (response.isSuccessful) {
                    Toast.makeText(this@ManagerMainActivity, "มอบหมายงานสำเร็จ", Toast.LENGTH_SHORT).show()
                    loadBookings()
                }
            } catch (e: Exception) {
                isLoading = false
                Log.e(TAG, "Failed to assign employee: ${e.message}", e)
            }
        }
    }

    // ==================== EMPLOYEE MANAGEMENT ====================

    private fun loadEmployees() {
        if (isLoadingEmployees) return
        isLoadingEmployees = true

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.getAllEmployees()
                }
                if (response.isSuccessful && response.body() != null) {
                    val employees = response.body()!!.data ?: emptyList()
                    employeeAdapter.submitList(employees)
                    binding.tvEmptyEmployees.visibility = if (employees.isEmpty()) View.VISIBLE else View.GONE
                    binding.rvEmployees.visibility = if (employees.isEmpty()) View.GONE else View.VISIBLE
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load employees: ${e.message}", e)
            } finally {
                isLoadingEmployees = false
            }
        }
    }

    private fun showAddEditEmployeeDialog(employee: EmployeeResponse?) {
        val isEdit = employee != null
        val dialogBinding = DialogAddEditEmployeeBinding.inflate(layoutInflater)

        // Setup position dropdown
        val positionOptions = listOf("ล้างรถ", "ขัดเคลือบ", "ล้างรถ+ขัดเคลือบ", "ผู้ช่วย", "หัวหน้าทีม")
        val positionAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, positionOptions)
        positionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dialogBinding.spinnerPosition.adapter = positionAdapter

        // Setup status spinner
        val statusOptions = listOf("Active", "Inactive")
        val statusAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statusOptions)
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dialogBinding.spinnerStatus.adapter = statusAdapter

        // Pre-fill for edit
        if (isEdit) {
            dialogBinding.etEmployeeName.setText(employee!!.full_name)
            val posIdx = positionOptions.indexOf(employee.position)
            if (posIdx >= 0) dialogBinding.spinnerPosition.setSelection(posIdx)
            dialogBinding.etEmployeePhone.setText(employee.phone)
            dialogBinding.spinnerStatus.setSelection(
                if (employee.status == "Active") 0 else 1
            )
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(if (isEdit) "แก้ไขพนักงาน" else "เพิ่มพนักงานใหม่")
            .setView(dialogBinding.root)
            .setPositiveButton(if (isEdit) "บันทึก" else "เพิ่ม") { _, _ ->
                val name = dialogBinding.etEmployeeName.text.toString().trim()
                val position = positionOptions[dialogBinding.spinnerPosition.selectedItemPosition]
                val phone = dialogBinding.etEmployeePhone.text.toString().trim()
                val status = statusOptions[dialogBinding.spinnerStatus.selectedItemPosition]

                if (name.isEmpty() || phone.isEmpty()) {
                    Toast.makeText(this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val request = EmployeeRequest(
                    full_name = name,
                    position = position,
                    phone = phone,
                    status = status
                )

                if (isEdit) {
                    updateEmployee(employee!!.employee_id, request)
                } else {
                    addEmployee(request)
                }
            }
            .setNegativeButton("ยกเลิก", null)
            .show()
    }

    private fun addEmployee(request: EmployeeRequest) {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.addEmployee(request)
                }
                if (response.isSuccessful) {
                    Toast.makeText(this@ManagerMainActivity, "เพิ่มพนักงานสำเร็จ", Toast.LENGTH_SHORT).show()
                    loadEmployees()
                } else {
                    Toast.makeText(this@ManagerMainActivity, "เพิ่มพนักงานล้มเหลว", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to add employee: ${e.message}", e)
                Toast.makeText(this@ManagerMainActivity, "เกิดข้อผิดพลาด: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateEmployee(employeeId: Int, request: EmployeeRequest) {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.updateEmployee(employeeId, request)
                }
                if (response.isSuccessful) {
                    Toast.makeText(this@ManagerMainActivity, "แก้ไขพนักงานสำเร็จ", Toast.LENGTH_SHORT).show()
                    loadEmployees()
                } else {
                    Toast.makeText(this@ManagerMainActivity, "แก้ไขพนักงานล้มเหลว", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to update employee: ${e.message}", e)
                Toast.makeText(this@ManagerMainActivity, "เกิดข้อผิดพลาด: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun toggleEmployeeStatus(employee: EmployeeResponse) {
        val newStatus = if (employee.status == "Active") "Inactive" else "Active"
        val statusText = if (newStatus == "Active") "เปิดใช้งาน" else "ปิดใช้งาน"

        MaterialAlertDialogBuilder(this)
            .setTitle("เปลี่ยนสถานะพนักงาน")
            .setMessage("คุณต้องการ${statusText} ${employee.full_name} หรือไม่?")
            .setPositiveButton(statusText) { _, _ ->
                val request = EmployeeRequest(
                    full_name = employee.full_name,
                    position = employee.position,
                    phone = employee.phone,
                    status = newStatus
                )
                updateEmployee(employee.employee_id, request)
            }
            .setNegativeButton("ยกเลิก", null)
            .show()
    }

    // ==================== UTILITY ====================

    private fun parseDate(dateStr: String): Long {
        return try {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            sdf.parse(dateStr)?.time ?: 0L
        } catch (e: Exception) {
            0L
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