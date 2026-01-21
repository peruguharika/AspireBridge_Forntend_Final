package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.razorpay.Checkout
import com.razorpay.PaymentResultListener
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentPaymentBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch
import org.json.JSONObject
import com.simats.ASPIREBRIDGE.data.model.*

class PaymentFragment : Fragment(), PaymentResultListener {

    private var _binding: FragmentPaymentBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    
    private var mentorId: String? = null
    private var mentorName: String? = null
    private var currentOrderId: String? = null
    private var amount: Int = 0
    private var date: String? = null
    private var startTime: String? = null
    private var duration: Int = 60

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            mentorId = it.getString("mentorId")
            mentorName = it.getString("mentorName")
            amount = it.getInt("amount")
            date = it.getString("date")
            startTime = it.getString("startTime")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPaymentBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }


    private var progressDialog: android.app.ProgressDialog? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize Retrofit
        RetrofitInstance.init(requireContext())
        
        // Preload Checkout for Razorpay
        Checkout.preload(requireContext().applicationContext)

        progressDialog = android.app.ProgressDialog(context)
        progressDialog?.setMessage("Processing Payment...")
        progressDialog?.setCancelable(false)

        binding.tvAmount.text = "₹$amount.00"
        binding.tvTotal.text = "₹$amount.00"
        
        val formattedDate = formatDateForDisplay(date ?: "")
        binding.tvDateTime.text = "Date: $formattedDate | Time: $startTime"
        binding.tvMentorName.text = "Mentor ID: $mentorId"
        
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
        
        binding.btnPay.setOnClickListener {
            initiatePayment()
        }
    }

    
    override fun onResume() {
        super.onResume()
        (activity as? com.simats.ASPIREBRIDGE.MainActivity)?.setPaymentCallback(this)
    }
    
    private fun formatDateForDisplay(dateString: String): String {
        return try {
            if (dateString.contains("T")) {
                val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault())
                val outputFormat = java.text.SimpleDateFormat("EEE, dd MMM yyyy", java.util.Locale.getDefault())
                val parsedDate = inputFormat.parse(dateString)
                outputFormat.format(parsedDate!!)
            } else if (dateString.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                val outputFormat = java.text.SimpleDateFormat("EEE, dd MMM yyyy", java.util.Locale.getDefault())
                val parsedDate = inputFormat.parse(dateString)
                outputFormat.format(parsedDate!!)
            } else {
                dateString
            }
        } catch (e: Exception) {
            dateString
        }
    }

    private fun initiatePayment() {
        val user = sessionManager.getUser()
        progressDialog?.show()

        lifecycleScope.launch {
            try {
                val orderRequest = CreateOrderRequest(
                    amount = amount.toLong(),
                    type = "session",
                    mentorId = mentorId ?: ""
                )
                
                RetrofitInstance.init(requireContext())
                val response = RetrofitInstance.api.createOrder(orderRequest)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val orderId = response.body()?.orderId ?: ""
                    currentOrderId = orderId
                    progressDialog?.dismiss()
                    startRazorpayPayment(orderId)
                } else {
                    progressDialog?.dismiss()
                    val errorMsg = response.errorBody()?.string() ?: "Failed to create order"
                    Toast.makeText(requireContext(), "Backend Error: $errorMsg", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                progressDialog?.dismiss()
                Toast.makeText(requireContext(), "Network Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun startRazorpayPayment(orderId: String) {
        val activity: android.app.Activity = requireActivity()
        val keyId = com.simats.ASPIREBRIDGE.utils.AppConfig.RAZORPAY_KEY_ID
        
        if (keyId.isEmpty()) {
            Toast.makeText(context, "Error: Payment Key is missing", Toast.LENGTH_LONG).show()
            return
        }

        val co = Checkout()
        co.setKeyID(keyId)
        
        try {
            val options = JSONObject()
            options.put("name", "AspireBridge")
            options.put("description", "Session with ${mentorName ?: "Mentor"}")
            options.put("theme.color", "#2563EB")
            options.put("currency", "INR")
            options.put("amount", (amount * 100).toString()) 
            options.put("order_id", orderId)
            
            val user = sessionManager.getUser()
             // Use Razorpay Test Credentials to ensure Test Mode UI appears correctly
            options.put("prefill.email", "void@razorpay.com") 
            options.put("prefill.contact", "9999999999") 
            
            // Standard config for UPI
            val notes = JSONObject()
            notes.put("booking_type", "session")
            options.put("notes", notes)
            
            // FORCE ENABLE UPI
            val methods = JSONObject()
            methods.put("upi", true)
            methods.put("card", true)
            methods.put("netbanking", true)
            methods.put("wallet", true)
            
            // This is the correct way to pass method preferences if supported/needed
            options.put("method", methods) 

            options.put("upi_link", true)
            options.put("send_sms_hash", true)
            
            val retryObj = JSONObject()
            retryObj.put("enabled", true)
            retryObj.put("max_count", 4)
            options.put("retry", retryObj)

            if (!activity.isFinishing && !activity.isDestroyed) {
                co.open(activity, options)
            } else {
                 android.util.Log.e("PaymentFragment", "Activity is finishing, cannot open Razorpay")
            }
        } catch (e: Exception) {
            Toast.makeText(activity, "Payment Init Failed: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }
    

    override fun onPaymentSuccess(razorpayPaymentID: String) {
        android.util.Log.d("PaymentFragment", "Success Callback Hit: $razorpayPaymentID")
        Toast.makeText(context, "Payment Processed. Verifying...", Toast.LENGTH_SHORT).show()
        createBookingOnServer(razorpayPaymentID, currentOrderId)
    }

    override fun onPaymentError(code: Int, response: String?) {
        android.util.Log.e("PaymentFragment", "Error Callback Hit: $code | $response")
        Toast.makeText(context, "Payment Failed/Cancelled: $response", Toast.LENGTH_SHORT).show()
    }

    private fun createBookingOnServer(paymentId: String, orderId: String?) {
        progressDialog?.setMessage("Confirming Booking...")
        progressDialog?.show()

        val user = sessionManager.getUser()
        if (user == null) {
            progressDialog?.dismiss()
            Toast.makeText(context, "Session expired. Please login again.", Toast.LENGTH_LONG).show()
            return
        }

        // --- DEBUG: LOGGING PARAMETERS ---
        android.util.Log.d("PaymentDebug", "--------------------------------------")
        android.util.Log.d("PaymentDebug", "AspirantID: ${user.getUserId()}")
        android.util.Log.d("PaymentDebug", "AchieverID (MentorID): $mentorId")
        android.util.Log.d("PaymentDebug", "PaymentID: $paymentId")
        android.util.Log.d("PaymentDebug", "--------------------------------------")
        
        lifecycleScope.launch {
            try {
                android.util.Log.d("PaymentDebug", "🚀 Calling createBooking API...")
                val response = RetrofitInstance.api.createBooking(com.simats.ASPIREBRIDGE.data.model.BookingRequest(
                    achieverId = mentorId ?: "",
                    aspirantId = user.getUserId(),
                    aspirantName = user.name ?: "Aspirant",
                    aspirantEmail = user.email ?: "",
                    mentorName = mentorName ?: "Mentor",
                    date = date ?: "",
                    time = startTime ?: "",
                    duration = duration,
                    amount = amount,
                    status = "confirmed",
                    paymentId = paymentId,
                    orderId = orderId, 
                    message = "Booking via App"
                ))
                
                progressDialog?.dismiss()
                android.util.Log.d("PaymentDebug", "📡 Response Code: ${response.code()}")
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val bookingId = response.body()?.booking?._id ?: ""
                    android.util.Log.d("PaymentDebug", "✅ Booking Confirmed by Server. ID: $bookingId")
                    
                    // Navigate to Booking Success Fragment
                    if (isAdded && view != null) {
                        try {
                            android.util.Log.d("PaymentDebug", "➡ Navigating to Success Fragment...")
                            val bundle = Bundle().apply {
                                putString("transactionId", paymentId)
                                putString("amount", amount.toString())
                                putString("paymentMethod", "Online")
                                putString("bookingId", bookingId)
                            }
                            
                            // Safe Navigation Check
                            val navController = findNavController()
                            if (navController.currentDestination?.id == R.id.paymentFragment) {
                                navController.navigate(R.id.action_paymentFragment_to_bookingSuccessFragment, bundle)
                            } else {
                                android.util.Log.w("PaymentDebug", "⚠️ Already navigated away from PaymentFragment")
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("PaymentFragment", "❌ Navigation Error", e)
                        }
                    } else {
                         android.util.Log.w("PaymentDebug", "⚠️ Fragment not added/view null, cannot navigate.")
                    }
                } else {
                     val errorBody = response.errorBody()?.string() ?: "Unknown error"
                     android.util.Log.e("PaymentDebug", "❌ Booking Confirmation Failed: $errorBody")
                     Toast.makeText(context, "Booking Confirmation Failed: ${response.message()}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                progressDialog?.dismiss()
                android.util.Log.e("PaymentDebug", "❌ Network/Server Error", e)
                Toast.makeText(context, "Confirmation Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        (activity as? com.simats.ASPIREBRIDGE.MainActivity)?.setPaymentCallback(null)
        progressDialog?.dismiss()
        _binding = null
    }

    companion object {
        fun newInstance(mentorId: String, mentorName: String, amount: Int, date: String, startTime: String) = PaymentFragment().apply {
            arguments = Bundle().apply {
                putString("mentorId", mentorId)
                putString("mentorName", mentorName)
                putInt("amount", amount)
                putString("date", date)
                putString("startTime", startTime)
            }
        }
    }
}
