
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

class notis : AppCompatActivity() {

    private lateinit var dbHelper: RoomBookingDatabaseHelper
    private lateinit var historyContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_notis)

        dbHelper = RoomBookingDatabaseHelper(this)

        historyContainer = findViewById(
            R.id.bookingHistoryContainer
        )

        findViewById<Button>(R.id.home2).setOnClickListener {
            startActivity(Intent(this, home::class.java))
            finish()
        }

        displayHistory()
    }

    override fun onResume() {
        super.onResume()

        if (::dbHelper.isInitialized) {
            displayHistory()
        }
    }

    private fun displayHistory() {

        historyContainer.removeAllViews()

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

            startActivity(Intent(this, login::class.java))
            finish()
            return
        }

        val history = dbHelper.getUserBookingHistory(userId)

        if (history.isEmpty()) {
            addText(
                "You have no booking history yet.",
                18f,
                true
            )
            return
        }

        history.forEach { item ->

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 16, 16, 16)
                setBackgroundResource(R.drawable.circle)
            }

            val roomText = TextView(this).apply {
                text = "Room ${item.roomId}"
                textSize = 20f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.BLACK)
            }

            card.addView(roomText)

            val dateText = TextView(this).apply {
                text = "Booking date: ${item.date}"
                textSize = 16f
                setTextColor(Color.BLACK)
            }

            card.addView(dateText)

            val timeText = TextView(this).apply {
                val start = String.format(
                    "%02d:00",
                    item.startHour
                )

                val end = String.format(
                    "%02d:00",
                    (item.startHour + 2) % 24
                )

                text = "Time: $start - $end"
                textSize = 16f
                setTextColor(Color.BLACK)
            }

            card.addView(timeText)

            val actionText = TextView(this).apply {

                text = when (item.action) {
                    "REQUESTED" -> "Booking requested"
                    "APPROVED" -> "Booking approved"
                    "AUTO_APPROVED" -> "Booking automatically approved"
                    "DENIED" -> "Booking denied"
                    "CANCELLED" -> "Booking cancelled"
                    else -> item.action
                }

                textSize = 17f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.BLACK)
                setPadding(0, 8, 0, 8)
            }

            card.addView(actionText)

            val timestampText = TextView(this).apply {
                text = "Occurred at: ${item.occurredAt}"
                textSize = 14f
                setTextColor(Color.DKGRAY)
            }

            card.addView(timestampText)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.setMargins(0, 8, 0, 8)

            historyContainer.addView(card, params)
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
            gravity = Gravity.CENTER
            setTextColor(Color.BLACK)
            setPadding(16, 24, 16, 24)

            if (bold) {
                setTypeface(null, Typeface.BOLD)
            }
        }

        historyContainer.addView(text)
    }
}
