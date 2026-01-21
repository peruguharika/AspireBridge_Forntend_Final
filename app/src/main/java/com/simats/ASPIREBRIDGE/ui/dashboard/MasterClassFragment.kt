package com.simats.ASPIREBRIDGE.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.ASPIREBRIDGE.data.network.RetrofitInstance
import com.simats.ASPIREBRIDGE.databinding.FragmentMasterClassBinding
import kotlinx.coroutines.launch

class MasterClassFragment : Fragment() {
    private var _binding: FragmentMasterClassBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMasterClassBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = GeneralListAdapter(emptyList()) { 
             Toast.makeText(context, "Joined Masterclass: ${it["title"]}", Toast.LENGTH_SHORT).show()
        }
        binding.rvMasterClasses.layoutManager = LinearLayoutManager(context)
        binding.rvMasterClasses.adapter = adapter

        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getAllMasterClasses()
                if (response.isSuccessful) {
                    val mc = response.body()?.get("masterclasses") as? List<Map<String, Any>>
                    adapter.updateData(mc ?: emptyList())
                }
            } catch (e: Exception) {}
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
