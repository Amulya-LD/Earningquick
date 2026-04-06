package com.example.earningquick.adaptor

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.earningquick.databinding.HistoryItemBinding
import com.example.earningquick.model.HistoryModel

class HistoryAdapter : ListAdapter<HistoryModel, HistoryAdapter.HistoryViewHolder>(HistoryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = HistoryItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val historyItem = getItem(position)
        holder.bind(historyItem)
    }

    class HistoryViewHolder(private val binding: HistoryItemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(historyItem: HistoryModel) {
            binding.historyItemTitle.text = historyItem.title
            binding.historyItemTimestamp.text = historyItem.timestamp

            if (historyItem.isCredit) {
                binding.historyItemAmount.text = "+ " + historyItem.amount
                binding.historyItemAmount.setTextColor(Color.GREEN)
            } else {
                binding.historyItemAmount.text = "- " + historyItem.amount
                binding.historyItemAmount.setTextColor(Color.RED)
            }
        }
    }

    class HistoryDiffCallback : DiffUtil.ItemCallback<HistoryModel>() {
        override fun areItemsTheSame(oldItem: HistoryModel, newItem: HistoryModel): Boolean {
            return oldItem.timestamp == newItem.timestamp
        }

        override fun areContentsTheSame(oldItem: HistoryModel, newItem: HistoryModel): Boolean {
            return oldItem == newItem
        }
    }
}
