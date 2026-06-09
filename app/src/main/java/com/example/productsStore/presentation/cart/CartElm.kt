package com.example.productsstore.presentation.cart

import com.example.productsstore.domain.model.CartItem
import com.example.productsstore.presentation.elm.ElmResult

data class CartState(
    val items: List<CartItem> = emptyList(),
    val isLoading: Boolean = false,
    val isReminderEnabled: Boolean = false,
) {
    val hasItems: Boolean
        get() = items.isNotEmpty()
}

sealed interface CartIntent {
    data object ScreenShown : CartIntent
    data class CartLoaded(
        val items: List<CartItem>,
        val isReminderEnabled: Boolean,
    ) : CartIntent

    data class ReminderCheckedChanged(val isChecked: Boolean) : CartIntent
    data object ClearClicked : CartIntent
    data object CartCleared : CartIntent
    data class ItemClicked(val productId: Int) : CartIntent
    data object BackClicked : CartIntent
}

sealed interface CartEffect {
    data object LoadCart : CartEffect
    data object ClearCart : CartEffect
    data class EnablePurchaseReminders(val items: List<CartItem>) : CartEffect
    data object DisablePurchaseReminders : CartEffect
    data class NavigateToDetails(val productId: Int) : CartEffect
    data object Finish : CartEffect
}

object CartUpdate {
    fun update(
        state: CartState,
        intent: CartIntent,
    ): ElmResult<CartState, CartEffect> {
        return when (intent) {
            CartIntent.ScreenShown -> ElmResult(
                state = state.copy(isLoading = true),
                effects = listOf(CartEffect.LoadCart),
            )
            is CartIntent.CartLoaded -> ElmResult(
                state = state.copy(
                    items = intent.items,
                    isLoading = false,
                    isReminderEnabled = intent.isReminderEnabled && intent.items.isNotEmpty(),
                ),
            )
            is CartIntent.ReminderCheckedChanged -> {
                when {
                    intent.isChecked && state.hasItems -> ElmResult(
                        state = state.copy(isReminderEnabled = true),
                        effects = listOf(CartEffect.EnablePurchaseReminders(state.items)),
                    )
                    intent.isChecked -> ElmResult(state.copy(isReminderEnabled = false))
                    else -> ElmResult(
                        state = state.copy(isReminderEnabled = false),
                        effects = listOf(CartEffect.DisablePurchaseReminders),
                    )
                }
            }
            CartIntent.ClearClicked -> {
                if (!state.hasItems || state.isLoading) {
                    ElmResult(state)
                } else {
                    ElmResult(
                        state = state.copy(isLoading = true),
                        effects = listOf(CartEffect.ClearCart),
                    )
                }
            }
            CartIntent.CartCleared -> ElmResult(
                state = state.copy(
                    items = emptyList(),
                    isLoading = false,
                    isReminderEnabled = false,
                ),
            )
            is CartIntent.ItemClicked -> ElmResult(
                state = state,
                effects = listOf(CartEffect.NavigateToDetails(intent.productId)),
            )
            CartIntent.BackClicked -> ElmResult(
                state = state,
                effects = listOf(CartEffect.Finish),
            )
        }
    }
}
