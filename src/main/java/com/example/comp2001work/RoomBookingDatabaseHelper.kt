
package com.example.comp2001work

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale

class RoomBookingDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "RoomBookingDB", null, 2) {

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
        createBookingHistoryTable(db)
        generateBookingSlots(db)
    }

    private fun createBookingHistoryTable(db: SQLiteDatabase) {

        db.execSQL("""
        CREATE TABLE IF NOT EXISTS booking_history (
            history_id INTEGER PRIMARY KEY AUTOINCREMENT,
            booking_id INTEGER NOT NULL,
            room_id INTEGER NOT NULL,
            booking_date TEXT NOT NULL,
            start_hour INTEGER NOT NULL,
            user_id INTEGER NOT NULL,
            booking_action TEXT NOT NULL,
            occurred_at TEXT NOT NULL
        )
    """)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        if (oldVersion < 2) {
            createBookingHistoryTable(db)
        }
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        removeExpiredBookings(db)
        generateBookingSlots(db)
    }

    private fun recordBookingHistory(
        db: SQLiteDatabase,
        bookingId: Int,
        userId: Int,
        action: String
    ) {

        db.rawQuery(
            """
        SELECT room_id, booking_date, start_hour
        FROM bookings
        WHERE booking_id = ?
        """.trimIndent(),
            arrayOf(bookingId.toString())
        ).use { cursor ->

            if (cursor.moveToFirst()) {

                val values = ContentValues().apply {
                    put("booking_id", bookingId)
                    put("room_id", cursor.getInt(0))
                    put("booking_date", cursor.getString(1))
                    put("start_hour", cursor.getInt(2))
                    put("user_id", userId)
                    put("booking_action", action)

                    put(
                        "occurred_at",
                        SimpleDateFormat(
                            "yyyy-MM-dd HH:mm:ss",
                            Locale.UK
                        ).format(java.util.Date())
                    )
                }

                db.insertOrThrow(
                    "booking_history",
                    null,
                    values
                )
            }
        }
    }

    private fun generateBookingSlots(db: SQLiteDatabase) {

        val formatter = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.UK
        )

        val calendar = Calendar.getInstance()


        val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
        val currentMinute = calendar.get(Calendar.MINUTE)

        var startHour = ((currentHour + 1) / 2) * 2


        if (startHour >= 24) {
            calendar.add(Calendar.DAY_OF_MONTH, 1)
            startHour = 0
        }

        db.beginTransaction()

        try {

            for (day in 0 until DATABASE_DAYS) {

                val date = formatter.format(calendar.time)

                val firstHour = if (day == 0) startHour else 0

                for (roomId in 1..3) {

                    for (hour in firstHour until 24 step SLOT_DURATION) {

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

        val db = writableDatabase

        val values = ContentValues().apply {
            put("user_id", userId)
            put("status", AWAITING_REVIEW)
        }

        val updated = db.update(
            "bookings",
            values,
            "booking_id = ? AND status = ?",
            arrayOf(bookingId.toString(), FREE)
        )

        if (updated > 0) {
            recordBookingHistory(
                db, bookingId, userId, "REQUESTED"
            )
        }

        return updated > 0
    }

    fun approveBooking(bookingId: Int): Boolean {

        val db = writableDatabase

        val userId = getBookingUserId(db, bookingId) ?: return false

        val values = ContentValues().apply {
            put("status", BOOKED)
        }

        val updated = db.update(
            "bookings",
            values,
            "booking_id = ? AND status = ?",
            arrayOf(bookingId.toString(), AWAITING_REVIEW)
        )

        if (updated > 0) {
            recordBookingHistory(
                db, bookingId, userId, "APPROVED"
            )
        }

        return updated > 0
    }

    fun getUserBookingHistory(userId: Int): List<BookingHistory> {

        val history = mutableListOf<BookingHistory>()

        val db = readableDatabase

        db.rawQuery(
            """
        SELECT history_id, booking_id, room_id,
       booking_date, start_hour, booking_action, occurred_at
        FROM booking_history
        WHERE user_id = ?
        ORDER BY occurred_at DESC, history_id DESC
        """.trimIndent(),
            arrayOf(userId.toString())
        ).use { cursor ->

            while (cursor.moveToNext()) {

                history.add(
                    BookingHistory(
                        historyId = cursor.getInt(0),
                        bookingId = cursor.getInt(1),
                        roomId = cursor.getInt(2),
                        date = cursor.getString(3),
                        startHour = cursor.getInt(4),
                        action = cursor.getString(5),
                        occurredAt = cursor.getString(6)
                    )
                )
            }
        }

        return history
    }
    private fun getBookingUserId(
        db: SQLiteDatabase,
        bookingId: Int
    ): Int? {

        db.rawQuery(
            "SELECT user_id FROM bookings WHERE booking_id = ?",
            arrayOf(bookingId.toString())
        ).use { cursor ->

            if (cursor.moveToFirst() && !cursor.isNull(0)) {
                return cursor.getInt(0)
            }
        }

        return null
    }
    fun rejectBooking(bookingId: Int): Boolean {

        val db = writableDatabase

        val userId = getBookingUserId(db, bookingId) ?: return false

        val values = ContentValues().apply {
            put("status", FREE)
            putNull("user_id")
        }

        val updated = db.update(
            "bookings",
            values,
            "booking_id = ? AND status = ?",
            arrayOf(bookingId.toString(), AWAITING_REVIEW)
        )

        if (updated > 0) {
            recordBookingHistory(
                db, bookingId, userId, "DENIED"
            )
        }

        return updated > 0
    }
    private fun removeExpiredBookings(db: SQLiteDatabase) {

        val formatter = SimpleDateFormat(
            "yyyy-MM-dd HH:mm",
            Locale.UK
        )

        val calendar = Calendar.getInstance()

        calendar.add(Calendar.HOUR_OF_DAY, -2)

        val cutoffTime = calendar.timeInMillis

        val cursor = db.rawQuery(
            """
        SELECT booking_id, booking_date, start_hour
        FROM bookings
        """.trimIndent(),
            null
        )

        val expiredIds = mutableListOf<String>()

        cursor.use {

            while (it.moveToNext()) {

                val bookingId = it.getInt(0)
                val date = it.getString(1)
                val startHour = it.getInt(2)

                val bookingStart = formatter.parse(
                    "$date ${String.format("%02d", startHour)}:00"
                )

                if (bookingStart != null) {

                    val bookingEnd = bookingStart.time +
                            SLOT_DURATION * 60 * 60 * 1000L

                    if (bookingEnd <= cutoffTime) {
                        expiredIds.add(bookingId.toString())
                    }
                }
            }
        }

        expiredIds.forEach { id ->

            db.delete(
                "bookings",
                "booking_id = ?",
                arrayOf(id)
            )
        }
    }

    fun getFreeRoomBookings(roomId: Int): List<BookingSlot> {

        val bookings = mutableListOf<BookingSlot>()

        val db = readableDatabase

        db.rawQuery(
            """
        SELECT booking_id, room_id, booking_date,
               start_hour, user_id, status
        FROM bookings
        WHERE room_id = ? AND status = ?
        ORDER BY booking_date, start_hour
        """.trimIndent(),
            arrayOf(roomId.toString(), FREE)
        ).use { cursor ->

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
        android.util.Log.d(
            "BOOKING_DEBUG",
            "Free bookings for room $roomId: ${bookings.size}"
        )
        return bookings
    }
    fun cancelBooking(bookingId: Int): Boolean {

        val db = writableDatabase

        val userId = getBookingUserId(db, bookingId) ?: return false

        val values = ContentValues().apply {
            put("status", FREE)
            putNull("user_id")
        }

        val updated = db.update(
            "bookings",
            values,
            "booking_id = ? AND status = ?",
            arrayOf(bookingId.toString(), BOOKED)
        )

        if (updated > 0) {
            recordBookingHistory(
                db, bookingId, userId, "CANCELLED"
            )
        }

        return updated > 0
    }
    fun autoApproveManagerBooking(
        bookingId: Int,
        managerId: Int
    ): Boolean {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("user_id", managerId)
            put("status", BOOKED)
        }

        val updated = db.update(
            "bookings",
            values,
            "booking_id = ? AND status = ?",
            arrayOf(bookingId.toString(), FREE)
        )

        if (updated > 0) {

            recordBookingHistory(
                db, bookingId, managerId, "REQUESTED"
            )

            recordBookingHistory(
                db, bookingId, managerId, "AUTO_APPROVED"
            )
        }

        return updated > 0
    }
    fun getUserBookings(userId: Int): List<BookingSlot> {

        val bookings = mutableListOf<BookingSlot>()

        val db = readableDatabase

        db.rawQuery(
            """
        SELECT booking_id, room_id, booking_date,
               start_hour, user_id, status
        FROM bookings
        WHERE user_id = ?
        AND status IN (?, ?)
        ORDER BY booking_date, start_hour
        """.trimIndent(),
            arrayOf(
                userId.toString(),
                AWAITING_REVIEW,
                BOOKED
            )
        ).use { cursor ->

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
}
