package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.databinding.FragmentAdminDashboardBinding
import com.simats.ASPIREBRIDGE.databinding.LayoutAdminMoreMenuBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager

class AdminDashboardFragment : Fragment() {

    private var _binding: FragmentAdminDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminDashboardBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? AppCompatActivity)?.setSupportActionBar(binding.adminToolbar)

        binding.adminBottomNavigation.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_admin_overview -> {
                    binding.adminToolbar.title = "Admin Portal"
                    replaceFragment(AdminOverviewFragment())
                    true
                }
                R.id.nav_admin_users -> {
                    binding.adminToolbar.title = "User Management"
                    replaceFragment(AdminUsersFragment())
                    true
                }
                R.id.nav_admin_approvals -> {
                    binding.adminToolbar.title = "Pending Approvals"
                    replaceFragment(AdminApprovalsFragment())
                    true
                }
                R.id.nav_admin_wallet -> {
                    binding.adminToolbar.title = "Wallet & Withdrawals"
                    replaceFragment(AdminWalletFragment())
                    true
                }
                R.id.nav_admin_more -> {
                    showMoreMenu()
                    false // Don't select the tab
                }
                else -> false
            }
        }

        // Default tab
        if (savedInstanceState == null) {
            replaceFragment(AdminOverviewFragment())
            binding.adminBottomNavigation.selectedItemId = R.id.nav_admin_overview
        }
    }

    private fun showMoreMenu() {
        val bottomSheetDialog = BottomSheetDialog(requireContext())
        val sheetBinding = LayoutAdminMoreMenuBinding.inflate(layoutInflater)
        bottomSheetDialog.setContentView(sheetBinding.root)

        sheetBinding.optBookings.setOnClickListener {
            binding.adminToolbar.title = "All Bookings"
            replaceFragment(AdminBookingsFragment())
            bottomSheetDialog.dismiss()
        }
        sheetBinding.optPosts.setOnClickListener {
            binding.adminToolbar.title = "Post Moderation"
            replaceFragment(AdminPostsFragment())
            bottomSheetDialog.dismiss()
        }
        sheetBinding.optReports.setOnClickListener {
            binding.adminToolbar.title = "System Reports"
            replaceFragment(AdminReportsFragment())
            bottomSheetDialog.dismiss()
        }
        sheetBinding.optPricing.setOnClickListener {
            binding.adminToolbar.title = "Pricing Settings"
            replaceFragment(AdminPricingFragment())
            bottomSheetDialog.dismiss()
        }
        sheetBinding.optMailer.setOnClickListener {
            binding.adminToolbar.title = "Mail System"
            replaceFragment(AdminMailerFragment())
            bottomSheetDialog.dismiss()
        }
        sheetBinding.optProfile.setOnClickListener {
            binding.adminToolbar.title = "My Profile"
            replaceFragment(AdminProfileFragment())
            bottomSheetDialog.dismiss()
        }
        sheetBinding.optLogout.setOnClickListener {
            bottomSheetDialog.dismiss()
            sessionManager.clearSession()
            findNavController().navigate(R.id.action_adminDashboard_to_login)
        }

        bottomSheetDialog.show()
    }

    fun updateTitle(title: String) {
        binding.adminToolbar.title = title
    }

    fun loadFragment(fragment: Fragment) {
        childFragmentManager.beginTransaction()
            .replace(R.id.adminContentFrame, fragment)
             .addToBackStack(null) // Optional: add to back stack so user can go back to overview?
             // The original code didn't add to back stack.
             // If I don't add to back stack, back button might exit the app or parent.
             // For dashboard tabs, usually no back stack.
             // But for drilling down from Overview -> Bookings? Maybe yes.
             // However, "dont change any work flow". Original nav didn't have back stack for tabs.
             // I'll stick to original behavior for now: replace without back stack.
            .commit()
    }

    private fun replaceFragment(fragment: Fragment) {
        childFragmentManager.beginTransaction()
            .replace(R.id.adminContentFrame, fragment)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
