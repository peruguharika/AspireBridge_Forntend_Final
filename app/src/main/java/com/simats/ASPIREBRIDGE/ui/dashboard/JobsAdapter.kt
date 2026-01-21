package com.simats.ASPIREBRIDGE.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.simats.ASPIREBRIDGE.databinding.ItemJobBinding

data class JobPost(
    val title: String,
    val company: String,
    val location: String,
    val salary: String,
    val link: String
)

class JobsAdapter(
    private var jobs: List<JobPost>,
    private val onApplyClick: (JobPost) -> Unit
) : RecyclerView.Adapter<JobsAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemJobBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemJobBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val job = jobs[position]
        holder.binding.tvJobTitle.text = job.title
        holder.binding.tvJobCompany.text = job.company
        holder.binding.tvJobLocation.text = job.location
        holder.binding.tvJobSalary.text = job.salary
        
        holder.binding.btnApply.setOnClickListener { onApplyClick(job) }
    }

    override fun getItemCount() = jobs.size
    
    fun updateList(newJobs: List<JobPost>) {
        jobs = newJobs
        notifyDataSetChanged()
    }
}
