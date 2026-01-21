package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.databinding.FragmentAspirantDashboardBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager

class AspirantDashboardFragment : Fragment() {

    private var _binding: FragmentAspirantDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAspirantDashboardBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupBottomNavigation()
        
        // Load default fragment (Home/Overview)
        if (savedInstanceState == null) {
            loadFragment(AspirantOverviewFragment())
            binding.bottomNavigation.selectedItemId = R.id.nav_home
        }
    }

    private fun setupToolbar() {
        (activity as? AppCompatActivity)?.setSupportActionBar(binding.toolbar)
        
        val user = sessionManager.getUser()
        if (user != null) {
            val firstName = user.name.split(" ").firstOrNull() ?: user.name
            binding.toolbar.title = "Welcome, $firstName"
        } else {
            binding.toolbar.title = "AspireBridge"
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    binding.toolbar.title = "Home"
                    loadFragment(AspirantOverviewFragment())
                    true
                }
                // nav_mentors removed
                R.id.nav_bookings_bottom -> {
                    binding.toolbar.title = "My Bookings"
                    loadFragment(AspirantBookingsFragment())
                    true
                }
                R.id.nav_explore -> {
                    binding.toolbar.title = "Explore"
                    loadFragment(ExploreFragment())
                    true
                }
                R.id.nav_profile_bottom -> {
                    binding.toolbar.title = "Profile"
                    loadFragment(AspirantProfileFragment())
                    true
                }
                else -> false
            }
        }
    }


    fun setBottomNavSelection(itemId: Int, title: String? = null) {
        if (_binding != null) {
            binding.bottomNavigation.selectedItemId = itemId
            if (title != null) {
                binding.toolbar.title = title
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
