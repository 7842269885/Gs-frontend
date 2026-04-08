package com.simats.growsmart.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.simats.growsmart.R
import com.simats.growsmart.data.remote.NotificationDto
import java.text.SimpleDateFormat
import java.util.*

class NotificationAdapter(
    private var notifications: MutableList<NotificationDto>,
    private val onNotificationClicked: (NotificationDto) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvTitle)
        val message: TextView = view.findViewById(R.id.tvMessage)
        val time: TextView = view.findViewById(R.id.tvTime)
        val icon: ImageView = view.findViewById(R.id.ivIcon)
        val iconContainer: com.google.android.material.card.MaterialCardView = view.findViewById(R.id.iconContainer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_notification, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val notification = notifications[position]
        holder.title.text = notification.title
        holder.message.text = notification.message
        
        // Format date string for display
        holder.time.text = try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            val outputFormat = SimpleDateFormat("MMM dd, HH:mm", Locale.US)
            val date = inputFormat.parse(notification.createdAt)
            outputFormat.format(date!!)
        } catch (e: Exception) {
            notification.createdAt
        }

        val context = holder.itemView.context
        when (notification.type.uppercase()) {
            "WATER" -> {
                holder.icon.setImageResource(R.drawable.ic_water)
                holder.icon.setColorFilter(ContextCompat.getColor(context, R.color.blue_primary))
                holder.iconContainer.setCardBackgroundColor(ContextCompat.getColor(context, R.color.blue_light))
            }
            "FERTILIZE" -> {
                holder.icon.setImageResource(R.drawable.ic_fertilizer)
                holder.icon.setColorFilter(ContextCompat.getColor(context, R.color.orange_primary))
                holder.iconContainer.setCardBackgroundColor(ContextCompat.getColor(context, R.color.orange_light))
            }
            "ALERT" -> {
                holder.icon.setImageResource(R.drawable.ic_rain)
                holder.icon.setColorFilter(ContextCompat.getColor(context, R.color.red_primary))
                holder.iconContainer.setCardBackgroundColor(ContextCompat.getColor(context, R.color.red_light))
            }
            else -> {
                holder.icon.setImageResource(R.drawable.ic_leaf_scan)
                holder.icon.setColorFilter(ContextCompat.getColor(context, R.color.leaf_green))
                holder.iconContainer.setCardBackgroundColor(ContextCompat.getColor(context, R.color.leaf_green_light))
            }
        }

        holder.itemView.setOnClickListener { onNotificationClicked(notification) }
    }

    override fun getItemCount() = notifications.size

    fun updateList(newList: List<NotificationDto>) {
        notifications.clear()
        notifications.addAll(newList)
        notifyDataSetChanged()
    }

    fun removeItem(position: Int): NotificationDto {
        val item = notifications.removeAt(position)
        notifyItemRemoved(position)
        return item
    }
}
