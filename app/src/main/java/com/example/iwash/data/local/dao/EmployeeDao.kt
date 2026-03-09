package com.example.iwash.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.iwash.data.local.entity.Employee

@Dao
interface EmployeeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(employee: Employee): Long

    @Update
    suspend fun update(employee: Employee)

    @Delete
    suspend fun delete(employee: Employee)

    @Query("SELECT * FROM employee WHERE employee_id = :employeeId AND delete_at IS NULL")
    suspend fun getEmployeeById(employeeId: Int): Employee?

    @Query("SELECT * FROM employee WHERE delete_at IS NULL ORDER BY created_at DESC")
    fun getAllEmployees(): LiveData<List<Employee>>

    @Query("SELECT * FROM employee WHERE status = 'Active' AND delete_at IS NULL ORDER BY full_name ASC")
    fun getActiveEmployees(): LiveData<List<Employee>>

    @Query("UPDATE employee SET delete_at = :deleteAt WHERE employee_id = :employeeId")
    suspend fun softDelete(employeeId: Int, deleteAt: Long = System.currentTimeMillis())
}