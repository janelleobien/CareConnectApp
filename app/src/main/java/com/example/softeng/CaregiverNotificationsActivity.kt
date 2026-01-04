package com.example.softeng

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CaregiverNotificationsActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(TextScaleUtils.applyTextScale(newBase))
    }
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ActivityHistoryAdapter
    private lateinit var searchInput: EditText
    private lateinit var dateDropdown: View
    private lateinit var dateText: TextView
    private lateinit var markAllRead: TextView

    private val allHistoryItems = mutableListOf<ActivityHistoryItem>()
    private var currentSearchQuery = ""
    private var currentCategoryFilter = "All"
    private var currentDateFilter = "All Dates"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_caregiver_notifications)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.notificationsLayout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        recyclerView = findViewById(R.id.recyclerView)
        searchInput = findViewById(R.id.searchInput)
        dateDropdown = findViewById(R.id.dateDropdown)
        dateText = findViewById(R.id.dateText)
        markAllRead = findViewById(R.id.markAllRead)

        recyclerView.layoutManager = LinearLayoutManager(this)
        seedItems()
        adapter = ActivityHistoryAdapter(allHistoryItems)
        recyclerView.adapter = adapter

        // Persist activity count for dashboard display
        getSharedPreferences("softeng_prefs", MODE_PRIVATE)
            .edit()
            .putInt("activity_count", allHistoryItems.size)
            .apply()

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentSearchQuery = s.toString()
                filterList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        setupChip(R.id.chipAll, "All")
        setupChip(R.id.chipAssistance, "Assistance")
        setupChip(R.id.chipPan, "Pan")
        setupChip(R.id.chipHardware, "Hardware")
        setupChip(R.id.chipSeat, "Seat")

        dateDropdown.setOnClickListener { view ->
            showDateMenu(view)
        }

        markAllRead.setOnClickListener {
            allHistoryItems.clear()
            adapter.updateList(allHistoryItems)
            getSharedPreferences("softeng_prefs", MODE_PRIVATE)
                .edit()
                .putInt("activity_count", 0)
                .apply()
        }

        // Bottom navigation
        findViewById<View>(R.id.navHome).setOnClickListener {
            val intent = Intent(this, CaregiverDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
            overridePendingTransition(0, 0)
        }
        findViewById<View>(R.id.navNotification).setOnClickListener { }
        findViewById<View>(R.id.navProfile).setOnClickListener {
            val intent = Intent(this, CaregiverProfileActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
            overridePendingTransition(0, 0)
        }
        findViewById<View>(R.id.navScan).setOnClickListener {
            showScanDialog()
        }
    }

    private fun setupChip(chipId: Int, category: String) {
        findViewById<TextView>(chipId).setOnClickListener {
            currentCategoryFilter = category
            updateChipUI(category)
            filterList()
        }
    }

    private fun updateChipUI(selectedCategory: String) {
        val chips = mapOf(
            "All" to R.id.chipAll,
            "Assistance" to R.id.chipAssistance,
            "Pan" to R.id.chipPan,
            "Hardware" to R.id.chipHardware,
            "Seat" to R.id.chipSeat
        )
        chips.forEach { (category, id) ->
            val textView = findViewById<TextView>(id)
            if (category == selectedCategory) {
                textView.setBackgroundResource(R.drawable.bg_chip_selected)
                textView.setTextColor(android.graphics.Color.WHITE)
            } else {
                textView.setBackgroundResource(R.drawable.bg_chip_unselected)
                textView.setTextColor(android.graphics.Color.parseColor("#475569"))
            }
        }
    }

    private fun showDateMenu(view: View) {
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(year, month, dayOfMonth)
                val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
                currentDateFilter = dateFormat.format(selectedCalendar.time)
                dateText.text = currentDateFilter
                filterList()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }

    private fun filterList() {
        val filtered = allHistoryItems.filter { item ->
            val matchesSearch = item.title.contains(currentSearchQuery, ignoreCase = true) ||
                    item.subtitle.contains(currentSearchQuery, ignoreCase = true)
            val matchesCategory = if (currentCategoryFilter == "All") true else item.category == currentCategoryFilter
            val matchesDate = if (currentDateFilter == "All Dates") true else item.date == currentDateFilter
            matchesSearch && matchesCategory && matchesDate
        }
        adapter.updateList(filtered)
    }

    private fun seedItems() {
        allHistoryItems.clear()
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
        // Using "hh:mm a" for "12:30 PM". If space is strictly required "hh mm a".
        // User asked: e.g. "Jan 3, 2026 12 30 PM"
        val timeFormat = SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.US)

        fun addDailyItems(dayOffset: Int) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -dayOffset)
            val dateFilterStr = dateFormat.format(cal.time)

            // Item 1: 12:30 PM
            cal.set(Calendar.HOUR, 12) // 12 PM is 0 in HOUR field? No, HOUR is 0-11. 
            // Calendar.HOUR_OF_DAY is 0-23. Let's use set time safely.
            // Actually simpler to just format the time part manually or set calendar correctly.
            // Let's use Calendar.
            
            // 1. 12:30 PM
            cal.set(Calendar.HOUR_OF_DAY, 12)
            cal.set(Calendar.MINUTE, 30)
            allHistoryItems.add(ActivityHistoryItem(
                "${dayOffset}_1", "Patient Requested Assistance", timeFormat.format(cal.time),
                "Assist immediately", "alert", "Assistance", dateFilterStr
            ))

            // 2. 10:15 AM
            cal.set(Calendar.HOUR_OF_DAY, 10)
            cal.set(Calendar.MINUTE, 15)
            allHistoryItems.add(ActivityHistoryItem(
                "${dayOffset}_2", "Waste Detected", timeFormat.format(cal.time),
                "Check pan status", "pan", "Pan", dateFilterStr
            ))

            // 3. 09:00 AM
            cal.set(Calendar.HOUR_OF_DAY, 9)
            cal.set(Calendar.MINUTE, 0)
            allHistoryItems.add(ActivityHistoryItem(
                "${dayOffset}_3", "Seat Closed", timeFormat.format(cal.time),
                "Seat mechanism updated", "seat", "Seat", dateFilterStr
            ))

            // 4. 08:45 AM
            cal.set(Calendar.HOUR_OF_DAY, 8)
            cal.set(Calendar.MINUTE, 45)
            allHistoryItems.add(ActivityHistoryItem(
                "${dayOffset}_4", "Battery Low", timeFormat.format(cal.time),
                "Charge device", "hardware", "Hardware", dateFilterStr
            ))

            // 5. 07:30 AM
            cal.set(Calendar.HOUR_OF_DAY, 7)
            cal.set(Calendar.MINUTE, 30)
            allHistoryItems.add(ActivityHistoryItem(
                "${dayOffset}_5", "Patient Requested Assistance", timeFormat.format(cal.time),
                "Assist immediately", "alert", "Assistance", dateFilterStr
            ))
        }

        // Today (0)
        addDailyItems(0)
        // Yesterday (1)
        addDailyItems(1)
        // 3 Days Ago
        addDailyItems(3)
        // 1 Week Ago (7)
        addDailyItems(7)
    }

    private fun showScanDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_caregiver_scan, null)
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        val patientScanButton = dialogView.findViewById<android.widget.Button>(R.id.patientScanButton)
        val patientText = dialogView.findViewById<TextView>(R.id.patientText)
        var patientConnected = false
        dialogView.findViewById<View>(R.id.backButton).setOnClickListener { dialog.dismiss() }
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
}
