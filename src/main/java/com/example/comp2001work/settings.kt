package com.example.comp2001work

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.TextView

class settings : AppCompatActivity() {
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var logout_button: Button
    private lateinit var home_button: Button
    private lateinit var newPassword_button: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)

        dbHelper = DatabaseHelper(this)

        val session = getSharedPreferences(
            "LoginSession",
            MODE_PRIVATE
        )

        val userId = session.getInt("userId", -1)

        if (userId == -1) {
            finish()
            return
        }

        newPassword_button = findViewById<Button>(R.id.newP)
        logout_button = findViewById<Button>(R.id.logout)
        logout_button.setOnClickListener {
            val intent = Intent(this, login::class.java)
            startActivity(intent)
        }

        home_button = findViewById<Button>(R.id.home)
        home_button.setOnClickListener {
            val intent = Intent(this, home::class.java)
            startActivity(intent)
        }
    }
}