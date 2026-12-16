package com.kitchensynch.app.data.api

import com.kitchensynch.app.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Factory Retrofit + OkHttp dinamis yang mendukung perubahan Base URL server secara runtime.
 */
object RetrofitClient {

    @Volatile
    private var cachedBaseUrl: String? = null

    @Volatile
    private var cachedService: KitchenSynchApiService? = null

    private val loggingInterceptor: HttpLoggingInterceptor by lazy {
        HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    fun getService(baseUrl: String): KitchenSynchApiService {
        val normalized = ServerConfig.normalizeBaseUrl(baseUrl)
        val existing = cachedService
        if (existing != null && cachedBaseUrl == normalized) {
            return existing
        }

        return synchronized(this) {
            val rechecked = cachedService
            if (rechecked != null && cachedBaseUrl == normalized) {
                rechecked
            } else {
                val created = Retrofit.Builder()
                    .baseUrl(normalized)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(KitchenSynchApiService::class.java)
                cachedBaseUrl = normalized
                cachedService = created
                created
            }
        }
    }
}
