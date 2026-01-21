package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentAdminUsersBinding
import kotlinx.coroutines.launch

class AdminPostsFragment : Fragment() {
    private var _binding: FragmentAdminUsersBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminUsersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvAdminUsers.layoutManager = LinearLayoutManager(context)
        fetchPosts()
    }

    private fun fetchPosts() {
        lifecycleScope.launch {
            try {
                binding.progressBar.visibility = View.VISIBLE
                val response = RetrofitInstance.api.getMentorPosts()
                if (response.isSuccessful) {
                    val posts = response.body() ?: emptyList()
                    binding.rvAdminUsers.adapter = object : RecyclerView.Adapter<PostViewHolder>() {
                        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
                            PostViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_admin_post, parent, false))

                        override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
                            val post = posts[position]
                            holder.tvName.text = post.mentorName
                            holder.tvContent.text = post.content
                            holder.btnDelete.setOnClickListener {
                                confirmDelete(post.id ?: post._id ?: "")
                            }
                        }
                        override fun getItemCount() = posts.size
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun confirmDelete(postId: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Post")
            .setMessage("Are you sure you want to remove this post from the platform?")
            .setPositiveButton("Delete") { _, _ -> deletePost(postId) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deletePost(id: String) {
        lifecycleScope.launch {
            try {
                val res = RetrofitInstance.api.deletePost(id)
                if (res.isSuccessful) {
                    Toast.makeText(context, "Post deleted", Toast.LENGTH_SHORT).show()
                    fetchPosts()
                }
            } catch (e: Exception) {}
        }
    }

    class PostViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val tvName: TextView = v.findViewById(R.id.tvMentorName)
        val tvContent: TextView = v.findViewById(R.id.tvPostContent)
        val btnDelete: View = v.findViewById(R.id.btnDelete)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
