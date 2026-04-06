package com.example.earningquick.adaptor

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.earningquick.R
import com.example.earningquick.databinding.CategoryItemBinding
import com.example.earningquick.model.CategoryModel

class CategoryAdapter(
    private val onCategoryClick: (CategoryModel) -> Unit
) :
    ListAdapter<CategoryModel, CategoryAdapter.CategoryViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = CategoryItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CategoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = getItem(position)

        val placeholder = when (category.categoryName) {
            "Computer Science"-> R.drawable.computer
            "Mathematics" -> R.drawable.mathematician
            "History" -> R.drawable.history
            else -> R.drawable.science
        }

        Glide.with(holder.binding.root.context)
            .load(category.image)
            .placeholder(placeholder)
            .error(placeholder)
            .into(holder.binding.categoryImage)
        holder.binding.categoryName.text = category.categoryName
        
        // Set the click listener ONLY on the image
        holder.binding.categoryImage.setOnClickListener {
            onCategoryClick(category)
        }
    }

    class CategoryViewHolder(val binding: CategoryItemBinding) : RecyclerView.ViewHolder(binding.root)

    private class DiffCallback : DiffUtil.ItemCallback<CategoryModel>() {
        override fun areItemsTheSame(oldItem: CategoryModel, newItem: CategoryModel):
                Boolean = oldItem.categoryName == newItem.categoryName

        override fun areContentsTheSame(oldItem: CategoryModel, newItem: CategoryModel):
                Boolean = oldItem == newItem
    }
}