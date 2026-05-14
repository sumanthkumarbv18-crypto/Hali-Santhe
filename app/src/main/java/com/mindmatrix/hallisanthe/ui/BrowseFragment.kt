package com.mindmatrix.hallisanthe.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.chip.Chip
import com.mindmatrix.hallisanthe.R
import com.mindmatrix.hallisanthe.data.AppDatabase
import com.mindmatrix.hallisanthe.databinding.FragmentBrowseBinding

class BrowseFragment : Fragment() {
    private var _binding: FragmentBrowseBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: ProductAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBrowseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupSearchView()
        setupCategoryFilter()
        setupAiAssistant()
        
        loadProducts()
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter { product ->
            val bundle = Bundle().apply {
                putParcelable("product", product)
            }
            findNavController().navigate(R.id.action_browseFragment_to_detailFragment, bundle)
        }
        binding.recyclerView.adapter = adapter
    }

    private fun setupSearchView() {
        val productDao = AppDatabase.getDatabase(requireContext()).productDao()
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            
            override fun onQueryTextChange(newText: String?): Boolean {
                if (!newText.isNullOrEmpty()) {
                    productDao.searchProducts(newText).observe(viewLifecycleOwner) {
                        updateUi(it)
                    }
                } else {
                    loadProducts()
                }
                return true
            }
        })
    }

    private fun setupCategoryFilter() {
        binding.chipGroupCategories.setOnCheckedStateChangeListener { group, checkedIds ->
            val productDao = AppDatabase.getDatabase(requireContext()).productDao()
            if (checkedIds.isEmpty()) {
                loadProducts()
                return@setOnCheckedStateChangeListener
            }
            
            val chip = group.findViewById<Chip>(checkedIds.first())
            val category = chip.text.toString()
            
            if (category == "All") {
                loadProducts()
            } else {
                productDao.getProductsByCategory(category).observe(viewLifecycleOwner) {
                    updateUi(it)
                }
            }
        }
    }

    private fun setupAiAssistant() {
        binding.fabAiAssistant.setOnClickListener {
            Toast.makeText(context, "AI Assistant: 'Namaste! I can help you find traditional handicrafts or explain how to support local artisans.'", Toast.LENGTH_LONG).show()
        }
    }

    private fun loadProducts() {
        val productDao = AppDatabase.getDatabase(requireContext()).productDao()
        productDao.getAllProducts().observe(viewLifecycleOwner) { products ->
            updateUi(products)
        }
    }

    private fun updateUi(products: List<com.mindmatrix.hallisanthe.data.Product>) {
        adapter.setData(products)
        binding.emptyStateView.visibility = if (products.isEmpty()) View.VISIBLE else View.GONE
        binding.recyclerView.visibility = if (products.isEmpty()) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
