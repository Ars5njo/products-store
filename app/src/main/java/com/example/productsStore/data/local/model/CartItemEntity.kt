package com.example.productsstore.data.local.model

data class CartItemEntity(
    val productId: Int,
    val title: String,
    val price: Double,
    val quantity: Int,
)
