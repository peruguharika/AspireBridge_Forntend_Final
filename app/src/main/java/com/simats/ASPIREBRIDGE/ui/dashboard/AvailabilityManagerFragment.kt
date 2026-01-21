package com.simats.ASPIREBRIDGE.ui.dashboard

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.ASPIREBRIDGE.data.model.Slot
import com.simats.ASPIREBRIDGE.data.model.SpecificSlot
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentAvailabilityManagerBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AvailabilityManagerFragment : Fragment() {

    private var _binding: FragmentAvailabilityManagerBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: MentorSlotsAdapter
    
    private var selectedDate: String = ""  // Format: yyyy-MM-dd
    private var selectedDateDisplay: String = ""  // Format: Friday, 03 Jan 2026

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAvailabilityManagerBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    private var currentAvailability: com.simats.ASPIREBRIDGE.data.model.Availability? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        // Initialize Retrofit with auth token
        RetrofitInstance.init(requireContext())
        setupUI()
        fetchAvailability()
    }

    private fun setupUI() {
        // Date picker
        binding.etDate.setOnClickListener {
            showDatePicker()
        }

        // Start Time picker
        binding.etTime.setOnClickListener {
            val calendar = Calendar.getInstance()
            TimePickerDialog(context, { _, hour, minute ->
                binding.etTime.setText(String.format("%02d:%02d", hour, minute))
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
        }
        
        // End Time picker
        binding.etEndTime.setOnClickListener {
            val calendar = Calendar.getInstance()
            TimePickerDialog(context, { _, hour, minute ->
                binding.etEndTime.setText(String.format("%02d:%02d", hour, minute))
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
        }

        binding.btnAddSlot.setOnClickListener {
            addSlot()
        }

        adapter = MentorSlotsAdapter(emptyList()) { slot ->
            deleteSlot(slot)
        }
        binding.rvSlots.layoutManager = LinearLayoutManager(context)
        binding.rvSlots.adapter = adapter
    }
    
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                
                // Format for API: yyyy-MM-dd
                val apiFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                selectedDate = apiFormat.format(calendar.time)
                
                // Format for display: Friday, 03 Jan 2026
                val displayFormat = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault())
                selectedDateDisplay = displayFormat.format(calendar.time)
                
                binding.etDate.setText(selectedDateDisplay)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        
        // Only allow future dates
        datePickerDialog.datePicker.minDate = System.currentTimeMillis()
        datePickerDialog.show()
    }

    private fun fetchAvailability() {
        val mentorId = com.simats.ASPIREBRIDGE.utils.SessionManager(requireContext()).getUser()?.getUserId() ?: return
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getAvailability(mentorId)
                if (response.isSuccessful) {
                    currentAvailability = response.body()?.availability
                    
                    // Combine weekly slots and specific slots for display
                    val allSlots = mutableListOf<Slot>()
                    
                    // Add specific slots (with dates)
                    currentAvailability?.specificSlots?.forEach { 
                        val displayDate = formatDateForDisplay(it.date)
                        allSlots.add(Slot(displayDate, it.startTime, it.endTime, it.isBooked, it.date))
                    }
                    
                    // Add weekly slots (with day names) if no specific slots
                    if (allSlots.isEmpty()) {
                        currentAvailability?.weeklySlots?.forEach {
                            allSlots.add(Slot(it.day, it.startTime, it.endTime, false, null))
                        }
                    }
                    
                    adapter.updateData(allSlots)
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun formatDateForDisplay(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
            val date = inputFormat.parse(dateString)
            outputFormat.format(date!!)
        } catch (e: Exception) {
            dateString
        }
    }

    private fun addSlot() {
        val startTime = binding.etTime.text.toString()
        val endTime = binding.etEndTime.text.toString()

        if (selectedDate.isEmpty()) {
            Toast.makeText(context, "Please select a date", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (startTime.isEmpty()) {
            Toast.makeText(context, "Please select start time", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (endTime.isEmpty()) {
            Toast.makeText(context, "Please select end time", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Validate end time is after start time
        val startParts = startTime.split(":")
        val endParts = endTime.split(":")
        val startMinutes = startParts[0].toInt() * 60 + startParts[1].toInt()
        val endMinutes = endParts[0].toInt() * 60 + endParts[1].toInt()
        
        if (endMinutes <= startMinutes) {
            Toast.makeText(context, "End time must be after start time", Toast.LENGTH_SHORT).show()
            return
        }

        // Create new specific slot with date
        val newSpecificSlots = (currentAvailability?.specificSlots ?: emptyList()).toMutableList()
        newSpecificSlots.add(SpecificSlot(null, selectedDate, startTime, endTime, false, null))
        
        // Clear inputs after adding
        binding.etTime.setText("")
        binding.etEndTime.setText("")
        binding.etDate.setText("")
        selectedDate = ""
        selectedDateDisplay = ""

        updateAvailability(currentAvailability?.weeklySlots ?: emptyList(), newSpecificSlots)
    }

    private fun deleteSlot(slot: Slot) {
        // Delete from specific slots if it has a date
        val newSpecificSlots = (currentAvailability?.specificSlots ?: emptyList()).filter { 
            !(it.date == slot.date && it.startTime == slot.startTime)
        }
        
        // Also check weekly slots
        val newWeeklySlots = (currentAvailability?.weeklySlots ?: emptyList()).filter { 
            !(it.day == slot.day && it.startTime == slot.startTime)
        }
        
        updateAvailability(newWeeklySlots, newSpecificSlots)
    }

    private fun updateAvailability(
        weekly: List<com.simats.ASPIREBRIDGE.data.model.WeeklySlot>, 
        specific: List<SpecificSlot>
    ) {
        lifecycleScope.launch {
            try {
                // Convert WeeklySlot to WeeklySlotRequest (without _id)
                val weeklyRequests = weekly.map { slot ->
                    com.simats.ASPIREBRIDGE.data.model.WeeklySlotRequest(
                        day = slot.day,
                        startTime = slot.startTime,
                        endTime = slot.endTime
                    )
                }
                
                // Convert SpecificSlot to SpecificSlotRequest
                val specificRequests = specific.map { slot ->
                    // Calculate duration in minutes
                    val startParts = slot.startTime.split(":")
                    val endParts = slot.endTime.split(":")
                    val startMinutes = startParts[0].toInt() * 60 + startParts[1].toInt()
                    val endMinutes = endParts[0].toInt() * 60 + endParts[1].toInt()
                    val duration = endMinutes - startMinutes
                    
                    com.simats.ASPIREBRIDGE.data.model.SpecificSlotRequest(
                        _id = slot._id,
                        date = slot.date,
                        startTime = slot.startTime,
                        endTime = slot.endTime,
                        duration = duration
                    )
                }
                
                val request = com.simats.ASPIREBRIDGE.data.model.AvailabilityRequest(
                    weeklySlots = weeklyRequests,
                    specificSlots = specificRequests,
                    timezone = currentAvailability?.timezone ?: "Asia/Kolkata"
                )
                
                android.util.Log.d("AvailabilityManager", "=== Sending Availability Update ===")
                android.util.Log.d("AvailabilityManager", "Weekly slots: ${weeklyRequests.size}")
                android.util.Log.d("AvailabilityManager", "Specific slots: ${specificRequests.size}")
                specificRequests.forEachIndexed { index, slot ->
                    android.util.Log.d("AvailabilityManager", "Slot $index: date=${slot.date}, start=${slot.startTime}, end=${slot.endTime}")
                }
                
                val response = RetrofitInstance.api.updateAvailability(request)
                android.util.Log.d("AvailabilityManager", "Response code: ${response.code()}")
                
                if (response.isSuccessful) {
                    Toast.makeText(context, "Slot added successfully ✓", Toast.LENGTH_SHORT).show()
                    // Clear inputs
                    binding.etDate.setText("")
                    binding.etTime.setText("")
                    selectedDate = ""
                    selectedDateDisplay = ""
                    fetchAvailability()
                } else {
                    val errorBody = response.errorBody()?.string()
                    android.util.Log.e("AvailabilityManager", "Update failed: ${response.code()} - $errorBody")
                    
                    val errorMessage = try {
                        if (!errorBody.isNullOrEmpty()) {
                            val json = org.json.JSONObject(errorBody)
                            json.optString("message", "Unknown error")
                        } else {
                            "HTTP ${response.code()}"
                        }
                    } catch (e: Exception) {
                        errorBody ?: "HTTP ${response.code()}"
                    }
                    Toast.makeText(context, "Update failed: $errorMessage", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                android.util.Log.e("AvailabilityManager", "Error updating availability", e)
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

