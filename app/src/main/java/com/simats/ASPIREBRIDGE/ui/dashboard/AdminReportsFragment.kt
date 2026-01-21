package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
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

class AdminReportsFragment : Fragment() {
    private var _binding: FragmentAdminUsersBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminUsersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvAdminUsers.layoutManager = LinearLayoutManager(context)
        fetchReports()
    }

    private fun fetchReports() {
        lifecycleScope.launch {
            try {
                binding.progressBar.visibility = View.VISIBLE
                val response = RetrofitInstance.api.getAdminReports()
                if (response.isSuccessful) {
                    val reports = response.body()?.get("reports") as? List<Map<String, Any>> ?: emptyList()
                    binding.rvAdminUsers.adapter = object : RecyclerView.Adapter<ReportViewHolder>() {
                        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
                            ReportViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_admin_report, parent, false))

                        override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
                            val report = reports[position]
                            holder.tvSubject.text = report["subject"]?.toString()
                            holder.tvDesc.text = report["description"]?.toString()
                            holder.tvStatus.text = "Status: ${report["status"]}"
                            
                            val user = report["userId"] as? Map<String, Any>
                            holder.tvReporter.text = "By: ${user?.get("name") ?: "Unknown"}"

                            holder.btnRespond.setOnClickListener {
                                showRespondDialog(report["_id"].toString())
                            }
                        }
                        override fun getItemCount() = reports.size
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun showRespondDialog(reportId: String) {
        val input = EditText(requireContext())
        input.hint = "Your response..."
        AlertDialog.Builder(requireContext())
            .setTitle("Respond to Report")
            .setView(input)
            .setPositiveButton("Send") { _, _ ->
                val responseText = input.text.toString().trim()
                if (responseText.isNotEmpty()) respond(reportId, responseText)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun respond(id: String, response: String) {
        lifecycleScope.launch {
            try {
                val res = RetrofitInstance.api.respondToReport(id, mapOf("response" to response, "status" to "resolved"))
                if (res.isSuccessful) {
                    Toast.makeText(context, "Response sent", Toast.LENGTH_SHORT).show()
                    fetchReports()
                }
            } catch (e: Exception) {}
        }
    }

    class ReportViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val tvSubject: TextView = v.findViewById(R.id.tvReportSubject)
        val tvReporter: TextView = v.findViewById(R.id.tvReporterName)
        val tvDesc: TextView = v.findViewById(R.id.tvReportDesc)
        val tvStatus: TextView = v.findViewById(R.id.tvReportStatus)
        val btnRespond: View = v.findViewById(R.id.btnRespond)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
