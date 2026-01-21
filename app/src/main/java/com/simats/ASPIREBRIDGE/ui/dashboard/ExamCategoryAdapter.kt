package com.simats.ASPIREBRIDGE.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.simats.ASPIREBRIDGE.databinding.ItemExamCategoryBinding

data class ExamCategory(val name: String, val desc: String, val initial: String)

class ExamCategoryAdapter(
    private var items: List<ExamCategory>,
    private val onClick: (ExamCategory) -> Unit
) : RecyclerView.Adapter<ExamCategoryAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemExamCategoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemExamCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvExamName.text = item.name
        holder.binding.tvExamDescription.text = item.desc
        holder.binding.tvIconText.text = item.initial
        
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount() = items.size
    
    fun updateList(newItems: List<ExamCategory>) {
        items = newItems
        notifyDataSetChanged()
    }
}
