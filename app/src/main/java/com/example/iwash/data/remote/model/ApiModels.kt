package com.example.iwash.data.remote.model

// Request Models
data class RegisterRequest(
    val username: String,
    val password: String,
    val full_name: String,
    val phone: String,
    val email: String,
    val user_type: String = "User"
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class CarRequest(
    val license_plate: String,
    val color: String,
    val brand: String,
    val model: String,
    val cartype_id: Int,
    val user_id: Int
)

data class BookingRequest(
    val booking_date: String, // "2024-02-20"
    val booking_time: String, // "09:00"
    val car_id: Int,
    val services: List<ServiceItem>,
    val payment_method: String = "เงินสด"
)
data class EmployeeRequest(
    val full_name: String,
    val position: String,
    val phone: String,
    val status: String = "Active"
)

data class ServiceRequest(
    val service_name: String,
    val description: String,
    val price: Double,
    val duration_minutes: Int
)
data class ServiceItem(
    val service_id: Int,
    val price: Double
)

data class UpdateStatusRequest(
    val status: String
)

data class AssignEmployeeRequest(
    val employee_id: Int
)

data class UpdateProfileRequest(
    val full_name: String,
    val email: String,
    val phone: String
)

// Response Models
data class CarTypeResponse(
    val cartype_id: Int,
    val cartype_name: String,
    val description: String?
)

data class ServiceResponse(
    val service_id: Int,
    val service_name: String,
    val description: String?,
    val price: Double,
    val duration_minutes: Int
)

data class CarResponse(
    val car_id: Int,
    val license_plate: String,
    val color: String,
    val brand: String,
    val model: String,
    val cartype_id: Int,
    val cartype_name: String?,
    val user_id: Int
)

data class BookingResponse(
    val booking_id: Int,
    val booking_date: String,
    val booking_time: String,
    val status: String,
    val car_id: Int,
    val license_plate: String?,
    val brand: String?,
    val model: String?,
    val employee_id: Int?,
    val user_name: String? = null,
    val employee_name: String? = null,
    val total_price: Double? = null,
    val service_name: String? = null,
    val services: List<BookingServiceInfo>? = null
)

data class BookingServiceInfo(
    val service_id: Int? = null,
    val service_name: String? = null,
    val price: Double? = null,
    val qty: Int? = null,
    val sub_total: Double? = null
)

data class EmployeeResponse(
    val employee_id: Int,
    val full_name: String,
    val position: String,
    val phone: String,
    val status: String
)