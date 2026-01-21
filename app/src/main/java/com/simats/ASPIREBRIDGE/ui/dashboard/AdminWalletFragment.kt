package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout
import com.simats.ASPIREBRIDGE.R
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentAdminWalletBinding
import kotlinx.coroutines.launch

class AdminWalletFragment : Fragment() {
    private var _binding: FragmentAdminWalletBinding? = null
    private val binding get() = _binding!!
    private var currentTab = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminWalletBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvAdminWallet.layoutManager = LinearLayoutManager(context)
        
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentTab = tab?.position ?: 0
                fetchData()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        fetchData()
    }

    private fun fetchData() {
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                if (currentTab == 0) {
                    val response = RetrofitInstance.api.getAdminWallets()
                    if (response.isSuccessful && response.body()?.get("success") == true) {
                        val wallets = response.body()?.get("wallets") as? List<Map<String, Any>> ?: emptyList()
                        setupWalletAdapter(wallets)
                    }
                } else {
                    val response = RetrofitInstance.api.getAdminWithdrawals()
                    if (response.isSuccessful && response.body()?.get("success") == true) {
                        val withdrawals = response.body()?.get("withdrawals") as? List<Map<String, Any>> ?: emptyList()
                        setupWithdrawalAdapter(withdrawals)
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun setupWalletAdapter(wallets: List<Map<String, Any>>) {
        binding.rvAdminWallet.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val v = LayoutInflater.from(parent.context).inflate(R.layout.item_admin_wallet, parent, false)
                return object : RecyclerView.ViewHolder(v) {}
            }
            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val wallet = wallets[position]
                val user = wallet["userId"] as? Map<*, *>
                holder.itemView.findViewById<TextView>(R.id.tvUserName).text = user?.get("name")?.toString() ?: "N/A"
                holder.itemView.findViewById<TextView>(R.id.tvUserEmail).text = user?.get("email")?.toString() ?: "N/A"
                holder.itemView.findViewById<TextView>(R.id.tvBalance).text = "₹${wallet["balance"] ?: 0}"
                holder.itemView.findViewById<TextView>(R.id.tvEarnings).text = "₹${wallet["totalEarnings"] ?: 0}"
            }
            override fun getItemCount() = wallets.size
        }
    }

    private fun setupWithdrawalAdapter(withdrawals: List<Map<String, Any>>) {
        binding.rvAdminWallet.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val v = LayoutInflater.from(parent.context).inflate(R.layout.item_admin_withdrawal, parent, false)
                return object : RecyclerView.ViewHolder(v) {}
            }
            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val withdrawal = withdrawals[position]
                val user = withdrawal["userId"] as? Map<*, *>
                val status = withdrawal["status"]?.toString() ?: "pending"

                holder.itemView.findViewById<TextView>(R.id.tvUserName).text = user?.get("name")?.toString() ?: "N/A"
                holder.itemView.findViewById<TextView>(R.id.tvAmount).text = "₹${withdrawal["amount"]}"
                holder.itemView.findViewById<TextView>(R.id.tvDate).text = "Requested: ${withdrawal["requestedAt"]?.toString()?.take(10)}"
                
                val bank = withdrawal["bankDetails"] as? Map<*, *>
                holder.itemView.findViewById<TextView>(R.id.tvBankInfo).text = 
                    "${bank?.get("bankName") ?: "Bank"} - ${bank?.get("accountNumber") ?: "N/A"}\nIFSC: ${bank?.get("ifscCode") ?: "N/A"}"

                val actions = holder.itemView.findViewById<View>(R.id.layoutActions)
                val statusText = holder.itemView.findViewById<TextView>(R.id.tvStatus)

                if (status == "pending") {
                    actions.visibility = View.VISIBLE
                    statusText.visibility = View.GONE
                } else {
                    actions.visibility = View.GONE
                    statusText.visibility = View.VISIBLE
                    statusText.text = "Status: ${status.replaceFirstChar { it.uppercase() }}"
                }

                holder.itemView.findViewById<View>(R.id.btnApprove).setOnClickListener {
                    showApproveDialog(withdrawal["_id"].toString())
                }
                holder.itemView.findViewById<View>(R.id.btnReject).setOnClickListener {
                    showRejectDialog(withdrawal["_id"].toString())
                }
            }
            override fun getItemCount() = withdrawals.size
        }
    }

    private fun showApproveDialog(id: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Approve Withdrawal")
            .setMessage("Are you sure you want to approve this withdrawal? This will initiate the payout process.")
            .setPositiveButton("Approve") { _, _ ->
                lifecycleScope.launch {
                    val response = RetrofitInstance.api.approveWithdrawal(id, mapOf("adminNotes" to "Approved by Admin"))
                    if (response.isSuccessful) {
                        Toast.makeText(context, "Withdrawal Approved", Toast.LENGTH_SHORT).show()
                        fetchData()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showRejectDialog(id: String) {
        val input = android.widget.EditText(context).apply { hint = "Reason for rejection" }
        AlertDialog.Builder(requireContext())
            .setTitle("Reject Withdrawal")
            .setView(input)
            .setPositiveButton("Reject") { _, _ ->
                val reason = input.text.toString()
                if (reason.isEmpty()) return@setPositiveButton
                lifecycleScope.launch {
                    val response = RetrofitInstance.api.rejectWithdrawal(id, mapOf("rejectionReason" to reason))
                    if (response.isSuccessful) {
                        Toast.makeText(context, "Withdrawal Rejected", Toast.LENGTH_SHORT).show()
                        fetchData()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
