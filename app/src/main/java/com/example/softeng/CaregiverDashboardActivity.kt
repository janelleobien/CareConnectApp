package com.example.softeng

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

class CaregiverDashboardActivity : AppCompatActivity() {
    private var patientConnected = false

    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(TextScaleUtils.applyTextScale(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_caregiver_dashboard)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.caregiverDashboardLayout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupBottomNavigation()

        updateActivitiesCount()
        updateBatteryIndicator()
        updateStatusTexts()
        updateSeatPanIconsFromImages()
    }

    private fun setupBottomNavigation() {
        // Profile
        findViewById<android.view.View>(R.id.navProfile).setOnClickListener {
            val intent = Intent(this, CaregiverProfileActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        // Notification
        findViewById<android.view.View>(R.id.navNotification).setOnClickListener {
            val intent = Intent(this, CaregiverNotificationsActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        // Home (Current)
        findViewById<android.view.View>(R.id.navHome).setOnClickListener {
            // Already here
        }

        // Scan
        findViewById<android.view.View>(R.id.navScan).setOnClickListener {
            showScanDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        updateActivitiesCount()
        updateBatteryIndicator()
        updateStatusTexts()
        updateSeatPanIconsFromImages()
    }

    private fun updateActivitiesCount() {
        val prefs = getSharedPreferences("softeng_prefs", MODE_PRIVATE)
        val count = prefs.getInt("activity_count", 10)
        findViewById<TextView>(R.id.activitiesCountText).text = count.toString()
    }

    private fun updateBatteryIndicator() {
        val prefs = getSharedPreferences("softeng_prefs", MODE_PRIVATE)
        val percent = prefs.getInt("battery_percentage", 78).coerceIn(0, 100)
        findViewById<TextView>(R.id.batteryPercentText).text = "$percent%"
        val progress = findViewById<CircularProgressIndicator>(R.id.batteryProgress)
        progress.isIndeterminate = false
        progress.progress = percent
    }

    private fun updateStatusTexts() {
        val prefs = getSharedPreferences("softeng_prefs", MODE_PRIVATE)
        val pan = prefs.getString("pan_status", "Pan is empty") ?: "Pan is empty"
        val seat = prefs.getString("seat_status", "Seat Closed") ?: "Seat Closed"
        findViewById<TextView>(R.id.panStatusText).text = pan
        findViewById<TextView>(R.id.seatStatusText).text = seat
    }

    private fun updateSeatPanIconsFromImages() {
        val seatId = resources.getIdentifier("toilet_green", "drawable", packageName)
        val panId = resources.getIdentifier("toilet_orange", "drawable", packageName)
        if (seatId != 0) {
            findViewById<ImageView>(R.id.seatIcon).setImageResource(seatId)
        }
        if (panId != 0) {
            findViewById<ImageView>(R.id.panIcon).setImageResource(panId)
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
        val patientWifiIcon = dialogView.findViewById<ImageView>(R.id.patientWifiIcon)

        if (patientConnected) {
            patientText.text = "Connected successfully"
            patientText.setTextColor(getColor(R.color.care_green))
            patientScanButton.text = "Connected"
            patientScanButton.isEnabled = false
            patientScanButton.background = getDrawable(R.drawable.button_connected)
            patientWifiIcon.setImageResource(R.drawable.wifi)
        }

        // Back button
        dialogView.findViewById<android.view.View>(R.id.backButton).setOnClickListener {
            dialog.dismiss()
        }

        // Patient scan button
        patientScanButton.setOnClickListener {
            if (!patientConnected) {
                dialog.dismiss()
                val scanner = GmsBarcodeScanning.getClient(this)
                scanner.startScan()
                    .addOnSuccessListener { barcode ->
                        val rawValue = barcode.rawValue
                        patientConnected = true
                        android.widget.Toast.makeText(this, "Connected: " + rawValue, android.widget.Toast.LENGTH_LONG).show()
                        showScanDialog()
                    }
                    .addOnCanceledListener {
                        // Task canceled
                        showScanDialog()
                    }
                    .addOnFailureListener { e ->
                        // Task failed
                        android.widget.Toast.makeText(this, "Scan failed: " + e.message, android.widget.Toast.LENGTH_SHORT).show()
                        showScanDialog()
                    }
            }
        }

        dialog.show()
    }
}
