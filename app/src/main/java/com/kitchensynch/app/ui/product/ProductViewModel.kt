package com.kitchensynch.app.ui.product

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.kitchensynch.app.data.api.EndpointMode
import com.kitchensynch.app.data.api.ServerConfig
import com.kitchensynch.app.data.model.ProductItem
import com.kitchensynch.app.data.repository.ProductDataSource
import com.kitchensynch.app.data.repository.ProductRepository
import java.util.concurrent.Executors

data class ProductUiState(
    val isLoading: Boolean = false,
    val allProducts: List<ProductItem> = emptyList(),
    val filteredProducts: List<ProductItem> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String = ALL_CATEGORY,
    val searchQuery: String = "",
    val dataSource: ProductDataSource = ProductDataSource.LIVE_PUBLIC_API,
    val estimatedWaitMinutes: Int = 0,
    val isRushHour: Boolean = false,
    val activeEndpointUrl: String = ServerConfig.DEFAULT_BASE_URL,
    val offlineInfoMessage: String? = null,
    val hasLoadedOnce: Boolean = false
) {
    val availableCount: Int
        get() = allProducts.count { it.isAvailable }

    companion object {
        const val ALL_CATEGORY = "Semua"
    }
}

class ProductViewModel(application: Application) : AndroidViewModel(application) {

    val serverConfig = ServerConfig(application)
    private val repository = ProductRepository(serverConfig)
    private val executor = Executors.newSingleThreadExecutor()

    private val _uiState = MutableLiveData(
        ProductUiState(activeEndpointUrl = serverConfig.baseUrl)
    )
    val uiState: LiveData<ProductUiState> = _uiState

    init {
        loadProducts()
    }

    fun loadProducts() {
        val current = _uiState.value ?: ProductUiState()
        _uiState.value = current.copy(isLoading = true)

        executor.execute {
            val result = repository.fetchProductsSync()
            val latest = _uiState.value ?: ProductUiState()
            val validCategory = if (
                latest.selectedCategory == ProductUiState.ALL_CATEGORY ||
                result.categories.any { it.equals(latest.selectedCategory, ignoreCase = true) }
            ) {
                latest.selectedCategory
            } else {
                ProductUiState.ALL_CATEGORY
            }

            val filtered = applyFilter(
                products = result.products,
                category = validCategory,
                query = latest.searchQuery
            )

            _uiState.postValue(
                latest.copy(
                    isLoading = false,
                    allProducts = result.products,
                    filteredProducts = filtered,
                    categories = result.categories,
                    selectedCategory = validCategory,
                    dataSource = result.source,
                    estimatedWaitMinutes = result.estimatedWaitMinutes,
                    isRushHour = result.isRushHour,
                    activeEndpointUrl = result.activeEndpointUrl,
                    offlineInfoMessage = result.infoMessage,
                    hasLoadedOnce = true
                )
            )
        }
    }

    fun selectCategory(category: String) {
        val current = _uiState.value ?: return
        if (current.selectedCategory == category) return
        _uiState.value = current.copy(
            selectedCategory = category,
            filteredProducts = applyFilter(current.allProducts, category, current.searchQuery)
        )
    }

    fun setSearchQuery(query: String) {
        val current = _uiState.value ?: return
        if (current.searchQuery == query) return
        _uiState.value = current.copy(
            searchQuery = query,
            filteredProducts = applyFilter(current.allProducts, current.selectedCategory, query)
        )
    }

    fun updateServerSettings(baseUrl: String, tenantId: String, mode: EndpointMode) {
        serverConfig.baseUrl = baseUrl
        serverConfig.tenantId = tenantId
        serverConfig.endpointMode = mode
        loadProducts()
    }

    fun resetServerSettings() {
        serverConfig.resetToDefault()
        loadProducts()
    }

    private fun applyFilter(
        products: List<ProductItem>,
        category: String,
        query: String
    ): List<ProductItem> {
        val trimmedQuery = query.trim().lowercase()
        return products.filter { item ->
            val categoryMatch = category == ProductUiState.ALL_CATEGORY ||
                item.category.equals(category, ignoreCase = true)

            val queryMatch = trimmedQuery.isEmpty() ||
                item.name.lowercase().contains(trimmedQuery) ||
                item.category.lowercase().contains(trimmedQuery) ||
                item.displayStation.lowercase().contains(trimmedQuery) ||
                item.description.lowercase().contains(trimmedQuery)

            categoryMatch && queryMatch
        }
    }

    override fun onCleared() {
        super.onCleared()
        executor.shutdownNow()
    }
}
