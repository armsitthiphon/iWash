package com.example.iwash.data.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.iwash.data.local.entity.Booking
import com.example.iwash.data.local.entity.Service
import com.example.iwash.data.remote.ApiClient
import com.example.iwash.data.remote.model.BookingRequest
import com.example.iwash.data.remote.model.ServiceItem
import com.example.iwash.data.remote.model.UpdateStatusRequest
import com.example.iwash.data.remote.model.AssignEmployeeRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class BookingRepository {

    private val apiService = ApiClient.apiService

    fun getAllBookings(): LiveData<List<Booking>> {
        val liveData = MutableLiveData<List<Booking>>()

        GlobalScope.launch(Dispatchers.IO) {
            try {
                val response = apiService.getAllBookings()
                if (response.isSuccessful && response.body() != null) {
                    val apiBookings = response.body()!!.data ?: emptyList()

                    val bookings = apiBookings.map { apiBooking ->
                        Booking(
                            bookingId = apiBooking.booking_id,
                            bookingDate = parseDate(apiBooking.booking_date),
                            bookingTime = apiBooking.booking_time,
                            status = apiBooking.status,
                            carId = apiBooking.car_id,
                            employeeId = apiBooking.employee_id
                        )
                    }

                    liveData.postValue(bookings)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                liveData.postValue(emptyList())
            }
        }

        return liveData
    }

    fun getBookingsByUserId(userId: Int): LiveData<List<Booking>> {
        val liveData = MutableLiveData<List<Booking>>()

        GlobalScope.launch(Dispatchers.IO) {
            try {
                val response = apiService.getBookingsByUserId(userId)
                if (response.isSuccessful && response.body() != null) {
                    val apiBookings = response.body()!!.data ?: emptyList()

                    val bookings = apiBookings.map { apiBooking ->
                        Booking(
                            bookingId = apiBooking.booking_id,
                            bookingDate = parseDate(apiBooking.booking_date),
                            bookingTime = apiBooking.booking_time,
                            status = apiBooking.status,
                            carId = apiBooking.car_id,
                            employeeId = apiBooking.employee_id
                        )
                    }

                    liveData.postValue(bookings)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                liveData.postValue(emptyList())
            }
        }

        return liveData
    }

    fun getBookingsByEmployeeId(employeeId: Int): LiveData<List<Booking>> {
        val liveData = MutableLiveData<List<Booking>>()

        GlobalScope.launch(Dispatchers.IO) {
            try {
                val response = apiService.getBookingsByEmployeeId(employeeId)
                if (response.isSuccessful && response.body() != null) {
                    val apiBookings = response.body()!!.data ?: emptyList()

                    val bookings = apiBookings.map { apiBooking ->
                        Booking(
                            bookingId = apiBooking.booking_id,
                            bookingDate = parseDate(apiBooking.booking_date),
                            bookingTime = apiBooking.booking_time,
                            status = apiBooking.status,
                            carId = apiBooking.car_id,
                            employeeId = apiBooking.employee_id
                        )
                    }

                    liveData.postValue(bookings)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                liveData.postValue(emptyList())
            }
        }

        return liveData
    }

    suspend fun createBooking(
        bookingDate: String,
        bookingTime: String,
        carId: Int,
        selectedServices: List<Service>,
        paymentMethod: String
    ): Result<Long> {
        return try {
            val serviceItems = selectedServices.map { service ->
                ServiceItem(
                    service_id = service.serviceId,
                    price = service.price
                )
            }

            val request = BookingRequest(
                booking_date = bookingDate,
                booking_time = bookingTime,
                car_id = carId,
                services = serviceItems,
                payment_method = paymentMethod
            )

            val response = apiService.createBooking(request)

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!

                if (!body.error) {
                    Result.success(1L)
                } else {
                    Result.failure(Exception(body.message))
                }
            } else {
                Result.failure(Exception("สร้างการจองล้มเหลว"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateBookingStatus(bookingId: Int, status: String) {
        try {
            val request = UpdateStatusRequest(status)
            val response = apiService.updateBookingStatus(bookingId, request)

            if (!response.isSuccessful || response.body()?.error == true) {
                throw Exception("อัปเดตสถานะล้มเหลว")
            }
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun assignEmployee(bookingId: Int, employeeId: Int) {
        try {
            val request = AssignEmployeeRequest(employeeId)
            val response = apiService.assignEmployee(bookingId, request)

            if (!response.isSuccessful || response.body()?.error == true) {
                throw Exception("มอบหมายพนักงานล้มเหลว")
            }
        } catch (e: Exception) {
            throw e
        }
    }

    fun getAllServices(): LiveData<List<Service>> {
        val liveData = MutableLiveData<List<Service>>()

        GlobalScope.launch(Dispatchers.IO) {
            try {
                val response = apiService.getServices()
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

                    liveData.postValue(services)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                liveData.postValue(emptyList())
            }
        }

        return liveData
    }

    suspend fun getAllServicesSync(): List<Service> {
        return try {
            val response = apiService.getServices()
            if (response.isSuccessful && response.body() != null) {
                val apiServices = response.body()!!.data ?: emptyList()

                apiServices.map { apiService ->
                    Service(
                        serviceId = apiService.service_id,
                        serviceName = apiService.service_name,
                        description = apiService.description ?: "",
                        price = apiService.price,
                        durationMinutes = apiService.duration_minutes
                    )
                }
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // Helper function to parse date
    private fun parseDate(dateString: String): Long {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            sdf.parse(dateString)?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }
}