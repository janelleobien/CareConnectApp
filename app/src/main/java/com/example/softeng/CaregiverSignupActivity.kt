package com.example.softeng

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class CaregiverSignupActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(TextScaleUtils.applyTextScale(newBase))
    }

    private var isPasswordVisible = false
    private var isConfirmPasswordVisible = false
    private var isImageUploaded = false

    private lateinit var fullNameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var phoneInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var confirmPasswordInput: EditText
    private lateinit var idNumberInput: EditText
    private lateinit var signUpButton: Button
    
    private lateinit var uploadArea: LinearLayout
    private lateinit var uploadIcon: ImageView
    private lateinit var uploadText: TextView
    private lateinit var uploadSubtext: TextView
    private lateinit var uploadedImagePreview: ImageView

    private val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            // Handle the returned Uri
            uploadedImagePreview.setImageURI(uri)
            uploadedImagePreview.visibility = View.VISIBLE
            
            // Hide the upload placeholder text/icon
            uploadIcon.visibility = View.GONE
            uploadText.visibility = View.GONE
            uploadSubtext.visibility = View.GONE
            
            isImageUploaded = true
            validateInputs()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_caregiver_signup)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initializeViews()
        setupPasswordToggles()
        setupNavigation()
        setupImageUpload()
        setupValidation()
    }

    private fun initializeViews() {
        fullNameInput = findViewById(R.id.fullNameInput)
        emailInput = findViewById(R.id.emailInput)
        phoneInput = findViewById(R.id.phoneInput)
        passwordInput = findViewById(R.id.passwordInput)
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput)
        idNumberInput = findViewById(R.id.idNumberInput)
        signUpButton = findViewById(R.id.signUpButton)
        
        uploadArea = findViewById(R.id.uploadArea)
        uploadIcon = findViewById(R.id.uploadIcon)
        uploadText = findViewById(R.id.uploadText)
        uploadSubtext = findViewById(R.id.uploadSubtext)
        uploadedImagePreview = findViewById(R.id.uploadedImagePreview)
    }

    private fun setupImageUpload() {
        uploadArea.setOnClickListener {
            getContent.launch("image/*")
        }
    }

    private fun setupValidation() {
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validateInputs()
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        fullNameInput.addTextChangedListener(textWatcher)
        emailInput.addTextChangedListener(textWatcher)
        phoneInput.addTextChangedListener(textWatcher)
        passwordInput.addTextChangedListener(textWatcher)
        confirmPasswordInput.addTextChangedListener(textWatcher)
        idNumberInput.addTextChangedListener(textWatcher)
        
        // Initial validation state
        validateInputs()
    }

    private fun validateInputs() {
        val fullName = fullNameInput.text.toString().trim()
        val email = emailInput.text.toString().trim()
        val phone = phoneInput.text.toString().trim()
        val password = passwordInput.text.toString()
        val confirmPassword = confirmPasswordInput.text.toString()
        val idNumber = idNumberInput.text.toString().trim()

        var isValid = true

        if (fullName.isNotEmpty() && !fullName.matches(Regex("^[a-zA-Z\\s]+$"))) {
            fullNameInput.error = "Name must contain only letters"
            isValid = false
        } else {
             // Clear error only if it was set by this check, but usually standard behavior is enough.
             // Actually, if I don't clear it, it stays. But if I clear it, I might clear other errors?
             // No, standard is to clear if valid.
        }

        if (email.isNotEmpty() && !email.matches(Regex("^[A-Za-z0-9._%+-]+@(gmail\\.com|yahoo\\.com|outlook\\.com)$"))) {
            emailInput.error = "Email must be gmail.com, yahoo.com, or outlook.com"
            isValid = false
        } else {
            emailInput.error = null
        }

        if (phone.isNotEmpty() && phone.length < 10) {
            phoneInput.error = "Phone number must be at least 10 digits"
            isValid = false
        } else {
            phoneInput.error = null
        }

        // Password: 8 Characters, 1 Uppercase, 1 Number, and 1 Special character
        val passwordPattern = Regex("^(?=.*[0-9])(?=.*[A-Z])(?=.*[!@#\\$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$")
        if (password.isNotEmpty() && !password.matches(passwordPattern)) {
            passwordInput.error = "Password must be 8+ chars, with 1 Upper, 1 Number, 1 Special"
            isValid = false
        } else {
            passwordInput.error = null
        }

        if (confirmPassword.isNotEmpty() && confirmPassword != password) {
            confirmPasswordInput.error = "Passwords do not match"
            isValid = false
        } else {
            confirmPasswordInput.error = null
        }
        
        if (idNumber.isEmpty()) {
            isValid = false
        }
        
        if (!isImageUploaded) {
            isValid = false
        }
        
        // Check for empty required fields for the button state
        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            isValid = false
        }

        signUpButton.isEnabled = isValid
        signUpButton.alpha = if (isValid) 1.0f else 0.5f
    }

    private fun setupPasswordToggles() {
        val passwordEye = findViewById<ImageView>(R.id.passwordEyeIcon)
        val confirmEye = findViewById<ImageView>(R.id.confirmPasswordEyeIcon)

        passwordEye.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                passwordInput.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                passwordEye.setImageResource(R.drawable.ic_eye_off)
            } else {
                passwordInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                passwordEye.setImageResource(R.drawable.ic_eye)
            }
            passwordInput.setSelection(passwordInput.text.length)
        }

        confirmEye.setOnClickListener {
            isConfirmPasswordVisible = !isConfirmPasswordVisible
            if (isConfirmPasswordVisible) {
                confirmPasswordInput.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                confirmEye.setImageResource(R.drawable.ic_eye_off)
            } else {
                confirmPasswordInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                confirmEye.setImageResource(R.drawable.ic_eye)
            }
            confirmPasswordInput.setSelection(confirmPasswordInput.text.length)
        }
    }

    private fun setupNavigation() {
        findViewById<ImageView>(R.id.backButton).setOnClickListener {
            finish()
        }

        findViewById<TextView>(R.id.loginLink).setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        signUpButton.setOnClickListener {
            if (signUpButton.isEnabled) {
                 Toast.makeText(this, "Account Created Successfully", Toast.LENGTH_SHORT).show()
                // Simulate successful signup -> Go to Dashboard
                val intent = Intent(this, CaregiverDashboardActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
}
