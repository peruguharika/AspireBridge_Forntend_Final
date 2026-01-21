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
import com.simats.ASPIREBRIDGE.databinding.FragmentSuccessStoriesBinding
import kotlinx.coroutines.launch

import com.simats.ASPIREBRIDGE.utils.SessionManager

class SuccessStoriesFragment : Fragment() {
    private var _binding: FragmentSuccessStoriesBinding? = null
    private val binding get() = _binding!!
    private lateinit var storiesAdapter: StoriesAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSuccessStoriesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        sessionManager = SessionManager(requireContext())
        
        setupRecyclerView()
        setupFab()
        fetchStories()
    }

    private fun setupFab() {
        // Show FAB only for Achievers
        val user = sessionManager.getUser()
        if (user != null && user.userType == "achiever") {
            binding.fabAddStory.visibility = View.VISIBLE
            binding.fabAddStory.setOnClickListener {
                showAddStoryDialog()
            }
        } else {
            binding.fabAddStory.visibility = View.GONE
        }
    }

    private fun showAddStoryDialog() {
        val dialog = AddStoryDialogFragment.newInstance()
        dialog.setOnSuccessListener {
            fetchStories() // Refresh list
        }
        dialog.show(parentFragmentManager, AddStoryDialogFragment.TAG)
    }

    private fun setupRecyclerView() {
        storiesAdapter = StoriesAdapter(emptyList())
        binding.rvStories.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = storiesAdapter
        }
    }

    private fun fetchStories() {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getSuccessStories()
                if (response.isSuccessful) {
                    storiesAdapter.updateData(response.body() ?: emptyList())
                } else {
                    Toast.makeText(context, "Failed to load stories", Toast.LENGTH_SHORT).show()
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
