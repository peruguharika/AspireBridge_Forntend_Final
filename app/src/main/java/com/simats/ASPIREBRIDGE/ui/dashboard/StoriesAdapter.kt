package com.simats.ASPIREBRIDGE.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.simats.ASPIREBRIDGE.databinding.ItemStoryBinding

import com.simats.ASPIREBRIDGE.data.model.SuccessStory

class StoriesAdapter(
    private var stories: List<SuccessStory>
) : RecyclerView.Adapter<StoriesAdapter.StoryViewHolder>() {

    fun updateData(newStories: List<SuccessStory>) {
        stories = newStories
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StoryViewHolder {
        val binding = ItemStoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return StoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StoryViewHolder, position: Int) {
        holder.bind(stories[position])
    }

    override fun getItemCount() = stories.size

    inner class StoryViewHolder(private val binding: ItemStoryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(story: SuccessStory) {
            binding.tvTitle.text = "${story.name} - ${story.role}"
            binding.tvContent.text = story.story
            
            val imageUrl = story.imageUrl
            val finalUrl = if (!imageUrl.isNullOrEmpty() && !imageUrl.startsWith("http")) {
                com.simats.ASPIREBRIDGE.utils.AppConfig.BASE_URL.removeSuffix("api/") + imageUrl.removePrefix("/")
            } else {
                imageUrl
            }
            
            binding.ivStoryImage.load(finalUrl) {
                 placeholder(com.simats.ASPIREBRIDGE.R.drawable.circle_bg)
                 error(com.simats.ASPIREBRIDGE.R.drawable.circle_bg)
            }
        }
    }
}
