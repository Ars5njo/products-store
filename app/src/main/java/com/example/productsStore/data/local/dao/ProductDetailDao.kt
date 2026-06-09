package com.example.productsstore.data.local.dao

import com.example.productsstore.data.local.model.ProductDetailEntity

interface ProductDetailDao {
    fun getById(id: Int): ProductDetailEntity?
    fun upsert(product: ProductDetailEntity)
}
