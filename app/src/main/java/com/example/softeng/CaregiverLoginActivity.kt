package com.example.softeng

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class CaregiverLoginActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(TextScaleUtils.applyTextScale(newBase))
    }
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_caregiver_login)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.caregiverLoginLayout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val passwordEditText = findViewById<EditText>(R.id.passwordEditText)
        val emailEditText = findViewById<EditText>(R.id.emailEditText)

        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val email = emailEditText.text.toString().trim()
                val password = passwordEditText.text.toString()

                if (email.isNotEmpty() && !email.matches(Regex("^[A-Za-z0-9._%+-]+@(gmail\\.com|yahoo\\.com|outlook\\.com)$"))) {
                    emailEditText.error = "Email must be gmail.com, yahoo.com, or outlook.com"
                } else {
                    // Only clear if valid format to avoid clearing other potential errors if we had them (none here)
                    // Actually, standard is to clear.
                }

                // Live validation for incorrect password (Simulated)
                // Using "Password123!" as the dummy correct password
                if (password.isNotEmpty() && password != "Password123!") {
                    passwordEditText.error = "Incorrect password."
                } else {
                    passwordEditText.error = null
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        emailEditText.addTextChangedListener(textWatcher)
        passwordEditText.addTextChangedListener(textWatcher)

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
            // Navigate to caregiver dashboard on successful login
            val intent = Intent(this, CaregiverDashboardActivity::class.java)
            startActivity(intent)
            finish()
        }

        // Back button functionality
        findViewById<ImageView>(R.id.backButton).setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        // Sign up link functionality
        findViewById<android.widget.TextView>(R.id.signUpLink).setOnClickListener {
            val intent = Intent(this, CaregiverSignupActivity::class.java)
            startActivity(intent)
        }
    }
}
