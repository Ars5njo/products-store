package com.example.productsstore.domain.repository

import com.example.productsstore.domain.model.ProductDetail

sealed interface ProductDetailLoadResult {
    data class Data(val product: ProductDetail) : ProductDetailLoadResult
    data class Error(val message: String, val cause: Throwable? = null) : ProductDetailLoadResult
}
