package com.example.productsstore.data.repository

import com.example.productsstore.data.local.dao.CartDao
import com.example.productsstore.data.local.model.CartItemEntity
import com.example.productsstore.domain.model.ProductSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CartRepositoryImplTest {
    @Test
    fun firstProductAddCreatesNewRecord() {
        val dao = FakeCartDao()
        val repository = CartRepositoryImpl(dao)

        repository.addProduct(productSummary(id = 1, title = "Phone"))

        assertEquals(1, dao.items.size)
        assertEquals(1, dao.items.getValue(1).quantity)
        assertEquals("Phone", dao.items.getValue(1).title)
    }

    @Test
    fun repeatedProductAddIncreasesQuantityWithoutDuplicate() {
        val dao = FakeCartDao()
        val repository = CartRepositoryImpl(dao)

        repository.addProduct(productSummary(id = 1, title = "Phone"))
        repository.addProduct(productSummary(id = 1, title = "Phone"))

        assertEquals(1, dao.items.size)
        assertEquals(2, dao.items.getValue(1).quantity)
    }

    @Test
    fun addingSeveralDifferentProductsStoresAllOfThem() {
        val dao = FakeCartDao()
        val repository = CartRepositoryImpl(dao)

        repository.addProduct(productSummary(id = 1, title = "Phone"))
        repository.addProduct(productSummary(id = 2, title = "Laptop"))
        repository.addProduct(productSummary(id = 3, title = "Watch"))

        assertEquals(3, repository.getItems().size)
        assertTrue(dao.items.containsKey(1))
        assertTrue(dao.items.containsKey(2))
        assertTrue(dao.items.containsKey(3))
    }

    @Test
    fun clearCartRemovesAllRecords() {
        val dao = FakeCartDao()
        val repository = CartRepositoryImpl(dao)

        repository.addProduct(productSummary(id = 1, title = "Phone"))
        repository.addProduct(productSummary(id = 2, title = "Laptop"))
        repository.clear()

        assertTrue(repository.getItems().isEmpty())
        assertTrue(dao.items.isEmpty())
    }

    private class FakeCartDao : CartDao {
        val items = mutableMapOf<Int, CartItemEntity>()

        override fun getAll(): List<CartItemEntity> = items.values.toList()

        override fun getByProductId(productId: Int): CartItemEntity? = items[productId]

        override fun upsert(item: CartItemEntity) {
            items[item.productId] = item
        }

        override fun clear() {
            items.clear()
        }
    }
}

private fun productSummary(
    id: Int,
    title: String,
): ProductSummary {
    return ProductSummary(
        id = id,
        title = title,
        price = id * 10.0,
        brand = "Brand $id",
    )
}
