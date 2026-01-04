package com.example.softeng

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class PatientDashboardActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(TextScaleUtils.applyTextScale(newBase))
    }

    private var isSeatOpen = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_patient_dashboard)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.dashboardLayout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val menuButton = findViewById<android.widget.ImageButton>(R.id.menuButton)
        val menuDropdown = findViewById<View>(R.id.menuDropdown)
        val seatMechanismButton = findViewById<Button>(R.id.seatMechanismButton)
        val requestAssistanceButton = findViewById<Button>(R.id.requestAssistanceButton)
        val qrCodeOption = findViewById<View>(R.id.qrCodeOption)
        val logoutOption = findViewById<View>(R.id.logoutOption)
        val cButton = findViewById<Button>(R.id.cButton)

        // C Button - Navigate to profile
        cButton.setOnClickListener {
            val intent = Intent(this, PatientProfileActivity::class.java)
            startActivity(intent)
        }

        // Toggle hamburger menu
        menuButton.setOnClickListener {
            if (menuDropdown.visibility == View.VISIBLE) {
                menuDropdown.visibility = View.GONE
            } else {
                menuDropdown.visibility = View.VISIBLE
            }
        }

        // Prevent menu from closing when clicking inside dropdown
        menuDropdown.setOnClickListener {
            // Do nothing - keep menu open
        }
        
        // Close menu when clicking outside
        findViewById<View>(R.id.dashboardLayout).setOnClickListener { view ->
            if (view.id != R.id.menuDropdown && menuDropdown.visibility == View.VISIBLE) {
                menuDropdown.visibility = View.GONE
            }
        }

        // Seat Mechanism Toggle
        seatMechanismButton.setOnClickListener {
            isSeatOpen = !isSeatOpen
            if (isSeatOpen) {
                seatMechanismButton.background = getDrawable(R.drawable.button_seat_mechanism)
                seatMechanismButton.text = "OPEN SEAT MECHANISM"
                seatMechanismButton.setCompoundDrawablesWithIntrinsicBounds(
                    null,
                    getDrawable(R.drawable.ic_seat_open),
                    null,
                    null
                )
            } else {
                seatMechanismButton.background = getDrawable(R.drawable.button_seat_mechanism_closed)
                seatMechanismButton.text = "CLOSE SEAT MECHANISM"
                seatMechanismButton.setCompoundDrawablesWithIntrinsicBounds(
                    null,
                    getDrawable(R.drawable.ic_seat_close),
                    null,
                    null
                )
            }
        }

        // Request Assistance Button
        requestAssistanceButton.setOnClickListener {
            // Show request sent alert
            android.widget.Toast.makeText(this, "Request sent.", android.widget.Toast.LENGTH_SHORT).show()
        }

        // QR Code Option
        qrCodeOption.setOnClickListener {
            menuDropdown.visibility = View.GONE
            showQRCodeDialog()
        }

        // Logout Option
        logoutOption.setOnClickListener {
            menuDropdown.visibility = View.GONE
            showLogoutDialog()
        }

        // Disconnect Icon
        findViewById<android.widget.ImageView>(R.id.brokenChainIcon).setOnClickListener {
            showDisconnectDialog()
        }

        // Show not connected modal immediately after login
        showNotConnectedDialog()
    }

    private fun showQRCodeDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_qr_code, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        
        dialogView.findViewById<Button>(R.id.doneButton).setOnClickListener {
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
            val intent = Intent(this, PatientLoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        dialog.show()
    }

    private fun showNotConnectedDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_not_connected, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<Button>(R.id.logoutButton).setOnClickListener {
            dialog.dismiss()
            // Navigate back to login
            val intent = Intent(this, PatientLoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        dialogView.findViewById<Button>(R.id.scanButton).setOnClickListener {
            dialog.dismiss()
            showScanDialog()
        }

        dialog.show()
    }

    private fun showScanDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_scan, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val wheelchairScanButton = dialogView.findViewById<Button>(R.id.wheelchairScanButton)
        val patientScanButton = dialogView.findViewById<Button>(R.id.patientScanButton)
        val wheelchairText = dialogView.findViewById<android.widget.TextView>(R.id.wheelchairText)
        val patientText = dialogView.findViewById<android.widget.TextView>(R.id.patientText)
        val wheelchairWifiIcon = dialogView.findViewById<android.widget.ImageView>(R.id.wheelchairWifiIcon)
        val patientWifiIcon = dialogView.findViewById<android.widget.ImageView>(R.id.patientWifiIcon)

        var wheelchairConnected = false
        var patientConnected = false

        // Back button
        dialogView.findViewById<android.widget.ImageButton>(R.id.backButton).setOnClickListener {
            dialog.dismiss()
            // Show not connected dialog again
            showNotConnectedDialog()
        }

        // Wheelchair scan button
        wheelchairScanButton.setOnClickListener {
            if (!wheelchairConnected) {
                wheelchairConnected = true
                wheelchairText.text = "Connected successfully"
                wheelchairText.setTextColor(getColor(R.color.care_green))
                wheelchairScanButton.text = "Connected"
                wheelchairScanButton.isEnabled = false
                wheelchairScanButton.background = getDrawable(R.drawable.button_connected)
                wheelchairWifiIcon.setImageResource(R.drawable.wifi)
                
                if (wheelchairConnected && patientConnected) {
                    dialog.dismiss()
                }
            }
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
                patientWifiIcon.setImageResource(R.drawable.wifi)

                if (wheelchairConnected && patientConnected) {
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    private fun showDisconnectDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_disconnect, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        
        dialogView.findViewById<Button>(R.id.cancelButton).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<Button>(R.id.confirmDisconnectButton).setOnClickListener {
            dialog.dismiss()
            showNotConnectedDialog()
        }

        dialog.show()
    }
}
