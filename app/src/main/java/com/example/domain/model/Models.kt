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
    val taglineBn: String = "শুধুমাত্র আমাদের নিজস্ব স্টোর • বাংলাদেশের বিশ্বস্ত শপ",
    val taglineEn: String = "Our Own Exclusive Store • Trusted Online Shop in BD",
    val supportPhone: String = "",
    val supportPhoneEnabled: Boolean = true,
    val supportEmail: String = "",
    val whatsappNumber: String = "",
    val whatsappEnabled: Boolean = true,
    val facebookUrl: String = "",
    val facebookEnabled: Boolean = true,
    val instagramUrl: String = "",
    val instagramEnabled: Boolean = true,
    val supportHoursBn: String = "সকাল ১০টা – রাত ১০টা (প্রতিদিন)",
    val supportHoursEn: String = "10:00 AM – 10:00 PM (Daily)",
    val supportInstructionsBn: String = "আপনার সমস্যা অনুযায়ী নিচের বিভাগ নির্বাচন করে সরাসরি যোগাযোগ করুন। অর্ডার সংক্রান্ত সহায়তায় অর্ডার নম্বর সাথে রাখুন।",
    val supportInstructionsEn: String = "Choose your support topic below and contact us directly. Keep your Order Number handy for order support.",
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
    val emiSupported: Boolean = false,
    val bkashNumber: String = "",
    val nagadNumber: String = "",
    val rocketNumber: String = "",
    val mfsInstructionsBn: String = "Send Money / Payment করে আপনার প্রেরক নম্বর ও Transaction ID (TrxID) নিচে লিখুন।",
    val dhakaDeliveryCharge: Long = 60L,
    val outsideDhakaDeliveryCharge: Long = 120L,
    val freeDeliveryThreshold: Long = 2000L,
    val estimatedDeliveryDays: String = "ঢাকা ১-২ দিন • ঢাকার বাইরে ২-৪ দিন",
    val areaDeliveryCharges: Map<String, Long> = emptyMap(),
    val adsMasterEnabled: Boolean = false,
    val bannerAdsEnabled: Boolean = false,
    val interstitialAdsEnabled: Boolean = false,
    val admobUseTestAds: Boolean = true,
    val admobAppId: String = "",
    val admobBannerUnitId: String = "",
    val admobInterstitialUnitId: String = "",
    val updatedAt: Timestamp? = null
) {
    fun resolveDeliveryCharge(address: Address?, subtotal: Double): Double {
        if (freeDeliveryThreshold > 0L && subtotal >= freeDeliveryThreshold) return 0.0
        if (address == null) return dhakaDeliveryCharge.toDouble()
        val areaCharge = areaDeliveryCharges[address.districtEn]
            ?: areaDeliveryCharges[address.districtBn]
            ?: areaDeliveryCharges[address.divisionEn]
            ?: areaDeliveryCharges[address.divisionBn]
        if (areaCharge != null && areaCharge >= 0L) return areaCharge.toDouble()
        return if (address.insideDhaka) dhakaDeliveryCharge.toDouble() else outsideDhakaDeliveryCharge.toDouble()
    }

    fun toFirestoreMap(): Map<String, Any> = buildMap {
        put("storeNameBn", storeNameBn.trim())
        put("storeNameEn", storeNameEn.trim())
        put("taglineBn", taglineBn.trim())
        put("taglineEn", taglineEn.trim())
        put("supportPhone", supportPhone.trim())
        put("supportPhoneEnabled", supportPhoneEnabled)
        put("supportEmail", supportEmail.trim())
        put("whatsappNumber", whatsappNumber.trim())
        put("whatsappEnabled", whatsappEnabled)
        put("facebookUrl", facebookUrl.trim())
        put("facebookEnabled", facebookEnabled)
        put("instagramUrl", instagramUrl.trim())
        put("instagramEnabled", instagramEnabled)
        put("supportHoursBn", supportHoursBn.trim())
        put("supportHoursEn", supportHoursEn.trim())
        put("supportInstructionsBn", supportInstructionsBn.trim())
        put("supportInstructionsEn", supportInstructionsEn.trim())
        put("themePreset", themePreset)
        put("themeMode", themeMode)
        put("defaultLanguage", defaultLanguage)
        put("maintenanceMode", maintenanceMode)
        put("maintenanceMessageBn", maintenanceMessageBn.trim())
        put("showBanners", showBanners)
        put("showCategories", showCategories)
        put("showFlashDeals", showFlashDeals)
        put("showFeaturedProducts", showFeaturedProducts)
        put("showTrustStrip", showTrustStrip)
        put("codEnabled", codEnabled)
        put("mfsEnabled", mfsEnabled)
        put("couponsEnabled", couponsEnabled)
        put("wishlistEnabled", wishlistEnabled)
        put("guestBrowsingEnabled", guestBrowsingEnabled)
        put("emiSupported", emiSupported)
        put("bkashNumber", bkashNumber.trim())
        put("nagadNumber", nagadNumber.trim())
        put("rocketNumber", rocketNumber.trim())
        put("mfsInstructionsBn", mfsInstructionsBn.trim())
        put("dhakaDeliveryCharge", dhakaDeliveryCharge)
        put("outsideDhakaDeliveryCharge", outsideDhakaDeliveryCharge)
        put("freeDeliveryThreshold", freeDeliveryThreshold)
        put("estimatedDeliveryDays", estimatedDeliveryDays.trim())
        put("areaDeliveryCharges", areaDeliveryCharges.filterKeys { it.isNotBlank() })
        put("adsMasterEnabled", adsMasterEnabled)
        put("bannerAdsEnabled", bannerAdsEnabled)
        put("interstitialAdsEnabled", interstitialAdsEnabled)
        put("admobUseTestAds", admobUseTestAds)
        put("admobAppId", admobAppId.trim())
        put("admobBannerUnitId", admobBannerUnitId.trim())
        put("admobInterstitialUnitId", admobInterstitialUnitId.trim())
        put("updatedAt", FieldValue.serverTimestamp())
    }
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

enum class UserGender(val bn: String, val en: String) {
    UNSPECIFIED("উল্লেখ নেই", "Prefer not to say"),
    MALE("পুরুষ", "Male"),
    FEMALE("মহিলা", "Female"),
    OTHER("অন্যান্য", "Other");

    companion object {
        fun fromRaw(raw: String?): UserGender =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UNSPECIFIED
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
    val gender: String = UserGender.UNSPECIFIED.name,
    val dateOfBirth: String? = null,
    val preferredLanguage: String = "BN",
    val notificationsEnabled: Boolean = true,
    val orderNotificationsEnabled: Boolean = true,
    val chatNotificationsEnabled: Boolean = true,
    val promoNotificationsEnabled: Boolean = true,
    val deletionRequested: Boolean = false,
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

enum class SupportCategory(val bn: String, val en: String, val guideBn: String, val guideEn: String) {
    ORDER_SUPPORT(
        "অর্ডার সহায়তা",
        "Order Support",
        "অর্ডার কনফার্মেশন, বাতিল বা পরিবর্তনের জন্য আপনার অর্ডার নম্বর (NZ-...) উল্লেখ করুন।",
        "Mention your Order Number (NZ-...) for confirmation, update, or cancellation help."
    ),
    DELIVERY_PROBLEM(
        "ডেলিভারি সমস্যা",
        "Delivery Problems",
        "পার্সেল দেরি হওয়া, ভুল ঠিকানা বা কুরিয়ার সংক্রান্ত সমস্যার বিস্তারিত লিখুন।",
        "Share parcel delay, courier issue, or delivery address details."
    ),
    PRODUCT_INFO(
        "পণ্যের তথ্য",
        "Product Information",
        "পণ্যের সাইজ, স্টক, ওয়ারেন্টি বা ব্যবহারবিধি সম্পর্কে জানতে পণ্যের নাম লিখুন।",
        "Ask about size, stock availability, warranty, or product specifications."
    ),
    COMPLAINT_FEEDBACK(
        "অভিযোগ ও মতামত",
        "Complaint & Feedback",
        "পণ্যের মান বা সেবা নিয়ে কোনো অভিযোগ বা পরামর্শ থাকলে বিস্তারিত জানান।",
        "Report any product quality concern or share feedback to help us improve."
    );

    companion object {
        fun fromRaw(raw: String?): SupportCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ORDER_SUPPORT
    }
}

enum class SupportTicketStatus(val bn: String, val en: String) {
    OPEN("খোলা", "Open"),
    IN_PROGRESS("পর্যালোচনাধীন", "In Progress"),
    RESOLVED("সমাধানকৃত", "Resolved");

    companion object {
        fun fromRaw(raw: String?): SupportTicketStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: OPEN
    }
}

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val customerPhone: String = "",
    val category: String = SupportCategory.ORDER_SUPPORT.name,
    val orderNumber: String? = null,
    val subject: String = "",
    val message: String = "",
    val status: String = SupportTicketStatus.OPEN.name,
    val adminReply: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = buildMap {
        put("userId", uid)
        put("customerName", customerName.trim().take(120))
        put("customerEmail", customerEmail.trim().take(200))
        put("customerPhone", customerPhone.trim().take(30))
        put("category", SupportCategory.fromRaw(category).name)
        if (!orderNumber.isNullOrBlank()) put("orderNumber", orderNumber.trim().take(40))
        put("subject", subject.trim().take(140))
        put("message", message.trim().take(1000))
        put("status", SupportTicketStatus.OPEN.name)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

enum class HelpCategory(val bn: String, val en: String) {
    MY_ACCOUNT("আমার অ্যাকাউন্ট", "My Account"),
    ACCOUNT_SECURITY("অ্যাকাউন্ট নিরাপত্তা", "Account Security"),
    PRIVACY_SECURITY("গোপনীয়তা ও নিরাপত্তা", "Privacy & Security"),
    ORDER_PLACEMENT("অর্ডার করার নিয়ম", "Order Placement"),
    ORDER_MANAGEMENT("অর্ডার পরিচালনা", "Order Management"),
    RATING_REVIEWS("রেটিং ও রিভিউ", "Rating & Reviews"),
    SHIPPING_JOURNEY("শিপিং ও ডেলিভারি যাত্রা", "Shipping Journey"),
    PAYMENT("পেমেন্ট", "Payment"),
    REFUND_POLICY("রিফান্ড নীতি ও প্রক্রিয়া", "Refund Policy and Process"),
    RETURN_POLICY("রিটার্ন নীতি ও প্রক্রিয়া", "Return Policy and Process"),
    WARRANTY_POLICY("ওয়ারেন্টি নীতি", "Warranty Policy");

    companion object {
        fun fromRaw(raw: String?): HelpCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MY_ACCOUNT
    }
}

@Keep
@IgnoreExtraProperties
data class HelpArticle(
    @DocumentId val id: String = "",
    val category: String = HelpCategory.MY_ACCOUNT.name,
    val titleBn: String = "",
    val titleEn: String = "",
    val bodyBn: String = "",
    val bodyEn: String = "",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "category" to HelpCategory.fromRaw(category).name,
        "titleBn" to titleBn.trim().take(200),
        "titleEn" to titleEn.trim().take(200),
        "bodyBn" to bodyBn.trim().take(4000),
        "bodyEn" to bodyEn.trim().take(4000),
        "sortOrder" to sortOrder.coerceIn(0L, 10000L),
        "active" to active,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "category" to HelpCategory.fromRaw(category).name,
        "titleBn" to titleBn.trim().take(200),
        "titleEn" to titleEn.trim().take(200),
        "bodyBn" to bodyBn.trim().take(4000),
        "bodyEn" to bodyEn.trim().take(4000),
        "sortOrder" to sortOrder.coerceIn(0L, 10000L),
        "active" to active,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

enum class PolicyKey(val bn: String, val en: String) {
    ABOUT_US("আমাদের সম্পর্কে", "About Us"),
    PRIVACY_POLICY("গোপনীয়তা নীতি", "Privacy Policy"),
    RETURN_REFUND_POLICY("রিটার্ন ও রিফান্ড নীতি", "Return and Refund Policy"),
    COOKIES_POLICY("কুকি ও ডাটা নীতি", "Cookies Policy"),
    WARRANTY_POLICY("ওয়ারেন্টি নীতি", "Warranty Policy"),
    EMI_POLICY("EMI কিস্তি নীতি", "EMI Policy"),
    TERMS_CONDITIONS("শর্তাবলী", "Terms & Conditions"),
    APP_DOWNLOAD_INFO("অ্যাপ ডাউনলোড ও তথ্য", "App Download Information");

    companion object {
        fun fromRaw(raw: String?): PolicyKey =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ABOUT_US
    }
}

@Keep
@IgnoreExtraProperties
data class StorePolicyDoc(
    @DocumentId val id: String = "",
    val policyKey: String = PolicyKey.ABOUT_US.name,
    val titleBn: String = "",
    val titleEn: String = "",
    val bodyBn: String = "",
    val bodyEn: String = "",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    val updatedAt: Timestamp? = null
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "policyKey" to PolicyKey.fromRaw(policyKey).name,
        "titleBn" to titleBn.trim().take(200),
        "titleEn" to titleEn.trim().take(200),
        "bodyBn" to bodyBn.trim().take(8000),
        "bodyEn" to bodyEn.trim().take(8000),
        "sortOrder" to sortOrder.coerceIn(0L, 1000L),
        "active" to active,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

enum class DeletionReason(val bn: String, val en: String) {
    NO_LONGER_USING("অ্যাপটি আর ব্যবহার করছি না", "No longer using the app"),
    PRIVACY_CONCERNS("গোপনীয়তা ও ডাটা সুরক্ষা নিয়ে উদ্বেগ", "Privacy & data concerns"),
    TOO_MANY_NOTIFICATIONS("অতিরিক্ত নোটিফিকেশন", "Too many notifications"),
    SWITCHING_ACCOUNT("অন্য Google অ্যাকাউন্ট ব্যবহার করব", "Switching to another account"),
    SERVICE_EXPERIENCE("অর্ডার বা ডেলিভারি সেবা নিয়ে অসন্তুষ্টি", "Service or delivery experience"),
    OTHER("অন্যান্য কারণ", "Other reason");

    companion object {
        fun fromRaw(raw: String?): DeletionReason =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NO_LONGER_USING
    }
}

enum class DeletionRequestStatus(val bn: String, val en: String) {
    PENDING_REVIEW("পর্যালোচনাধীন", "Pending Review"),
    SCHEDULED_AFTER_ORDERS("চলমান অর্ডারের পর প্রক্রিয়াধীন", "Scheduled After Pending Orders"),
    COMPLETED("সম্পন্ন ও ডাটা মুছে ফেলা হয়েছে", "Completed"),
    CANCELLED("বাতিল করা হয়েছে", "Cancelled");

    companion object {
        fun fromRaw(raw: String?): DeletionRequestStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING_REVIEW
    }
}

@Keep
@IgnoreExtraProperties
data class AccountDeletionRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerEmail: String = "",
    val customerName: String = "",
    val reasonCode: String = DeletionReason.NO_LONGER_USING.name,
    val reasonText: String = "",
    val details: String? = null,
    val hasPendingOrders: Boolean = false,
    val pendingOrdersCount: Long = 0L,
    val pendingOrderNumbers: List<String> = emptyList(),
    val confirmed: Boolean = false,
    val dataAnonymized: Boolean = false,
    val status: String = DeletionRequestStatus.PENDING_REVIEW.name,
    val adminNote: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = buildMap {
        put("userId", uid)
        put("customerEmail", customerEmail.trim().take(200))
        put("customerName", customerName.trim().take(120))
        put("reasonCode", DeletionReason.fromRaw(reasonCode).name)
        put("reasonText", reasonText.trim().take(200))
        if (!details.isNullOrBlank()) put("details", details.trim().take(1000))
        put("hasPendingOrders", hasPendingOrders)
        put("pendingOrdersCount", pendingOrdersCount.coerceAtLeast(0L))
        if (pendingOrderNumbers.isNotEmpty()) put("pendingOrderNumbers", pendingOrderNumbers.take(20))
        put("confirmed", confirmed)
        put("dataAnonymized", dataAnonymized)
        put("status", status)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

