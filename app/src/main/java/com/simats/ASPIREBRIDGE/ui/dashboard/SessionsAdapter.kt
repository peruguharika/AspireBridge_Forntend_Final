package com.simats.ASPIREBRIDGE.ui.dashboard

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.model.Booking
import com.simats.ASPIREBRIDGE.databinding.ItemBookingBinding // Reuse or create new

class SessionsAdapter(
    private var sessions: List<Booking>,
    private val onSessionClick: (Booking) -> Unit,
    private val onJoinClick: (Booking) -> Unit
) : RecyclerView.Adapter<SessionsAdapter.SessionViewHolder>() {

    inner class SessionViewHolder(val binding: ItemBookingBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionViewHolder {
        val binding = ItemBookingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SessionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SessionViewHolder, position: Int) {
        val session = sessions[position]
        with(holder.binding) {
            try {
                // Display mentor/student name based on user type
                val displayName = if (!session.mentorName.isNullOrEmpty()) {
                    session.mentorName
                } else if (!session.studentName.isNullOrEmpty()) {
                    session.studentName
                } else if (!session.aspirantName.isNullOrEmpty()) {
                    session.aspirantName
                } else {
                    "Session #${session._id.takeLast(4).uppercase()}"
                }
                
                tvName.text = displayName
                tvSubject.text = "Mentorship Session"
                
                // Smart Date Formatting with null safety
                val dateText = try {
                    if (session.date.isNullOrEmpty()) {
                        "Date TBD"
                    } else {
                        val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                        val dateObj = try {
                            inputFormat.parse(session.date)
                        } catch (e: Exception) {
                            val isoFormat = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault())
                            isoFormat.timeZone = java.util.TimeZone.getTimeZone("UTC")
                            isoFormat.parse(session.date)
                        }

                        if (dateObj != null) {
                            val now = java.util.Calendar.getInstance()
                            val sessionDate = java.util.Calendar.getInstance().apply { time = dateObj }
                            
                            val nowDay = now.get(java.util.Calendar.DAY_OF_YEAR)
                            val nowYear = now.get(java.util.Calendar.YEAR)
                            val sessDay = sessionDate.get(java.util.Calendar.DAY_OF_YEAR)
                            val sessYear = sessionDate.get(java.util.Calendar.YEAR)

                            when {
                                nowYear == sessYear && nowDay == sessDay -> "Today"
                                nowYear == sessYear && sessDay == nowDay + 1 -> "Tomorrow"
                                else -> {
                                    val outFormat = java.text.SimpleDateFormat("EEE, dd MMM", java.util.Locale.getDefault())
                                    outFormat.format(dateObj)
                                }
                            }
                        } else {
                            session.date
                        }
                    }
                } catch (e: Exception) {
                    session.date ?: "Date TBD"
                }
                
                val timeText = session.time ?: "Time TBD"
                tvDate.text = "$dateText • $timeText"
                
                // Status Styling with null safety
                val statusLower = session.status?.lowercase() ?: "pending"
                when (statusLower) {
                    "completed" -> {
                        tvStatus.text = "Completed"
                        tvStatus.setTextColor(Color.parseColor("#16A34A"))
                        tvStatus.setBackgroundResource(R.drawable.bg_green_light)
                        btnAction.isEnabled = false
                        btnAction.text = "Completed"
                        btnAction.visibility = android.view.View.VISIBLE
                    }
                    "cancelled" -> {
                        tvStatus.text = "Cancelled"
                        tvStatus.setTextColor(Color.RED)
                        tvStatus.setBackgroundResource(R.drawable.bg_red_light)
                        btnAction.visibility = android.view.View.GONE
                    }
                    "confirmed", "pending" -> {
                        tvStatus.text = "Confirmed"
                        tvStatus.setTextColor(Color.parseColor("#10B981"))
                        tvStatus.setBackgroundResource(R.drawable.bg_green_light)
                        btnAction.isEnabled = true
                        btnAction.text = "Join Meeting"
                        btnAction.visibility = android.view.View.VISIBLE
                        
                        // Display meeting code if available
                        if (!session.meetingCode.isNullOrEmpty()) {
                            tvSubject.text = "Mentorship Session (Code: ${session.meetingCode})"
                        }

                        btnAction.setOnClickListener { 
                            try {
                                if (session.meetingCode.isNullOrEmpty()) {
                                    // Direct join for sessions without code
                                    onJoinClick(session)
                                } else {
                                    // Show OTP Dialog
                                    val context = root.context
                                    val builder = androidx.appcompat.app.AlertDialog.Builder(context)
                                    builder.setTitle("Enter Session Code")
                                    builder.setMessage("Please enter the 6-digit session code to join.")
                                    
                                    val input = android.widget.EditText(context)
                                    input.hint = "e.g. 123456"
                                    input.inputType = android.text.InputType.TYPE_CLASS_NUMBER
                                    
                                    val container = android.widget.FrameLayout(context)
                                    val params = android.widget.FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT, 
                                        ViewGroup.LayoutParams.WRAP_CONTENT
                                    )
                                    params.setMargins(50, 20, 50, 20)
                                    input.layoutParams = params
                                    container.addView(input)
                                    builder.setView(container)

                                    builder.setPositiveButton("Join") { dialog, _ ->
                                        val enteredCode = input.text.toString().trim()
                                        if (enteredCode == session.meetingCode) {
                                            onJoinClick(session)
                                        } else {
                                            android.widget.Toast.makeText(context, "Invalid Code. Please try again.", android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
                                    builder.show()
                                }
                            } catch (e: Exception) {
                                android.widget.Toast.makeText(root.context, "Error: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    else -> {
                        tvStatus.text = "Pending"
                        tvStatus.setTextColor(Color.parseColor("#F59E0B"))
                        tvStatus.setBackgroundResource(R.drawable.bg_yellow_light)
                        btnAction.visibility = android.view.View.GONE
                    }
                }

                root.setOnClickListener { 
                    try {
                        onSessionClick(session)
                    } catch (e: Exception) {
                        android.widget.Toast.makeText(root.context, "Error opening session details", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                // Fallback display if any error occurs
                tvName.text = "Session"
                tvSubject.text = "Error loading session"
                tvDate.text = ""
                tvStatus.text = "Error"
                btnAction.visibility = android.view.View.GONE
                android.util.Log.e("SessionsAdapter", "Error binding session: ${e.message}", e)
            }
        }
    }

    override fun getItemCount() = sessions.size

    fun updateList(newList: List<Booking>) {
        sessions = newList
        notifyDataSetChanged()
    }
}
