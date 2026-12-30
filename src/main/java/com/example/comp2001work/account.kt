package com.example.comp2001work

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class account : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_account)

        dbHelper = DatabaseHelper(this)

        val etName = findViewById<EditText>(R.id.username)
        val etPassword = findViewById<EditText>(R.id.password)
        val etEmail = findViewById<EditText>(R.id.email)

        val btnCreateManager =
            findViewById<Button>(R.id.createmanager)

        val btnCreateEmployee =
            findViewById<Button>(R.id.createemployee)

        // CREATE MANAGER
        btnCreateManager.setOnClickListener {

            val username = etName.text.toString().trim()
            val password = etPassword.text.toString()
            val email = etEmail.text.toString().trim()

            if (username.isEmpty() ||
                email.isEmpty() ||
                password.isEmpty()) {

                Toast.makeText(
                    this,
                    "Please fill in all fields",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val success = dbHelper.registerUser(
                username,
                email,
                password,
                "Manager"
            )

            Toast.makeText(
                this,
                if (success) "Manager created successfully"
                else "Failed to create manager",
                Toast.LENGTH_SHORT
            ).show()
        }

        // CREATE EMPLOYEE
        btnCreateEmployee.setOnClickListener {

            val username = etName.text.toString().trim()
            val password = etPassword.text.toString()
            val email = etEmail.text.toString().trim()

            if (username.isEmpty() ||
                email.isEmpty() ||
                password.isEmpty()) {

                Toast.makeText(
                    this,
                    "Please fill in all fields",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val success = dbHelper.registerUser(
                username,
                email,
                password,
                "Employee"
            )

            Toast.makeText(
                this,
                if (success) "Employee created successfully"
                else "Failed to create employee",
                Toast.LENGTH_SHORT
            ).show()
        }

        // HOME BUTTON
        val home3Button = findViewById<Button>(R.id.home2)

        home3Button.setOnClickListener {
            val intent = Intent(this, homemanager::class.java)
            startActivity(intent)
        }
    }

    override fun onDestroy() {
        dbHelper.close()
        super.onDestroy()
    }
}