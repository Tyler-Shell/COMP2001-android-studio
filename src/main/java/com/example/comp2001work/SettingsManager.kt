
package com.example.comp2001work

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class SettingsManager : AppCompatActivity() {

    private lateinit var home3_button: Button
    private lateinit var logout_button: Button
    private lateinit var account_button: Button
    private lateinit var newPassword_button: Button

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings_manager)

        dbHelper = DatabaseHelper(this)

        val passNew = findViewById<EditText>(R.id.newP)

        // CHANGE PASSWORD
        newPassword_button =
            findViewById(R.id.passwordchange)

        newPassword_button.setOnClickListener {

            val newPassword = passNew.text.toString()

            if (newPassword.length < 8) {

                Toast.makeText(
                    this,
                    "Password must be at least 8 characters",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            // Retrieve logged-in user's ID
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

                return@setOnClickListener
            }

            // Update password in SQLite
            val success = dbHelper.updatePassword(
                userId,
                newPassword
            )

            if (success) {

                Toast.makeText(
                    this,
                    "Password changed successfully",
                    Toast.LENGTH_SHORT
                ).show()

                passNew.text.clear()

            } else {

                Toast.makeText(
                    this,
                    "Password change failed",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // LOGOUT
        logout_button = findViewById(R.id.logout)

        logout_button.setOnClickListener {

            getSharedPreferences(
                "LoginSession",
                MODE_PRIVATE
            ).edit().clear().apply()

            val intent = Intent(this, login::class.java)

            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
        }

        // CREATE ACCOUNT
        account_button = findViewById(R.id.account)

        account_button.setOnClickListener {
            val intent = Intent(this, account::class.java)
            startActivity(intent)
        }

        // HOME
        home3_button = findViewById(R.id.home2)

        home3_button.setOnClickListener {
            val intent = Intent(this, homemanager::class.java)
            startActivity(intent)
        }
    }

    override fun onDestroy() {
        dbHelper.close()
        super.onDestroy()
    }
}