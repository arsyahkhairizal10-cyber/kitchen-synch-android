package com.kitchensynch.app.data.api

import android.content.Context

enum class EndpointMode(val key: String) {
    PUBLIC_MENUS("public_menus"),
    ALL_MENUS("all_menus");

    companion object {
        fun fromKey(raw: String?): EndpointMode {
            return entries.firstOrNull { it.key == raw } ?: PUBLIC_MENUS
        }
    }
}

/**
 * Konfigurasi URL Server API & Tenant ID Kitchen Synch yang tersimpan di SharedPreferences.
 */
class ServerConfig(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var baseUrl: String
        get() = normalizeBaseUrl(prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL))
        set(value) {
            prefs.edit().putString(KEY_BASE_URL, normalizeBaseUrl(value)).apply()
        }

    var tenantId: String
        get() = prefs.getString(KEY_TENANT_ID, DEFAULT_TENANT_ID)?.trim().orEmpty()
        set(value) {
            prefs.edit().putString(KEY_TENANT_ID, value.trim()).apply()
        }

    var endpointMode: EndpointMode
        get() = EndpointMode.fromKey(prefs.getString(KEY_ENDPOINT_MODE, EndpointMode.PUBLIC_MENUS.key))
        set(value) {
            prefs.edit().putString(KEY_ENDPOINT_MODE, value.key).apply()
        }

    fun resetToDefault() {
        prefs.edit()
            .putString(KEY_BASE_URL, DEFAULT_BASE_URL)
            .putString(KEY_TENANT_ID, DEFAULT_TENANT_ID)
            .putString(KEY_ENDPOINT_MODE, EndpointMode.PUBLIC_MENUS.key)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "kitchen_synch_server_prefs"
        private const val KEY_BASE_URL = "base_url"
        private const val KEY_TENANT_ID = "tenant_id"
        private const val KEY_ENDPOINT_MODE = "endpoint_mode"

        const val DEFAULT_BASE_URL = "http://10.0.2.2:3000/"
        const val LOCALHOST_BASE_URL = "http://127.0.0.1:3000/"
        const val DEFAULT_TENANT_ID = "11111111-1111-4111-8111-111111118616"

        fun normalizeBaseUrl(raw: String?): String {
            val cleaned = raw?.trim().orEmpty()
            if (cleaned.isEmpty()) return DEFAULT_BASE_URL

            val withScheme = if (
                cleaned.startsWith("http://", ignoreCase = true) ||
                cleaned.startsWith("https://", ignoreCase = true)
            ) {
                cleaned
            } else {
                "http://$cleaned"
            }

            return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
        }
    }
}
