package com.example.iwash.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.iwash.data.local.entity.Booking
import com.example.iwash.data.local.entity.Service
import com.example.iwash.data.repository.BookingRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class BookingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BookingRepository = BookingRepository()

    private val _bookingResult = MutableLiveData<Result<Long>>()
    val bookingResult: LiveData<Result<Long>> = _bookingResult

    fun getAllBookings(): LiveData<List<Booking>> {
        return repository.getAllBookings()
    }

    fun getBookingsByUserId(userId: Int): LiveData<List<Booking>> {
        return repository.getBookingsByUserId(userId)
    }

    fun getBookingsByEmployeeId(employeeId: Int): LiveData<List<Booking>> {
        return repository.getBookingsByEmployeeId(employeeId)
    }

    fun getAllServices(): LiveData<List<Service>> {
        return repository.getAllServices()
    }

    fun createBooking(
        booking: Booking,
        selectedServices: List<Service>,
        paymentMethod: String
    ) {
        viewModelScope.launch {
            try {
                // Format date to yyyy-MM-dd
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val dateString = sdf.format(Date(booking.bookingDate))

                val result = repository.createBooking(
                    bookingDate = dateString,
                    bookingTime = booking.bookingTime,
                    carId = booking.carId,
                    selectedServices = selectedServices,
                    paymentMethod = paymentMethod
                )

                _bookingResult.value = result
            } catch (e: Exception) {
                _bookingResult.value = Result.failure(e)
            }
        }
    }

    fun updateBookingStatus(bookingId: Int, status: String) {
        viewModelScope.launch {
            try {
                repository.updateBookingStatus(bookingId, status)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun assignEmployee(bookingId: Int, employeeId: Int) {
        viewModelScope.launch {
            try {
                repository.assignEmployee(bookingId, employeeId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}