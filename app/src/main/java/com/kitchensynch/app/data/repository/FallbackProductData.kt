package com.kitchensynch.app.data.repository

import com.kitchensynch.app.data.model.ProductItem

/**
 * Data katalog fallback lokal yang identik dengan seed schema.sql Kitchen Synch (KS-8616).
 * Digunakan otomatis apabila server lokal Node.js belum dijalankan agar aplikasi tetap
 * berjalan mulus tanpa crash dan tetap informatif bagi pengguna.
 */
object FallbackProductData {

    val seedProducts: List<ProductItem> = listOf(
        ProductItem(
            id = "51111111-1111-4111-8111-111111110001",
            tenantId = "11111111-1111-4111-8111-111111118616",
            name = "Nasi Goreng Spesial",
            description = "Nasi goreng bumbu rempah spesial dengan telur mata sapi, acar, dan kerupuk udang.",
            category = "Makanan Utama",
            price = 28000,
            prepMinutes = 8,
            effectivePrepMinutes = 8,
            stationName = "ST-01 Wok",
            imageUrl = null,
            isAvailable = true,
            loadLevel = "NORMAL",
            balancingBadge = "",
            dataSourceLabel = "Offline Fallback (Seed KS-8616)"
        ),
        ProductItem(
            id = "51111111-1111-4111-8111-111111110002",
            tenantId = "11111111-1111-4111-8111-111111118616",
            name = "Iga Bakar Madu",
            description = "Iga sapi panggang olesan madu dan rempah pilihan lengkap dengan kuah kaldu.",
            category = "Makanan Utama",
            price = 45000,
            prepMinutes = 12,
            effectivePrepMinutes = 12,
            stationName = "ST-02 Grill & Fryer",
            imageUrl = null,
            isAvailable = true,
            loadLevel = "NORMAL",
            balancingBadge = "",
            dataSourceLabel = "Offline Fallback (Seed KS-8616)"
        ),
        ProductItem(
            id = "51111111-1111-4111-8111-111111110003",
            tenantId = "11111111-1111-4111-8111-111111118616",
            name = "Ayam Goreng Lengkuas",
            description = "Ayam kampung ungkep rempah lengkuas gurih dengan serundeng dan sambal terasi.",
            category = "Makanan Utama",
            price = 32000,
            prepMinutes = 12,
            effectivePrepMinutes = 12,
            stationName = "ST-02 Grill & Fryer",
            imageUrl = null,
            isAvailable = false,
            loadLevel = "NORMAL",
            balancingBadge = "",
            dataSourceLabel = "Offline Fallback (Seed KS-8616)"
        ),
        ProductItem(
            id = "51111111-1111-4111-8111-111111110004",
            tenantId = "11111111-1111-4111-8111-111111118616",
            name = "Es Kopi Susu Aren",
            description = "Espresso biji Arabika dengan susu segar dingin dan gula aren organik.",
            category = "Minuman",
            price = 18000,
            prepMinutes = 4,
            effectivePrepMinutes = 4,
            stationName = "ST-03 Bar",
            imageUrl = null,
            isAvailable = true,
            loadLevel = "NORMAL",
            balancingBadge = "",
            dataSourceLabel = "Offline Fallback (Seed KS-8616)"
        ),
        ProductItem(
            id = "51111111-1111-4111-8111-111111110005",
            tenantId = "11111111-1111-4111-8111-111111118616",
            name = "Tahu Tempe Mendoan",
            description = "Camilan hangat tahu dan tempe mendoan renyah dengan sambal kecap rawit.",
            category = "Camilan",
            price = 16000,
            prepMinutes = 6,
            effectivePrepMinutes = 6,
            stationName = "ST-02 Grill & Fryer",
            imageUrl = null,
            isAvailable = true,
            loadLevel = "NORMAL",
            balancingBadge = "",
            dataSourceLabel = "Offline Fallback (Seed KS-8616)"
        )
    )
}
