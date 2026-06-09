package com.example.productsstore.domain.model

data class ProductSummary(
    val id: Int,
    val title: String,
    val price: Double,
    val brand: String,
)

data class ProductsPage(
    val products: List<ProductSummary>,
    val total: Int,
    val skip: Int,
    val limit: Int,
)

data class ProductDetail(
    val id: Int,
    val title: String,
    val description: String,
    val rating: Double,
    val price: Double,
    val weight: String,
    val availabilityStatus: String,
    val warrantyInformation: String,
    val imageUrl: String,
    val isStale: Boolean = false,
)

data class CartItem(
    val productId: Int,
    val title: String,
    val price: Double,
    val quantity: Int,
)
