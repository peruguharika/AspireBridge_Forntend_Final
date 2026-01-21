package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.model.Booking
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentAchieverOverviewBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AchieverOverviewFragment : Fragment() {

    private var _binding: FragmentAchieverOverviewBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAchieverOverviewBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        android.widget.Toast.makeText(context, "Achiever Dashboard v4", android.widget.Toast.LENGTH_SHORT).show()
        
        // Create Post button
        binding.cardCreatePost.setOnClickListener {
            val dialog = CreatePostDialogFragment.newInstance()
            dialog.setOnPostCreatedListener {
                Toast.makeText(context, "Post created! Check Community.", Toast.LENGTH_SHORT).show()
            }
            dialog.show(childFragmentManager, "CreatePostDialog")
        }
        
        // First refresh user data from backend to get latest approval status
        refreshUserDataAndFetch()

        setupCardClickListeners()
    }



    private fun refreshUserDataAndFetch() {
        val user = sessionManager.getUser()
        if (user == null) {
            // No user saved, just try to show whatever we can
            if (isAdded && _binding != null) {
                fetchData()
            }
            return
        }
        val userId = user.getUserId()
        
        lifecycleScope.launch {
            try {
                // Fetch latest user data from backend
                val response = RetrofitInstance.api.getUserDetails(userId)
                if (response.isSuccessful && response.body()?.success == true) {
                    response.body()?.user?.let { updatedUser ->
                        // Save updated user data to session
                        sessionManager.saveUser(updatedUser)
                    }
                }
            } catch (e: Exception) {
                // Network error, continue with cached data
                android.util.Log.e("AchieverOverview", "Failed to refresh user data: ${e.message}")
            }
            // Always fetch dashboard data
            if (isAdded && _binding != null) {
                fetchData()
            }
        }
    }

    private fun fetchData() {
        if (!isAdded || _binding == null) return
        val user = sessionManager.getUser() ?: return
        val userId = user.getUserId()
        val ctx = context ?: return
        
        binding.tvWelcome.text = "Welcome back, ${user.name.split(" ")[0]}! 🎓"

        // Handle Verification Status UI - check both isApproved and approvalStatus
        val isVerified = user.isApproved || user.approved == true || user.approvalStatus?.lowercase() == "approved"
        
        if (isVerified) {
            // Show verified status with green styling
            binding.layoutVerification.background = ContextCompat.getDrawable(ctx, R.drawable.bg_status_verified)
            binding.ivVerificationIcon.setImageResource(R.drawable.ic_verified_check)
            binding.ivVerificationIcon.imageTintList = null
            binding.ivVerificationIcon.background = ContextCompat.getDrawable(ctx, R.drawable.ic_circle_green)
            binding.tvVerificationTitle.text = "Profile Verified"
            binding.tvVerificationTitle.setTextColor(ContextCompat.getColor(ctx, R.color.green_primary))
            binding.tvVerificationDesc.text = "Your profile is live and visible to students."
            binding.tvVerificationDesc.setTextColor(android.graphics.Color.parseColor("#059669"))
        } else {
            // Show pending status with yellow/amber styling
            binding.layoutVerification.background = ContextCompat.getDrawable(ctx, R.drawable.bg_status_pending_card)
            binding.ivVerificationIcon.setImageResource(R.drawable.ic_pending_warning)
            binding.ivVerificationIcon.imageTintList = null
            binding.ivVerificationIcon.background = ContextCompat.getDrawable(ctx, R.drawable.ic_circle_orange)
            binding.tvVerificationTitle.text = "Pending - Waiting for Approval"
            binding.tvVerificationTitle.setTextColor(android.graphics.Color.parseColor("#92400E"))
            binding.tvVerificationDesc.text = "Your profile is under review."
            binding.tvVerificationDesc.setTextColor(android.graphics.Color.parseColor("#B45309"))
        }

        lifecycleScope.launch {
            try {
                // Fetch Bookings (mode=achiever) to just get counts
                val bookingsResponse = RetrofitInstance.api.getUserBookings(userId, "achiever")
                if (isAdded && _binding != null && bookingsResponse.isSuccessful && bookingsResponse.body()?.success == true) {
                    val bookings = bookingsResponse.body()?.bookings ?: emptyList()
                    val upcomingCount = bookings.filter { it.status == "confirmed" }.size
                    val pendingCount = bookings.filter { it.status == "pending" }.size
                    
                    binding.tvUpcomingCount.text = upcomingCount.toString()
                    binding.tvPendingCount.text = pendingCount.toString()
                }

                // Fetch Sessions
                 val sessionsResponse = RetrofitInstance.api.getUserSessions(userId)
                 if (isAdded && _binding != null && sessionsResponse.isSuccessful && sessionsResponse.body()?.success == true) {
                     val sessions = sessionsResponse.body()?.sessions ?: emptyList()
                     binding.tvCompletedCount.text = sessions.filter { it.status == "completed" }.size.toString()
                 }
                 
                 // Fetch Earnings
                 val earningsResponse = RetrofitInstance.api.getMentorEarnings(userId)
                 if (isAdded && _binding != null && earningsResponse.isSuccessful && earningsResponse.body()?.success == true) {
                     val totalDefault = earningsResponse.body()?.earnings?.totalEarnings ?: 0
                     binding.tvEarnings.text = "₹$totalDefault"
                 }

            } catch (e: Exception) {
                // Handle error
                android.util.Log.e("AchieverOverview", "Error fetching data: ${e.message}")
            }
        }
    }

    private fun setupCardClickListeners() {
        // Navigate to Bookings Tab for Upcoming & Pending
        val navigateToBookings = View.OnClickListener {
            parentFragment?.view?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation)?.selectedItemId = R.id.nav_bookings_achiever
        }

        binding.cardUpcoming.setOnClickListener(navigateToBookings)
        binding.cardPending.setOnClickListener(navigateToBookings)

        // Navigate to Completed Sessions Fragment
        binding.cardCompleted.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.contentFrame, AchieverCompletedSessionsFragment())
                .addToBackStack(null)
                .commit()
        }

        // Navigate to Earnings (Wallet)
        binding.cardEarnings.setOnClickListener {
            parentFragment?.view?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation)?.selectedItemId = R.id.nav_earnings
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
