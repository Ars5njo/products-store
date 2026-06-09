package com.example.productsstore.data.remote.model

data class ProductDetailDto(
    val id: Int,
    val title: String,
    val description: String,
    val rating: Double,
    val price: Double,
    val weight: String,
    val availabilityStatus: String,
    val warrantyInformation: String,
    val imageUrl: String,
)
