package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.firebase.toUserFriendlyErrorMessage
import com.example.data.firebase.unwrapFirestoreError
import com.example.data.network.NetworkMonitor
import com.example.domain.model.AccountDeletionRequest
import com.example.domain.model.Address
import com.example.domain.model.CartItem
import com.example.domain.model.DeletionReason
import com.example.domain.model.DeletionRequestStatus
import com.example.domain.model.Order
import com.example.domain.model.OrderAddressSnapshot
import com.example.domain.model.OrderItemSnapshot
import com.example.domain.model.OrderStatus
import com.example.domain.model.PaymentMethod
import com.example.domain.model.PaymentStatus
import com.example.domain.model.Product
import com.example.domain.model.SupportTicket
import com.example.domain.model.UserGender
import com.example.domain.model.UserNotification
import com.example.domain.model.UserProfile
import com.example.domain.model.WishlistItem
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class CustomerRepository(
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

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("অনুগ্রহ করে আগে Google দিয়ে সাইন ইন করুন")

    private fun requireOnline() {
        if (networkMonitor?.isCurrentlyOnline() == false) {
            throw IOException("ইন্টারনেট সংযোগ নেই। অনুগ্রহ করে Wi-Fi বা মোবাইল ডাটা চালু করুন।")
        }
    }

    suspend fun syncUserProfile(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val path = "users/$uid"
        return try {
            requireOnline()
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get(Source.SERVER).await()
            val existingName = existing.getString("displayName").orEmpty()
            val existingDeleted = existing.getBoolean("deletionRequested") ?: false
            val payload = buildMap<String, Any> {
                put("userId", uid)
                if (!existing.exists() || existingName.isBlank()) {
                    put("displayName", user.displayName?.take(120)?.ifBlank { "NAHID Zone Customer" } ?: "NAHID Zone Customer")
                }
                put("email", user.email?.take(200) ?: "")
                if (!existingDeleted) {
                    user.photoUrl?.toString()?.take(1000)?.let { put("photoUrl", it) }
                }
                if (!existing.exists()) {
                    put("gender", UserGender.UNSPECIFIED.name)
                    put("preferredLanguage", "BN")
                    put("notificationsEnabled", true)
                    put("orderNotificationsEnabled", true)
                    put("chatNotificationsEnabled", true)
                    put("promoNotificationsEnabled", true)
                    put("deletionRequested", false)
                    put("createdAt", FieldValue.serverTimestamp())
                }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            if (existing.exists()) {
                docRef.update(payload.filterKeys { it != "userId" }).await()
            } else {
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(Exception(toUserFriendlyErrorMessage(e), e))
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        if (userId.isBlank()) return@flow
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots(com.google.firebase.firestore.MetadataChanges.INCLUDE)
                .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(root, OperationType.GET, path)
                    }
                    throw root
                }
        )
    }

    suspend fun updateProfileDetails(phone: String, preferredLanguage: String): Result<Unit> {
        var path = "users"
        return try {
            requireOnline()
            val uid = requireUserId()
            path = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "phone" to phone.trim().take(30),
                    "preferredLanguage" to if (preferredLanguage == "EN") "EN" else "BN",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            val msg = if (e is IllegalStateException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun updateAccountInformation(
        displayName: String,
        phone: String,
        gender: UserGender,
        dateOfBirth: String,
        preferredLanguage: String? = null
    ): Result<Unit> {
        var path = "users"
        return try {
            requireOnline()
            val uid = requireUserId()
            val cleanName = displayName.trim().take(120)
            require(cleanName.length >= 2) { "পূর্ণ নাম কমপক্ষে ২ অক্ষরের হতে হবে" }
            val cleanPhone = phone.trim().take(30)
            require(cleanPhone.isEmpty() || cleanPhone.length >= 10) { "সঠিক মোবাইল নম্বর দিন" }
            val cleanDob = dateOfBirth.trim().take(20)
            path = "users/$uid"
            val updates = buildMap<String, Any> {
                put("displayName", cleanName)
                put("phone", cleanPhone)
                put("gender", gender.name)
                put("dateOfBirth", cleanDob)
                if (preferredLanguage != null) {
                    put("preferredLanguage", if (preferredLanguage == "EN") "EN" else "BN")
                }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            val msg = if (e is IllegalStateException || e is IllegalArgumentException) {
                e.localizedMessage
            } else {
                toUserFriendlyErrorMessage(e)
            }
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun updateNotificationSettings(
        masterEnabled: Boolean,
        ordersEnabled: Boolean,
        chatEnabled: Boolean,
        promoEnabled: Boolean
    ): Result<Unit> {
        var path = "users"
        return try {
            requireOnline()
            val uid = requireUserId()
            path = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "notificationsEnabled" to masterEnabled,
                    "orderNotificationsEnabled" to ordersEnabled,
                    "chatNotificationsEnabled" to chatEnabled,
                    "promoNotificationsEnabled" to promoEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            val msg = if (e is IllegalStateException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    // --- ADDRESSES ---
    fun observeAddresses(userId: String): Flow<List<Address>> = flow {
        if (userId.isBlank()) return@flow
        val path = "users/$userId/addresses"
        emitAll(
            db.collection("users").document(userId).collection("addresses")
                .snapshots(com.google.firebase.firestore.MetadataChanges.INCLUDE)
                .map { snap ->
                    snap.toObjects(Address::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.defaultAddress }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    suspend fun saveAddress(address: Address, existingAddresses: List<Address>): Result<String> {
        var path = "users/addresses"
        return try {
            requireOnline()
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("addresses")
            val isNew = address.id.isBlank()
            val docRef = if (isNew) col.document() else col.document(address.id)
            path = docRef.path

            val shouldBeDefault = address.defaultAddress || existingAddresses.isEmpty()
            val batch = db.batch()
            if (shouldBeDefault) {
                existingAddresses.filter { it.id != docRef.id && it.defaultAddress }.forEach { other ->
                    batch.update(
                        col.document(other.id),
                        mapOf("defaultAddress" to false, "updatedAt" to FieldValue.serverTimestamp())
                    )
                }
            }
            val finalAddress = address.copy(defaultAddress = shouldBeDefault)
            if (isNew) {
                batch.set(docRef, finalAddress.toCreateMap(uid))
            } else {
                batch.update(docRef, finalAddress.toUpdateMap(uid))
            }
            batch.commit().await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            val msg = if (e is IllegalStateException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun deleteAddress(addressId: String): Result<Unit> {
        var path = "users/addresses/$addressId"
        return try {
            requireOnline()
            val uid = requireUserId()
            path = "users/$uid/addresses/$addressId"
            db.collection("users").document(uid).collection("addresses").document(addressId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            val msg = if (e is IllegalStateException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    // --- CART ---
    fun observeCart(userId: String): Flow<List<CartItem>> = flow {
        if (userId.isBlank()) return@flow
        val path = "users/$userId/cart"
        emitAll(
            db.collection("users").document(userId).collection("cart")
                .snapshots(com.google.firebase.firestore.MetadataChanges.INCLUDE)
                .map { snap ->
                    snap.toObjects(CartItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    suspend fun addToCart(product: Product, quantityToAdd: Long = 1L): Result<Unit> {
        var path = "users/cart/${product.id}"
        return try {
            requireOnline()
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("cart")
            val docRef = col.document(product.id)
            path = docRef.path
            val snap = docRef.get(Source.SERVER).await()
            val currentQty = snap.getLong("quantity") ?: 0L
            val maxAllowed = product.stock.coerceAtLeast(1L).coerceAtMost(99L)
            val newQty = (currentQty + quantityToAdd).coerceIn(1L, maxAllowed)

            if (snap.exists()) {
                docRef.update(
                    buildMap {
                        put("titleBn", product.titleBn)
                        put("titleEn", product.titleEn)
                        put("price", product.price)
                        if (!product.imageUrl.isNullOrBlank()) put("imageUrl", product.imageUrl)
                        if (!product.presetDrawable.isNullOrBlank()) put("presetDrawable", product.presetDrawable)
                        put("quantity", newQty)
                        put("updatedAt", FieldValue.serverTimestamp())
                    }
                ).await()
            } else {
                docRef.set(
                    buildMap {
                        put("userId", uid)
                        put("productId", product.id)
                        put("titleBn", product.titleBn)
                        put("titleEn", product.titleEn)
                        put("price", product.price)
                        if (!product.imageUrl.isNullOrBlank()) put("imageUrl", product.imageUrl)
                        if (!product.presetDrawable.isNullOrBlank()) put("presetDrawable", product.presetDrawable)
                        put("quantity", newQty)
                        put("createdAt", FieldValue.serverTimestamp())
                        put("updatedAt", FieldValue.serverTimestamp())
                    }
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            val msg = if (e is IllegalStateException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun updateCartQuantity(productId: String, newQuantity: Long): Result<Unit> {
        var path = "users/cart/$productId"
        return try {
            requireOnline()
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("cart").document(productId)
            path = docRef.path
            if (newQuantity <= 0L) {
                docRef.delete().await()
            } else {
                docRef.update(
                    mapOf(
                        "quantity" to newQuantity.coerceIn(1L, 99L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            val msg = if (e is IllegalStateException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun removeFromCart(productId: String): Result<Unit> {
        var path = "users/cart/$productId"
        return try {
            requireOnline()
            val uid = requireUserId()
            path = "users/$uid/cart/$productId"
            db.collection("users").document(uid).collection("cart").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            val msg = if (e is IllegalStateException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    // --- WISHLIST ---
    fun observeWishlist(userId: String): Flow<List<WishlistItem>> = flow {
        if (userId.isBlank()) return@flow
        val path = "users/$userId/wishlist"
        emitAll(
            db.collection("users").document(userId).collection("wishlist")
                .snapshots(com.google.firebase.firestore.MetadataChanges.INCLUDE)
                .map { snap ->
                    snap.toObjects(WishlistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    suspend fun toggleWishlist(product: Product, currentlySaved: Boolean): Result<Boolean> {
        var path = "users/wishlist/${product.id}"
        return try {
            requireOnline()
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("wishlist").document(product.id)
            path = docRef.path
            if (currentlySaved) {
                docRef.delete().await()
                Result.success(false)
            } else {
                docRef.set(
                    buildMap {
                        put("userId", uid)
                        put("productId", product.id)
                        put("titleBn", product.titleBn)
                        put("titleEn", product.titleEn)
                        put("price", product.price)
                        put("originalPrice", product.originalPrice.coerceAtLeast(product.price))
                        if (!product.imageUrl.isNullOrBlank()) put("imageUrl", product.imageUrl)
                        if (!product.presetDrawable.isNullOrBlank()) put("presetDrawable", product.presetDrawable)
                        put("createdAt", FieldValue.serverTimestamp())
                    }
                ).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            val msg = if (e is IllegalStateException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    // --- NOTIFICATIONS ---
    fun observeNotifications(userId: String): Flow<List<UserNotification>> = flow {
        if (userId.isBlank()) return@flow
        val path = "users/$userId/notifications"
        emitAll(
            db.collection("users").document(userId).collection("notifications")
                .snapshots(com.google.firebase.firestore.MetadataChanges.INCLUDE)
                .map { snap ->
                    snap.toObjects(UserNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        var path = "users/notifications/$notificationId"
        return try {
            requireOnline()
            val uid = requireUserId()
            path = "users/$uid/notifications/$notificationId"
            db.collection("users").document(uid).collection("notifications").document(notificationId)
                .update(mapOf("read" to true, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            val msg = if (e is IllegalStateException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    // --- ORDERS ---
    fun observeCustomerOrders(userId: String): Flow<List<Order>> = flow {
        if (userId.isBlank()) return@flow
        val path = "orders"
        emitAll(
            db.collection("orders")
                .whereEqualTo("userId", userId)
                .snapshots(com.google.firebase.firestore.MetadataChanges.INCLUDE)
                .map { snap ->
                    snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    suspend fun placeOrder(
        items: List<OrderItemSnapshot>,
        address: Address,
        subtotal: Double,
        deliveryCharge: Double,
        discountAmount: Double,
        couponCode: String?,
        paymentMethod: PaymentMethod,
        mfsSenderNumber: String?,
        mfsTrxId: String?,
        notes: String?,
        clearCartAfterOrder: Boolean,
        customerNameOverride: String? = null,
        customerPhoneOverride: String? = null
    ): Result<String> {
        var path = "orders"
        return try {
            requireOnline()
            val user = auth.currentUser ?: throw IllegalStateException("অর্ডার করতে Google দিয়ে সাইন ইন করুন")
            val uid = user.uid
            require(items.isNotEmpty()) { "অর্ডারের জন্য অন্তত একটি পণ্য নির্বাচন করুন" }
            if (paymentMethod != PaymentMethod.COD) {
                require(!mfsSenderNumber.isNullOrBlank() && !mfsTrxId.isNullOrBlank()) {
                    "MFS পেমেন্টের জন্য প্রেরক নম্বর এবং TrxID দিন"
                }
            }

            val finalCustomerName = customerNameOverride?.trim()?.take(120)?.takeIf { it.isNotBlank() }
                ?: address.recipientName.trim().take(120).takeIf { it.isNotBlank() }
                ?: user.displayName?.take(120).orEmpty()
            val finalCustomerPhone = customerPhoneOverride?.trim()?.take(30)?.takeIf { it.isNotBlank() }
                ?: address.phone.trim()
            require(finalCustomerName.isNotBlank() && finalCustomerPhone.length >= 10) {
                "গ্রাহকের সঠিক নাম এবং মোবাইল নম্বর লিখুন"
            }

            val total = (subtotal + deliveryCharge - discountAmount).coerceAtLeast(1.0)
            val datePart = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
            val orderNumber = "NZ-$datePart-${Random.nextInt(1000, 9999)}"
            val orderDoc = db.collection("orders").document()
            path = orderDoc.path

            val areaLabel = when {
                !address.cityCorpOrPourashavaBn.isNullOrBlank() -> address.cityCorpOrPourashavaBn
                !address.unionBn.isNullOrBlank() -> "${address.unionBn} ইউনিয়ন"
                else -> address.upazilaBn
            }

            val addressSnapshot = OrderAddressSnapshot(
                recipientName = finalCustomerName,
                phone = finalCustomerPhone,
                addressType = address.addressType,
                divisionBn = address.divisionBn,
                districtBn = address.districtBn,
                upazilaBn = address.upazilaBn,
                areaBn = areaLabel,
                wardBn = address.wardBn,
                streetOrVillage = address.streetOrVillage,
                insideDhaka = address.insideDhaka,
                postalCode = address.postalCode
            )

            val paymentStatus = if (paymentMethod == PaymentMethod.COD) {
                PaymentStatus.UNPAID.name
            } else {
                PaymentStatus.PENDING_VERIFICATION.name
            }

            val orderPayload = buildMap<String, Any> {
                put("orderNumber", orderNumber)
                put("userId", uid)
                put("customerName", finalCustomerName)
                put("customerEmail", user.email?.take(200) ?: "")
                put("customerPhone", finalCustomerPhone)
                put("items", items.map { it.toMap() })
                put("address", addressSnapshot.toMap())
                put("subtotal", subtotal)
                put("deliveryCharge", deliveryCharge)
                put("discountAmount", discountAmount)
                if (!couponCode.isNullOrBlank()) put("couponCode", couponCode.trim().uppercase())
                put("totalAmount", total)
                put("paymentMethod", paymentMethod.name)
                put("paymentStatus", paymentStatus)
                if (!mfsSenderNumber.isNullOrBlank()) put("mfsSenderNumber", mfsSenderNumber.trim())
                if (!mfsTrxId.isNullOrBlank()) put("mfsTrxId", mfsTrxId.trim().uppercase())
                put("orderStatus", OrderStatus.PENDING.name)
                if (!notes.isNullOrBlank()) put("notes", notes.trim().take(500))
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }

            // Read latest live server product stock before batching update
            val productSnaps = items.map { item ->
                item to db.collection("products").document(item.productId).get(Source.SERVER).await()
            }

            val batch = db.batch()
            batch.set(orderDoc, orderPayload)

            for ((item, prodSnap) in productSnaps) {
                if (prodSnap.exists()) {
                    val currentStock = prodSnap.getLong("stock") ?: 0L
                    if (currentStock < item.quantity) {
                        throw IllegalStateException("${item.titleBn} পণ্যের পর্যাপ্ত স্টক নেই (মজুদ: $currentStock)")
                    }
                    batch.update(
                        prodSnap.reference,
                        mapOf(
                            "stock" to FieldValue.increment(-item.quantity),
                            "soldCount" to FieldValue.increment(item.quantity),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            val notifRef = db.collection("users").document(uid).collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "userId" to uid,
                    "titleBn" to "অর্ডার গৃহীত হয়েছে ($orderNumber)",
                    "titleEn" to "Order Placed ($orderNumber)",
                    "bodyBn" to if (paymentMethod == PaymentMethod.COD) {
                        "আপনার ৳${total.toInt()} টাকার COD অর্ডার সফলভাবে সম্পন্ন হয়েছে।"
                    } else {
                        "আপনার ${paymentMethod.bn} পেমেন্ট (TrxID: ${mfsTrxId?.uppercase()}) যাচাইয়ের জন্য পাঠানো হয়েছে।"
                    },
                    "type" to "ORDER",
                    "orderId" to orderDoc.id,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (clearCartAfterOrder) {
                val cartDocs = db.collection("users").document(uid).collection("cart").get(Source.SERVER).await()
                cartDocs.documents.forEach { batch.delete(it.reference) }
            }

            batch.commit().await()
            Result.success(orderNumber)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            val msg = if (e is IllegalArgumentException || e is IllegalStateException) {
                e.localizedMessage
            } else {
                toUserFriendlyErrorMessage(e)
            }
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun cancelPendingOrder(orderId: String): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireOnline()
            requireUserId()
            db.collection("orders").document(orderId).update(
                mapOf(
                    "orderStatus" to OrderStatus.CANCELLED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            val msg = if (e is IllegalStateException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    // --- CUSTOMER SUPPORT TICKETS ---
    fun observeCustomerTickets(userId: String): Flow<List<SupportTicket>> = flow {
        if (userId.isBlank()) return@flow
        val path = "support_tickets"
        emitAll(
            db.collection("support_tickets")
                .whereEqualTo("userId", userId)
                .snapshots(com.google.firebase.firestore.MetadataChanges.INCLUDE)
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    suspend fun submitSupportTicket(ticket: SupportTicket): Result<String> {
        var path = "support_tickets"
        return try {
            requireOnline()
            val user = auth.currentUser ?: throw IllegalStateException("সহায়তা টিকিট পাঠাতে আগে Google দিয়ে সাইন ইন করুন")
            require(ticket.subject.trim().length >= 3) { "বিষয় কমপক্ষে ৩ অক্ষরের হতে হবে" }
            require(ticket.message.trim().length >= 5) { "বিস্তারিত বার্তা কমপক্ষে ৫ অক্ষরের হতে হবে" }
            val docRef = db.collection("support_tickets").document()
            path = docRef.path
            val prepared = ticket.copy(
                customerName = ticket.customerName.ifBlank { user.displayName ?: "Customer" },
                customerEmail = ticket.customerEmail.ifBlank { user.email.orEmpty() }
            )
            docRef.set(prepared.toCreateMap(user.uid)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            val msg = if (e is IllegalStateException || e is IllegalArgumentException) {
                e.localizedMessage
            } else {
                toUserFriendlyErrorMessage(e)
            }
            Result.failure(Exception(msg, e))
        }
    }

    // --- ACCOUNT DELETION WORKFLOW ---
    fun observeAccountDeletionRequests(userId: String): Flow<List<AccountDeletionRequest>> = flow {
        if (userId.isBlank()) return@flow
        val path = "account_deletion_requests"
        emitAll(
            db.collection("account_deletion_requests")
                .whereEqualTo("userId", userId)
                .snapshots(com.google.firebase.firestore.MetadataChanges.INCLUDE)
                .map { snap ->
                    snap.toObjects(AccountDeletionRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    suspend fun submitAccountDeletionRequest(
        reason: DeletionReason,
        customReasonText: String,
        details: String?,
        orders: List<Order>
    ): Result<AccountDeletionRequest> {
        var path = "account_deletion_requests"
        return try {
            requireOnline()
            val user = auth.currentUser ?: throw IllegalStateException("অনুগ্রহ করে আগে Google দিয়ে সাইন ইন করুন")
            val uid = user.uid

            val activeOrders = orders.filter {
                val st = OrderStatus.fromRaw(it.orderStatus)
                st != OrderStatus.DELIVERED && st != OrderStatus.CANCELLED
            }
            val hasPending = activeOrders.isNotEmpty()
            val pendingNumbers = activeOrders.map { it.orderNumber }.take(20)
            val reasonText = if (reason == DeletionReason.OTHER && customReasonText.isNotBlank()) {
                customReasonText.trim().take(200)
            } else {
                reason.en
            }

            val reqDoc = db.collection("account_deletion_requests").document()
            path = reqDoc.path

            val profileSnap = db.collection("users").document(uid).get(Source.SERVER).await()
            val customerName = profileSnap.getString("displayName")?.takeIf { it.isNotBlank() }
                ?: user.displayName?.take(120)?.ifBlank { "NAHID Zone Customer" }
                ?: "NAHID Zone Customer"

            if (hasPending) {
                val request = AccountDeletionRequest(
                    id = reqDoc.id,
                    userId = uid,
                    customerEmail = user.email.orEmpty(),
                    customerName = customerName,
                    reasonCode = reason.name,
                    reasonText = reasonText,
                    details = details?.trim()?.take(1000),
                    hasPendingOrders = true,
                    pendingOrdersCount = activeOrders.size.toLong(),
                    pendingOrderNumbers = pendingNumbers,
                    confirmed = true,
                    dataAnonymized = false,
                    status = DeletionRequestStatus.SCHEDULED_AFTER_ORDERS.name
                )
                val batch = db.batch()
                batch.set(reqDoc, request.toCreateMap(uid))
                if (profileSnap.exists()) {
                    batch.update(
                        db.collection("users").document(uid),
                        mapOf(
                            "deletionRequested" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
                return Result.success(request)
            }

            // No pending orders: delete eligible personal subcollections and anonymize profile data
            val subcollections = listOf("addresses", "cart", "wishlist", "notifications")
            val userRef = db.collection("users").document(uid)
            val refsToDelete = mutableListOf<com.google.firebase.firestore.DocumentReference>()
            for (sub in subcollections) {
                val docs = userRef.collection(sub).get(Source.SERVER).await().documents
                docs.forEach { refsToDelete.add(it.reference) }
            }
            refsToDelete.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it) }
                batch.commit().await()
            }

            if (profileSnap.exists()) {
                userRef.update(
                    mapOf(
                        "displayName" to "Deleted Account",
                        "phone" to "",
                        "photoUrl" to "",
                        "gender" to UserGender.UNSPECIFIED.name,
                        "dateOfBirth" to "",
                        "notificationsEnabled" to false,
                        "orderNotificationsEnabled" to false,
                        "chatNotificationsEnabled" to false,
                        "promoNotificationsEnabled" to false,
                        "deletionRequested" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val initialRequest = AccountDeletionRequest(
                id = reqDoc.id,
                userId = uid,
                customerEmail = user.email.orEmpty(),
                customerName = "Deleted Account",
                reasonCode = reason.name,
                reasonText = reasonText,
                details = details?.trim()?.take(1000),
                hasPendingOrders = false,
                pendingOrdersCount = 0L,
                pendingOrderNumbers = emptyList(),
                confirmed = true,
                dataAnonymized = true,
                status = DeletionRequestStatus.COMPLETED.name
            )
            reqDoc.set(initialRequest.toCreateMap(uid)).await()

            // Attempt Firebase Auth account deletion; if recent login is required, update status to PENDING_REVIEW
            var finalStatus = DeletionRequestStatus.COMPLETED.name
            try {
                user.delete().await()
            } catch (_: FirebaseAuthRecentLoginRequiredException) {
                finalStatus = DeletionRequestStatus.PENDING_REVIEW.name
            } catch (_: Exception) {
                finalStatus = DeletionRequestStatus.PENDING_REVIEW.name
            }

            if (finalStatus != DeletionRequestStatus.COMPLETED.name) {
                runCatching {
                    reqDoc.update(
                        mapOf(
                            "status" to finalStatus,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            Result.success(initialRequest.copy(status = finalStatus))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            val msg = if (e is IllegalStateException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun cancelAccountDeletionRequest(requestId: String): Result<Unit> {
        val path = "account_deletion_requests/$requestId"
        return try {
            requireOnline()
            val uid = requireUserId()
            val batch = db.batch()
            batch.update(
                db.collection("account_deletion_requests").document(requestId),
                mapOf(
                    "status" to DeletionRequestStatus.CANCELLED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val userRef = db.collection("users").document(uid)
            if (userRef.get(Source.SERVER).await().exists()) {
                batch.update(
                    userRef,
                    mapOf(
                        "deletionRequested" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            val msg = if (e is IllegalStateException) e.localizedMessage else toUserFriendlyErrorMessage(e)
            Result.failure(Exception(msg, e))
        }
    }
}
