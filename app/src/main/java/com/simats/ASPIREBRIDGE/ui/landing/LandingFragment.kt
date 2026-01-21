package com.simats.ASPIREBRIDGE.ui.landing

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.databinding.FragmentLandingBinding

class LandingFragment : Fragment() {

    private var _binding: FragmentLandingBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d("LandingFragment", "onCreateView called")
        Toast.makeText(requireContext(), "Landing Fragment Loaded!", Toast.LENGTH_SHORT).show()
        _binding = FragmentLandingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        Log.d("LandingFragment", "onViewCreated called - setting up click listeners")
        
        // Show a Toast immediately to confirm fragment is active
        Toast.makeText(requireContext(), "Setting up buttons...", Toast.LENGTH_SHORT).show()
        
        binding.btnLogin.setOnClickListener {
            Log.d("LandingFragment", "Login button clicked!")
            Toast.makeText(requireContext(), "LOGIN CLICKED - Navigating...", Toast.LENGTH_LONG).show()
            try {
                findNavController().navigate(R.id.action_landingFragment_to_loginFragment)
            } catch (e: Exception) {
                Log.e("LandingFragment", "Navigation error: ${e.message}", e)
                Toast.makeText(requireContext(), "ERROR: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
        
        binding.btnSignup.setOnClickListener {
            Log.d("LandingFragment", "Signup button CLICKED!")
            Toast.makeText(requireContext(), "SIGNUP CLICKED - Navigating...", Toast.LENGTH_LONG).show()
            try {
                findNavController().navigate(R.id.action_landingFragment_to_signupFragment)
            } catch (e: Exception) {
                Log.e("LandingFragment", "Navigation error: ${e.message}", e)
                Toast.makeText(requireContext(), "ERROR: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }

        // Browse Mentors button removed in new design
        /*
        binding.btnBrowseMentors.setOnClickListener {
            Log.d("LandingFragment", "Browse Mentors button CLICKED!")
            Toast.makeText(requireContext(), "BROWSE MENTORS CLICKED - Navigating...", Toast.LENGTH_LONG).show()
            try {
                findNavController().navigate(R.id.action_landingFragment_to_browseMentors)
            } catch (e: Exception) {
                Log.e("LandingFragment", "Navigation error: ${e.message}", e)
                Toast.makeText(requireContext(), "ERROR: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
        */
        
        Log.d("LandingFragment", "All click listeners set up successfully")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
