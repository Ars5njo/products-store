package com.example.productsstore.domain.repository

import com.example.productsstore.domain.model.ProductsPage

interface ProductRepository {
    fun getProducts(limit: Int, skip: Int): ProductsPage
    fun getProductDetail(id: Int): ProductDetailLoadResult
}
