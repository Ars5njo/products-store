package com.example.productsstore.data.local.dao

import com.example.productsstore.data.local.model.CartItemEntity

interface CartDao {
    fun getAll(): List<CartItemEntity>
    fun getByProductId(productId: Int): CartItemEntity?
    fun upsert(item: CartItemEntity)
    fun clear()
}
