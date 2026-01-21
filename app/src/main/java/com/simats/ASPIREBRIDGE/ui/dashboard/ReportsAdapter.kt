package com.simats.ASPIREBRIDGE.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.simats.ASPIREBRIDGE.data.model.Report
import com.simats.ASPIREBRIDGE.databinding.ItemReportBinding
import android.graphics.Color

class ReportsAdapter(
    private var reports: List<Report>
) : RecyclerView.Adapter<ReportsAdapter.ReportViewHolder>() {

    fun updateData(newReports: List<Report>) {
        reports = newReports
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val binding = ItemReportBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ReportViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        holder.bind(reports[position])
    }

    override fun getItemCount() = reports.size

    inner class ReportViewHolder(private val binding: ItemReportBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(report: Report) {
            binding.tvSubject.text = report.subject
            binding.tvDescription.text = report.description
            binding.tvStatus.text = report.status.uppercase()
            binding.tvStatus.setTextColor(if (report.status == "resolved") Color.GREEN else Color.RED)
            binding.tvDate.text = report.createdAt
        }
    }
}
