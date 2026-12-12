package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.data.firebase.OwnerConstants
import com.example.data.firebase.toUserFriendlyErrorMessage
import com.example.data.network.NetworkMonitor
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import com.google.firebase.storage.storage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlin.math.roundToInt

class StorageRepository(
    context: Context,
    private val storage: FirebaseStorage = Firebase.storage,
    private val auth: FirebaseAuth = Firebase.auth,
    private val networkMonitor: NetworkMonitor = NetworkMonitor(context)
) {
    private val appContext = context.applicationContext

    suspend fun uploadImage(
        folder: String,
        itemId: String,
        imageUri: Uri,
        isBn: Boolean = true
    ): Result<String> {
        if (!OwnerConstants.resolveOwnerStatus(auth.currentUser)) {
            return Result.failure(SecurityException("শুধুমাত্র ভেরিফায়েড স্টোর মালিক ছবি আপলোড করতে পারবেন"))
        }
        if (!networkMonitor.isCurrentlyOnline()) {
            return Result.failure(IOException("ইন্টারনেট সংযোগ নেই। ছবি আপলোড করতে ইন্টারনেট চালু করুন।"))
        }

        return try {
            val jpegBytes = withContext(Dispatchers.IO) {
                compressUriToJpeg(imageUri, maxDim = 1080, quality = 82)
            } ?: return Result.failure(IllegalArgumentException("নির্বাচিত ছবিটি পড়া যায়নি"))

            val safeFolder = if (folder == "banners") "banners" else "products"
            val safeId = itemId.ifBlank { "item" }.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            val fileName = "${safeId}_${System.currentTimeMillis()}.jpg"
            val ref = storage.reference.child("$safeFolder/$fileName")

            val metadata = StorageMetadata.Builder()
                .setContentType("image/jpeg")
                .build()

            ref.putBytes(jpegBytes, metadata).await()
            val downloadUrl = ref.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(toUserFriendlyErrorMessage(e, isBn), e))
        }
    }

    private fun compressUriToJpeg(uri: Uri, maxDim: Int, quality: Int): ByteArray? {
        return runCatching {
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                val original = BitmapFactory.decodeStream(input) ?: return null
                val ratio = minOf(maxDim.toFloat() / original.width, maxDim.toFloat() / original.height, 1f)
                val targetW = (original.width * ratio).roundToInt().coerceAtLeast(1)
                val targetH = (original.height * ratio).roundToInt().coerceAtLeast(1)
                val scaled = if (targetW == original.width && targetH == original.height) {
                    original
                } else {
                    Bitmap.createScaledBitmap(original, targetW, targetH, true)
                }
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                if (scaled !== original) scaled.recycle()
                original.recycle()
                out.toByteArray()
            }
        }.getOrNull()
    }
}
