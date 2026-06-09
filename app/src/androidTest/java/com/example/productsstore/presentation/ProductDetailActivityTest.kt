package com.example.productsstore.presentation

import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.productsstore.R
import com.example.productsstore.di.AppGraph
import com.example.productsstore.domain.repository.ProductDetailLoadResult
import com.example.productsstore.presentation.detail.ProductDetailActivity
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductDetailActivityTest {
    @After
    fun tearDown() {
        AppGraph.clearRepositoryOverrides()
    }

    @Test
    fun productImageIsDisplayedWhenUrlIsSet() {
        AppGraph.setRepositoryOverrides(
            productRepository = FakeProductRepository(
                ProductDetailLoadResult.Data(
                    productDetail(imageUrl = "https://example.com/phone.png"),
                ),
            ),
        )

        ActivityScenario.launch<ProductDetailActivity>(detailIntent()).use {
            onView(isRoot()).perform(waitForViewUpdate())
            onView(withId(R.id.product_detail_image)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun productImageIsNotDisplayedWhenUrlIsMissing() {
        AppGraph.setRepositoryOverrides(
            productRepository = FakeProductRepository(
                ProductDetailLoadResult.Data(productDetail(imageUrl = "")),
            ),
        )

        ActivityScenario.launch<ProductDetailActivity>(detailIntent()).use {
            onView(isRoot()).perform(waitForViewUpdate())
            onView(withId(R.id.product_detail_image)).check(doesNotExist())
        }
    }

    private fun detailIntent(): Intent {
        return Intent(
            ApplicationProvider.getApplicationContext(),
            ProductDetailActivity::class.java,
        ).putExtra(ProductDetailActivity.EXTRA_PRODUCT_ID, 1)
    }
}
