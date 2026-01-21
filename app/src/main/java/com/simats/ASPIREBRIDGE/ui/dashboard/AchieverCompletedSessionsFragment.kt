package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.model.Booking
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentAchieverCompletedSessionsBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch

class AchieverCompletedSessionsFragment : Fragment() {

    private var _binding: FragmentAchieverCompletedSessionsBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAchieverCompletedSessionsBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvCompletedSessions.layoutManager = LinearLayoutManager(context)
        loadCompletedSessions()
    }

    private fun loadCompletedSessions() {
        val userId = sessionManager.getUser()?.getUserId() ?: return
        
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE

        lifecycleScope.launch {
            try {
                // Fetch ALL bookings and filter for completed
                val response = RetrofitInstance.api.getUserBookings(userId, "achiever")
                binding.progressBar.visibility = View.GONE
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val allSessions = response.body()?.bookings ?: emptyList()
                    // Filter for 'completed' bookings
                    val completed = allSessions.filter { it.status == "completed" }
                    
                    if (completed.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.rvCompletedSessions.adapter = null
                    } else {
                        binding.rvCompletedSessions.adapter = CompletedSessionAdapter(completed)
                    }
                } else {
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.tvEmpty.text = "Failed to load history"
                }
            } catch (e: Exception) {
                binding.progressBar.visibility = View.GONE
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Error: ${e.message}"
            }
        }
    }

    inner class CompletedSessionAdapter(private val sessions: List<Booking>) : 
        RecyclerView.Adapter<CompletedSessionAdapter.ViewHolder>() {
        
        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvStatus: android.widget.TextView = view.findViewById(R.id.tvStatus)
            val tvDate: android.widget.TextView = view.findViewById(R.id.tvDate)
            val tvName: android.widget.TextView = view.findViewById(R.id.tvStudentName)
            val tvId: android.widget.TextView = view.findViewById(R.id.tvBookingId)
            val tvAmount: android.widget.TextView = view.findViewById(R.id.tvAmount)
            // Buttons to hide
            val btnApprove: View = view.findViewById(R.id.btnApprove)
            val btnReject: View = view.findViewById(R.id.btnReject)
            val btnJoin: View = view.findViewById(R.id.btnJoin)
        }
        
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_achiever_booking, parent, false)
            return ViewHolder(view)
        }
        
        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val session = sessions[position]
            // Use aspirantName or studentName (for achiever view, usually shows student name)
            holder.tvName.text = session.studentName ?: session.aspirantName ?: "Student"
            holder.tvId.text = "ID: ${session._id.takeLast(6).uppercase()}"
            holder.tvDate.text = "${session.date} | ${session.time}"
            holder.tvAmount.text = "₹${session.amount}"
            
            holder.tvStatus.text = "Completed"
            holder.tvStatus.setBackgroundResource(R.drawable.status_success_bg)

            // Ensure buttons are hidden
            holder.btnApprove.visibility = View.GONE
            holder.btnReject.visibility = View.GONE
            holder.btnJoin.visibility = View.GONE
        }
        
        override fun getItemCount() = sessions.size
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
