package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.location.BangladeshLocationRepository
import com.example.domain.model.AppLanguage
import com.example.domain.model.StoreSettings
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePreset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasterControlPanelScreen(
    isVerifiedOwner: Boolean,
    initialSettings: StoreSettings,
    language: AppLanguage,
    onBack: () -> Unit,
    onSaveSettings: (StoreSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN
    val context = LocalContext.current

    if (!isVerifiedOwner) {
        Scaffold(modifier = modifier.fillMaxSize()) { inner ->
            Box(modifier = Modifier.fillMaxSize().padding(inner), contentAlignment = Alignment.Center) {
                EmptyStateView(
                    icon = Icons.Filled.Tune,
                    title = if (isBn) "অ্যাক্সেস অনুমোদিত নয়" else "Access Denied",
                    subtitle = if (isBn) "মাস্টার কন্ট্রোল শুধুমাত্র স্টোর মালিকের জন্য।" else "Owner only.",
                    actionLabel = if (isBn) "ফিরে যান" else "Go Back",
                    onAction = onBack
                )
            }
        }
        return
    }

    val locationDataset = remember(context) {
        runCatching { BangladeshLocationRepository.load(context) }.getOrNull()
    }
    val allDistrictNames = remember(locationDataset) {
        locationDataset?.districts?.map { it.en }?.sorted().orEmpty()
    }

    var draft by remember(initialSettings) { mutableStateOf(initialSettings) }
    var dhakaChargeText by remember(initialSettings) { mutableStateOf(initialSettings.dhakaDeliveryCharge.toString()) }
    var outsideChargeText by remember(initialSettings) { mutableStateOf(initialSettings.outsideDhakaDeliveryCharge.toString()) }
    var freeThresholdText by remember(initialSettings) { mutableStateOf(initialSettings.freeDeliveryThreshold.toString()) }

    var areaDropdownExpanded by remember { mutableStateOf(false) }
    var selectedAreaName by remember { mutableStateOf(allDistrictNames.firstOrNull().orEmpty()) }
    var areaChargeText by remember { mutableStateOf("") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("master_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (isBn) "ফিরে যান" else "Back")
                    }
                    Text(
                        text = if (isBn) "মাস্টার কন্ট্রোল প্যানেল" else "Master Control Panel",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 6.dp) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(14.dp)
                ) {
                    Button(
                        onClick = {
                            onSaveSettings(
                                draft.copy(
                                    dhakaDeliveryCharge = dhakaChargeText.toLongOrNull() ?: draft.dhakaDeliveryCharge,
                                    outsideDhakaDeliveryCharge = outsideChargeText.toLongOrNull() ?: draft.outsideDhakaDeliveryCharge,
                                    freeDeliveryThreshold = freeThresholdText.toLongOrNull() ?: draft.freeDeliveryThreshold
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("master_save_settings_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isBn) "সকল সেটিংস লাইভ সেভ করুন" else "Save Live Settings", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Store Branding
            ControlSectionCard(if (isBn) "১. স্টোর ব্র্যান্ডিং" else "1. Store Branding") {
                OutlinedTextField(value = draft.storeNameBn, onValueChange = { draft = draft.copy(storeNameBn = it) }, label = { Text("স্টোর নাম (বাংলা)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.storeNameEn, onValueChange = { draft = draft.copy(storeNameEn = it) }, label = { Text("Store Name (English)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.taglineBn, onValueChange = { draft = draft.copy(taglineBn = it) }, label = { Text("ট্যাগলাইন (বাংলা)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.taglineEn, onValueChange = { draft = draft.copy(taglineEn = it) }, label = { Text("Tagline (English)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }

            // 2. Customer Service Channels & Hours
            ControlSectionCard(if (isBn) "২. কাস্টমার সার্ভিস ও যোগাযোগ মাধ্যম" else "2. Customer Service & Contact") {
                SwitchRow("ফোন কল বাটন চালু", draft.supportPhoneEnabled) { draft = draft.copy(supportPhoneEnabled = it) }
                OutlinedTextField(
                    value = draft.supportPhone,
                    onValueChange = { draft = draft.copy(supportPhone = it) },
                    label = { Text("সাপোর্ট ফোন নম্বর") },
                    placeholder = { Text("01XXXXXXXXX") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("master_support_phone_input")
                )
                HorizontalDivider()
                SwitchRow("WhatsApp যোগাযোগ চালু", draft.whatsappEnabled) { draft = draft.copy(whatsappEnabled = it) }
                OutlinedTextField(
                    value = draft.whatsappNumber,
                    onValueChange = { draft = draft.copy(whatsappNumber = it) },
                    label = { Text("WhatsApp নম্বর (যেমন 8801XXXXXXXXX)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("master_whatsapp_input")
                )
                HorizontalDivider()
                SwitchRow("Facebook পেজ বাটন চালু", draft.facebookEnabled) { draft = draft.copy(facebookEnabled = it) }
                OutlinedTextField(
                    value = draft.facebookUrl,
                    onValueChange = { draft = draft.copy(facebookUrl = it) },
                    label = { Text("Facebook Page URL") },
                    placeholder = { Text("https://facebook.com/...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("master_facebook_input")
                )
                HorizontalDivider()
                SwitchRow("Instagram প্রোফাইল চালু", draft.instagramEnabled) { draft = draft.copy(instagramEnabled = it) }
                OutlinedTextField(
                    value = draft.instagramUrl,
                    onValueChange = { draft = draft.copy(instagramUrl = it) },
                    label = { Text("Instagram URL বা @username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("master_instagram_input")
                )
                HorizontalDivider()
                OutlinedTextField(value = draft.supportEmail, onValueChange = { draft = draft.copy(supportEmail = it) }, label = { Text("সাপোর্ট ইমেইল (ঐচ্ছিক)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.supportHoursBn, onValueChange = { draft = draft.copy(supportHoursBn = it) }, label = { Text("সাপোর্ট সময় (বাংলা)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.supportHoursEn, onValueChange = { draft = draft.copy(supportHoursEn = it) }, label = { Text("Support Hours (English)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.supportInstructionsBn, onValueChange = { draft = draft.copy(supportInstructionsBn = it) }, label = { Text("যোগাযোগ নির্দেশনা (বাংলা)") }, modifier = Modifier.fillMaxWidth())
            }

            // 3. Theme Colors & Mode & Language
            ControlSectionCard(if (isBn) "৩. থিম, রঙ ও ভাষা" else "3. Theme & Colors") {
                Text("ব্র্যান্ড কালার প্রিসেট:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ThemePreset.entries.forEach { preset ->
                        val selected = draft.themePreset == preset.name
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { draft = draft.copy(themePreset = preset.name) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (selected) preset.previewHex else MaterialTheme.colorScheme.outline),
                            color = if (selected) preset.previewHex.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(22.dp).clip(CircleShape).background(preset.previewHex),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("${preset.labelBn} (${preset.labelEn})", fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                }
                Text("থিম মোড:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = draft.themeMode == mode.name,
                            onClick = { draft = draft.copy(themeMode = mode.name) },
                            label = { Text(if (isBn) mode.labelBn else mode.labelEn) }
                        )
                    }
                }
                Text("ডিফল্ট ভাষা:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = draft.defaultLanguage == lang.code,
                            onClick = { draft = draft.copy(defaultLanguage = lang.code) },
                            label = { Text(lang.labelBn) }
                        )
                    }
                }
            }

            // 4. Homepage Section Visibility
            ControlSectionCard(if (isBn) "৪. হোমপেজ সেকশন কন্ট্রোল" else "4. Homepage Sections") {
                SwitchRow("প্রমোশনাল ব্যানার দেখান", draft.showBanners) { draft = draft.copy(showBanners = it) }
                SwitchRow("ক্যাটাগরি স্ট্রিপ দেখান", draft.showCategories) { draft = draft.copy(showCategories = it) }
                SwitchRow("ফ্ল্যাশ ডিল সেকশন দেখান", draft.showFlashDeals) { draft = draft.copy(showFlashDeals = it) }
                SwitchRow("ফিচার্ড/সকল পণ্য গ্রিড দেখান", draft.showFeaturedProducts) { draft = draft.copy(showFeaturedProducts = it) }
                SwitchRow("ট্রাস্ট ব্যাজ স্ট্রিপ দেখান", draft.showTrustStrip) { draft = draft.copy(showTrustStrip = it) }
            }

            // 5. Feature & Maintenance Toggles
            ControlSectionCard(if (isBn) "৫. ফিচার ও মেইনটেন্যান্স কন্ট্রোল" else "5. Features & Maintenance") {
                SwitchRow("ক্যাশ অন ডেলিভারি (COD) চালু", draft.codEnabled) { draft = draft.copy(codEnabled = it) }
                SwitchRow("ম্যানুয়াল MFS (বিকাশ/নগদ/রকেট) চালু", draft.mfsEnabled) { draft = draft.copy(mfsEnabled = it) }
                SwitchRow("কুপন সিস্টেম চালু", draft.couponsEnabled) { draft = draft.copy(couponsEnabled = it) }
                SwitchRow("উইশলিস্ট ফিচার চালু", draft.wishlistEnabled) { draft = draft.copy(wishlistEnabled = it) }
                SwitchRow("লগইন ছাড়া পণ্য ব্রাউজ চালু", draft.guestBrowsingEnabled) { draft = draft.copy(guestBrowsingEnabled = it) }
                SwitchRow(
                    label = if (isBn) "EMI কিস্তি সুবিধা সমর্থিত (EMI Policy দেখান)" else "EMI Supported (Show EMI Policy)",
                    checked = draft.emiSupported,
                    testTag = "master_emi_supported_switch"
                ) { draft = draft.copy(emiSupported = it) }
                SwitchRow("মেইনটেন্যান্স মোড (স্টোর সাময়িক বন্ধ)", draft.maintenanceMode) { draft = draft.copy(maintenanceMode = it) }
                if (draft.maintenanceMode) {
                    OutlinedTextField(
                        value = draft.maintenanceMessageBn,
                        onValueChange = { draft = draft.copy(maintenanceMessageBn = it) },
                        label = { Text("মেইনটেন্যান্স বার্তা") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 6. MFS Payment Numbers
            ControlSectionCard(if (isBn) "৬. বিকাশ / নগদ / রকেট নম্বর" else "6. MFS Merchant Numbers") {
                OutlinedTextField(value = draft.bkashNumber, onValueChange = { draft = draft.copy(bkashNumber = it) }, label = { Text("bKash নম্বর") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.nagadNumber, onValueChange = { draft = draft.copy(nagadNumber = it) }, label = { Text("Nagad নম্বর") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.rocketNumber, onValueChange = { draft = draft.copy(rocketNumber = it) }, label = { Text("Rocket নম্বর") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.mfsInstructionsBn, onValueChange = { draft = draft.copy(mfsInstructionsBn = it) }, label = { Text("পেমেন্ট নির্দেশনা") }, modifier = Modifier.fillMaxWidth())
            }

            // 7. Delivery Charges & Area-Specific Delivery Charges
            ControlSectionCard(if (isBn) "৭. ডেলিভারি চার্জ ও এলাকা ভিত্তিক চার্জ" else "7. Delivery & Area Charges") {
                OutlinedTextField(value = dhakaChargeText, onValueChange = { dhakaChargeText = it.filter(Char::isDigit) }, label = { Text("ঢাকার ভেতরে সাধারণ চার্জ (৳)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = outsideChargeText, onValueChange = { outsideChargeText = it.filter(Char::isDigit) }, label = { Text("ঢাকার বাইরে সাধারণ চার্জ (৳)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = freeThresholdText, onValueChange = { freeThresholdText = it.filter(Char::isDigit) }, label = { Text("ফ্রি ডেলিভারি সীমা (৳, ০ দিলে বন্ধ)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.estimatedDeliveryDays, onValueChange = { draft = draft.copy(estimatedDeliveryDays = it) }, label = { Text("ডেলিভারি সময়সীমা") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                HorizontalDivider()
                Text(
                    text = if (isBn) "জেলা/এলাকা ভিত্তিক বিশেষ ডেলিভারি চার্জ:" else "District/Area Specific Delivery Charges:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                if (allDistrictNames.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = areaDropdownExpanded,
                        onExpandedChange = { areaDropdownExpanded = !areaDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedAreaName,
                            onValueChange = { selectedAreaName = it },
                            readOnly = true,
                            label = { Text(if (isBn) "জেলা নির্বাচন করুন (৬৪ জেলা)" else "Select District") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = areaDropdownExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = areaDropdownExpanded,
                            onDismissRequest = { areaDropdownExpanded = false }
                        ) {
                            allDistrictNames.forEach { dist ->
                                DropdownMenuItem(
                                    text = { Text(dist) },
                                    onClick = {
                                        selectedAreaName = dist
                                        areaDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = selectedAreaName,
                        onValueChange = { selectedAreaName = it },
                        label = { Text(if (isBn) "এলাকা / জেলার নাম" else "District / Area Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = areaChargeText,
                        onValueChange = { areaChargeText = it.filter(Char::isDigit) },
                        label = { Text("চার্জ (৳)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val charge = areaChargeText.toLongOrNull()
                            if (selectedAreaName.isNotBlank() && charge != null) {
                                val updated = draft.areaDeliveryCharges.toMutableMap()
                                updated[selectedAreaName.trim()] = charge
                                draft = draft.copy(areaDeliveryCharges = updated)
                                areaChargeText = ""
                            }
                        },
                        enabled = selectedAreaName.isNotBlank() && areaChargeText.toLongOrNull() != null,
                        modifier = Modifier.height(52.dp).testTag("master_add_area_charge_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isBn) "যোগ" else "Add")
                    }
                }

                draft.areaDeliveryCharges.entries.forEach { (area, fee) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("$area : ৳$fee", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        IconButton(onClick = {
                            val updated = draft.areaDeliveryCharges.toMutableMap()
                            updated.remove(area)
                            draft = draft.copy(areaDeliveryCharges = updated)
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Remove", tint = ErrorRed)
                        }
                    }
                }
            }

            // 8. Future-Ready AdMob Controls
            ControlSectionCard(if (isBn) "৮. বিজ্ঞাপন ও AdMob কন্ট্রোল (ভবিষ্যৎ-প্রস্তুত)" else "8. AdMob Ad Controls (Future-Ready)") {
                Text(
                    text = if (isBn) {
                        "লগইন, চেকআউট, পেমেন্ট এবং অর্ডার প্লেসমেন্ট স্ক্রিনে বিজ্ঞাপন স্বয়ংক্রিয়ভাবে নিষিদ্ধ থাকবে।"
                    } else {
                        "Ads are strictly blocked on login, checkout, payment, and order placement screens."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SwitchRow("AdMob বিজ্ঞাপন মাস্টার সুইচ", draft.adsMasterEnabled) { draft = draft.copy(adsMasterEnabled = it) }
                SwitchRow("ব্যানার অ্যাড (Banner Ads) চালু", draft.bannerAdsEnabled) { draft = draft.copy(bannerAdsEnabled = it) }
                SwitchRow("ইন্টারস্টিশিয়াল অ্যাড (Interstitial Ads) চালু", draft.interstitialAdsEnabled) { draft = draft.copy(interstitialAdsEnabled = it) }
                SwitchRow("ডেভেলপমেন্ট টেস্ট অ্যাড (Google Test IDs) ব্যবহার", draft.admobUseTestAds) { draft = draft.copy(admobUseTestAds = it) }
                OutlinedTextField(
                    value = draft.admobAppId,
                    onValueChange = { draft = draft.copy(admobAppId = it) },
                    label = { Text("AdMob App ID (প্রোডাকশনের জন্য)") },
                    placeholder = { Text("ca-app-pub-xxxxxxxxxxxxxxxx~yyyyyyyyyy") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("master_admob_app_id_input")
                )
                OutlinedTextField(
                    value = draft.admobBannerUnitId,
                    onValueChange = { draft = draft.copy(admobBannerUnitId = it) },
                    label = { Text("Banner Ad Unit ID") },
                    placeholder = { Text("ca-app-pub-xxxxxxxxxxxxxxxx/zzzzzzzzzz") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("master_admob_banner_id_input")
                )
                OutlinedTextField(
                    value = draft.admobInterstitialUnitId,
                    onValueChange = { draft = draft.copy(admobInterstitialUnitId = it) },
                    label = { Text("Interstitial Ad Unit ID") },
                    placeholder = { Text("ca-app-pub-xxxxxxxxxxxxxxxx/wwwwwwwwww") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("master_admob_interstitial_id_input")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ControlSectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}
