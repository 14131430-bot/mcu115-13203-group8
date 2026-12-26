package com.example.pocketflagshipstore.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.pocketflagshipstore.R
import com.example.pocketflagshipstore.databinding.ActivityMainBinding
import com.example.pocketflagshipstore.model.PhoneProduct
import com.example.pocketflagshipstore.network.PhoneRepository
import com.example.pocketflagshipstore.utils.CartManager
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val repository = PhoneRepository()
    private lateinit var phoneAdapter: PhoneAdapter

    private var allProducts: List<PhoneProduct> = emptyList()
    private var selectedBrandFilter: String = "All" // "All", "Samsung", "Apple", "Xiaomi"
    private var selectedSortIndex: Int = 0           // 0: Default, 1: Price asc, 2: Price desc, 3: Rating desc
    private var searchKeyword: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val username = intent.getStringExtra("EXTRA_USER_NAME") ?: "訪客 (Guest)"
        binding.tvUserWelcome.text = "歡迎，$username"

        setupRecyclerView()
        setupDropdownMenus()
        setupSearchAndChips()
        setupCartButton()
        loadPhoneProductsFromNetwork()
    }

    override fun onResume() {
        super.onResume()
        updateCartBadge()
    }

    private fun setupRecyclerView() {
        phoneAdapter = PhoneAdapter(
            phoneList = emptyList(),
            onDetailClick = { product ->
                val intent = Intent(this, PhoneDetailActivity::class.java).apply {
                    putExtra("EXTRA_PHONE", product)
                }
                startActivity(intent)
            },
            onAddToCartClick = { product ->
                CartManager.addToCart(product)
                updateCartBadge()
                Toast.makeText(this, "已將 ${product.modelName} 加入購物車！", Toast.LENGTH_SHORT).show()
            }
        )
        binding.rvPhones.apply {
            layoutManager = GridLayoutManager(this@MainActivity, 2)
            adapter = phoneAdapter
        }
    }

    private fun loadPhoneProductsFromNetwork() {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmptyState.visibility = View.GONE

        lifecycleScope.launch {
            try {
                allProducts = repository.fetchPhoneProducts()
                applyFiltersAndSorting()
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "網路載入異常: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun setupDropdownMenus() {
        // Dropdown List Menu: Brand Spinner
        binding.spinnerBrand.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedBrandFilter = when (position) {
                    1 -> "Samsung"
                    2 -> "Apple"
                    3 -> "Xiaomi"
                    else -> "All"
                }
                syncChipSelection(selectedBrandFilter)
                applyFiltersAndSorting()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Dropdown List Menu: Sort Spinner
        binding.spinnerSort.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedSortIndex = position
                applyFiltersAndSorting()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupSearchAndChips() {
        // Text Input: Search EditText
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchKeyword = s?.toString()?.trim() ?: ""
                applyFiltersAndSorting()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Brand Filter Chips
        binding.chipGroupBrands.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: View.NO_ID
            selectedBrandFilter = when (checkedId) {
                R.id.chipSamsung -> "Samsung"
                R.id.chipApple -> "Apple"
                R.id.chipXiaomi -> "Xiaomi"
                else -> "All"
            }
            syncSpinnerSelection(selectedBrandFilter)
            applyFiltersAndSorting()
        }
    }

    private fun syncChipSelection(brand: String) {
        when (brand) {
            "Samsung" -> binding.chipSamsung.isChecked = true
            "Apple" -> binding.chipApple.isChecked = true
            "Xiaomi" -> binding.chipXiaomi.isChecked = true
            else -> binding.chipAll.isChecked = true
        }
    }

    private fun syncSpinnerSelection(brand: String) {
        val position = when (brand) {
            "Samsung" -> 1
            "Apple" -> 2
            "Xiaomi" -> 3
            else -> 0
        }
        if (binding.spinnerBrand.selectedItemPosition != position) {
            binding.spinnerBrand.setSelection(position)
        }
    }

    private fun applyFiltersAndSorting() {
        var filtered = allProducts

        // 1. Filter by Brand
        if (selectedBrandFilter != "All") {
            filtered = filtered.filter { it.brand.equals(selectedBrandFilter, ignoreCase = true) }
        }

        // 2. Filter by Search Keyword
        if (searchKeyword.isNotEmpty()) {
            filtered = filtered.filter {
                it.modelName.contains(searchKeyword, ignoreCase = true) ||
                        it.brand.contains(searchKeyword, ignoreCase = true) ||
                        it.display.contains(searchKeyword, ignoreCase = true) ||
                        it.processor.contains(searchKeyword, ignoreCase = true)
            }
        }

        // 3. Sort List
        filtered = when (selectedSortIndex) {
            1 -> filtered.sortedBy { it.price }
            2 -> filtered.sortedByDescending { it.price }
            3 -> filtered.sortedByDescending { it.rating }
            else -> filtered
        }

        phoneAdapter.updateData(filtered)
        binding.tvEmptyState.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun setupCartButton() {
        binding.btnCartContainer.setOnClickListener {
            val intent = Intent(this, CartActivity::class.java)
            startActivity(intent)
        }
    }

    private fun updateCartBadge() {
        val count = CartManager.getItemCount()
        if (count > 0) {
            binding.tvCartBadge.text = count.toString()
            binding.tvCartBadge.visibility = View.VISIBLE
        } else {
            binding.tvCartBadge.visibility = View.GONE
        }
    }
}
