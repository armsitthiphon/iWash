package com.example.iwash.util

object Constants {

    // User Types
    const val USER_TYPE_USER = "User"
    const val USER_TYPE_MANAGER = "Manager"
    const val USER_TYPE_EMPLOYEE = "Employee"

    // Booking Status (English values stored in DB)
    const val STATUS_PENDING = "pending"
    const val STATUS_CONFIRMED = "confirmed"
    const val STATUS_WASHING = "washing"
    const val STATUS_IN_PROGRESS = "in_progress"
    const val STATUS_COMPLETED = "completed"

    // Payment Status
    const val PAYMENT_STATUS_PAID = "ชำระแล้ว"
    const val PAYMENT_STATUS_PENDING = "รอชำระ"

    // Payment Methods
    const val PAYMENT_METHOD_CASH = "เงินสด"
    const val PAYMENT_METHOD_TRANSFER = "โอน"
    const val PAYMENT_METHOD_CREDIT = "บัตรเครดิต"

    // Employee Status
    const val EMPLOYEE_STATUS_ACTIVE = "Active"
    const val EMPLOYEE_STATUS_INACTIVE = "Inactive"

    // Time Slots
    val TIME_SLOTS = listOf(
        "09:00", "10:00", "11:00", "12:00",
        "13:00", "14:00", "15:00", "16:00",
        "17:00", "18:00"
    )
}