package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.simats.ASPIREBRIDGE.data.model.BankDetails
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.DialogBankDetailsBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch

class BankDetailsDialogFragment : DialogFragment() {

    private var _binding: DialogBankDetailsBinding? = null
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
        _binding = DialogBankDetailsBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSave.setOnClickListener {
            val bankName = binding.etBankName.text.toString()
            val accountNumber = binding.etAccountNumber.text.toString()
            val ifscCode = binding.etIfscCode.text.toString()

            if (bankName.isEmpty() || accountNumber.isEmpty() || ifscCode.isEmpty()) {
                Toast.makeText(requireContext(), "All fields are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            saveBankDetails(BankDetails(bankName, accountNumber, ifscCode))
        }
    }

    private fun saveBankDetails(details: BankDetails) {
        val user = sessionManager.getUser() ?: return
        
        binding.btnSave.isEnabled = false
        binding.btnSave.text = "Saving..."

        lifecycleScope.launch {
            try {
                val apiService = RetrofitInstance.getClient(requireContext())
                val response = apiService.updateBankDetails(user.getUserId(), mapOf("bankDetails" to details))

                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Bank details updated successfully!", Toast.LENGTH_SHORT).show()
                    dismiss()
                } else {
                    Toast.makeText(requireContext(), "Failed to update: ${response.message()}", Toast.LENGTH_SHORT).show()
                    binding.btnSave.isEnabled = true
                    binding.btnSave.text = "Save Bank Details"
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                binding.btnSave.isEnabled = true
                binding.btnSave.text = "Save Bank Details"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
