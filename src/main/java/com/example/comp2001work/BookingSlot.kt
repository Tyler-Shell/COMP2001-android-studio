
package com.example.comp2001work

data class BookingSlot(
    val bookingId: Int,
    val roomId: Int,
    val date: String,
    val startHour: Int,
    val userId: Int?,
    val status: String
) {
    val endHour: Int
        get() = startHour + 2

    val timePeriod: String
        get() = String.format(
            "%02d:00 - %02d:00",
            startHour,
            endHour
        )
}
