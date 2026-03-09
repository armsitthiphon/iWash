package com.example.iwash.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "booking_service",
    foreignKeys = [
        ForeignKey(
            entity = Booking::class,
            parentColumns = ["booking_id"],
            childColumns = ["booking_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Service::class,
            parentColumns = ["service_id"],
            childColumns = ["service_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class BookingService(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "booking_service_id")
    val bookingServiceId: Int = 0,

    @ColumnInfo(name = "price")
    val price: Double,

    @ColumnInfo(name = "qty")
    val qty: Int = 1,

    @ColumnInfo(name = "sub_total")
    val subTotal: Double,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "update_at")
    val updateAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "delete_at")
    val deleteAt: Long? = null,

    @ColumnInfo(name = "booking_id", index = true)
    val bookingId: Int,

    @ColumnInfo(name = "service_id", index = true)
    val serviceId: Int
)