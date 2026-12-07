package com.example.domain.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class AppLanguage(val code: String, val labelBn: String, val labelEn: String) {
    BN("BN", "বাংলা", "Bengali"),
    EN("EN", "English", "English");

    companion object {
        fun fromRaw(raw: String?): AppLanguage =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: BN
    }
}

@Keep
@IgnoreExtraProperties
data class StoreSettings(
    @DocumentId val id: String = "public",
    val storeNameBn: String = "নাহিদ জোন",
    val storeNameEn: String = "NAHID Zone",
    val taglineBn: String = "বাংলাদেশের বিশ্বস্ত অনলাইন শপিং স্টোর",
    val taglineEn: String = "Trusted Online Shopping Store in Bangladesh",
    val supportPhone: String = "+880 1700-000000",
    val supportEmail: String = "jkemohasan@gmail.com",
    val themePreset: String = "CORAL",
    val themeMode: String = "SYSTEM",
    val defaultLanguage: String = "BN",
    val maintenanceMode: Boolean = false,
    val maintenanceMessageBn: String = "স্টোর আপডেটের কাজ চলছে। অনুগ্রহ করে কিছুক্ষণ পর আবার চেষ্টা করুন।",
    val showBanners: Boolean = true,
    val showCategories: Boolean = true,
    val showFlashDeals: Boolean = true,
    val showFeaturedProducts: Boolean = true,
    val showTrustStrip: Boolean = true,
    val codEnabled: Boolean = true,
    val mfsEnabled: Boolean = true,
    val couponsEnabled: Boolean = true,
    val wishlistEnabled: Boolean = true,
    val guestBrowsingEnabled: Boolean = true,
    val bkashNumber: String = "01711-000000",
    val nagadNumber: String = "01811-000000",
    val rocketNumber: String = "01911-000000",
    val mfsInstructionsBn: String = "Send Money / Payment করে আপনার প্রেরক নম্বর ও Transaction ID (TrxID) নিচে লিখুন।",
    val dhakaDeliveryCharge: Long = 60L,
    val outsideDhakaDeliveryCharge: Long = 120L,
    val freeDeliveryThreshold: Long = 2000L,
    val estimatedDeliveryDays: String = "ঢাকা ১-২ দিন • ঢাকার বাইরে ২-৪ দিন",
    val updatedAt: Timestamp? = null
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "storeNameBn" to storeNameBn.trim(),
        "storeNameEn" to storeNameEn.trim(),
        "taglineBn" to taglineBn.trim(),
        "taglineEn" to taglineEn.trim(),
        "supportPhone" to supportPhone.trim(),
        "supportEmail" to supportEmail.trim(),
        "themePreset" to themePreset,
        "themeMode" to themeMode,
        "defaultLanguage" to defaultLanguage,
        "maintenanceMode" to maintenanceMode,
        "maintenanceMessageBn" to maintenanceMessageBn.trim(),
        "showBanners" to showBanners,
        "showCategories" to showCategories,
        "showFlashDeals" to showFlashDeals,
        "showFeaturedProducts" to showFeaturedProducts,
        "showTrustStrip" to showTrustStrip,
        "codEnabled" to codEnabled,
        "mfsEnabled" to mfsEnabled,
        "couponsEnabled" to couponsEnabled,
        "wishlistEnabled" to wishlistEnabled,
        "guestBrowsingEnabled" to guestBrowsingEnabled,
        "bkashNumber" to bkashNumber.trim(),
        "nagadNumber" to nagadNumber.trim(),
        "rocketNumber" to rocketNumber.trim(),
        "mfsInstructionsBn" to mfsInstructionsBn.trim(),
        "dhakaDeliveryCharge" to dhakaDeliveryCharge,
        "outsideDhakaDeliveryCharge" to outsideDhakaDeliveryCharge,
        "freeDeliveryThreshold" to freeDeliveryThreshold,
        "estimatedDeliveryDays" to estimatedDeliveryDays.trim(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class Category(
    @DocumentId val id: String = "",
    val nameBn: String = "",
    val nameEn: String = "",
    val iconKey: String = "category",
    val imageUrl: String? = null,
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("nameBn", nameBn.trim())
        put("nameEn", nameEn.trim())
        put("iconKey", iconKey.ifBlank { "category" })
        if (!imageUrl.isNullOrBlank()) put("imageUrl", imageUrl.trim())
        put("sortOrder", sortOrder)
        put("active", active)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun toUpdateMap(): Map<String, Any> = buildMap {
        put("nameBn", nameBn.trim())
        put("nameEn", nameEn.trim())
        put("iconKey", iconKey.ifBlank { "category" })
        if (!imageUrl.isNullOrBlank()) put("imageUrl", imageUrl.trim())
        put("sortOrder", sortOrder)
        put("active", active)
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class Banner(
    @DocumentId val id: String = "",
    val titleBn: String = "",
    val titleEn: String = "",
    val subtitleBn: String = "",
    val subtitleEn: String? = null,
    val imageUrl: String? = null,
    val presetDrawable: String? = null,
    val ctaTextBn: String = "এখনই কিনুন",
    val targetCategoryId: String? = null,
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("titleBn", titleBn.trim())
        put("titleEn", titleEn.trim())
        put("subtitleBn", subtitleBn.trim())
        if (!subtitleEn.isNullOrBlank()) put("subtitleEn", subtitleEn.trim())
        if (!imageUrl.isNullOrBlank()) put("imageUrl", imageUrl.trim())
        if (!presetDrawable.isNullOrBlank()) put("presetDrawable", presetDrawable.trim())
        put("ctaTextBn", ctaTextBn.trim().ifBlank { "এখনই কিনুন" })
        if (!targetCategoryId.isNullOrBlank()) put("targetCategoryId", targetCategoryId.trim())
        put("sortOrder", sortOrder)
        put("active", active)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun toUpdateMap(): Map<String, Any> = buildMap {
        put("titleBn", titleBn.trim())
        put("titleEn", titleEn.trim())
        put("subtitleBn", subtitleBn.trim())
        if (!subtitleEn.isNullOrBlank()) put("subtitleEn", subtitleEn.trim())
        if (!imageUrl.isNullOrBlank()) put("imageUrl", imageUrl.trim())
        if (!presetDrawable.isNullOrBlank()) put("presetDrawable", presetDrawable.trim())
        put("ctaTextBn", ctaTextBn.trim().ifBlank { "এখনই কিনুন" })
        if (!targetCategoryId.isNullOrBlank()) put("targetCategoryId", targetCategoryId.trim())
        put("sortOrder", sortOrder)
        put("active", active)
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val titleBn: String = "",
    val titleEn: String = "",
    val descriptionBn: String = "",
    val descriptionEn: String? = null,
    val categoryId: String = "",
    val categoryNameBn: String = "",
    val price: Double = 0.0,
    val originalPrice: Double = 0.0,
    val stock: Long = 0L,
    val imageUrl: String? = null,
    val presetDrawable: String? = null,
    val featured: Boolean = false,
    val flashDeal: Boolean = false,
    val active: Boolean = true,
    val rating: Double = 4.8,
    val soldCount: Long = 0L,
    val tags: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val discountPercent: Int
        get() = if (originalPrice > price && originalPrice > 0) {
            (((originalPrice - price) / originalPrice) * 100.0).toInt().coerceIn(1, 99)
        } else 0

    fun toCreateMap(): Map<String, Any> = buildMap {
        put("titleBn", titleBn.trim())
        put("titleEn", titleEn.trim())
        put("descriptionBn", descriptionBn.trim())
        if (!descriptionEn.isNullOrBlank()) put("descriptionEn", descriptionEn.trim())
        put("categoryId", categoryId.trim())
        put("categoryNameBn", categoryNameBn.trim())
        put("price", price)
        put("originalPrice", originalPrice.coerceAtLeast(price))
        put("stock", stock.coerceAtLeast(0L))
        if (!imageUrl.isNullOrBlank()) put("imageUrl", imageUrl.trim())
        if (!presetDrawable.isNullOrBlank()) put("presetDrawable", presetDrawable.trim())
        put("featured", featured)
        put("flashDeal", flashDeal)
        put("active", active)
        put("rating", rating.coerceIn(0.0, 5.0))
        put("soldCount", soldCount.coerceAtLeast(0L))
        if (tags.isNotEmpty()) put("tags", tags.take(10))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun toUpdateMap(): Map<String, Any> = buildMap {
        put("titleBn", titleBn.trim())
        put("titleEn", titleEn.trim())
        put("descriptionBn", descriptionBn.trim())
        if (!descriptionEn.isNullOrBlank()) put("descriptionEn", descriptionEn.trim())
        put("categoryId", categoryId.trim())
        put("categoryNameBn", categoryNameBn.trim())
        put("price", price)
        put("originalPrice", originalPrice.coerceAtLeast(price))
        put("stock", stock.coerceAtLeast(0L))
        if (!imageUrl.isNullOrBlank()) put("imageUrl", imageUrl.trim())
        if (!presetDrawable.isNullOrBlank()) put("presetDrawable", presetDrawable.trim())
        put("featured", featured)
        put("flashDeal", flashDeal)
        put("active", active)
        put("rating", rating.coerceIn(0.0, 5.0))
        put("soldCount", soldCount.coerceAtLeast(0L))
        if (tags.isNotEmpty()) put("tags", tags.take(10))
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class Coupon(
    @DocumentId val id: String = "",
    val code: String = "",
    val titleBn: String = "",
    val discountType: String = "PERCENT",
    val discountValue: Double = 0.0,
    val minOrderAmount: Double = 0.0,
    val maxDiscount: Double = 0.0,
    val active: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun calculateDiscount(subtotal: Double): Double {
        if (!active || subtotal < minOrderAmount || discountValue <= 0.0) return 0.0
        val raw = if (discountType == "PERCENT") subtotal * (discountValue / 100.0) else discountValue
        return if (maxDiscount > 0.0) minOf(raw, maxDiscount) else minOf(raw, subtotal)
    }

    fun toCreateMap(): Map<String, Any> = mapOf(
        "code" to code.trim().uppercase(),
        "titleBn" to titleBn.trim(),
        "discountType" to if (discountType == "FIXED") "FIXED" else "PERCENT",
        "discountValue" to discountValue,
        "minOrderAmount" to minOrderAmount,
        "maxDiscount" to maxDiscount,
        "active" to active,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "code" to code.trim().uppercase(),
        "titleBn" to titleBn.trim(),
        "discountType" to if (discountType == "FIXED") "FIXED" else "PERCENT",
        "discountValue" to discountValue,
        "minOrderAmount" to minOrderAmount,
        "maxDiscount" to maxDiscount,
        "active" to active,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val titleBn: String = "",
    val titleEn: String? = null,
    val bodyBn: String = "",
    val bodyEn: String? = null,
    val type: String = "PROMO",
    val active: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("titleBn", titleBn.trim())
        if (!titleEn.isNullOrBlank()) put("titleEn", titleEn.trim())
        put("bodyBn", bodyBn.trim())
        if (!bodyEn.isNullOrBlank()) put("bodyEn", bodyEn.trim())
        put("type", if (type in listOf("PROMO", "INFO", "DELIVERY")) type else "PROMO")
        put("active", active)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val phone: String? = null,
    val preferredLanguage: String = "BN",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

enum class AddressType(val bn: String, val en: String) {
    CITY_CORPORATION("সিটি কর্পোরেশন (শহর)", "City Corporation (Urban)"),
    MUNICIPALITY("পৌরসভা", "Municipality (Pourashava)"),
    RURAL_UNION("ইউনিয়ন পরিষদ (গ্রাম)", "Union Parishad (Rural)");

    companion object {
        fun fromRaw(raw: String?): AddressType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: CITY_CORPORATION
    }
}

@Keep
@IgnoreExtraProperties
data class Address(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "বাসা",
    val recipientName: String = "",
    val phone: String = "",
    val addressType: String = AddressType.CITY_CORPORATION.name,
    val divisionBn: String = "",
    val divisionEn: String = "",
    val districtBn: String = "",
    val districtEn: String = "",
    val upazilaBn: String = "",
    val upazilaEn: String = "",
    val cityCorpOrPourashavaBn: String? = null,
    val cityCorpOrPourashavaEn: String? = null,
    val unionBn: String? = null,
    val unionEn: String? = null,
    val wardBn: String = "ওয়ার্ড ১",
    val wardEn: String? = "Ward 1",
    val streetOrVillage: String = "",
    val landmark: String? = null,
    val postalCode: String? = null,
    val insideDhaka: Boolean = false,
    val defaultAddress: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun formattedSummary(isBn: Boolean = true): String {
        val parts = mutableListOf<String>()
        parts += streetOrVillage
        if (!cityCorpOrPourashavaBn.isNullOrBlank()) {
            parts += if (isBn) cityCorpOrPourashavaBn else (cityCorpOrPourashavaEn ?: cityCorpOrPourashavaBn)
        }
        if (!unionBn.isNullOrBlank()) {
            parts += if (isBn) "$unionBn ইউনিয়ন" else "${unionEn ?: unionBn} Union"
        }
        parts += if (isBn) wardBn else (wardEn ?: wardBn)
        parts += if (isBn) "$upazilaBn, $districtBn, $divisionBn" else "$upazilaEn, $districtEn, $divisionEn"
        if (!postalCode.isNullOrBlank()) parts += postalCode
        return parts.filter { it.isNotBlank() }.joinToString(", ")
    }

    fun toCreateMap(uid: String): Map<String, Any> = buildMap {
        put("userId", uid)
        put("label", label.trim().ifBlank { "বাসা" })
        put("recipientName", recipientName.trim())
        put("phone", phone.trim())
        put("addressType", addressType)
        put("divisionBn", divisionBn.trim())
        put("divisionEn", divisionEn.trim())
        put("districtBn", districtBn.trim())
        put("districtEn", districtEn.trim())
        put("upazilaBn", upazilaBn.trim())
        put("upazilaEn", upazilaEn.trim())
        if (!cityCorpOrPourashavaBn.isNullOrBlank()) put("cityCorpOrPourashavaBn", cityCorpOrPourashavaBn.trim())
        if (!cityCorpOrPourashavaEn.isNullOrBlank()) put("cityCorpOrPourashavaEn", cityCorpOrPourashavaEn.trim())
        if (!unionBn.isNullOrBlank()) put("unionBn", unionBn.trim())
        if (!unionEn.isNullOrBlank()) put("unionEn", unionEn.trim())
        put("wardBn", wardBn.trim())
        if (!wardEn.isNullOrBlank()) put("wardEn", wardEn.trim())
        put("streetOrVillage", streetOrVillage.trim())
        if (!landmark.isNullOrBlank()) put("landmark", landmark.trim())
        if (!postalCode.isNullOrBlank()) put("postalCode", postalCode.trim())
        put("insideDhaka", insideDhaka)
        put("defaultAddress", defaultAddress)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun toUpdateMap(uid: String): Map<String, Any> = buildMap {
        put("userId", uid)
        put("label", label.trim().ifBlank { "বাসা" })
        put("recipientName", recipientName.trim())
        put("phone", phone.trim())
        put("addressType", addressType)
        put("divisionBn", divisionBn.trim())
        put("divisionEn", divisionEn.trim())
        put("districtBn", districtBn.trim())
        put("districtEn", districtEn.trim())
        put("upazilaBn", upazilaBn.trim())
        put("upazilaEn", upazilaEn.trim())
        if (!cityCorpOrPourashavaBn.isNullOrBlank()) put("cityCorpOrPourashavaBn", cityCorpOrPourashavaBn.trim())
        if (!cityCorpOrPourashavaEn.isNullOrBlank()) put("cityCorpOrPourashavaEn", cityCorpOrPourashavaEn.trim())
        if (!unionBn.isNullOrBlank()) put("unionBn", unionBn.trim())
        if (!unionEn.isNullOrBlank()) put("unionEn", unionEn.trim())
        put("wardBn", wardBn.trim())
        if (!wardEn.isNullOrBlank()) put("wardEn", wardEn.trim())
        put("streetOrVillage", streetOrVillage.trim())
        if (!landmark.isNullOrBlank()) put("landmark", landmark.trim())
        if (!postalCode.isNullOrBlank()) put("postalCode", postalCode.trim())
        put("insideDhaka", insideDhaka)
        put("defaultAddress", defaultAddress)
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class CartItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val titleBn: String = "",
    val titleEn: String = "",
    val price: Double = 0.0,
    val imageUrl: String? = null,
    val presetDrawable: String? = null,
    val quantity: Long = 1L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WishlistItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val titleBn: String = "",
    val titleEn: String = "",
    val price: Double = 0.0,
    val originalPrice: Double = 0.0,
    val imageUrl: String? = null,
    val presetDrawable: String? = null,
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val titleBn: String = "",
    val titleEn: String? = null,
    val bodyBn: String = "",
    val bodyEn: String? = null,
    val type: String = "ORDER",
    val orderId: String? = null,
    val read: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

enum class PaymentMethod(val bn: String, val en: String) {
    COD("ক্যাশ অন ডেলিভারি (COD)", "Cash on Delivery"),
    BKASH("বিকাশ (bKash)", "bKash Manual"),
    NAGAD("নগদ (Nagad)", "Nagad Manual"),
    ROCKET("রকেট (Rocket)", "Rocket Manual");

    companion object {
        fun fromRaw(raw: String?): PaymentMethod =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: COD
    }
}

enum class PaymentStatus(val bn: String, val en: String) {
    UNPAID("অপরিশোধিত (COD)", "Unpaid (COD)"),
    PENDING_VERIFICATION("পেমেন্ট যাচাই চলছে", "Verifying MFS"),
    VERIFIED("পেমেন্ট নিশ্চিত", "Verified"),
    PAID("পরিশোধিত", "Paid"),
    REJECTED("পেমেন্ট বাতিল", "Rejected");

    companion object {
        fun fromRaw(raw: String?): PaymentStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UNPAID
    }
}

enum class OrderStatus(val bn: String, val en: String, val stepIndex: Int) {
    PENDING("অর্ডার গৃহীত", "Pending", 0),
    CONFIRMED("নিশ্চিত করা হয়েছে", "Confirmed", 1),
    PACKED("প্যাকিং সম্পন্ন", "Packed", 2),
    SHIPPED("ডেলিভারির পথে", "Shipped", 3),
    DELIVERED("ডেলিভারি সম্পন্ন", "Delivered", 4),
    CANCELLED("বাতিল", "Cancelled", -1);

    companion object {
        fun fromRaw(raw: String?): OrderStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class OrderItemSnapshot(
    val productId: String = "",
    val titleBn: String = "",
    val titleEn: String = "",
    val price: Double = 0.0,
    val quantity: Long = 1L,
    val imageUrl: String? = null,
    val presetDrawable: String? = null
) {
    fun toMap(): Map<String, Any> = buildMap {
        put("productId", productId)
        put("titleBn", titleBn)
        put("titleEn", titleEn)
        put("price", price)
        put("quantity", quantity)
        if (!imageUrl.isNullOrBlank()) put("imageUrl", imageUrl)
        if (!presetDrawable.isNullOrBlank()) put("presetDrawable", presetDrawable)
    }
}

@Keep
@IgnoreExtraProperties
data class OrderAddressSnapshot(
    val recipientName: String = "",
    val phone: String = "",
    val addressType: String = AddressType.CITY_CORPORATION.name,
    val divisionBn: String = "",
    val districtBn: String = "",
    val upazilaBn: String = "",
    val areaBn: String = "",
    val wardBn: String = "",
    val streetOrVillage: String = "",
    val insideDhaka: Boolean = false,
    val postalCode: String? = null
) {
    fun toMap(): Map<String, Any> = buildMap {
        put("recipientName", recipientName)
        put("phone", phone)
        put("addressType", addressType)
        put("divisionBn", divisionBn)
        put("districtBn", districtBn)
        put("upazilaBn", upazilaBn)
        put("areaBn", areaBn)
        put("wardBn", wardBn)
        put("streetOrVillage", streetOrVillage)
        put("insideDhaka", insideDhaka)
        if (!postalCode.isNullOrBlank()) put("postalCode", postalCode)
    }
}

@Keep
@IgnoreExtraProperties
data class Order(
    @DocumentId val id: String = "",
    val orderNumber: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val customerPhone: String = "",
    val items: List<OrderItemSnapshot> = emptyList(),
    val address: OrderAddressSnapshot = OrderAddressSnapshot(),
    val subtotal: Double = 0.0,
    val deliveryCharge: Double = 0.0,
    val discountAmount: Double = 0.0,
    val couponCode: String? = null,
    val totalAmount: Double = 0.0,
    val paymentMethod: String = PaymentMethod.COD.name,
    val paymentStatus: String = PaymentStatus.UNPAID.name,
    val mfsSenderNumber: String? = null,
    val mfsTrxId: String? = null,
    val orderStatus: String = OrderStatus.PENDING.name,
    val notes: String? = null,
    val adminNote: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)
