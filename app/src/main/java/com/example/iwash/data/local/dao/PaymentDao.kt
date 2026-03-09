package com.example.iwash.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.iwash.data.local.entity.Payment

@Dao
interface PaymentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: Payment): Long

    @Update
    suspend fun update(payment: Payment)

    @Delete
    suspend fun delete(payment: Payment)

    @Query("SELECT * FROM payment WHERE payment_id = :paymentId AND delete_at IS NULL")
    suspend fun getPaymentById(paymentId: Int): Payment?

    @Query("SELECT * FROM payment WHERE booking_id = :bookingId AND delete_at IS NULL")
    suspend fun getPaymentByBookingId(bookingId: Int): Payment?

    @Query("SELECT * FROM payment WHERE delete_at IS NULL ORDER BY payment_date DESC")
    fun getAllPayments(): LiveData<List<Payment>>
}