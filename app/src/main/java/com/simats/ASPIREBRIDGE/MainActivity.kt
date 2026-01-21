package com.simats.ASPIREBRIDGE

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import com.razorpay.Checkout
import com.razorpay.PaymentResultListener
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance

class MainActivity : AppCompatActivity(), PaymentResultListener {
    
    // Store callback reference for payment fragments
    private var paymentCallback: PaymentResultListener? = null
    
    fun setPaymentCallback(callback: PaymentResultListener?) {
        paymentCallback = callback
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Retrofit
        RetrofitInstance.init(this)
        
        // Preload Razorpay Checkout
        Checkout.preload(applicationContext)
        
        // Enable edge-to-edge display
        enableEdgeToEdge()
        
        // Set content view
        setContentView(R.layout.activity_main)
        
        // Apply window insets to main container (without blocking touch events)
        val mainContainer = findViewById<androidx.constraintlayout.widget.ConstraintLayout>(R.id.main)
        if (mainContainer != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainContainer) { v, insets ->
                // Don't apply any padding - let fragments handle their own insets
                insets
            }
        }
    }
    
    override fun onPaymentSuccess(razorpayPaymentID: String) {
        android.util.Log.d("MainActivity", "🎯 onPaymentSuccess received: $razorpayPaymentID")
        
        if (paymentCallback != null) {
            android.util.Log.d("MainActivity", "✅ Forwarding to registered callback")
            paymentCallback?.onPaymentSuccess(razorpayPaymentID)
        } else {
            android.util.Log.w("MainActivity", "⚠️ Callback was null, attempting to find fragment...")
            val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
            val currentFragment = navHostFragment?.childFragmentManager?.fragments?.firstOrNull { it is PaymentResultListener && it.isVisible }
            
            if (currentFragment is PaymentResultListener) {
                android.util.Log.d("MainActivity", "✅ Found active fragment listener: ${currentFragment.javaClass.simpleName}")
                currentFragment.onPaymentSuccess(razorpayPaymentID)
            } else {
                android.util.Log.e("MainActivity", "❌ No callback or listener fragment found!")
                Toast.makeText(this, "Payment Successful: $razorpayPaymentID", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    override fun onPaymentError(code: Int, response: String) {
        android.util.Log.d("MainActivity", "❌ onPaymentError received: $response")
        
        if (paymentCallback != null) {
            paymentCallback?.onPaymentError(code, response)
        } else {
            val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
            val currentFragment = navHostFragment?.childFragmentManager?.fragments?.firstOrNull { it is PaymentResultListener && it.isVisible }
            
            if (currentFragment is PaymentResultListener) {
                currentFragment.onPaymentError(code, response)
            } else {
                Toast.makeText(this, "Payment Failed: $response", Toast.LENGTH_LONG).show()
            }
        }
    }
}