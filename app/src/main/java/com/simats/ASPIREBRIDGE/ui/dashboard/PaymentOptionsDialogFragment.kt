package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.simats.ASPIREBRIDGE.R

class PaymentOptionsDialogFragment : BottomSheetDialogFragment() {

    private var amount: Int = 500
    private var walletBalance: Double = 0.0
    private var onPaymentSelected: ((String) -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.dialog_payment_options, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        amount = arguments?.getInt("amount", 500) ?: 500
        walletBalance = arguments?.getDouble("walletBalance", 0.0) ?: 0.0

        // Update amount display
        view.findViewById<android.widget.TextView>(R.id.tvPaymentAmount).text = 
            "Amount Payable: ₹$amount.00"
            
        // Wallet Balance Display
        val tvBalance = view.findViewById<android.widget.TextView>(R.id.tvWalletBalance)
        tvBalance.text = "Balance: ₹$walletBalance"
        
        val optionWallet = view.findViewById<View>(R.id.optionWallet)
        val rbWallet = view.findViewById<android.widget.RadioButton>(R.id.rbWallet)
        val cardWallet = view.findViewById<androidx.cardview.widget.CardView>(R.id.cardWallet)
        
        // Disable wallet if insufficient funds
        if (walletBalance < amount) {
            rbWallet.isEnabled = false
            optionWallet.alpha = 0.5f
            optionWallet.setOnClickListener {
                Toast.makeText(context, "Insufficient wallet balance", Toast.LENGTH_SHORT).show()
            }
            tvBalance.setTextColor(android.graphics.Color.RED)
            tvBalance.text = "Balance: ₹$walletBalance (Low Balance)"
        }

        // Radio button references
        val rbPhonePe = view.findViewById<android.widget.RadioButton>(R.id.rbPhonePe)
        val rbGPay = view.findViewById<android.widget.RadioButton>(R.id.rbGPay)
        val rbPaytm = view.findViewById<android.widget.RadioButton>(R.id.rbPaytm)
        val rbCard = view.findViewById<android.widget.RadioButton>(R.id.rbCard)

        val allRadios = listOf(rbPhonePe, rbGPay, rbPaytm, rbCard, rbWallet)

        // Click handlers for options
        view.findViewById<View>(R.id.optionPhonePe).setOnClickListener {
            selectRadio(rbPhonePe, allRadios)
        }
        view.findViewById<View>(R.id.optionGPay).setOnClickListener {
            selectRadio(rbGPay, allRadios)
        }
        view.findViewById<View>(R.id.optionPaytm).setOnClickListener {
            selectRadio(rbPaytm, allRadios)
        }
        view.findViewById<View>(R.id.optionCard).setOnClickListener {
            selectRadio(rbCard, allRadios)
        }
        
        if (walletBalance >= amount) {
            optionWallet.setOnClickListener {
               selectRadio(rbWallet, allRadios)
            }
        }

        // Radio click listeners
        rbPhonePe.setOnClickListener { selectRadio(rbPhonePe, allRadios) }
        rbGPay.setOnClickListener { selectRadio(rbGPay, allRadios) }
        rbPaytm.setOnClickListener { selectRadio(rbPaytm, allRadios) }
        rbCard.setOnClickListener { selectRadio(rbCard, allRadios) }
        if (walletBalance >= amount) {
            rbWallet.setOnClickListener { selectRadio(rbWallet, allRadios) }
        }

        // Pay button
        view.findViewById<android.widget.Button>(R.id.btnConfirmPayment).setOnClickListener {
            val selectedMethod = when {
                rbPhonePe.isChecked -> "PhonePe"
                rbGPay.isChecked -> "GPay"
                rbPaytm.isChecked -> "Paytm"
                rbCard.isChecked -> "Card"
                rbWallet.isChecked -> "Wallet"
                else -> null
            }

            if (selectedMethod == null) {
                Toast.makeText(context, "Please select a payment method", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            onPaymentSelected?.invoke(selectedMethod)
            dismiss()
        }
    }

    private fun selectRadio(selected: android.widget.RadioButton, all: List<android.widget.RadioButton>) {
        all.forEach { it.isChecked = false }
        selected.isChecked = true
    }

    fun setOnPaymentSelectedListener(listener: (String) -> Unit) {
        onPaymentSelected = listener
    }

    companion object {
        fun newInstance(amount: Int, walletBalance: Double = 0.0): PaymentOptionsDialogFragment {
            return PaymentOptionsDialogFragment().apply {
                arguments = Bundle().apply {
                    putInt("amount", amount)
                    putDouble("walletBalance", walletBalance)
                }
            }
        }
    }
}
