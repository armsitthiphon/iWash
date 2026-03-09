package com.example.iwash.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.iwash.data.local.entity.CarType

@Dao
interface CarTypeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(carType: CarType): Long

    @Update
    suspend fun update(carType: CarType)

    @Delete
    suspend fun delete(carType: CarType)

    @Query("SELECT * FROM car_type WHERE cartype_id = :cartypeId AND delete_at IS NULL")
    suspend fun getCarTypeById(cartypeId: Int): CarType?

    @Query("SELECT * FROM car_type WHERE delete_at IS NULL ORDER BY cartype_name ASC")
    fun getAllCarTypes(): LiveData<List<CarType>>

    @Query("SELECT * FROM car_type WHERE delete_at IS NULL ORDER BY cartype_name ASC")
    suspend fun getAllCarTypesSync(): List<CarType>
}