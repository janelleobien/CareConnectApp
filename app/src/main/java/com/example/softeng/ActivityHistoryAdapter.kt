package com.example.softeng

import android.content.res.ColorStateList
import android.graphics.Color
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.softeng.R

data class ActivityHistoryItem(
    val id: String,
    val title: String,
    val time: String,
    val subtitle: String,
    val type: String, // "alert", "pan", "seat", "hardware", "assistance"
    val category: String, // "Assistance", "Pan", "Hardware", "Seat"
    val date: String
)

class ActivityHistoryAdapter(private var items: List<ActivityHistoryItem>) :
    RecyclerView.Adapter<ActivityHistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val timelineLine: View = view.findViewById(R.id.timelineLine)
        val icon: ImageView = view.findViewById(R.id.icon)
        val title: TextView = view.findViewById(R.id.title)
        val time: TextView = view.findViewById(R.id.time)
        val subtitle: TextView = view.findViewById(R.id.subtitle)
        val badge: TextView = view.findViewById(R.id.badge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_activity_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.title.text = item.title
        holder.time.text = item.time
        holder.subtitle.text = item.subtitle
        holder.badge.text = item.type.uppercase()

        // Reset styles
        holder.badge.visibility = View.VISIBLE
        
        when (item.category) {
            "Assistance" -> {
                holder.icon.setImageResource(R.drawable.ic_alert_circle)
                ImageViewCompat.setImageTintList(holder.icon, ColorStateList.valueOf(Color.parseColor("#EF4444"))) // Red
                holder.badge.setBackgroundResource(R.drawable.bg_badge_alert)
                holder.badge.setTextColor(Color.parseColor("#B91C1C"))
                holder.badge.text = "ALERT"
            }
            "Pan" -> {
                holder.icon.setImageResource(R.drawable.orangtoilr)
                ImageViewCompat.setImageTintList(holder.icon, null)
                holder.badge.setBackgroundResource(R.drawable.bg_badge_attention)
                holder.badge.setTextColor(Color.parseColor("#B45309"))
                holder.badge.text = "ATTENTION"
            }
            "Seat" -> {
                holder.icon.setImageResource(R.drawable.greentoilr)
                ImageViewCompat.setImageTintList(holder.icon, null)
                holder.badge.visibility = View.GONE 
            }
            "Hardware" -> {
                holder.icon.setImageResource(R.drawable.ic_settings) 
                ImageViewCompat.setImageTintList(holder.icon, ColorStateList.valueOf(Color.parseColor("#64748B"))) // Slate
                holder.badge.visibility = View.GONE
            }
            else -> {
                holder.icon.setImageResource(R.drawable.ic_notification)
                ImageViewCompat.setImageTintList(holder.icon, ColorStateList.valueOf(Color.parseColor("#64748B")))
                holder.badge.visibility = View.GONE
            }
        }
    }

    override fun getItemCount() = items.size

    fun updateList(newItems: List<ActivityHistoryItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    private fun drawableId(context: Context, name: String): Int {
        return context.resources.getIdentifier(name, "drawable", context.packageName)
    }
}
