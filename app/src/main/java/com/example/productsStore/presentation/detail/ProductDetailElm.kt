package com.example.productsstore.presentation.detail

import com.example.productsstore.domain.model.ProductDetail
import com.example.productsstore.domain.repository.ProductDetailLoadResult
import com.example.productsstore.presentation.elm.ElmResult

data class ProductDetailState(
    val productId: Int = 0,
    val product: ProductDetail? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
) {
    val hasImage: Boolean
        get() = product?.imageUrl?.isNotBlank() == true
}

sealed interface ProductDetailIntent {
    data class ScreenOpened(val productId: Int) : ProductDetailIntent
    data object RetryClicked : ProductDetailIntent
    data class ProductLoaded(val result: ProductDetailLoadResult) : ProductDetailIntent
    data class ProductLoadFailed(val message: String) : ProductDetailIntent
    data object BackClicked : ProductDetailIntent
}

sealed interface ProductDetailEffect {
    data class LoadProduct(val productId: Int) : ProductDetailEffect
    data object Finish : ProductDetailEffect
}

object ProductDetailUpdate {
    fun update(
        state: ProductDetailState,
        intent: ProductDetailIntent,
    ): ElmResult<ProductDetailState, ProductDetailEffect> {
        return when (intent) {
            is ProductDetailIntent.ScreenOpened -> openProduct(intent.productId)
            ProductDetailIntent.RetryClicked -> retry(state)
            is ProductDetailIntent.ProductLoaded -> productLoaded(state, intent.result)
            is ProductDetailIntent.ProductLoadFailed -> showError(state, intent.message)
            ProductDetailIntent.BackClicked -> ElmResult(
                state = state,
                effects = listOf(ProductDetailEffect.Finish),
            )
        }
    }

    private fun openProduct(productId: Int): ElmResult<ProductDetailState, ProductDetailEffect> {
        if (productId <= 0) {
            return ElmResult(
                ProductDetailState(
                    productId = productId,
                    errorMessage = "Некорректный ID товара",
                ),
            )
        }

        return ElmResult(
            state = ProductDetailState(
                productId = productId,
                isLoading = true,
            ),
            effects = listOf(ProductDetailEffect.LoadProduct(productId)),
        )
    }

    private fun retry(
        state: ProductDetailState,
    ): ElmResult<ProductDetailState, ProductDetailEffect> {
        if (state.productId <= 0 || state.isLoading) {
            return ElmResult(state)
        }

        return ElmResult(
            state = state.copy(
                product = null,
                isLoading = true,
                errorMessage = null,
            ),
            effects = listOf(ProductDetailEffect.LoadProduct(state.productId)),
        )
    }

    private fun productLoaded(
        state: ProductDetailState,
        result: ProductDetailLoadResult,
    ): ElmResult<ProductDetailState, ProductDetailEffect> {
        return when (result) {
            is ProductDetailLoadResult.Data -> ElmResult(
                state = state.copy(
                    product = result.product,
                    isLoading = false,
                    errorMessage = null,
                ),
            )
            is ProductDetailLoadResult.Error -> showError(state, result.message)
        }
    }

    private fun showError(
        state: ProductDetailState,
        message: String,
    ): ElmResult<ProductDetailState, ProductDetailEffect> {
        return ElmResult(
            state = state.copy(
                product = null,
                isLoading = false,
                errorMessage = message,
            ),
        )
    }
}
