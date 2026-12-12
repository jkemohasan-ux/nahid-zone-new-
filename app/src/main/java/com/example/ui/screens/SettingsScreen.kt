package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.BuildConfig
import com.example.data.auth.signOutUser
import com.example.domain.model.AppLanguage
import com.example.domain.model.StoreSettings
import com.example.domain.model.UserProfile
import com.example.ui.components.GoogleSignInPromptCard
import com.example.ui.components.LightBlueGradientHeader
import com.example.ui.components.SettingsMenuRow
import com.example.ui.components.SettingsPalette
import com.example.ui.components.SettingsSectionCard
import com.google.firebase.auth.FirebaseUser

@Composable
fun SettingsScreen(
    currentUser: FirebaseUser?,
    userProfile: UserProfile?,
    storeSettings: StoreSettings,
    language: AppLanguage,
    addressesCount: Int,
    unreadMessagesCount: Int,
    isSignedIn: Boolean = currentUser != null,
    accountEmail: String = currentUser?.email.orEmpty(),
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onAuthSuccess: (FirebaseUser) -> Unit,
    onOpenAccountInfo: () -> Unit,
    onOpenAddressBook: () -> Unit,
    onOpenMessages: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenPolicies: () -> Unit,
    onOpenHelpCenter: () -> Unit,
    onOpenAccountDeletion: () -> Unit,
    onSignedOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SettingsPalette.CanvasWhite)
            .navigationBarsPadding()
    ) {
        LightBlueGradientHeader(
            title = if (isBn) "সেটিংস" else "Settings",
            subtitle = if (isBn) "${storeSettings.storeNameBn} • অ্যাকাউন্ট ও সহায়তা" else "${storeSettings.storeNameEn} • Account & Support",
            onBack = onBack,
            backTestTag = "settings_back_button",
            trailingContent = {
                TextButton(
                    onClick = onToggleLanguage,
                    modifier = Modifier.testTag("settings_language_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = null,
                        tint = SettingsPalette.AccentBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isBn) "EN" else "বাংলা",
                        color = SettingsPalette.InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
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
                if (!isSignedIn) {
                    item {
                        GoogleSignInPromptCard(
                            titleBn = if (isBn) "NAHID Zone-এ সাইন ইন করুন" else "Sign in to NAHID Zone",
                            subtitleBn = if (isBn) {
                                "অ্যাকাউন্ট তথ্য, ঠিকানা বই, বার্তা ও নোটিফিকেশন সেটিংস পরিচালনা করতে Google দিয়ে সাইন ইন করুন।"
                            } else {
                                "Sign in with Google to manage your account information, address book, messages, and notifications."
                            },
                            onAuthSuccess = onAuthSuccess
                        )
                    }
                } else {
                    item {
                        SettingsSectionCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = userProfile?.displayName?.ifBlank { currentUser?.displayName ?: "NAHID Zone Customer" }
                                            ?: (currentUser?.displayName ?: "NAHID Zone Customer"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = SettingsPalette.InkPrimary
                                    )
                                    Text(
                                        text = accountEmail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SettingsPalette.InkSecondary
                                    )
                                    val phoneText = userProfile?.phone?.takeIf { it.isNotBlank() }
                                    if (phoneText != null) {
                                        Text(
                                            text = phoneText,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SettingsPalette.AccentBlue
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SettingsPalette.AccentBlueSoft
                                ) {
                                    Text(
                                        text = if (isBn) "যাচাইকৃত" else "Verified",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = SettingsPalette.AccentBlue,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = if (isBn) "অ্যাকাউন্ট ও পছন্দসমূহ" else "Account & Preferences",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = SettingsPalette.InkSecondary,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        SettingsSectionCard {
                            SettingsMenuRow(
                                icon = Icons.Filled.PersonOutline,
                                title = if (isBn) "অ্যাকাউন্ট তথ্য" else "Account Information",
                                subtitle = if (isBn) "নাম, মোবাইল নম্বর, ইমেইল, লিঙ্গ ও জন্মতারিখ" else "Full name, phone, email, gender & date of birth",
                                testTag = "settings_account_info_row",
                                onClick = onOpenAccountInfo
                            )
                            SettingsMenuRow(
                                icon = Icons.Filled.LocationOn,
                                title = if (isBn) "ঠিকানা বই (Address Book)" else "Address Book",
                                subtitle = if (isBn) "একাধিক ডেলিভারি ঠিকানা যোগ, সম্পাদনা ও ক্লোন করুন" else "Add, edit, clone & set default Bangladesh address",
                                badgeCount = addressesCount,
                                testTag = "settings_address_book_row",
                                onClick = onOpenAddressBook
                            )
                            SettingsMenuRow(
                                icon = Icons.Filled.Forum,
                                title = if (isBn) "বার্তা ও ইনবক্স (Messages)" else "Messages",
                                subtitle = if (isBn) "স্টোর বার্তা ও কাস্টমার সাপোর্ট উত্তর" else "Support replies and store messages",
                                badgeCount = unreadMessagesCount,
                                testTag = "settings_messages_row",
                                onClick = onOpenMessages
                            )
                            SettingsMenuRow(
                                icon = Icons.Filled.NotificationsActive,
                                title = if (isBn) "নোটিফিকেশন সেটিংস" else "Notification Settings",
                                subtitle = if (isBn) "অর্ডার, চ্যাট ও প্রোমো নোটিফিকেশন চালু/বন্ধ" else "Control order, chat & promo alerts",
                                showDivider = false,
                                testTag = "settings_notification_settings_row",
                                onClick = onOpenNotificationSettings
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = if (isBn) "নীতিমালা ও সহায়তা" else "Policies & Help",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = SettingsPalette.InkSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SettingsSectionCard {
                        SettingsMenuRow(
                            icon = Icons.Filled.Description,
                            title = if (isBn) "নীতিমালা (Policies)" else "Policies",
                            subtitle = if (isBn) "আমাদের সম্পর্কে, গোপনীয়তা, রিটার্ন ও শর্তাবলী" else "About Us, Privacy, Return/Refund, Warranty & Terms",
                            testTag = "settings_policies_row",
                            onClick = onOpenPolicies
                        )
                        SettingsMenuRow(
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            title = if (isBn) "হেল্প সেন্টার (Help Center)" else "Help Center",
                            subtitle = if (isBn) "অনুসন্ধানযোগ্য প্রশ্নোত্তর, কল ও সোশ্যাল সহায়তা" else "Searchable FAQ, Call Us & support channels",
                            showDivider = isSignedIn,
                            testTag = "settings_help_center_row",
                            onClick = onOpenHelpCenter
                        )
                        if (isSignedIn) {
                            SettingsMenuRow(
                                icon = Icons.Filled.DeleteForever,
                                title = if (isBn) "অ্যাকাউন্ট মুছে ফেলার অনুরোধ" else "Request Account Deletion",
                                subtitle = if (isBn) "ডাটা সুরক্ষা ও অ্যাকাউন্ট বন্ধের আবেদন" else "Review retained data & submit deletion request",
                                isDestructive = true,
                                showDivider = false,
                                testTag = "settings_account_deletion_row",
                                onClick = onOpenAccountDeletion
                            )
                        }
                    }
                }

                if (isSignedIn) {
                    item {
                        OutlinedButton(
                            onClick = { showLogoutDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("settings_logout_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SettingsPalette.CardBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SettingsPalette.CanvasWhite,
                                contentColor = SettingsPalette.DangerRed
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBn) "লগ আউট করুন" else "Log Out",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 18.dp)
                            .testTag("settings_app_version_footer"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "${storeSettings.storeNameBn} (${storeSettings.storeNameEn})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = SettingsPalette.InkPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isBn) {
                                "অ্যাপ ভার্সন ${BuildConfig.VERSION_NAME} (বিল্ড ${BuildConfig.VERSION_CODE}) • শুধুমাত্র আমাদের নিজস্ব স্টোর"
                            } else {
                                "App Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE}) • Our Own Exclusive Store"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = SettingsPalette.InkSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = SettingsPalette.CanvasWhite,
            title = {
                Text(
                    text = if (isBn) "লগ আউট নিশ্চিত করুন" else "Confirm Log Out",
                    color = SettingsPalette.InkPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isBn) {
                        "আপনি কি NAHID Zone থেকে লগ আউট করতে চান? পরে আবার Google দিয়ে সাইন ইন করতে পারবেন।"
                    } else {
                        "Are you sure you want to log out from NAHID Zone?"
                    },
                    color = SettingsPalette.InkSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        signOutUser(credentialManager, scope, onSignOutComplete = onSignedOut)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SettingsPalette.DangerRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_settings_logout_button")
                ) {
                    Text(if (isBn) "হ্যাঁ, লগ আউট" else "Log Out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(if (isBn) "বাতিল" else "Cancel")
                }
            }
        )
    }
}
