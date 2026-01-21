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
import com.simats.ASPIREBRIDGE.databinding.FragmentResourcesBinding
import kotlinx.coroutines.launch

class ResourcesFragment : Fragment() {
    private var _binding: FragmentResourcesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentResourcesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = GeneralListAdapter(emptyList()) { 
             Toast.makeText(context, "Opening resource: ${it["title"]}", Toast.LENGTH_SHORT).show()
        }
        binding.rvResources.layoutManager = LinearLayoutManager(context)
        binding.rvResources.adapter = adapter

        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getAllResources()
                if (response.isSuccessful) {
                    val res = response.body()?.get("resources") as? List<Map<String, Any>>
                    adapter.updateData(res ?: emptyList())
                }
            } catch (e: Exception) {}
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
