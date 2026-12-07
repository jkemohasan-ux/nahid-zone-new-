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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.StoreSettings
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePreset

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

    var draft by remember(initialSettings) { mutableStateOf(initialSettings) }
    var dhakaChargeText by remember(initialSettings) { mutableStateOf(initialSettings.dhakaDeliveryCharge.toString()) }
    var outsideChargeText by remember(initialSettings) { mutableStateOf(initialSettings.outsideDhakaDeliveryCharge.toString()) }
    var freeThresholdText by remember(initialSettings) { mutableStateOf(initialSettings.freeDeliveryThreshold.toString()) }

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
            // 1. Branding & Support
            ControlSectionCard(if (isBn) "১. স্টোর ব্র্যান্ডিং ও সাপোর্ট" else "1. Store Branding") {
                OutlinedTextField(value = draft.storeNameBn, onValueChange = { draft = draft.copy(storeNameBn = it) }, label = { Text("স্টোর নাম (বাংলা)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.storeNameEn, onValueChange = { draft = draft.copy(storeNameEn = it) }, label = { Text("Store Name (English)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.taglineBn, onValueChange = { draft = draft.copy(taglineBn = it) }, label = { Text("ট্যাগলাইন (বাংলা)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.taglineEn, onValueChange = { draft = draft.copy(taglineEn = it) }, label = { Text("Tagline (English)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.supportPhone, onValueChange = { draft = draft.copy(supportPhone = it) }, label = { Text("সাপোর্ট ফোন") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.supportEmail, onValueChange = { draft = draft.copy(supportEmail = it) }, label = { Text("সাপোর্ট ইমেইল") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }

            // 2. Theme Colors & Mode & Language
            ControlSectionCard(if (isBn) "২. থিম, রঙ ও ভাষা" else "2. Theme & Colors") {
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

            // 3. Homepage Section Visibility
            ControlSectionCard(if (isBn) "৩. হোমপেজ সেকশন কন্ট্রোল" else "3. Homepage Sections") {
                SwitchRow("প্রমোশনাল ব্যানার দেখান", draft.showBanners) { draft = draft.copy(showBanners = it) }
                SwitchRow("ক্যাটাগরি স্ট্রিপ দেখান", draft.showCategories) { draft = draft.copy(showCategories = it) }
                SwitchRow("ফ্ল্যাশ ডিল সেকশন দেখান", draft.showFlashDeals) { draft = draft.copy(showFlashDeals = it) }
                SwitchRow("ফিচার্ড/সকল পণ্য গ্রিড দেখান", draft.showFeaturedProducts) { draft = draft.copy(showFeaturedProducts = it) }
                SwitchRow("ট্রাস্ট ব্যাজ স্ট্রিপ দেখান", draft.showTrustStrip) { draft = draft.copy(showTrustStrip = it) }
            }

            // 4. Feature & Maintenance Toggles
            ControlSectionCard(if (isBn) "৪. ফিচার ও মেইনটেন্যান্স কন্ট্রোল" else "4. Features & Maintenance") {
                SwitchRow("ক্যাশ অন ডেলিভারি (COD) চালু", draft.codEnabled) { draft = draft.copy(codEnabled = it) }
                SwitchRow("ম্যানুয়াল MFS (বিকাশ/নগদ/রকেট) চালু", draft.mfsEnabled) { draft = draft.copy(mfsEnabled = it) }
                SwitchRow("কুপন সিস্টেম চালু", draft.couponsEnabled) { draft = draft.copy(couponsEnabled = it) }
                SwitchRow("উইশলিস্ট ফিচার চালু", draft.wishlistEnabled) { draft = draft.copy(wishlistEnabled = it) }
                SwitchRow("লগইন ছাড়া পণ্য ব্রাউজ চালু", draft.guestBrowsingEnabled) { draft = draft.copy(guestBrowsingEnabled = it) }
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

            // 5. MFS Payment Numbers
            ControlSectionCard(if (isBn) "৫. বিকাশ / নগদ / রকেট নম্বর" else "5. MFS Merchant Numbers") {
                OutlinedTextField(value = draft.bkashNumber, onValueChange = { draft = draft.copy(bkashNumber = it) }, label = { Text("bKash নম্বর") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.nagadNumber, onValueChange = { draft = draft.copy(nagadNumber = it) }, label = { Text("Nagad নম্বর") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.rocketNumber, onValueChange = { draft = draft.copy(rocketNumber = it) }, label = { Text("Rocket নম্বর") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.mfsInstructionsBn, onValueChange = { draft = draft.copy(mfsInstructionsBn = it) }, label = { Text("পেমেন্ট নির্দেশনা") }, modifier = Modifier.fillMaxWidth())
            }

            // 6. Delivery Charges
            ControlSectionCard(if (isBn) "৬. ডেলিভারি চার্জ ও সময়" else "6. Delivery Charges") {
                OutlinedTextField(value = dhakaChargeText, onValueChange = { dhakaChargeText = it.filter(Char::isDigit) }, label = { Text("ঢাকার ভেতরে চার্জ (৳)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = outsideChargeText, onValueChange = { outsideChargeText = it.filter(Char::isDigit) }, label = { Text("ঢাকার বাইরে চার্জ (৳)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = freeThresholdText, onValueChange = { freeThresholdText = it.filter(Char::isDigit) }, label = { Text("ফ্রি ডেলিভারি সীমা (৳, ০ দিলে বন্ধ)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.estimatedDeliveryDays, onValueChange = { draft = draft.copy(estimatedDeliveryDays = it) }, label = { Text("ডেলিভারি সময়সীমা") }, singleLine = true, modifier = Modifier.fillMaxWidth())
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
