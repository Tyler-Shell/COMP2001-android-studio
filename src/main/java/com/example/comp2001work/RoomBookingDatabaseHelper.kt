
package com.example.comp2001work

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale

class RoomBookingDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "RoomBookingDB", null, 1) {

    companion object {
        const val FREE = "FREE"
        const val AWAITING_REVIEW = "AWAITING_REVIEW"
        const val BOOKED = "BOOKED"

        private const val DATABASE_DAYS = 3
        private const val SLOT_DURATION = 2
    }

    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL("""
            CREATE TABLE rooms (
                room_id INTEGER PRIMARY KEY,
                room_name TEXT NOT NULL
            )
        """)


        db.execSQL("""
            CREATE TABLE bookings (
                booking_id INTEGER PRIMARY KEY AUTOINCREMENT,
                room_id INTEGER NOT NULL,
                booking_date TEXT NOT NULL,
                start_hour INTEGER NOT NULL,
                user_id INTEGER,
                status TEXT NOT NULL DEFAULT 'FREE',
                FOREIGN KEY (room_id) REFERENCES rooms(room_id),
                UNIQUE(room_id, booking_date, start_hour)
            )
        """)

        val rooms = listOf(
            "Room 1",
            "Room 2",
            "Room 3"
        )

        rooms.forEachIndexed { index, roomName ->

            val values = ContentValues().apply {
                put("room_id", index + 1)
                put("room_name", roomName)
            }

            db.insertOrThrow("rooms", null, values)
        }

        generateBookingSlots(db)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {

    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)

        generateBookingSlots(db)
    }

    private fun generateBookingSlots(db: SQLiteDatabase) {

        val formatter = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.UK
        )

        val calendar = Calendar.getInstance()

        db.beginTransaction()

        try {

            // Generate slots for today and the next two days
            for (day in 0 until DATABASE_DAYS) {

                val date = formatter.format(calendar.time)

                // Three rooms
                for (roomId in 1..3) {

                    // Twelve two-hour slots per day
                    for (hour in 0 until 24 step SLOT_DURATION) {

                        val values = ContentValues().apply {
                            put("room_id", roomId)
                            put("booking_date", date)
                            put("start_hour", hour)
                            put("status", FREE)
                        }

                        db.insertWithOnConflict(
                            "bookings",
                            null,
                            values,
                            SQLiteDatabase.CONFLICT_IGNORE
                        )
                    }
                }

                // Move to the next day
                calendar.add(Calendar.DAY_OF_MONTH, 1)
            }

            db.setTransactionSuccessful()

        } finally {
            db.endTransaction()
        }
    }

    fun getAllBookings(): List<BookingSlot> {

        val bookings = mutableListOf<BookingSlot>()

        val db = readableDatabase

        db.rawQuery("""
            SELECT booking_id, room_id, booking_date,
                   start_hour, user_id, status
            FROM bookings
            ORDER BY booking_date, room_id, start_hour
        """, null).use { cursor ->

            while (cursor.moveToNext()) {

                bookings.add(
                    BookingSlot(
                        bookingId = cursor.getInt(0),
                        roomId = cursor.getInt(1),
                        date = cursor.getString(2),
                        startHour = cursor.getInt(3),
                        userId = if (cursor.isNull(4))
                            null else cursor.getInt(4),
                        status = cursor.getString(5)
                    )
                )
            }
        }

        return bookings
    }

    fun getRoomBookings(roomId: Int): List<BookingSlot> {

        val bookings = mutableListOf<BookingSlot>()

        val db = readableDatabase

        db.rawQuery("""
            SELECT booking_id, room_id, booking_date,
                   start_hour, user_id, status
            FROM bookings
            WHERE room_id = ?
            ORDER BY booking_date, start_hour
        """, arrayOf(roomId.toString())).use { cursor ->

            while (cursor.moveToNext()) {

                bookings.add(
                    BookingSlot(
                        bookingId = cursor.getInt(0),
                        roomId = cursor.getInt(1),
                        date = cursor.getString(2),
                        startHour = cursor.getInt(3),
                        userId = if (cursor.isNull(4))
                            null else cursor.getInt(4),
                        status = cursor.getString(5)
                    )
                )
            }
        }

        return bookings
    }

    fun requestBooking(
        bookingId: Int,
        userId: Int
    ): Boolean {

        val values = ContentValues().apply {
            put("user_id", userId)
            put("status", AWAITING_REVIEW)
        }

        return writableDatabase.update(
            "bookings",
            values,
            "booking_id = ? AND status = ?",
            arrayOf(bookingId.toString(), FREE)
        ) > 0
    }

    fun approveBooking(bookingId: Int): Boolean {

        val values = ContentValues().apply {
            put("status", BOOKED)
        }

        return writableDatabase.update(
            "bookings",
            values,
            "booking_id = ? AND status = ?",
            arrayOf(bookingId.toString(), AWAITING_REVIEW)
        ) > 0
    }


    fun rejectBooking(bookingId: Int): Boolean {

        val values = ContentValues().apply {
            put("status", FREE)
            putNull("user_id")
        }

        return writableDatabase.update(
            "bookings",
            values,
            "booking_id = ? AND status = ?",
            arrayOf(bookingId.toString(), AWAITING_REVIEW)
        ) > 0
    }
}
