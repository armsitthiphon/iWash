package com.example.iwash.data.remote

import com.example.iwash.data.remote.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Auth
    @POST("api/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/profile/{id}")
    suspend fun getProfile(@Path("id") userId: Int): Response<ApiResponse<Map<String, Any>>>

    @PUT("api/profile/{id}")
    suspend fun updateProfile(
        @Path("id") userId: Int,
        @Body request: UpdateProfileRequest
    ): Response<SimpleResponse>

    // Car Types
    @GET("api/car-types")
    suspend fun getCarTypes(): Response<ApiResponse<List<CarTypeResponse>>>

    // Cars
    @GET("api/cars/{user_id}")
    suspend fun getCarsByUserId(@Path("user_id") userId: Int): Response<ApiResponse<List<CarResponse>>>

    @POST("api/cars")
    suspend fun addCar(@Body request: CarRequest): Response<SimpleResponse>

    @DELETE("api/cars/{car_id}")
    suspend fun deleteCar(@Path("car_id") carId: Int): Response<SimpleResponse>

    // Services
    @GET("api/services")
    suspend fun getServices(): Response<ApiResponse<List<ServiceResponse>>>

    // Bookings
    @POST("api/bookings")
    suspend fun createBooking(@Body request: BookingRequest): Response<SimpleResponse>

    @GET("api/bookings/user/{user_id}")
    suspend fun getBookingsByUserId(@Path("user_id") userId: Int): Response<ApiResponse<List<BookingResponse>>>

    @GET("api/bookings")
    suspend fun getAllBookings(): Response<ApiResponse<List<BookingResponse>>>

    @PUT("api/bookings/{booking_id}/status")
    suspend fun updateBookingStatus(
        @Path("booking_id") bookingId: Int,
        @Body request: UpdateStatusRequest
    ): Response<SimpleResponse>

    @PUT("api/bookings/{booking_id}/assign")
    suspend fun assignEmployee(
        @Path("booking_id") bookingId: Int,
        @Body request: AssignEmployeeRequest
    ): Response<SimpleResponse>

    // Employees
    @GET("api/employees")
    suspend fun getEmployees(): Response<ApiResponse<List<EmployeeResponse>>>

    @GET("api/employees/all")
    suspend fun getAllEmployees(): Response<ApiResponse<List<EmployeeResponse>>>

    @GET("api/bookings/employee/{employee_id}")
    suspend fun getBookingsByEmployeeId(@Path("employee_id") employeeId: Int): Response<ApiResponse<List<BookingResponse>>>

    // Employee CRUD
    @POST("api/employees")
    suspend fun addEmployee(@Body request: EmployeeRequest): Response<SimpleResponse>

    @PUT("api/employees/{employee_id}")
    suspend fun updateEmployee(
        @Path("employee_id") employeeId: Int,
        @Body request: EmployeeRequest
    ): Response<SimpleResponse>

    @DELETE("api/employees/{employee_id}")
    suspend fun deleteEmployee(@Path("employee_id") employeeId: Int): Response<SimpleResponse>

    // Service CRUD
    @POST("api/services")
    suspend fun addService(@Body request: ServiceRequest): Response<SimpleResponse>

    @PUT("api/services/{service_id}")
    suspend fun updateService(
        @Path("service_id") serviceId: Int,
        @Body request: ServiceRequest
    ): Response<SimpleResponse>

    @DELETE("api/services/{service_id}")
    suspend fun deleteService(@Path("service_id") serviceId: Int): Response<SimpleResponse>

}