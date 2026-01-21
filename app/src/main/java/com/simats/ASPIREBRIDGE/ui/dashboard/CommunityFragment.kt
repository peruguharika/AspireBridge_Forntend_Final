package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentCommunityBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch

class CommunityFragment : Fragment() {
    private var _binding: FragmentCommunityBinding? = null
    private val binding get() = _binding!!
    private lateinit var postsAdapter: PostsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCommunityBinding.inflate(inflater, container, false)
        return binding.root
    }

    private lateinit var sessionManager: SessionManager

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        setupRecyclerView()
        fetchPosts()
    }

    private fun setupRecyclerView() {
        val userId = sessionManager.getUser()?.getUserId()
        postsAdapter = PostsAdapter(emptyList(), userId, { post ->
            likePost(post.id ?: post._id ?: "")
        }, { post ->
            showCommentDialog(post.id ?: post._id ?: "")
        })
        binding.rvPosts.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = postsAdapter
        }
    }

    private fun showCommentDialog(postId: String) {
        val editText = android.widget.EditText(requireContext())
        editText.hint = "Write a comment..."
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Add Comment")
            .setView(editText)
            .setPositiveButton("Post") { _, _ ->
                val comment = editText.text.toString()
                if (comment.isNotEmpty()) {
                    addComment(postId, comment)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun addComment(postId: String, comment: String) {
        val user = sessionManager.getUser()
        val request = mapOf("comment" to comment, "userName" to (user?.name ?: "User"))
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.commentOnPost(postId, request)
                if (response.isSuccessful) {
                    fetchPosts()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun likePost(postId: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.likePost(postId)
                if (response.isSuccessful) {
                    fetchPosts() // Refresh posts to see updated like counts
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun fetchPosts() {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getMentorPosts()
                if (response.isSuccessful) {
                    postsAdapter.updateData(response.body() ?: emptyList())
                } else {
                    Toast.makeText(context, "Failed to load posts", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
