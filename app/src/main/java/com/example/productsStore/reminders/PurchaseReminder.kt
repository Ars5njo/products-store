package com.example.productsstore.reminders

import com.example.productsstore.domain.model.CartItem

data class PurchaseReminder(
    val productId: Int,
    val title: String,
    val quantity: Int,
)

fun CartItem.toPurchaseReminder(): PurchaseReminder {
    return PurchaseReminder(
        productId = productId,
        title = title,
        quantity = quantity,
    )
}
