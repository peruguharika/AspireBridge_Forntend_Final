package com.simats.ASPIREBRIDGE.ui.auth

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.ui.subscription.SubscriptionActivity
import com.simats.ASPIREBRIDGE.utils.SessionManager

class SplashFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_splash, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // If we're returning from subscription (skip or success), don't show splash delay
        val isSkipped = activity?.intent?.getBooleanExtra("skip_subscription", false) ?: false
        if (isSkipped) {
            checkPremiumStatusAndNavigate()
            return
        }

        // Normal Splash screen - 3 seconds delay
        Handler(Looper.getMainLooper()).postDelayed({
            // Check if fragment is still attached to avoid crashes
            if (isAdded) {
                checkPremiumStatusAndNavigate()
            }
        }, 3000)
    }
    
    private fun checkPremiumStatusAndNavigate() {
        val sharedPref = requireContext().getSharedPreferences("aspirebridge_prefs", android.content.Context.MODE_PRIVATE)
        val isPremium = sharedPref.getBoolean("is_premium_user", false)
        val sessionManager = SessionManager(requireContext())
        val isLoggedIn = sessionManager.isLoggedIn()
        
        // Check if we just came from skipping subscription
        val isSkipped = activity?.intent?.getBooleanExtra("skip_subscription", false) ?: false
        
        when {
            // Priority 1: If user is premium, follow normal dashboard/login logic
            isPremium -> {
                if (isLoggedIn) {
                    navigateToDashboard()
                } else {
                    findNavController().navigate(R.id.action_splashFragment_to_onboardingFragment)
                }
            }
            // Priority 2: If we are not premium and haven't skipped yet, show subscription
            !isSkipped -> {
                val intent = Intent(requireContext(), SubscriptionActivity::class.java)
                startActivity(intent)
                activity?.finish()
            }
            // Priority 3: If we skipped subscription, go to the "Normal Workflow" (Login Page flow)
            else -> {
                // If they are already logged in but skipped, we can take them to dashboard 
                // OR follow your literal requirement: "it must navigate to login page"
                // Assuming "Login page" means the start of the app's standard flow
                findNavController().navigate(R.id.action_splashFragment_to_onboardingFragment)
            }
        }
    }

    private fun navigateToDashboard() {
        val sessionManager = SessionManager(requireContext())
        val userType = sessionManager.getUser()?.getUserTypeNormalized()
        when (userType) {
            "aspirant" -> findNavController().navigate(R.id.action_splash_to_aspirantDashboard)
            "achiever" -> findNavController().navigate(R.id.action_splash_to_achieverDashboard)
            "admin" -> findNavController().navigate(R.id.action_splash_to_adminDashboard)
            else -> findNavController().navigate(R.id.action_splash_to_aspirantDashboard)
        }
    }
}
