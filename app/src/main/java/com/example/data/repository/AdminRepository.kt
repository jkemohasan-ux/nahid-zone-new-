package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.OwnerConstants
import com.example.data.firebase.handleFirestoreError
import com.example.data.firebase.toUserFriendlyErrorMessage
import com.example.data.firebase.unwrapFirestoreError
import com.example.data.network.NetworkMonitor
import com.example.domain.model.AccountDeletionRequest
import com.example.domain.model.Announcement
import com.example.domain.model.Banner
import com.example.domain.model.Category
import com.example.domain.model.Coupon
import com.example.domain.model.DeletionRequestStatus
import com.example.domain.model.HelpArticle
import com.example.domain.model.Order
import com.example.domain.model.OrderStatus
import com.example.domain.model.PaymentStatus
import com.example.domain.model.Product
import com.example.domain.model.StoreContentDefaults
import com.example.domain.model.StorePolicyDoc
import com.example.domain.model.StoreSettings
import com.example.domain.model.SupportTicket
import com.example.domain.model.SupportTicketStatus
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.io.IOException

class AdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
    private val networkMonitor: NetworkMonitor? = null
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        networkMonitor = NetworkMonitor(context.applicationContext)
    )

    private suspend fun requireOwner(): FirebaseUser {
        val user = auth.currentUser
        if (!OwnerConstants.resolveOwnerStatus(user)) {
            throw SecurityException("শুধুমাত্র স্টোর মালিক এই অংশ ব্যবহার করতে পারবেন")
        }
        return user!!
    }

    private fun requireOnline() {
        if (networkMonitor?.isCurrentlyOnline() == false) {
            throw IOException("ইন্টারনেট সংযোগ নেই। সার্ভারের সাথে সিঙ্ক করতে ইন্টারনেট চালু করুন।")
        }
    }

    suspend fun ensureOwnerBootstrappedAndSeeded(): Result<Unit> {
        return try {
            requireOnline()
            val owner = requireOwner()
            val adminRef = db.collection("admins").document(owner.uid)
            if (!adminRef.get(Source.SERVER).await().exists()) {
                adminRef.set(
                    mapOf(
                        "userId" to owner.uid,
                        "email" to (owner.email ?: OwnerConstants.OWNER_EMAIL),
                        "role" to "OWNER",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val settingsRef = db.collection("store_settings").document("public")
            if (!settingsRef.get(Source.SERVER).await().exists()) {
                seedInitialStoreData()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "admins/bootstrap")
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun seedInitialStoreData(): Result<Unit> {
        return try {
            requireOnline()
            requireOwner()
            val batch = db.batch()

            batch.set(db.collection("store_settings").document("public"), StoreSettings().toFirestoreMap())

            val categories = listOf(
                "cat_electronics" to Category(nameBn = "ইলেকট্রনিক্স", nameEn = "Electronics", iconKey = "headphones", sortOrder = 1, active = true),
                "cat_fashion" to Category(nameBn = "ফ্যাশন ও লাইফস্টাইল", nameEn = "Fashion", iconKey = "checkroom", sortOrder = 2, active = true),
                "cat_gadgets" to Category(nameBn = "স্মার্ট গ্যাজেট", nameEn = "Smart Gadgets", iconKey = "watch", sortOrder = 3, active = true),
                "cat_home" to Category(nameBn = "হোম ও কিচেন", nameEn = "Home & Kitchen", iconKey = "home", sortOrder = 4, active = true),
                "cat_grocery" to Category(nameBn = "খাবার ও গ্রোসারি", nameEn = "Grocery", iconKey = "local_grocery_store", sortOrder = 5, active = true),
                "cat_beauty" to Category(nameBn = "সৌন্দর্য ও কেয়ার", nameEn = "Beauty & Care", iconKey = "spa", sortOrder = 6, active = true)
            )
            categories.forEach { (id, cat) ->
                batch.set(db.collection("categories").document(id), cat.toCreateMap())
            }

            val banners = listOf(
                "banner_mega" to Banner(
                    titleBn = "নাহিদ জোন মেগা ফেস্ট!",
                    titleEn = "NAHID Zone Mega Fest!",
                    subtitleBn = "ফ্ল্যাশ ডিলে সর্বোচ্চ ৩০% ছাড় ও সারাদেশে ক্যাশ অন ডেলিভারি",
                    subtitleEn = "Up to 30% off on Flash Deals with nationwide COD",
                    presetDrawable = "banner_mega_sale",
                    ctaTextBn = "অফার দেখুন",
                    targetCategoryId = "cat_electronics",
                    sortOrder = 1,
                    active = true
                ),
                "banner_fashion" to Banner(
                    titleBn = "প্রিমিয়াম ঈদ ও লাইফস্টাইল",
                    titleEn = "Premium Fashion Collection",
                    subtitleBn = "আসল কটন পাঞ্জাবি, লেদার ওয়ালেট ও স্মার্ট ওয়াচ কালেকশন",
                    subtitleEn = "Authentic cotton Panjabi, leather wallet & smart watches",
                    presetDrawable = "banner_fashion",
                    ctaTextBn = "কালেকশন দেখুন",
                    targetCategoryId = "cat_fashion",
                    sortOrder = 2,
                    active = true
                )
            )
            banners.forEach { (id, banner) ->
                batch.set(db.collection("banners").document(id), banner.toCreateMap())
            }

            val products = listOf(
                "prod_anc_headphone" to Product(
                    titleBn = "প্রো সাউন্ড ANC ওয়্যারলেস হেডফোন",
                    titleEn = "ProSound ANC Wireless Headphones",
                    descriptionBn = "৪০ ঘণ্টা ব্যাটারি ব্যাকআপ, অ্যাক্টিভ নয়েজ ক্যান্সেলেশন, ব্লুটুথ ৫.৩ এবং ফাস্ট টাইপ-সি চার্জিং সুবিধা।",
                    descriptionEn = "40h battery backup, Active Noise Cancellation, Bluetooth 5.3, USB-C fast charging.",
                    categoryId = "cat_electronics",
                    categoryNameBn = "ইলেকট্রনিক্স",
                    price = 2490.0,
                    originalPrice = 3200.0,
                    stock = 24,
                    presetDrawable = "product_electronics",
                    featured = true,
                    flashDeal = true,
                    active = true,
                    rating = 4.9,
                    soldCount = 148,
                    tags = listOf("headphone", "anc", "bluetooth", "audio")
                ),
                "prod_amoled_watch" to Product(
                    titleBn = "স্মার্ট অ্যামোলেড ফিটনেস ওয়াচ S9",
                    titleEn = "Smart AMOLED Fitness Watch S9",
                    descriptionBn = "১.৯৬ ইঞ্চি HD AMOLED ডিসপ্লে, ব্লুটুথ কলিং, হার্ট-রেট মনিটর ও IP68 ওয়াটারপ্রুফ রেটিং।",
                    descriptionEn = "1.96-inch AMOLED display, Bluetooth calling, heart-rate & IP68 waterproof.",
                    categoryId = "cat_gadgets",
                    categoryNameBn = "স্মার্ট গ্যাজেট",
                    price = 2850.0,
                    originalPrice = 3600.0,
                    stock = 18,
                    presetDrawable = "product_electronics",
                    featured = true,
                    flashDeal = true,
                    active = true,
                    rating = 4.8,
                    soldCount = 96,
                    tags = listOf("smartwatch", "amoled", "fitness", "watch")
                ),
                "prod_royal_panjabi" to Product(
                    titleBn = "প্রিমিয়াম নেভি গোল্ড এমব্রয়ডারি পাঞ্জাবি",
                    titleEn = "Premium Navy Gold Embroidered Panjabi",
                    descriptionBn = "১০০% খাঁটি কটন ফেব্রিক, নিখুঁত গোল্ডেন এমব্রয়ডারি ও আরামদায়ক স্লিম-রেগুলার ফিট।",
                    descriptionEn = "100% pure cotton fabric with intricate golden embroidery and comfortable fit.",
                    categoryId = "cat_fashion",
                    categoryNameBn = "ফ্যাশন ও লাইফস্টাইল",
                    price = 1650.0,
                    originalPrice = 2200.0,
                    stock = 35,
                    presetDrawable = "product_fashion",
                    featured = true,
                    flashDeal = true,
                    active = true,
                    rating = 4.9,
                    soldCount = 212,
                    tags = listOf("panjabi", "fashion", "cotton", "eid")
                ),
                "prod_leather_combo" to Product(
                    titleBn = "হ্যান্ডক্রাফটেড লেদার ওয়ালেট ও ঘড়ি কম্বো",
                    titleEn = "Handcrafted Leather Wallet & Watch Combo",
                    descriptionBn = "অরিজিনাল কাউ-হাইড চামড়ার ওয়ালেট ও ক্লাসিক মিনিমালিস্ট এনালগ ঘড়ি গিফট বক্সসহ।",
                    descriptionEn = "Genuine cowhide leather wallet paired with minimalist analog watch in gift box.",
                    categoryId = "cat_fashion",
                    categoryNameBn = "ফ্যাশন ও লাইফস্টাইল",
                    price = 1390.0,
                    originalPrice = 1850.0,
                    stock = 20,
                    presetDrawable = "product_fashion",
                    featured = true,
                    flashDeal = false,
                    active = true,
                    rating = 4.7,
                    soldCount = 84,
                    tags = listOf("wallet", "watch", "gift", "leather")
                ),
                "prod_powerbank_20k" to Product(
                    titleBn = "ফাস্ট চার্জিং ২০,০০০mAh পাওয়ার ব্যাংক",
                    titleEn = "Fast Charge 20000mAh Power Bank",
                    descriptionBn = "২২.৫ ওয়াট PD ফাস্ট চার্জিং, ডুয়াল USB-A ও Type-C আউটপুট এবং LED ডিজিটাল ডিসপ্লে।",
                    descriptionEn = "22.5W PD fast charging, dual output, LED digital percentage display.",
                    categoryId = "cat_gadgets",
                    categoryNameBn = "স্মার্ট গ্যাজেট",
                    price = 1550.0,
                    originalPrice = 1990.0,
                    stock = 30,
                    presetDrawable = "product_electronics",
                    featured = false,
                    flashDeal = true,
                    active = true,
                    rating = 4.8,
                    soldCount = 134,
                    tags = listOf("powerbank", "charger", "gadget")
                ),
                "prod_coffee_maker" to Product(
                    titleBn = "মিনি ইলেকট্রিক কফি ও চা মেকার কেটলি",
                    titleEn = "Mini Electric Coffee & Tea Maker Kettle",
                    descriptionBn = "১.৫ লিটার স্টেইনলেস স্টিল বডি, অটো শাট-অফ সেফটি ও দ্রুত বয়েলিং প্রযুক্তি।",
                    descriptionEn = "1.5L stainless steel body, auto shut-off protection and rapid boil.",
                    categoryId = "cat_home",
                    categoryNameBn = "হোম ও কিচেন",
                    price = 1250.0,
                    originalPrice = 1600.0,
                    stock = 16,
                    presetDrawable = "banner_mega_sale",
                    featured = true,
                    flashDeal = false,
                    active = true,
                    rating = 4.6,
                    soldCount = 67,
                    tags = listOf("kettle", "kitchen", "home")
                )
            )
            products.forEach { (id, product) ->
                batch.set(db.collection("products").document(id), product.toCreateMap())
            }

            batch.set(
                db.collection("coupons").document("NAHID10"),
                Coupon(
                    code = "NAHID10",
                    titleBn = "১০% স্বাগতম ছাড় (সর্বোচ্চ ৩০০ টাকা)",
                    discountType = "PERCENT",
                    discountValue = 10.0,
                    minOrderAmount = 500.0,
                    maxDiscount = 300.0,
                    active = true
                ).toCreateMap()
            )

            batch.set(
                db.collection("announcements").document("welcome_promo"),
                Announcement(
                    titleBn = "স্বাগতম NAHID Zone-এ!",
                    titleEn = "Welcome to NAHID Zone!",
                    bodyBn = "NAHID10 কুপন ব্যবহার করে প্রথম অর্ডারে ১০% ছাড় উপভোগ করুন। ২০০০+ টাকা অর্ডারে ফ্রি ডেলিভারি!",
                    bodyEn = "Use coupon NAHID10 for 10% off. Free delivery on orders above ৳2000!",
                    type = "PROMO",
                    active = true
                ).toCreateMap()
            )

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed")
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    // --- PRODUCTS ---
    suspend fun saveProduct(product: Product): Result<String> {
        var path = "products"
        return try {
            requireOnline()
            requireOwner()
            val col = db.collection("products")
            val isNew = product.id.isBlank()
            val docRef = if (isNew) col.document() else col.document(product.id)
            path = docRef.path
            if (isNew) {
                docRef.set(product.toCreateMap()).await()
            } else {
                docRef.update(product.toUpdateMap()).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        val path = "products/$productId"
        return try {
            requireOnline()
            requireOwner()
            db.collection("products").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    // --- CATEGORIES ---
    suspend fun saveCategory(category: Category): Result<String> {
        var path = "categories"
        return try {
            requireOnline()
            requireOwner()
            val col = db.collection("categories")
            val isNew = category.id.isBlank()
            val docRef = if (isNew) col.document() else col.document(category.id)
            path = docRef.path
            if (isNew) {
                docRef.set(category.toCreateMap()).await()
            } else {
                docRef.update(category.toUpdateMap()).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun deleteCategory(categoryId: String): Result<Unit> {
        val path = "categories/$categoryId"
        return try {
            requireOnline()
            requireOwner()
            db.collection("categories").document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    // --- BANNERS ---
    suspend fun saveBanner(banner: Banner): Result<String> {
        var path = "banners"
        return try {
            requireOnline()
            requireOwner()
            val col = db.collection("banners")
            val isNew = banner.id.isBlank()
            val docRef = if (isNew) col.document() else col.document(banner.id)
            path = docRef.path
            if (isNew) {
                docRef.set(banner.toCreateMap()).await()
            } else {
                docRef.update(banner.toUpdateMap()).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun deleteBanner(bannerId: String): Result<Unit> {
        val path = "banners/$bannerId"
        return try {
            requireOnline()
            requireOwner()
            db.collection("banners").document(bannerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    // --- COUPONS ---
    fun observeCoupons(): Flow<List<Coupon>> = flow {
        if (!OwnerConstants.resolveOwnerStatus(auth.currentUser)) return@flow
        emitAll(
            db.collection("coupons")
                .snapshots(MetadataChanges.INCLUDE)
                .map { snap ->
                    snap.toObjects(Coupon::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    handleFirestoreError(root, OperationType.LIST, "coupons")
                    throw root
                }
        )
    }

    suspend fun saveCoupon(coupon: Coupon): Result<Unit> {
        val codeId = coupon.code.trim().uppercase()
        if (!codeId.matches(Regex("^[A-Z0-9_\\-]+$"))) {
            return Result.failure(IllegalArgumentException("কুপন কোড শুধু ইংরেজি অক্ষর ও সংখ্যা হতে হবে"))
        }
        val path = "coupons/$codeId"
        return try {
            requireOnline()
            requireOwner()
            val docRef = db.collection("coupons").document(codeId)
            val snap = docRef.get(Source.SERVER).await()
            if (snap.exists()) {
                docRef.update(coupon.toUpdateMap()).await()
            } else {
                docRef.set(coupon.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun deleteCoupon(couponId: String): Result<Unit> {
        val path = "coupons/$couponId"
        return try {
            requireOnline()
            requireOwner()
            db.collection("coupons").document(couponId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    // --- ANNOUNCEMENTS / BROADCAST NOTIFICATIONS ---
    suspend fun saveAnnouncement(announcement: Announcement): Result<String> {
        var path = "announcements"
        return try {
            requireOnline()
            requireOwner()
            val docRef = if (announcement.id.isBlank()) {
                db.collection("announcements").document()
            } else {
                db.collection("announcements").document(announcement.id)
            }
            path = docRef.path
            docRef.set(announcement.toCreateMap()).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun deleteAnnouncement(announcementId: String): Result<Unit> {
        val path = "announcements/$announcementId"
        return try {
            requireOnline()
            requireOwner()
            db.collection("announcements").document(announcementId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun sendDirectCustomerNotification(
        userId: String,
        titleBn: String,
        titleEn: String?,
        bodyBn: String,
        orderId: String? = null,
        notificationType: String = if (!orderId.isNullOrBlank()) "ORDER" else "PROMO"
    ): Result<Unit> {
        val targetUid = userId.trim()
        if (targetUid.isBlank()) return Result.failure(IllegalArgumentException("গ্রাহক নির্বাচন করুন"))
        val safeType = if (notificationType in listOf("ORDER", "PAYMENT", "PROMO", "CHAT", "SUPPORT")) notificationType else "PROMO"
        val path = "users/$targetUid/notifications"
        return try {
            requireOnline()
            requireOwner()
            val docRef = db.collection("users").document(targetUid).collection("notifications").document()
            docRef.set(
                buildMap<String, Any> {
                    put("userId", targetUid)
                    put("titleBn", titleBn.trim().take(120))
                    if (!titleEn.isNullOrBlank()) put("titleEn", titleEn.trim().take(120))
                    put("bodyBn", bodyBn.trim().take(500))
                    put("type", safeType)
                    if (!orderId.isNullOrBlank()) put("orderId", orderId.trim())
                    put("read", false)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            val msg = if (e is SecurityException || e is IllegalArgumentException) {
                e.localizedMessage
            } else {
                toUserFriendlyErrorMessage(e)
            }
            Result.failure(Exception(msg, e))
        }
    }

    // --- MASTER CONTROL PANEL / STORE SETTINGS ---
    suspend fun updateStoreSettings(settings: StoreSettings): Result<Unit> {
        val path = "store_settings/public"
        return try {
            requireOnline()
            requireOwner()
            db.collection("store_settings").document("public").set(settings.toFirestoreMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    // --- ORDERS ---
    fun observeAllOrders(): Flow<List<Order>> = flow {
        if (!OwnerConstants.resolveOwnerStatus(auth.currentUser)) return@flow
        emitAll(
            db.collection("orders")
                .snapshots(MetadataChanges.INCLUDE)
                .map { snap ->
                    snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    handleFirestoreError(root, OperationType.LIST, "orders")
                    throw root
                }
        )
    }

    suspend fun updateOrderStatusAndPayment(
        order: Order,
        newStatus: OrderStatus,
        newPaymentStatus: PaymentStatus,
        adminNote: String?
    ): Result<Unit> {
        val path = "orders/${order.id}"
        return try {
            requireOnline()
            requireOwner()
            val batch = db.batch()
            val updates = buildMap<String, Any> {
                put("orderStatus", newStatus.name)
                put("paymentStatus", newPaymentStatus.name)
                if (!adminNote.isNullOrBlank()) put("adminNote", adminNote.trim().take(500))
                put("updatedAt", FieldValue.serverTimestamp())
            }
            batch.update(db.collection("orders").document(order.id), updates)

            // Notify customer automatically
            val notifRef = db.collection("users").document(order.userId).collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "userId" to order.userId,
                    "titleBn" to "অর্ডার আপডেট: ${order.orderNumber}",
                    "titleEn" to "Order Update: ${order.orderNumber}",
                    "bodyBn" to "অর্ডার স্ট্যাটাস: ${newStatus.bn} • পেমেন্ট: ${newPaymentStatus.bn}",
                    "type" to "ORDER",
                    "orderId" to order.id,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    // --- CUSTOMER SUPPORT TICKETS ---
    fun observeAllSupportTickets(): Flow<List<SupportTicket>> = flow {
        if (!OwnerConstants.resolveOwnerStatus(auth.currentUser)) return@flow
        emitAll(
            db.collection("support_tickets")
                .snapshots(MetadataChanges.INCLUDE)
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    handleFirestoreError(root, OperationType.LIST, "support_tickets")
                    throw root
                }
        )
    }

    suspend fun updateSupportTicket(
        ticket: SupportTicket,
        newStatus: SupportTicketStatus,
        adminReply: String?
    ): Result<Unit> {
        val path = "support_tickets/${ticket.id}"
        return try {
            requireOnline()
            requireOwner()
            val batch = db.batch()
            val updates = buildMap<String, Any> {
                put("status", newStatus.name)
                if (!adminReply.isNullOrBlank()) put("adminReply", adminReply.trim().take(1000))
                put("updatedAt", FieldValue.serverTimestamp())
            }
            batch.update(db.collection("support_tickets").document(ticket.id), updates)

            val notifRef = db.collection("users").document(ticket.userId).collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "userId" to ticket.userId,
                    "titleBn" to "সাপোর্ট আপডেট: ${ticket.subject}",
                    "titleEn" to "Support Update: ${ticket.subject}",
                    "bodyBn" to buildString {
                        append("স্ট্যাটাস: ${newStatus.bn}")
                        if (!adminReply.isNullOrBlank()) {
                            append(" • উত্তর: ${adminReply.trim().take(200)}")
                        }
                    },
                    "type" to "SUPPORT",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    // --- HELP CENTER & POLICIES CMS ---
    suspend fun saveHelpArticle(article: HelpArticle): Result<String> {
        var path = "help_articles"
        return try {
            requireOnline()
            requireOwner()
            val col = db.collection("help_articles")
            val isNew = article.id.isBlank()
            val docRef = if (isNew) col.document() else col.document(article.id)
            path = docRef.path
            val snap = if (!isNew) docRef.get(Source.SERVER).await() else null
            if (snap != null && snap.exists()) {
                docRef.update(article.toUpdateMap()).await()
            } else {
                docRef.set(article.toCreateMap()).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun deleteHelpArticle(articleId: String): Result<Unit> {
        val path = "help_articles/$articleId"
        return try {
            requireOnline()
            requireOwner()
            db.collection("help_articles").document(articleId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun savePolicy(policy: StorePolicyDoc): Result<String> {
        val docId = policy.id.ifBlank { policy.policyKey }
        val path = "store_policies/$docId"
        return try {
            requireOnline()
            requireOwner()
            db.collection("store_policies").document(docId).set(policy.toFirestoreMap()).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun seedDefaultHelpAndPolicies(): Result<Unit> {
        return try {
            requireOnline()
            requireOwner()
            val batch = db.batch()
            StoreContentDefaults.defaultHelpArticles().forEach { article ->
                batch.set(db.collection("help_articles").document(article.id), article.toCreateMap())
            }
            StoreContentDefaults.defaultPolicies().forEach { policy ->
                batch.set(db.collection("store_policies").document(policy.id), policy.toFirestoreMap())
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "help_and_policies/seed")
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    // --- ACCOUNT DELETION REQUESTS MANAGEMENT ---
    fun observeAllDeletionRequests(): Flow<List<AccountDeletionRequest>> = flow {
        if (!OwnerConstants.resolveOwnerStatus(auth.currentUser)) return@flow
        emitAll(
            db.collection("account_deletion_requests")
                .snapshots(MetadataChanges.INCLUDE)
                .map { snap ->
                    snap.toObjects(AccountDeletionRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    handleFirestoreError(root, OperationType.LIST, "account_deletion_requests")
                    throw root
                }
        )
    }

    suspend fun updateDeletionRequest(
        request: AccountDeletionRequest,
        newStatus: DeletionRequestStatus,
        adminNote: String?
    ): Result<Unit> {
        val path = "account_deletion_requests/${request.id}"
        return try {
            requireOnline()
            requireOwner()
            val updates = buildMap<String, Any> {
                put("status", newStatus.name)
                if (newStatus == DeletionRequestStatus.COMPLETED) {
                    put("dataAnonymized", true)
                }
                if (!adminNote.isNullOrBlank()) put("adminNote", adminNote.trim().take(500))
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("account_deletion_requests").document(request.id).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            val msg = if (e is SecurityException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }
}
