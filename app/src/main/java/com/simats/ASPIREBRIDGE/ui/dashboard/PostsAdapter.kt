package com.simats.ASPIREBRIDGE.ui.dashboard

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.simats.ASPIREBRIDGE.data.model.MentorPost
import com.simats.ASPIREBRIDGE.databinding.ItemPostBinding

class PostsAdapter(
    private var posts: List<MentorPost>,
    private val currentUserId: String?,
    private val onLikeClick: (MentorPost) -> Unit,
    private val onCommentClick: (MentorPost) -> Unit
) : RecyclerView.Adapter<PostsAdapter.PostViewHolder>() {

    fun updateData(newPosts: List<MentorPost>) {
        posts = newPosts
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(posts[position])
    }

    override fun getItemCount() = posts.size

    inner class PostViewHolder(private val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(post: MentorPost) {
            binding.tvMentorName.text = post.mentorName
            binding.tvPostContent.text = post.content
            binding.tvPostDate.text = post.createdAt?.split("T")?.get(0) ?: ""
            
            if (!post.imageUrl.isNullOrEmpty()) {
                binding.ivPostImage.visibility = View.VISIBLE
                binding.ivPostImage.load(post.imageUrl)
            } else {
                binding.ivPostImage.visibility = View.GONE
            }
            
            val likesCount = post.likes ?: 0
            val isLiked = post.likedBy?.contains(currentUserId) == true || post.isLiked == true
            
            binding.btnLike.text = "Like ($likesCount)"
            binding.btnLike.setCompoundDrawablesWithIntrinsicBounds(
                if (isLiked) android.R.drawable.btn_star_big_on else android.R.drawable.btn_star_big_off,
                0, 0, 0
            )

            binding.btnLike.setOnClickListener { onLikeClick(post) }

            val commentCount = post.comments?.size ?: 0
            binding.btnComment.text = "Comment ($commentCount)"
            binding.btnComment.setOnClickListener { onCommentClick(post) }
        }
    }
}
