package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.model.Booking
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentAspirantOverviewBinding
import com.simats.ASPIREBRIDGE.databinding.ItemQuickActionBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch

class AspirantOverviewFragment : Fragment() {

    private var _binding: FragmentAspirantOverviewBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAspirantOverviewBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupQuickActions()
        fetchData()
    }

    private fun setupQuickActions() {
        // Book Slot -> Browse Mentors
        binding.cardBookSlot.setOnClickListener {
             // BrowseMentors doesn't have a direct bottom nav tab, so we'll just clear or keep Home
             parentFragmentManager.beginTransaction()
                .replace(R.id.contentFrame, BrowseMentorsFragment())
                .addToBackStack(null)
                .commit()
        }
        
        // My Sessions -> Bookings (All)
        binding.cardMySessions.setOnClickListener {
             (parentFragment as? AspirantDashboardFragment)?.setBottomNavSelection(R.id.nav_bookings_bottom, "My Bookings")
             
             parentFragmentManager.beginTransaction()
                .replace(R.id.contentFrame, AspirantBookingsFragment())
                .addToBackStack(null)
                .commit()
        }

        // Upcoming Stats -> Bookings (Confirmed)
        binding.cardUpcomingStats.setOnClickListener {
             (parentFragment as? AspirantDashboardFragment)?.setBottomNavSelection(R.id.nav_bookings_bottom, "My Bookings")
             
             val fragment = AspirantBookingsFragment()
             val bundle = Bundle()
             bundle.putString("filter", "upcoming")
             fragment.arguments = bundle
             
             parentFragmentManager.beginTransaction()
                .replace(R.id.contentFrame, fragment)
                .addToBackStack(null)
                .commit()
        }

        // Completed Stats -> Bookings (Completed)
        binding.cardCompletedStats.setOnClickListener {
             (parentFragment as? AspirantDashboardFragment)?.setBottomNavSelection(R.id.nav_bookings_bottom, "My Bookings")
             
             val fragment = AspirantBookingsFragment()
             val bundle = Bundle()
             bundle.putString("filter", "completed")
             fragment.arguments = bundle
             
             parentFragmentManager.beginTransaction()
                .replace(R.id.contentFrame, fragment)
                .addToBackStack(null)
                .commit()
        }
    }

    private fun fetchData() {
        val user = sessionManager.getUser() ?: return
        val userId = user.getUserId()
        
        val firstName = user.name?.split(" ")?.firstOrNull() ?: "User"
        binding.tvWelcome.text = "Welcome back, $firstName! 👋"

        lifecycleScope.launch {
            try {
                // Fetch Bookings (Only for Stats Count now)
                val bookingsResponse = RetrofitInstance.api.getUserBookings(userId, "aspirant")
                if (bookingsResponse.isSuccessful && bookingsResponse.body()?.success == true) {
                    val bookings = bookingsResponse.body()?.bookings ?: emptyList()
                    val confirmedCount = bookings.filter { it.status.lowercase() == "confirmed" }.size
                    binding.tvUpcomingCount.text = confirmedCount.toString()
                }

                // Fetch Sessions (Completed Count)
                 val sessionsResponse = RetrofitInstance.api.getUserSessions(userId)
                  if (sessionsResponse.isSuccessful && sessionsResponse.body()?.success == true) {
                      val sessions = sessionsResponse.body()?.sessions ?: emptyList()
                      binding.tvCompletedCount.text = sessions.filter { it.status.lowercase() == "completed" }.size.toString()
                  }

            } catch (e: Exception) {
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
