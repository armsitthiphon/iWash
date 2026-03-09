package com.example.iwash.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "car_type")
data class CarType(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "cartype_id")
    val cartypeId: Int = 0,

    @ColumnInfo(name = "cartype_name")
    val cartypeName: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "update_at")
    val updateAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "delete_at")
    val deleteAt: Long? = null
)