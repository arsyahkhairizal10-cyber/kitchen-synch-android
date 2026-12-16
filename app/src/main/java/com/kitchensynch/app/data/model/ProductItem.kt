package com.kitchensynch.app.data.model

import android.os.Parcel
import android.os.Parcelable
import kotlin.math.abs

/**
 * Model domain non-null untuk produk/menu Kitchen Synch.
 */
data class ProductItem(
    val id: String,
    val tenantId: String,
    val name: String,
    val description: String,
    val category: String,
    val price: Int,
    val prepMinutes: Int,
    val effectivePrepMinutes: Int,
    val stationName: String,
    val imageUrl: String?,
    val isAvailable: Boolean,
    val loadLevel: String,
    val balancingBadge: String,
    val dataSourceLabel: String = "Kitchen Synch API"
) : Parcelable {

    private constructor(parcel: Parcel) : this(
        id = parcel.readString().orEmpty(),
        tenantId = parcel.readString().orEmpty(),
        name = parcel.readString().orEmpty(),
        description = parcel.readString().orEmpty(),
        category = parcel.readString().orEmpty(),
        price = parcel.readInt(),
        prepMinutes = parcel.readInt(),
        effectivePrepMinutes = parcel.readInt(),
        stationName = parcel.readString().orEmpty(),
        imageUrl = parcel.readString(),
        isAvailable = parcel.readByte() != 0.toByte(),
        loadLevel = parcel.readString().orEmpty(),
        balancingBadge = parcel.readString().orEmpty(),
        dataSourceLabel = parcel.readString().orEmpty()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(id)
        parcel.writeString(tenantId)
        parcel.writeString(name)
        parcel.writeString(description)
        parcel.writeString(category)
        parcel.writeInt(price)
        parcel.writeInt(prepMinutes)
        parcel.writeInt(effectivePrepMinutes)
        parcel.writeString(stationName)
        parcel.writeString(imageUrl)
        parcel.writeByte(if (isAvailable) 1 else 0)
        parcel.writeString(loadLevel)
        parcel.writeString(balancingBadge)
        parcel.writeString(dataSourceLabel)
    }

    override fun describeContents(): Int = 0

    val displayPrepMinutes: Int
        get() = if (effectivePrepMinutes > 0) effectivePrepMinutes else prepMinutes

    val categoryPrepSubtitle: String
        get() {
            val parts = mutableListOf<String>()
            if (category.isNotBlank()) parts.add(category)
            if (displayPrepMinutes > 0) parts.add("~$displayPrepMinutes mnt")
            return parts.joinToString(" • ")
        }

    val displayStation: String
        get() = stationName.ifBlank { "Dapur Utama" }

    val formattedPrice: String
        get() = formatRupiah(price)

    fun isDrinkCategory(): Boolean {
        val cat = category.lowercase()
        val st = stationName.lowercase()
        return cat.contains("minuman") || cat.contains("kopi") || cat.contains("drink") ||
            cat.contains("beverage") || st.contains("bar")
    }

    fun isSnackCategory(): Boolean {
        val cat = category.lowercase()
        return cat.contains("camilan") || cat.contains("snack") || cat.contains("dessert")
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<ProductItem> = object : Parcelable.Creator<ProductItem> {
            override fun createFromParcel(parcel: Parcel): ProductItem = ProductItem(parcel)
            override fun newArray(size: Int): Array<ProductItem?> = arrayOfNulls(size)
        }

        fun formatRupiah(amount: Int): String {
            val isNegative = amount < 0
            val digits = abs(amount).toString()
            val formatted = buildString {
                for (i in digits.indices) {
                    if (i > 0 && (digits.length - i) % 3 == 0) {
                        append('.')
                    }
                    append(digits[i])
                }
            }
            return if (isNegative) "-Rp $formatted" else "Rp $formatted"
        }
    }
}
