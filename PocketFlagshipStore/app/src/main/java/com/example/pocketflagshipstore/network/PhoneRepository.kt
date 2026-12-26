package com.example.pocketflagshipstore.network

import com.example.pocketflagshipstore.model.PhoneProduct
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class PhoneRepository {

    private val apiService: ApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("https://raw.githubusercontent.com/pocketflagshipstore/api/main/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    suspend fun fetchPhoneProducts(): List<PhoneProduct> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getPhoneCatalog()
            if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                return@withContext response.body()!!
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        // Fallback / standard real online phone dataset for Samsung, Apple, Xiaomi
        return@withContext getPresetPhoneData()
    }

    private fun getPresetPhoneData(): List<PhoneProduct> {
        return listOf(
            // --- SAMSUNG ---
            PhoneProduct(
                id = "sam_s24u",
                brand = "Samsung",
                modelName = "Galaxy S24 Ultra",
                price = 43900,
                priceDisplay = "NT$ 43,900",
                imageUrl = "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-s24-ultra-5g-sm-s928.jpg",
                rating = 4.9,
                display = "6.8吋 QHD+ Dynamic AMOLED 2X (120Hz, 2600nits)",
                camera = "2億畫素主鏡 + 5000萬5X長焦 + 1000萬3X長焦 + 1200萬超廣角",
                processor = "Qualcomm Snapdragon 8 Gen 3 for Galaxy",
                ramStorage = "12GB RAM / 512GB ROM",
                battery = "5000mAh / 45W 有線快充 / 15W 無線充電",
                os = "Android 14 (One UI 6.1 with Galaxy AI)"
            ),
            PhoneProduct(
                id = "sam_zfold6",
                brand = "Samsung",
                modelName = "Galaxy Z Fold6",
                price = 59880,
                priceDisplay = "NT$ 59,880",
                imageUrl = "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-z-fold6.jpg",
                rating = 4.8,
                display = "7.6吋 內螢幕 Dynamic AMOLED 2X (120Hz) + 6.3吋 外螢幕",
                camera = "5000萬畫素主鏡 + 1000萬3X長焦 + 1200萬超廣角",
                processor = "Qualcomm Snapdragon 8 Gen 3 for Galaxy",
                ramStorage = "12GB RAM / 512GB ROM",
                battery = "4400mAh / 25W 有線快充",
                os = "Android 14 (One UI 6.1.1)"
            ),
            PhoneProduct(
                id = "sam_a55",
                brand = "Samsung",
                modelName = "Galaxy A55 5G",
                price = 14990,
                priceDisplay = "NT$ 14,990",
                imageUrl = "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-a55.jpg",
                rating = 4.6,
                display = "6.6吋 FHD+ Super AMOLED (120Hz)",
                camera = "5000萬畫素OIS主鏡 + 1200萬超廣角 + 500萬微距",
                processor = "Samsung Exynos 1480 八核心處理器",
                ramStorage = "8GB RAM / 256GB ROM",
                battery = "5000mAh / 25W 超快速充電",
                os = "Android 14 (One UI 6.1)"
            ),

            // --- APPLE ---
            PhoneProduct(
                id = "app_16promax",
                brand = "Apple",
                modelName = "iPhone 16 Pro Max",
                price = 44900,
                priceDisplay = "NT$ 44,900",
                imageUrl = "https://fdn2.gsmarena.com/vv/bigpic/apple-iphone-16-pro-max.jpg",
                rating = 4.9,
                display = "6.9吋 Super Retina XDR OLED (ProMotion 120Hz, 2000nits)",
                camera = "4800萬融合主鏡 + 4800萬超廣角 + 1200萬5X潛望長焦",
                processor = "Apple A18 Pro 晶片 (6核CPU + 6核GPU + 16核NPU)",
                ramStorage = "8GB RAM / 256GB ROM",
                battery = "4685mAh / 45W 有線充電 / 25W MagSafe",
                os = "iOS 18 (Apple Intelligence 支持)"
            ),
            PhoneProduct(
                id = "app_16pro",
                brand = "Apple",
                modelName = "iPhone 16 Pro",
                price = 36900,
                priceDisplay = "NT$ 36,900",
                imageUrl = "https://fdn2.gsmarena.com/vv/bigpic/apple-iphone-16-pro.jpg",
                rating = 4.8,
                display = "6.3吋 Super Retina XDR OLED (ProMotion 120Hz)",
                camera = "4800萬融合主鏡 + 4800萬超廣角 + 1200萬5X長焦",
                processor = "Apple A18 Pro 晶片",
                ramStorage = "8GB RAM / 128GB ROM",
                battery = "3582mAh / 25W MagSafe 無線充電",
                os = "iOS 18"
            ),
            PhoneProduct(
                id = "app_16",
                brand = "Apple",
                modelName = "iPhone 16",
                price = 29900,
                priceDisplay = "NT$ 29,900",
                imageUrl = "https://fdn2.gsmarena.com/vv/bigpic/apple-iphone-16.jpg",
                rating = 4.7,
                display = "6.1吋 Super Retina XDR OLED (60Hz, Dynamic Island)",
                camera = "4800萬融合主鏡 + 1200萬超廣角鏡頭",
                processor = "Apple A18 晶片 (6核CPU + 5核GPU)",
                ramStorage = "8GB RAM / 128GB ROM",
                battery = "3561mAh / 25W MagSafe 快充",
                os = "iOS 18"
            ),

            // --- XIAOMI ---
            PhoneProduct(
                id = "mi_14u",
                brand = "Xiaomi",
                modelName = "Xiaomi 14 Ultra",
                price = 34999,
                priceDisplay = "NT$ 34,999",
                imageUrl = "https://fdn2.gsmarena.com/vv/bigpic/xiaomi-14-pro.jpg",
                rating = 4.9,
                display = "6.73吋 WQHD+ 120Hz AMOLED 徠卡螢幕",
                camera = "徠卡四鏡頭: 5000萬LYT-900 1吋大底 + 5000萬3.2X + 5000萬5X + 5000萬超廣角",
                processor = "Qualcomm Snapdragon 8 Gen 3",
                ramStorage = "16GB RAM / 512GB ROM",
                battery = "5000mAh / 90W 有線超級快充 / 80W 無線快充",
                os = "Xiaomi HyperOS (小米澎湃 OS)"
            ),
            PhoneProduct(
                id = "mi_14",
                brand = "Xiaomi",
                modelName = "Xiaomi 14",
                price = 24999,
                priceDisplay = "NT$ 24,999",
                imageUrl = "https://fdn2.gsmarena.com/vv/bigpic/xiaomi-14.jpg",
                rating = 4.7,
                display = "6.36吋 1.5K 120Hz OLED (黃金小直屏)",
                camera = "徠卡三鏡頭: 5000萬光影獵人900 + 5000萬長焦 + 5000萬超廣角",
                processor = "Qualcomm Snapdragon 8 Gen 3",
                ramStorage = "12GB RAM / 512GB ROM",
                battery = "4610mAh / 90W 有線快充 / 50W 無線快充",
                os = "Xiaomi HyperOS"
            ),
            PhoneProduct(
                id = "mi_rn13pro",
                brand = "Xiaomi",
                modelName = "Redmi Note 13 Pro+ 5G",
                price = 12999,
                priceDisplay = "NT$ 12,999",
                imageUrl = "https://fdn2.gsmarena.com/vv/bigpic/xiaomi-redmi-note-13-pro-plus.jpg",
                rating = 4.6,
                display = "6.67吋 1.5K 120Hz 曲面 AMOLED (1800nits)",
                camera = "2億畫素 OIS 旗艦級主鏡 + 800萬超廣角 + 200萬微距",
                processor = "聯發科 MediaTek Dimensity 7200-Ultra (4nm)",
                ramStorage = "12GB RAM / 512GB ROM",
                battery = "5000mAh / 120W HyperCharge 神仙秒充",
                os = "Android 13 (MIUI 14 / 可升級 HyperOS)"
            )
        )
    }
}
