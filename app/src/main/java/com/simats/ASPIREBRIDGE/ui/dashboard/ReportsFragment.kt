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
import com.simats.ASPIREBRIDGE.databinding.FragmentReportsBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch

class ReportsFragment : Fragment() {
    private var _binding: FragmentReportsBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private lateinit var reportsAdapter: ReportsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportsBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        binding.btnNewReport.setOnClickListener {
            val dialog = CreateReportDialogFragment()
            dialog.setOnSuccessListener {
                fetchReports()
            }
            dialog.show(parentFragmentManager, "create_report")
        }
        fetchReports()
    }

    private fun setupRecyclerView() {
        reportsAdapter = ReportsAdapter(emptyList())
        binding.rvReports.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = reportsAdapter
        }
    }

    private fun fetchReports() {
        val userId = sessionManager.getUser()?.getUserId() ?: return
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getUserReports(userId)
                if (response.isSuccessful) {
                    reportsAdapter.updateData(response.body()?.reports ?: emptyList())
                } else {
                    Toast.makeText(context, "Failed to load reports", Toast.LENGTH_SHORT).show()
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
