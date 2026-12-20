package com.example.collegealert

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

data class ListItemUi(
    val title: String,
    val subtitle: String,
    val tag: String,
    val tagColorRes: Int = R.color.primary_blue
)

class SimpleListAdapter(
    private val items: List<ListItemUi>,
    private val onClick: ((Int) -> Unit)? = null,
    private val onLongClick: ((Int) -> Unit)? = null
) : RecyclerView.Adapter<SimpleListAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvTitle)
        val subtitle: TextView = view.findViewById(R.id.tvSubtitle)
        val tag: TextView = view.findViewById(R.id.tvTag)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_alert, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.title.text = item.title
        holder.subtitle.text = item.subtitle
        holder.tag.text = item.tag
        holder.tag.setBackgroundColor(ContextCompat.getColor(holder.itemView.context, item.tagColorRes))

        holder.itemView.setOnClickListener { onClick?.invoke(position) }
        holder.itemView.setOnLongClickListener {
            onLongClick?.invoke(position)
            true
        }
    }

    override fun getItemCount(): Int = items.size
}