package com.simats.ASPIREBRIDGE.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.simats.ASPIREBRIDGE.R
import com.google.android.material.button.MaterialButton

class OnboardingFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_onboarding, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnNext = view.findViewById<MaterialButton>(R.id.btnNext)
        val tvSkip = view.findViewById<TextView>(R.id.tvSkip)

        // Navigate to Landing Page on Next
        btnNext.setOnClickListener {
            findNavController().navigate(R.id.action_onboardingFragment_to_landingFragment)
        }

        // Skip also goes to Landing Page
        tvSkip.setOnClickListener {
            findNavController().navigate(R.id.action_onboardingFragment_to_landingFragment)
        }
    }
}
