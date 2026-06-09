package com.example.productsstore.presentation.detail

import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.productsstore.R
import com.example.productsstore.di.AppGraph
import com.example.productsstore.domain.model.ProductDetail
import com.example.productsstore.presentation.common.asUsd
import com.example.productsstore.presentation.common.bold
import com.example.productsstore.presentation.common.createOfflineBanner
import com.example.productsstore.presentation.common.dp
import com.example.productsstore.presentation.common.OfflineBannerController
import com.example.productsstore.presentation.common.show
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class ProductDetailActivity : AppCompatActivity() {
    private val productRepository by lazy { AppGraph.productRepository(applicationContext) }

    private lateinit var progressBar: ProgressBar
    private lateinit var content: LinearLayout
    private lateinit var errorText: TextView
    private lateinit var retryButton: Button
    private lateinit var offlineBannerController: OfflineBannerController

    private var state = ProductDetailState()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(createContentView())
        dispatch(
            ProductDetailIntent.ScreenOpened(
                intent.getIntExtra(EXTRA_PRODUCT_ID, 0),
            ),
        )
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
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
        }

        val toolbar = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(8), dp(12), dp(16), dp(8))
        }

        val backButton = ImageButton(this).apply {
            setImageResource(R.drawable.ic_arrow_back_24)
            contentDescription = "Назад"
            background = null
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setOnClickListener { dispatch(ProductDetailIntent.BackClicked) }
        }

        val toolbarTitle = TextView(this).apply {
            text = "Детали товара"
            textSize = 22f
            bold()
            layoutParams = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f,
            )
        }

        toolbar.addView(backButton)
        toolbar.addView(toolbarTitle)

        val offlineBanner = createOfflineBanner()
        offlineBannerController = OfflineBannerController(this, offlineBanner)

        progressBar = ProgressBar(this).apply {
            id = R.id.product_detail_progress
            isIndeterminate = true
            show(false)
        }

        content = LinearLayout(this).apply {
            id = R.id.product_detail_content
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(8), dp(18), dp(24))
            show(false)
        }

        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f,
            )
            addView(content)
        }

        errorText = TextView(this).apply {
            id = R.id.product_detail_error
            gravity = Gravity.CENTER
            textSize = 15f
            setPadding(dp(20), dp(12), dp(20), dp(8))
            show(false)
        }

        retryButton = Button(this).apply {
            id = R.id.product_detail_retry_button
            text = "Повторить"
            setOnClickListener { dispatch(ProductDetailIntent.RetryClicked) }
            show(false)
        }

        val statusPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(8), dp(16), dp(16))
            addView(progressBar)
            addView(errorText)
            addView(retryButton)
        }

        root.addView(toolbar)
        root.addView(offlineBanner)
        root.addView(scrollView)
        root.addView(statusPanel)
        renderState()
        return root
    }

    private fun dispatch(intent: ProductDetailIntent) {
        val result = ProductDetailUpdate.update(state, intent)
        state = result.state
        renderState()
        result.effects.forEach(::handleEffect)
    }

    private fun handleEffect(effect: ProductDetailEffect) {
        when (effect) {
            is ProductDetailEffect.LoadProduct -> loadProduct(effect.productId)
            ProductDetailEffect.Finish -> finish()
        }
    }

    private fun loadProduct(productId: Int) {
        lifecycleScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    productRepository.getProductDetail(productId)
                }
                dispatch(ProductDetailIntent.ProductLoaded(result))
            } catch (error: Exception) {
                if (error is CancellationException) throw error

                dispatch(
                    ProductDetailIntent.ProductLoadFailed(
                        error.message ?: "Не удалось загрузить товар",
                    ),
                )
            }
        }
    }

    private fun renderState() {
        progressBar.show(state.isLoading)

        val product = state.product
        if (product == null || state.isLoading) {
            content.show(false)
            content.removeAllViews()
        } else {
            renderProduct(product)
            content.show(true)
        }

        val error = state.errorMessage
        errorText.text = error.orEmpty()
        errorText.show(error != null)
        retryButton.show(error != null && state.productId > 0 && !state.isLoading)
    }

    private fun renderProduct(detail: ProductDetail) {
        content.removeAllViews()
        if (detail.imageUrl.isNotBlank()) {
            val image = ImageView(this).apply {
                id = R.id.product_detail_image
                scaleType = ImageView.ScaleType.CENTER_CROP
                contentDescription = detail.title
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(220),
                ).apply {
                    bottomMargin = dp(14)
                }
            }
            content.addView(image)
            Glide.with(this)
                .load(detail.imageUrl)
                .centerCrop()
                .into(image)
        }
        content.addView(
            TextView(this).apply {
                text = detail.title
                textSize = 28f
                bold()
                setPadding(0, 0, 0, dp(14))
            },
        )
        if (detail.isStale) {
            content.addView(
                TextView(this).apply {
                    text = "Данные устарели"
                    textSize = 15f
                    bold()
                    setPadding(0, 0, 0, dp(10))
                },
            )
        }
        content.addView(field("Описание", detail.description))
        content.addView(field("Рейтинг", String.format(Locale.US, "%.2f", detail.rating)))
        content.addView(field("Цена", detail.price.asUsd()))
        content.addView(field("Вес", detail.weight))
        content.addView(field("Доступность", detail.availabilityStatus))
        content.addView(field("Гарантия", detail.warrantyInformation))
    }

    private fun field(label: String, value: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(8), 0, dp(8))
            addView(
                TextView(this@ProductDetailActivity).apply {
                    text = label
                    textSize = 13f
                    alpha = 0.62f
                },
            )
            addView(
                TextView(this@ProductDetailActivity).apply {
                    text = value
                    textSize = 17f
                    setPadding(0, dp(3), 0, 0)
                },
            )
        }
    }

    companion object {
        const val EXTRA_PRODUCT_ID = "product_id"
    }
}
