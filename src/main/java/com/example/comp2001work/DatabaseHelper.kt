package com.example.comp2001work

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "EmployeeDatabase"
        private const val DATABASE_VERSION = 1

        const val TABLE_NAME = "Employees"
        const val COL_ID = "employee_id"
        const val COL_NAME = "employee_name"
        const val COL_EMAIL = "employee_email"
        const val COL_USERNAME = "employee_username"
        const val COL_PASSWORD = "employee_password"
        const val COL_STATUS = "employee_status"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_NAME (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT NOT NULL,
                $COL_EMAIL TEXT NOT NULL,
                $COL_USERNAME TEXT NOT NULL,
                $COL_PASSWORD TEXT NOT NULL,
                $COL_STATUS TEXT NOT NULL
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    // INSERT
    fun insertEmployee(name: String, email: String, username: String, password: String, status: String): Boolean {
        val db = writableDatabase

        val values = ContentValues().apply {
            put(COL_NAME, name)
            put(COL_EMAIL, email)
            put(COL_USERNAME, username)
            put(COL_PASSWORD, password)
            put(COL_STATUS, status)
        }

        val result = db.insert(TABLE_NAME, null, values)
        db.close()

        return result != -1L
    }

    // READ
    fun getEmployees(): List<String> {
        val Employees = mutableListOf<String>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_NAME",
            null
        )

        cursor.use {
            while (it.moveToNext()) {
                val id = it.getInt(it.getColumnIndexOrThrow(COL_ID))
                val name = it.getString(
                    it.getColumnIndexOrThrow(COL_NAME)
                )
                val email = it.getString(
                    it.getColumnIndexOrThrow(COL_EMAIL)
                )
                val username = it.getString(
                    it.getColumnIndexOrThrow(COL_USERNAME)
                )
                val password = it.getString(
                    it.getColumnIndexOrThrow(COL_PASSWORD)
                )
                val status = it.getString(
                    it.getColumnIndexOrThrow(COL_STATUS)
                )

                Employees.add("$id - $name - $email - $username - $password - $status")
            }
        }

        db.close()
        return Employees
    }

    // UPDATE
    fun updateEmployee(id: Int, name: String, email: String, username: String, password: String, status: String): Boolean {
        val db = writableDatabase

        val values = ContentValues().apply {
            put(COL_NAME, name)
            put(COL_EMAIL, email)
            put(COL_USERNAME, username)
            put(COL_PASSWORD, password)
            put(COL_STATUS, status)
        }

        val result = db.update(
            TABLE_NAME,
            values,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )

        db.close()
        return result > 0
    }

    // DELETE
    fun deleteEmployee(id: Int): Boolean {
        val db = writableDatabase

        val result = db.delete(
            TABLE_NAME,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )

        db.close()
        return result > 0
    }
}