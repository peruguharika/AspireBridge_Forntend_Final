package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.model.Booking
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentSessionsBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import kotlinx.coroutines.launch

class AspirantBookingsFragment : Fragment() {
    private var _binding: FragmentSessionsBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSessionsBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvSessions.layoutManager = LinearLayoutManager(context)
        
        binding.btnFindMentors.setOnClickListener {
             parentFragmentManager.beginTransaction()
                .replace(R.id.contentFrame, BrowseMentorsFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.swipeRefresh.setOnRefreshListener {
            fetchBookings()
        }

        fetchBookings()
    }

    private fun fetchBookings() {
        val userId = sessionManager.getUser()?.getUserId() ?: return
        if (!binding.swipeRefresh.isRefreshing) {
            binding.progressBar.visibility = View.VISIBLE
        }
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getUserBookings(userId, "aspirant")
                if (response.isSuccessful && response.body()?.success == true) {
                    var bookings = response.body()?.bookings ?: emptyList()
                    
                    // Filter based on arguments
                    val filterType = arguments?.getString("filter")
                    if (!filterType.isNullOrEmpty()) {
                        bookings = when (filterType) {
                            "upcoming" -> bookings.filter { it.status == "confirmed" }
                            "completed" -> bookings.filter { it.status == "completed" }
                            else -> bookings
                        }
                    }
                    
                    if (bookings.isEmpty()) {
                        binding.layoutEmpty.visibility = View.VISIBLE
                        // Show specific empty message
                        if (filterType == "upcoming") {
                            // Find specific TextView inside layoutEmpty if possible, or Toast
                            // For now just generic empty is fine
                        }
                    } else {
                        binding.layoutEmpty.visibility = View.GONE
                        setupRecyclerView(bookings)
                    }
                }
            } catch (e: Exception) {
                binding.layoutEmpty.visibility = View.VISIBLE
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.swipeRefresh.isRefreshing = false
            }
        }
    }

    private fun setupRecyclerView(bookings: List<Booking>) {
        binding.rvSessions.adapter = object : RecyclerView.Adapter<BookingViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
                BookingViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_aspirant_booking, parent, false))

            override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
                val booking = bookings[position]
                holder.tvName.text = booking.mentorName
                val formattedDateTime = formatDateTime(booking.date, booking.time, booking.duration)
                holder.tvTime.text = formattedDateTime
                holder.tvAmount.text = "₹${booking.amount}"
                holder.tvStatus.text = booking.status.replaceFirstChar { it.uppercase() }

                // Status colors and time validation
                when (booking.status) {
                    "confirmed" -> {
                        holder.tvStatus.setBackgroundResource(R.drawable.status_success_bg)
                        holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.green_primary))
                        
                        // Check if meeting time is now AND if host has started the session
                        val canJoinByTime = canJoinMeeting(booking.date, booking.time)
                        val sessionActive = booking.sessionStatus == "active"
                        
                        if (canJoinByTime && sessionActive) {
                            // Both time is right AND host has started
                            holder.btnJoin.visibility = View.VISIBLE
                            holder.btnJoin.isEnabled = true
                            holder.btnJoin.alpha = 1.0f
                            (holder.btnJoin as? com.google.android.material.button.MaterialButton)?.text = "Join Meeting"
                        } else if (canJoinByTime && !sessionActive) {
                            // Time is right but host hasn't started
                            holder.btnJoin.visibility = View.VISIBLE
                            holder.btnJoin.isEnabled = false
                            holder.btnJoin.alpha = 0.5f
                            (holder.btnJoin as? com.google.android.material.button.MaterialButton)?.text = "Waiting for host..."
                        } else {
                            // Time not right yet
                            holder.btnJoin.visibility = View.VISIBLE
                            holder.btnJoin.isEnabled = false
                            holder.btnJoin.alpha = 0.5f
                            (holder.btnJoin as? com.google.android.material.button.MaterialButton)?.text = "Join Meeting"
                        }
                    }
                    "pending" -> {
                        holder.tvStatus.setBackgroundResource(R.drawable.status_pending_bg)
                        holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.orange_primary))
                    }
                    "rejected" -> {
                        holder.tvStatus.setBackgroundResource(R.drawable.status_error_bg)
                        holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.red_primary))
                        holder.layoutRejection.visibility = View.VISIBLE
                        holder.tvRejection.text = "Reason: ${booking.rejectionReason ?: "N/A"}"
                        if (booking.refundStatus != null) {
                            holder.tvRefund.visibility = View.VISIBLE
                            holder.tvRefund.text = "Refund: ${booking.refundStatus}"
                        }
                    }
                }

                holder.itemView.setOnClickListener {
                    try {
                        val bundle = Bundle().apply {
                            putString("sessionId", booking._id)
                        }
                        // Try Navigation Component first
                        androidx.navigation.Navigation.findNavController(holder.itemView).navigate(R.id.action_global_sessionDetailsFragment, bundle)
                    } catch (e: Exception) {
                        // Fallback to manual transaction if NavController fails
                        val detailsFragment = SessionDetailsFragment.newInstance(booking._id)
                        val containerId = (view?.parent as? View)?.id ?: R.id.contentFrame
                        parentFragmentManager.beginTransaction()
                            .replace(containerId, detailsFragment)
                            .addToBackStack(null)
                            .commit()
                    }
                }
                
                holder.btnJoin.setOnClickListener {
                    if (!canJoinMeeting(booking.date, booking.time)) {
                        Toast.makeText(holder.itemView.context, "Meeting not started yet. Please wait until scheduled time.", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    
                    // Check if host has started the session
                    if (booking.sessionStatus != "active") {
                        Toast.makeText(holder.itemView.context, "Waiting for host to start the session...", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    
                    val callFragment = VideoCallFragment.newInstance(
                        roomId = booking._id,
                        userId = sessionManager.getUser()?.getUserId() ?: "",
                        userName = sessionManager.getUser()?.name ?: "",
                        bookingId = booking._id,
                        mentorName = booking.mentorName
                    )
                    val containerId = (view?.parent as? View)?.id ?: R.id.contentFrame
                    parentFragmentManager.beginTransaction()
                        .replace(containerId, callFragment)
                        .addToBackStack(null)
                        .commit()
                }
            }
            override fun getItemCount() = bookings.size
        }
    }
    
    private fun canJoinMeeting(dateStr: String, time: String): Boolean {
        try {
            // Normalize date string (remove time part if present)
            val cleanDate = if (dateStr.contains("T")) dateStr.split("T")[0] else dateStr
            val dateTimeStr = "$cleanDate $time"
            
            val format = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
            val meetingTime = format.parse(dateTimeStr) ?: return false
            
            val currentTime = java.util.Calendar.getInstance().time
            
            // For testing/debugging: Log times
            android.util.Log.d("AspirantBookings", "Meeting: $dateTimeStr, Now: $currentTime")
            
            val timeDiff = meetingTime.time - currentTime.time
            val minutesDiff = timeDiff / (1000 * 60)
            
            // Allow joining 10 minutes before or anytime after
            return minutesDiff <= 10
        } catch (e: Exception) {
            android.util.Log.e("AspirantBookings", "Time parse error: ${e.message} for date: $dateStr")
            return true // Fallback to allow joining if parsing fails
        }
    }

    class BookingViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val tvName: TextView = v.findViewById(R.id.tvMentorName)
        val tvTime: TextView = v.findViewById(R.id.tvBookingTime)
        val tvAmount: TextView = v.findViewById(R.id.tvAmount)
        val tvStatus: TextView = v.findViewById(R.id.tvStatus)
        val tvRefund: TextView = v.findViewById(R.id.tvRefundStatus)
        val layoutRejection: View = v.findViewById(R.id.layoutRejection)
        val tvRejection: TextView = v.findViewById(R.id.tvRejectionReason)
        val btnJoin: View = v.findViewById(R.id.btnJoin)
    }

    private fun formatDateTime(dateStr: String, timeStr: String, duration: Int = 60): String {
        try {
            // Handle date
            val dateInputFormat = if (dateStr.contains("T")) {
                java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault())
            } else {
                java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            }
            val dateObj = dateInputFormat.parse(dateStr)
            val dateOutputFormat = java.text.SimpleDateFormat("EEE, dd MMM", java.util.Locale.getDefault())
            val formattedDate = if (dateObj != null) dateOutputFormat.format(dateObj) else dateStr

            // Handle Time & Duration
            val timeFormat = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
            val startTimeObj = timeFormat.parse(timeStr)
            
            val formattedTimeRange = if (startTimeObj != null) {
                val calendar = java.util.Calendar.getInstance()
                calendar.time = startTimeObj
                calendar.add(java.util.Calendar.MINUTE, duration)
                val endTimeStr = timeFormat.format(calendar.time)
                "$timeStr - $endTimeStr"
            } else {
                timeStr
            }

            return "$formattedDate $formattedTimeRange"
        } catch (e: Exception) {
            return "$dateStr $timeStr"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
