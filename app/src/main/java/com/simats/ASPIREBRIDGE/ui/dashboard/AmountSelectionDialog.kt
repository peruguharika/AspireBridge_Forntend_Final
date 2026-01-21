package com.simats.ASPIREBRIDGE.ui.dashboard

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.simats.ASPIREBRIDGE.R

class AmountSelectionDialog : DialogFragment() {
    
    private var onAmountSelected: ((Int) -> Unit)? = null
    private var selectedAmount: Int = 500
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_amount_selection, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroupAmounts)
        val etCustomAmount = view.findViewById<EditText>(R.id.etCustomAmount)
        val btnProceed = view.findViewById<Button>(R.id.btnProceedPayment)
        val btnCancel = view.findViewById<Button>(R.id.btnCancelAmount)
        
        // Preset amount chips
        val chip100 = view.findViewById<Chip>(R.id.chip100)
        val chip500 = view.findViewById<Chip>(R.id.chip500)
        val chip1000 = view.findViewById<Chip>(R.id.chip1000)
        val chip2000 = view.findViewById<Chip>(R.id.chip2000)
        
        // Default selection
        chip500.isChecked = true
        
        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                etCustomAmount.setText("")
                when (checkedIds[0]) {
                    R.id.chip100 -> selectedAmount = 100
                    R.id.chip500 -> selectedAmount = 500
                    R.id.chip1000 -> selectedAmount = 1000
                    R.id.chip2000 -> selectedAmount = 2000
                }
            }
        }
        
        etCustomAmount.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                chipGroup.clearCheck()
            }
        }
        
        btnProceed.setOnClickListener {
            val customText = etCustomAmount.text.toString()
            val finalAmount = if (customText.isNotEmpty()) {
                customText.toIntOrNull() ?: 0
            } else {
                selectedAmount
            }
            
            if (finalAmount < 100) {
                Toast.makeText(context, "Minimum amount is ₹100", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            if (finalAmount > 50000) {
                Toast.makeText(context, "Maximum amount is ₹50,000", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            onAmountSelected?.invoke(finalAmount)
            dismiss()
        }
        
        btnCancel.setOnClickListener {
            dismiss()
        }
    }
    
    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
    
    fun setOnAmountSelectedListener(listener: (Int) -> Unit) {
        this.onAmountSelected = listener
    }
    
    companion object {
        fun newInstance(): AmountSelectionDialog {
            return AmountSelectionDialog()
        }
    }
}
