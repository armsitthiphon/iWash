package com.example.iwash.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.iwash.data.local.entity.Service

@Dao
interface ServiceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(service: Service): Long

    @Update
    suspend fun update(service: Service)

    @Delete
    suspend fun delete(service: Service)

    @Query("SELECT * FROM service WHERE service_id = :serviceId AND delete_at IS NULL")
    suspend fun getServiceById(serviceId: Int): Service?

    @Query("SELECT * FROM service WHERE delete_at IS NULL ORDER BY service_name ASC")
    fun getAllServices(): LiveData<List<Service>>

    @Query("SELECT * FROM service WHERE delete_at IS NULL ORDER BY service_name ASC")
    suspend fun getAllServicesSync(): List<Service>

    @Query("UPDATE service SET delete_at = :deleteAt WHERE service_id = :serviceId")
    suspend fun softDelete(serviceId: Int, deleteAt: Long = System.currentTimeMillis())
}