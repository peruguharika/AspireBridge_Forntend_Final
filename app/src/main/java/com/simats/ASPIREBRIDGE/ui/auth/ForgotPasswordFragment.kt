package com.simats.ASPIREBRIDGE.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.model.OtpRequest
import com.simats.ASPIREBRIDGE.data.model.VerifyOtpRequest
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentForgotPasswordBinding
import kotlinx.coroutines.launch

class ForgotPasswordFragment : Fragment() {

    private var _binding: FragmentForgotPasswordBinding? = null
    private val binding get() = _binding!!
    
    private var currentStep = 1
    private var userEmail = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentForgotPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            when (currentStep) {
                1 -> findNavController().navigateUp()
                2 -> showStep(1)
                3 -> showStep(2)
            }
        }

        binding.tvBackToLogin.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnSendOtp.setOnClickListener {
            sendOtp()
        }

        binding.btnVerifyOtp.setOnClickListener {
            verifyOtp()
        }

        binding.btnResetPassword.setOnClickListener {
            resetPassword()
        }

        binding.tvResendOtp.setOnClickListener {
            sendOtp()
        }
    }

    private fun showStep(step: Int) {
        currentStep = step
        binding.layoutEmailStep.visibility = if (step == 1) View.VISIBLE else View.GONE
        binding.layoutOtpStep.visibility = if (step == 2) View.VISIBLE else View.GONE
        binding.layoutPasswordStep.visibility = if (step == 3) View.VISIBLE else View.GONE
    }

    private fun sendOtp() {
        val email = binding.etEmail.text.toString().trim()
        
        if (email.isEmpty()) {
            binding.tilEmail.error = "Please enter your email"
            return
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Please enter a valid email"
            return
        }
        
        binding.tilEmail.error = null
        userEmail = email
        
        binding.btnSendOtp.isEnabled = false
        binding.btnSendOtp.text = "Sending..."

        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.sendOtp(OtpRequest(email))
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val message = response.body()?.message ?: "OTP sent to $email"
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    binding.tvOtpSentTo.text = message
                    showStep(2)
                } else {
                    Toast.makeText(context, response.body()?.message ?: "Failed to send OTP", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                binding.btnSendOtp.isEnabled = true
                binding.btnSendOtp.text = "Send OTP"
            }
        }
    }

    private fun verifyOtp() {
        val otp = binding.etOtp.text.toString().trim()
        
        if (otp.isEmpty() || otp.length != 6) {
            binding.tilOtp.error = "Please enter 6-digit OTP"
            return
        }
        
        binding.tilOtp.error = null
        binding.btnVerifyOtp.isEnabled = false
        binding.btnVerifyOtp.text = "Verifying..."

        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.verifyOtp(VerifyOtpRequest(userEmail, otp))
                
                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(context, "OTP verified!", Toast.LENGTH_SHORT).show()
                    showStep(3)
                } else {
                    Toast.makeText(context, response.body()?.message ?: "Invalid OTP", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                binding.btnVerifyOtp.isEnabled = true
                binding.btnVerifyOtp.text = "Verify OTP"
            }
        }
    }

    private fun resetPassword() {
        val newPassword = binding.etNewPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()
        
        if (newPassword.isEmpty()) {
            binding.tilNewPassword.error = "Please enter new password"
            return
        }
        
        if (newPassword.length < 6) {
            binding.tilNewPassword.error = "Password must be at least 6 characters"
            return
        }
        
        if (newPassword != confirmPassword) {
            binding.tilConfirmPassword.error = "Passwords do not match"
            return
        }
        
        binding.tilNewPassword.error = null
        binding.tilConfirmPassword.error = null
        binding.btnResetPassword.isEnabled = false
        binding.btnResetPassword.text = "Resetting..."

        lifecycleScope.launch {
            try {
                val request = mapOf(
                    "email" to userEmail,
                    "password" to newPassword
                )
                val response = RetrofitInstance.api.resetPassword(request)
                
                if (response.isSuccessful && response.body()?.get("success") == true) {
                    Toast.makeText(context, "Password reset successfully! Please login.", Toast.LENGTH_LONG).show()
                    findNavController().navigateUp()
                } else {
                    // Try to get error message from errorBody if body is null
                    val errorMsg = try {
                        val errorJson = response.errorBody()?.string()
                        val jsonObj = org.json.JSONObject(errorJson)
                        jsonObj.getString("message")
                    } catch (e: Exception) {
                        (response.body()?.get("message") as? String) ?: "Failed to reset password"
                    }
                    Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                binding.btnResetPassword.isEnabled = true
                binding.btnResetPassword.text = "Reset Password"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
