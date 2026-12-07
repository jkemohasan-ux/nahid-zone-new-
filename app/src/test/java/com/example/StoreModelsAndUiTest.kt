package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.firebase.OwnerConstants
import com.example.domain.model.Address
import com.example.domain.model.AddressType
import com.example.domain.model.AppLanguage
import com.example.domain.model.Coupon
import com.example.domain.model.OrderStatus
import com.example.domain.model.PaymentMethod
import com.example.domain.model.Product
import com.example.domain.model.StoreSettings
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.theme.NahidZoneTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    fun `product detail screen displays Buy Now beside Add to Cart and invokes callbacks`() {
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
        composeRule.onNodeWithTag("detail_add_to_cart_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("detail_buy_now_button").assertIsDisplayed().performClick()

        assertEquals(1L, addedQty)
        assertEquals(1L, buyNowQty)
    }
}
