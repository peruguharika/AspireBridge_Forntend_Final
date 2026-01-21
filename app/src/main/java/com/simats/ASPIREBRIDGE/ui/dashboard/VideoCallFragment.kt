package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.utils.AppConfig
import com.simats.ASPIREBRIDGE.utils.SessionManager
import com.zegocloud.uikit.prebuilt.videoconference.ZegoUIKitPrebuiltVideoConferenceConfig
import com.zegocloud.uikit.prebuilt.videoconference.ZegoUIKitPrebuiltVideoConferenceFragment
import kotlinx.coroutines.launch

class VideoCallFragment : Fragment() {

    private var roomId: String? = null
    private var userId: String? = null
    private var userName: String? = null
    private var bookingId: String? = null
    private var mentorName: String? = null
    private var sessionId: String? = null

    private lateinit var sessionManager: SessionManager
    private val CONTAINER_ID = View.generateViewId()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            roomId = it.getString("roomId")
            userId = it.getString("userId")
            userName = it.getString("userName")
            bookingId = it.getString("bookingId")
            mentorName = it.getString("mentorName")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        sessionManager = SessionManager(requireContext())
        
        val frameLayout = FrameLayout(requireContext()).apply {
            id = CONTAINER_ID
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        return frameLayout
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        android.util.Log.d("VideoCall", "Room: $roomId, User: $userName")

        val user = sessionManager.getUser()
        val userType = if (user?.userType == "achiever") "achiever" else "aspirant"
        
        // Sync with backend session status
        fetchSessionAndJoin(userType)
        
        // Try to initialize ZegoCloud
        try {
            initZegoVideoConference()
        } catch (e: Exception) {
            android.util.Log.e("VideoCall", "Failed to init Zego: ${e.message}")
            showFallbackUI(userType)
        }
    }

    private fun initZegoVideoConference() {
        val appId = AppConfig.ZEGO_APP_ID
        val appSign = AppConfig.ZEGO_APP_SIGN
        
        val currentUserId = userId ?: sessionManager.getUser()?.getUserId() ?: "user_${System.currentTimeMillis()}"
        val currentUserName = userName ?: sessionManager.getUser()?.name ?: "User"
        val conferenceId = roomId ?: bookingId ?: "room_default"

        android.util.Log.d("VideoCall", "Initializing Zego with AppID: $appId")

        // Configuration
        val config = ZegoUIKitPrebuiltVideoConferenceConfig()
        
        // Add Leave Listener (Temporarily disabled to fix unresolved reference)
        /* 
        config.leaveVideoConferenceListener = com.zegocloud.uikit.prebuilt.videoconference.ZegoLeaveVideoConferenceListener {
            val user = sessionManager.getUser()
            val userType = if (user?.userType == "achiever") "achiever" else "aspirant"
            handleLeaveSession(userType)
        }
        */

        val fragment = ZegoUIKitPrebuiltVideoConferenceFragment.newInstance(
            appId, appSign, currentUserId, currentUserName, conferenceId, config
        )

        childFragmentManager.beginTransaction()
            .replace(CONTAINER_ID, fragment)
            .commit()
    }

    private fun showFallbackUI(userType: String) {
        val container = android.widget.LinearLayout(requireContext()).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            setBackgroundColor(android.graphics.Color.parseColor("#1976D2"))
            setPadding(60, 60, 60, 60)
        }

        val title = android.widget.TextView(requireContext()).apply {
            text = "Video Call"
            textSize = 24f
            setTextColor(android.graphics.Color.WHITE)
            gravity = android.view.Gravity.CENTER
            setPadding(0, 0, 0, 40)
        }

        val info = android.widget.TextView(requireContext()).apply {
            text = "Connected to Room:\n${roomId ?: "N/A"}\n\nUser: ${userName ?: "User"}"
            textSize = 16f
            setTextColor(android.graphics.Color.WHITE)
            gravity = android.view.Gravity.CENTER
            setLineSpacing(8f, 1f)
            setPadding(0, 0, 0, 60)
        }

        val btnEnd = com.google.android.material.button.MaterialButton(requireContext()).apply {
            text = "End Call"
            setBackgroundColor(android.graphics.Color.RED)
            setTextColor(android.graphics.Color.WHITE)
            setOnClickListener { handleLeaveSession(userType) }
        }

        container.addView(title)
        container.addView(info)
        container.addView(btnEnd)

        (view as FrameLayout).removeAllViews()
        (view as FrameLayout).addView(container)
    }

    private fun fetchSessionAndJoin(userType: String) {
        val bId = bookingId ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val apiService = com.simats.ASPIREBRIDGE.data.network.RetrofitInstance.getClient(requireContext())
                val response = apiService.getSessionByBooking(bId)
                if (response.isSuccessful) {
                    val body = response.body()
                    val session = body?.get("session") as? Map<*, *>
                    sessionId = session?.get("_id") as? String
                    
                    sessionId?.let { sId ->
                        apiService.joinSession(sId, mapOf("userType" to userType))
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("VideoCall", "Session sync error: ${e.message}")
            }
        }
    }

    private fun handleLeaveSession(userType: String) {
        if (!isAdded || activity == null) return

        val sId = sessionId 
        if (sId == null) {
            parentFragmentManager.popBackStack()
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val apiService = com.simats.ASPIREBRIDGE.data.network.RetrofitInstance.getClient(requireContext())
                apiService.leaveSession(sId, mapOf("userType" to userType))
                
                if (isAdded && !parentFragmentManager.isStateSaved) {
                    val dialog = FeedbackDialogFragment.newInstance(sId, mentorName ?: "Mentor")
                    dialog.setOnSuccessListener {
                        parentFragmentManager.popBackStack()
                    }
                    dialog.show(parentFragmentManager, "feedback")
                } else {
                    parentFragmentManager.popBackStack()
                }
            } catch (e: Exception) {
                if (isAdded) parentFragmentManager.popBackStack()
            }
        }
    }

    companion object {
        fun newInstance(roomId: String, userId: String, userName: String, bookingId: String? = null, mentorName: String? = null) = 
            VideoCallFragment().apply {
                arguments = Bundle().apply {
                    putString("roomId", roomId)
                    putString("userId", userId)
                    putString("userName", userName)
                    putString("bookingId", bookingId)
                    putString("mentorName", mentorName)
                }
            }
    }
}
