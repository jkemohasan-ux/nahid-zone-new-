package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.domain.model.Announcement
import com.example.domain.model.AppLanguage
import com.example.domain.model.Order
import com.example.domain.model.OrderStatus
import com.example.domain.model.PaymentMethod
import com.example.domain.model.PaymentStatus
import com.example.domain.model.SupportCategory
import com.example.domain.model.SupportTicket
import com.example.domain.model.SupportTicketStatus
import com.example.domain.model.UiState
import com.example.domain.model.UserNotification
import com.example.domain.model.UserProfile
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GoogleSignInPromptCard
import com.example.ui.components.LightBlueGradientHeader
import com.example.ui.components.SettingsPalette
import com.example.ui.components.SettingsSectionCard
import com.example.ui.components.formatBdt
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.google.firebase.auth.FirebaseUser
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun OrdersScreen(
    orders: List<Order>,
    language: AppLanguage,
    ordersState: UiState<List<Order>> = UiState.Success(orders),
    onRetry: () -> Unit = {},
    onBack: () -> Unit,
    onOrderClick: (Order) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN
    val fmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("orders_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (isBn) "ফিরে যান" else "Back")
                    }
                    Text(
                        text = if (isBn) "আমার অর্ডারসমূহ (${orders.size})" else "My Orders (${orders.size})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        when (ordersState) {
            is UiState.Loading -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            is UiState.Error -> EmptyStateView(
                icon = Icons.Filled.ReceiptLong,
                title = if (isBn) "অর্ডার লোড করা যায়নি" else "Failed to load orders",
                subtitle = ordersState.message,
                actionLabel = if (isBn) "আবার চেষ্টা করুন" else "Retry",
                onAction = onRetry,
                modifier = Modifier.padding(innerPadding)
            )
            is UiState.Success -> if (orders.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Filled.ReceiptLong,
                    title = if (isBn) "এখনও কোনো অর্ডার নেই" else "No orders yet",
                    subtitle = if (isBn) "অর্ডার করলে এখানে আপনার অর্ডার হিস্ট্রি ও লাইভ ট্র্যাকিং দেখতে পাবেন।" else "Your order history and live tracking will appear here.",
                    modifier = Modifier.padding(innerPadding)
                )
            } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(orders, key = { it.id }) { order ->
                    val status = OrderStatus.fromRaw(order.orderStatus)
                    val payStatus = PaymentStatus.fromRaw(order.paymentStatus)
                    val statusColor = when (status) {
                        OrderStatus.DELIVERED -> SuccessGreen
                        OrderStatus.CANCELLED -> ErrorRed
                        OrderStatus.PENDING -> WarningAmber
                        else -> MaterialTheme.colorScheme.primary
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOrderClick(order) }
                            .testTag("order_card_${order.id}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(order.orderNumber, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Surface(
                                    color = statusColor.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (isBn) status.bn else status.en,
                                        color = statusColor,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = order.items.joinToString(", ") { "${if (isBn) it.titleBn else it.titleEn} x${it.quantity}" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${PaymentMethod.fromRaw(order.paymentMethod).bn} • ${payStatus.bn}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatBdt(order.totalAmount),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            order.createdAt?.let {
                                Text(
                                    text = fmt.format(it.toDate()),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
fun OrderDetailScreen(
    order: Order,
    language: AppLanguage,
    onBack: () -> Unit,
    onCancelOrder: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN
    val currentStatus = OrderStatus.fromRaw(order.orderStatus)
    val payMethod = PaymentMethod.fromRaw(order.paymentMethod)
    val payStatus = PaymentStatus.fromRaw(order.paymentStatus)
    val trackingSteps = listOf(
        OrderStatus.PENDING,
        OrderStatus.CONFIRMED,
        OrderStatus.PACKED,
        OrderStatus.SHIPPED,
        OrderStatus.DELIVERED
    )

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
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (isBn) "ফিরে যান" else "Back")
                    }
                    Text(
                        text = order.orderNumber,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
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
            // Order Tracking Timeline Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBn) "অর্ডার ট্র্যাকিং" else "Order Tracking",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (currentStatus == OrderStatus.CANCELLED) {
                        Surface(
                            color = ErrorRed.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (isBn) "এই অর্ডারটি বাতিল করা হয়েছে" else "This order was cancelled",
                                color = ErrorRed,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        trackingSteps.forEach { step ->
                            val reached = currentStatus.stepIndex >= step.stepIndex
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (reached) SuccessGreen else MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (reached) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text(
                                    text = if (isBn) step.bn else step.en,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (reached) FontWeight.Bold else FontWeight.Normal,
                                    color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Address & Payment Details
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (isBn) "ডেলিভারি ঠিকানা" else "Delivery Address", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("${order.address.recipientName} • ${order.address.phone}", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "${order.address.streetOrVillage}, ${order.address.wardBn}, ${order.address.areaBn}, ${order.address.upazilaBn}, ${order.address.districtBn}, ${order.address.divisionBn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(if (isBn) "পেমেন্ট তথ্য" else "Payment Details", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("${if (isBn) payMethod.bn else payMethod.en} • ${if (isBn) payStatus.bn else payStatus.en}")
                    if (!order.mfsTrxId.isNullOrBlank()) {
                        Text("প্রেরক: ${order.mfsSenderNumber ?: "-"} • TrxID: ${order.mfsTrxId}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (!order.adminNote.isNullOrBlank()) {
                        Text("স্টোর নোট: ${order.adminNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Items & Total
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (isBn) "পণ্যের তালিকা" else "Items", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    order.items.forEach { item ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${if (isBn) item.titleBn else item.titleEn} x${item.quantity}", modifier = Modifier.weight(1f))
                            Text(formatBdt(item.price * item.quantity), fontWeight = FontWeight.SemiBold)
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isBn) "সর্বমোট" else "Total", fontWeight = FontWeight.Bold)
                        Text(formatBdt(order.totalAmount), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (currentStatus == OrderStatus.PENDING) {
                OutlinedButton(
                    onClick = { onCancelOrder(order.id) },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(if (isBn) "অর্ডার বাতিল করুন" else "Cancel Order", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

enum class NotificationCategoryFilter(val bn: String, val en: String) {
    ALL("সব", "All"),
    ORDERS("অর্ডার", "Orders"),
    CHAT("চ্যাট ও সাপোর্ট", "Chat"),
    PROMO("অফার", "Offers")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotificationsScreen(
    currentUser: FirebaseUser?,
    announcements: List<Announcement>,
    notifications: List<UserNotification>,
    language: AppLanguage,
    notificationsState: UiState<List<UserNotification>> = UiState.Success(notifications),
    userProfile: UserProfile? = null,
    isSignedIn: Boolean = currentUser != null,
    accountUid: String = currentUser?.uid.orEmpty(),
    onRetry: () -> Unit = {},
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onOpenNotificationSettings: () -> Unit = {},
    onOpenMessages: () -> Unit = {},
    onAuthSuccess: (FirebaseUser) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN
    var selectedCategory by remember { mutableStateOf(NotificationCategoryFilter.ALL) }
    val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    val scopedNotifications = remember(notifications, accountUid, selectedCategory) {
        val own = if (accountUid.isBlank()) emptyList() else notifications.filter { it.userId == accountUid || it.userId.isBlank() }
        when (selectedCategory) {
            NotificationCategoryFilter.ALL -> own
            NotificationCategoryFilter.ORDERS -> own.filter { it.type in listOf("ORDER", "PAYMENT") }
            NotificationCategoryFilter.CHAT -> own.filter { it.type in listOf("CHAT", "SUPPORT") }
            NotificationCategoryFilter.PROMO -> own.filter { it.type == "PROMO" }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = SettingsPalette.CanvasSoft,
        topBar = {
            LightBlueGradientHeader(
                title = if (isBn) "নোটিফিকেশন ও অফার" else "Notifications",
                subtitle = if (isBn) "অর্ডার, চ্যাট ও স্টোর আপডেট" else "Orders, Chat & Store Alerts",
                onBack = onBack,
                backTestTag = "notifications_back_button",
                trailingContent = {
                    IconButton(
                        onClick = onOpenNotificationSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("notifications_settings_shortcut_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = if (isBn) "নোটিফিকেশন সেটিংস" else "Notification Settings",
                            tint = SettingsPalette.InkPrimary
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (userProfile != null && !userProfile.notificationsEnabled) {
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
                            border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.NotificationsOff, contentDescription = null, tint = WarningAmber)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isBn) "নোটিফিকেশন সাময়িকভাবে বন্ধ আছে" else "Notifications are turned OFF",
                                        fontWeight = FontWeight.Bold,
                                        color = SettingsPalette.InkPrimary
                                    )
                                    Text(
                                        text = if (isBn) "অর্ডার ও চ্যাট আপডেট পেতে সেটিংস থেকে চালু করুন।" else "Turn ON alerts in Notification Settings.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SettingsPalette.InkSecondary
                                    )
                                }
                                TextButton(onClick = onOpenNotificationSettings) {
                                    Text(if (isBn) "সেটিংস" else "Settings")
                                }
                            }
                        }
                    }
                }

                if (announcements.isNotEmpty() && selectedCategory in listOf(NotificationCategoryFilter.ALL, NotificationCategoryFilter.PROMO)) {
                    item {
                        Text(
                            text = if (isBn) "স্টোর ঘোষণা" else "Store Announcements",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SettingsPalette.InkPrimary
                        )
                    }
                    items(announcements, key = { "ann_${it.id}" }) { ann ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = SettingsPalette.CanvasWhite),
                            border = BorderStroke(1.dp, SettingsPalette.CardBorder)
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Filled.Campaign, contentDescription = null, tint = SettingsPalette.AccentBlue)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (isBn) ann.titleBn else (ann.titleEn ?: ann.titleBn),
                                        fontWeight = FontWeight.Bold,
                                        color = SettingsPalette.InkPrimary
                                    )
                                    Text(
                                        text = if (isBn) ann.bodyBn else (ann.bodyEn ?: ann.bodyBn),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SettingsPalette.InkSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBn) "আপনার নোটিফিকেশন ইতিহাস" else "Your Notification History",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SettingsPalette.InkPrimary
                        )
                        if (isSignedIn) {
                            TextButton(
                                onClick = onOpenMessages,
                                modifier = Modifier.testTag("notifications_open_messages_button")
                            ) {
                                Icon(Icons.Filled.Forum, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isBn) "বার্তা দেখুন" else "Messages")
                            }
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        NotificationCategoryFilter.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(if (isBn) cat.bn else cat.en) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SettingsPalette.AccentBlueSoft,
                                    selectedLabelColor = SettingsPalette.InkPrimary
                                ),
                                modifier = Modifier.testTag("notif_filter_${cat.name}")
                            )
                        }
                    }
                }

                if (!isSignedIn) {
                    item {
                        GoogleSignInPromptCard(
                            titleBn = if (isBn) "ব্যক্তিগত আপডেট দেখতে সাইন ইন করুন" else "Sign in for your notifications",
                            subtitleBn = if (isBn) "অর্ডার ও চ্যাট নোটিফিকেশন পেতে Google দিয়ে সাইন ইন করুন।" else "Sign in with Google to view order & chat alerts.",
                            onAuthSuccess = onAuthSuccess
                        )
                    }
                } else if (notificationsState is UiState.Loading) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                } else if (notificationsState is UiState.Error) {
                    item {
                        EmptyStateView(
                            icon = Icons.Filled.NotificationsNone,
                            title = if (isBn) "নোটিফিকেশন লোড করা যায়নি" else "Failed to load notifications",
                            subtitle = notificationsState.message,
                            actionLabel = if (isBn) "আবার চেষ্টা করুন" else "Retry",
                            onAction = onRetry
                        )
                    }
                } else if (scopedNotifications.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Filled.NotificationsNone,
                            title = if (isBn) "এই বিভাগে কোনো নোটিফিকেশন নেই" else "No notifications in this category",
                            subtitle = if (isBn) "অর্ডার আপডেট বা কাস্টমার সাপোর্ট বার্তা এলে এখানে দেখা যাবে।" else "Order updates and support messages will appear here."
                        )
                    }
                } else {
                    items(scopedNotifications, key = { it.id }) { notif ->
                        val isChat = notif.type in listOf("CHAT", "SUPPORT")
                        val badgeLabel = when {
                            isChat -> if (isBn) "চ্যাট/সাপোর্ট" else "Chat"
                            notif.type in listOf("ORDER", "PAYMENT") -> if (isBn) "অর্ডার" else "Order"
                            else -> if (isBn) "অফার" else "Promo"
                        }
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { if (!notif.read) onMarkRead(notif.id) }
                                .testTag("notification_card_${notif.id}"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SettingsPalette.CardBorder),
                            colors = CardDefaults.cardColors(
                                containerColor = if (notif.read) SettingsPalette.CanvasWhite else SettingsPalette.AccentBlueSoft.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isChat) Color(0xFFDCFCE7) else SettingsPalette.AccentBlueSoft
                                    ) {
                                        Text(
                                            text = badgeLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isChat) Color(0xFF166534) else SettingsPalette.AccentBlue,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        notif.createdAt?.let {
                                            Text(
                                                text = fmt.format(it.toDate()),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SettingsPalette.InkSecondary
                                            )
                                        }
                                        if (!notif.read) {
                                            Box(
                                                modifier = Modifier
                                                    .size(9.dp)
                                                    .clip(CircleShape)
                                                    .background(SettingsPalette.AccentBlue)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (isBn) notif.titleBn else (notif.titleEn ?: notif.titleBn),
                                    fontWeight = if (notif.read) FontWeight.Medium else FontWeight.Bold,
                                    color = SettingsPalette.InkPrimary
                                )
                                Text(
                                    text = if (isBn) notif.bodyBn else (notif.bodyEn ?: notif.bodyBn),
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

@Composable
fun NotificationSettingsScreen(
    currentUser: FirebaseUser?,
    userProfile: UserProfile?,
    language: AppLanguage,
    isSignedIn: Boolean = currentUser != null,
    onBack: () -> Unit,
    onAuthSuccess: (FirebaseUser) -> Unit,
    onSaveSettings: (master: Boolean, orders: Boolean, chat: Boolean, promo: Boolean) -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN
    var masterEnabled by remember(userProfile?.notificationsEnabled) {
        mutableStateOf(userProfile?.notificationsEnabled ?: true)
    }
    var ordersEnabled by remember(userProfile?.orderNotificationsEnabled) {
        mutableStateOf(userProfile?.orderNotificationsEnabled ?: true)
    }
    var chatEnabled by remember(userProfile?.chatNotificationsEnabled) {
        mutableStateOf(userProfile?.chatNotificationsEnabled ?: true)
    }
    var promoEnabled by remember(userProfile?.promoNotificationsEnabled) {
        mutableStateOf(userProfile?.promoNotificationsEnabled ?: true)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SettingsPalette.CanvasWhite)
            .navigationBarsPadding()
    ) {
        LightBlueGradientHeader(
            title = if (isBn) "নোটিফিকেশন সেটিংস" else "Notification Settings",
            subtitle = if (isBn) "চ্যাট ও অর্ডার নোটিফিকেশন নিয়ন্ত্রণ করুন" else "Control Orders & Chat notification alerts",
            onBack = onBack,
            backTestTag = "notification_settings_back_button"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SettingsPalette.CanvasSoft),
            contentAlignment = Alignment.TopCenter
        ) {
            if (!isSignedIn) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GoogleSignInPromptCard(
                        titleBn = if (isBn) "নোটিফিকেশন সেটিংস পরিবর্তন করতে সাইন ইন করুন" else "Sign in for Notification Settings",
                        subtitleBn = if (isBn) "আপনার ব্যক্তিগত নোটিফিকেশন পছন্দ সংরক্ষণ করতে লগইন করুন।" else "Sign in with Google to save your notification preferences.",
                        onAuthSuccess = onAuthSuccess
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        SettingsSectionCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isBn) "সব নোটিফিকেশন (ON/OFF)" else "All Notifications (ON/OFF)",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = SettingsPalette.InkPrimary
                                        )
                                        Text(
                                            text = if (isBn) "সব ধরনের ইন-অ্যাপ নোটিফিকেশন চালু বা বন্ধ রাখুন" else "Master toggle for all notifications",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SettingsPalette.InkSecondary
                                        )
                                    }
                                    Switch(
                                        checked = masterEnabled,
                                        onCheckedChange = { next ->
                                            masterEnabled = next
                                            onSaveSettings(next, ordersEnabled, chatEnabled, promoEnabled)
                                        },
                                        modifier = Modifier.testTag("notif_master_switch")
                                    )
                                }

                                HorizontalDivider(color = SettingsPalette.Divider)

                                NotificationToggleRow(
                                    title = if (isBn) "অর্ডার আপডেট (Orders)" else "Orders Notifications",
                                    subtitle = if (isBn) "অর্ডার কনফার্ম, শিপমেন্ট ও ডেলিভারি আপডেট" else "Order confirmations, shipping & payment status",
                                    checked = ordersEnabled,
                                    enabled = masterEnabled,
                                    testTag = "notif_orders_switch",
                                    onCheckedChange = { next ->
                                        ordersEnabled = next
                                        onSaveSettings(masterEnabled, next, chatEnabled, promoEnabled)
                                    }
                                )

                                HorizontalDivider(color = SettingsPalette.Divider)

                                NotificationToggleRow(
                                    title = if (isBn) "চ্যাট ও কাস্টমার সাপোর্ট (Chat)" else "Chat & Support Messages",
                                    subtitle = if (isBn) "স্টোর মালিকের উত্তর ও সাপোর্ট বার্তা" else "Owner replies and customer service messages",
                                    checked = chatEnabled,
                                    enabled = masterEnabled,
                                    testTag = "notif_chat_switch",
                                    onCheckedChange = { next ->
                                        chatEnabled = next
                                        onSaveSettings(masterEnabled, ordersEnabled, next, promoEnabled)
                                    }
                                )

                                HorizontalDivider(color = SettingsPalette.Divider)

                                NotificationToggleRow(
                                    title = if (isBn) "অফার ও ঘোষণা (Offers)" else "Offers & Store Announcements",
                                    subtitle = if (isBn) "নতুন কুপন ও ফ্ল্যাশ ডিল সংবাদ" else "Coupons, flash deals, and store announcements",
                                    checked = promoEnabled,
                                    enabled = masterEnabled,
                                    testTag = "notif_promo_switch",
                                    onCheckedChange = { next ->
                                        promoEnabled = next
                                        onSaveSettings(masterEnabled, ordersEnabled, chatEnabled, next)
                                    }
                                )
                            }
                        }
                    }

                    item {
                        OutlinedButton(
                            onClick = onOpenNotifications,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SettingsPalette.CardBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SettingsPalette.CanvasWhite,
                                contentColor = SettingsPalette.AccentBlue
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("notif_settings_open_history_button")
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isBn) "নোটিফিকেশন ইতিহাস দেখুন" else "View Notification History", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) SettingsPalette.InkPrimary else SettingsPalette.InkSecondary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = SettingsPalette.InkSecondary
            )
        }
        Switch(
            checked = checked && enabled,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
fun MessagesScreen(
    currentUser: FirebaseUser?,
    notifications: List<UserNotification>,
    ticketsState: UiState<List<SupportTicket>>,
    language: AppLanguage,
    isSignedIn: Boolean = currentUser != null,
    accountUid: String = currentUser?.uid.orEmpty(),
    onBack: () -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onOpenCustomerService: () -> Unit,
    onRetryTickets: () -> Unit,
    onAuthSuccess: (FirebaseUser) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN
    val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    val chatNotifications = remember(notifications, accountUid) {
        if (accountUid.isBlank()) emptyList()
        else notifications.filter { (it.userId == accountUid || it.userId.isBlank()) && it.type in listOf("CHAT", "SUPPORT") }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = SettingsPalette.CanvasSoft,
        topBar = {
            LightBlueGradientHeader(
                title = if (isBn) "বার্তা ও ইনবক্স" else "Messages",
                subtitle = if (isBn) "অর্ডার সাপোর্ট ও চ্যাট উত্তর" else "Customer Service & Store Replies",
                onBack = onBack,
                backTestTag = "messages_back_button",
                trailingContent = {
                    if (isSignedIn) {
                        TextButton(
                            onClick = onOpenCustomerService,
                            modifier = Modifier.testTag("messages_new_ticket_button")
                        ) {
                            Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = SettingsPalette.AccentBlue, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isBn) "নতুন বার্তা" else "New", color = SettingsPalette.InkPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (!isSignedIn) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GoogleSignInPromptCard(
                        titleBn = if (isBn) "বার্তা দেখতে সাইন ইন করুন" else "Sign in to view Messages",
                        subtitleBn = if (isBn) "আপনার ব্যক্তিগত সাপোর্ট বার্তা দেখতে Google দিয়ে সাইন ইন করুন।" else "Sign in with Google to view support conversations.",
                        onAuthSuccess = onAuthSuccess
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Button(
                            onClick = onOpenCustomerService,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SettingsPalette.AccentBlue,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("messages_contact_support_button")
                        ) {
                            Icon(Icons.Filled.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBn) "কাস্টমার সার্ভিসে বার্তা পাঠান" else "Send Message to Store Support",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (chatNotifications.isNotEmpty()) {
                        item {
                            Text(
                                text = if (isBn) "সাম্প্রতিক সাপোর্ট বার্তা" else "Recent Support Alerts",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = SettingsPalette.InkPrimary
                            )
                        }
                        items(chatNotifications, key = { "msg_notif_${it.id}" }) { notif ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { if (!notif.read) onMarkNotificationRead(notif.id) },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, SettingsPalette.CardBorder),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (notif.read) SettingsPalette.CanvasWhite else SettingsPalette.AccentBlueSoft.copy(alpha = 0.55f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isBn) notif.titleBn else (notif.titleEn ?: notif.titleBn),
                                            fontWeight = FontWeight.Bold,
                                            color = SettingsPalette.InkPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        notif.createdAt?.let {
                                            Text(
                                                text = fmt.format(it.toDate()),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SettingsPalette.InkSecondary
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (isBn) notif.bodyBn else (notif.bodyEn ?: notif.bodyBn),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SettingsPalette.InkSecondary
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = if (isBn) "আপনার সাপোর্ট টিকিট ও উত্তর" else "Your Support Tickets & Replies",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SettingsPalette.InkPrimary
                        )
                    }

                    when (ticketsState) {
                        is UiState.Loading -> item {
                            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                        is UiState.Error -> item {
                            EmptyStateView(
                                icon = Icons.Filled.Forum,
                                title = if (isBn) "বার্তা লোড করা যায়নি" else "Failed to load messages",
                                subtitle = ticketsState.message,
                                actionLabel = if (isBn) "আবার চেষ্টা করুন" else "Retry",
                                onAction = onRetryTickets
                            )
                        }
                        is UiState.Success -> {
                            if (ticketsState.data.isEmpty() && chatNotifications.isEmpty()) {
                                item {
                                    EmptyStateView(
                                        icon = Icons.Filled.Forum,
                                        title = if (isBn) "এখনও কোনো বার্তা নেই" else "No messages yet",
                                        subtitle = if (isBn) "যেকোনো প্রশ্ন বা অর্ডার সহায়তায় উপরে 'কাস্টমার সার্ভিসে বার্তা পাঠান' চাপুন।" else "Tap Send Message above if you need help from our store team."
                                    )
                                }
                            } else {
                                items(ticketsState.data, key = { it.id }) { ticket ->
                                    val status = SupportTicketStatus.fromRaw(ticket.status)
                                    val cat = SupportCategory.fromRaw(ticket.category)
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, SettingsPalette.CardBorder),
                                        colors = CardDefaults.cardColors(containerColor = SettingsPalette.CanvasWhite)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = if (isBn) cat.bn else cat.en,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SettingsPalette.AccentBlue
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = when (status) {
                                                        SupportTicketStatus.RESOLVED -> SuccessGreen.copy(alpha = 0.14f)
                                                        SupportTicketStatus.IN_PROGRESS -> SettingsPalette.AccentBlueSoft
                                                        SupportTicketStatus.OPEN -> WarningAmber.copy(alpha = 0.16f)
                                                    }
                                                ) {
                                                    Text(
                                                        text = if (isBn) status.bn else status.en,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = when (status) {
                                                            SupportTicketStatus.RESOLVED -> SuccessGreen
                                                            SupportTicketStatus.IN_PROGRESS -> SettingsPalette.AccentBlue
                                                            SupportTicketStatus.OPEN -> WarningAmber
                                                        },
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = ticket.subject,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = SettingsPalette.InkPrimary
                                            )
                                            Text(
                                                text = ticket.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SettingsPalette.InkSecondary
                                            )
                                            if (!ticket.adminReply.isNullOrBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = SettingsPalette.AccentBlueSoft.copy(alpha = 0.6f)
                                                ) {
                                                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                                        Text(
                                                            text = if (isBn) "NAHID Zone উত্তর:" else "NAHID Zone Reply:",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = SettingsPalette.AccentBlue
                                                        )
                                                        Text(
                                                            text = ticket.adminReply,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = SettingsPalette.InkPrimary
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
            }
        }
    }
}
