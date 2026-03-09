package com.example.iwash.ui.user

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.iwash.data.local.entity.Car
import com.example.iwash.data.local.entity.Service
import com.example.iwash.data.remote.ApiClient
import com.example.iwash.data.remote.model.BookingRequest
import com.example.iwash.data.remote.model.ServiceItem
import com.example.iwash.databinding.FragmentBookingBinding
import com.example.iwash.ui.user.adapter.CarSelectionAdapter
import com.example.iwash.ui.user.adapter.ServiceSelectionAdapter
import com.example.iwash.ui.user.adapter.TimeSlotAdapter
import com.example.iwash.util.Constants
import com.example.iwash.util.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class BookingFragment : Fragment() {

    companion object {
        private const val TAG = "BookingFragment"
    }

    private var _binding: FragmentBookingBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager

    private lateinit var carAdapter: CarSelectionAdapter
    private lateinit var serviceAdapter: ServiceSelectionAdapter
    private lateinit var timeSlotAdapter: TimeSlotAdapter

    private var selectedCar: Car? = null
    private val selectedServices = mutableListOf<Service>()
    private var selectedDate: Long = System.currentTimeMillis()
    private var selectedTime: String = ""
    private var isBooking = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())

        setupRecyclerViews()
        setupListeners()

        // Load data directly from API (bypass ViewModel/Room)
        loadCarsFromApi()
        loadServicesFromApi()
    }

    private fun setupRecyclerViews() {
        // Cars RecyclerView
        carAdapter = CarSelectionAdapter { car ->
            selectedCar = car
            updateSummary()
        }
        binding.rvCars.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCars.adapter = carAdapter

        // Services RecyclerView
        serviceAdapter = ServiceSelectionAdapter { service, isChecked ->
            if (isChecked) {
                selectedServices.add(service)
            } else {
                selectedServices.remove(service)
            }
            updateSummary()
        }
        binding.rvServices.layoutManager = LinearLayoutManager(requireContext())
        binding.rvServices.adapter = serviceAdapter

        // Time Slots RecyclerView
        timeSlotAdapter = TimeSlotAdapter { time ->
            selectedTime = time
            updateSummary()
        }
        binding.rvTimeSlots.layoutManager = LinearLayoutManager(
            requireContext(),
            LinearLayoutManager.HORIZONTAL,
            false
        )
        binding.rvTimeSlots.adapter = timeSlotAdapter
        timeSlotAdapter.submitList(Constants.TIME_SLOTS)
    }

    private fun loadCarsFromApi() {
        val userId = sessionManager.getUserId()
        Log.d(TAG, "Loading cars for userId: $userId")

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.getCarsByUserId(userId)
                }

                if (_binding == null) return@launch

                if (response.isSuccessful && response.body() != null) {
                    val apiCars = response.body()!!.data ?: emptyList()
                    val cars = apiCars.map { apiCar ->
                        Car(
                            carId = apiCar.car_id,
                            licensePlate = apiCar.license_plate,
                            color = apiCar.color,
                            brand = apiCar.brand,
                            model = apiCar.model,
                            cartypeId = apiCar.cartype_id,
                            userId = apiCar.user_id
                        )
                    }
                    carAdapter.submitList(cars)
                    if (cars.isEmpty()) {
                        Toast.makeText(requireContext(), "กรุณาเพิ่มรถก่อนจอง", Toast.LENGTH_SHORT).show()
                    }
                    Log.d(TAG, "Loaded ${cars.size} cars")
                } else {
                    Log.e(TAG, "API error loading cars: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load cars: ${e.message}", e)
            }
        }
    }

    private fun loadServicesFromApi() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.getServices()
                }

                if (_binding == null) return@launch

                if (response.isSuccessful && response.body() != null) {
                    val apiServices = response.body()!!.data ?: emptyList()
                    val services = apiServices.map { apiService ->
                        Service(
                            serviceId = apiService.service_id,
                            serviceName = apiService.service_name,
                            description = apiService.description ?: "",
                            price = apiService.price,
                            durationMinutes = apiService.duration_minutes
                        )
                    }
                    serviceAdapter.submitList(services)
                    Log.d(TAG, "Loaded ${services.size} services")
                } else {
                    Log.e(TAG, "API error loading services: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load services: ${e.message}", e)
            }
        }
    }

    private fun setupListeners() {
        binding.btnSelectDate.setOnClickListener {
            showDatePicker()
        }

        binding.btnConfirmBooking.setOnClickListener {
            confirmBooking()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = selectedDate

        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                calendar.set(year, month, day)
                selectedDate = calendar.timeInMillis
                updateDateDisplay()
                updateSummary()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun updateDateDisplay() {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("th", "TH"))
        binding.tvSelectedDate.text = sdf.format(Date(selectedDate))
    }

    private fun updateSummary() {
        if (selectedCar != null && selectedServices.isNotEmpty() && selectedTime.isNotEmpty()) {
            val totalPrice = selectedServices.sumOf { it.price }

            val summary = buildString {
                append("รถ: ${selectedCar?.licensePlate}\n")
                append("บริการ: ${selectedServices.joinToString(", ") { it.serviceName }}\n")
                append("วันที่: ${SimpleDateFormat("dd/MM/yyyy", Locale("th", "TH")).format(Date(selectedDate))}\n")
                append("เวลา: $selectedTime\n")
                append("ราคารวม: $totalPrice บาท")
            }

            binding.tvSummary.text = summary
            binding.btnConfirmBooking.isEnabled = true
        } else {
            binding.tvSummary.text = "กรุณาเลือกรถ, บริการ และเวลา"
            binding.btnConfirmBooking.isEnabled = false
        }
    }

    private fun confirmBooking() {
        if (isBooking) return
        if (selectedCar == null || selectedServices.isEmpty() || selectedTime.isEmpty()) {
            Toast.makeText(requireContext(), "กรุณาเลือกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show()
            return
        }

        isBooking = true

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateString = sdf.format(Date(selectedDate))

        val serviceItems = selectedServices.map { service ->
            ServiceItem(
                service_id = service.serviceId,
                price = service.price
            )
        }

        val request = BookingRequest(
            booking_date = dateString,
            booking_time = selectedTime,
            car_id = selectedCar!!.carId,
            services = serviceItems,
            payment_method = Constants.PAYMENT_METHOD_CASH
        )

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.createBooking(request)
                }

                isBooking = false
                if (_binding == null) return@launch

                if (response.isSuccessful && response.body()?.error != true) {
                    Toast.makeText(requireContext(), "จองสำเร็จ!", Toast.LENGTH_SHORT).show()
                    resetForm()
                } else {
                    Toast.makeText(requireContext(), "จองล้มเหลว: ${response.body()?.message ?: "Unknown error"}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                isBooking = false
                Log.e(TAG, "Failed to create booking: ${e.message}", e)
                if (_binding != null) {
                    Toast.makeText(requireContext(), "เกิดข้อผิดพลาด: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun resetForm() {
        selectedCar = null
        selectedServices.clear()
        selectedTime = ""
        selectedDate = System.currentTimeMillis()

        carAdapter.clearSelection()
        serviceAdapter.clearSelection()
        timeSlotAdapter.clearSelection()

        updateDateDisplay()
        updateSummary()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
