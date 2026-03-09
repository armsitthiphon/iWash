package com.example.iwash.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "payment",
    foreignKeys = [
        ForeignKey(
            entity = Booking::class,
            parentColumns = ["booking_id"],
            childColumns = ["booking_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Payment(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "payment_id")
    val paymentId: Int = 0,

    @ColumnInfo(name = "amount")
    val amount: Double,

    @ColumnInfo(name = "payment_method")
    val paymentMethod: String, // "เงินสด", "โอน", "บัตรเครดิต"

    @ColumnInfo(name = "payment_status")
    val paymentStatus: String, // "ชำระแล้ว", "รอชำระ"

    @ColumnInfo(name = "payment_date")
    val paymentDate: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "update_at")
    val updateAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "delete_at")
    val deleteAt: Long? = null,

    @ColumnInfo(name = "booking_id", index = true)
    val bookingId: Int
)