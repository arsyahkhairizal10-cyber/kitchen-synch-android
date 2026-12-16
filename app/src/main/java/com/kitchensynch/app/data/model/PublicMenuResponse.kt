package com.kitchensynch.app.data.model

import com.google.gson.annotations.SerializedName

/**
 * Respons endpoint `GET /api/public/menus?tenant_id=...` dari backend Kitchen Synch.
 */
data class PublicMenuResponse(
    @SerializedName("estimated_wait_minutes")
    val estimatedWaitMinutes: Int? = 0,

    @SerializedName("is_rush_hour")
    val isRushHour: Boolean? = false,

    @SerializedName("balancing_active")
    val balancingActive: Boolean? = false,

    @SerializedName("categories")
    val categories: List<String>? = emptyList(),

    @SerializedName("menus")
    val menus: List<ProductDto>? = emptyList()
)

/**
 * Respons endpoint `GET /api/health` untuk verifikasi kesehatan server Kitchen Synch.
 */
data class HealthResponse(
    @SerializedName("service")
    val service: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("database")
    val database: String? = null,

    @SerializedName("timestamp")
    val timestamp: String? = null
)
