package com.example.productsstore.presentation

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isEnabled
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.productsstore.R
import com.example.productsstore.di.AppGraph
import com.example.productsstore.presentation.cart.CartActivity
import org.hamcrest.Matchers.not
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CartActivityTest {
    @After
    fun tearDown() {
        AppGraph.clearRepositoryOverrides()
    }

    @Test
    fun clearCartButtonIsHiddenWhenCartIsEmpty() {
        AppGraph.setRepositoryOverrides(
            cartRepository = FakeCartRepository(emptyList()),
        )

        ActivityScenario.launch(CartActivity::class.java).use {
            onView(isRoot()).perform(waitForViewUpdate())
            onView(withId(R.id.cart_clear_button)).check(matches(not(isDisplayed())))
        }
    }

    @Test
    fun clearCartButtonIsDisplayedAndEnabledWhenCartHasItems() {
        AppGraph.setRepositoryOverrides(
            cartRepository = FakeCartRepository(listOf(cartItem(productId = 1))),
        )

        ActivityScenario.launch(CartActivity::class.java).use {
            onView(isRoot()).perform(waitForViewUpdate())
            onView(withId(R.id.cart_clear_button)).check(matches(isDisplayed()))
            onView(withId(R.id.cart_clear_button)).check(matches(isEnabled()))
        }
    }

    @Test
    fun cartListDisplaysCorrectItemCount() {
        AppGraph.setRepositoryOverrides(
            cartRepository = FakeCartRepository(
                listOf(
                    cartItem(productId = 1),
                    cartItem(productId = 2),
                    cartItem(productId = 3),
                ),
            ),
        )

        ActivityScenario.launch(CartActivity::class.java).use {
            onView(isRoot()).perform(waitForViewUpdate())
            onView(withId(R.id.cart_list)).check(matches(hasRecyclerViewItemCount(3)))
        }
    }
}
