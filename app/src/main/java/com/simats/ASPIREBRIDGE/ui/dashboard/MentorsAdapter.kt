package com.simats.ASPIREBRIDGE.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.simats.ASPIREBRIDGE.data.model.User
import com.simats.ASPIREBRIDGE.databinding.ItemMentorBinding

class MentorsAdapter(
    private var mentors: List<User>,
    private val onMentorClick: (User) -> Unit
) : RecyclerView.Adapter<MentorsAdapter.MentorViewHolder>() {

    inner class MentorViewHolder(val binding: ItemMentorBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MentorViewHolder {
        val binding = ItemMentorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MentorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MentorViewHolder, position: Int) {
        val mentor = mentors[position]
        with(holder.binding) {
            tvName.text = mentor.name
            tvAvatar.text = mentor.name.firstOrNull()?.toString()?.uppercase() ?: "M"
            
            // Assuming mentor specific fields are in User model or extensions
            tvExamCleared.text = mentor.examCleared ?: "Expert"
            tvRankInfo.text = "Rank: ${mentor.rank ?: "N/A"} • ${mentor.year ?: ""}"
            
            // Placeholder for rating/price as they might not be in User model fully yet
            // tvRating.text = "${mentor.rating} (${mentor.reviewsCount})"
            // tvPrice.text = "₹${mentor.hourlyRate}"
            
            // Button Click
            btnViewProfile.setOnClickListener { onMentorClick(mentor) }
            root.setOnClickListener { onMentorClick(mentor) }
        }
    }

    override fun getItemCount() = mentors.size

    fun updateList(newList: List<User>) {
        mentors = newList
        notifyDataSetChanged()
    }
}
