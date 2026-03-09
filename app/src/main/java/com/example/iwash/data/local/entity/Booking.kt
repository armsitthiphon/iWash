package com.example.iwash.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "booking",
    foreignKeys = [
        ForeignKey(
            entity = Car::class,
            parentColumns = ["car_id"],
            childColumns = ["car_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Employee::class,
            parentColumns = ["employee_id"],
            childColumns = ["employee_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class Booking(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "booking_id")
    val bookingId: Int = 0,

    @ColumnInfo(name = "booking_date")
    val bookingDate: Long, // Timestamp

    @ColumnInfo(name = "booking_time")
    val bookingTime: String, // "09:00", "10:00", etc.

    @ColumnInfo(name = "status")
    val status: String, // "รอดำเนินการ", "กำลังซัก", "เสร็จสิ้น"

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "update_at")
    val updateAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "delete_at")
    val deleteAt: Long? = null,

    @ColumnInfo(name = "car_id", index = true)
    val carId: Int,

    @ColumnInfo(name = "employee_id", index = true)
    val employeeId: Int? = null
)