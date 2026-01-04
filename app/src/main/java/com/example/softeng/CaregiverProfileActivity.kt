package com.example.softeng

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class CaregiverProfileActivity : AppCompatActivity() {

    private lateinit var profileImage: ImageView
    private lateinit var avatarInitials: TextView

    private val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            profileImage.setImageURI(uri)
            profileImage.visibility = View.VISIBLE
            avatarInitials.visibility = View.GONE
        }
    }

    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(TextScaleUtils.applyTextScale(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_caregiver_profile)

        // Initialize views
        profileImage = findViewById(R.id.profileImage)
        avatarInitials = findViewById(R.id.avatarInitials)

        // Camera button click
        findViewById<View>(R.id.cameraButton).setOnClickListener {
            getContent.launch("image/*")
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.caregiverProfileLayout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Email card click
        findViewById<ConstraintLayout>(R.id.emailCard).setOnClickListener {
            showEditEmailDialog()
        }

        // Phone card click
        findViewById<ConstraintLayout>(R.id.phoneCard).setOnClickListener {
            showEditPhoneDialog()
        }

        // Password card click
        findViewById<ConstraintLayout>(R.id.passwordCard).setOnClickListener {
            showChangePasswordDialog()
        }

        // Logout Button click
        findViewById<android.widget.LinearLayout>(R.id.logoutButton).setOnClickListener {
            showLogoutDialog()
        }

        // Text Size Slider Logic
        val textSizeSlider = findViewById<android.widget.SeekBar>(R.id.textSizeSlider)
        val textSizePreview = findViewById<TextView>(R.id.textSizePreview)
        val baseTextSize = 14f // sp

        // Initialize slider position
        val currentScale = TextScaleUtils.getTextScale(this)
        val initialProgress = ((currentScale - 0.8f) / 0.1f).toInt()
        textSizeSlider?.progress = initialProgress.coerceIn(0, 7)
        textSizePreview.textSize = baseTextSize * currentScale

        textSizeSlider?.setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                // Scale factor: 0 -> 0.8 ... 7 -> 1.5
                val scaleFactor = 0.8f + (progress * 0.1f)
                val newSize = baseTextSize * scaleFactor
                textSizePreview.textSize = newSize
            }

            override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {
                 val p = seekBar?.progress ?: 2
                 val scaleFactor = 0.8f + (p * 0.1f)
                 if (Math.abs(scaleFactor - TextScaleUtils.getTextScale(this@CaregiverProfileActivity)) > 0.01f) {
                     TextScaleUtils.saveTextScale(this@CaregiverProfileActivity, scaleFactor)
                     recreate()
                 }
            }
        })

        // Bottom Navigation
        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        // Profile (Current) - No action needed or maybe refresh?
        findViewById<View>(R.id.navProfile).setOnClickListener {
            // Already here
        }

        // Notification
        findViewById<View>(R.id.navNotification).setOnClickListener {
            val intent = Intent(this, CaregiverNotificationsActivity::class.java)
            // Add flags to prevent stacking activities endlessly
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
            overridePendingTransition(0, 0) // No animation
        }

        // Home
        findViewById<View>(R.id.navHome).setOnClickListener {
            val intent = Intent(this, CaregiverDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        // Scan
        findViewById<View>(R.id.navScan).setOnClickListener {
            showScanDialog()
        }
    }

    private fun showScanDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_caregiver_scan, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val patientScanButton = dialogView.findViewById<Button>(R.id.patientScanButton)
        val patientText = dialogView.findViewById<TextView>(R.id.patientText)
        var patientConnected = false

        // Back button
        dialogView.findViewById<android.widget.ImageButton>(R.id.backButton).setOnClickListener {
            dialog.dismiss()
        }

        // Patient scan button
        patientScanButton.setOnClickListener {
            if (!patientConnected) {
                patientConnected = true
                patientText.text = "Connected successfully"
                patientText.setTextColor(getColor(R.color.care_green))
                patientScanButton.text = "Connected"
                patientScanButton.isEnabled = false
                patientScanButton.background = getDrawable(R.drawable.button_connected)
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun showEditEmailDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_email, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val emailText = findViewById<TextView>(R.id.emailText)
        val newEmailInput = dialogView.findViewById<EditText>(R.id.newEmailInput)
        val passwordInput = dialogView.findViewById<EditText>(R.id.passwordInput)
        val eyeIcon = dialogView.findViewById<ImageView>(R.id.eyeIcon)
        var isPasswordVisible = false

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val email = newEmailInput.text.toString().trim()
                val password = passwordInput.text.toString()

                if (email.isNotEmpty() && !email.matches(Regex("^[A-Za-z0-9._%+-]+@(gmail\\.com|yahoo\\.com|outlook\\.com)$"))) {
                    newEmailInput.error = "Email must be gmail.com, yahoo.com, or outlook.com"
                }

                if (password.isNotEmpty() && password != "Password123!") {
                    passwordInput.error = "Incorrect password."
                } else {
                    passwordInput.error = null
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        newEmailInput.addTextChangedListener(watcher)
        passwordInput.addTextChangedListener(watcher)

        // Toggle password visibility
        eyeIcon.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                passwordInput.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                eyeIcon.setImageResource(R.drawable.ic_eye_off)
            } else {
                passwordInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                eyeIcon.setImageResource(R.drawable.ic_eye)
            }
            passwordInput.setSelection(passwordInput.text.length)
        }

        dialogView.findViewById<Button>(R.id.cancelButton).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<Button>(R.id.saveButton).setOnClickListener {
            val newEmail = newEmailInput.text.toString()
            if (newEmail.isNotEmpty()) {
                emailText.text = newEmail
            }
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showEditPhoneDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_phone, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val phoneText = findViewById<TextView>(R.id.phoneText)
        val newPhoneInput = dialogView.findViewById<EditText>(R.id.newPhoneInput)
        val passwordInput = dialogView.findViewById<EditText>(R.id.passwordInput)
        val eyeIcon = dialogView.findViewById<ImageView>(R.id.eyeIcon)
        var isPasswordVisible = false

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val phone = newPhoneInput.text.toString().trim()
                val password = passwordInput.text.toString()

                if (phone.isNotEmpty() && phone.length < 10) {
                    newPhoneInput.error = "Phone number must be at least 10 digits"
                }

                if (password.isNotEmpty() && password != "Password123!") {
                    passwordInput.error = "Incorrect password."
                } else {
                    passwordInput.error = null
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        newPhoneInput.addTextChangedListener(watcher)
        passwordInput.addTextChangedListener(watcher)

        // Toggle password visibility
        eyeIcon.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                passwordInput.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                eyeIcon.setImageResource(R.drawable.ic_eye_off)
            } else {
                passwordInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                eyeIcon.setImageResource(R.drawable.ic_eye)
            }
            passwordInput.setSelection(passwordInput.text.length)
        }

        dialogView.findViewById<Button>(R.id.cancelButton).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<Button>(R.id.saveButton).setOnClickListener {
            val newPhone = newPhoneInput.text.toString()
            if (newPhone.isNotEmpty()) {
                phoneText.text = newPhone
            }
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showChangePasswordDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_change_password, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val currentPasswordInput = dialogView.findViewById<EditText>(R.id.currentPasswordInput)
        val newPasswordInput = dialogView.findViewById<EditText>(R.id.newPasswordInput)
        val confirmPasswordInput = dialogView.findViewById<EditText>(R.id.confirmPasswordInput)
        val currentEyeIcon = dialogView.findViewById<ImageView>(R.id.currentEyeIcon)
        val newEyeIcon = dialogView.findViewById<ImageView>(R.id.newEyeIcon)
        val confirmEyeIcon = dialogView.findViewById<ImageView>(R.id.confirmEyeIcon)
        
        var isCurrentPasswordVisible = false
        var isNewPasswordVisible = false
        var isConfirmPasswordVisible = false

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val newPassword = newPasswordInput.text.toString()
                val confirmPassword = confirmPasswordInput.text.toString()

                val passwordPattern = Regex("^(?=.*[0-9])(?=.*[A-Z])(?=.*[!@#\\$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$")
                if (newPassword.isNotEmpty() && !newPassword.matches(passwordPattern)) {
                    newPasswordInput.error = "Password must be 8+ chars, with 1 Upper, 1 Number, 1 Special"
                }

                if (confirmPassword.isNotEmpty() && confirmPassword != newPassword) {
                    confirmPasswordInput.error = "Passwords do not match"
                } else {
                     // Clear
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        newPasswordInput.addTextChangedListener(watcher)
        confirmPasswordInput.addTextChangedListener(watcher)

        // Toggle current password visibility
        currentEyeIcon.setOnClickListener {
            isCurrentPasswordVisible = !isCurrentPasswordVisible
            if (isCurrentPasswordVisible) {
                currentPasswordInput.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                currentEyeIcon.setImageResource(R.drawable.ic_eye_off)
            } else {
                currentPasswordInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                currentEyeIcon.setImageResource(R.drawable.ic_eye)
            }
            currentPasswordInput.setSelection(currentPasswordInput.text.length)
        }

        // Toggle new password visibility
        newEyeIcon.setOnClickListener {
            isNewPasswordVisible = !isNewPasswordVisible
            if (isNewPasswordVisible) {
                newPasswordInput.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                newEyeIcon.setImageResource(R.drawable.ic_eye_off)
            } else {
                newPasswordInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                newEyeIcon.setImageResource(R.drawable.ic_eye)
            }
            newPasswordInput.setSelection(newPasswordInput.text.length)
        }

        // Toggle confirm password visibility
        confirmEyeIcon.setOnClickListener {
            isConfirmPasswordVisible = !isConfirmPasswordVisible
            if (isConfirmPasswordVisible) {
                confirmPasswordInput.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                confirmEyeIcon.setImageResource(R.drawable.ic_eye_off)
            } else {
                confirmPasswordInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                confirmEyeIcon.setImageResource(R.drawable.ic_eye)
            }
            confirmPasswordInput.setSelection(confirmPasswordInput.text.length)
        }

        dialogView.findViewById<Button>(R.id.cancelButton).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<Button>(R.id.saveButton).setOnClickListener {
            // TODO: Implement password change logic
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showLogoutDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_logout, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        
        dialogView.findViewById<Button>(R.id.cancelButton).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<Button>(R.id.confirmLogoutButton).setOnClickListener {
            dialog.dismiss()
            // Navigate back to login
            val intent = Intent(this, CaregiverLoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        dialog.show()
    }
}
