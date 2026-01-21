package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.databinding.FragmentAchieverDashboardBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager

class AchieverDashboardFragment : Fragment() {

    private var _binding: FragmentAchieverDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAchieverDashboardBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize Retrofit with auth token for all child fragments
        com.simats.ASPIREBRIDGE.data.network.RetrofitInstance.init(requireContext())

        setupToolbar()
        setupBottomNavigation()
        
        // Load default fragment (Home/Overview)
        if (savedInstanceState == null) {
            loadFragment(AchieverOverviewFragment())
            binding.bottomNavigation.selectedItemId = R.id.nav_home_achiever
        }
    }

    private fun setupToolbar() {
        (activity as? AppCompatActivity)?.setSupportActionBar(binding.toolbar)
        
        val user = sessionManager.getUser()
        if (user != null) {
            binding.toolbar.title = "Welcome, ${user.name.split(" ")[0]}"
        } else {
            binding.toolbar.title = "AspireBridge Mentor"
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home_achiever -> {
                    binding.toolbar.title = "Home"
                    loadFragment(AchieverOverviewFragment())
                    true
                }
                R.id.nav_slots -> {
                    // Check approval status dynamically each time (in case it was updated)
                    val user = sessionManager.getUser()
                    val isApproved = user?.isApproved == true || user?.approved == true || user?.approvalStatus?.lowercase() == "approved"
                    
                    if (isApproved) {
                        binding.toolbar.title = "Manage Slots"
                        loadFragment(AvailabilityManagerFragment())
                    } else {
                        android.widget.Toast.makeText(context, "⚠️ Your profile must be verified to add slots", android.widget.Toast.LENGTH_LONG).show()
                        binding.bottomNavigation.selectedItemId = R.id.nav_home_achiever
                    }
                    true
                }
                R.id.nav_bookings_achiever -> {
                    binding.toolbar.title = "Booking Requests"
                    loadFragment(AchieverBookingsFragment())
                    true
                }
                R.id.nav_earnings -> {
                    binding.toolbar.title = "My Earnings"
                    loadFragment(WalletFragment())
                    true
                }
                R.id.nav_profile_achiever -> {
                    binding.toolbar.title = "Profile"
                    loadFragment(AchieverProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        childFragmentManager.beginTransaction()
            .replace(R.id.contentFrame, fragment)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
