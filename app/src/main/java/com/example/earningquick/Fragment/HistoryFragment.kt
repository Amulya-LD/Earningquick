package com.example.earningquick.Fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.earningquick.R
import com.example.earningquick.adaptor.HistoryAdapter
import com.example.earningquick.databinding.FragmentHistoryBinding
import com.example.earningquick.viewmodel.MainViewModel

class HistoryFragment : Fragment() {
    private val binding: FragmentHistoryBinding by lazy{
        FragmentHistoryBinding.inflate(layoutInflater)
    }
    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var adapter: HistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observe coin changes
        viewModel.coins.observe(viewLifecycleOwner) {
            binding.coin.text = it.toString()
        }

        // Navigate to Withdraw screen
        binding.coin.setOnClickListener {
            findNavController().navigate(R.id.action_global_withdrawFragment)
        }

        // Initialize adapter
        adapter = HistoryAdapter()
        binding.historyRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.historyRecyclerView.adapter = adapter
        binding.historyRecyclerView.setHasFixedSize(true)

        // Observe history changes from the ViewModel
        viewModel.history.observe(viewLifecycleOwner) {
            if (it != null) {
                adapter.submitList(it.toList())
            }
        }
    }
}