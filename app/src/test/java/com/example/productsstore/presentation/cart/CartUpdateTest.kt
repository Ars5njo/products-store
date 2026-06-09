package com.example.productsstore.presentation.cart

import com.example.productsstore.domain.model.CartItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CartUpdateTest {
    @Test
    fun screenShownStartsCartLoading() {
        val result = CartUpdate.update(CartState(), CartIntent.ScreenShown)

        assertTrue(result.state.isLoading)
        assertEquals(listOf(CartEffect.LoadCart), result.effects)
    }

    @Test
    fun loadedItemsChangeCartState() {
        val items = listOf(cartItem(productId = 1), cartItem(productId = 2))

        val result = CartUpdate.update(
            CartState(isLoading = true),
            CartIntent.CartLoaded(items, isReminderEnabled = true),
        )

        assertFalse(result.state.isLoading)
        assertEquals(items, result.state.items)
        assertTrue(result.state.hasItems)
        assertTrue(result.state.isReminderEnabled)
    }

    @Test
    fun clearClickProducesEffectOnlyWhenCartHasItems() {
        val emptyResult = CartUpdate.update(CartState(), CartIntent.ClearClicked)
        assertTrue(emptyResult.effects.isEmpty())

        val result = CartUpdate.update(
            CartState(items = listOf(cartItem(productId = 1))),
            CartIntent.ClearClicked,
        )

        assertTrue(result.state.isLoading)
        assertEquals(listOf(CartEffect.ClearCart), result.effects)
    }

    @Test
    fun reminderToggleProducesSchedulingEffectsOnlyWhenCartHasItems() {
        val emptyResult = CartUpdate.update(
            CartState(),
            CartIntent.ReminderCheckedChanged(isChecked = true),
        )
        assertFalse(emptyResult.state.isReminderEnabled)
        assertTrue(emptyResult.effects.isEmpty())

        val items = listOf(cartItem(productId = 1))
        val enabledResult = CartUpdate.update(
            CartState(items = items),
            CartIntent.ReminderCheckedChanged(isChecked = true),
        )
        assertTrue(enabledResult.state.isReminderEnabled)
        assertEquals(listOf(CartEffect.EnablePurchaseReminders(items)), enabledResult.effects)

        val disabledResult = CartUpdate.update(
            enabledResult.state,
            CartIntent.ReminderCheckedChanged(isChecked = false),
        )
        assertFalse(disabledResult.state.isReminderEnabled)
        assertEquals(listOf(CartEffect.DisablePurchaseReminders), disabledResult.effects)
    }

    private fun cartItem(productId: Int): CartItem {
        return CartItem(
            productId = productId,
            title = "Product $productId",
            price = productId * 10.0,
            quantity = productId,
        )
    }
}
