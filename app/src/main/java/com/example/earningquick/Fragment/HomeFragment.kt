package com.example.earningquick.Fragment

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.earningquick.QuizActivity
import com.example.earningquick.R
import com.example.earningquick.adaptor.CategoryAdapter
import com.example.earningquick.databinding.FragmentHomeBinding
import com.example.earningquick.model.CategoryModel
import com.example.earningquick.viewmodel.MainViewModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HomeFragment : Fragment() {
    private val binding: FragmentHomeBinding by lazy{
        FragmentHomeBinding.inflate(layoutInflater)
    }
    private val viewModel: MainViewModel by activityViewModels()
    private var categoryList = ArrayList<CategoryModel>()
    private lateinit var adapter: CategoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observe name changes
        viewModel.name.observe(viewLifecycleOwner) {
            binding.name.text = it
        }

        // Observe coin changes
        viewModel.coins.observe(viewLifecycleOwner) {
            binding.coin.text = it.toString()
        }

        // Navigate to Withdraw screen
        binding.coin.setOnClickListener {
            findNavController().navigate(R.id.action_global_withdrawFragment)
        }

        binding.catagoryrecycleview.layoutManager = GridLayoutManager(requireContext(), 2)
        adapter = CategoryAdapter { selectedCategory ->
            val intent = Intent(requireContext(), QuizActivity::class.java)
            intent.putExtra("categoryId", selectedCategory.id)
            intent.putExtra("categoryName", selectedCategory.categoryName)
            intent.putExtra("categoryTime", selectedCategory.time)
            intent.putParcelableArrayListExtra("questions", ArrayList(selectedCategory.questions))
            startActivity(intent)
        }
        binding.catagoryrecycleview.adapter = adapter
        binding.catagoryrecycleview.setHasFixedSize(true)

        // Fetch data from JSON
        loadCategoriesFromJson()

        // Add the search functionality
        binding.searchCategoryEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filter(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadCategoriesFromJson() {
        val json: String?
        try {
            val inputStream = requireContext().assets.open("categories.json")
            json = inputStream.bufferedReader().use { it.readText() }
            val typeToken = object : TypeToken<ArrayList<CategoryModel>>() {}.type
            val categories: ArrayList<CategoryModel> = Gson().fromJson(json, typeToken)
            categoryList.clear()
            categoryList.addAll(categories)
            adapter.submitList(categoryList)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun filter(text: String) {
        val filteredList = ArrayList<CategoryModel>()
        for (item in categoryList) {
            if (item.categoryName.lowercase().contains(text.lowercase())) {
                filteredList.add(item)
            }
        }
        adapter.submitList(filteredList)
    }
}
