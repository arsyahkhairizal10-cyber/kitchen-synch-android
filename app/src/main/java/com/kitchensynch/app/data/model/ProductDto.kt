package com.kitchensynch.app.data.model

import com.google.gson.annotations.SerializedName

/**
 * DTO mentah untuk mem-parsing respons JSON dari backend Kitchen Synch
 * baik endpoint `GET /api/menus` maupun `GET /api/public/menus?tenant_id=...`.
 */
data class ProductDto(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("menu_id")
    val menuIdSnake: String? = null,

    @SerializedName("menuId")
    val menuIdCamel: String? = null,

    @SerializedName("tenant_id")
    val tenantId: String? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("menuName")
    val menuNameCamel: String? = null,

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("category")
    val category: String? = null,

    @SerializedName("price")
    val price: Double? = null,

    @SerializedName("prep_minutes")
    val prepMinutesSnake: Int? = null,

    @SerializedName("prepMinutes")
    val prepMinutesCamel: Int? = null,

    @SerializedName("effective_prep_minutes")
    val effectivePrepMinutesSnake: Int? = null,

    @SerializedName("effectivePrepMinutes")
    val effectivePrepMinutesCamel: Int? = null,

    @SerializedName("station_name")
    val stationNameSnake: String? = null,

    @SerializedName("stationName")
    val stationNameCamel: String? = null,

    @SerializedName("image_url")
    val imageUrlSnake: String? = null,

    @SerializedName("imageUrl")
    val imageUrlCamel: String? = null,

    @SerializedName("is_available")
    val isAvailableSnake: Boolean? = null,

    @SerializedName("isAvailable")
    val isAvailableCamel: Boolean? = null,

    @SerializedName("load_level")
    val loadLevelSnake: String? = null,

    @SerializedName("loadLevel")
    val loadLevelCamel: String? = null,

    @SerializedName("balancing_badge")
    val balancingBadgeSnake: String? = null,

    @SerializedName("balancingBadge")
    val balancingBadgeCamel: String? = null
) {
    fun toDomain(dataSourceLabel: String = "Kitchen Synch API"): ProductItem {
        val resolvedId = id?.takeIf { it.isNotBlank() }
            ?: menuIdSnake?.takeIf { it.isNotBlank() }
            ?: menuIdCamel?.takeIf { it.isNotBlank() }
            ?: ""

        val resolvedName = name?.takeIf { it.isNotBlank() }
            ?: menuNameCamel?.takeIf { it.isNotBlank() }
            ?: "Menu Tanpa Nama"

        val basePrep = prepMinutesSnake ?: prepMinutesCamel ?: 0
        val effPrep = effectivePrepMinutesSnake ?: effectivePrepMinutesCamel ?: basePrep

        val resolvedStation = stationNameSnake?.takeIf { it.isNotBlank() }
            ?: stationNameCamel?.takeIf { it.isNotBlank() }
            ?: "Dapur Utama"

        val resolvedImage = imageUrlSnake?.trim()?.takeIf { it.isNotEmpty() }
            ?: imageUrlCamel?.trim()?.takeIf { it.isNotEmpty() }

        val resolvedAvailable = isAvailableSnake ?: isAvailableCamel ?: true

        val resolvedLoad = (loadLevelSnake ?: loadLevelCamel ?: "NORMAL").trim().uppercase()
        val resolvedBadge = (balancingBadgeSnake ?: balancingBadgeCamel ?: "").trim()

        return ProductItem(
            id = resolvedId,
            tenantId = tenantId?.trim().orEmpty(),
            name = resolvedName.trim(),
            description = description?.trim().orEmpty(),
            category = category?.trim().orEmpty().ifBlank { "Menu" },
            price = (price ?: 0.0).toInt().coerceAtLeast(0),
            prepMinutes = basePrep.coerceAtLeast(0),
            effectivePrepMinutes = effPrep.coerceAtLeast(0),
            stationName = resolvedStation.trim(),
            imageUrl = resolvedImage,
            isAvailable = resolvedAvailable,
            loadLevel = resolvedLoad,
            balancingBadge = resolvedBadge,
            dataSourceLabel = dataSourceLabel
        )
    }
}
