package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentAdminMailerBinding
import kotlinx.coroutines.launch

class AdminMailerFragment : Fragment() {
    private var _binding: FragmentAdminMailerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminMailerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSendSingle.setOnClickListener { sendEmail(false) }
        binding.btnSendBulk.setOnClickListener { sendEmail(true) }
        binding.btnTestEmail.setOnClickListener { sendTestEmail() }
    }

    private fun sendEmail(isBulk: Boolean) {
        val subject = binding.etSubject.text.toString().trim()
        val content = binding.etContent.text.toString().trim()
        val recipient = binding.etRecipient.text.toString().trim()

        if (subject.isEmpty() || content.isEmpty()) {
            Toast.makeText(context, "Subject and Content are required", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isBulk && recipient.isEmpty()) {
            Toast.makeText(context, "Recipient email is required for single send", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                binding.progressBar.visibility = View.VISIBLE
                val request = if (isBulk) {
                    mapOf("subject" to subject, "html" to content, "recipients" to emptyList<String>()) // Real implementation would fetch users
                } else {
                    mapOf("to" to recipient, "subject" to subject, "html" to content)
                }

                val response = if (isBulk) RetrofitInstance.api.sendBulkEmail(request) else RetrofitInstance.api.sendEmail(request)
                
                if (response.isSuccessful) {
                    Toast.makeText(context, "Email task started successfully", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Failed to send email", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun sendTestEmail() {
        val recipient = binding.etRecipient.text.toString().trim()
        if (recipient.isEmpty()) {
            Toast.makeText(context, "Enter your email for test", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val request = mapOf("to" to recipient)
                val response = RetrofitInstance.api.sendEmail(request) // Assuming /test endpoint or just send simple email
                if (response.isSuccessful) {
                    Toast.makeText(context, "Test email sent", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {}
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
