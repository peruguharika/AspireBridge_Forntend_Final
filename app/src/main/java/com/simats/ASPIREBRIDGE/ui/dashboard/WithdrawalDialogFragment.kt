package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.simats.ASPIREBRIDGE.data.model.BankDetails
import com.simats.ASPIREBRIDGE.data.model.WithdrawalRequest
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.DialogWithdrawalBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch

class WithdrawalDialogFragment : DialogFragment() {

    private var _binding: DialogWithdrawalBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, android.R.style.Theme_Material_Light_Dialog_MinWidth)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogWithdrawalBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSubmit.setOnClickListener {
            val amountStr = binding.etAmount.text.toString()
            if (amountStr.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter an amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountStr.toInt()
            if (amount <= 0) {
                Toast.makeText(requireContext(), "Amount must be greater than zero", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // For withdrawal, we assume the user already has bank details saved or we should collect them.
            // In the simplest flow, we just request the withdrawal using placeholder bank details if not found,
            // but ideally we should prompt to save bank details first.
            // For now, let's just use empty if not set, and the backend can validate.
            requestWithdrawal(amount)
        }
    }

    private fun requestWithdrawal(amount: Int) {
        val user = sessionManager.getUser() ?: return
        
        binding.btnSubmit.isEnabled = false
        binding.btnSubmit.text = "Processing..."

        lifecycleScope.launch {
            try {
                val apiService = RetrofitInstance.getClient(requireContext())
                
                // Usually we should fetch the user's latest bank details first
                // For this implementation, we'll use a simplified request
                val request = WithdrawalRequest(
                    amount = amount,
                    bankDetails = BankDetails("", "", "") // Empty details, backend should have them saved
                )

                val response = apiService.requestWithdrawal(request)

                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Withdrawal request submitted for approval!", Toast.LENGTH_LONG).show()
                    dismiss()
                } else {
                    Toast.makeText(requireContext(), "Failed: ${response.message()}", Toast.LENGTH_SHORT).show()
                    binding.btnSubmit.isEnabled = true
                    binding.btnSubmit.text = "Request Withdrawal"
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                binding.btnSubmit.isEnabled = true
                binding.btnSubmit.text = "Request Withdrawal"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
