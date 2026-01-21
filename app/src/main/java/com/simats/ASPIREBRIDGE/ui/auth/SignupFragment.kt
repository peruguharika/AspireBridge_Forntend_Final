package com.simats.ASPIREBRIDGE.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.model.*
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import com.simats.ASPIREBRIDGE.databinding.FragmentSignupBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch

class SignupFragment : Fragment() {
    private var _binding: FragmentSignupBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private var currentStep = 1
    private var userType = "aspirant"
    private var scorecardUrl: String? = null

    private val categories = listOf("Select category", "SSC", "UPSC", "Banking", "Railways", "State PSC", "Defense", "Insurance", "Teaching", "Police", "Technical", "Others")
    private val subCategoriesMap = mapOf(
        "SSC" to listOf("SSC CGL", "SSC CHSL", "SSC MTS", "SSC CPO", "SSC JE", "SSC Stenographer", "SSC GD"),
        "UPSC" to listOf("UPSC CSE", "UPSC CDS", "UPSC CAPF", "UPSC NDA", "UPSC Engineering Services", "UPSC Forest Service"),
        "Banking" to listOf("IBPS PO", "IBPS Clerk", "SBI PO", "SBI Clerk", "RBI Grade B", "NABARD", "SIDBI"),
        "Railways" to listOf("RRB NTPC", "RRB Group D", "RRB JE", "RRB ALP", "RRB RPF", "RRB TC"),
        "State PSC" to listOf("State PCS", "State Police", "State Forest Service", "State Engineering Services"),
        "Defense" to listOf("NDA", "CDS", "AFCAT", "Indian Navy", "Indian Army", "Indian Air Force"),
        "Insurance" to listOf("LIC AAO", "LIC ADO", "NIACL", "Oriental Insurance", "New India Assurance"),
        "Teaching" to listOf("CTET", "UGC NET", "KVS", "NVS", "DSSSB", "State TET"),
        "Police" to listOf("State Police Constable", "State Police SI", "CAPF", "RPF", "CISF"),
        "Technical" to listOf("GATE", "ISRO", "DRDO", "BARC", "ONGC", "NTPC"),
        "Others" to listOf("Custom Category")
    )
    
    private val pickFileLauncher = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.GetContent()) { uri ->
        uri?.let { uploadFile(it) }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSignupBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupSpinners()
        setupUserTypeToggle()
        setupClickListeners()
    }

    private fun setupSpinners() {
        val catAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, categories)
        binding.spinnerCategory.adapter = catAdapter

        binding.spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedCat = categories[position]
                val subs = subCategoriesMap[selectedCat] ?: emptyList()
                val subAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, subs)
                binding.spinnerSubCategory.adapter = subAdapter
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupUserTypeToggle() {
        // Old toggle logic removed/hidden.
        // New Card Selection Logic:
        
        binding.cardAspirant.setOnClickListener {
            selectUserType("aspirant")
        }

        binding.cardAchiever.setOnClickListener {
            selectUserType("achiever")
        }
        
        binding.tvLoginLink.setOnClickListener {
            findNavController().navigate(R.id.action_signup_to_login)
        }
    }
    
    private fun selectUserType(type: String) {
        userType = type
        
        // Hide Role Selection, Show Form
        binding.layoutRoleSelection.visibility = View.GONE
        binding.registrationFormCard.visibility = View.VISIBLE
        
        // Update Title based on type
        binding.tvFormTitle.text = if (type == "aspirant") "Aspirant Registration" else "Achiever Registration"
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { 
            if (binding.registrationFormCard.visibility == View.VISIBLE) {
                // If form is showing, go back to Role Selection
                binding.registrationFormCard.visibility = View.GONE
                binding.layoutRoleSelection.visibility = View.VISIBLE
            } else {
                // Otherwise normal back
                findNavController().popBackStack() 
            }
        }
        binding.tvLogin.setOnClickListener { findNavController().navigate(R.id.action_signup_to_login) }
        
        binding.btnStep1Continue.setOnClickListener { sendOtp() }
        binding.btnVerifyOtp.setOnClickListener { verifyOtp() }
        binding.btnFinalSubmit.setOnClickListener { completeRegistration() }
        binding.btnResendOtp.setOnClickListener { sendOtp() }
        binding.btnUploadScorecard.setOnClickListener { 
            pickFileLauncher.launch("image/*") // Images only for scorecard
        }
    }

    private fun uploadFile(uri: android.net.Uri) {
        val inputStream = requireContext().contentResolver.openInputStream(uri) ?: run {
            Toast.makeText(context, "Cannot read file", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Get the original file name
        val cursor = requireContext().contentResolver.query(uri, null, null, null, null)
        val fileName = cursor?.use {
            if (it.moveToFirst()) {
                val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (nameIndex >= 0) it.getString(nameIndex) else "scorecard.jpg"
            } else "scorecard.jpg"
        } ?: "scorecard_${System.currentTimeMillis()}.jpg"
        
        val file = java.io.File(requireContext().cacheDir, fileName)
        file.outputStream().use { inputStream.copyTo(it) }

        val mediaType = (requireContext().contentResolver.getType(uri) ?: "image/jpeg").toMediaTypeOrNull()
        val requestFile = file.asRequestBody(mediaType)
        val body = okhttp3.MultipartBody.Part.createFormData("file", fileName, requestFile)

        binding.pbUpload.visibility = View.VISIBLE
        binding.tvUploadStatus.text = "Uploading..."

        lifecycleScope.launch {
            try {
                android.util.Log.d("UPLOAD", "Uploading file: $fileName")
                val response = RetrofitInstance.api.uploadScorecard(body)
                binding.pbUpload.visibility = View.GONE
                
                android.util.Log.d("UPLOAD", "Response: ${response.code()} - ${response.body()}")
                
                if (response.isSuccessful && response.body()?.get("success") == true) {
                    scorecardUrl = response.body()?.get("fileUrl") as? String
                    binding.tvUploadStatus.text = "File uploaded successfully ✅"
                    Toast.makeText(context, "Upload success!", Toast.LENGTH_SHORT).show()
                } else {
                    val errorBody = response.errorBody()?.string()
                    android.util.Log.e("UPLOAD", "Error: $errorBody")
                    binding.tvUploadStatus.text = "Upload failed ❌"
                    Toast.makeText(context, "Upload failed: ${response.message()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                binding.pbUpload.visibility = View.GONE
                android.util.Log.e("UPLOAD", "Exception: ${e.message}", e)
                binding.tvUploadStatus.text = "Error: ${e.message}"
                Toast.makeText(context, "Upload error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun sendOtp() {
        val email = binding.etEmail.text.toString().trim()
        val name = binding.etName.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        
        if (email.isEmpty()) {
            Toast.makeText(context, "Please enter email", Toast.LENGTH_SHORT).show()
            return
        }
        if (name.isEmpty()) {
            Toast.makeText(context, "Please enter name", Toast.LENGTH_SHORT).show()
            return
        }
        if (password.isEmpty()) {
            Toast.makeText(context, "Please enter password", Toast.LENGTH_SHORT).show()
            return
        }

        // DEV MODE: Skip OTP and go directly to registration
        // For production, uncomment the OTP flow below
        if (userType == "aspirant") {
            completeRegistration()
        } else {
            showStep(3) // Show achiever details step
        }
        
        /* 
        // OTP FLOW (Enable for production when email is configured)
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.sendOtp(OtpRequest(email))
                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(context, "OTP sent to $email", Toast.LENGTH_SHORT).show()
                    showStep(2)
                } else {
                    Toast.makeText(context, "Failed to send OTP", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
        */
    }

    private fun verifyOtp() {
        val email = binding.etEmail.text.toString().trim()
        val otp = binding.etOtp.text.toString().trim()

        if (otp.length != 6) {
            Toast.makeText(context, "Enter 6-digit OTP", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.verifyOtp(VerifyOtpRequest(email, otp))
                if (response.isSuccessful && response.body()?.success == true) {
                    if (userType == "aspirant") {
                        completeRegistration()
                    } else {
                        showStep(3)
                    }
                } else {
                    Toast.makeText(context, "Invalid OTP", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun completeRegistration() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val category = binding.spinnerCategory.selectedItem.toString()
        val subCategory = binding.spinnerSubCategory.selectedItem?.toString() ?: ""

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || category == "Select category") {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        // DEV MODE: Scorecard is optional for testing
        // For production, uncomment the check below
        if (userType == "achiever" && scorecardUrl == null) {
            // Optional warning - don't block signup in dev mode
            Toast.makeText(context, "Note: No scorecard uploaded (optional in dev mode)", Toast.LENGTH_SHORT).show()
            // Uncomment below for production:
            // return
        }

        val request = SignupRequest(
            name = name,
            email = email,
            phone = phone,
            password = password,
            userType = userType,
            examCategory = category,
            examSubCategory = subCategory,
            bio = if (userType == "achiever") binding.etBio.text.toString() else null,
            rank = if (userType == "achiever") binding.etRank.text.toString() else null,
            year = if (userType == "achiever") binding.etYear.text.toString() else null,
            scorecardUrl = if (userType == "achiever") scorecardUrl else null
        )

        lifecycleScope.launch {
            try {
                android.util.Log.d("SIGNUP", "Sending signup request to: ${com.simats.ASPIREBRIDGE.utils.AppConfig.BASE_URL}")
                android.util.Log.d("SIGNUP", "Request: $request")
                
                val response = RetrofitInstance.api.signup(request)
                android.util.Log.d("SIGNUP", "Response code: ${response.code()}")
                android.util.Log.d("SIGNUP", "Response body: ${response.body()}")
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val auth = response.body()!!
                    sessionManager.saveSession(auth.token ?: "", auth.user!!)
                    
                    if (userType == "achiever") {
                        Toast.makeText(context, "Registered! Pending admin approval.", Toast.LENGTH_LONG).show()
                        findNavController().navigate(R.id.action_signup_to_login)
                    } else {
                         findNavController().navigate(R.id.action_signup_to_aspirantDashboard)
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    android.util.Log.e("SIGNUP", "Error: $errorBody")
                    Toast.makeText(context, "Signup failed: ${response.message()}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                android.util.Log.e("SIGNUP", "Exception: ${e.message}", e)
                Toast.makeText(context, "Network Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showStep(step: Int) {
        currentStep = step
        binding.step1Layout.visibility = if (step == 1) View.VISIBLE else View.GONE
        binding.otpLayout.visibility = if (step == 2) View.VISIBLE else View.GONE
        binding.achieverDetailsLayout.visibility = if (step == 3) View.VISIBLE else View.GONE
        
        // Hide/Show user type toggle if in Step 2 or 3
        binding.layoutUserType.visibility = if (step == 1) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
