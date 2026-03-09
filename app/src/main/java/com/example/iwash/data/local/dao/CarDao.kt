package com.example.iwash.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.iwash.data.local.entity.Car

@Dao
interface CarDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(car: Car): Long

    @Update
    suspend fun update(car: Car)

    @Delete
    suspend fun delete(car: Car)

    @Query("SELECT * FROM car WHERE car_id = :carId AND delete_at IS NULL")
    suspend fun getCarById(carId: Int): Car?

    @Query("SELECT * FROM car WHERE user_id = :userId AND delete_at IS NULL ORDER BY created_at DESC")
    fun getCarsByUserId(userId: Int): LiveData<List<Car>>

    @Query("SELECT * FROM car WHERE delete_at IS NULL ORDER BY created_at DESC")
    fun getAllCars(): LiveData<List<Car>>

    @Query("UPDATE car SET delete_at = :deleteAt WHERE car_id = :carId")
    suspend fun softDelete(carId: Int, deleteAt: Long = System.currentTimeMillis())
}