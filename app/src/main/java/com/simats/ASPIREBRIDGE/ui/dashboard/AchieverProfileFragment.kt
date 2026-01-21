package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentAchieverProfileBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch

import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody

class AchieverProfileFragment : Fragment() {

    private var _binding: FragmentAchieverProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    
    // Image Picker Launcher
    private val pickImageLauncher = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.GetContent()) { uri ->
        uri?.let { uploadProfilePhoto(it) }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAchieverProfileBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadUserData()
        setupClickListeners()
    }

    private fun loadUserData() {
        // ... (Existing implementation seems fine, I will just keep this method signature if I replaced everything, but I am replacing the class top)
        val user = sessionManager.getUser()
        
        if (user != null) {
            binding.tvProfileName.text = user.name
            binding.tvProfileEmail.text = user.email
            binding.tvProfileType.text = "ACHIEVER"
            
            // Set approval status
            val approvalStatus = user.approvalStatus ?: if (user.approved == true) "approved" else "pending"
            binding.tvApprovalStatus.text = approvalStatus.uppercase()
            binding.tvApprovalStatus.setTextColor(
                when (approvalStatus.lowercase()) {
                    "approved" -> resources.getColor(android.R.color.holo_green_dark, null)
                    "rejected" -> resources.getColor(android.R.color.holo_red_dark, null)
                    else -> resources.getColor(android.R.color.holo_orange_dark, null)
                }
            )
            
            binding.etFullName.setText(user.name)
            binding.etEmail.setText(user.email)
            binding.etPhone.setText(user.phone ?: "")
            binding.etExamCategory.setText(user.examCategory ?: "")
            binding.etRank.setText(user.rank ?: "")
            binding.etHourlyRate.setText((user.hourlyRate ?: 500).toString())

            // Load Profile Image if exists
            user.photoUrl?.let { url ->
                if (url.isNotEmpty()) {
                     loadProfileImage(url)
                }
            }
        }
    }

    private fun loadProfileImage(url: String) {
        val baseUrl = com.simats.ASPIREBRIDGE.utils.AppConfig.BASE_URL.replace("/api/", "/")
        val fullUrl = if (url.startsWith("http")) url else "$baseUrl$url"
        
        lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val bitmap = android.graphics.BitmapFactory.decodeStream(java.net.URL(fullUrl).openStream())
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    binding.ivProfileImage.setImageBitmap(bitmap)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnSaveProfile.setOnClickListener {
            saveProfile()
        }

        binding.btnLogout.setOnClickListener {
            logout()
        }

        binding.btnChangePhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }
    }

    private fun uploadProfilePhoto(uri: android.net.Uri) {
         try {
            val inputStream = requireContext().contentResolver.openInputStream(uri) ?: return
            
            val fileName = "profile_${System.currentTimeMillis()}.jpg" // Simple naming
            val file = java.io.File(requireContext().cacheDir, fileName)
            file.outputStream().use { inputStream.copyTo(it) }

            val mediaType = (requireContext().contentResolver.getType(uri) ?: "image/jpeg").toMediaTypeOrNull()
            val requestFile = file.asRequestBody(mediaType)
            val body = okhttp3.MultipartBody.Part.createFormData("file", fileName, requestFile)
            
            Toast.makeText(context, "Uploading...", Toast.LENGTH_SHORT).show()

            lifecycleScope.launch {
                try {
                    val response = RetrofitInstance.api.uploadFile(body)
                    if (response.isSuccessful && response.body()?.get("success") == true) {
                        val fileUrl = response.body()?.get("fileUrl") as? String
                        
                        if (fileUrl != null) {
                            // Update User Profile with new Photo URL
                            updateProfilePhotoUrl(fileUrl)
                        } else {
                            Toast.makeText(context, "Upload failed: No URL returned", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "Upload failed", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
         } catch (e: Exception) {
             Toast.makeText(context, "File Error: ${e.message}", Toast.LENGTH_SHORT).show()
         }
    }

    private fun updateProfilePhotoUrl(url: String) {
        lifecycleScope.launch {
            try {
                // We use the same updateProfile endpoint
                 val response = RetrofitInstance.api.updateProfile(mapOf("photoUrl" to url))
                 if (response.isSuccessful) {
                     // Update session
                      val user = sessionManager.getUser()
                      if (user != null) {
                          sessionManager.saveUser(user.copy(photoUrl = url))
                          loadProfileImage(url)
                      }
                      Toast.makeText(context, "Photo updated!", Toast.LENGTH_SHORT).show()
                 }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    private fun saveProfile() {
        val name = binding.etFullName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val examCategory = binding.etExamCategory.text.toString().trim()
        val rank = binding.etRank.text.toString().trim()
        val year = binding.etYear.text.toString().trim()
        val bio = binding.etBio.text.toString().trim()

        if (name.isEmpty()) {
            Toast.makeText(context, "Name cannot be empty", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSaveProfile.isEnabled = false
        binding.btnSaveProfile.text = "Saving..."

        lifecycleScope.launch {
            try {
                val updateData = mapOf(
                    "name" to name,
                    "phone" to phone,
                    "examCategory" to examCategory,
                    "rank" to rank,
                    "year" to year,
                    "bio" to bio
                )

                val response = RetrofitInstance.api.updateProfile(updateData)

                if (response.isSuccessful && response.body()?.get("success") == true) {
                    // Update local session
                    val user = sessionManager.getUser()
                    if (user != null) {
                        val updatedUser = user.copy(
                            name = name,
                            phone = phone,
                            examCategory = examCategory,
                            rank = rank,
                            year = year,
                            bio = bio
                        )
                        sessionManager.saveUser(updatedUser)
                        
                        // Update UI
                        binding.tvProfileName.text = name
                    }
                    
                    Toast.makeText(context, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Failed to update profile", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.btnSaveProfile.isEnabled = true
                binding.btnSaveProfile.text = "Save Changes"
            }
        }
    }

    private fun logout() {
        sessionManager.clearSession()
        
        // Navigate to login
        try {
            findNavController().navigate(R.id.action_achieverDashboard_to_login)
        } catch (e: Exception) {
            // If navigation action doesn't exist, try alternate approach
            activity?.finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
