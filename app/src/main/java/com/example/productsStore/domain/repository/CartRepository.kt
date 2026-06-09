package com.example.productsstore.domain.repository

import com.example.productsstore.domain.model.CartItem
import com.example.productsstore.domain.model.ProductSummary

interface CartRepository {
    fun getItems(): List<CartItem>
    fun addProduct(product: ProductSummary): CartItem
    fun clear()
}
