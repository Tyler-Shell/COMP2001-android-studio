package com.example.comp2001work

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "UserDB", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE employees (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                password_hash TEXT NOT NULL,
                salt TEXT NOT NULL,
                status TEXT NOT NULL
            )
        """)
        val username = "Admin"
        val email = "admin@example.com"
        val password = "Admin"

        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)

        val saltString = salt.joinToString("") {
            "%02x".format(it.toInt() and 0xff)
        }

        val passwordHash = hashPassword(password, salt)

        val values = ContentValues().apply {
            put("username", username)
            put("email", email)
            put("password_hash", passwordHash)
            put("salt", saltString)
            put("status", "Manager")
        }

        db.insertOrThrow("employees", null, values)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {

    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)

        resetAdminPassword(db)
    }
    private fun hashPassword(password: String, salt: ByteArray): String {
        val spec = PBEKeySpec(password.toCharArray(), salt, 210000, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")

        return try {
            factory.generateSecret(spec).encoded.joinToString("") {
                "%02x".format(it.toInt() and 0xff)
            }
        } finally {
            spec.clearPassword()
        }
    }

    fun registerUser(
        username: String,
        email: String,
        password: String,
        status: String
    ): Boolean {

        if (status != "Employee" && status != "Manager") {
            return false
        }

        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)

        val saltString = salt.joinToString("") {
            "%02x".format(it.toInt() and 0xff)
        }

        val passwordHash = hashPassword(password, salt)

        val values = ContentValues().apply {
            put("username", username)
            put("email", email)
            put("password_hash", passwordHash)
            put("salt", saltString)
            put("status", status)
        }

        val db = writableDatabase

        return try {
            db.insertOrThrow("employees", null, values) != -1L
        } catch (e: android.database.sqlite.SQLiteConstraintException) {
            false
        }
    }

    fun loginUser(username: String, password: String): User? {

        val db = readableDatabase

        db.rawQuery(
            """
        SELECT id, username, email, password_hash, salt, status
        FROM employees
        WHERE username = ?
        """.trimIndent(),
            arrayOf(username.trim())
        ).use { cursor ->

            if (!cursor.moveToFirst()) return null

            val storedHash = cursor.getString(3)
            val saltString = cursor.getString(4)

            val salt = saltString.chunked(2).map {
                it.toInt(16).toByte()
            }.toByteArray()

            val enteredHash = hashPassword(password, salt)

            if (storedHash != enteredHash) return null

            return User(
                id = cursor.getInt(0),
                username = cursor.getString(1),
                email = cursor.getString(2),
                status = cursor.getString(5)
            )
        }
    }
    fun getUserById(userId: Int): User? {

        val db = readableDatabase

        db.rawQuery(
            """
        SELECT id, username, email, status
        FROM employees
        WHERE id = ?
        """.trimIndent(),
            arrayOf(userId.toString())
        ).use { cursor ->

            if (cursor.moveToFirst()) {

                return User(
                    id = cursor.getInt(0),
                    username = cursor.getString(1),
                    email = cursor.getString(2),
                    status = cursor.getString(3)
                )
            }
        }

        return null
    }
    fun updatePassword(userId: Int, newPassword: String): Boolean {

        if (newPassword.length < 8) {
            return false
        }

        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)

        val saltString = salt.joinToString("") {
            "%02x".format(it.toInt() and 0xff)
        }

        val passwordHash = hashPassword(newPassword, salt)

        val values = ContentValues().apply {
            put("password_hash", passwordHash)
            put("salt", saltString)
        }

        val db = writableDatabase

        return db.update(
            "employees",
            values,
            "id = ?",
            arrayOf(userId.toString())
        ) > 0
    }
    private fun resetAdminPassword(db: SQLiteDatabase) {

        val password = "ADMIN"

        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)

        val saltString = salt.joinToString("") {
            "%02x".format(it.toInt() and 0xff)
        }

        val passwordHash = hashPassword(password, salt)

        val values = ContentValues().apply {
            put("password_hash", passwordHash)
            put("salt", saltString)
            put("status", "Manager")
        }

        val updated = db.update(
            "employees",
            values,
            "email = ?",
            arrayOf("admin@example.com")
        )

        android.util.Log.d(
            "DatabaseHelper",
            "Admin reset. Rows updated: $updated"
        )
    }
}