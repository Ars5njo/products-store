package com.example.productsstore.data.mapper

import com.example.productsstore.data.repository.productDto
import com.example.productsstore.data.repository.productEntity
import com.example.productsstore.data.remote.model.ProductSummaryDto
import com.example.productsstore.data.remote.model.ProductsPageDto
import com.example.productsstore.domain.model.ProductDetail
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductMappersTest {
    @Test
    fun mapsProductsPageDtoToDomain() {
        val domain = ProductsPageDto(
            products = listOf(
                ProductSummaryDto(
                    id = 10,
                    title = "Phone",
                    price = 250.0,
                    brand = "Brand",
                ),
            ),
            total = 100,
            skip = 20,
            limit = 10,
        ).toDomain()

        assertEquals(1, domain.products.size)
        assertEquals(10, domain.products.single().id)
        assertEquals("Phone", domain.products.single().title)
        assertEquals(250.0, domain.products.single().price, 0.0)
        assertEquals("Brand", domain.products.single().brand)
        assertEquals(100, domain.total)
        assertEquals(20, domain.skip)
        assertEquals(10, domain.limit)
    }

    @Test
    fun mapsDtoToDomain() {
        val domain = productDto(title = "Mapped").toDomain()

        assertEquals(1, domain.id)
        assertEquals("Mapped", domain.title)
        assertEquals("Description", domain.description)
        assertEquals(4.5, domain.rating, 0.0)
        assertEquals(99.0, domain.price, 0.0)
        assertEquals("2", domain.weight)
        assertEquals("In Stock", domain.availabilityStatus)
        assertEquals("1 year", domain.warrantyInformation)
        assertEquals("https://example.com/image.png", domain.imageUrl)
        assertFalse(domain.isStale)
    }

    @Test
    fun mapsDomainToEntity() {
        val domain = ProductDetail(
            id = 7,
            title = "Domain",
            description = "Domain description",
            rating = 4.8,
            price = 120.0,
            weight = "3",
            availabilityStatus = "Low Stock",
            warrantyInformation = "2 years",
            imageUrl = "https://example.com/domain.png",
        )

        val entity = domain.toEntity(loadedAtMillis = 123L)

        assertEquals(7, entity.id)
        assertEquals("Domain", entity.title)
        assertEquals("Domain description", entity.description)
        assertEquals(4.8, entity.rating, 0.0)
        assertEquals(120.0, entity.price, 0.0)
        assertEquals("3", entity.weight)
        assertEquals("Low Stock", entity.availabilityStatus)
        assertEquals("2 years", entity.warrantyInformation)
        assertEquals("https://example.com/domain.png", entity.imageUrl)
        assertEquals(123L, entity.loadedAtMillis)
    }

    @Test
    fun mapsEntityBackToDomainWithStaleFlag() {
        val domain = productEntity(title = "Cached", loadedAtMillis = 123L).toDomain(isStale = true)

        assertEquals("Cached", domain.title)
        assertTrue(domain.isStale)
    }

    @Test
    fun mapsDtoToEntityWithTimestamp() {
        val entity = productDto(title = "Network").toEntity(loadedAtMillis = 456L)

        assertEquals("Network", entity.title)
        assertEquals(456L, entity.loadedAtMillis)
    }
}
