package com.simats.ASPIREBRIDGE.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.simats.ASPIREBRIDGE.databinding.FragmentLoginBinding

import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.model.LoginRequest
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
        
        binding.tvSignup.setOnClickListener {
            // Check if we are already coming from Landing, or need to replace
            findNavController().navigate(R.id.signupFragment)
        }

        binding.tvAdminLogin.setOnClickListener {
            findNavController().navigate(R.id.adminLoginFragment)
        }

        binding.tvForgotPassword.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_forgotPassword)
        }
        
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            // Check if admin credentials - redirect to admin login
            if (email == "admin@aspirebridge.com") {
                lifecycleScope.launch {
                    try {
                        binding.btnLogin.isEnabled = false
                        binding.btnLogin.text = "Logging in..."
                        
                        android.util.Log.d("LOGIN", "Admin email detected, using admin-login endpoint")
                        val response = RetrofitInstance.api.adminLogin(LoginRequest(email, password))
                        
                        android.util.Log.d("LOGIN", "Admin response: ${response.code()} - ${response.body()}")
                        
                        if (response.isSuccessful && response.body()?.success == true) {
                            val authResponse = response.body()!!
                            authResponse.token?.let { token -> sessionManager.saveAuthToken(token) }
                            authResponse.user?.let { user -> sessionManager.saveUser(user) }
                            
                            // Reinitialize Retrofit with new auth token
                            RetrofitInstance.init(requireContext())
                            
                            Toast.makeText(context, "Admin Login Successful", Toast.LENGTH_SHORT).show()
                            findNavController().navigate(R.id.action_login_to_adminDashboard)
                        } else {
                            val errorBody = response.errorBody()?.string()
                            android.util.Log.e("LOGIN", "Admin login error: $errorBody")
                            Toast.makeText(context, response.body()?.message ?: "Admin Login Failed", Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("LOGIN", "Exception: ${e.message}", e)
                        Toast.makeText(context, "Network Error: ${e.message}", Toast.LENGTH_LONG).show()
                    } finally {
                        binding.btnLogin.isEnabled = true
                        binding.btnLogin.text = "Login"
                    }
                }
                return@setOnClickListener
            }
            
            // Regular user login
            lifecycleScope.launch {
                try {
                    binding.btnLogin.isEnabled = false
                    binding.btnLogin.text = "Logging in..."
                    
                    android.util.Log.d("LOGIN", "Attempting login to: ${com.simats.ASPIREBRIDGE.utils.AppConfig.BASE_URL}")
                    val response = RetrofitInstance.api.login(LoginRequest(email, password))
                    
                    android.util.Log.d("LOGIN", "Response: ${response.code()} - ${response.body()}")
                    
                    if (response.isSuccessful && response.body()?.success == true) {
                        val authResponse = response.body()!!
                        authResponse.token?.let { token -> sessionManager.saveAuthToken(token) }
                        authResponse.user?.let { user -> sessionManager.saveUser(user) }
                        
                        // Reinitialize Retrofit with new auth token
                        RetrofitInstance.init(requireContext())
                        
                        Toast.makeText(context, "Login Successful", Toast.LENGTH_SHORT).show()
                        
                        // Navigate based on user type
                        val userType = authResponse.user?.getUserTypeNormalized()
                        if (userType == "aspirant") {
                            findNavController().navigate(R.id.action_login_to_aspirantDashboard)
                        } else if (userType == "achiever") {
                             findNavController().navigate(R.id.action_login_to_achieverDashboard)
                        } else {
                             // Fallback or Admin
                             findNavController().navigate(R.id.action_login_to_aspirantDashboard)
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        android.util.Log.e("LOGIN", "Login error: $errorBody")
                        Toast.makeText(context, response.body()?.message ?: "Login Failed", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    android.util.Log.e("LOGIN", "Exception: ${e.message}", e)
                    Toast.makeText(context, "Network Error: ${e.message}", Toast.LENGTH_LONG).show()
                } finally {
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = "Login"
                }
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
