package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import com.example.data.ads.AdMobPolicy
import com.example.domain.model.AccountDeletionRequest
import com.example.domain.model.Address
import com.example.domain.model.AppLanguage
import com.example.domain.model.DeletionReason
import com.example.domain.model.DeletionRequestStatus
import com.example.domain.model.HelpCategory
import com.example.domain.model.Order
import com.example.domain.model.OrderStatus
import com.example.domain.model.PolicyKey
import com.example.domain.model.StoreContentDefaults
import com.example.domain.model.StoreSettings
import com.example.domain.model.SupportCategory
import com.example.domain.model.SupportTicket
import com.example.domain.model.SupportTicketStatus
import com.example.domain.model.UiState
import com.example.domain.model.UserGender
import com.example.domain.model.UserNotification
import com.example.domain.model.UserProfile
import com.example.ui.MainTab
import com.example.ui.OverlayRoute
import com.example.ui.screens.AccountDeletionScreen
import com.example.ui.screens.AccountInformationScreen
import com.example.ui.screens.AddressEditorScreen
import com.example.ui.screens.HelpCenterScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.NotificationSettingsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PoliciesScreen
import com.example.ui.screens.SavedAddressesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.NahidZoneTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsAndAccountUpgradeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `admob policy blocks ads on all settings and account surfaces`() {
        val blockedRoutes = listOf(
            OverlayRoute.Settings,
            OverlayRoute.AccountInformation,
            OverlayRoute.NotificationSettings,
            OverlayRoute.Messages,
            OverlayRoute.HelpCenter,
            OverlayRoute.Policies,
            OverlayRoute.AccountDeletion
        )
        blockedRoutes.forEach { route ->
            assertTrue(
                "Expected $route to block ads",
                AdMobPolicy.isSensitiveOrBlockedSurface(route, MainTab.HOME, false, false)
            )
        }
    }

    @Test
    fun `default help articles cover all 11 categories and default policies cover all 8 keys`() {
        val articles = StoreContentDefaults.defaultHelpArticles()
        val coveredCategories = articles.map { HelpCategory.fromRaw(it.category) }.toSet()
        assertEquals(HelpCategory.entries.toSet(), coveredCategories)

        val policies = StoreContentDefaults.defaultPolicies()
        val coveredPolicyKeys = policies.map { PolicyKey.fromRaw(it.policyKey) }.toSet()
        assertEquals(PolicyKey.entries.toSet(), coveredPolicyKeys)
    }

    @Test
    fun `settings screen shows signed-in menu items, version footer, and invokes row callbacks`() {
        var openedAccountInfo = false
        var openedAddressBook = false
        var openedMessages = false
        var openedNotifSettings = false
        var openedPolicies = false
        var openedHelp = false
        var openedDeletion = false

        composeRule.setContent {
            NahidZoneTheme {
                SettingsScreen(
                    currentUser = null,
                    userProfile = UserProfile(
                        userId = "u1",
                        displayName = "নাহিদ ইসলাম",
                        email = "nahid@example.com",
                        phone = "01711000111"
                    ),
                    storeSettings = StoreSettings(),
                    language = AppLanguage.BN,
                    addressesCount = 2,
                    unreadMessagesCount = 3,
                    isSignedIn = true,
                    accountEmail = "nahid@example.com",
                    onBack = {},
                    onToggleLanguage = {},
                    onAuthSuccess = {},
                    onOpenAccountInfo = { openedAccountInfo = true },
                    onOpenAddressBook = { openedAddressBook = true },
                    onOpenMessages = { openedMessages = true },
                    onOpenNotificationSettings = { openedNotifSettings = true },
                    onOpenPolicies = { openedPolicies = true },
                    onOpenHelpCenter = { openedHelp = true },
                    onOpenAccountDeletion = { openedDeletion = true },
                    onSignedOut = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("nahid@example.com").assertIsDisplayed()

        val listNode = composeRule.onAllNodes(hasScrollAction()).onFirst()

        listNode.performScrollToNode(hasTestTag("settings_account_info_row"))
        composeRule.onNodeWithTag("settings_account_info_row").performScrollTo().performClick()

        composeRule.onNodeWithTag("settings_address_book_row").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_messages_row").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_notification_settings_row").performScrollTo().performClick()

        listNode.performScrollToNode(hasTestTag("settings_policies_row"))
        composeRule.onNodeWithTag("settings_policies_row").performScrollTo().performClick()

        composeRule.onNodeWithTag("settings_help_center_row").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_account_deletion_row").performScrollTo().performClick()

        listNode.performScrollToNode(hasTestTag("settings_logout_button"))
        composeRule.onNodeWithTag("settings_logout_button").assertIsDisplayed()

        listNode.performScrollToNode(hasTestTag("settings_app_version_footer"))
        composeRule.onNodeWithTag("settings_app_version_footer").assertIsDisplayed()
        composeRule.onNodeWithText("অ্যাপ ভার্সন ${BuildConfig.VERSION_NAME}", substring = true).assertIsDisplayed()

        assertTrue(openedAccountInfo)
        assertTrue(openedAddressBook)
        assertTrue(openedMessages)
        assertTrue(openedNotifSettings)
        assertTrue(openedPolicies)
        assertTrue(openedHelp)
        assertTrue(openedDeletion)
    }

    @Test
    fun `settings screen in guest mode hides account-only rows and shows public policies and help`() {
        composeRule.setContent {
            NahidZoneTheme {
                SettingsScreen(
                    currentUser = null,
                    userProfile = null,
                    storeSettings = StoreSettings(),
                    language = AppLanguage.EN,
                    addressesCount = 0,
                    unreadMessagesCount = 0,
                    isSignedIn = false,
                    accountEmail = "",
                    onBack = {},
                    onToggleLanguage = {},
                    onAuthSuccess = {},
                    onOpenAccountInfo = {},
                    onOpenAddressBook = {},
                    onOpenMessages = {},
                    onOpenNotificationSettings = {},
                    onOpenPolicies = {},
                    onOpenHelpCenter = {},
                    onOpenAccountDeletion = {},
                    onSignedOut = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_account_info_row").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_logout_button").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_account_deletion_row").assertDoesNotExist()

        val listNode = composeRule.onAllNodes(hasScrollAction()).onFirst()
        listNode.performScrollToNode(hasTestTag("settings_policies_row"))
        composeRule.onNodeWithTag("settings_policies_row").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_help_center_row").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `account information screen keeps email read-only and saves edited fields`() {
        var savedName = ""
        var savedPhone = ""
        var savedGender: UserGender? = null
        var savedDob = ""

        composeRule.setContent {
            NahidZoneTheme {
                AccountInformationScreen(
                    currentUser = null,
                    userProfile = UserProfile(
                        userId = "u1",
                        displayName = "আগের নাম",
                        email = "verified@gmail.com",
                        phone = "01700000000",
                        gender = UserGender.UNSPECIFIED.name,
                        dateOfBirth = "1998-05-14"
                    ),
                    language = AppLanguage.BN,
                    isSaving = false,
                    isSignedIn = true,
                    accountEmail = "verified@gmail.com",
                    onBack = {},
                    onAuthSuccess = {},
                    onSaveAccountInfo = { name, phone, gender, dob, _ ->
                        savedName = name
                        savedPhone = phone
                        savedGender = gender
                        savedDob = dob
                    }
                )
            }
        }

        composeRule.waitForIdle()
        val listNode = composeRule.onAllNodes(hasScrollAction()).onFirst()
        listNode.performScrollToNode(hasTestTag("account_info_name_input"))

        composeRule.onNodeWithTag("account_info_email_readonly").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithTag("account_info_name_input").performScrollTo().performTextReplacement("নাহিদ হাসান")
        composeRule.onNodeWithTag("account_info_phone_input").performScrollTo().performTextReplacement("01811223344")
        composeRule.onNodeWithTag("account_info_gender_MALE").performScrollTo().performClick()
        composeRule.onNodeWithTag("account_info_save_button").performScrollTo().performClick()

        assertEquals("নাহিদ হাসান", savedName)
        assertEquals("01811223344", savedPhone)
        assertEquals(UserGender.MALE, savedGender)
        assertEquals("1998-05-14", savedDob)
    }

    @Test
    fun `address book clone button triggers clone callback`() {
        val original = Address(
            id = "addr_1",
            label = "বাসা",
            recipientName = "রাকিব হাসান",
            phone = "01711223344",
            divisionBn = "ঢাকা",
            divisionEn = "Dhaka",
            districtBn = "ঢাকা",
            districtEn = "Dhaka",
            upazilaBn = "ধানমন্ডি",
            upazilaEn = "Dhanmondi",
            streetOrVillage = "রোড ৫, বাসা ১২",
            defaultAddress = true
        )
        var clonedClicked: Address? = null

        composeRule.setContent {
            NahidZoneTheme {
                SavedAddressesScreen(
                    addresses = listOf(original),
                    language = AppLanguage.BN,
                    onBack = {},
                    onAddNew = {},
                    onEditAddress = {},
                    onCloneAddress = { clonedClicked = it },
                    onDeleteAddress = {},
                    onSetDefault = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("clone_address_addr_1").performClick()
        assertEquals(original, clonedClicked)
    }

    @Test
    fun `cloned address editor pre-fills fields and saves with empty id`() {
        val original = Address(
            id = "addr_1",
            label = "বাসা",
            recipientName = "রাকিব হাসান",
            phone = "01711223344",
            divisionBn = "ঢাকা",
            divisionEn = "Dhaka",
            districtBn = "ঢাকা",
            districtEn = "Dhaka",
            upazilaBn = "ধানমন্ডি",
            upazilaEn = "Dhanmondi",
            streetOrVillage = "রোড ৫, বাসা ১২",
            defaultAddress = true
        )
        var savedClone: Address? = null

        composeRule.setContent {
            NahidZoneTheme {
                AddressEditorScreen(
                    initialAddress = original,
                    defaultName = original.recipientName,
                    language = AppLanguage.BN,
                    isClone = true,
                    onBack = {},
                    onSave = { savedClone = it }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("ঠিকানা ক্লোন করুন").assertIsDisplayed()
        composeRule.onNodeWithTag("save_address_button").performClick()

        assertNotNull(savedClone)
        assertEquals("", savedClone?.id)
        assertEquals("বাসা (কপি)", savedClone?.label)
        assertEquals("রাকিব হাসান", savedClone?.recipientName)
    }

    @Test
    fun `help center shows all 11 categories, filters FAQ search, expands answer, and displays support channels`() {
        val articles = StoreContentDefaults.defaultHelpArticles()
        val settings = StoreSettings(
            supportPhoneEnabled = true,
            supportPhone = "01711223344",
            whatsappEnabled = true,
            whatsappNumber = "01711223344",
            facebookEnabled = true,
            facebookUrl = "https://facebook.com/nahidzone",
            instagramEnabled = true,
            instagramUrl = "https://instagram.com/nahidzone"
        )

        composeRule.setContent {
            NahidZoneTheme {
                HelpCenterScreen(
                    articles = articles,
                    storeSettings = settings,
                    language = AppLanguage.EN,
                    onBack = {},
                    onOpenCustomerService = {}
                )
            }
        }

        composeRule.waitForIdle()
        HelpCategory.entries.forEach { cat ->
            composeRule.onNodeWithTag("help_category_${cat.name}").performScrollTo().assertIsDisplayed()
        }

        // Search for "refund" while search field is at top, then expand matching article
        composeRule.onNodeWithTag("help_search_input").performTextReplacement("refund")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("help_article_help_refund_1").performClick()
        composeRule.onNodeWithText("3–5 business days", substring = true).assertIsDisplayed()

        // Scroll down to direct support channels
        val listNode = composeRule.onAllNodes(hasScrollAction()).onFirst()
        listNode.performScrollToNode(hasTestTag("help_call_us_button"))
        composeRule.onNodeWithTag("help_call_us_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("help_whatsapp_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("help_facebook_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("help_instagram_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `policies screen hides EMI policy when store disables EMI`() {
        val policies = StoreContentDefaults.defaultPolicies()

        composeRule.setContent {
            NahidZoneTheme {
                PoliciesScreen(
                    policies = policies,
                    storeSettings = StoreSettings(emiSupported = false),
                    language = AppLanguage.EN,
                    onBack = {},
                    onOpenNotificationSettings = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("policy_row_ABOUT_US").assertIsDisplayed()
        composeRule.onNodeWithTag("policy_row_PRIVACY_POLICY").assertIsDisplayed()
        composeRule.onNodeWithTag("policy_row_EMI_POLICY").assertDoesNotExist()

        val listNode = composeRule.onAllNodes(hasScrollAction()).onFirst()
        listNode.performScrollToNode(hasTestTag("policies_notification_settings_row"))
        composeRule.onNodeWithTag("policies_notification_settings_row").assertIsDisplayed()
    }

    @Test
    fun `policies screen shows EMI policy when enabled and opens policy detail reader`() {
        val policies = StoreContentDefaults.defaultPolicies()

        composeRule.setContent {
            NahidZoneTheme {
                PoliciesScreen(
                    policies = policies,
                    storeSettings = StoreSettings(emiSupported = true),
                    language = AppLanguage.EN,
                    onBack = {},
                    onOpenNotificationSettings = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("policy_row_EMI_POLICY").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("policy_row_PRIVACY_POLICY").performScrollTo().performClick()
        composeRule.onNodeWithTag("policy_detail_content_PRIVACY_POLICY").assertIsDisplayed()
    }

    @Test
    fun `notifications screen scopes to signed-in user and filters Orders vs Chat`() {
        val sampleNotifications = listOf(
            UserNotification(id = "n1", userId = "u1", titleEn = "Order Shipped", bodyEn = "Parcel on the way", type = "ORDER"),
            UserNotification(id = "n2", userId = "u1", titleEn = "Support Reply", bodyEn = "Agent replied", type = "CHAT"),
            UserNotification(id = "n3", userId = "u2", titleEn = "Other User Private", bodyEn = "Should never appear", type = "ORDER")
        )

        composeRule.setContent {
            NahidZoneTheme {
                NotificationsScreen(
                    currentUser = null,
                    announcements = emptyList(),
                    notifications = sampleNotifications,
                    language = AppLanguage.EN,
                    notificationsState = UiState.Success(sampleNotifications),
                    userProfile = UserProfile(userId = "u1", notificationsEnabled = true),
                    isSignedIn = true,
                    accountUid = "u1",
                    onBack = {},
                    onMarkRead = {},
                    onAuthSuccess = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("notification_card_n1").assertIsDisplayed()
        composeRule.onNodeWithTag("notification_card_n2").assertIsDisplayed()
        composeRule.onNodeWithTag("notification_card_n3").assertDoesNotExist()

        composeRule.onNodeWithTag("notif_filter_ORDERS").performClick()
        composeRule.onNodeWithTag("notification_card_n1").assertIsDisplayed()
        composeRule.onNodeWithTag("notification_card_n2").assertDoesNotExist()

        composeRule.onNodeWithTag("notif_filter_CHAT").performClick()
        composeRule.onNodeWithTag("notification_card_n2").assertIsDisplayed()
        composeRule.onNodeWithTag("notification_card_n1").assertDoesNotExist()
    }

    @Test
    fun `messages screen displays support chat alerts and ticket replies`() {
        val sampleNotifications = listOf(
            UserNotification(id = "n2", userId = "u1", titleEn = "Support Reply", bodyEn = "Agent replied", type = "CHAT")
        )

        composeRule.setContent {
            NahidZoneTheme {
                MessagesScreen(
                    currentUser = null,
                    notifications = sampleNotifications,
                    ticketsState = UiState.Success(
                        listOf(
                            SupportTicket(
                                id = "t1",
                                userId = "u1",
                                category = SupportCategory.ORDER_SUPPORT.name,
                                subject = "Parcel delay",
                                message = "Where is my order?",
                                status = SupportTicketStatus.IN_PROGRESS.name,
                                adminReply = "Reaching tomorrow morning"
                            )
                        )
                    ),
                    language = AppLanguage.EN,
                    isSignedIn = true,
                    accountUid = "u1",
                    onBack = {},
                    onMarkNotificationRead = {},
                    onOpenCustomerService = {},
                    onRetryTickets = {},
                    onAuthSuccess = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Support Reply").assertIsDisplayed()
        composeRule.onNodeWithText("Reaching tomorrow morning").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `notification settings switches toggle master and category flags`() {
        var lastSaved: List<Boolean>? = null
        composeRule.setContent {
            NahidZoneTheme {
                NotificationSettingsScreen(
                    currentUser = null,
                    userProfile = UserProfile(
                        userId = "u1",
                        notificationsEnabled = true,
                        orderNotificationsEnabled = true,
                        chatNotificationsEnabled = true,
                        promoNotificationsEnabled = true
                    ),
                    language = AppLanguage.EN,
                    isSignedIn = true,
                    onBack = {},
                    onAuthSuccess = {},
                    onSaveSettings = { m, o, c, p -> lastSaved = listOf(m, o, c, p) },
                    onOpenNotifications = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("notif_chat_switch").performScrollTo().performClick()
        assertEquals(listOf(true, true, false, true), lastSaved)

        composeRule.onNodeWithTag("notif_master_switch").performScrollTo().performClick()
        assertEquals(listOf(false, true, false, true), lastSaved)
    }

    @Test
    fun `account deletion screen warns on pending orders and requires explicit multi-step confirmation`() {
        var submittedReason: DeletionReason? = null
        var submittedCount = 0

        val pendingOrders = listOf(
            Order(
                id = "o1",
                orderNumber = "NZ-1055",
                userId = "u1",
                orderStatus = OrderStatus.SHIPPED.name
            )
        )

        composeRule.setContent {
            NahidZoneTheme {
                AccountDeletionScreen(
                    currentUser = null,
                    ordersState = UiState.Success(pendingOrders),
                    deletionRequestsState = UiState.Success(emptyList()),
                    language = AppLanguage.EN,
                    isSubmitting = false,
                    isSignedIn = true,
                    onBack = {},
                    onAuthSuccess = {},
                    onSubmitDeletion = { reason, _, _, onDone ->
                        submittedReason = reason
                        submittedCount++
                        onDone(
                            AccountDeletionRequest(
                                id = "del_1",
                                userId = "u1",
                                reasonCode = reason.name,
                                hasPendingOrders = true,
                                status = DeletionRequestStatus.SCHEDULED_AFTER_ORDERS.name
                            )
                        )
                    },
                    onCancelDeletionRequest = {},
                    onAccountDeletedSignOut = {}
                )
            }
        }

        composeRule.waitForIdle()
        val listNode = composeRule.onAllNodes(hasScrollAction()).onFirst()

        // Pending order warning is visible
        composeRule.onNodeWithTag("deletion_pending_orders_banner").assertIsDisplayed()

        // Scroll to the form card in LazyColumn first, then scroll internally to nodes
        listNode.performScrollToNode(hasTestTag("deletion_reason_PRIVACY_CONCERNS"))
        composeRule.onNodeWithTag("deletion_submit_button").performScrollTo().performClick()
        assertEquals(0, submittedCount)
        assertFalse(composeRule.onAllNodesWithTag("deletion_dialog_confirm_button").fetchSemanticsNodes().isNotEmpty())

        // Select reason, check box, type DELETE, click submit -> opens confirmation dialog
        composeRule.onNodeWithTag("deletion_reason_PRIVACY_CONCERNS").performScrollTo().performClick()
        composeRule.onNodeWithTag("deletion_confirm_checkbox").performScrollTo().performClick()
        composeRule.onNodeWithTag("deletion_confirm_keyword_input").performScrollTo().performTextReplacement("DELETE")
        composeRule.onNodeWithTag("deletion_submit_button").performScrollTo().performClick()

        // Dialog is displayed, still has NOT submitted until dialog confirmation button clicked
        assertEquals(0, submittedCount)
        composeRule.onNodeWithTag("deletion_dialog_confirm_button").assertIsDisplayed().performClick()

        assertEquals(1, submittedCount)
        assertEquals(DeletionReason.PRIVACY_CONCERNS, submittedReason)
    }
}
