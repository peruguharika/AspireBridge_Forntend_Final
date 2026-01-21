package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.DialogCreatePostBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch

class CreatePostDialogFragment : BottomSheetDialogFragment() {

    private var _binding: DialogCreatePostBinding? = null
    private val binding get() = _binding!!
    
    private var onPostCreated: (() -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogCreatePostBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnClose.setOnClickListener {
            dismiss()
        }

        binding.btnCancel.setOnClickListener {
            dismiss()
        }

        binding.btnPost.setOnClickListener {
            createPost()
        }
    }

    private fun createPost() {
        val content = binding.etContent.text.toString().trim()
        val imageUrl = binding.etImageUrl.text.toString().trim()
        
        if (content.isEmpty()) {
            binding.tilContent.error = "Please enter some content"
            return
        }
        
        if (content.length < 10) {
            binding.tilContent.error = "Content must be at least 10 characters"
            return
        }
        
        binding.tilContent.error = null
        binding.btnPost.isEnabled = false
        binding.btnPost.text = "Posting..."

        val sessionManager = SessionManager(requireContext())
        val user = sessionManager.getUser()

        lifecycleScope.launch {
            try {
                val request = mutableMapOf<String, Any>(
                    "content" to content,
                    "mentorId" to (user?.getUserId() ?: ""),
                    "mentorName" to (user?.name ?: "Anonymous")
                )
                
                if (imageUrl.isNotEmpty()) {
                    request["imageUrl"] = imageUrl
                }
                
                val response = RetrofitInstance.api.createPost(request)
                
                if (response.isSuccessful && response.body()?.get("success") == true) {
                    Toast.makeText(context, "Post created successfully! ✓", Toast.LENGTH_SHORT).show()
                    onPostCreated?.invoke()
                    dismiss()
                } else {
                    val message = (response.body()?.get("message") as? String) ?: "Failed to create post"
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                binding.btnPost.isEnabled = true
                binding.btnPost.text = "Post"
            }
        }
    }

    fun setOnPostCreatedListener(listener: () -> Unit) {
        onPostCreated = listener
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(): CreatePostDialogFragment {
            return CreatePostDialogFragment()
        }
    }
}
