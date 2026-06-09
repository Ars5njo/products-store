package com.example.productsstore.data.repository

import com.example.productsstore.data.local.dao.CartDao
import com.example.productsstore.data.local.model.CartItemEntity
import com.example.productsstore.data.mapper.toDomain
import com.example.productsstore.domain.model.CartItem
import com.example.productsstore.domain.model.ProductSummary
import com.example.productsstore.domain.repository.CartRepository

class CartRepositoryImpl(
    private val cartDao: CartDao,
    private val onCartChanged: (List<CartItem>) -> Unit = {},
) : CartRepository {
    override fun getItems(): List<CartItem> {
        return cartDao.getAll().map { it.toDomain() }
    }

    override fun addProduct(product: ProductSummary): CartItem {
        val existing = cartDao.getByProductId(product.id)
        val updated = if (existing == null) {
            CartItemEntity(
                productId = product.id,
                title = product.title,
                price = product.price,
                quantity = 1,
            )
        } else {
            existing.copy(quantity = existing.quantity + 1)
        }

        cartDao.upsert(updated)
        val cartItem = updated.toDomain()
        onCartChanged(getItems())
        return cartItem
    }

    override fun clear() {
        cartDao.clear()
        onCartChanged(emptyList())
    }
}
