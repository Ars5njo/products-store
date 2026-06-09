package com.example.productsstore.presentation

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import com.example.productsstore.domain.model.CartItem
import com.example.productsstore.domain.model.ProductDetail
import com.example.productsstore.domain.model.ProductSummary
import com.example.productsstore.domain.model.ProductsPage
import com.example.productsstore.domain.repository.CartRepository
import com.example.productsstore.domain.repository.ProductDetailLoadResult
import com.example.productsstore.domain.repository.ProductRepository
import org.hamcrest.Description
import org.hamcrest.Matcher
import org.hamcrest.TypeSafeMatcher

internal class FakeProductRepository(
    private val detailResult: ProductDetailLoadResult,
) : ProductRepository {
    override fun getProducts(limit: Int, skip: Int): ProductsPage {
        return ProductsPage(
            products = emptyList(),
            total = 0,
            skip = skip,
            limit = limit,
        )
    }

    override fun getProductDetail(id: Int): ProductDetailLoadResult = detailResult
}

internal class FakeCartRepository(
    initialItems: List<CartItem>,
) : CartRepository {
    private val items = initialItems.associateBy { it.productId }.toMutableMap()

    override fun getItems(): List<CartItem> = items.values.toList()

    override fun addProduct(product: ProductSummary): CartItem {
        val updated = items[product.id]?.let { item ->
            item.copy(quantity = item.quantity + 1)
        } ?: CartItem(
            productId = product.id,
            title = product.title,
            price = product.price,
            quantity = 1,
        )
        items[product.id] = updated
        return updated
    }

    override fun clear() {
        items.clear()
    }
}

internal fun productDetail(imageUrl: String): ProductDetail {
    return ProductDetail(
        id = 1,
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

internal fun cartItem(productId: Int): CartItem {
    return CartItem(
        productId = productId,
        title = "Product $productId",
        price = productId * 10.0,
        quantity = productId,
    )
}

internal fun waitForViewUpdate(millis: Long = 500L): ViewAction {
    return object : ViewAction {
        override fun getConstraints(): Matcher<View> = isRoot()

        override fun getDescription(): String = "wait for view update"

        override fun perform(uiController: UiController, view: View) {
            uiController.loopMainThreadForAtLeast(millis)
        }
    }
}

internal fun hasRecyclerViewItemCount(expectedCount: Int): Matcher<View> {
    return object : TypeSafeMatcher<View>() {
        override fun describeTo(description: Description) {
            description.appendText("RecyclerView item count $expectedCount")
        }

        override fun matchesSafely(item: View): Boolean {
            return item is RecyclerView && item.adapter?.itemCount == expectedCount
        }
    }
}
