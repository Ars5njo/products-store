package com.example.productsstore.data.repository

import com.example.productsstore.data.local.dao.ProductDetailDao
import com.example.productsstore.data.mapper.toDomain
import com.example.productsstore.data.mapper.toEntity
import com.example.productsstore.data.remote.ProductRemoteDataSource
import com.example.productsstore.domain.model.ProductsPage
import com.example.productsstore.domain.repository.ProductDetailLoadResult
import com.example.productsstore.domain.repository.ProductRepository
import kotlinx.coroutines.CancellationException

class ProductRepositoryImpl(
    private val remoteDataSource: ProductRemoteDataSource,
    private val detailDao: ProductDetailDao,
    private val clock: () -> Long = System::currentTimeMillis,
) : ProductRepository {
    override fun getProducts(limit: Int, skip: Int): ProductsPage {
        return remoteDataSource.loadProducts(limit = limit, skip = skip).toDomain()
    }

    override fun getProductDetail(id: Int): ProductDetailLoadResult {
        val cached = detailDao.getById(id)
        val now = clock()

        if (cached != null && now - cached.loadedAtMillis < CACHE_TTL_MILLIS) {
            return ProductDetailLoadResult.Data(cached.toDomain())
        }

        return try {
            val entity = remoteDataSource.loadProduct(id).toEntity(loadedAtMillis = now)
            detailDao.upsert(entity)
            ProductDetailLoadResult.Data(entity.toDomain())
        } catch (error: Exception) {
            if (error is CancellationException) throw error

            if (cached != null) {
                ProductDetailLoadResult.Data(cached.toDomain(isStale = true))
            } else {
                ProductDetailLoadResult.Error(
                    message = error.message ?: "Не удалось загрузить товар",
                    cause = error,
                )
            }
        }
    }

    companion object {
        const val CACHE_TTL_MILLIS = 24L * 60L * 60L * 1000L
    }
}
