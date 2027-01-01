package com.example.comp2001work

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

open class ManagerRoomActivity : AppCompatActivity() {

    protected open val roomId: Int = 1
    protected open val layoutId: Int = R.layout.activity_manager_room1
    protected open val containerId: Int = R.id.managerRoom1BookingsContainer

    private lateinit var bookingsContainer: LinearLayout
    private lateinit var roomDatabase: RoomBookingDatabaseHelper
    private lateinit var userDatabase: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(layoutId)

        bookingsContainer = findViewById(containerId)

        roomDatabase = RoomBookingDatabaseHelper(this)
        userDatabase = DatabaseHelper(this)

        findViewById<Button>(R.id.home2).setOnClickListener {
            startActivity(Intent(this, homemanager::class.java))
            finish()
        }

        displayBookings()
    }

    override fun onResume() {
        super.onResume()

        if (::roomDatabase.isInitialized) {
            displayBookings()
        }
    }

    private fun displayBookings() {

        bookingsContainer.removeAllViews()

        val bookings = roomDatabase.getRoomBookings(roomId)

        if (bookings.isEmpty()) {
            addText("No booking slots available.")
            return
        }

        var previousDate = ""

        bookings.forEach { booking ->

            if (booking.date != previousDate) {

                addText(
                    "\n${booking.date}",
                    21f,
                    true
                )

                previousDate = booking.date
            }

            val start = String.format(
                "%02d:00",
                booking.startHour
            )

            val end = String.format(
                "%02d:00",
                (booking.startHour + 2) % 24
            )

            val slotLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(12, 12, 12, 12)
                setBackgroundResource(R.drawable.circle)
            }

            val slotTitle = TextView(this).apply {
                text = "$start - $end"
                textSize = 18f
                setTextColor(android.graphics.Color.BLACK)
            }

            slotLayout.addView(slotTitle)

            val statusText = TextView(this).apply {
                text = "Status: ${booking.status.replace("_", " ")}"
                textSize = 16f
                setTextColor(android.graphics.Color.BLACK)
                setPadding(0, 6, 0, 6)
            }

            slotLayout.addView(statusText)

            if (booking.userId != null) {

                val employee = userDatabase.getUserById(
                    booking.userId
                )

                val employeeText = TextView(this).apply {
                    text = "Requested by: ${
                        employee?.username ?: "Unknown user"
                    }"
                    textSize = 14f
                    setTextColor(android.graphics.Color.BLACK)
                }

                slotLayout.addView(employeeText)
            }

            when (booking.status) {

                RoomBookingDatabaseHelper.AWAITING_REVIEW -> {

                    val approveButton = Button(this).apply {
                        text = "Approve booking"

                        setOnClickListener {

                            if (roomDatabase.approveBooking(
                                    booking.bookingId
                                )
                            ) {
                                Toast.makeText(
                                    this@ManagerRoomActivity,
                                    "Booking approved",
                                    Toast.LENGTH_SHORT
                                ).show()

                                displayBookings()
                            }
                        }
                    }

                    slotLayout.addView(approveButton)

                    val rejectButton = Button(this).apply {
                        text = "Reject request"

                        setOnClickListener {

                            if (roomDatabase.rejectBooking(
                                    booking.bookingId
                                )
                            ) {
                                Toast.makeText(
                                    this@ManagerRoomActivity,
                                    "Booking rejected",
                                    Toast.LENGTH_SHORT
                                ).show()

                                displayBookings()
                            }
                        }
                    }

                    slotLayout.addView(rejectButton)
                }

                RoomBookingDatabaseHelper.BOOKED -> {

                    val cancelButton = Button(this).apply {
                        text = "Cancel booking"

                        setOnClickListener {

                            if (roomDatabase.cancelBooking(
                                    booking.bookingId
                                )
                            ) {
                                Toast.makeText(
                                    this@ManagerRoomActivity,
                                    "Booking cancelled",
                                    Toast.LENGTH_SHORT
                                ).show()

                                displayBookings()
                            }
                        }
                    }

                    slotLayout.addView(cancelButton)
                }

                RoomBookingDatabaseHelper.FREE -> {

                    val bookButton = Button(this).apply {
                        text = "Book room"

                        setOnClickListener {

                            val session = getSharedPreferences(
                                "LoginSession",
                                MODE_PRIVATE
                            )

                            val managerId = session.getInt("userId", -1)

                            if (managerId == -1) {

                                Toast.makeText(
                                    this@ManagerRoomActivity,
                                    "Please log in again",
                                    Toast.LENGTH_SHORT
                                ).show()

                                return@setOnClickListener
                            }

                            val success = roomDatabase.autoApproveManagerBooking(
                                booking.bookingId,
                                managerId
                            )

                            if (success) {

                                Toast.makeText(
                                    this@ManagerRoomActivity,
                                    "Room booked successfully!",
                                    Toast.LENGTH_LONG
                                ).show()

                                displayBookings()

                            } else {

                                Toast.makeText(
                                    this@ManagerRoomActivity,
                                    "This slot is no longer available",
                                    Toast.LENGTH_SHORT
                                ).show()

                                displayBookings()
                            }
                        }
                    }

                    slotLayout.addView(bookButton)
                }
            }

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
        size: Float = 16f,
        bold: Boolean = false
    ) {

        val text = TextView(this).apply {
            text = message
            textSize = size
            setTextColor(android.graphics.Color.BLACK)

            if (bold) {
                setTypeface(null, android.graphics.Typeface.BOLD)
            }

            setPadding(12, 12, 12, 12)
        }

        bookingsContainer.addView(text)
    }
}