package com.example.pocketflagshipstore.ui

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.pocketflagshipstore.R
import com.example.pocketflagshipstore.databinding.ActivityPhoneDetailBinding
import com.example.pocketflagshipstore.model.PhoneProduct
import com.example.pocketflagshipstore.model.UserFeedback
import com.example.pocketflagshipstore.receiver.FootprintReceiver
import com.example.pocketflagshipstore.service.FootprintTrackingService
import com.example.pocketflagshipstore.utils.CartManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PhoneDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPhoneDetailBinding
    private var phoneProduct: PhoneProduct? = null

    // Background Service & Broadcast Receiver Footprint Tracking
    private var footprintReceiver: FootprintReceiver? = null
    private val feedbackList = mutableListOf<UserFeedback>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPhoneDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        phoneProduct = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("EXTRA_PHONE", PhoneProduct::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("EXTRA_PHONE") as? PhoneProduct
        }

        if (phoneProduct == null) {
            Toast.makeText(this, "無法載入手機詳細資訊", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        populateProductData(phoneProduct!!)
        setupListeners()
        setupFootprintTrackingService()
        loadInitialMockFeedback()
    }

    private fun populateProductData(product: PhoneProduct) {
        binding.tvHeaderTitle.text = product.modelName
        binding.tvDetailModelName.text = product.modelName
        binding.tvDetailBrand.text = product.brand
        binding.tvDetailPrice.text = product.priceDisplay

        binding.tvSpecDisplay.text = product.display
        binding.tvSpecCamera.text = product.camera
        binding.tvSpecProcessor.text = product.processor
        binding.tvSpecRamStorage.text = product.ramStorage
        binding.tvSpecBattery.text = product.battery
        binding.tvSpecOs.text = product.os

        val glideUrl = com.bumptech.glide.load.model.GlideUrl(
            product.imageUrl,
            com.bumptech.glide.load.model.LazyHeaders.Builder()
                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .build()
        )

        Glide.with(this)
            .load(glideUrl)
            .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.ALL)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_report_image)
            .into(binding.imgDetailPhone)
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnDetailCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        binding.btnDetailAddToCart.setOnClickListener {
            phoneProduct?.let { product ->
                CartManager.addToCart(product)
                Toast.makeText(this, "已加入購物車：${product.modelName}", Toast.LENGTH_SHORT).show()
            }
        }

        // User Feedback Submit Button
        binding.btnSubmitFeedback.setOnClickListener {
            val rating = binding.ratingBar.rating
            val comment = binding.etFeedback.text?.toString()?.trim() ?: ""

            if (comment.isEmpty()) {
                Toast.makeText(this, "請輸入您的評價心得", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newFeedback = UserFeedback(
                id = System.currentTimeMillis().toString(),
                phoneId = phoneProduct?.id ?: "",
                modelName = phoneProduct?.modelName ?: "",
                rating = rating,
                comment = comment
            )

            feedbackList.add(0, newFeedback)
            renderFeedbackList()

            binding.etFeedback.text?.clear()
            binding.ratingBar.rating = 5.0f
            Toast.makeText(this, "感謝您的滿意度回饋！", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupFootprintTrackingService() {
        // Start Background Service to track stay duration on this product detail page
        val pageName = "Product: ${phoneProduct?.modelName}"
        val serviceIntent = Intent(this, FootprintTrackingService::class.java).apply {
            putExtra(FootprintTrackingService.EXTRA_PAGE_NAME, pageName)
        }
        startService(serviceIntent)

        // Register Broadcast Receiver to receive time updates live
        footprintReceiver = FootprintReceiver { page, seconds ->
            binding.tvFootprintTimer.text = "您在此頁面已停留：$seconds 秒"
        }

        val filter = IntentFilter(FootprintTrackingService.ACTION_FOOTPRINT_UPDATE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(footprintReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(footprintReceiver, filter)
        }
    }

    private fun loadInitialMockFeedback() {
        // Pre-populate sample feedback
        feedbackList.add(
            UserFeedback(
                id = "1",
                phoneId = phoneProduct?.id ?: "",
                modelName = phoneProduct?.modelName ?: "",
                rating = 5.0f,
                comment = "這款手機的螢幕色彩與拍照質感非常出色，續航表現滿意！",
                timestamp = System.currentTimeMillis() - 86400000
            )
        )
        renderFeedbackList()
    }

    private fun renderFeedbackList() {
        binding.layoutFeedbackList.removeAllViews()
        val inflater = LayoutInflater.from(this)
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

        for (feedback in feedbackList) {
            val itemView = inflater.inflate(android.R.layout.simple_list_item_2, binding.layoutFeedbackList, false)
            val text1 = itemView.findViewById<TextView>(android.R.id.text1)
            val text2 = itemView.findViewById<TextView>(android.R.id.text2)

            text1.text = "★ ${feedback.rating} 星評分 — ${dateFormat.format(Date(feedback.timestamp))}"
            text1.setTextColor(getColor(R.color.accent_blue))
            text1.textSize = 14f

            text2.text = feedback.comment
            text2.setTextColor(getColor(R.color.text_primary))
            text2.textSize = 13f

            binding.layoutFeedbackList.addView(itemView)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        footprintReceiver?.let {
            try {
                unregisterReceiver(it)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        // Stop service when exiting detail screen
        stopService(Intent(this, FootprintTrackingService::class.java))
    }
}
