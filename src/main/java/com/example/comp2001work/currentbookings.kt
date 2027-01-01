
package com.example.comp2001work

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class currentbookings : AppCompatActivity() {

    private lateinit var dbHelper: RoomBookingDatabaseHelper
    private lateinit var bookingsContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_currentbookings)

        dbHelper = RoomBookingDatabaseHelper(this)

        bookingsContainer = findViewById(
            R.id.currentBookingsContainer
        )

        findViewById<Button>(R.id.home2).setOnClickListener {

            val session = getSharedPreferences(
                "LoginSession",
                MODE_PRIVATE
            )

            val userId = session.getInt("userId", -1)

            val userDatabase = DatabaseHelper(this)
            val user = userDatabase.getUserById(userId)

            if (user != null) {

                val intent = when (user.status) {

                    "Manager" -> Intent(this, homemanager::class.java)

                    "Employee" -> Intent(this, home::class.java)

                    else -> null
                }

                if (intent != null) {
                    startActivity(intent)
                    finish()
                }

            } else {

                Toast.makeText(
                    this,
                    "Please log in again",
                    Toast.LENGTH_SHORT
                ).show()

                startActivity(Intent(this, login::class.java))
                finish()
            }
        }

        displayBookings()
    }

    override fun onResume() {
        super.onResume()

        if (::dbHelper.isInitialized) {
            displayBookings()
        }
    }

    private fun displayBookings() {

        bookingsContainer.removeAllViews()

        val session = getSharedPreferences(
            "LoginSession",
            MODE_PRIVATE
        )

        val userId = session.getInt("userId", -1)

        if (userId == -1) {

            Toast.makeText(
                this,
                "Please log in again",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val bookings = dbHelper.getUserBookings(userId)

        if (bookings.isEmpty()) {

            addText(
                "You have no current bookings or requests.",
                18f,
                true
            )

            return
        }

        bookings.forEach { booking ->

            val slotLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 16, 16, 16)
                setBackgroundResource(R.drawable.circle)
            }

            val roomName = TextView(this).apply {
                text = "Room ${booking.roomId}"
                textSize = 20f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.BLACK)
            }

            slotLayout.addView(roomName)

            val dateText = TextView(this).apply {
                text = booking.date
                textSize = 16f
                setTextColor(Color.BLACK)
            }

            slotLayout.addView(dateText)

            val start = String.format(
                "%02d:00",
                booking.startHour
            )

            val end = String.format(
                "%02d:00",
                (booking.startHour + 2) % 24
            )

            val timeText = TextView(this).apply {
                text = "$start - $end"
                textSize = 17f
                setTextColor(Color.BLACK)
            }

            slotLayout.addView(timeText)

            val statusText = TextView(this).apply {

                text = when (booking.status) {

                    RoomBookingDatabaseHelper.AWAITING_REVIEW ->
                        "Status: Awaiting Manager Review"

                    RoomBookingDatabaseHelper.BOOKED ->
                        "Status: Confirmed Booking"

                    else -> booking.status
                }

                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.BLACK)
                setPadding(0, 8, 0, 0)
            }

            slotLayout.addView(statusText)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.setMargins(0, 8, 0, 8)

            bookingsContainer.addView(slotLayout, params)
        }
    }

    private fun addText(
        message: String,
        size: Float,
        bold: Boolean
    ) {

        val text = TextView(this).apply {
            text = message
            textSize = size
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
            setPadding(16, 24, 16, 24)

            if (bold) {
                setTypeface(null, Typeface.BOLD)
            }
        }

        bookingsContainer.addView(text)
    }
}
