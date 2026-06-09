package com.example.productsstore.presentation.cart

import android.text.TextUtils
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.productsstore.domain.model.CartItem
import com.example.productsstore.presentation.common.asUsd
import com.example.productsstore.presentation.common.bold
import com.example.productsstore.presentation.common.dp
import com.google.android.material.card.MaterialCardView

class CartAdapter(
    private val onItemClick: (CartItem) -> Unit,
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {
    private var items: List<CartItem> = emptyList()

    fun submitItems(items: List<CartItem>) {
        this.items = items
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val context = parent.context
        val card = MaterialCardView(context).apply {
            radius = context.dp(8).toFloat()
            cardElevation = context.dp(1).toFloat()
            useCompatPadding = true
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply {
                setMargins(context.dp(12), context.dp(6), context.dp(12), context.dp(6))
            }
        }

        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(context.dp(16), context.dp(12), context.dp(16), context.dp(12))
        }

        val title = TextView(context).apply {
            textSize = 18f
            bold()
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }

        val quantity = TextView(context).apply {
            textSize = 15f
            alpha = 0.78f
        }

        val total = TextView(context).apply {
            textSize = 16f
            bold()
        }

        content.addView(title)
        content.addView(quantity)
        content.addView(total)
        card.addView(content)

        return CartViewHolder(card, title, quantity, total, onItemClick)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class CartViewHolder(
        private val card: MaterialCardView,
        private val title: TextView,
        private val quantity: TextView,
        private val total: TextView,
        private val onItemClick: (CartItem) -> Unit,
    ) : RecyclerView.ViewHolder(card) {

        fun bind(item: CartItem) {
            title.text = item.title
            quantity.text = "Количество: ${item.quantity}"
            total.text = "Итого: ${(item.price * item.quantity).asUsd()}"
            card.setOnClickListener { onItemClick(item) }
        }
    }
}
