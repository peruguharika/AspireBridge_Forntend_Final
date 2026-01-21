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
import com.simats.ASPIREBRIDGE.databinding.FragmentAdminProfileBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody

class AdminProfileFragment : Fragment() {

    private var _binding: FragmentAdminProfileBinding? = null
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
        _binding = FragmentAdminProfileBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadUserData()
        setupClickListeners()
    }

    private fun loadUserData() {
        val user = sessionManager.getUser()
        
        if (user != null) {
            binding.tvProfileName.text = user.name
            binding.tvProfileEmail.text = user.email

            // Load Profile Image if exists
            user.photoUrl?.let { url ->
                if (url.isNotEmpty()) {
                     loadProfileImage(url)
                }
            }
        }
    }

    private fun setupClickListeners() {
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
            
            val fileName = "admin_profile_${System.currentTimeMillis()}.jpg"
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

    private fun logout() {
        sessionManager.clearSession()
        try {
            findNavController().navigate(R.id.action_adminDashboard_to_login)
        } catch (e: Exception) {
            activity?.finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
