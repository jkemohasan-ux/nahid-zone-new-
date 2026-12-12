package com.example.ui.components

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.ads.AdMobInterstitialController
import com.example.data.ads.AdMobPolicy
import com.example.domain.model.StoreSettings
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

@Composable
fun AdMobBannerSlot(
    storeSettings: StoreSettings,
    isBlockedSurface: Boolean,
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    val unitId = AdMobPolicy.resolveBannerUnitId(storeSettings)
    if (unitId == null || isBlockedSurface || !isOnline) return

    val context = LocalContext.current
    var adFailed by remember(unitId) { mutableStateOf(false) }
    if (adFailed) return

    val adView = remember(context, unitId) {
        runCatching {
            AdMobInterstitialController.ensureInitialized(context)
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = unitId
                adListener = object : AdListener() {
                    override fun onAdFailedToLoad(error: LoadAdError) {
                        visibility = View.GONE
                        adFailed = true
                    }

                    override fun onAdLoaded() {
                        visibility = View.VISIBLE
                    }
                }
                loadAd(AdRequest.Builder().build())
            }
        }.getOrNull()
    }

    if (adView == null) return

    DisposableEffect(adView) {
        onDispose {
            runCatching { adView.destroy() }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .testTag("admob_banner_slot"),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(factory = { adView })
    }
}
