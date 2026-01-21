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
import com.simats.ASPIREBRIDGE.data.model.LoginRequest
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentAdminLoginBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch

class AdminLoginFragment : Fragment() {
    private var _binding: FragmentAdminLoginBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminLoginBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    binding.btnLogin.isEnabled = false
                    binding.btnLogin.text = "Authenticating..."
                    
                    android.util.Log.d("ADMIN_LOGIN", "Attempting login to: ${com.simats.ASPIREBRIDGE.utils.AppConfig.BASE_URL}")
                    android.util.Log.d("ADMIN_LOGIN", "Email: $email")
                    
                    val response = RetrofitInstance.api.adminLogin(LoginRequest(email, password))
                    
                    android.util.Log.d("ADMIN_LOGIN", "Response code: ${response.code()}")
                    android.util.Log.d("ADMIN_LOGIN", "Response body: ${response.body()}")
                    
                    if (response.isSuccessful && response.body()?.success == true) {
                        val authResponse = response.body()!!
                        authResponse.token?.let { sessionManager.saveAuthToken(it) }
                        authResponse.user?.let { sessionManager.saveUser(it) }
                        
                        Toast.makeText(context, "Admin Login Successful", Toast.LENGTH_SHORT).show()
                        findNavController().navigate(R.id.action_adminLogin_to_adminDashboard)
                    } else {
                        val errorBody = response.errorBody()?.string()
                        android.util.Log.e("ADMIN_LOGIN", "Error body: $errorBody")
                        Toast.makeText(context, "Login Failed: ${response.body()?.message ?: errorBody ?: "Unknown error"}", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    android.util.Log.e("ADMIN_LOGIN", "Exception: ${e.message}", e)
                    Toast.makeText(context, "Network Error: ${e.message}", Toast.LENGTH_LONG).show()
                } finally {
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = "Login as Admin"
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
