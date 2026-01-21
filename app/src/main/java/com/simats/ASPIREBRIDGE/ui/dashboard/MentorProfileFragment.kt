package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentMentorProfileBinding
import kotlinx.coroutines.launch

class MentorProfileFragment : Fragment() {

    private var _binding: FragmentMentorProfileBinding? = null
    private val binding get() = _binding!!
    private var mentorId: String? = null
    private var mentorName: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            mentorId = it.getString("mentorId")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMentorProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Setup Toolbar
        binding.toolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        if (mentorId != null) {
            fetchMentorDetails(mentorId!!)
        } else {
            Toast.makeText(context, "Error: Mentor ID missing", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnBook.setOnClickListener {
             if (mentorId != null) {
                 val bottomSheet = BookingBottomSheetFragment.newInstance(mentorId!!, mentorName ?: "Mentor")
                 bottomSheet.show(parentFragmentManager, "BookingBottomSheet")
             }
        }
    }

    private fun fetchMentorDetails(id: String) {
        lifecycleScope.launch {
            try {
                // Using auth/user-details endpoint or users/{id} depending on API structure
                // Assuming getUserDetails which returns AuthResponse containing User
                val response = RetrofitInstance.api.getUserDetails(id)
                if (response.isSuccessful && response.body()?.success == true) {
                    val mentor = response.body()?.user
                     if (mentor != null) {
                          mentorName = mentor.name
                          with(binding) {
                              tvName.text = mentor.name
                              tvAvatar.text = mentor.name.firstOrNull()?.toString()?.uppercase() ?: "M"
                              
                              val examInfo = mutableListOf<String>()
                              if (!mentor.examCleared.isNullOrEmpty()) examInfo.add(mentor.examCleared)
                              if (!mentor.rank.isNullOrEmpty()) examInfo.add("Rank ${mentor.rank}")
                              if (!mentor.year.isNullOrEmpty()) examInfo.add(mentor.year)
                              tvExamInfo.text = examInfo.joinToString(" • ")
                              
                              tvBio.text = mentor.bio ?: "No bio available."
                              
                              // Stats
                              tvSessionsCount.text = (mentor.sessionsCompleted ?: 0).toString()
                              tvStudentsCount.text = (mentor.studentsHelped ?: 0).toString()
                              tvExp.text = "${mentor.experience ?: "1"}+"
                              
                              // Rating if available
                              tvRating.text = String.format("%.1f", mentor.rating ?: 4.8)
                              
                              tvRate.text = "₹${mentor.hourlyRate ?: 500} / session"
                          }
                     }
                } else {
                    Toast.makeText(context, "Failed to load profile", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    
    companion object {
        fun newInstance(mentorId: String) = MentorProfileFragment().apply {
            arguments = Bundle().apply {
                putString("mentorId", mentorId)
            }
        }
    }
}
