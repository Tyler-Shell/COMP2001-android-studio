package com.example.comp2001work

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class guide : AppCompatActivity() {
    private lateinit var home2_button: Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_guide)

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
    }
}