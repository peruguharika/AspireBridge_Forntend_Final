package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.simats.ASPIREBRIDGE.data.model.FeedbackRequest
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.DialogFeedbackBinding
import kotlinx.coroutines.launch

class FeedbackDialogFragment : DialogFragment() {

    private var _binding: DialogFeedbackBinding? = null
    private val binding get() = _binding!!

    private var sessionId: String? = null
    private var mentorName: String? = null
    private var onSuccess: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionId = arguments?.getString("sessionId")
        mentorName = arguments?.getString("mentorName")
        setStyle(STYLE_NORMAL, android.R.style.Theme_Material_Light_Dialog_MinWidth)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogFeedbackBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mentorName?.let {
            binding.tvMentorName.text = "How was your session with $it?"
        }

        binding.btnSubmit.setOnClickListener {
            val rating = binding.ratingBar.rating.toInt()
            if (rating == 0) {
                Toast.makeText(requireContext(), "Please provide a rating", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val review = binding.etFeedback.text.toString()
            submitFeedback(rating, review)
        }

        binding.btnSkip.setOnClickListener {
            dismiss()
            onSuccess?.invoke()
        }
    }

    private fun submitFeedback(rating: Int, review: String) {
        val id = sessionId ?: return
        
        binding.btnSubmit.isEnabled = false
        binding.btnSubmit.text = "Submitting..."

        lifecycleScope.launch {
            try {
                val apiService = RetrofitInstance.getClient(requireContext())
                val response = apiService.submitFeedback(id, FeedbackRequest(rating, review))

                if (response.isSuccessful && response.body()?.success == true) {
                    val body = response.body()
                    Toast.makeText(requireContext(), "Feedback submitted successfully!", Toast.LENGTH_SHORT).show()
                    
                    if (body?.bothFeedbacksSubmitted == true) {
                        if (body.paymentReleased == true) {
                            Toast.makeText(requireContext(), "Session completed and payment released!", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(requireContext(), "Both feedbacks submitted. Pending payment release.", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        Toast.makeText(requireContext(), "Waiting for other participant's feedback.", Toast.LENGTH_LONG).show()
                    }
                    
                    dismiss()
                    onSuccess?.invoke()
                } else {
                    Toast.makeText(requireContext(), "Failed to submit feedback: ${response.message()}", Toast.LENGTH_SHORT).show()
                    binding.btnSubmit.isEnabled = true
                    binding.btnSubmit.text = "Submit Feedback"
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                binding.btnSubmit.isEnabled = true
                binding.btnSubmit.text = "Submit Feedback"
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

    companion object {
        fun newInstance(sessionId: String, mentorName: String): FeedbackDialogFragment {
            return FeedbackDialogFragment().apply {
                arguments = Bundle().apply {
                    putString("sessionId", sessionId)
                    putString("mentorName", mentorName)
                }
            }
        }
    }
}
