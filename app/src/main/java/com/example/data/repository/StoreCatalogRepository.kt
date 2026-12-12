package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.firebase.toUserFriendlyErrorMessage
import com.example.data.firebase.unwrapFirestoreError
import com.example.data.network.NetworkMonitor
import com.example.domain.model.Announcement
import com.example.domain.model.Banner
import com.example.domain.model.Category
import com.example.domain.model.Coupon
import com.example.domain.model.HelpArticle
import com.example.domain.model.Product
import com.example.domain.model.StorePolicyDoc
import com.example.domain.model.StoreSettings
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.io.IOException

class StoreCatalogRepository(
    private val db: FirebaseFirestore,
    private val networkMonitor: NetworkMonitor? = null
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        networkMonitor = NetworkMonitor(context.applicationContext)
    )

    fun observeStoreSettings(): Flow<StoreSettings> =
        db.collection("store_settings").document("public")
            .snapshots(MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.toObject(StoreSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: StoreSettings()
            }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                handleFirestoreError(root, OperationType.GET, "store_settings/public")
                throw root
            }

    fun observeCategories(): Flow<List<Category>> =
        db.collection("categories")
            .snapshots(MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.toObjects(Category::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                handleFirestoreError(root, OperationType.LIST, "categories")
                throw root
            }

    fun observeBanners(): Flow<List<Banner>> =
        db.collection("banners")
            .snapshots(MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.toObjects(Banner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                handleFirestoreError(root, OperationType.LIST, "banners")
                throw root
            }

    fun observeProducts(): Flow<List<Product>> =
        db.collection("products")
            .snapshots(MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                handleFirestoreError(root, OperationType.LIST, "products")
                throw root
            }

    fun observeProduct(productId: String): Flow<Product?> =
        db.collection("products").document(productId)
            .snapshots(MetadataChanges.INCLUDE)
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                handleFirestoreError(root, OperationType.GET, "products/$productId")
                throw root
            }

    fun observeAnnouncements(): Flow<List<Announcement>> =
        db.collection("announcements")
            .snapshots(MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                handleFirestoreError(root, OperationType.LIST, "announcements")
                throw root
            }

    fun observeHelpArticles(): Flow<List<HelpArticle>> =
        db.collection("help_articles")
            .snapshots(MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.toObjects(HelpArticle::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                handleFirestoreError(root, OperationType.LIST, "help_articles")
                throw root
            }

    fun observePolicies(): Flow<List<StorePolicyDoc>> =
        db.collection("store_policies")
            .snapshots(MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.toObjects(StorePolicyDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                handleFirestoreError(root, OperationType.LIST, "store_policies")
                throw root
            }

    suspend fun validateCoupon(rawCode: String): Result<Coupon> {
        val code = rawCode.trim().uppercase()
        if (code.isBlank() || !code.matches(Regex("^[A-Za-z0-9_\\-]+$"))) {
            return Result.failure(IllegalArgumentException("সঠিক কুপন কোড লিখুন"))
        }
        if (networkMonitor?.isCurrentlyOnline() == false) {
            return Result.failure(IOException("ইন্টারনেট সংযোগ নেই। কুপন যাচাই করতে ইন্টারনেট চালু করুন।"))
        }
        val path = "coupons/$code"
        return try {
            val snap = db.collection("coupons").document(code).get(Source.SERVER).await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("কুপন কোডটি পাওয়া যায়নি"))
            }
            val coupon = snap.toObject(Coupon::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalArgumentException("কুপন তথ্য সঠিক নয়"))
            if (!coupon.active) {
                return Result.failure(IllegalArgumentException("এই কুপনটি বর্তমানে নিষ্ক্রিয়"))
            }
            Result.success(coupon)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(Exception(toUserFriendlyErrorMessage(e), e))
        }
    }
}
