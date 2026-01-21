package com.simats.ASPIREBRIDGE.ui.dashboard

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.model.Slot

class SlotsAdapter(
    var slots: List<Slot>,
    private val onSlotClick: (Slot) -> Unit
) : RecyclerView.Adapter<SlotsAdapter.SlotViewHolder>() {

    var selectedPosition = -1

    inner class SlotViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDay: TextView = itemView.findViewById(R.id.tvDay)
        val tvTime: TextView = itemView.findViewById(R.id.tvTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlotViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_slot, parent, false)
        return SlotViewHolder(view)
    }

    override fun onBindViewHolder(holder: SlotViewHolder, position: Int) {
        val slot = slots[position]
        
        // Show day (e.g., "Wednesday")
        holder.tvDay.text = slot.day
        holder.tvDay.visibility = if (slot.day.isNotEmpty()) View.VISIBLE else View.GONE
        
        // Show time (e.g., "09:11 - 10:11")
        holder.tvTime.text = "${slot.startTime} - ${slot.endTime}"
        
        if (slot.isBooked) {
            holder.tvDay.setTextColor(Color.GRAY)
            holder.tvTime.setTextColor(Color.GRAY)
            holder.itemView.setBackgroundResource(R.drawable.bg_card_rounded)
            holder.itemView.alpha = 0.5f
        } else {
            holder.itemView.alpha = 1.0f
            if (selectedPosition == position) {
                holder.tvDay.setTextColor(Color.WHITE)
                holder.tvTime.setTextColor(Color.WHITE)
                holder.itemView.setBackgroundResource(R.drawable.type_selected_bg)
            } else {
                holder.tvDay.setTextColor(Color.parseColor("#4F46E5"))
                holder.tvTime.setTextColor(Color.BLACK)
                holder.itemView.setBackgroundResource(R.drawable.bg_card_rounded)
            }
             
            holder.itemView.setOnClickListener {
                selectedPosition = holder.adapterPosition
                notifyDataSetChanged()
                onSlotClick(slot)
            }
        }
    }

    override fun getItemCount() = slots.size
}

