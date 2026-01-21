package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentSessionsBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch

class SessionsFragment : Fragment() {

    private var _binding: FragmentSessionsBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private lateinit var sessionsAdapter: SessionsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSessionsBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        fetchSessions()
    }

    private fun setupRecyclerView() {
        sessionsAdapter = SessionsAdapter(emptyList(), 
            onSessionClick = { session ->
                 parentFragmentManager.beginTransaction()
                    .replace(R.id.contentFrame, SessionDetailsFragment.newInstance(session._id))
                    .addToBackStack(null)
                    .commit()
            },
            onJoinClick = { session ->
                 // Navigate to Video Call
                 val callFragment = VideoCallFragment.newInstance(
                     roomId = session._id,
                     userId = sessionManager.getUser()?.getUserId() ?: "",
                     userName = sessionManager.getUser()?.name ?: "",
                     bookingId = session._id,
                     mentorName = if (sessionManager.getUser()?.userType == "achiever") session.studentName else session.mentorName
                 )
                 parentFragmentManager.beginTransaction()
                    .replace(R.id.contentFrame, callFragment)
                    .addToBackStack(null)
                    .commit()
            }
        )
        binding.rvSessions.layoutManager = LinearLayoutManager(context)
        binding.rvSessions.adapter = sessionsAdapter
    }

    private fun fetchSessions() {
        val user = sessionManager.getUser() ?: return
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                // Using getUserBookings api but filtering/displaying as 'Sessions'
                val userType = user.userType ?: "aspirant"
                val response = RetrofitInstance.api.getUserBookings(user.getUserId(), userType)
                if (response.isSuccessful && response.body()?.success == true) {
                    val bookings = response.body()?.bookings ?: emptyList()
                    if (bookings.isEmpty()) {
                        binding.layoutEmpty.visibility = View.VISIBLE
                    } else {
                         binding.layoutEmpty.visibility = View.GONE
                         sessionsAdapter.updateList(bookings)
                    }
                } else {
                     binding.layoutEmpty.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                 binding.layoutEmpty.visibility = View.VISIBLE
            } finally {
                 binding.progressBar.visibility = View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
