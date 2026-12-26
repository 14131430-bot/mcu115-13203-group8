package com.example.pocketflagshipstore.model

import java.io.Serializable

data class CartItem(
    val product: PhoneProduct,
    var quantity: Int = 1
) : Serializable
