package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import com.example.data.ads.AdMobPolicy
import com.example.data.firebase.OwnerConstants
import com.example.domain.model.Address
import com.example.domain.model.AddressType
import com.example.domain.model.AppLanguage
import com.example.domain.model.Coupon
import com.example.domain.model.OrderItemSnapshot
import com.example.domain.model.OrderStatus
import com.example.domain.model.PaymentMethod
import com.example.domain.model.Product
import com.example.domain.model.StoreSettings
import com.example.domain.model.SupportCategory
import com.example.domain.model.UiState
import com.example.ui.MainTab
import com.example.ui.OverlayRoute
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.CustomerServiceScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.buildWhatsAppUri
import com.example.ui.screens.normalizeInstagramUrl
import com.example.ui.screens.normalizeWebUrl
import com.example.ui.theme.NahidZoneTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StoreModelsAndUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `coupon discount calculation respects minOrderAmount, percent and maxDiscount cap`() {
        val coupon = Coupon(
            code = "NAHID10",
            discountType = "PERCENT",
            discountValue = 10.0,
            minOrderAmount = 500.0,
            maxDiscount = 300.0,
            active = true
        )
        assertEquals(0.0, coupon.calculateDiscount(400.0), 0.01)
        assertEquals(150.0, coupon.calculateDiscount(1500.0), 0.01)
        assertEquals(300.0, coupon.calculateDiscount(5000.0), 0.01)
    }

    @Test
    fun `product discount percent and enum fallbacks behave safely`() {
        val product = Product(price = 1500.0, originalPrice = 2000.0)
        assertEquals(25, product.discountPercent)
        assertEquals(OrderStatus.PENDING, OrderStatus.fromRaw("UNKNOWN_STATUS"))
        assertEquals(PaymentMethod.COD, PaymentMethod.fromRaw(null))
        assertFalse(OwnerConstants.isVerifiedOwner(null))
    }

    @Test
    fun `address formatted summary supports rural and urban Bangladesh locations`() {
        val addr = Address(
            addressType = AddressType.RURAL_UNION.name,
            divisionBn = "রাজশাহী",
            divisionEn = "Rajshahi",
            districtBn = "বগুড়া",
            districtEn = "Bogura",
            upazilaBn = "শিবগঞ্জ",
            upazilaEn = "Shibganj",
            unionBn = "সদর",
            unionEn = "Sadar",
            wardBn = "ওয়ার্ড ৩",
            wardEn = "Ward 3",
            streetOrVillage = "কামারপাড়া"
        )
        val summaryBn = addr.formattedSummary(isBn = true)
        assertTrue(summaryBn.contains("কামারপাড়া"))
        assertTrue(summaryBn.contains("ইউনিয়ন"))
        assertTrue(summaryBn.contains("বগুড়া"))
    }

    @Test
    fun `store settings resolveDeliveryCharge applies area overrides, Dhaka fallback, and free threshold`() {
        val settings = StoreSettings(
            dhakaDeliveryCharge = 60L,
            outsideDhakaDeliveryCharge = 130L,
            freeDeliveryThreshold = 2000L,
            areaDeliveryCharges = mapOf(
                "Chattogram" to 95L,
                "ঢাকা" to 50L
            )
        )
        val chattogramAddr = Address(divisionEn = "Chattogram", districtEn = "Chattogram", districtBn = "চট্টগ্রাম")
        val boguraAddr = Address(divisionEn = "Rajshahi", districtEn = "Bogura", districtBn = "বগুড়া")
        val dhakaAddr = Address(divisionEn = "Dhaka", districtEn = "Dhaka", districtBn = "ঢাকা")

        assertEquals(95.0, settings.resolveDeliveryCharge(chattogramAddr, subtotal = 800.0), 0.01)
        assertEquals(130.0, settings.resolveDeliveryCharge(boguraAddr, subtotal = 800.0), 0.01)
        assertEquals(50.0, settings.resolveDeliveryCharge(dhakaAddr, subtotal = 800.0), 0.01)
        assertEquals(0.0, settings.resolveDeliveryCharge(chattogramAddr, subtotal = 2500.0), 0.01)
    }

    @Test
    fun `admob policy enforces master toggles, test vs custom IDs, and sensitive route exclusion`() {
        val disabledMaster = StoreSettings(adsMasterEnabled = false, bannerAdsEnabled = true, interstitialAdsEnabled = true)
        assertNull(AdMobPolicy.resolveBannerUnitId(disabledMaster))
        assertNull(AdMobPolicy.resolveInterstitialUnitId(disabledMaster))

        val testAdsSettings = StoreSettings(
            adsMasterEnabled = true,
            bannerAdsEnabled = true,
            interstitialAdsEnabled = true,
            admobUseTestAds = true
        )
        assertEquals(AdMobPolicy.TEST_BANNER_UNIT_ID, AdMobPolicy.resolveBannerUnitId(testAdsSettings))
        assertEquals(AdMobPolicy.TEST_INTERSTITIAL_UNIT_ID, AdMobPolicy.resolveInterstitialUnitId(testAdsSettings))

        val prodAdsSettings = StoreSettings(
            adsMasterEnabled = true,
            bannerAdsEnabled = true,
            interstitialAdsEnabled = false,
            admobUseTestAds = false,
            admobBannerUnitId = "ca-app-pub-1234567890123456/1111111111"
        )
        assertEquals("ca-app-pub-1234567890123456/1111111111", AdMobPolicy.resolveBannerUnitId(prodAdsSettings))
        assertNull(AdMobPolicy.resolveInterstitialUnitId(prodAdsSettings))

        // Sensitive routes must NEVER allow ads
        assertTrue(AdMobPolicy.isSensitiveOrBlockedSurface(OverlayRoute.Checkout(false), MainTab.HOME, false, false))
        assertTrue(AdMobPolicy.isSensitiveOrBlockedSurface(OverlayRoute.Orders, MainTab.HOME, false, false))
        assertTrue(AdMobPolicy.isSensitiveOrBlockedSurface(OverlayRoute.OrderDetail("o1"), MainTab.HOME, false, false))
        assertTrue(AdMobPolicy.isSensitiveOrBlockedSurface(OverlayRoute.SavedAddresses, MainTab.HOME, false, false))
        assertTrue(AdMobPolicy.isSensitiveOrBlockedSurface(OverlayRoute.AddressEditor(null), MainTab.HOME, false, false))
        assertTrue(AdMobPolicy.isSensitiveOrBlockedSurface(OverlayRoute.AdminDashboard, MainTab.HOME, false, false))
        assertTrue(AdMobPolicy.isSensitiveOrBlockedSurface(OverlayRoute.MasterControlPanel, MainTab.HOME, false, false))
        assertTrue(AdMobPolicy.isSensitiveOrBlockedSurface(null, MainTab.CART, false, false))
        assertTrue(AdMobPolicy.isSensitiveOrBlockedSurface(null, MainTab.HOME, isSignInDialogOpen = true, isAuthGateActive = false))
        assertTrue(AdMobPolicy.isSensitiveOrBlockedSurface(null, MainTab.HOME, isSignInDialogOpen = false, isAuthGateActive = true))

        // Storefront & product detail & customer service allow ads when master/feature flags permit
        assertFalse(AdMobPolicy.isSensitiveOrBlockedSurface(null, MainTab.HOME, false, false))
        assertFalse(AdMobPolicy.isSensitiveOrBlockedSurface(OverlayRoute.ProductDetail(Product()), MainTab.HOME, false, false))
        assertFalse(AdMobPolicy.isSensitiveOrBlockedSurface(OverlayRoute.CustomerService, MainTab.HOME, false, false))
    }

    @Test
    fun `customer service link helpers normalize WhatsApp, Facebook, and Instagram properly`() {
        assertEquals("https://wa.me/8801712345678", buildWhatsAppUri("01712-345678"))
        assertEquals("https://facebook.com/nahidzone", normalizeWebUrl("facebook.com/nahidzone"))
        assertEquals("https://instagram.com/nahidzone.bd", normalizeInstagramUrl("@nahidzone.bd"))
        assertNull(buildWhatsAppUri("   "))
    }

    @Test
    fun `product detail screen displays Order করুন beside Add to Cart and invokes callbacks`() {
        var addedQty = 0L
        var buyNowQty = 0L
        val sampleProduct = Product(
            id = "p1",
            titleBn = "অ্যামোলেড স্মার্ট ওয়াচ",
            titleEn = "AMOLED Smart Watch",
            descriptionBn = "ব্লুটুথ কলিং সুবিধা",
            price = 2500.0,
            originalPrice = 3000.0,
            stock = 12L
        )

        composeRule.setContent {
            NahidZoneTheme {
                ProductDetailScreen(
                    product = sampleProduct,
                    storeSettings = StoreSettings(),
                    language = AppLanguage.BN,
                    isWishlisted = false,
                    onBack = {},
                    onToggleWishlist = {},
                    onAddToCart = { addedQty = it },
                    onBuyNow = { buyNowQty = it }
                )
            }
        }

        composeRule.onNodeWithText("অ্যামোলেড স্মার্ট ওয়াচ").assertIsDisplayed()
        composeRule.onNodeWithText("Order করুন").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_add_to_cart_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("detail_buy_now_button").assertIsDisplayed().performClick()

        assertEquals(1L, addedQty)
        assertEquals(1L, buyNowQty)
    }

    @Test
    fun `customer service screen shows single store notice, 4 categories, and honors owner channel switches`() {
        val settings = StoreSettings(
            whatsappEnabled = true,
            whatsappNumber = "",
            supportPhoneEnabled = true,
            supportPhone = "01700000000",
            facebookEnabled = false,
            instagramEnabled = false
        )

        composeRule.setContent {
            NahidZoneTheme {
                CustomerServiceScreen(
                    storeSettings = settings,
                    language = AppLanguage.BN,
                    isSignedIn = false,
                    defaultPhone = "",
                    ticketsState = UiState.Success(emptyList()),
                    isSubmittingTicket = false,
                    onBack = {},
                    onRetryTickets = {},
                    onRequireSignIn = {},
                    onSubmitTicket = { _, _, _, _, _, _ -> }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("শুধুমাত্র আমাদের নিজস্ব স্টোর • NAHID Zone").assertIsDisplayed()
        SupportCategory.entries.forEach { cat ->
            composeRule.onNodeWithTag("support_category_${cat.name}").assertIsDisplayed()
        }
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("contact_channel_whatsapp"))
        composeRule.onNodeWithTag("contact_channel_whatsapp").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("contact_channel_phone"))
        composeRule.onNodeWithTag("contact_channel_phone").assertIsDisplayed()
        composeRule.onNodeWithTag("contact_channel_facebook").assertDoesNotExist()
        composeRule.onNodeWithTag("contact_channel_instagram").assertDoesNotExist()
    }

    @Test
    fun `checkout screen captures customer name, phone, and area delivery charge`() {
        var capturedName = ""
        var capturedPhone = ""
        var capturedDelivery = -1.0

        val addr = Address(
            id = "a1",
            label = "বাসা",
            recipientName = "রহিম উদ্দিন",
            phone = "01711223344",
            divisionBn = "চট্টগ্রাম",
            divisionEn = "Chattogram",
            districtBn = "চট্টগ্রাম",
            districtEn = "Chattogram",
            upazilaBn = "পটিয়া",
            upazilaEn = "Patiya",
            streetOrVillage = "স্টেশন রোড",
            defaultAddress = true
        )
        val settings = StoreSettings(
            codEnabled = true,
            mfsEnabled = true,
            areaDeliveryCharges = mapOf("Chattogram" to 90L)
        )

        composeRule.setContent {
            NahidZoneTheme {
                CheckoutScreen(
                    items = listOf(OrderItemSnapshot(productId = "p1", titleBn = "পণ্য", price = 500.0, quantity = 1)),
                    addresses = listOf(addr),
                    storeSettings = settings,
                    appliedCoupon = null,
                    isSubmitting = false,
                    language = AppLanguage.BN,
                    defaultCustomerName = "রহিম উদ্দিন",
                    defaultCustomerPhone = "01711223344",
                    onBack = {},
                    onAddAddress = {},
                    onApplyCoupon = { _, _ -> },
                    onRemoveCoupon = {},
                    onPlaceOrder = { _, _, del, _, _, _, _, _, name, phone ->
                        capturedDelivery = del
                        capturedName = name
                        capturedPhone = phone
                    }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("checkout_customer_name_input").performTextReplacement("করিম আহমেদ")
        composeRule.onNodeWithTag("checkout_customer_phone_input").performTextReplacement("01812345678")
        composeRule.onNodeWithTag("place_order_button").performClick()

        assertEquals("করিম আহমেদ", capturedName)
        assertEquals("01812345678", capturedPhone)
        assertEquals(90.0, capturedDelivery, 0.01)
    }

    @Test
    fun `checkout screen warns when MFS is enabled without merchant number`() {
        val addr = Address(
            id = "a1",
            label = "বাসা",
            recipientName = "রহিম উদ্দিন",
            phone = "01711223344",
            divisionBn = "ঢাকা",
            divisionEn = "Dhaka",
            districtBn = "ঢাকা",
            districtEn = "Dhaka",
            upazilaBn = "ধানমন্ডি",
            upazilaEn = "Dhanmondi",
            streetOrVillage = "রোড ৫",
            defaultAddress = true
        )

        composeRule.setContent {
            NahidZoneTheme {
                CheckoutScreen(
                    items = listOf(OrderItemSnapshot(productId = "p1", titleBn = "পণ্য", price = 500.0, quantity = 1)),
                    addresses = listOf(addr),
                    storeSettings = StoreSettings(codEnabled = false, mfsEnabled = true),
                    appliedCoupon = null,
                    isSubmitting = false,
                    language = AppLanguage.BN,
                    onBack = {},
                    onAddAddress = {},
                    onApplyCoupon = { _, _ -> },
                    onRemoveCoupon = {},
                    onPlaceOrder = { _, _, _, _, _, _, _, _, _, _ -> }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mfs_unconfigured_warning").performScrollTo().assertIsDisplayed()
    }
}

