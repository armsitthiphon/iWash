package com.example.iwash.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "car",
    foreignKeys = [
        ForeignKey(
            entity = CarType::class,
            parentColumns = ["cartype_id"],
            childColumns = ["cartype_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = User::class,
            parentColumns = ["user_id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Car(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "car_id")
    val carId: Int = 0,

    @ColumnInfo(name = "license_plate")
    val licensePlate: String,

    @ColumnInfo(name = "color")
    val color: String,

    @ColumnInfo(name = "brand")
    val brand: String,

    @ColumnInfo(name = "model")
    val model: String,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "update_at")
    val updateAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "delete_at")
    val deleteAt: Long? = null,

    @ColumnInfo(name = "cartype_id", index = true)
    val cartypeId: Int,

    @ColumnInfo(name = "user_id", index = true)
    val userId: Int
)