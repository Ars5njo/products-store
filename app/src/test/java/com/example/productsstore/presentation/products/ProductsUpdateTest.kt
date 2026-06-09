package com.example.productsstore.presentation.products

import com.example.productsstore.domain.model.CartItem
import com.example.productsstore.domain.model.ProductSummary
import com.example.productsstore.domain.model.ProductsPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductsUpdateTest {
    @Test
    fun successfulLoadAddsProductsAndStopsLoading() {
        val initialState = ProductsState(pageSize = 2)

        val loading = ProductsUpdate.update(
            initialState,
            ProductsIntent.LoadNextPageRequested,
        )

        assertTrue(loading.state.isLoading)
        assertEquals(
            listOf(ProductsEffect.LoadProducts(limit = 2, skip = 0, mode = ProductsLoadMode.APPEND)),
            loading.effects,
        )

        val page = ProductsPage(
            products = listOf(product(id = 1), product(id = 2)),
            total = 4,
            skip = 0,
            limit = 2,
        )

        val loaded = ProductsUpdate.update(
            loading.state,
            ProductsIntent.ProductsLoaded(page, ProductsLoadMode.APPEND),
        )

        assertFalse(loaded.state.isLoading)
        assertEquals(page.products, loaded.state.products)
        assertFalse(loaded.state.endReached)
        assertFalse(loaded.state.showRetry)
        assertTrue(loaded.effects.isEmpty())
    }

    @Test
    fun networkErrorShowsRetryAndErrorMessage() {
        val loadingState = ProductsState(pageSize = 2, isLoading = true)

        val result = ProductsUpdate.update(
            loadingState,
            ProductsIntent.ProductsLoadFailed("Нет сети"),
        )

        assertFalse(result.state.isLoading)
        assertEquals("Нет сети", result.state.statusMessage)
        assertTrue(result.state.showRetry)
        assertTrue(result.effects.isEmpty())
    }

    @Test
    fun refreshLoadsFromStartAndReplacesProducts() {
        val oldProduct = product(id = 1, title = "Old")
        val state = ProductsState(
            products = listOf(oldProduct),
            pageSize = 2,
            total = 5,
        )

        val refreshing = ProductsUpdate.update(state, ProductsIntent.RefreshRequested)

        assertTrue(refreshing.state.isLoading)
        assertTrue(refreshing.state.isRefreshing)
        assertEquals(
            listOf(ProductsEffect.LoadProducts(limit = 2, skip = 0, mode = ProductsLoadMode.REFRESH)),
            refreshing.effects,
        )

        val freshPage = ProductsPage(
            products = listOf(product(id = 7, title = "Fresh")),
            total = 1,
            skip = 0,
            limit = 2,
        )

        val refreshed = ProductsUpdate.update(
            refreshing.state,
            ProductsIntent.ProductsLoaded(freshPage, ProductsLoadMode.REFRESH),
        )

        assertEquals(freshPage.products, refreshed.state.products)
        assertTrue(refreshed.state.endReached)
        assertFalse(refreshed.state.isRefreshing)
    }

    @Test
    fun productClickProducesNavigationEffect() {
        val result = ProductsUpdate.update(
            ProductsState(),
            ProductsIntent.ProductClicked(productId = 42),
        )

        assertEquals(
            listOf(ProductsEffect.NavigateToDetails(productId = 42)),
            result.effects,
        )
    }

    @Test
    fun productAddedProducesNotificationEffect() {
        val result = ProductsUpdate.update(
            ProductsState(),
            ProductsIntent.ProductAddedToCart(
                CartItem(
                    productId = 5,
                    title = "Phone",
                    price = 100.0,
                    quantity = 2,
                ),
            ),
        )

        assertEquals(
            listOf(ProductsEffect.ShowNotification("Товар добавлен в корзину: Phone (2 шт.)")),
            result.effects,
        )
    }

    private fun product(
        id: Int,
        title: String = "Product $id",
    ): ProductSummary {
        return ProductSummary(
            id = id,
            title = title,
            price = id * 10.0,
            brand = "Brand $id",
        )
    }
}
