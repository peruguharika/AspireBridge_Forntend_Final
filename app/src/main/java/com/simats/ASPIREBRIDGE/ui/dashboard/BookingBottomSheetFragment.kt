package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import androidx.navigation.fragment.findNavController
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.model.Slot
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentBookingBottomSheetBinding
import kotlinx.coroutines.launch

class BookingBottomSheetFragment : BottomSheetDialogFragment() {
    
    private var _binding: FragmentBookingBottomSheetBinding? = null
    private val binding get() = _binding!!
    private lateinit var slotsAdapter: SlotsAdapter
    
    private var mentorId: String? = null
    private var mentorName: String? = null
    private var selectedDay: String = ""
    private var selectedSlot: Slot? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mentorId = arguments?.getString("mentorId")
        mentorName = arguments?.getString("mentorName")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookingBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        
        if (mentorId != null) {
            fetchAvailability()
        }
        
        binding.btnConfirmBooking.setOnClickListener {
            if (selectedSlot != null && mentorId != null) {
                // Calculate correct date logic
                val finalDate = if (!selectedSlot!!.date.isNullOrEmpty()) {
                    // It's a specific date slot, use the stored date directly (cleaned)
                    if (selectedSlot!!.date!!.contains("T")) {
                         selectedSlot!!.date!!.split("T")[0]
                    } else {
                         selectedSlot!!.date!!
                    }
                } else {
                    // It's a weekly slot (e.g. "Monday"), find the next occurrence date
                    getNextDateForDay(selectedSlot!!.day, selectedSlot!!.startTime)
                }

                // Use Navigation Component
                val bundle = Bundle().apply {
                    putString("mentorId", mentorId!!)
                    putString("mentorName", mentorName ?: "Mentor")
                    putInt("amount", 500)
                    putString("date", finalDate)
                    putString("startTime", selectedSlot!!.startTime)
                }
                
                findNavController().navigate(R.id.paymentFragment, bundle)
                    
                dismiss() 
            }
        }
    }

    private fun getNextDateForDay(dayName: String, startTime: String): String {
        try {
            val calendar = java.util.Calendar.getInstance()
            val targetDay = when (dayName.lowercase(java.util.Locale.getDefault())) {
                "sunday", "sun" -> java.util.Calendar.SUNDAY
                "monday", "mon" -> java.util.Calendar.MONDAY
                "tuesday", "tue" -> java.util.Calendar.TUESDAY
                "wednesday", "wed" -> java.util.Calendar.WEDNESDAY
                "thursday", "thu" -> java.util.Calendar.THURSDAY
                "friday", "fri" -> java.util.Calendar.FRIDAY
                "saturday", "sat" -> java.util.Calendar.SATURDAY
                else -> return java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
            }
            
            val currentDay = calendar.get(java.util.Calendar.DAY_OF_WEEK)
            
            // If today is the target day, check if time has passed
            if (currentDay == targetDay) {
                val timeFormat = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                val slotTime = timeFormat.parse(startTime)
                val nowTimeStr = timeFormat.format(calendar.time)
                val nowTime = timeFormat.parse(nowTimeStr)
                
                // If slot time is earlier than now, move to next week
                if (slotTime != null && nowTime != null && slotTime.before(nowTime)) {
                   calendar.add(java.util.Calendar.DAY_OF_YEAR, 7)
                }
                // Else: keeping today is fine
            } else {
                // Find next occurrence
                while (calendar.get(java.util.Calendar.DAY_OF_WEEK) != targetDay) {
                    calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
                }
            }
            
            return java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(calendar.time)
        } catch (e: Exception) {
            return java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        }
    }

    private fun setupRecyclerView() {
        slotsAdapter = SlotsAdapter(emptyList()) { slot ->
             selectedSlot = slot
             binding.btnConfirmBooking.isEnabled = true
        }
        binding.rvSlots.layoutManager = GridLayoutManager(context, 3)
        binding.rvSlots.adapter = slotsAdapter
    }

    private fun fetchAvailability() {
        lifecycleScope.launch {
            try {
                binding.progressBar.visibility = View.VISIBLE
                binding.tvNoSlots.visibility = View.GONE
                
                RetrofitInstance.init(requireContext())
                val response = RetrofitInstance.api.getAvailability(mentorId!!)
                
                binding.progressBar.visibility = View.GONE
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val availability = response.body()?.availability
                    if (availability != null) {
                        val allSlots = mutableListOf<Slot>()
                        
                        // Add specific slots (with dates) - these are the calendar date slots
                        // Add specific slots (with dates) - Filter out PAST slots
                        val now = java.util.Date()
                        // Robust parser for checking past/future
                        val checkFormat = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())

                        // Add specific slots (with dates)
                        availability.specificSlots?.filter { !it.isBooked }?.forEach { ss ->
                            var isFuture = true
                            try {
                                if (ss.date != null) {
                                    // Handle potential ISO format by taking first 10 chars (yyyy-MM-dd)
                                    val cleanDate = if (ss.date.length >= 10) ss.date.substring(0, 10) else ss.date
                                    val slotDateTimeStr = "$cleanDate ${ss.startTime}"
                                    val slotDateTime = checkFormat.parse(slotDateTimeStr)
                                    
                                    if (slotDateTime != null && slotDateTime.before(now)) {
                                        isFuture = false
                                    }
                                }
                            } catch (e: Exception) {
                                android.util.Log.e("BookingSheet", "Date parse error for ${ss.date}: ${e.message}")
                                isFuture = true 
                            }

                            if (isFuture && ss.date != null) {
                                val displayDate = formatDateForDisplay(ss.date)
                                allSlots.add(Slot(
                                    day = displayDate,
                                    startTime = ss.startTime,
                                    endTime = ss.endTime,
                                    isBooked = ss.isBooked,
                                    date = ss.date
                                ))
                            }
                        }

                        // Add weekly slots (with day names) - ALWAYS add them now
                        // Add weekly slots (with day names)
                        availability.weeklySlots?.forEach { ws ->
                            allSlots.add(Slot(
                                day = ws.day,
                                startTime = ws.startTime,
                                endTime = ws.endTime,
                                isBooked = false,
                                date = null
                            ))
                        }
                        
                        android.util.Log.d("BookingSheet", "Total Slots Found: ${allSlots.size}")

                        if (allSlots.isNotEmpty()) {
                            slotsAdapter.slots = allSlots
                            slotsAdapter.notifyDataSetChanged()
                            binding.rvSlots.visibility = View.VISIBLE
                            binding.tvNoSlots.visibility = View.GONE
                        } else {
                            binding.rvSlots.visibility = View.GONE
                            binding.tvNoSlots.visibility = View.VISIBLE
                            Toast.makeText(context, "No available slots", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                         binding.rvSlots.visibility = View.GONE
                         binding.tvNoSlots.visibility = View.VISIBLE
                    }
                } else {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(context, "Failed to load availability", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                 binding.progressBar.visibility = View.GONE
                 android.util.Log.e("BookingSheet", "Error fetching slots", e)
                 Toast.makeText(context, "Error fetching slots: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun formatDateForDisplay(dateString: String): String {
        return try {
            // Check for ISO format first
            if (dateString.contains("T")) {
                val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault())
                // Handle timezone if needed, usually Z means UTC
                inputFormat.timeZone = java.util.TimeZone.getTimeZone("UTC")
                val outputFormat = java.text.SimpleDateFormat("EEE, dd MMM", java.util.Locale.getDefault())
                val date = inputFormat.parse(dateString)
                outputFormat.format(date!!)
            } else {
                // Standard yyyy-MM-dd
                val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                val outputFormat = java.text.SimpleDateFormat("EEE, dd MMM", java.util.Locale.getDefault())
                val date = inputFormat.parse(dateString)
                outputFormat.format(date!!)
            }
        } catch (e: Exception) {
            android.util.Log.e("BookingSheet", "Error parsing date for display: $dateString - ${e.message}")
            // Try lenient parsing if exact formats fail
            try {
                 val cleanDate = if (dateString.length >= 10) dateString.substring(0, 10) else dateString
                 val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                 val outputFormat = java.text.SimpleDateFormat("EEE, dd MMM", java.util.Locale.getDefault())
                 val date = inputFormat.parse(cleanDate)
                 outputFormat.format(date!!)
            } catch (e2: Exception) {
                android.util.Log.e("BookingSheet", "Error with lenient date parsing for display: $dateString - ${e2.message}")
                dateString
            }
        }
    }

    companion object {
        fun newInstance(mentorId: String, mentorName: String) = BookingBottomSheetFragment().apply {
            arguments = Bundle().apply {
                putString("mentorId", mentorId)
                putString("mentorName", mentorName)
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
