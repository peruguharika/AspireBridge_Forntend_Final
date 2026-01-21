package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.databinding.FragmentExploreBinding
import com.simats.ASPIREBRIDGE.ui.common.StaticInfoFragment

class ExploreFragment : Fragment() {

    private var _binding: FragmentExploreBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExploreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
    }

    private fun setupClickListeners() {
        // cardSessions removed
        
        binding.cardJobs.setOnClickListener {
            navigateToFragment(JobsFragment())
        }

        binding.cardResources.setOnClickListener {
            navigateToFragment(ResourcesFragment())
        }

        binding.cardMasterClass.setOnClickListener {
            navigateToFragment(MasterClassFragment())
        }


        binding.cardCommunity.setOnClickListener {
            navigateToFragment(CommunityFragment())
        }

        // cardStories removed

        binding.cardReports.setOnClickListener {
            navigateToFragment(ReportsFragment())
        }

        binding.cardHelp.setOnClickListener {
            navigateToFragment(StaticInfoFragment.newInstance("help"))
        }
    }

    private fun navigateToFragment(fragment: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.contentFrame, fragment)
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
