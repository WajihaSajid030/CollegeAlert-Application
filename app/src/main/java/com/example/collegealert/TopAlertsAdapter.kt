package com.example.collegealert

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.collegealert.data.Event
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TopAlertsAdapter(private val events: List<Event>) :
    RecyclerView.Adapter<TopAlertsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvTitle)
        val subtitle: TextView = view.findViewById(R.id.tvSubtitle)
        val tag: TextView = view.findViewById(R.id.tvTag)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_alert, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val event = events[position]
        holder.title.text = event.title
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        holder.subtitle.text = "${event.location} • ${sdf.format(Date(event.dateTime))}"
        holder.tag.text = event.category

        val colorRes = when (event.category) {
            "Exam", "Deadline" -> R.color.tag_orange
            "Seminar" -> R.color.tag_teal
            "Workshop" -> R.color.tag_purple
            else -> R.color.primary_blue
        }
        holder.tag.setBackgroundColor(ContextCompat.getColor(holder.itemView.context, colorRes))
    }

    override fun getItemCount(): Int = events.size
}