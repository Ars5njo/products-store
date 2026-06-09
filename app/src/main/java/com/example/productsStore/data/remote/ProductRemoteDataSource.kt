package com.example.productsstore.data.remote

import com.example.productsstore.data.remote.model.ProductDetailDto
import com.example.productsstore.data.remote.model.ProductsPageDto

interface ProductRemoteDataSource {
    fun loadProducts(limit: Int, skip: Int): ProductsPageDto
    fun loadProduct(id: Int): ProductDetailDto
}
