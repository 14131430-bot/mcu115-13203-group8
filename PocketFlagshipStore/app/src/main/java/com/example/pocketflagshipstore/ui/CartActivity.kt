package com.example.pocketflagshipstore.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pocketflagshipstore.R
import com.example.pocketflagshipstore.databinding.ActivityCartBinding
import com.example.pocketflagshipstore.utils.CartManager
import java.text.NumberFormat
import java.util.Locale

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private lateinit var cartAdapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()
        updateCartUI()
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            cartItems = emptyList(),
            onQuantityChange = { item, newQty ->
                CartManager.updateQuantity(item.product, newQty)
                updateCartUI()
            }
        )
        binding.rvCartItems.apply {
            layoutManager = LinearLayoutManager(this@CartActivity)
            adapter = cartAdapter
        }
    }

    private fun setupListeners() {
        binding.btnCartBack.setOnClickListener { finish() }

        binding.btnCheckout.setOnClickListener {
            if (CartManager.getCartItems().isEmpty()) {
                Toast.makeText(this, "購物車為空，無法進行結帳", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val total = CartManager.getTotalAmount()
            val formattedTotal = NumberFormat.getNumberInstance(Locale.TAIWAN).format(total)

            AlertDialog.Builder(this)
                .setTitle("確認結帳")
                .setMessage("您的訂單總金額為 NT$ $formattedTotal\n是否進行模擬下單處理？")
                .setPositiveButton("確認下單") { _, _ ->
                    CartManager.clearCart()
                    updateCartUI()
                    Toast.makeText(this, getString(R.string.checkout_success), Toast.LENGTH_LONG).show()
                }
                .setNegativeButton("取消", null)
                .show()
        }
    }

    private fun updateCartUI() {
        val items = CartManager.getCartItems()
        cartAdapter.updateData(items)

        if (items.isEmpty()) {
            binding.tvCartEmpty.visibility = View.VISIBLE
            binding.rvCartItems.visibility = View.GONE
            binding.tvTotalAmount.text = "NT$ 0"
            binding.btnCheckout.isEnabled = false
        } else {
            binding.tvCartEmpty.visibility = View.GONE
            binding.rvCartItems.visibility = View.VISIBLE
            binding.btnCheckout.isEnabled = true

            val total = CartManager.getTotalAmount()
            val formattedTotal = NumberFormat.getNumberInstance(Locale.TAIWAN).format(total)
            binding.tvTotalAmount.text = "NT$ $formattedTotal"
        }
    }
}
