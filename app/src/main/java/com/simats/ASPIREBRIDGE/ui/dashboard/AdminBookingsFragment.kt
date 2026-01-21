package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentAdminBookingsBinding
import kotlinx.coroutines.launch

class AdminBookingsFragment : Fragment() {
    private var _binding: FragmentAdminBookingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminBookingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fetchBookings()
    }

    private fun fetchBookings() {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getAdminBookings()
                if (response.isSuccessful) {
                    val bookings = response.body()?.get("bookings") as? List<Map<String, Any>> ?: emptyList()
                    // Using a simple list adapter for demonstration
                    binding.lvBookings.adapter = object : BaseAdapter() {
                        override fun getCount() = bookings.size
                        override fun getItem(p0: Int) = bookings[p0]
                        override fun getItemId(p0: Int) = p0.toLong()
                        override fun getView(p0: Int, p1: View?, p2: ViewGroup?): View {
                            val view = p1 ?: LayoutInflater.from(context).inflate(android.R.layout.simple_list_item_2, p2, false)
                            val booking = getItem(p0)
                            view.findViewById<TextView>(android.R.id.text1).text = "${booking["aspirantName"]} with ${booking["mentorName"]}"
                            view.findViewById<TextView>(android.R.id.text2).text = "Status: ${booking["status"]} | Date: ${booking["date"]}"
                            return view
                        }
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to fetch bookings", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
