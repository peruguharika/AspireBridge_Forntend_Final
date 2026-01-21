package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.razorpay.Checkout
import com.razorpay.PaymentResultListener
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentWalletBinding
import com.simats.ASPIREBRIDGE.utils.SessionManager
import kotlinx.coroutines.launch
import org.json.JSONObject
import com.simats.ASPIREBRIDGE.data.model.*
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*
import com.simats.ASPIREBRIDGE.MainActivity

class WalletFragment : Fragment(), PaymentResultListener {

    private var _binding: FragmentWalletBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private var currentOrderId: String? = null
    private val ADD_MONEY_AMOUNT = 500L

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWalletBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvTransactions.layoutManager = LinearLayoutManager(context)
        
        val user = sessionManager.getUser()
        if (user?.getUserTypeNormalized() == "achiever") {
            binding.btnWithdraw.visibility = View.VISIBLE
            binding.btnBankDetails.visibility = View.VISIBLE
            fetchEarnings()
        } else {
            binding.btnAddMoney.visibility = View.VISIBLE
            fetchWallet()
        }

        binding.btnWithdraw.setOnClickListener {
             WithdrawalDialogFragment().show(parentFragmentManager, "withdrawal")
        }

        binding.btnBankDetails.setOnClickListener {
             BankDetailsDialogFragment().show(parentFragmentManager, "bank_details")
        }

        binding.btnAddMoney.setOnClickListener {
            initiateAddMoney()
        }
        
        binding.btnHistory.setOnClickListener {
            // Already showing recent on list, maybe filters later
            Toast.makeText(context, "Showing Recent Transactions", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchEarnings() {
        val user = sessionManager.getUser() ?: return
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getMentorEarnings(user.getUserId())
                if (response.isSuccessful && response.body()?.success == true) {
                    val earnings = response.body()?.earnings
                    binding.tvBalance.text = "₹${earnings?.totalEarnings ?: 0}.00"
                    // Transactions for mentors might be different, 
                    // ideally they have a wallet too.
                    fetchWallet() // Attempt to fetch wallet for transactions
                }
            } catch (e: Exception) {}
        }
    }

    override fun onResume() {
        super.onResume()
        // Register this fragment as the payment callback
        (activity as? com.simats.ASPIREBRIDGE.MainActivity)?.setPaymentCallback(this)
    }
    
    override fun onPause() {
        super.onPause()
        // Unregister callback when fragment is paused
        (activity as? com.simats.ASPIREBRIDGE.MainActivity)?.setPaymentCallback(null)
    }

    private fun fetchWallet() {
        val user = sessionManager.getUser() ?: return
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getWallet(user.getUserId())
                if (response.isSuccessful && response.body()?.success == true) {
                    val wallet = response.body()?.wallet
                    val balance = wallet?.availableBalance ?: wallet?.balance ?: 0.0
                    binding.tvBalance.text = "₹$balance"
                    
                    val transactions = wallet?.transactions ?: emptyList()
                    setupTransactionsList(transactions)
                }
            } catch (e: Exception) {}
        }
    }

    private fun setupTransactionsList(transactions: List<Map<String, Any>>) {
        binding.rvTransactions.adapter = object : RecyclerView.Adapter<TransViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
                TransViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_transaction, parent, false))

            override fun onBindViewHolder(holder: TransViewHolder, position: Int) {
                val trans = transactions[position]
                val type = trans["type"]?.toString() ?: "credit"
                val amount = trans["amount"]?.toString() ?: "0"
                
                holder.tvDesc.text = trans["description"]?.toString() ?: "Transaction"
                
                val dateStr = trans["createdAt"]?.toString() ?: trans["timestamp"]?.toString() ?: ""
                holder.tvDate.text = formatTransactionDate(dateStr)

                if (type == "credit") {
                    holder.tvAmount.text = "+₹$amount"
                    holder.tvAmount.setTextColor(ContextCompat.getColor(requireContext(), R.color.green_primary))
                    holder.ivIcon.setImageResource(android.R.drawable.stat_sys_download_done)
                    holder.ivIcon.imageTintList = android.content.res.ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.green_primary))
                } else {
                    holder.tvAmount.text = "-₹$amount"
                    holder.tvAmount.setTextColor(ContextCompat.getColor(requireContext(), R.color.red_primary))
                    holder.ivIcon.setImageResource(android.R.drawable.stat_sys_upload_done)
                    holder.ivIcon.imageTintList = android.content.res.ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.red_primary))
                }
            }

            override fun getItemCount() = transactions.size
        }
    }

    private fun formatTransactionDate(dateStr: String): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val date = sdf.parse(dateStr)
            SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(date!!)
        } catch (e: Exception) {
            dateStr.take(10)
        }
    }

    class TransViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val tvDesc: TextView = v.findViewById(R.id.tvTransDesc)
        val tvDate: TextView = v.findViewById(R.id.tvTransDate)
        val tvAmount: TextView = v.findViewById(R.id.tvTransAmount)
        val ivIcon: android.widget.ImageView = v.findViewById(R.id.ivTransIcon)
    }
    
    // ... rest of Razorpay code ...

    private fun initiateAddMoney() {
        // Show amount selection dialog first
        val amountDialog = AmountSelectionDialog.newInstance()
        amountDialog.setOnAmountSelectedListener { selectedAmount ->
            // User selected amount, now proceed with payment
            proceedWithPayment(selectedAmount)
        }
        amountDialog.show(parentFragmentManager, "amount_selection")
    }
    
    private fun proceedWithPayment(amount: Int) {
        val user = sessionManager.getUser()

        // Show loading
        binding.progressBar.visibility = View.VISIBLE
        binding.btnAddMoney.isEnabled = false

        // 1. Create Order on Backend first
        lifecycleScope.launch {
            try {
                val orderRequest = CreateOrderRequest(
                    amount = amount.toLong(),
                    type = "wallet_topup"
                )
                
                RetrofitInstance.init(requireContext())
                val response = RetrofitInstance.api.createOrder(orderRequest)
                
                binding.progressBar.visibility = View.GONE
                binding.btnAddMoney.isEnabled = true

                if (response.isSuccessful && response.body()?.success == true) {
                    currentOrderId = response.body()?.orderId
                    android.util.Log.d("WalletFragment", "Order Created: $currentOrderId for amount: $amount")
                    
                    if (currentOrderId == null) {
                        Toast.makeText(context, "Backend Error: Order ID is null", Toast.LENGTH_SHORT).show()
                        return@launch
                    }

                    // 2. Show Mock Payment Dialog with selected amount
                    val mockDialog = MockPaymentDialog.newInstance(amount)
                    mockDialog.setPaymentCallbacks(
                        onSuccess = { paymentId ->
                            android.util.Log.d("WalletFragment", "Mock payment success: $paymentId")
                            addMoneyToWallet(paymentId, amount.toLong())
                        },
                        onFailure = { error ->
                            android.util.Log.e("WalletFragment", "Mock payment failed: $error")
                            Toast.makeText(context, "Payment cancelled", Toast.LENGTH_SHORT).show()
                        }
                    )
                    mockDialog.show(parentFragmentManager, "mock_payment")
                } else {
                    val errorMsg = response.body()?.message ?: response.message()
                    Toast.makeText(context, "Backend Error: $errorMsg", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                binding.progressBar.visibility = View.GONE
                binding.btnAddMoney.isEnabled = true
                Toast.makeText(context, "Network Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun showMockAddMoneyDialog() {
        val dialog = PaymentOptionsDialogFragment.newInstance(500)
        dialog.setOnPaymentSelectedListener { paymentMethod ->
            android.widget.Toast.makeText(context, "Processing $paymentMethod payment...", android.widget.Toast.LENGTH_SHORT).show()
            val mockPaymentId = "mock_${paymentMethod.lowercase()}_${System.currentTimeMillis()}"
            onPaymentSuccess(mockPaymentId)
        }
        dialog.show(parentFragmentManager, "payment_options")
    }

    override fun onPaymentSuccess(paymentId: String) {
        Toast.makeText(context, "Processing payment...", Toast.LENGTH_SHORT).show()
        addMoneyToWallet(paymentId, ADD_MONEY_AMOUNT)
    }
    
    private fun addMoneyToWallet(paymentId: String, amount: Long) {
        val user = sessionManager.getUser() ?: return
        
        lifecycleScope.launch {
            try {
                RetrofitInstance.init(requireContext())
                
                val request = TopupRequest(
                    paymentId = paymentId,
                    orderId = currentOrderId ?: "",
                    userId = user.getUserId(),
                    amount = amount
                )
                
                // Use the specialized TOPUP endpoint
                val response = RetrofitInstance.api.topup(request)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(context, "₹$amount added to wallet! 🎉", Toast.LENGTH_LONG).show()
                    fetchWallet() // Refresh balance
                } else {
                    Toast.makeText(context, "Processing error. Please refresh.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Sync Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onPaymentError(code: Int, response: String?) {
        Toast.makeText(context, "Payment Failed: $response", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
