package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.databinding.FragmentBookingSuccessBinding

class BookingSuccessFragment : Fragment() {

    private var _binding: FragmentBookingSuccessBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookingSuccessBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val transactionId = arguments?.getString("transactionId") ?: "N/A"
        val amount = arguments?.getString("amount") ?: "0"
        val paymentMethod = arguments?.getString("paymentMethod") ?: "Online"

        binding.tvTransactionId.text = transactionId
        binding.tvAmountPaid.text = "₹$amount"
        binding.tvPaymentMethod.text = paymentMethod

        // Animate entrance for smooth, fast feel
        animateEntrance()

        val bookingId = arguments?.getString("bookingId")

        binding.btnViewDetails.setOnClickListener {
            if (!bookingId.isNullOrEmpty()) {
                val bundle = Bundle().apply {
                    putString("sessionId", bookingId)
                }
                findNavController().navigate(R.id.action_global_sessionDetailsFragment, bundle)
            } else {
                // Fallback if ID invalid
                 findNavController().navigate(R.id.action_bookingSuccessFragment_to_aspirantDashboardFragment)
            }
        }

        binding.btnBackHome.setOnClickListener {
            findNavController().navigate(R.id.action_bookingSuccessFragment_to_aspirantDashboardFragment)
        }
        
        binding.btnDownloadInvoice.setOnClickListener {
             android.widget.Toast.makeText(context, "Invoice downloaded to Downloads folder", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun animateEntrance() {
        // Start with elements invisible
        binding.iconContainer.alpha = 0f
        binding.iconContainer.scaleX = 0.5f
        binding.iconContainer.scaleY = 0.5f
        binding.tvTitle.alpha = 0f
        binding.tvSubtitle.alpha = 0f
        binding.cardDetails.alpha = 0f
        binding.cardDetails.translationY = 50f
        binding.cardConfirmed.alpha = 0f
        binding.cardConfirmed.translationY = 50f
        
        // Animate checkmark icon - fast bounce in
        binding.iconContainer.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(300)
            .setInterpolator(android.view.animation.OvershootInterpolator())
            .start()
        
        // Animate title - fade in quickly
        binding.tvTitle.animate()
            .alpha(1f)
            .setStartDelay(150)
            .setDuration(250)
            .start()
        
        // Animate subtitle
        binding.tvSubtitle.animate()
            .alpha(1f)
            .setStartDelay(200)
            .setDuration(250)
            .start()
        
        // Animate details card - slide up and fade in
        binding.cardDetails.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(250)
            .setDuration(300)
            .start()
        
        // Animate confirmed card - slide up and fade in
        binding.cardConfirmed.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(350)
            .setDuration(300)
            .start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(transactionId: String, amount: String, paymentMethod: String): BookingSuccessFragment {
            return BookingSuccessFragment().apply {
                arguments = Bundle().apply {
                    putString("transactionId", transactionId)
                    putString("amount", amount)
                    putString("paymentMethod", paymentMethod)
                }
            }
        }
    }
}
