package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.simats.ASPIREBRIDGE.data.model.SuccessStoryRequest
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.DialogAddStoryBinding
import kotlinx.coroutines.launch

class AddStoryDialogFragment : DialogFragment() {

    private var _binding: DialogAddStoryBinding? = null
    private val binding get() = _binding!!
    private var onSuccessListener: (() -> Unit)? = null

    fun setOnSuccessListener(listener: () -> Unit) {
        onSuccessListener = listener
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddStoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSubmit.setOnClickListener {
            submitStory()
        }
    }

    private fun submitStory() {
        val name = binding.etName.text.toString().trim()
        val role = binding.etRole.text.toString().trim()
        val company = binding.etCompany.text.toString().trim()
        val story = binding.etStory.text.toString().trim()
        val quote = binding.etQuote.text.toString().trim()

        if (name.isEmpty() || role.isEmpty() || story.isEmpty() || company.isEmpty()) {
            Toast.makeText(context, "Please fill required fields", Toast.LENGTH_SHORT).show()
            return
        }

        val request = SuccessStoryRequest(
            name = name,
            role = role,
            company = company,
            story = story,
            quote = quote,
            imageUrl = "" // Placeholder until image upload is ready
        )

        lifecycleScope.launch {
            try {
                binding.btnSubmit.isEnabled = false
                binding.btnSubmit.text = "Publishing..."

                val response = RetrofitInstance.api.addSuccessStory(request)
                if (response.isSuccessful) {
                    Toast.makeText(context, "Story published successfully!", Toast.LENGTH_SHORT).show()
                    onSuccessListener?.invoke()
                    dismiss()
                } else {
                    Toast.makeText(context, "Failed to publish", Toast.LENGTH_SHORT).show()
                    binding.btnSubmit.isEnabled = true
                    binding.btnSubmit.text = "Publish Story"
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                binding.btnSubmit.isEnabled = true
                binding.btnSubmit.text = "Publish Story"
            }
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "AddStoryDialogFragment"
        fun newInstance() = AddStoryDialogFragment()
    }
}
