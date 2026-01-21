package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentAdminUsersBinding
import kotlinx.coroutines.launch

class AdminUsersFragment : Fragment() {
    private var _binding: FragmentAdminUsersBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminUsersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvAdminUsers.layoutManager = LinearLayoutManager(context)
        fetchUsers()
    }

    private fun fetchUsers() {
        lifecycleScope.launch {
            try {
                binding.progressBar.visibility = View.VISIBLE
                val response = RetrofitInstance.api.getAdminUsers()
                if (response.isSuccessful) {
                    var users = response.body()?.get("users") as? List<Map<String, Any>> ?: emptyList()
                    
                    val filter = arguments?.getString("filter")
                    if (filter == "achiever") {
                         users = users.filter { (it["userType"] as? String)?.lowercase() == "achiever" }
                    }

                    binding.rvAdminUsers.adapter = AdminUserAdapter(
                        users,
                        { id -> approve(id) },
                        { id -> reject(id) },
                        { url -> viewDocument(url) }
                    )
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun viewDocument(url: String) {
        try {
            val baseUrl = com.simats.ASPIREBRIDGE.utils.AppConfig.BASE_URL.replace("/api/", "/")
            val fullUrl = if (url.startsWith("http")) url else "$baseUrl$url"
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW)
            intent.data = android.net.Uri.parse(fullUrl)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open document", Toast.LENGTH_SHORT).show()
        }
    }

    private fun approve(id: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.approveUser(id)
                if (response.isSuccessful) {
                    Toast.makeText(context, "User approved", Toast.LENGTH_SHORT).show()
                    fetchUsers()
                }
            } catch (e: Exception) {}
        }
    }

    private fun reject(id: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.rejectUser(id, mapOf("reason" to "Manually rejected by admin"))
                if (response.isSuccessful) {
                    Toast.makeText(context, "User rejected", Toast.LENGTH_SHORT).show()
                    fetchUsers()
                }
            } catch (e: Exception) {}
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
