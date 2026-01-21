package com.simats.ASPIREBRIDGE.ui.dashboard

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.ASPIREBRIDGE.R

class AdminUserAdapter(
    private val users: List<Map<String, Any>>,
    private val onApprove: (String) -> Unit,
    private val onReject: (String) -> Unit,
    private val onViewDocument: (String) -> Unit
) : RecyclerView.Adapter<AdminUserAdapter.UserViewHolder>() {

    class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvUserName)
        val tvEmail: TextView = view.findViewById(R.id.tvUserEmail)
        val tvType: TextView = view.findViewById(R.id.tvUserType)
        val btnApprove: Button = view.findViewById(R.id.btnApprove)
        val btnReject: Button = view.findViewById(R.id.btnReject)
        val btnViewDocument: Button = view.findViewById(R.id.btnViewDocument)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_admin_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        holder.tvName.text = user["name"]?.toString() ?: "Unnamed"
        holder.tvEmail.text = user["email"]?.toString() ?: "No Email"
        holder.tvType.text = user["userType"]?.toString()?.capitalize() ?: "Aspirant"

        val status = user["approvalStatus"]?.toString()
        if (status == "pending") {
            holder.btnApprove.visibility = View.VISIBLE
            holder.btnReject.visibility = View.VISIBLE
        } else {
            holder.btnApprove.visibility = View.GONE
            holder.btnReject.visibility = View.GONE
        }

        val docUrl = user["documentUrl"]?.toString()
        if (!docUrl.isNullOrEmpty()) {
            holder.btnViewDocument.visibility = View.VISIBLE
            holder.btnViewDocument.setOnClickListener { onViewDocument(docUrl) }
        } else {
             holder.btnViewDocument.visibility = View.GONE
        }

        val userId = user["_id"]?.toString() ?: ""
        holder.btnApprove.setOnClickListener { onApprove(userId) }
        holder.btnReject.setOnClickListener { onReject(userId) }
    }

    override fun getItemCount() = users.size
}
