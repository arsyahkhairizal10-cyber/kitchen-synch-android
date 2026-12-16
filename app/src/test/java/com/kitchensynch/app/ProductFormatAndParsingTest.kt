package com.kitchensynch.app

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.kitchensynch.app.data.api.ServerConfig
import com.kitchensynch.app.data.model.ProductDto
import com.kitchensynch.app.data.model.ProductItem
import com.kitchensynch.app.data.model.PublicMenuResponse
import com.kitchensynch.app.data.repository.FallbackProductData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductFormatAndParsingTest {

    private val gson = Gson()

    @Test
    fun formatRupiah_formatsIndonesianCurrencyProperly() {
        assertEquals("Rp 0", ProductItem.formatRupiah(0))
        assertEquals("Rp 18.000", ProductItem.formatRupiah(18000))
        assertEquals("Rp 28.000", ProductItem.formatRupiah(28000))
        assertEquals("Rp 125.500", ProductItem.formatRupiah(125500))
        assertEquals("Rp 1.500.000", ProductItem.formatRupiah(1500000))
    }

    @Test
    fun parsePublicMenusJson_mapsKitchenSynchResponseCorrectly() {
        val json = """
            {
              "estimated_wait_minutes": 10,
              "is_rush_hour": false,
              "balancing_active": true,
              "categories": ["Makanan Utama", "Minuman"],
              "menus": [
                {
                  "id": "51111111-1111-4111-8111-111111110001",
                  "menu_id": "51111111-1111-4111-8111-111111110001",
                  "name": "Nasi Goreng Spesial",
                  "description": "Nasi goreng bumbu rempah spesial.",
                  "category": "Makanan Utama",
                  "price": 28000,
                  "prep_minutes": 8,
                  "prepMinutes": 8,
                  "effective_prep_minutes": 9,
                  "station_name": "ST-01 Wok",
                  "stationName": "ST-01 Wok",
                  "image_url": null,
                  "is_available": true,
                  "isAvailable": true,
                  "load_level": "NORMAL",
                  "balancing_badge": "Cepat Saji"
                }
              ]
            }
        """.trimIndent()

        val parsed = gson.fromJson(json, PublicMenuResponse::class.java)
        assertEquals(10, parsed.estimatedWaitMinutes)
        assertEquals(2, parsed.categories?.size)

        val product = parsed.menus!!.first().toDomain()
        assertEquals("Nasi Goreng Spesial", product.name)
        assertEquals("Rp 28.000", product.formattedPrice)
        assertEquals(9, product.displayPrepMinutes)
        assertEquals("ST-01 Wok", product.displayStation)
        assertTrue(product.isAvailable)
        assertNull(product.imageUrl)
        assertEquals("Cepat Saji", product.balancingBadge)
    }

    @Test
    fun parseAllMenusArrayJson_handlesSoldOutAndNullFieldsSafely() {
        val json = """
            [
              {
                "id": "51111111-1111-4111-8111-111111110003",
                "name": "Ayam Goreng Lengkuas",
                "category": "Makanan Utama",
                "price": 32000,
                "prepMinutes": 12,
                "stationName": "ST-02 Grill & Fryer",
                "isAvailable": false
              }
            ]
        """.trimIndent()

        val listType = object : TypeToken<List<ProductDto>>() {}.type
        val dtos: List<ProductDto> = gson.fromJson(json, listType)
        val item = dtos.first().toDomain()

        assertEquals("Ayam Goreng Lengkuas", item.name)
        assertEquals("", item.description)
        assertEquals(12, item.displayPrepMinutes)
        assertFalse(item.isAvailable)
    }

    @Test
    fun normalizeBaseUrl_addsSchemeAndTrailingSlash() {
        assertEquals("http://10.0.2.2:3000/", ServerConfig.normalizeBaseUrl(""))
        assertEquals("http://192.168.1.10:3000/", ServerConfig.normalizeBaseUrl("192.168.1.10:3000"))
        assertEquals("http://127.0.0.1:3000/", ServerConfig.normalizeBaseUrl("http://127.0.0.1:3000"))
        assertEquals("https://api.kitchensynch.id/", ServerConfig.normalizeBaseUrl("https://api.kitchensynch.id/"))
    }

    @Test
    fun fallbackSeedCatalog_containsAllFiveKitchenSynchMenus() {
        val items = FallbackProductData.seedProducts
        assertEquals(5, items.size)
        assertTrue(items.any { it.name == "Nasi Goreng Spesial" && it.isAvailable })
        assertTrue(items.any { it.name == "Ayam Goreng Lengkuas" && !it.isAvailable })
        assertTrue(items.any { it.isDrinkCategory() })
        assertTrue(items.any { it.isSnackCategory() })
    }
}
