package com.example.iwash.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "employee")
data class Employee(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "employee_id")
    val employeeId: Int = 0,

    @ColumnInfo(name = "full_name")
    val fullName: String,

    @ColumnInfo(name = "position")
    val position: String,

    @ColumnInfo(name = "phone")
    val phone: String,

    @ColumnInfo(name = "hire_date")
    val hireDate: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "status")
    val status: String, // "Active", "Inactive"

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "update_at")
    val updateAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "delete_at")
    val deleteAt: Long? = null
)