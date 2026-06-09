package com.example.productsstore.presentation.products

import android.text.TextUtils
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.productsstore.domain.model.ProductSummary
import com.example.productsstore.presentation.common.asUsd
import com.example.productsstore.presentation.common.bold
import com.example.productsstore.presentation.common.dp
import com.google.android.material.card.MaterialCardView

class ProductAdapter(
    private val onProductClick: (ProductSummary) -> Unit,
    private val onAddToCartClick: (ProductSummary) -> Unit,
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {
    private var products: List<ProductSummary> = emptyList()

    fun submitProducts(products: List<ProductSummary>) {
        this.products = products
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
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
            minimumHeight = context.dp(92)
            setPadding(context.dp(16), context.dp(12), context.dp(16), context.dp(12))
        }

        val title = TextView(context).apply {
            textSize = 18f
            bold()
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }

        val price = TextView(context).apply {
            textSize = 16f
            bold()
        }

        val id = TextView(context).apply {
            textSize = 13f
            alpha = 0.68f
        }

        val brand = TextView(context).apply {
            textSize = 14f
            alpha = 0.78f
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }

        val addToCartButton = Button(context).apply {
            text = "В корзину"
            isAllCaps = false
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply {
                topMargin = context.dp(8)
            }
        }

        content.addView(title)
        content.addView(price)
        content.addView(id)
        content.addView(brand)
        content.addView(addToCartButton)
        card.addView(content)

        return ProductViewHolder(
            card = card,
            title = title,
            price = price,
            id = id,
            brand = brand,
            addToCartButton = addToCartButton,
            onProductClick = onProductClick,
            onAddToCartClick = onAddToCartClick,
        )
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount(): Int = products.size

    class ProductViewHolder(
        private val card: MaterialCardView,
        private val title: TextView,
        private val price: TextView,
        private val id: TextView,
        private val brand: TextView,
        private val addToCartButton: Button,
        private val onProductClick: (ProductSummary) -> Unit,
        private val onAddToCartClick: (ProductSummary) -> Unit,
    ) : RecyclerView.ViewHolder(card) {

        fun bind(product: ProductSummary) {
            title.text = product.title
            price.text = product.price.asUsd()
            id.text = "ID: ${product.id}"
            brand.text = "Бренд: ${product.brand}"
            card.setOnClickListener { onProductClick(product) }
            addToCartButton.setOnClickListener { onAddToCartClick(product) }
        }
    }
}
