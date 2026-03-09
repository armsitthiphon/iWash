package com.example.iwash.ui.user

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.iwash.data.local.entity.Car
import com.example.iwash.data.local.entity.CarType
import com.example.iwash.data.remote.ApiClient
import com.example.iwash.data.remote.model.CarRequest
import com.example.iwash.databinding.FragmentMyCarBinding
import com.example.iwash.databinding.DialogAddCarBinding
import com.example.iwash.ui.user.adapter.CarAdapter
import com.example.iwash.util.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MyCarFragment : Fragment() {

    companion object {
        private const val TAG = "MyCarFragment"
    }

    private var _binding: FragmentMyCarBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager
    private lateinit var carAdapter: CarAdapter

    private var carTypes = listOf<CarType>()
    private var isLoading = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyCarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())

        setupRecyclerView()
        setupListeners()

        loadCars()
        loadCarTypes()
    }

    private fun setupRecyclerView() {
        carAdapter = CarAdapter(
            onDeleteClick = { car ->
                showDeleteConfirmation(car)
            }
        )
        binding.rvCars.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCars.adapter = carAdapter
    }

    private fun loadCars() {
        val userId = sessionManager.getUserId()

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
                    updateEmptyState(cars.isEmpty())
                } else {
                    Log.e(TAG, "API error loading cars: ${response.code()}")
                    updateEmptyState(true)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load cars: ${e.message}", e)
                if (_binding != null) {
                    updateEmptyState(true)
                }
            }
        }
    }

    private fun loadCarTypes() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.getCarTypes()
                }

                if (response.isSuccessful && response.body() != null) {
                    val apiCarTypes = response.body()!!.data ?: emptyList()
                    carTypes = apiCarTypes.map { apiCarType ->
                        CarType(
                            cartypeId = apiCarType.cartype_id,
                            cartypeName = apiCarType.cartype_name,
                            description = apiCarType.description ?: ""
                        )
                    }
                } else {
                    Log.e(TAG, "Failed to load car types: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load car types: ${e.message}", e)
            }
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        if (_binding == null) return
        binding.tvEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.rvCars.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun setupListeners() {
        binding.fabAddCar.setOnClickListener {
            if (carTypes.isEmpty()) {
                Toast.makeText(requireContext(), "กำลังโหลดข้อมูลประเภทรถ...", Toast.LENGTH_SHORT).show()
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val response = withContext(Dispatchers.IO) {
                            ApiClient.apiService.getCarTypes()
                        }
                        if (response.isSuccessful && response.body() != null) {
                            val apiCarTypes = response.body()!!.data ?: emptyList()
                            carTypes = apiCarTypes.map { apiCarType ->
                                CarType(
                                    cartypeId = apiCarType.cartype_id,
                                    cartypeName = apiCarType.cartype_name,
                                    description = apiCarType.description ?: ""
                                )
                            }
                            if (carTypes.isNotEmpty()) {
                                showAddCarDialog()
                            } else {
                                Toast.makeText(requireContext(), "ไม่พบประเภทรถ กรุณาตรวจสอบเซิร์ฟเวอร์", Toast.LENGTH_LONG).show()
                            }
                        } else {
                            Toast.makeText(requireContext(), "ไม่สามารถโหลดข้อมูลได้", Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to load car types on FAB click: ${e.message}", e)
                        Toast.makeText(requireContext(), "ไม่สามารถเชื่อมต่อเซิร์ฟเวอร์ได้", Toast.LENGTH_LONG).show()
                    }
                }
            } else {
                showAddCarDialog()
            }
        }
    }

    private fun showAddCarDialog() {
        val dialogBinding = DialogAddCarBinding.inflate(layoutInflater)

        val carTypeNames = carTypes.map { it.cartypeName }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, carTypeNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dialogBinding.spinnerCarType.adapter = adapter

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("เพิ่มรถใหม่")
            .setView(dialogBinding.root)
            .setPositiveButton("เพิ่ม") { _, _ ->
                val licensePlate = dialogBinding.etLicensePlate.text.toString().trim()
                val brand = dialogBinding.etBrand.text.toString().trim()
                val model = dialogBinding.etModel.text.toString().trim()
                val color = dialogBinding.etColor.text.toString().trim()
                val selectedCarTypeIndex = dialogBinding.spinnerCarType.selectedItemPosition

                if (licensePlate.isEmpty() || brand.isEmpty() || model.isEmpty() || color.isEmpty()) {
                    Toast.makeText(requireContext(), "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (selectedCarTypeIndex < 0 || selectedCarTypeIndex >= carTypes.size) {
                    Toast.makeText(requireContext(), "กรุณาเลือกประเภทรถ", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                addCar(licensePlate, brand, model, color, carTypes[selectedCarTypeIndex].cartypeId)
            }
            .setNegativeButton("ยกเลิก", null)
            .show()
    }

    private fun addCar(licensePlate: String, brand: String, model: String, color: String, carTypeId: Int) {
        if (isLoading) return
        isLoading = true

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val request = CarRequest(
                    license_plate = licensePlate,
                    color = color,
                    brand = brand,
                    model = model,
                    cartype_id = carTypeId,
                    user_id = sessionManager.getUserId()
                )

                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.addCar(request)
                }

                isLoading = false
                if (response.isSuccessful && response.body()?.error != true) {
                    Toast.makeText(requireContext(), "เพิ่มรถสำเร็จ", Toast.LENGTH_SHORT).show()
                    loadCars()
                } else {
                    Toast.makeText(requireContext(), "เพิ่มรถล้มเหลว: ${response.body()?.message ?: "Unknown error"}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                isLoading = false
                Log.e(TAG, "Failed to add car: ${e.message}", e)
                Toast.makeText(requireContext(), "เกิดข้อผิดพลาด: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDeleteConfirmation(car: Car) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("ลบรถ")
            .setMessage("คุณต้องการลบรถ ${car.licensePlate} หรือไม่?")
            .setPositiveButton("ลบ") { _, _ ->
                deleteCar(car)
            }
            .setNegativeButton("ยกเลิก", null)
            .show()
    }

    private fun deleteCar(car: Car) {
        if (isLoading) return
        isLoading = true

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.deleteCar(car.carId)
                }

                isLoading = false
                if (response.isSuccessful && response.body()?.error != true) {
                    Toast.makeText(requireContext(), "ลบรถสำเร็จ", Toast.LENGTH_SHORT).show()
                    loadCars()
                } else {
                    Toast.makeText(requireContext(), "ลบรถล้มเหลว", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                isLoading = false
                Log.e(TAG, "Failed to delete car: ${e.message}", e)
                Toast.makeText(requireContext(), "เกิดข้อผิดพลาด: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
