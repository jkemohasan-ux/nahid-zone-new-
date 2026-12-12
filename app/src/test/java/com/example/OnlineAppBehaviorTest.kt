package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.firebase.toUserFriendlyErrorMessage
import com.example.domain.model.AppLanguage
import com.example.domain.model.StoreSettings
import com.example.domain.model.UiState
import com.example.ui.components.OfflineWarningBanner
import com.example.ui.components.OnlineErrorBanner
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.NahidZoneTheme
import com.example.ui.viewmodel.ProductSortOption
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.storage.StorageException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.net.SocketTimeoutException
import java.net.UnknownHostException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OnlineAppBehaviorTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `user friendly error mapping explains network and permission failures in Bengali and English`() {
        val unavailable = FirebaseFirestoreException("unavailable", FirebaseFirestoreException.Code.UNAVAILABLE)
        val permission = FirebaseFirestoreException("denied", FirebaseFirestoreException.Code.PERMISSION_DENIED)
        val dnsError = UnknownHostException("firestore.googleapis.com")
        val timeoutError = SocketTimeoutException("timed out")
        val storageNotFound = requireNotNull(StorageException.fromExceptionAndHttpCode(Exception("Not found"), 404))
        val storageForbidden = requireNotNull(StorageException.fromExceptionAndHttpCode(Exception("Forbidden"), 403))

        assertTrue(toUserFriendlyErrorMessage(unavailable, isBn = true).contains("ইন্টারনেট"))
        assertTrue(toUserFriendlyErrorMessage(unavailable, isBn = false).contains("internet connection"))
        assertTrue(toUserFriendlyErrorMessage(permission, isBn = true).contains("অনুমতি"))
        assertTrue(toUserFriendlyErrorMessage(permission, isBn = false).contains("Permission denied"))
        assertTrue(toUserFriendlyErrorMessage(dnsError, isBn = true).contains("ইন্টারনেট সংযোগ নেই"))
        assertTrue(toUserFriendlyErrorMessage(timeoutError, isBn = false).contains("internet connection"))
        assertTrue(toUserFriendlyErrorMessage(storageNotFound, isBn = true).contains("Firebase Storage"))
        assertTrue(toUserFriendlyErrorMessage(storageForbidden, isBn = false).contains("storage.rules"))
    }

    @Test
    fun `offline warning and online error banners render and invoke retry callbacks`() {
        var offlineRetried = false
        var bannerRetried = false

        composeRule.setContent {
            NahidZoneTheme {
                Column {
                    OfflineWarningBanner(
                        isBn = true,
                        onRetry = { offlineRetried = true }
                    )
                    OnlineErrorBanner(
                        message = "সার্ভারের সাথে সংযোগ ব্যর্থ",
                        isBn = false,
                        onRetry = { bannerRetried = true }
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("offline_warning_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("offline_retry_button").performClick()
        composeRule.onNodeWithTag("online_error_banner").assertIsDisplayed()
        composeRule.onNodeWithText("সার্ভারের সাথে সংযোগ ব্যর্থ").assertIsDisplayed()
        composeRule.onNodeWithTag("error_banner_retry_button").performClick()

        assertTrue(offlineRetried)
        assertTrue(bannerRetried)
    }

    @Test
    fun `home screen shows loading error state and invokes retry`() {
        var retryCount = 0

        composeRule.setContent {
            NahidZoneTheme {
                HomeScreen(
                    storeSettings = StoreSettings(),
                    language = AppLanguage.BN,
                    categoriesState = UiState.Success(emptyList()),
                    bannersState = UiState.Success(emptyList()),
                    productsState = UiState.Error("ইন্টারনেট সংযোগ নেই"),
                    filteredProducts = emptyList(),
                    announcements = emptyList(),
                    selectedCategoryId = null,
                    sortOption = ProductSortOption.POPULAR,
                    wishlistedIds = emptySet(),
                    cartCount = 0,
                    unreadNotificationsCount = 0,
                    isOwner = false,
                    onRetry = { retryCount++ },
                    onSearchClick = {},
                    onCartClick = {},
                    onNotificationsClick = {},
                    onToggleLanguage = {},
                    onSelectCategory = {},
                    onSelectSort = {},
                    onProductClick = {},
                    onToggleWishlist = {},
                    onAddToCart = {},
                    onSeedCatalogForOwner = {},
                    onOpenSignIn = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_own_store_badge").assertIsDisplayed()
        composeRule.onNodeWithText("শুধুমাত্র আমাদের নিজস্ব স্টোর").assertIsDisplayed()
        composeRule.onNodeWithTag("home_products_error_view").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("পণ্য লোড করা যায়নি").assertIsDisplayed()
        composeRule.onNodeWithText("আবার চেষ্টা করুন").performScrollTo().performClick()

        assertEquals(1, retryCount)
    }

    @Test
    fun `search screen shows online error state and triggers retry`() {
        var searchRetries = 0

        composeRule.setContent {
            NahidZoneTheme {
                SearchScreen(
                    query = "",
                    categories = emptyList(),
                    selectedCategoryId = null,
                    sortOption = ProductSortOption.POPULAR,
                    onlyInStock = false,
                    products = emptyList(),
                    productsState = UiState.Error("ক্যাটালগ লোড ব্যর্থ"),
                    language = AppLanguage.EN,
                    storeSettings = StoreSettings(),
                    wishlistedIds = emptySet(),
                    onQueryChange = {},
                    onSelectCategory = {},
                    onSelectSort = {},
                    onToggleInStock = {},
                    onProductClick = {},
                    onToggleWishlist = {},
                    onAddToCart = {},
                    onRetry = { searchRetries++ }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Could not load products").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Retry").performScrollTo().performClick()

        assertEquals(1, searchRetries)
    }

    @Test
    fun `orders screen shows online error state and triggers retry`() {
        var orderRetries = 0

        composeRule.setContent {
            NahidZoneTheme {
                OrdersScreen(
                    orders = emptyList(),
                    language = AppLanguage.BN,
                    ordersState = UiState.Error("অর্ডার সিঙ্ক ব্যর্থ"),
                    onRetry = { orderRetries++ },
                    onBack = {},
                    onOrderClick = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("অর্ডার লোড করা যায়নি").assertIsDisplayed()
        composeRule.onNodeWithText("আবার চেষ্টা করুন").performClick()

        assertEquals(1, orderRetries)
    }
}
