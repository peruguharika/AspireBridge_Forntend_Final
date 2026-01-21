package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import android.widget.FrameLayout
import android.widget.EditText
import android.app.AlertDialog
import android.text.InputType
import android.view.Gravity
import androidx.fragment.app.Fragment
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import androidx.lifecycle.lifecycleScope
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.databinding.FragmentSessionDetailsBinding

class SessionDetailsFragment : Fragment() {
    private var _binding: FragmentSessionDetailsBinding? = null
    private val binding get() = _binding!!
    private var sessionId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            sessionId = it.getString("sessionId")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSessionDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        try {
            com.simats.ASPIREBRIDGE.data.network.RetrofitInstance.init(requireContext())
        } catch (e: Exception) {
            android.util.Log.e("SessionDetails", "Error initializing Retrofit: ${e.message}")
        }
        
        // Setup Back Button - Use parentFragmentManager instead of findNavController
        binding.btnBack.setOnClickListener {
            try {
                parentFragmentManager.popBackStack()
            } catch (e: Exception) {
                activity?.onBackPressed()
            }
        }

        binding.tvSessionId.text = "Session: ${sessionId ?: "N/A"}"
        
        if (sessionId != null) {
            fetchSessionDetails(sessionId!!)
        } else {
            Toast.makeText(context, "Error: Invalid Session ID", Toast.LENGTH_SHORT).show()
        }
        
        // Join Button Logic - ENABLED for direct join (OTP check-in optional)
        binding.btnJoin.isEnabled = true
        binding.btnJoin.text = "Join Meeting"
        binding.btnJoin.backgroundTintList = android.content.res.ColorStateList.valueOf(
            ContextCompat.getColor(requireContext(), R.color.green_primary)
        )
        binding.btnJoin.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white))
        
        // Hide check-in card since direct join is enabled
        binding.cardCheckIn.visibility = View.GONE
        
        binding.btnJoin.setOnClickListener {
            Toast.makeText(requireContext(), "Join Meeting clicked! Opening video call...", Toast.LENGTH_SHORT).show()
            android.util.Log.d("SessionDetails", "🎯 Join Meeting button clicked")
            try {
                if (sessionId == null) {
                    android.util.Log.e("SessionDetails", "❌ Session ID is null!")
                    Toast.makeText(requireContext(), "Error: Invalid session ID", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                
                android.util.Log.d("SessionDetails", "✅ Session ID: $sessionId")
                
                val user = com.simats.ASPIREBRIDGE.utils.SessionManager(requireContext()).getUser()
                if (user == null) {
                    android.util.Log.e("SessionDetails", "❌ User is null!")
                    Toast.makeText(context, "Error: Please login again", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                
                android.util.Log.d("SessionDetails", "✅ User: ${user.name}, Type: ${user.userType}")
                
                val mentorName = binding.tvMentorName.text?.toString() ?: "Mentor"
                android.util.Log.d("SessionDetails", "✅ Mentor Name: $mentorName")
                
                android.util.Log.d("SessionDetails", "🚀 Creating VideoCallFragment...")
                Toast.makeText(requireContext(), "Loading video call...", Toast.LENGTH_SHORT).show()
                
                val callFragment = VideoCallFragment.newInstance(
                    roomId = sessionId!!,
                    userId = user.getUserId(),
                    userName = user.name ?: "User",
                    bookingId = sessionId!!,
                    mentorName = mentorName
                )
                
                android.util.Log.d("SessionDetails", "📱 Navigating to VideoCallFragment...")
                
                // Fallback to manual transaction if NavController fails
                val containerId = (view?.parent as? View)?.id ?: R.id.contentFrame
                parentFragmentManager.beginTransaction()
                   .replace(containerId, callFragment)
                   .addToBackStack(null)
                   .commit()
                   
                android.util.Log.d("SessionDetails", "✅ Fragment transaction committed successfully")
                Toast.makeText(requireContext(), "Video call opened!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                android.util.Log.e("SessionDetails", "❌ Error joining meeting: ${e.message}", e)
                e.printStackTrace()
                Toast.makeText(context, "Error opening video call: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
        
        // Copy Link
        binding.btnCopyLink.setOnClickListener {
            try {
                val link = binding.tvMeetingLink.text?.toString() ?: ""
                if (link.isNotEmpty()) {
                    val clipboard = requireContext().getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    val clip = android.content.ClipData.newPlainText("Meeting Link", link)
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(context, "Link Copied!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error copying link", Toast.LENGTH_SHORT).show()
            }
        }
        
        // Check-In - Enable join button after check-in with OTP verification
        binding.btnCompleteCheckIn.setOnClickListener {
            val correctOtp = sessionId?.takeLast(6)?.uppercase() ?: "123456"
            
            val builder = android.app.AlertDialog.Builder(requireContext())
            builder.setTitle("Session Verification")
            builder.setMessage("Please enter the 6-digit session code to check-in.")
            
            val input = EditText(requireContext())
            input.hint = "Enter 6-digit code"
            input.gravity = Gravity.CENTER
            input.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
            
            val container = FrameLayout(requireContext())
            val params = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.leftMargin = 60
            params.topMargin = 20
            params.rightMargin = 60
            params.bottomMargin = 20
            input.layoutParams = params
            container.addView(input)
            builder.setView(container)

            builder.setPositiveButton("Verify") { dialog, _ ->
                val enteredOtp = input.text.toString().trim().uppercase()
                if (enteredOtp == correctOtp) {
                    Toast.makeText(requireContext(), "Check-In Verified! You can now join the meeting.", Toast.LENGTH_SHORT).show()
                    binding.cardCheckIn.visibility = View.GONE
                    
                    // Enable join button after check-in
                    binding.btnJoin.isEnabled = true
                    binding.btnJoin.text = "Join Meeting"
                    binding.btnJoin.backgroundTintList = android.content.res.ColorStateList.valueOf(
                        ContextCompat.getColor(input.context, R.color.green_primary)
                    )
                } else {
                    Toast.makeText(requireContext(), "Invalid Verification Code!", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
            builder.show()
        }
    }
    
    private fun fetchSessionDetails(id: String) {
        lifecycleScope.launchWhenStarted {
            try {
                val response = com.simats.ASPIREBRIDGE.data.network.RetrofitInstance.api.getBookingDetails(id)
                if (response.isSuccessful && response.body()?.success == true) {
                    val booking = response.body()?.booking
                    if (booking != null) {
                        updateUI(booking)
                    } else {
                         Toast.makeText(context, "No booking details found", Toast.LENGTH_SHORT).show()
                    }
                } else {
                     Toast.makeText(context, "Failed to load session details", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun updateUI(booking: com.simats.ASPIREBRIDGE.data.model.Booking) {
        try {
            binding.tvMentorName.text = booking.mentorName ?: "Mentor"
            binding.tvSessionId.text = "ID: ${booking._id.takeLast(6).uppercase()}"
            
            // Date & Time with null safety
            val dateStr = try {
                booking.date?.split("T")?.get(0) ?: booking.date ?: "Date TBD"
            } catch (e: Exception) {
                booking.date ?: "Date TBD"
            }
            binding.tvDate.text = dateStr
            
            val timeText = booking.time ?: "Time TBD"
            val durationText = if (booking.duration > 0) "${booking.duration} mins" else "Duration TBD"
            binding.tvTime.text = "$timeText ($durationText)"
            
            // Meeting Link (Simulated if null)
            val link = booking.meetingLink ?: "https://meet.google.com/${booking._id.takeLast(10)}"
            binding.tvMeetingLink.text = link
            
            // Start Countdown (Simplified)
            // In a real app, parse date/time to millis and run a CountDownTimer
            // For now, static hardcoded for demo or derived if possible
        } catch (e: Exception) {
            android.util.Log.e("SessionDetails", "Error updating UI: ${e.message}", e)
            Toast.makeText(context, "Error displaying session details", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(sessionId: String) = SessionDetailsFragment().apply {
            arguments = Bundle().apply {
                putString("sessionId", sessionId)
            }
        }
    }
}
