package com.example.productsstore.presentation.products

import com.example.productsstore.domain.model.CartItem
import com.example.productsstore.domain.model.ProductSummary
import com.example.productsstore.domain.model.ProductsPage
import com.example.productsstore.presentation.elm.ElmResult

data class ProductsState(
    val products: List<ProductSummary> = emptyList(),
    val pageSize: Int = DEFAULT_PAGE_SIZE,
    val total: Int? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val endReached: Boolean = false,
    val statusMessage: String? = null,
    val showRetry: Boolean = false,
) {
    companion object {
        const val DEFAULT_PAGE_SIZE = 20
    }
}

enum class ProductsLoadMode {
    APPEND,
    REFRESH,
}

sealed interface ProductsIntent {
    data object LoadNextPageRequested : ProductsIntent
    data object RefreshRequested : ProductsIntent
    data object RetryClicked : ProductsIntent
    data class ProductsLoaded(
        val page: ProductsPage,
        val mode: ProductsLoadMode,
    ) : ProductsIntent

    data class ProductsLoadFailed(val message: String) : ProductsIntent
    data class ProductClicked(val productId: Int) : ProductsIntent
    data object CartClicked : ProductsIntent
    data class AddToCartClicked(val product: ProductSummary) : ProductsIntent
    data class ProductAddedToCart(val item: CartItem) : ProductsIntent
    data class AddToCartFailed(val message: String) : ProductsIntent
}

sealed interface ProductsEffect {
    data class LoadProducts(
        val limit: Int,
        val skip: Int,
        val mode: ProductsLoadMode,
    ) : ProductsEffect

    data class AddProductToCart(val product: ProductSummary) : ProductsEffect
    data class NavigateToDetails(val productId: Int) : ProductsEffect
    data object NavigateToCart : ProductsEffect
    data class ShowNotification(val message: String) : ProductsEffect
}

object ProductsUpdate {
    fun update(
        state: ProductsState,
        intent: ProductsIntent,
    ): ElmResult<ProductsState, ProductsEffect> {
        return when (intent) {
            ProductsIntent.LoadNextPageRequested -> loadNextPage(state)
            ProductsIntent.RefreshRequested -> refresh(state)
            ProductsIntent.RetryClicked -> retry(state)
            is ProductsIntent.ProductsLoaded -> productsLoaded(state, intent.page, intent.mode)
            is ProductsIntent.ProductsLoadFailed -> productsLoadFailed(state, intent.message)
            is ProductsIntent.ProductClicked -> ElmResult(
                state = state,
                effects = listOf(ProductsEffect.NavigateToDetails(intent.productId)),
            )
            ProductsIntent.CartClicked -> ElmResult(
                state = state,
                effects = listOf(ProductsEffect.NavigateToCart),
            )
            is ProductsIntent.AddToCartClicked -> ElmResult(
                state = state,
                effects = listOf(ProductsEffect.AddProductToCart(intent.product)),
            )
            is ProductsIntent.ProductAddedToCart -> ElmResult(
                state = state,
                effects = listOf(
                    ProductsEffect.ShowNotification(
                        "Товар добавлен в корзину: ${intent.item.title} (${intent.item.quantity} шт.)",
                    ),
                ),
            )
            is ProductsIntent.AddToCartFailed -> ElmResult(
                state = state,
                effects = listOf(ProductsEffect.ShowNotification(intent.message)),
            )
        }
    }

    private fun loadNextPage(state: ProductsState): ElmResult<ProductsState, ProductsEffect> {
        if (state.isLoading || state.endReached) {
            return ElmResult(state)
        }

        val nextState = state.copy(
            isLoading = true,
            isRefreshing = false,
            statusMessage = null,
            showRetry = false,
        )
        return ElmResult(
            state = nextState,
            effects = listOf(
                ProductsEffect.LoadProducts(
                    limit = state.pageSize,
                    skip = state.products.size,
                    mode = ProductsLoadMode.APPEND,
                ),
            ),
        )
    }

    private fun refresh(state: ProductsState): ElmResult<ProductsState, ProductsEffect> {
        if (state.isLoading) {
            return ElmResult(state)
        }

        val nextState = state.copy(
            isLoading = true,
            isRefreshing = true,
            endReached = false,
            statusMessage = null,
            showRetry = false,
        )
        return ElmResult(
            state = nextState,
            effects = listOf(
                ProductsEffect.LoadProducts(
                    limit = state.pageSize,
                    skip = 0,
                    mode = ProductsLoadMode.REFRESH,
                ),
            ),
        )
    }

    private fun retry(state: ProductsState): ElmResult<ProductsState, ProductsEffect> {
        if (state.products.isEmpty()) {
            return loadNextPage(state.copy(endReached = false))
        }
        return loadNextPage(state)
    }

    private fun productsLoaded(
        state: ProductsState,
        page: ProductsPage,
        mode: ProductsLoadMode,
    ): ElmResult<ProductsState, ProductsEffect> {
        val products = when (mode) {
            ProductsLoadMode.APPEND -> state.products + page.products
            ProductsLoadMode.REFRESH -> page.products
        }
        val endReached = page.products.isEmpty() || products.size >= page.total
        val statusMessage = if (endReached) {
            "Загружено ${products.size} из ${page.total}"
        } else {
            null
        }
        return ElmResult(
            state = state.copy(
                products = products,
                total = page.total,
                isLoading = false,
                isRefreshing = false,
                endReached = endReached,
                statusMessage = statusMessage,
                showRetry = false,
            ),
        )
    }

    private fun productsLoadFailed(
        state: ProductsState,
        message: String,
    ): ElmResult<ProductsState, ProductsEffect> {
        val hasProducts = state.products.isNotEmpty()
        val effects = if (hasProducts) {
            listOf(ProductsEffect.ShowNotification(message))
        } else {
            emptyList()
        }

        return ElmResult(
            state = state.copy(
                isLoading = false,
                isRefreshing = false,
                statusMessage = if (hasProducts) null else message,
                showRetry = true,
            ),
            effects = effects,
        )
    }
}
