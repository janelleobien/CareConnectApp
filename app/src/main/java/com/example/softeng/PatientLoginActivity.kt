package com.example.softeng

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class PatientLoginActivity : AppCompatActivity() {
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_patient_login)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.patientLoginLayout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val passwordEditText = findViewById<EditText>(R.id.passwordEditText)
        val eyeIcon = findViewById<ImageView>(R.id.eyeIcon)

        // Toggle password visibility
        eyeIcon.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                passwordEditText.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                eyeIcon.setImageResource(R.drawable.ic_eye_off)
            } else {
                passwordEditText.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                eyeIcon.setImageResource(R.drawable.ic_eye)
            }
            passwordEditText.setSelection(passwordEditText.text.length)
        }

        // Login button click
        findViewById<android.widget.Button>(R.id.loginButton).setOnClickListener {
            // Navigate to dashboard on successful login
            val intent = Intent(this, PatientDashboardActivity::class.java)
            startActivity(intent)
            finish()
        }

        // Forgot password link
        findViewById<android.widget.TextView>(R.id.forgotPasswordLink).setOnClickListener {
            // TODO: Navigate to forgot password screen
        }

        // Sign up link
        findViewById<android.widget.TextView>(R.id.signUpLink).setOnClickListener {
            // TODO: Navigate to sign up screen
        }
    }
}

