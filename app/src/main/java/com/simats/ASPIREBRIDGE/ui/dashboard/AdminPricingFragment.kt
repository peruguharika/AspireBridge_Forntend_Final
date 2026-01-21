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

class AdminPricingFragment : Fragment() {
    private var _binding: FragmentAdminUsersBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminUsersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvTitle.text = "Exam Pricing Settings"
        binding.rvAdminUsers.layoutManager = LinearLayoutManager(context)
        fetchPricing()
    }

    private fun fetchPricing() {
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getExamPrices()
                if (response.isSuccessful && response.body()?.get("success") == true) {
                    val prices = response.body()?.get("examPrices") as? List<Map<String, Any>> ?: emptyList()
                    setupAdapter(prices)
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun setupAdapter(prices: List<Map<String, Any>>) {
        binding.rvAdminUsers.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val v = LayoutInflater.from(parent.context).inflate(R.layout.item_admin_pricing, parent, false)
                return object : RecyclerView.ViewHolder(v) {}
            }
            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val item = prices[position]
                holder.itemView.findViewById<TextView>(R.id.tvCategory).text = item["category"].toString()
                holder.itemView.findViewById<TextView>(R.id.tvSubCategory).text = item["subCategory"].toString()
                holder.itemView.findViewById<TextView>(R.id.tvRate).text = "₹${item["hourlyRate"]}/hr"
                holder.itemView.findViewById<TextView>(R.id.tvDescription).text = item["description"]?.toString() ?: ""

                holder.itemView.findViewById<View>(R.id.btnEditPrice).setOnClickListener {
                    showEditDialog(item)
                }
            }
            override fun getItemCount() = prices.size
        }
    }

    private fun showEditDialog(item: Map<String, Any>) {
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_edit_pricing, null)
        val etRate = view.findViewById<EditText>(R.id.etHourlyRate)
        val etDesc = view.findViewById<EditText>(R.id.etDescription)
        
        etRate.setText(item["hourlyRate"].toString())
        etDesc.setText(item["description"]?.toString() ?: "")

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Pricing: ${item["subCategory"]}")
            .setView(view)
            .setPositiveButton("Update") { _, _ ->
                val newRate = etRate.text.toString().toIntOrNull() ?: return@setPositiveButton
                val newDesc = etDesc.text.toString()
                updatePrice(item["_id"].toString(), newRate, newDesc)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updatePrice(id: String, rate: Int, desc: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.updateExamPrice(id, mapOf("hourlyRate" to rate, "description" to desc))
                if (response.isSuccessful) {
                    Toast.makeText(context, "Pricing updated!", Toast.LENGTH_SHORT).show()
                    fetchPricing()
                }
            } catch (e: Exception) {}
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
