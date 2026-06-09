package com.example.productsstore.data.mapper

import com.example.productsstore.data.local.model.CartItemEntity
import com.example.productsstore.data.local.model.ProductDetailEntity
import com.example.productsstore.data.remote.model.ProductDetailDto
import com.example.productsstore.data.remote.model.ProductSummaryDto
import com.example.productsstore.data.remote.model.ProductsPageDto
import com.example.productsstore.domain.model.CartItem
import com.example.productsstore.domain.model.ProductDetail
import com.example.productsstore.domain.model.ProductSummary
import com.example.productsstore.domain.model.ProductsPage

fun ProductsPageDto.toDomain(): ProductsPage {
    return ProductsPage(
        products = products.map { it.toDomain() },
        total = total,
        skip = skip,
        limit = limit,
    )
}

fun ProductSummaryDto.toDomain(): ProductSummary {
    return ProductSummary(
        id = id,
        title = title,
        price = price,
        brand = brand,
    )
}

fun ProductDetailDto.toDomain(isStale: Boolean = false): ProductDetail {
    return ProductDetail(
        id = id,
        title = title,
        description = description,
        rating = rating,
        price = price,
        weight = weight,
        availabilityStatus = availabilityStatus,
        warrantyInformation = warrantyInformation,
        imageUrl = imageUrl,
        isStale = isStale,
    )
}

fun ProductDetail.toEntity(loadedAtMillis: Long): ProductDetailEntity {
    return ProductDetailEntity(
        id = id,
        title = title,
        description = description,
        rating = rating,
        price = price,
        weight = weight,
        availabilityStatus = availabilityStatus,
        warrantyInformation = warrantyInformation,
        imageUrl = imageUrl,
        loadedAtMillis = loadedAtMillis,
    )
}

fun ProductDetailEntity.toDomain(isStale: Boolean = false): ProductDetail {
    return ProductDetail(
        id = id,
        title = title,
        description = description,
        rating = rating,
        price = price,
        weight = weight,
        availabilityStatus = availabilityStatus,
        warrantyInformation = warrantyInformation,
        imageUrl = imageUrl,
        isStale = isStale,
    )
}

fun ProductDetailDto.toEntity(loadedAtMillis: Long): ProductDetailEntity {
    return toDomain().toEntity(loadedAtMillis)
}

fun CartItemEntity.toDomain(): CartItem {
    return CartItem(
        productId = productId,
        title = title,
        price = price,
        quantity = quantity,
    )
}
