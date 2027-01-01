package com.example.comp2001work

data class BookingHistory(
    val historyId: Int,
    val bookingId: Int,
    val roomId: Int,
    val date: String,
    val startHour: Int,
    val action: String,
    val occurredAt: String
)