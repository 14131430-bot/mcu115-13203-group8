package com.example.pocketflagshipstore.utils

import com.example.pocketflagshipstore.model.CartItem
import com.example.pocketflagshipstore.model.PhoneProduct

object CartManager {
    private val cartItems = mutableListOf<CartItem>()

    fun addToCart(product: PhoneProduct) {
        val existing = cartItems.find { it.product.id == product.id }
        if (existing != null) {
            existing.quantity++
        } else {
            cartItems.add(CartItem(product = product, quantity = 1))
        }
    }

    fun removeFromCart(product: PhoneProduct) {
        cartItems.removeAll { it.product.id == product.id }
    }

    fun updateQuantity(product: PhoneProduct, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeFromCart(product)
        } else {
            val existing = cartItems.find { it.product.id == product.id }
            existing?.quantity = newQuantity
        }
    }

    fun getCartItems(): List<CartItem> = cartItems.toList()

    fun getTotalAmount(): Int {
        return cartItems.sumOf { it.product.price * it.quantity }
    }

    fun getItemCount(): Int {
        return cartItems.sumOf { it.quantity }
    }

    fun clearCart() {
        cartItems.clear()
    }
}
