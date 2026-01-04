package com.example.softeng

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CaregiverActivityHistoryActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(TextScaleUtils.applyTextScale(newBase))
    }

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ActivityHistoryAdapter
    private lateinit var searchInput: EditText
    private lateinit var dateDropdown: View
    private lateinit var dateText: TextView

    private val allHistoryItems = mutableListOf<ActivityHistoryItem>()
    private var currentSearchQuery = ""
    private var currentCategoryFilter = "All"
    private var currentDateFilter = "All Dates"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_caregiver_history)

        // Initialize Views
        recyclerView = findViewById(R.id.recyclerView)
        searchInput = findViewById(R.id.searchInput)
        dateDropdown = findViewById(R.id.dateDropdown)
        dateText = findViewById(R.id.dateText)
        
        findViewById<View>(R.id.backButton).setOnClickListener {
            finish()
        }

        // Setup RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)
        seedItems()
        adapter = ActivityHistoryAdapter(allHistoryItems)
        recyclerView.adapter = adapter

        // Setup Search
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentSearchQuery = s.toString()
                filterList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Setup Chips
        setupChip(R.id.chipAll, "All")
        setupChip(R.id.chipAssistance, "Assistance")
        setupChip(R.id.chipPan, "Pan")
        setupChip(R.id.chipHardware, "Hardware")
        setupChip(R.id.chipSeat, "Seat")

        // Setup Date Dropdown
        dateDropdown.setOnClickListener { view ->
            showDateMenu(view)
        }
    }

    private fun seedItems() {
        allHistoryItems.add(ActivityHistoryItem("1", "Patient Requested Assistance", "12:57 PM", "Assist immediately", "alert", "Assistance", "Today"))
        allHistoryItems.add(ActivityHistoryItem("2", "Patient Requested Assistance", "10:57 AM", "Assist immediately", "alert", "Assistance", "Today"))
        allHistoryItems.add(ActivityHistoryItem("3", "Patient Requested Assistance", "08:57 AM", "Assist immediately", "alert", "Assistance", "Today"))
        allHistoryItems.add(ActivityHistoryItem("4", "Waste Detected", "07:30 AM", "Check pan status", "pan", "Pan", "Today"))
        allHistoryItems.add(ActivityHistoryItem("5", "Waste Detected", "06:15 AM", "Check pan status", "pan", "Pan", "Today"))
        allHistoryItems.add(ActivityHistoryItem("6", "Battery Low", "05:00 AM", "Charge device", "hardware", "Hardware", "Today"))
        allHistoryItems.add(ActivityHistoryItem("7", "Seat Closed", "04:30 AM", "Seat mechanism updated", "seat", "Seat", "Today"))
        allHistoryItems.add(ActivityHistoryItem("8", "Battery Low", "03:00 PM", "Charge device", "hardware", "Hardware", "Yesterday"))
        allHistoryItems.add(ActivityHistoryItem("9", "Seat Opened", "01:00 PM", "Seat mechanism updated", "seat", "Seat", "Yesterday"))
        allHistoryItems.add(ActivityHistoryItem("10", "Patient Requested Assistance", "11:00 AM", "Emergency assistance required", "alert", "Assistance", "Yesterday"))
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
                // Use a default white if R.color.white is not available, or use ContextCompat
                textView.setTextColor(android.graphics.Color.WHITE)
            } else {
                textView.setBackgroundResource(R.drawable.bg_chip_unselected)
                textView.setTextColor(android.graphics.Color.parseColor("#475569"))
            }
        }
    }

    private fun showDateMenu(view: View) {
        val popup = PopupMenu(this, view)
        popup.menu.add("All Dates")
        popup.menu.add("Today")
        popup.menu.add("Yesterday")
        
        popup.setOnMenuItemClickListener { item ->
            currentDateFilter = item.title.toString()
            dateText.text = currentDateFilter
            filterList()
            true
        }
        popup.show()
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
}
