package com.simats.ASPIREBRIDGE.ui.dashboard

import android.app.Dialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.fragment.app.DialogFragment
import com.simats.ASPIREBRIDGE.R

class MockPaymentDialog : DialogFragment() {
    
    private var amount: Int = 0
    private var onPaymentSuccess: ((String) -> Unit)? = null
    private var onPaymentFailure: ((String) -> Unit)? = null
    private var selectedMethod: String = "UPI"
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, android.R.style.Theme_Material_Light_NoActionBar)
        amount = arguments?.getInt("amount") ?: 0
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_mock_payment, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val tvAmount = view.findViewById<TextView>(R.id.tvPaymentAmount)
        val tvTransactionId = view.findViewById<TextView>(R.id.tvTransactionId)
        val btnPay = view.findViewById<Button>(R.id.btnMockPay)
        val btnCancel = view.findViewById<Button>(R.id.btnMockCancel)
        
        // Payment method cards
        val cardCreditCard = view.findViewById<CardView>(R.id.cardCreditCard)
        val cardDebitCard = view.findViewById<CardView>(R.id.cardDebitCard)
        val cardUPI = view.findViewById<CardView>(R.id.cardUPI)
        val cardNetBanking = view.findViewById<CardView>(R.id.cardNetBanking)
        val cardWallets = view.findViewById<CardView>(R.id.cardWallets)
        
        tvAmount.text = "₹$amount"
        tvTransactionId.text = "Tr ID: ${System.currentTimeMillis()}"
        
        // Card selection handlers
        cardCreditCard.setOnClickListener {
            selectedMethod = "Credit Card"
            highlightCard(it as CardView, listOf(cardDebitCard, cardUPI, cardNetBanking, cardWallets))
        }
        
        cardDebitCard.setOnClickListener {
            selectedMethod = "Debit Card"
            highlightCard(it as CardView, listOf(cardCreditCard, cardUPI, cardNetBanking, cardWallets))
        }
        
        cardUPI.setOnClickListener {
            selectedMethod = "UPI"
            highlightCard(it as CardView, listOf(cardCreditCard, cardDebitCard, cardNetBanking, cardWallets))
        }
        
        cardNetBanking.setOnClickListener {
            selectedMethod = "NetBanking"
            highlightCard(it as CardView, listOf(cardCreditCard, cardDebitCard, cardUPI, cardWallets))
        }
        
        cardWallets.setOnClickListener {
            selectedMethod = "Wallets"
            highlightCard(it as CardView, listOf(cardCreditCard, cardDebitCard, cardUPI, cardNetBanking))
        }
        
        // Default selection
        highlightCard(cardUPI, listOf(cardCreditCard, cardDebitCard, cardNetBanking, cardWallets))
        
        btnPay.setOnClickListener {
            btnPay.isEnabled = false
            btnPay.text = "Processing..."
            
            // Simulate payment processing
            Handler(Looper.getMainLooper()).postDelayed({
                val paymentId = "MOCK_PAY_${System.currentTimeMillis()}"
                onPaymentSuccess?.invoke(paymentId)
                dismiss()
            }, 1500)
        }
        
        btnCancel.setOnClickListener {
            onPaymentFailure?.invoke("Payment cancelled by user")
            dismiss()
        }
    }
    
    private fun highlightCard(selected: CardView, others: List<CardView>) {
        selected.setCardBackgroundColor(resources.getColor(android.R.color.holo_blue_light, null))
        others.forEach { it.setCardBackgroundColor(resources.getColor(android.R.color.white, null)) }
    }
    
    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    }
    
    fun setPaymentCallbacks(
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        this.onPaymentSuccess = onSuccess
        this.onPaymentFailure = onFailure
    }
    
    companion object {
        fun newInstance(amount: Int): MockPaymentDialog {
            return MockPaymentDialog().apply {
                arguments = Bundle().apply {
                    putInt("amount", amount)
                }
            }
        }
    }
}
