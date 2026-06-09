package com.example.productsstore.data.remote.model

data class ProductsPageDto(
    val products: List<ProductSummaryDto>,
    val total: Int,
    val skip: Int,
    val limit: Int,
)
