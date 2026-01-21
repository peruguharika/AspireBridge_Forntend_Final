package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentAdminOverviewBinding
import kotlinx.coroutines.launch

class AdminOverviewFragment : Fragment() {
    private var _binding: FragmentAdminOverviewBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminOverviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvRecentActivity.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
        setupCardClickListeners()
        fetchStats()
    }

    private fun setupCardClickListeners() {
        val dashboard = parentFragment as? AdminDashboardFragment ?: return
        val bottomNav = dashboard.view?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(com.simats.ASPIREBRIDGE.R.id.adminBottomNavigation)

        binding.root.findViewById<View>(com.simats.ASPIREBRIDGE.R.id.cardTotalUsers)?.setOnClickListener {
            bottomNav?.selectedItemId = com.simats.ASPIREBRIDGE.R.id.nav_admin_users
        }

        binding.root.findViewById<View>(com.simats.ASPIREBRIDGE.R.id.cardActiveMentors)?.setOnClickListener {
            // Navigate to Mentors List (Filtered Users)
            val fragment = AdminUsersFragment()
            val args = Bundle()
            args.putString("filter", "achiever")
            fragment.arguments = args
            
            dashboard.updateTitle("Active Mentors")
            dashboard.loadFragment(fragment)
        }

        binding.root.findViewById<View>(com.simats.ASPIREBRIDGE.R.id.cardTotalBookings)?.setOnClickListener {
            dashboard.updateTitle("All Bookings")
            dashboard.loadFragment(AdminBookingsFragment())
        }

        binding.root.findViewById<View>(com.simats.ASPIREBRIDGE.R.id.cardTotalRevenue)?.setOnClickListener {
             bottomNav?.selectedItemId = com.simats.ASPIREBRIDGE.R.id.nav_admin_wallet
        }
    }

    private fun fetchStats() {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getAdminStats()
                if (response.isSuccessful) {
                    val body = response.body() ?: return@launch
                    val stats = body["statistics"] as? Map<String, Any>
                    
                    val users = stats?.get("users") as? Map<String, Any>
                    binding.tvTotalUsers.text = users?.get("total")?.toString() ?: "0"
                    binding.tvMentors.text = users?.get("achievers")?.toString() ?: "0"

                    val bookings = stats?.get("bookings") as? Map<String, Any>
                    binding.tvTotalBookings.text = bookings?.get("total")?.toString() ?: "0"

                    val payments = stats?.get("payments") as? Map<String, Any>
                    binding.tvRevenue.text = "₹" + (payments?.get("totalRevenue")?.toString() ?: "0")

                    val recentActivity = body["recentActivity"] as? Map<String, Any>
                    val recentUsers = recentActivity?.get("users") as? List<Map<String, Any>> ?: emptyList()
                    setupRecentActivity(recentUsers)
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error fetching stats", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupRecentActivity(activities: List<Map<String, Any>>) {
        binding.rvRecentActivity.adapter = object : androidx.recyclerview.widget.RecyclerView.Adapter<androidx.recyclerview.widget.RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): androidx.recyclerview.widget.RecyclerView.ViewHolder {
                val v = LayoutInflater.from(parent.context).inflate(com.simats.ASPIREBRIDGE.R.layout.item_activity, parent, false)
                return object : androidx.recyclerview.widget.RecyclerView.ViewHolder(v) {}
            }
            override fun onBindViewHolder(holder: androidx.recyclerview.widget.RecyclerView.ViewHolder, position: Int) {
                val user = activities[position]
                holder.itemView.findViewById<android.widget.TextView>(com.simats.ASPIREBRIDGE.R.id.tvActivityTitle).text = "New User Registered"
                holder.itemView.findViewById<android.widget.TextView>(com.simats.ASPIREBRIDGE.R.id.tvActivitySubtitle).text = "${user["name"]} (${user["userType"]})"
                holder.itemView.findViewById<android.widget.TextView>(com.simats.ASPIREBRIDGE.R.id.tvActivityTime).text = user["createdAt"]?.toString()?.take(10)
            }
            override fun getItemCount() = activities.size
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
