package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.model.User
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentBrowseMentorsBinding
import kotlinx.coroutines.launch
import java.util.Locale

class BrowseMentorsFragment : Fragment() {

    private var _binding: FragmentBrowseMentorsBinding? = null
    private val binding get() = _binding!!
    private lateinit var mentorsAdapter: MentorsAdapter
    private var allMentors: List<User> = emptyList()
    private var selectedCategory = "All Exams"

    private val categories = listOf(
        "All Exams", "SSC", "UPSC", "Banking", "Railway", 
        "IBPS", "State PSC", "Defense", "Insurance", "Teaching", "Police"
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBrowseMentorsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupCategories()
        setupSearch()
        fetchMentors()
    }

    private fun setupRecyclerView() {
        mentorsAdapter = MentorsAdapter(emptyList()) { mentor ->
            // Handle Mentor Click - Navigate to Profile
            val profileFragment = MentorProfileFragment.newInstance(mentor.getUserId())
            
            // Assuming we are in a container handled by parent (AspirantDashboard)
            // We want to overlay everything or replace contentFrame
            parentFragmentManager.beginTransaction()
                .replace(R.id.contentFrame, profileFragment)
                .addToBackStack(null)
                .commit()
        }
        binding.rvMentors.layoutManager = LinearLayoutManager(context)
        binding.rvMentors.adapter = mentorsAdapter
    }

    private fun setupCategories() {
        for (category in categories) {
            val btn = Button(context)
            btn.text = category
            btn.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { marginEnd = 16 }
            
            updateCategoryButtonStyle(btn, category == selectedCategory)
            
            btn.setOnClickListener {
                selectedCategory = category
                refreshCategoryButtons()
                filterMentors()
            }
            binding.layoutCategories.addView(btn)
        }
    }

    private fun refreshCategoryButtons() {
        val count = binding.layoutCategories.childCount
        for (i in 0 until count) {
            val view = binding.layoutCategories.getChildAt(i)
            if (view is Button) {
                updateCategoryButtonStyle(view, view.text.toString() == selectedCategory)
            }
        }
    }

    private fun updateCategoryButtonStyle(btn: Button, isSelected: Boolean) {
        if (isSelected) {
            btn.setBackgroundResource(R.drawable.type_selected_bg) // Reusing existing drawable or create pill shape
            btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        } else {
            btn.setBackgroundResource(R.drawable.type_unselected_bg)
            btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filterMentors(s.toString())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun fetchMentors() {
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                // Fetch approved achievers
                val response = RetrofitInstance.api.getAllUsers("achiever", true)
                if (response.isSuccessful && response.body()?.success == true) {
                    allMentors = response.body()?.users ?: emptyList()
                    filterMentors()
                } else {
                    Toast.makeText(context, "Failed to load mentors", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun filterMentors(query: String? = null) {
        val searchQuery = query ?: binding.etSearch.text.toString()
        val filtered = allMentors.filter { mentor ->
            val matchesSearch = mentor.name.lowercase(Locale.ROOT).contains(searchQuery.lowercase(Locale.ROOT)) ||
                                (mentor.examCleared?.lowercase(Locale.ROOT)?.contains(searchQuery.lowercase(Locale.ROOT)) == true)
            
            val matchesCategory = if (selectedCategory == "All Exams") true else {
                mentor.examCategory == selectedCategory || mentor.examSubCategory?.contains(selectedCategory) == true
            }

            matchesSearch && matchesCategory
        }
        mentorsAdapter.updateList(filtered)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
