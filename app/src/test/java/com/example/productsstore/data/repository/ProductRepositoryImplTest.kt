package com.example.productsstore.data.repository

import com.example.productsstore.data.local.dao.ProductDetailDao
import com.example.productsstore.data.local.model.ProductDetailEntity
import com.example.productsstore.data.remote.ProductRemoteDataSource
import com.example.productsstore.data.remote.model.ProductDetailDto
import com.example.productsstore.data.remote.model.ProductsPageDto
import com.example.productsstore.domain.repository.ProductDetailLoadResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class ProductRepositoryImplTest {
    private val now = 1_700_000_000_000L

    @Test
    fun freshCacheReturnsDatabaseDataWithoutNetworkRequest() {
        val cached = productEntity(title = "Cached", loadedAtMillis = now - ONE_HOUR)
        val dao = FakeProductDetailDao(cached)
        val remote = FakeRemoteDataSource(productDto(title = "Network"))
        val repository = ProductRepositoryImpl(remote, dao) { now }

        val result = repository.getProductDetail(id = 1)

        assertTrue(result is ProductDetailLoadResult.Data)
        val product = (result as ProductDetailLoadResult.Data).product
        assertEquals("Cached", product.title)
        assertFalse(product.isStale)
        assertEquals(0, remote.calls)
        assertTrue(dao.savedProducts.isEmpty())
    }

    @Test
    fun expiredCacheRequestsNetworkAndUpdatesDatabase() {
        val cached = productEntity(title = "Old cache", loadedAtMillis = now - TWENTY_FIVE_HOURS)
        val dao = FakeProductDetailDao(cached)
        val remote = FakeRemoteDataSource(productDto(title = "Network"))
        val repository = ProductRepositoryImpl(remote, dao) { now }

        val result = repository.getProductDetail(id = 1)

        assertTrue(result is ProductDetailLoadResult.Data)
        val product = (result as ProductDetailLoadResult.Data).product
        assertEquals("Network", product.title)
        assertFalse(product.isStale)
        assertEquals(1, remote.calls)
        assertEquals(now, dao.savedProducts.single().loadedAtMillis)
        assertEquals("Network", dao.getById(1)?.title)
    }

    @Test
    fun missingCacheRequestsNetwork() {
        val dao = FakeProductDetailDao()
        val remote = FakeRemoteDataSource(productDto(title = "Network"))
        val repository = ProductRepositoryImpl(remote, dao) { now }

        val result = repository.getProductDetail(id = 1)

        assertTrue(result is ProductDetailLoadResult.Data)
        assertEquals("Network", (result as ProductDetailLoadResult.Data).product.title)
        assertEquals(1, remote.calls)
        assertEquals("Network", dao.savedProducts.single().title)
    }

    @Test
    fun networkErrorWithExpiredCacheReturnsStaleDatabaseData() {
        val cached = productEntity(title = "Old cache", loadedAtMillis = now - TWENTY_FIVE_HOURS)
        val dao = FakeProductDetailDao(cached)
        val remote = FakeRemoteDataSource(error = IOException("Server is unavailable"))
        val repository = ProductRepositoryImpl(remote, dao) { now }

        val result = repository.getProductDetail(id = 1)

        assertTrue(result is ProductDetailLoadResult.Data)
        val product = (result as ProductDetailLoadResult.Data).product
        assertEquals("Old cache", product.title)
        assertTrue(product.isStale)
        assertEquals(1, remote.calls)
        assertTrue(dao.savedProducts.isEmpty())
    }

    @Test
    fun networkErrorWithoutCacheReturnsUiProcessableError() {
        val dao = FakeProductDetailDao()
        val remote = FakeRemoteDataSource(error = IOException("Server is unavailable"))
        val repository = ProductRepositoryImpl(remote, dao) { now }

        val result = repository.getProductDetail(id = 1)

        assertTrue(result is ProductDetailLoadResult.Error)
        assertEquals("Server is unavailable", (result as ProductDetailLoadResult.Error).message)
        assertEquals(1, remote.calls)
        assertTrue(dao.savedProducts.isEmpty())
    }

    @Test
    fun successfulNetworkResponseIsSavedWithCurrentTimestamp() {
        val dao = FakeProductDetailDao()
        val remote = FakeRemoteDataSource(productDto(title = "Network"))
        val repository = ProductRepositoryImpl(remote, dao) { now }

        repository.getProductDetail(id = 1)

        val saved = dao.savedProducts.single()
        assertEquals("Network", saved.title)
        assertEquals(now, saved.loadedAtMillis)
    }

    private class FakeRemoteDataSource(
        private val dto: ProductDetailDto? = null,
        private val error: Throwable? = null,
    ) : ProductRemoteDataSource {
        var calls = 0
            private set

        override fun loadProducts(limit: Int, skip: Int): ProductsPageDto {
            throw AssertionError("Product list loading is not used by these tests")
        }

        override fun loadProduct(id: Int): ProductDetailDto {
            calls++
            error?.let { throw it }
            return requireNotNull(dto)
        }
    }

    private class FakeProductDetailDao(
        initialProduct: ProductDetailEntity? = null,
    ) : ProductDetailDao {
        private val products = mutableMapOf<Int, ProductDetailEntity>()
        val savedProducts = mutableListOf<ProductDetailEntity>()

        init {
            initialProduct?.let { products[it.id] = it }
        }

        override fun getById(id: Int): ProductDetailEntity? = products[id]

        override fun upsert(product: ProductDetailEntity) {
            products[product.id] = product
            savedProducts += product
        }
    }

    private companion object {
        private const val ONE_HOUR = 60L * 60L * 1000L
        private const val TWENTY_FIVE_HOURS = 25L * ONE_HOUR
    }
}

fun productDto(
    id: Int = 1,
    title: String = "Product",
): ProductDetailDto {
    return ProductDetailDto(
        id = id,
        title = title,
        description = "Description",
        rating = 4.5,
        price = 99.0,
        weight = "2",
        availabilityStatus = "In Stock",
        warrantyInformation = "1 year",
        imageUrl = "https://example.com/image.png",
    )
}

fun productEntity(
    id: Int = 1,
    title: String = "Product",
    loadedAtMillis: Long,
): ProductDetailEntity {
    return ProductDetailEntity(
        id = id,
        title = title,
        description = "Description",
        rating = 4.5,
        price = 99.0,
        weight = "2",
        availabilityStatus = "In Stock",
        warrantyInformation = "1 year",
        imageUrl = "https://example.com/image.png",
        loadedAtMillis = loadedAtMillis,
    )
}
