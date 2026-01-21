package com.simats.ASPIREBRIDGE.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.simats.ASPIREBRIDGE.data.model.Slot
import com.simats.ASPIREBRIDGE.databinding.ItemMentorSlotBinding

class MentorSlotsAdapter(
    private var slots: List<Slot>,
    private val onDelete: (Slot) -> Unit
) : RecyclerView.Adapter<MentorSlotsAdapter.SlotViewHolder>() {

    fun updateData(newSlots: List<Slot>) {
        slots = newSlots
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlotViewHolder {
        val binding = ItemMentorSlotBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SlotViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SlotViewHolder, position: Int) {
        holder.bind(slots[position])
    }

    override fun getItemCount() = slots.size

    inner class SlotViewHolder(private val binding: ItemMentorSlotBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(slot: Slot) {
            binding.tvSlotDay.text = slot.day
            binding.tvSlotInfo.text = "${slot.startTime} - ${slot.endTime}"
            binding.btnDelete.setOnClickListener { onDelete(slot) }
        }
    }
}
