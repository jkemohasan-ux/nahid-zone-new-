package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.domain.model.UserNotification
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GoogleSignInPromptCard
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
        if (orders.isEmpty()) {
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

@Composable
fun NotificationsScreen(
    currentUser: FirebaseUser?,
    announcements: List<Announcement>,
    notifications: List<UserNotification>,
    language: AppLanguage,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onAuthSuccess: (FirebaseUser) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN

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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("notifications_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (isBn) "ফিরে যান" else "Back")
                    }
                    Text(
                        text = if (isBn) "নোটিফিকেশন ও অফার" else "Notifications",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (announcements.isNotEmpty()) {
                item {
                    Text(
                        text = if (isBn) "স্টোর ঘোষণা" else "Store Announcements",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(announcements, key = { "ann_${it.id}" }) { ann ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Filled.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(if (isBn) ann.titleBn else (ann.titleEn ?: ann.titleBn), fontWeight = FontWeight.Bold)
                                Text(if (isBn) ann.bodyBn else (ann.bodyEn ?: ann.bodyBn), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isBn) "আপনার অর্ডার আপডেট" else "Your Updates",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            if (currentUser == null) {
                item {
                    GoogleSignInPromptCard(
                        titleBn = if (isBn) "ব্যক্তিগত আপডেট দেখতে সাইন ইন করুন" else "Sign in for order updates",
                        subtitleBn = if (isBn) "অর্ডার ও পেমেন্ট নোটিফিকেশন পেতে Google দিয়ে সাইন ইন করুন।" else "Sign in with Google to receive order alerts.",
                        onAuthSuccess = onAuthSuccess
                    )
                }
            } else if (notifications.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Filled.NotificationsNone,
                        title = if (isBn) "কোনো ব্যক্তিগত নোটিফিকেশন নেই" else "No personal notifications",
                        subtitle = if (isBn) "অর্ডার করলে এখানে সব আপডেট পাবেন।" else "Order and payment updates will show here."
                    )
                }
            } else {
                items(notifications, key = { it.id }) { notif ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { if (!notif.read) onMarkRead(notif.id) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (notif.read) MaterialTheme.colorScheme.surface
                            else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isBn) notif.titleBn else (notif.titleEn ?: notif.titleBn),
                                    fontWeight = if (notif.read) FontWeight.Medium else FontWeight.Bold
                                )
                                if (!notif.read) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                }
                            }
                            Text(
                                text = if (isBn) notif.bodyBn else (notif.bodyEn ?: notif.bodyBn),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
