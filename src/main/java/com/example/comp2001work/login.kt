package com.example.comp2001work

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class login : AppCompatActivity() {
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var login_button: Button
    private lateinit var login2_button: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)

        val etName = findViewById<EditText>(R.id.username)
        val etPassword = findViewById<EditText>(R.id.password)
        val btnLogin = findViewById<Button>(R.id.login)

        btnLogin.setOnClickListener {

            val username = etName.text.toString().trim()
            val password = etPassword.text.toString()


            val user = dbHelper.loginUser(username, password)

            if (user != null) {

                val session = getSharedPreferences(
                    "LoginSession",
                    MODE_PRIVATE
                )

                session.edit()
                    .putInt("userId", user.id)
                    .apply()

                when (user.status) {

                    "Manager" -> {
                        startActivity(
                            Intent(this, homemanager::class.java)
                        )
                    }

                    "Employee" -> {
                        startActivity(
                            Intent(this, home::class.java)
                        )
                    }
                }

            } else {

                Toast.makeText(
                    this,
                    "Invalid email or password",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}