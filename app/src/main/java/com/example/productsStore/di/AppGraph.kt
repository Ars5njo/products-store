package com.example.productsstore.di

import android.content.Context
import com.example.productsstore.data.local.ProductsDatabase
import com.example.productsstore.data.remote.DummyJsonApi
import com.example.productsstore.data.repository.CartRepositoryImpl
import com.example.productsstore.data.repository.ProductRepositoryImpl
import com.example.productsstore.domain.repository.CartRepository
import com.example.productsstore.domain.repository.ProductRepository
import com.example.productsstore.reminders.PurchaseReminderScheduler

object AppGraph {
    @Volatile
    private var productRepositoryOverride: ProductRepository? = null

    @Volatile
    private var cartRepositoryOverride: CartRepository? = null

    fun productRepository(context: Context): ProductRepository {
        productRepositoryOverride?.let { return it }

        val database = ProductsDatabase.getInstance(context)
        return ProductRepositoryImpl(
            remoteDataSource = DummyJsonApi,
            detailDao = database.productDetailDao(),
        )
    }

    fun cartRepository(context: Context): CartRepository {
        cartRepositoryOverride?.let { return it }

        return CartRepositoryImpl(
            cartDao = ProductsDatabase.getInstance(context).cartDao(),
            onCartChanged = { items ->
                PurchaseReminderScheduler.syncActiveReminders(context, items)
            },
        )
    }

    fun setRepositoryOverrides(
        productRepository: ProductRepository? = null,
        cartRepository: CartRepository? = null,
    ) {
        productRepositoryOverride = productRepository
        cartRepositoryOverride = cartRepository
    }

    fun clearRepositoryOverrides() {
        productRepositoryOverride = null
        cartRepositoryOverride = null
    }
}
