package com.example.iwash.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.iwash.data.local.entity.Booking

@Dao
interface BookingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(booking: Booking): Long

    @Update
    suspend fun update(booking: Booking)

    @Delete
    suspend fun delete(booking: Booking)

    @Query("SELECT * FROM booking WHERE booking_id = :bookingId AND delete_at IS NULL")
    suspend fun getBookingById(bookingId: Int): Booking?

    @Query("SELECT * FROM booking WHERE delete_at IS NULL ORDER BY booking_date DESC, booking_time DESC")
    fun getAllBookings(): LiveData<List<Booking>>

    @Query("SELECT * FROM booking WHERE car_id IN (SELECT car_id FROM car WHERE user_id = :userId) AND delete_at IS NULL ORDER BY booking_date DESC, booking_time DESC")
    fun getBookingsByUserId(userId: Int): LiveData<List<Booking>>

    @Query("SELECT * FROM booking WHERE employee_id = :employeeId AND delete_at IS NULL ORDER BY booking_date DESC, booking_time DESC")
    fun getBookingsByEmployeeId(employeeId: Int): LiveData<List<Booking>>

    @Query("SELECT * FROM booking WHERE status = :status AND delete_at IS NULL ORDER BY booking_date DESC, booking_time DESC")
    fun getBookingsByStatus(status: String): LiveData<List<Booking>>

    @Query("UPDATE booking SET status = :status, update_at = :updateAt WHERE booking_id = :bookingId")
    suspend fun updateBookingStatus(bookingId: Int, status: String, updateAt: Long = System.currentTimeMillis())

    @Query("UPDATE booking SET employee_id = :employeeId, update_at = :updateAt WHERE booking_id = :bookingId")
    suspend fun assignEmployee(bookingId: Int, employeeId: Int, updateAt: Long = System.currentTimeMillis())
}