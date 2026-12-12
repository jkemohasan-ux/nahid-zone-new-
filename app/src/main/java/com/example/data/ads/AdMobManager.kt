package com.example.data.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import com.example.domain.model.StoreSettings
import com.example.ui.MainTab
import com.example.ui.OverlayRoute
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import java.util.concurrent.atomic.AtomicBoolean

object AdMobPolicy {
    const val TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val TEST_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    const val TEST_INTERSTITIAL_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"

    /**
     * Strict AdMob policy guard:
     * NEVER show banner or interstitial ads on Login, Checkout, Payment, Order Placement,
     * Saved Addresses, or Owner Admin screens.
     */
    fun isSensitiveOrBlockedSurface(
        topOverlay: OverlayRoute?,
        currentTab: MainTab,
        isSignInDialogOpen: Boolean,
        isAuthGateActive: Boolean
    ): Boolean {
        if (isSignInDialogOpen || isAuthGateActive) return true
        return when (topOverlay) {
            is OverlayRoute.Checkout,
            is OverlayRoute.Orders,
            is OverlayRoute.OrderDetail,
            is OverlayRoute.SavedAddresses,
            is OverlayRoute.AddressEditor,
            is OverlayRoute.Settings,
            is OverlayRoute.AccountInformation,
            is OverlayRoute.NotificationSettings,
            is OverlayRoute.Messages,
            is OverlayRoute.HelpCenter,
            is OverlayRoute.Policies,
            is OverlayRoute.AccountDeletion,
            is OverlayRoute.AdminDashboard,
            is OverlayRoute.MasterControlPanel -> true
            is OverlayRoute.ProductDetail,
            is OverlayRoute.Notifications,
            is OverlayRoute.CustomerService -> false
            null -> currentTab == MainTab.CART
        }
    }

    fun resolveBannerUnitId(settings: StoreSettings): String? {
        if (!settings.adsMasterEnabled || !settings.bannerAdsEnabled) return null
        if (settings.admobUseTestAds) return TEST_BANNER_UNIT_ID
        return settings.admobBannerUnitId.trim().takeIf { it.startsWith("ca-app-pub-") }
    }

    fun resolveInterstitialUnitId(settings: StoreSettings): String? {
        if (!settings.adsMasterEnabled || !settings.interstitialAdsEnabled) return null
        if (settings.admobUseTestAds) return TEST_INTERSTITIAL_UNIT_ID
        return settings.admobInterstitialUnitId.trim().takeIf { it.startsWith("ca-app-pub-") }
    }
}

object AdMobInterstitialController {
    private val initialized = AtomicBoolean(false)
    private var loadedInterstitial: InterstitialAd? = null
    private var isLoading = false
    private var lastShownTimestampMs = 0L
    private const val MIN_COOLDOWN_MS = 90_000L

    fun ensureInitialized(context: Context) {
        if (initialized.compareAndSet(false, true)) {
            runCatching {
                MobileAds.initialize(context.applicationContext) {}
            }.onFailure {
                initialized.set(false)
            }
        }
    }

    fun preloadIfEnabled(context: Context, settings: StoreSettings, isOnline: Boolean) {
        if (!isOnline) return
        val unitId = AdMobPolicy.resolveInterstitialUnitId(settings) ?: return
        if (loadedInterstitial != null || isLoading) return

        ensureInitialized(context)
        isLoading = true
        runCatching {
            InterstitialAd.load(
                context.applicationContext,
                unitId,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        loadedInterstitial = ad
                        isLoading = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        loadedInterstitial = null
                        isLoading = false
                    }
                }
            )
        }.onFailure {
            isLoading = false
        }
    }

    fun showIfAllowed(
        context: Context,
        settings: StoreSettings,
        isBlockedSurface: Boolean,
        isOnline: Boolean
    ): Boolean {
        if (isBlockedSurface || !isOnline) return false
        AdMobPolicy.resolveInterstitialUnitId(settings) ?: return false
        val now = System.currentTimeMillis()
        if (now - lastShownTimestampMs < MIN_COOLDOWN_MS) return false

        val activity = context.findActivity() ?: return false
        val ad = loadedInterstitial ?: return false

        loadedInterstitial = null
        lastShownTimestampMs = now
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                preloadIfEnabled(activity.applicationContext, settings, isOnline = true)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                loadedInterstitial = null
            }
        }
        return runCatching {
            ad.show(activity)
            true
        }.getOrDefault(false)
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
