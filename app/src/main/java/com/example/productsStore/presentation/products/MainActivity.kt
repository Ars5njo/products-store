package com.example.productsstore.presentation.products

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.productsstore.R
import com.example.productsstore.di.AppGraph
import com.example.productsstore.presentation.cart.CartActivity
import com.example.productsstore.presentation.common.bold
import com.example.productsstore.presentation.common.createOfflineBanner
import com.example.productsstore.presentation.common.dp
import com.example.productsstore.presentation.common.OfflineBannerController
import com.example.productsstore.presentation.common.show
import com.example.productsstore.presentation.detail.ProductDetailActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max

class MainActivity : AppCompatActivity() {
    private val productRepository by lazy { AppGraph.productRepository(applicationContext) }
    private val cartRepository by lazy { AppGraph.cartRepository(applicationContext) }

    private lateinit var adapter: ProductAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var statusText: TextView
    private lateinit var retryButton: Button
    private lateinit var refreshButton: Button
    private lateinit var offlineBannerController: OfflineBannerController

    private var state = ProductsState()
    private var pageSize = ProductsState.DEFAULT_PAGE_SIZE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pageSize = calculateInitialLimit()
        state = state.copy(pageSize = pageSize)
        setContentView(createContentView())
        dispatch(ProductsIntent.LoadNextPageRequested)
    }

    override fun onStart() {
        super.onStart()
        offlineBannerController.start()
    }

    override fun onStop() {
        offlineBannerController.stop()
        super.onStop()
    }

    private fun createContentView(): LinearLayout {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(10), 0, dp(10))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
        }

        val title = TextView(this).apply {
            text = "Товары"
            textSize = 28f
            bold()
            layoutParams = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f,
            )
        }

        refreshButton = Button(this).apply {
            text = "Обновить"
            isAllCaps = false
            setOnClickListener {
                dispatch(ProductsIntent.RefreshRequested)
            }
        }

        val cartButton = Button(this).apply {
            text = "Корзина"
            isAllCaps = false
            setOnClickListener {
                dispatch(ProductsIntent.CartClicked)
            }
        }

        val header = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(16), dp(8), dp(16), dp(2))
            addView(title)
            addView(refreshButton)
            addView(cartButton)
        }

        val offlineBanner = createOfflineBanner()
        offlineBannerController = OfflineBannerController(this, offlineBanner)

        val subtitle = TextView(this).apply {
            text = "Загружается по $pageSize карточек"
            textSize = 14f
            alpha = 0.7f
            setPadding(dp(16), 0, dp(16), dp(10))
        }

        adapter = ProductAdapter(
            onProductClick = { product ->
                dispatch(ProductsIntent.ProductClicked(product.id))
            },
            onAddToCartClick = { product ->
                dispatch(ProductsIntent.AddToCartClicked(product))
            },
        )

        recyclerView = RecyclerView(this).apply {
            id = R.id.products_list
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
            clipToPadding = false
            setPadding(0, 0, 0, dp(8))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f,
            )
            addOnScrollListener(
                object : RecyclerView.OnScrollListener() {
                    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                        super.onScrolled(recyclerView, dx, dy)
                        if (dy > 0) {
                            maybeLoadMore()
                        }
                    }
                },
            )
        }

        progressBar = ProgressBar(this).apply {
            id = R.id.products_progress
            isIndeterminate = true
            show(false)
        }

        statusText = TextView(this).apply {
            id = R.id.products_status
            gravity = Gravity.CENTER
            textSize = 14f
            alpha = 0.74f
            setPadding(dp(16), dp(4), dp(16), dp(4))
            show(false)
        }

        retryButton = Button(this).apply {
            id = R.id.products_retry_button
            text = "Повторить"
            setOnClickListener { dispatch(ProductsIntent.RetryClicked) }
            show(false)
        }

        val statusPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(4), dp(16), dp(4))
            addView(progressBar)
            addView(statusText)
            addView(retryButton)
        }

        root.addView(header)
        root.addView(offlineBanner)
        root.addView(subtitle)
        root.addView(recyclerView)
        root.addView(statusPanel)
        renderState()
        return root
    }

    private fun maybeLoadMore() {
        if (state.isLoading || state.endReached || state.products.isEmpty()) return

        val manager = recyclerView.layoutManager as LinearLayoutManager
        val lastVisiblePosition = manager.findLastVisibleItemPosition()
        val triggerPosition = state.products.size - max(1, state.pageSize / 4)

        if (lastVisiblePosition >= triggerPosition) {
            dispatch(ProductsIntent.LoadNextPageRequested)
        }
    }

    private fun dispatch(intent: ProductsIntent) {
        val result = ProductsUpdate.update(state, intent)
        state = result.state
        renderState()
        result.effects.forEach(::handleEffect)
    }

    private fun handleEffect(effect: ProductsEffect) {
        when (effect) {
            is ProductsEffect.LoadProducts -> loadProducts(effect)
            is ProductsEffect.AddProductToCart -> addToCart(effect)
            is ProductsEffect.NavigateToDetails -> {
                startActivity(
                    Intent(this, ProductDetailActivity::class.java)
                        .putExtra(ProductDetailActivity.EXTRA_PRODUCT_ID, effect.productId),
                )
            }
            ProductsEffect.NavigateToCart -> {
                startActivity(Intent(this@MainActivity, CartActivity::class.java))
            }
            is ProductsEffect.ShowNotification -> {
                Toast.makeText(this@MainActivity, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadProducts(effect: ProductsEffect.LoadProducts) {
        lifecycleScope.launch {
            try {
                val page = withContext(Dispatchers.IO) {
                    productRepository.getProducts(limit = effect.limit, skip = effect.skip)
                }
                dispatch(ProductsIntent.ProductsLoaded(page, effect.mode))
            } catch (error: Exception) {
                if (error is CancellationException) throw error

                dispatch(
                    ProductsIntent.ProductsLoadFailed(
                        error.message ?: "Не удалось загрузить товары",
                    ),
                )
            }
        }
    }

    private fun addToCart(effect: ProductsEffect.AddProductToCart) {
        lifecycleScope.launch {
            try {
                val item = withContext(Dispatchers.IO) {
                    cartRepository.addProduct(effect.product)
                }
                dispatch(ProductsIntent.ProductAddedToCart(item))
            } catch (error: Exception) {
                if (error is CancellationException) throw error

                dispatch(
                    ProductsIntent.AddToCartFailed(
                        error.message ?: "Не удалось добавить товар в корзину",
                    ),
                )
            }
        }
    }

    private fun renderState() {
        adapter.submitProducts(state.products)
        progressBar.show(state.isLoading)

        val message = state.statusMessage
        statusText.text = message.orEmpty()
        statusText.show(message != null)
        retryButton.show(state.showRetry && !state.isLoading)
        refreshButton.isEnabled = !state.isLoading && state.products.isNotEmpty()
    }

    private fun calculateInitialLimit(): Int {
        val estimatedCardHeight = dp(104)
        val visibleCards = max(1, resources.displayMetrics.heightPixels / estimatedCardHeight)
        return (visibleCards * 2).coerceAtLeast(12)
    }
}
