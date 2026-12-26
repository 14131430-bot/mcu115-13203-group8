package com.example.pocketflagshipstore.model

import java.io.Serializable

data class PhoneProduct(
    val id: String,
    val brand: String,            // "Samsung", "Apple", "Xiaomi"
    val modelName: String,        // e.g. "Galaxy S24 Ultra", "iPhone 16 Pro Max", "Xiaomi 14 Ultra"
    val price: Int,               // e.g. 43900
    val priceDisplay: String,     // e.g. "NT$ 43,900"
    val imageUrl: String,
    val rating: Double,           // e.g. 4.9
    val display: String,          // e.g. "6.8吋 QHD+ Dynamic AMOLED 2X 120Hz"
    val camera: String,           // e.g. "200MP 主鏡 + 50MP 長焦 + 12MP 超廣角"
    val processor: String,        // e.g. "Snapdragon 8 Gen 3 for Galaxy"
    val ramStorage: String,       // e.g. "12GB RAM / 512GB ROM"
    val battery: String,          // e.g. "5000mAh / 45W 有線快充"
    val os: String,               // e.g. "Android 14 (One UI 6.1)"
    val isPopular: Boolean = true
) : Serializable
