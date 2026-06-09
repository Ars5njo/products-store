package com.example.productsstore.presentation.detail

import com.example.productsstore.domain.model.ProductDetail
import com.example.productsstore.domain.repository.ProductDetailLoadResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductDetailUpdateTest {
    @Test
    fun screenOpenStartsProductLoading() {
        val result = ProductDetailUpdate.update(
            ProductDetailState(),
            ProductDetailIntent.ScreenOpened(productId = 10),
        )

        assertTrue(result.state.isLoading)
        assertEquals(10, result.state.productId)
        assertEquals(listOf(ProductDetailEffect.LoadProduct(10)), result.effects)
    }

    @Test
    fun successfulLoadStoresProductAndImageState() {
        val loadingState = ProductDetailState(productId = 10, isLoading = true)
        val product = productDetail(imageUrl = "https://example.com/product.png")

        val result = ProductDetailUpdate.update(
            loadingState,
            ProductDetailIntent.ProductLoaded(ProductDetailLoadResult.Data(product)),
        )

        assertFalse(result.state.isLoading)
        assertEquals(product, result.state.product)
        assertTrue(result.state.hasImage)
        assertEquals(null, result.state.errorMessage)
    }

    @Test
    fun networkErrorShowsRetryableError() {
        val loadingState = ProductDetailState(productId = 10, isLoading = true)

        val result = ProductDetailUpdate.update(
            loadingState,
            ProductDetailIntent.ProductLoadFailed("Сервер недоступен"),
        )

        assertFalse(result.state.isLoading)
        assertEquals("Сервер недоступен", result.state.errorMessage)
        assertEquals(null, result.state.product)
    }

    private fun productDetail(imageUrl: String): ProductDetail {
        return ProductDetail(
            id = 10,
            title = "Phone",
            description = "Description",
            rating = 4.5,
            price = 100.0,
            weight = "2",
            availabilityStatus = "In Stock",
            warrantyInformation = "1 year",
            imageUrl = imageUrl,
        )
    }
}
