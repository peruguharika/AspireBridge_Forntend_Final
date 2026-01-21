package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.model.User
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentFollowBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch

class FollowFragment : Fragment() {

    private var _binding: FragmentFollowBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private lateinit var usersAdapter: UsersAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFollowBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        usersAdapter = UsersAdapter(emptyList()) { user ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.contentFrame, MentorProfileFragment.newInstance(user.getUserId()))
                .addToBackStack(null)
                .commit()
        }
        binding.rvFollow.layoutManager = LinearLayoutManager(context)
        binding.rvFollow.adapter = usersAdapter
        
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> fetchFollowers()
                    1 -> fetchFollowing()
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
        
        // Default load
        fetchFollowers()
    }

    private fun fetchFollowers() {
        val userId = sessionManager.getUser()?.getUserId() ?: return
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getFollowers(userId)
                if (response.isSuccessful) {
                    val usersRaw = response.body()?.get("followers") as? List<Map<String, Any>> ?: emptyList()
                    val userList = parseUserList(usersRaw)
                    usersAdapter.updateData(userList)
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun fetchFollowing() {
        val userId = sessionManager.getUser()?.getUserId() ?: return
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getFollowing(userId)
                if (response.isSuccessful) {
                    val usersRaw = response.body()?.get("following") as? List<Map<String, Any>> ?: emptyList()
                    val userList = parseUserList(usersRaw)
                    usersAdapter.updateData(userList)
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun parseUserList(usersRaw: List<Map<String, Any>>): List<User> {
        return usersRaw.map { map ->
            User(
                id = map["_id"]?.toString(),
                _id = map["_id"]?.toString(),
                name = map["name"]?.toString() ?: "",
                email = map["email"]?.toString() ?: "",
                userType = map["userType"]?.toString(),
                phone = map["phone"]?.toString(),
                bio = map["bio"]?.toString(),
                rank = map["rank"]?.toString(),
                year = map["year"]?.toString(),
                examCategory = map["examCategory"]?.toString(),
                examSubCategory = map["examSubCategory"]?.toString(),
                experience = map["experience"]?.toString(),
                rating = (map["rating"] as? Number)?.toDouble(),
                reviewsCount = (map["reviewsCount"] as? Number)?.toInt(),
                sessionsCompleted = (map["sessionsCompleted"] as? Number)?.toInt(),
                studentsHelped = (map["studentsHelped"] as? Number)?.toInt(),
                photoUrl = map["photoUrl"]?.toString(),
                approved = map["approved"] as? Boolean,
                approvalStatus = map["approvalStatus"]?.toString(),
                hourlyRate = (map["hourlyRate"] as? Number)?.toInt(),
                examCleared = map["examCleared"]?.toString(),
                isApproved = map["isApproved"] as? Boolean ?: false
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
