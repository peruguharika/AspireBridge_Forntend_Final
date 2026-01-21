package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.databinding.FragmentJobsBinding

class JobsFragment : Fragment() {
    private var _binding: FragmentJobsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentJobsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup RecyclerView
        binding.rvExamCategories.layoutManager = LinearLayoutManager(context)
        
        // Initial Adapter with Central Data
        val adapter = ExamCategoryAdapter(getCentralExams()) { item ->
            // Use parentFragmentManager to stay within the contentFrame flow
            val fragment = JobListingFragment().apply {
                arguments = Bundle().apply { putString("category", item.name) }
            }
            parentFragmentManager.beginTransaction()
                .replace(R.id.contentFrame, fragment)
                .addToBackStack(null)
                .commit()
        }
        binding.rvExamCategories.adapter = adapter

        // Setup Tabs
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.text) {
                    "Central Govt" -> adapter.updateList(getCentralExams())
                    "State Govt" -> adapter.updateList(getStateExams())
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }
    
    private fun getCentralExams() = listOf(
        ExamCategory("UPSC", "Union Public Service Commission", "U"),
        ExamCategory("SSC", "Staff Selection Commission", "S"),
        ExamCategory("Railways (RRB)", "Railway Recruitment Board", "R"),
        ExamCategory("Banking (IBPS/SBI)", "Probationary Officers & Clerks", "B"),
        ExamCategory("Defence (NDA/CDS)", "National Defence Academy", "D"),
        ExamCategory("ISRO / DRDO", "Scientific & Research Orgs", "I")
    )

    private fun getStateExams() = listOf(
        ExamCategory("TNPSC", "Tamil Nadu Public Service Commission", "T"),
        ExamCategory("APPSC", "Andhra Pradesh Public Service", "A"),
        ExamCategory("KPSC", "Karnataka Public Service Commission", "K"),
        ExamCategory("MPSC", "Maharashtra Public Service Commission", "M"),
        ExamCategory("UPPSC", "Uttar Pradesh Public Service", "U"),
        ExamCategory("State Police", "Sub-Inspector & Constable Exams", "P")
    )

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
