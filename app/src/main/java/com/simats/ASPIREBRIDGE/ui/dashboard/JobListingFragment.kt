package com.simats.ASPIREBRIDGE.ui.dashboard

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.ASPIREBRIDGE.databinding.FragmentJobListingBinding

class JobListingFragment : Fragment() {
    private var _binding: FragmentJobListingBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentJobListingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val category = arguments?.getString("category") ?: "Jobs"
        binding.tvCategoryTitle.text = "$category Jobs"
        
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.rvJobListing.layoutManager = LinearLayoutManager(context)
        
        val jobs = getJobsForCategory(category)
        val adapter = JobsAdapter(jobs) { job ->
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(job.link))
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(context, "Cannot open link", Toast.LENGTH_SHORT).show()
            }
        }
        binding.rvJobListing.adapter = adapter
    }

    private fun getJobsForCategory(category: String): List<JobPost> {
        // In a real app, fetch from API filtering by category.
        // For professional demo, return tailored dummy data.
        return when {
            category.contains("UPSC") -> listOf(
                JobPost("Civil Services (Prelims)", "Union Public Service Commission", "Pan India", "₹56,100 - ₹2,50,000", "https://upsc.gov.in"),
                JobPost("Engineering Services", "UPSC", "Pan India", "₹56,100+", "https://upsc.gov.in"),
                JobPost("Combined Defence Services", "UPSC", "various", "₹56,100", "https://upsc.gov.in")
            )
            category.contains("SSC") -> listOf(
                JobPost("CGL (Combined Graduate Level)", "Staff Selection Commission", "New Delhi", "₹44,900 - ₹1,42,400", "https://ssc.nic.in"),
                JobPost("CHSL (Higher Secondary)", "SSC", "Pan India", "₹25,500 - ₹81,100", "https://ssc.nic.in"),
                JobPost("MTS (Multi Tasking)", "SSC", "Pan India", "₹18,000 - ₹56,900", "https://ssc.nic.in")
            )
            category.contains("Railways") -> listOf(
                JobPost("NTPC (Non-Technical)", "Railway Recruitment Board", "Pan India", "₹21,700 - ₹35,400", "https://indianrailways.gov.in"),
                JobPost("Junior Engineer", "RRB", "Pan India", "₹35,400", "https://indianrailways.gov.in"),
                JobPost("Group D", "RRB", "Pan India", "₹18,000", "https://indianrailways.gov.in")
            )
             category.contains("Banking") -> listOf(
                JobPost("Probationary Officer (PO)", "SBI / IBPS", "Pan India", "₹50,000+", "https://www.ibps.in"),
                JobPost("Clerk", "SBI / IBPS", "Pan India", "₹30,000+", "https://www.ibps.in"),
                JobPost("Specialist Officer", "IBPS", "Mumbai", "₹45,000+", "https://www.ibps.in")
            )
            // Default Fallback
            else -> listOf(
                JobPost("General Recruitment", category, "State Capital", "₹35,000 - ₹1,00,000", "https://google.com"),
                JobPost("Assistant Section Officer", category, "State Capital", "₹40,000", "https://google.com")
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
