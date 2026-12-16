package com.kitchensynch.app.data.api

import com.kitchensynch.app.data.model.HealthResponse
import com.kitchensynch.app.data.model.ProductDto
import com.kitchensynch.app.data.model.PublicMenuResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Kontrak REST API Kitchen Synch (Node.js + Express + PostgreSQL).
 */
interface KitchenSynchApiService {

    @GET("api/public/menus")
    fun getPublicMenus(
        @Query("tenant_id") tenantId: String
    ): Call<PublicMenuResponse>

    @GET("api/menus")
    fun getMenus(
        @Query("tenant_id") tenantId: String? = null
    ): Call<List<ProductDto>>

    @GET("api/health")
    fun getHealth(): Call<HealthResponse>
}
