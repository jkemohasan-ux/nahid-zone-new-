package com.example.data.firebase

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.storage.StorageException
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

import kotlinx.coroutines.tasks.await

object OwnerConstants {
    const val OWNER_EMAIL = "jkemohasan@gmail.com"

    fun hasOwnerClaim(claims: Map<String, Any>?): Boolean {
        if (claims == null) return false
        val roleClaim = claims["role"] as? String
        val adminClaim = claims["admin"] as? Boolean ?: false
        return roleClaim.equals("OWNER", ignoreCase = true) || adminClaim
    }

    fun isVerifiedOwner(user: FirebaseUser?, hasCustomOwnerClaim: Boolean = false): Boolean {
        if (user == null) return false
        if (hasCustomOwnerClaim) return true
        return user.isEmailVerified && user.email.equals(OWNER_EMAIL, ignoreCase = true)
    }

    suspend fun resolveOwnerStatus(user: FirebaseUser?): Boolean {
        if (user == null) return false
        if (user.isEmailVerified && user.email.equals(OWNER_EMAIL, ignoreCase = true)) return true
        return try {
            val tokenResult = user.getIdToken(false).await()
            hasOwnerClaim(tokenResult.claims)
        } catch (_: Exception) {
            false
        }
    }
}

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = Firebase.auth.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

fun unwrapFirestoreError(error: Throwable): Throwable {
    val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    return firestoreError ?: error
}

fun toUserFriendlyErrorMessage(error: Throwable, isBn: Boolean = true): String {
    val causes = generateSequence(error) { it.cause }.toList()
    val firestoreEx = causes.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
    val storageEx = causes.filterIsInstance<StorageException>().firstOrNull()
    val hasNetworkCause = causes.any {
        it is UnknownHostException || it is ConnectException || it is SocketTimeoutException || it is IOException
    }

    if (firestoreEx != null) {
        return when (firestoreEx.code) {
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> if (isBn) {
                "সার্ভারের সাথে সংযোগ পাওয়া যাচ্ছে না। অনুগ্রহ করে ইন্টারনেট সংযোগ যাচাই করে আবার চেষ্টা করুন।"
            } else {
                "Unable to reach the online server. Please check your internet connection and try again."
            }
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> if (isBn) {
                "অনুমতি পাওয়া যায়নি। অনুগ্রহ করে সাইন ইন ও অ্যাকাউন্ট যাচাই করুন।"
            } else {
                "Permission denied. Please verify your signed-in account."
            }
            FirebaseFirestoreException.Code.FAILED_PRECONDITION -> if (isBn) {
                "ডাটাবেস ইন্ডেক্স বা কনফিগারেশন প্রস্তুতির সমস্যা হয়েছে।"
            } else {
                "Database query configuration error."
            }
            else -> if (isBn) {
                "অনলাইন ডাটাবেস ত্রুটি: ${firestoreEx.localizedMessage ?: firestoreEx.code.name}"
            } else {
                "Online database error: ${firestoreEx.localizedMessage ?: firestoreEx.code.name}"
            }
        }
    }

    if (storageEx != null) {
        return when (storageEx.errorCode) {
            StorageException.ERROR_BUCKET_NOT_FOUND,
            StorageException.ERROR_PROJECT_NOT_FOUND -> if (isBn) {
                "Firebase Console-এ Storage বাকেট এখনও চালু করা হয়নি। অনুগ্রহ করে Storage চালু করুন অথবা ছবির HTTPS লিংক দিন।"
            } else {
                "Firebase Storage bucket is not initialized in Firebase Console yet."
            }
            StorageException.ERROR_NOT_AUTHORIZED,
            StorageException.ERROR_NOT_AUTHENTICATED -> if (isBn) {
                "Firebase Storage-এ ছবি আপলোডের অনুমতি নেই। স্টোরেজ রুলস (storage.rules) ও ওনার সাইন-ইন যাচাই করুন।"
            } else {
                "Not authorized to upload to Firebase Storage. Verify storage.rules and owner sign-in."
            }
            StorageException.ERROR_RETRY_LIMIT_EXCEEDED -> if (isBn) {
                "ইন্টারনেট সমস্যার কারণে ছবি আপলোড সম্পন্ন হয়নি। আবার চেষ্টা করুন।"
            } else {
                "Image upload timed out due to network issues. Please retry."
            }
            else -> if (isBn) {
                "Firebase Storage আপলোড ব্যর্থ: ${storageEx.localizedMessage ?: "অজানা ত্রুটি"}"
            } else {
                "Firebase Storage upload failed: ${storageEx.localizedMessage ?: "Unknown error"}"
            }
        }
    }

    if (hasNetworkCause) {
        return if (isBn) {
            "ইন্টারনেট সংযোগ নেই বা দুর্বল। Wi-Fi / মোবাইল ডাটা চালু করে আবার চেষ্টা করুন।"
        } else {
            "No or weak internet connection. Turn on Wi-Fi or mobile data and retry."
        }
    }

    return error.localizedMessage ?: if (isBn) "একটি ত্রুটি ঘটেছে, অনুগ্রহ করে আবার চেষ্টা করুন।" else "An error occurred. Please try again."
}
