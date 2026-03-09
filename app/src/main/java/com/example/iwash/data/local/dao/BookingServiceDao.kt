package com.example.iwash.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.iwash.data.local.entity.BookingService

@Dao
interface BookingServiceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookingService: BookingService): Long

    @Update
    suspend fun update(bookingService: BookingService)

    @Delete
    suspend fun delete(bookingService: BookingService)

    @Query("SELECT * FROM booking_service WHERE booking_service_id = :bookingServiceId AND delete_at IS NULL")
    suspend fun getBookingServiceById(bookingServiceId: Int): BookingService?

    @Query("SELECT * FROM booking_service WHERE booking_id = :bookingId AND delete_at IS NULL")
    fun getBookingServicesByBookingId(bookingId: Int): LiveData<List<BookingService>>

    @Query("SELECT * FROM booking_service WHERE booking_id = :bookingId AND delete_at IS NULL")
    suspend fun getBookingServicesByBookingIdSync(bookingId: Int): List<BookingService>

    @Query("SELECT SUM(sub_total) FROM booking_service WHERE booking_id = :bookingId AND delete_at IS NULL")
    suspend fun getTotalAmountByBookingId(bookingId: Int): Double?
}