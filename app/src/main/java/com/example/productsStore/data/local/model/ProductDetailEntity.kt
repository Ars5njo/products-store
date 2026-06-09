package com.example.productsstore.data.local.model

data class ProductDetailEntity(
    val id: Int,
    val title: String,
    val description: String,
    val rating: Double,
    val price: Double,
    val weight: String,
    val availabilityStatus: String,
    val warrantyInformation: String,
    val imageUrl: String,
    val loadedAtMillis: Long,
)
