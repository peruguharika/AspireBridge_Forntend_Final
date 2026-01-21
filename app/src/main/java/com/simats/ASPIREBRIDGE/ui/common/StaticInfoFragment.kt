package com.simats.ASPIREBRIDGE.ui.common

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.simats.ASPIREBRIDGE.databinding.FragmentStaticInfoBinding

class StaticInfoFragment : Fragment() {

    private var _binding: FragmentStaticInfoBinding? = null
    private val binding get() = _binding!!
    private var pageType: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            pageType = it.getString("pageType")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStaticInfoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val (title, content) = when (pageType) {
            "contact" -> "Contact Us" to "Email: support@mentorconnect.com\nPhone: +91 9876543210\nAddress: Chennai, India"
            "faq" -> "Frequently Asked Questions" to "Q: How do I book?\nA: Search for a mentor and click book.\n\nQ: Refunds?\nA: See Refund Policy."
            "help" -> "Help Center" to "Need help? Reach out to us via Contact Us or read our FAQs."
            "privacy" -> "Privacy Policy" to "We value your privacy. Your data is safe with us..."
            "terms" -> "Terms of Service" to "By using this app, you agree to..."
            "refund" -> "Refund Policy" to "Refunds are processed within 5-7 business days..."
            else -> "Information" to "Content not found."
        }
        
        binding.tvTitle.text = title
        binding.tvContent.text = content
        
        binding.toolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(pageType: String) = StaticInfoFragment().apply {
            arguments = Bundle().apply {
                putString("pageType", pageType)
            }
        }
    }
}
