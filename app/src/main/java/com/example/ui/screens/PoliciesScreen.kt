package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentReturn
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.domain.model.AppLanguage
import com.example.domain.model.PolicyKey
import com.example.domain.model.StorePolicyDoc
import com.example.domain.model.StoreSettings
import com.example.ui.components.LightBlueGradientHeader
import com.example.ui.components.SettingsMenuRow
import com.example.ui.components.SettingsPalette
import com.example.ui.components.SettingsSectionCard

@Composable
fun PoliciesScreen(
    policies: List<StorePolicyDoc>,
    storeSettings: StoreSettings,
    language: AppLanguage,
    onBack: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN
    var selectedPolicy by remember { mutableStateOf<StorePolicyDoc?>(null) }

    // Ensure EMI policy is never displayed unless owner explicitly enables EMI support
    val visiblePolicies = remember(policies, storeSettings.emiSupported) {
        policies.filter { doc ->
            doc.active && (doc.policyKey != PolicyKey.EMI_POLICY.name || storeSettings.emiSupported)
        }.sortedBy { it.sortOrder }
    }

    if (selectedPolicy != null) {
        BackHandler { selectedPolicy = null }
        PolicyDetailView(
            policy = selectedPolicy!!,
            storeSettings = storeSettings,
            isBn = isBn,
            onBack = { selectedPolicy = null },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SettingsPalette.CanvasWhite)
            .navigationBarsPadding()
    ) {
        LightBlueGradientHeader(
            title = if (isBn) "নীতিমালা (Policies)" else "Policies",
            subtitle = if (isBn) "${storeSettings.storeNameBn} • আইনগত ও স্টোর নীতিমালা" else "${storeSettings.storeNameEn} • Store & Legal Policies",
            onBack = onBack,
            backTestTag = "policies_back_button"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SettingsPalette.CanvasSoft),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = if (isBn) "স্টোর নীতিমালা ও তথ্য" else "Store Policies & Disclosures",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = SettingsPalette.InkSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SettingsSectionCard {
                        visiblePolicies.forEachIndexed { index, doc ->
                            val policyKey = PolicyKey.fromRaw(doc.policyKey)
                            val title = if (isBn) {
                                doc.titleBn.ifBlank { policyKey.bn }
                            } else {
                                doc.titleEn.ifBlank { policyKey.en }
                            }
                            SettingsMenuRow(
                                icon = policyIcon(policyKey),
                                title = title,
                                subtitle = if (isBn) {
                                    doc.bodyBn.lineSequence().firstOrNull()?.take(70)
                                } else {
                                    doc.bodyEn.lineSequence().firstOrNull()?.take(70)
                                },
                                showDivider = index < visiblePolicies.lastIndex,
                                testTag = "policy_row_${doc.policyKey}",
                                onClick = { selectedPolicy = doc }
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = if (isBn) "যোগাযোগ ও নোটিফিকেশন পছন্দ" else "Notification Preferences",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = SettingsPalette.InkSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SettingsSectionCard {
                        SettingsMenuRow(
                            icon = Icons.Filled.NotificationsActive,
                            title = if (isBn) "নোটিফিকেশন সেটিংস" else "Notification Settings",
                            subtitle = if (isBn) {
                                "অর্ডার, চ্যাট ও অফার সংক্রান্ত নোটিফিকেশন নিয়ন্ত্রণ করুন"
                            } else {
                                "Manage your order, chat & promo alerts"
                            },
                            showDivider = false,
                            testTag = "policies_notification_settings_row",
                            onClick = onOpenNotificationSettings
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PolicyDetailView(
    policy: StorePolicyDoc,
    storeSettings: StoreSettings,
    isBn: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val key = PolicyKey.fromRaw(policy.policyKey)
    val title = if (isBn) policy.titleBn.ifBlank { key.bn } else policy.titleEn.ifBlank { key.en }
    val body = if (isBn) policy.bodyBn.ifBlank { policy.bodyEn } else policy.bodyEn.ifBlank { policy.bodyBn }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SettingsPalette.CanvasWhite)
            .navigationBarsPadding()
    ) {
        LightBlueGradientHeader(
            title = title,
            subtitle = if (isBn) storeSettings.storeNameBn else storeSettings.storeNameEn,
            onBack = onBack,
            backTestTag = "policy_detail_back_button"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SettingsPalette.CanvasSoft),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SettingsSectionCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .testTag("policy_detail_content_${policy.policyKey}"),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SettingsPalette.InkPrimary
                            )
                            HorizontalDivider(color = SettingsPalette.Divider)
                            Text(
                                text = body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SettingsPalette.InkSecondary
                            )

                            if (key == PolicyKey.APP_DOWNLOAD_INFO) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SettingsPalette.AccentBlueSoft,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (isBn) "অ্যাপ টেকনিক্যাল তথ্য" else "App Build Details",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = SettingsPalette.AccentBlue
                                        )
                                        Text(
                                            text = "${if (isBn) "ভার্সন" else "Version"}: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SettingsPalette.InkPrimary
                                        )
                                        Text(
                                            text = "${if (isBn) "প্যাকেজ আইডি" else "Package"}: ${BuildConfig.APPLICATION_ID}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SettingsPalette.InkSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun policyIcon(key: PolicyKey): ImageVector = when (key) {
    PolicyKey.ABOUT_US -> Icons.Filled.Info
    PolicyKey.PRIVACY_POLICY -> Icons.Filled.PrivacyTip
    PolicyKey.RETURN_REFUND_POLICY -> Icons.Filled.AssignmentReturn
    PolicyKey.COOKIES_POLICY -> Icons.Filled.Cookie
    PolicyKey.WARRANTY_POLICY -> Icons.Filled.VerifiedUser
    PolicyKey.EMI_POLICY -> Icons.Filled.CreditCard
    PolicyKey.TERMS_CONDITIONS -> Icons.Filled.Gavel
    PolicyKey.APP_DOWNLOAD_INFO -> Icons.Filled.PhoneAndroid
}
