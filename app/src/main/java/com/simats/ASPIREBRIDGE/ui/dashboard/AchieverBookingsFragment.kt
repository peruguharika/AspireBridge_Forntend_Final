package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.model.Booking
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentAchieverBookingsBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch

class AchieverBookingsFragment : Fragment() {

    private var _binding: FragmentAchieverBookingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAchieverBookingsBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    private var currentFilter = "requests" // "requests" or "upcoming"
    private var allBookings = listOf<Booking>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvBookings.layoutManager = LinearLayoutManager(context)
        
        // Setup Filter Tabs
        binding.toggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    R.id.btnTabRequests -> {
                        currentFilter = "requests"
                        filterAndShowBookings()
                    }
                    R.id.btnTabUpcoming -> {
                        currentFilter = "upcoming"
                        filterAndShowBookings()
                    }
                }
            }
        }
        
        loadBookings()
    }

    private fun loadBookings() {
        val userId = sessionManager.getUser()?.getUserId() ?: return
        
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getUserBookings(userId, "achiever")
                binding.progressBar.visibility = View.GONE
                
                if (response.isSuccessful) {
                    allBookings = response.body()?.bookings ?: emptyList()
                    filterAndShowBookings()
                } else {
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.tvEmpty.text = "Failed to load bookings"
                }
            } catch (e: Exception) {
                binding.progressBar.visibility = View.GONE
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Error: ${e.message}"
            }
        }
    }

    private fun filterAndShowBookings() {
        val filteredList = if (currentFilter == "requests") {
            // Show only pending requests
            allBookings.filter { it.status.lowercase() == "pending" }
                .sortedByDescending { it.date }
        } else {
            // Show confirmed and completed
            allBookings.filter { it.status.lowercase() == "confirmed" || it.status.lowercase() == "completed" }
                .sortedByDescending { it.date + it.time }
        }

        if (filteredList.isEmpty()) {
            binding.tvEmpty.visibility = View.VISIBLE
            binding.tvEmpty.text = if (currentFilter == "requests") "No pending requests" else "No upcoming sessions"
            binding.rvBookings.adapter = null
        } else {
            binding.tvEmpty.visibility = View.GONE
            binding.rvBookings.adapter = BookingAdapter(filteredList)
        }
    }

    private fun updateBookingStatus(bookingId: String, status: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.updateBookingStatus(bookingId, mapOf("status" to status))
                if (response.isSuccessful) {
                    Toast.makeText(context, "Booking $status", Toast.LENGTH_SHORT).show()
                    loadBookings() // Refresh list
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error updating status", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startSession(booking: Booking) {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.startSession(booking._id)
                if (response.isSuccessful) {
                    Toast.makeText(context, "Session Activated!", Toast.LENGTH_SHORT).show()
                    joinMeeting(booking)
                } else {
                    Toast.makeText(context, "Failed to start session", Toast.LENGTH_SHORT).show()
                    // Fallback: still try to join
                    joinMeeting(booking)
                }
            } catch (e: Exception) {
                android.util.Log.e("AchieverBookings", "Error starting session", e)
                joinMeeting(booking)
            }
        }
    }

    private fun joinMeeting(booking: Booking) {
        val callFragment = VideoCallFragment.newInstance(
            roomId = booking._id,
            userId = sessionManager.getUser()?.getUserId() ?: "",
            userName = sessionManager.getUser()?.name ?: "",
            bookingId = booking._id,
            mentorName = sessionManager.getUser()?.name ?: "Mentor"
        )
        val containerId = (view?.parent as? View)?.id ?: R.id.contentFrame
        parentFragmentManager.beginTransaction()
            .replace(containerId, callFragment)
            .addToBackStack(null)
            .commit()
    }

    inner class BookingAdapter(private val bookings: List<Booking>) : 
        RecyclerView.Adapter<BookingAdapter.ViewHolder>() {
        
        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvStatus: android.widget.TextView = view.findViewById(R.id.tvStatus)
            val tvDate: android.widget.TextView = view.findViewById(R.id.tvDate)
            val tvStudentName: android.widget.TextView = view.findViewById(R.id.tvStudentName)
            val tvBookingId: android.widget.TextView = view.findViewById(R.id.tvBookingId)
            val tvAmount: android.widget.TextView = view.findViewById(R.id.tvAmount)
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
            val booking = bookings[position]
            // Use aspirantName if available, otherwise fallback to studentName
            holder.tvStudentName.text = booking.aspirantName ?: booking.studentName
            holder.tvBookingId.text = "ID: ${booking._id.takeLast(6).uppercase()}"
            holder.tvDate.text = "${booking.date} | ${booking.time}"
            holder.tvAmount.text = "₹${booking.amount}"
            holder.tvStatus.text = booking.status.replaceFirstChar { it.uppercase() }

            // Reset visibilities
            holder.btnApprove.visibility = View.GONE
            holder.btnReject.visibility = View.GONE
            holder.btnJoin.visibility = View.GONE

            when (booking.status.lowercase()) {
                "pending" -> {
                    holder.tvStatus.setBackgroundResource(R.drawable.status_pending_bg)
                    holder.btnApprove.visibility = View.VISIBLE
                    holder.btnReject.visibility = View.VISIBLE
                }
                "confirmed" -> {
                    holder.tvStatus.setBackgroundResource(R.drawable.status_success_bg)
                    holder.btnJoin.visibility = View.VISIBLE
                    
                    if (booking.sessionStatus != "active") {
                        // Mark as Green for "Start"
                        (holder.btnJoin as? com.google.android.material.button.MaterialButton)?.apply {
                            text = "Start Session"
                            backgroundTintList = android.content.res.ColorStateList.valueOf(
                                ContextCompat.getColor(context, R.color.green_primary)
                            )
                        }
                        holder.btnJoin.setOnClickListener { startSession(booking) }
                    } else {
                        // Mark as Blue for "Join"
                        (holder.btnJoin as? com.google.android.material.button.MaterialButton)?.apply {
                            text = "Join Call"
                            backgroundTintList = android.content.res.ColorStateList.valueOf(
                                ContextCompat.getColor(context, R.color.blue_primary)
                            )
                        }
                        holder.btnJoin.setOnClickListener { joinMeeting(booking) }
                    }
                }
                "rejected" -> {
                    holder.tvStatus.setBackgroundResource(R.drawable.status_error_bg)
                }
                "completed" -> {
                    holder.tvStatus.setBackgroundResource(R.drawable.status_success_bg)
                }
            }

            holder.btnApprove.setOnClickListener { updateBookingStatus(booking._id, "confirmed") }
            holder.btnReject.setOnClickListener { updateBookingStatus(booking._id, "rejected") }
        }
        
        override fun getItemCount() = bookings.size
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
