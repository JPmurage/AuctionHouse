package com.prince.auctionhouse

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val usernameField = findViewById<EditText>(R.id.usernameField)
        val emailField = findViewById<EditText>(R.id.emailField)
        val phoneField = findViewById<EditText>(R.id.phoneField)
        val registerButton = findViewById<Button>(R.id.registerButton)
        val signInLink = findViewById<TextView>(R.id.signinlink)

        registerButton.setOnClickListener {

            val username = usernameField.text.toString()
            val email = emailField.text.toString()
            val phone = phoneField.text.toString()

            // ✅ SAVE DATA
            val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            prefs.edit().apply {
                putString("USER_NAME", username)
                putString("USER_EMAIL", email)
                putString("USER_PHONE", phone)
                apply()
            }

            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }

        signInLink.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }
}