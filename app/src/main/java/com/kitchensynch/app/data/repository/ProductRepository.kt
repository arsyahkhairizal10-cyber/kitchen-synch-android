package com.kitchensynch.app.data.repository

import com.kitchensynch.app.data.api.EndpointMode
import com.kitchensynch.app.data.api.RetrofitClient
import com.kitchensynch.app.data.api.ServerConfig
import com.kitchensynch.app.data.model.ProductItem

enum class ProductDataSource {
    LIVE_PUBLIC_API,
    LIVE_MENUS_API,
    OFFLINE_FALLBACK
}

data class ProductFetchResult(
    val products: List<ProductItem>,
    val categories: List<String>,
    val source: ProductDataSource,
    val estimatedWaitMinutes: Int = 0,
    val isRushHour: Boolean = false,
    val activeEndpointUrl: String = "",
    val infoMessage: String? = null
)

/**
 * Repository utama untuk memuat daftar produk dari API Kitchen Synch
 * (`GET /api/public/menus` & `GET /api/menus`) dengan dukungan otomatis
 * perangkat fisik (USB `adb reverse` -> 127.0.0.1:3000), emulator (`10.0.2.2:3000`),
 * serta fallback aman apabila server offline.
 */
class ProductRepository(private val serverConfig: ServerConfig) {

    fun fetchProductsSync(): ProductFetchResult {
        val primaryBaseUrl = serverConfig.baseUrl
        val tenantId = serverConfig.tenantId
        val mode = serverConfig.endpointMode

        val candidateUrls = buildList {
            if (primaryBaseUrl == ServerConfig.DEFAULT_BASE_URL) {
                add(ServerConfig.LOCALHOST_BASE_URL)
                add(ServerConfig.DEFAULT_BASE_URL)
            } else {
                add(primaryBaseUrl)
            }
        }

        var lastError = "Server lokal tidak dapat dijangkau."

        for (baseUrl in candidateUrls) {
            try {
                val api = RetrofitClient.getService(baseUrl)

                if (mode == EndpointMode.PUBLIC_MENUS && tenantId.isNotBlank()) {
                    val publicCall = api.getPublicMenus(tenantId).execute()
                    val body = publicCall.body()
                    if (publicCall.isSuccessful && body != null) {
                        val endpointDesc = "${baseUrl}api/public/menus"
                        val mapped = body.menus.orEmpty()
                            .map { it.toDomain("Live API • /api/public/menus") }
                            .filter { it.id.isNotBlank() && it.name.isNotBlank() }

                        if (mapped.isNotEmpty()) {
                            val cats = extractCategories(body.categories.orEmpty(), mapped)
                            return ProductFetchResult(
                                products = mapped,
                                categories = cats,
                                source = ProductDataSource.LIVE_PUBLIC_API,
                                estimatedWaitMinutes = (body.estimatedWaitMinutes ?: 0).coerceAtLeast(0),
                                isRushHour = body.isRushHour == true,
                                activeEndpointUrl = endpointDesc
                            )
                        }
                    }
                }

                // Fallback ke GET /api/menus (mengembalikan semua menu atau per tenant)
                val tenantFilter = if (mode == EndpointMode.ALL_MENUS) null else tenantId.ifBlank { null }
                val menusCall = api.getMenus(tenantFilter).execute()
                val listBody = menusCall.body()
                if (menusCall.isSuccessful && listBody != null) {
                    val endpointDesc = "${baseUrl}api/menus"
                    val mapped = listBody
                        .map { it.toDomain("Live API • /api/menus") }
                        .filter { it.id.isNotBlank() && it.name.isNotBlank() }

                    if (mapped.isNotEmpty()) {
                        return ProductFetchResult(
                            products = mapped,
                            categories = extractCategories(emptyList(), mapped),
                            source = ProductDataSource.LIVE_MENUS_API,
                            estimatedWaitMinutes = mapped.maxOfOrNull { it.displayPrepMinutes } ?: 0,
                            isRushHour = false,
                            activeEndpointUrl = endpointDesc
                        )
                    }

                    // Jika filter tenant menghasilkan kosong, coba ambil semua outlet tanpa filter
                    if (tenantFilter != null) {
                        val allCall = api.getMenus(null).execute()
                        val allBody = allCall.body()
                        if (allCall.isSuccessful && !allBody.isNullOrEmpty()) {
                            val allMapped = allBody
                                .map { it.toDomain("Live API • /api/menus") }
                                .filter { it.id.isNotBlank() && it.name.isNotBlank() }
                            return ProductFetchResult(
                                products = allMapped,
                                categories = extractCategories(emptyList(), allMapped),
                                source = ProductDataSource.LIVE_MENUS_API,
                                estimatedWaitMinutes = allMapped.maxOfOrNull { it.displayPrepMinutes } ?: 0,
                                isRushHour = false,
                                activeEndpointUrl = endpointDesc
                            )
                        }
                    }
                }

                lastError = "Server merespons HTTP ${menusCall.code()} atau data kosong."
            } catch (ex: Exception) {
                lastError = ex.localizedMessage ?: "Server lokal tidak dapat dijangkau."
            }
        }

        return buildOfflineFallback(
            baseUrl = primaryBaseUrl,
            reason = lastError
        )
    }

    private fun buildOfflineFallback(baseUrl: String, reason: String): ProductFetchResult {
        val fallbackItems = FallbackProductData.seedProducts
        return ProductFetchResult(
            products = fallbackItems,
            categories = extractCategories(emptyList(), fallbackItems),
            source = ProductDataSource.OFFLINE_FALLBACK,
            estimatedWaitMinutes = fallbackItems.maxOfOrNull { it.displayPrepMinutes } ?: 8,
            isRushHour = false,
            activeEndpointUrl = baseUrl,
            infoMessage = "Server $baseUrl belum aktif ($reason). Menampilkan katalog fallback Kitchen Synch."
        )
    }

    private fun extractCategories(
        apiCategories: List<String>,
        products: List<ProductItem>
    ): List<String> {
        val unique = linkedSetOf<String>()
        apiCategories.forEach { cat ->
            val trimmed = cat.trim()
            if (trimmed.isNotEmpty()) unique.add(trimmed)
        }
        products.forEach { item ->
            val trimmed = item.category.trim()
            if (trimmed.isNotEmpty()) unique.add(trimmed)
        }
        return unique.toList()
    }
}
