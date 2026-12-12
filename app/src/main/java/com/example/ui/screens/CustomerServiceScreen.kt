package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.StoreSettings
import com.example.domain.model.SupportCategory
import com.example.domain.model.SupportTicket
import com.example.domain.model.SupportTicketStatus
import com.example.domain.model.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.OnlineErrorBanner
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomerServiceScreen(
    storeSettings: StoreSettings,
    language: AppLanguage,
    isSignedIn: Boolean,
    defaultPhone: String,
    ticketsState: UiState<List<SupportTicket>>,
    isSubmittingTicket: Boolean,
    onBack: () -> Unit,
    onRetryTickets: () -> Unit,
    onRequireSignIn: () -> Unit,
    onSubmitTicket: (
        category: SupportCategory,
        orderNumber: String?,
        subject: String,
        message: String,
        phone: String,
        onSuccess: () -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN
    val context = LocalContext.current

    var selectedCategory by remember { mutableStateOf(SupportCategory.ORDER_SUPPORT) }
    var orderNumberInput by remember { mutableStateOf("") }
    var phoneInput by remember(defaultPhone) { mutableStateOf(defaultPhone) }
    var subjectInput by remember { mutableStateOf("") }
    var messageInput by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    fun launchExternalUri(uriString: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriString)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            formError = if (isBn) {
                "লিঙ্কটি খোলার জন্য উপযুক্ত অ্যাপ পাওয়া যায়নি।"
            } else {
                "No compatible app found to open this contact link."
            }
        }
    }

    val hasAnyEnabledChannel = storeSettings.whatsappEnabled ||
        storeSettings.supportPhoneEnabled ||
        storeSettings.facebookEnabled ||
        storeSettings.instagramEnabled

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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("support_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (isBn) "ফিরে যান" else "Back")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBn) "কাস্টমার সার্ভিস ও যোগাযোগ" else "Customer Service & Contact",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "শুধুমাত্র আমাদের নিজস্ব স্টোর • ${storeSettings.storeNameEn}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Support Hours & Instructions Banner Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBn) "সরাসরি স্টোর সহায়তা কেন্দ্র" else "Direct Store Support Center",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Verified, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "শুধুমাত্র আমাদের নিজস্ব স্টোর (${storeSettings.storeNameBn})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = SuccessGreen
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AccessTime, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBn) {
                                    "সাপোর্ট সময়: ${storeSettings.supportHoursBn.ifBlank { "মালিক কর্তৃক নির্ধারিত" }}"
                                } else {
                                    "Hours: ${storeSettings.supportHoursEn.ifBlank { storeSettings.supportHoursBn }}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = if (isBn) storeSettings.supportInstructionsBn else storeSettings.supportInstructionsEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Support Topics (4 Categories)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isBn) "সহায়তার বিষয় নির্বাচন করুন" else "Choose Support Topic",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SupportCategory.entries.forEach { category ->
                                FilterChip(
                                    selected = selectedCategory == category,
                                    onClick = {
                                        selectedCategory = category
                                        if (subjectInput.isBlank()) {
                                            subjectInput = if (isBn) category.bn else category.en
                                        }
                                    },
                                    label = { Text(if (isBn) category.bn else category.en) },
                                    modifier = Modifier.testTag("support_category_${category.name}")
                                )
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (isBn) selectedCategory.guideBn else selectedCategory.guideEn,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            // Direct Contact Methods (Owner-configurable ON/OFF toggles)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isBn) "সরাসরি যোগাযোগের মাধ্যম" else "Direct Contact Channels",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (!hasAnyEnabledChannel) {
                            Text(
                                text = if (isBn) {
                                    "স্টোর মালিক বর্তমানে সরাসরি চ্যানেলগুলো বন্ধ রেখেছেন। নিচের ফর্মে বার্তা পাঠান।"
                                } else {
                                    "Direct channels are currently disabled by the store owner. Send a message below."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            if (storeSettings.whatsappEnabled) {
                                ContactChannelRow(
                                    icon = Icons.Filled.Chat,
                                    title = "WhatsApp",
                                    subtitle = storeSettings.whatsappNumber.ifBlank {
                                        if (isBn) "মালিক কর্তৃক নির্ধারিত হয়নি" else "Not configured yet"
                                    },
                                    enabled = storeSettings.whatsappNumber.isNotBlank(),
                                    accent = SuccessGreen,
                                    isBn = isBn,
                                    testTag = "contact_channel_whatsapp",
                                    onClick = {
                                        val uri = buildWhatsAppUri(storeSettings.whatsappNumber)
                                        if (uri != null) launchExternalUri(uri)
                                    }
                                )
                            }
                            if (storeSettings.supportPhoneEnabled) {
                                ContactChannelRow(
                                    icon = Icons.Filled.Call,
                                    title = if (isBn) "ফোন কল" else "Phone Call",
                                    subtitle = storeSettings.supportPhone.ifBlank {
                                        if (isBn) "মালিক কর্তৃক নির্ধারিত হয়নি" else "Not configured yet"
                                    },
                                    enabled = storeSettings.supportPhone.isNotBlank(),
                                    accent = MaterialTheme.colorScheme.primary,
                                    isBn = isBn,
                                    testTag = "contact_channel_phone",
                                    onClick = {
                                        val clean = storeSettings.supportPhone.filter { it.isDigit() || it == '+' }
                                        if (clean.isNotBlank()) launchExternalUri("tel:$clean")
                                    }
                                )
                            }
                            if (storeSettings.facebookEnabled) {
                                ContactChannelRow(
                                    icon = Icons.Filled.Public,
                                    title = "Facebook Page",
                                    subtitle = storeSettings.facebookUrl.ifBlank {
                                        if (isBn) "মালিক কর্তৃক নির্ধারিত হয়নি" else "Not configured yet"
                                    },
                                    enabled = storeSettings.facebookUrl.isNotBlank(),
                                    accent = Color(0xFF1877F2),
                                    isBn = isBn,
                                    testTag = "contact_channel_facebook",
                                    onClick = {
                                        val url = normalizeWebUrl(storeSettings.facebookUrl)
                                        if (url != null) launchExternalUri(url)
                                    }
                                )
                            }
                            if (storeSettings.instagramEnabled) {
                                ContactChannelRow(
                                    icon = Icons.Filled.Share,
                                    title = "Instagram",
                                    subtitle = storeSettings.instagramUrl.ifBlank {
                                        if (isBn) "মালিক কর্তৃক নির্ধারিত হয়নি" else "Not configured yet"
                                    },
                                    enabled = storeSettings.instagramUrl.isNotBlank(),
                                    accent = Color(0xFFE1306C),
                                    isBn = isBn,
                                    testTag = "contact_channel_instagram",
                                    onClick = {
                                        val url = normalizeInstagramUrl(storeSettings.instagramUrl)
                                        if (url != null) launchExternalUri(url)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // In-app Support / Complaint Form
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isBn) "সাপোর্ট বার্তা / অভিযোগ পাঠান" else "Send Support Message / Complaint",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (!formError.isNullOrBlank()) {
                            Text(formError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        if (!isSignedIn) {
                            Text(
                                text = if (isBn) {
                                    "অনলাইন সাপোর্ট টিকিট পাঠাতে এবং উত্তর দেখতে Google দিয়ে সাইন ইন করুন।"
                                } else {
                                    "Sign in with Google to submit a support ticket and view owner replies."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onRequireSignIn,
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text(if (isBn) "Google দিয়ে সাইন ইন করুন" else "Sign in with Google")
                            }
                        } else {
                            if (selectedCategory == SupportCategory.ORDER_SUPPORT || selectedCategory == SupportCategory.DELIVERY_PROBLEM) {
                                OutlinedTextField(
                                    value = orderNumberInput,
                                    onValueChange = { orderNumberInput = it.uppercase() },
                                    label = { Text(if (isBn) "অর্ডার নম্বর (যেমন NZ-2026...)" else "Order Number (Optional)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("support_order_number_input")
                                )
                            }
                            OutlinedTextField(
                                value = phoneInput,
                                onValueChange = { phoneInput = it },
                                label = { Text(if (isBn) "যোগাযোগের মোবাইল নম্বর" else "Contact Phone") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("support_phone_input")
                            )
                            OutlinedTextField(
                                value = subjectInput,
                                onValueChange = { subjectInput = it },
                                label = { Text(if (isBn) "বিষয় *" else "Subject *") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("support_subject_input")
                            )
                            OutlinedTextField(
                                value = messageInput,
                                onValueChange = { messageInput = it },
                                label = { Text(if (isBn) "বিস্তারিত বিবরণ *" else "Message *") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth().testTag("support_message_input")
                            )
                            Button(
                                onClick = {
                                    when {
                                        subjectInput.trim().length < 3 -> formError = if (isBn) "বিষয় কমপক্ষে ৩ অক্ষরের লিখুন" else "Subject must be at least 3 characters"
                                        messageInput.trim().length < 5 -> formError = if (isBn) "বিস্তারিত বার্তা লিখুন" else "Message must be at least 5 characters"
                                        else -> {
                                            formError = null
                                            onSubmitTicket(
                                                selectedCategory,
                                                orderNumberInput.takeIf { it.isNotBlank() },
                                                subjectInput.trim(),
                                                messageInput.trim(),
                                                phoneInput.trim()
                                            ) {
                                                orderNumberInput = ""
                                                subjectInput = ""
                                                messageInput = ""
                                            }
                                        }
                                    }
                                },
                                enabled = !isSubmittingTicket,
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("support_submit_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                if (isSubmittingTicket) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isBn) "টিকিট পাঠান" else "Submit Ticket", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Customer's Submitted Support Tickets History
            if (isSignedIn) {
                item {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                    Text(
                        text = if (isBn) "আমার পাঠানো সাপোর্ট টিকিট" else "My Support Tickets",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                when (ticketsState) {
                    is UiState.Loading -> {
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            OnlineErrorBanner(
                                message = ticketsState.message,
                                isBn = isBn,
                                onRetry = onRetryTickets
                            )
                        }
                    }
                    is UiState.Success -> {
                        if (ticketsState.data.isEmpty()) {
                            item {
                                EmptyStateView(
                                    icon = Icons.Filled.SupportAgent,
                                    title = if (isBn) "কোনো সাপোর্ট টিকিট নেই" else "No support tickets yet",
                                    subtitle = if (isBn) "উপরের ফর্মে প্রশ্ন বা অভিযোগ পাঠালে এখানে স্ট্যাটাস দেখতে পাবেন।" else "Submitted tickets and replies appear here."
                                )
                            }
                        } else {
                            items(ticketsState.data, key = { it.id }) { ticket ->
                                val status = SupportTicketStatus.fromRaw(ticket.status)
                                val category = SupportCategory.fromRaw(ticket.category)
                                val statusColor = when (status) {
                                    SupportTicketStatus.OPEN -> WarningAmber
                                    SupportTicketStatus.IN_PROGRESS -> MaterialTheme.colorScheme.primary
                                    SupportTicketStatus.RESOLVED -> SuccessGreen
                                }
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = if (isBn) category.bn else category.en,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                            Surface(
                                                color = statusColor.copy(alpha = 0.14f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = if (isBn) status.bn else status.en,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = statusColor,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Text(ticket.subject, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                        if (!ticket.orderNumber.isNullOrBlank()) {
                                            Text(
                                                text = if (isBn) "অর্ডার: ${ticket.orderNumber}" else "Order: ${ticket.orderNumber}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(ticket.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (!ticket.adminReply.isNullOrBlank()) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Text(
                                                    text = if (isBn) "স্টোর উত্তর: ${ticket.adminReply}" else "Store Reply: ${ticket.adminReply}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Medium,
                                                    modifier = Modifier.padding(10.dp)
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

@Composable
private fun ContactChannelRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    enabled: Boolean,
    accent: Color,
    isBn: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (enabled) accent.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant),
        color = if (enabled) accent.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, tint = if (enabled) accent else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.outline,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (enabled) {
                OutlinedButton(
                    onClick = onClick,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(if (isBn) "যোগাযোগ" else "Open", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

internal fun buildWhatsAppUri(rawPhone: String): String? {
    val digits = rawPhone.filter { it.isDigit() }
    if (digits.isBlank()) return null
    val normalized = if (digits.startsWith("01") && digits.length == 11) {
        "88$digits"
    } else {
        digits
    }
    return "https://wa.me/$normalized"
}

internal fun normalizeWebUrl(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isBlank()) return null
    return if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) {
        trimmed
    } else {
        "https://$trimmed"
    }
}

internal fun normalizeInstagramUrl(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isBlank()) return null
    return when {
        trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true) -> trimmed
        trimmed.startsWith("@") -> "https://instagram.com/${trimmed.removePrefix("@")}"
        trimmed.contains(".") -> "https://$trimmed"
        else -> "https://instagram.com/$trimmed"
    }
}
