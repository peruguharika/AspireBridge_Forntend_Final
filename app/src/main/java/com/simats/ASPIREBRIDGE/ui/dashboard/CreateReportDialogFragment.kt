package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.DialogCreateReportBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch

class CreateReportDialogFragment : DialogFragment() {

    private var _binding: DialogCreateReportBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private var onSuccess: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, android.R.style.Theme_Material_Light_Dialog_MinWidth)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogCreateReportBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSubmit.setOnClickListener {
            val subject = binding.etSubject.text.toString()
            val description = binding.etDescription.text.toString()

            if (subject.isEmpty() || description.isEmpty()) {
                Toast.makeText(requireContext(), "Subject and description are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            submitReport(subject, description)
        }
    }

    private fun submitReport(subject: String, description: String) {
        val user = sessionManager.getUser() ?: return
        
        binding.btnSubmit.isEnabled = false
        binding.btnSubmit.text = "Submitting..."

        lifecycleScope.launch {
            try {
                val apiService = RetrofitInstance.getClient(requireContext())
                val response = apiService.createReport(mapOf(
                    "userId" to user.getUserId(),
                    "userName" to user.name,
                    "userType" to (user.userType ?: "aspirant"),
                    "category" to "Technical Support",
                    "priority" to "medium",
                    "subject" to subject,
                    "description" to description
                ))

                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Ticket submitted successfully!", Toast.LENGTH_SHORT).show()
                    onSuccess?.invoke()
                    dismiss()
                } else {
                    Toast.makeText(requireContext(), "Failed: ${response.message()}", Toast.LENGTH_SHORT).show()
                    binding.btnSubmit.isEnabled = true
                    binding.btnSubmit.text = "Submit Ticket"
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                binding.btnSubmit.isEnabled = true
                binding.btnSubmit.text = "Submit Ticket"
            }
        }
    }

    fun setOnSuccessListener(listener: () -> Unit) {
        this.onSuccess = listener
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
