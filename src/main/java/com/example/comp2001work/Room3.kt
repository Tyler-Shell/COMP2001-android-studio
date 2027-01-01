
package com.example.comp2001work

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class Room3 : AppCompatActivity() {

    private lateinit var home_button: Button
    private lateinit var bookingsContainer: LinearLayout
    private lateinit var roomDatabase: RoomBookingDatabaseHelper

    private var loggedInUserId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_room3)

        home_button = findViewById(R.id.home2)
        bookingsContainer = findViewById(R.id.room3BookingsContainer)

        roomDatabase = RoomBookingDatabaseHelper(this)

        val session = getSharedPreferences(
            "LoginSession",
            MODE_PRIVATE
        )

        loggedInUserId = session.getInt("userId", -1)

        displayAvailableSlots()

        home_button.setOnClickListener {
            startActivity(Intent(this, home::class.java))
        }
    }

    private fun displayAvailableSlots() {

        bookingsContainer.removeAllViews()

        val bookings = roomDatabase.getFreeRoomBookings(3)

        if (bookings.isEmpty()) {

            val message = TextView(this).apply {
                text = "No available booking slots."
                textSize = 18f
                setPadding(16, 16, 16, 16)
            }

            bookingsContainer.addView(message)
            return
        }

        var previousDate = ""

        bookings.forEach { booking ->

            if (booking.date != previousDate) {

                val dateHeading = TextView(this).apply {
                    text = "\n${booking.date}"
                    textSize = 20f
                    setPadding(16, 20, 16, 10)
                }

                bookingsContainer.addView(dateHeading)
                previousDate = booking.date
            }

            val slotButton = Button(this).apply {

                text = "${booking.timePeriod} - FREE"

                setOnClickListener {

                    if (loggedInUserId == -1) {
                        Toast.makeText(
                            this@Room3,
                            "Please log in again",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnClickListener
                    }

                    val success = roomDatabase.requestBooking(
                        booking.bookingId,
                        loggedInUserId
                    )

                    if (success) {

                        Toast.makeText(
                            this@Room3,
                            "Booking submitted for manager approval",
                            Toast.LENGTH_LONG
                        ).show()

                        displayAvailableSlots()

                    } else {

                        Toast.makeText(
                            this@Room3,
                            "This slot is no longer available",
                            Toast.LENGTH_SHORT
                        ).show()

                        displayAvailableSlots()
                    }
                }
            }

            bookingsContainer.addView(slotButton)
        }
    }
    override fun onResume() {
        super.onResume()

        if (::roomDatabase.isInitialized) {
            displayAvailableSlots()
        }
    }
}
