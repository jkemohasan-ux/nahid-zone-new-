package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.AccountDeletionRequest
import com.example.domain.model.AppLanguage
import com.example.domain.model.DeletionReason
import com.example.domain.model.DeletionRequestStatus
import com.example.domain.model.Order
import com.example.domain.model.OrderStatus
import com.example.domain.model.UiState
import com.example.ui.components.GoogleSignInPromptCard
import com.example.ui.components.LightBlueGradientHeader
import com.example.ui.components.SettingsPalette
import com.example.ui.components.SettingsSectionCard
import com.google.firebase.auth.FirebaseUser

@Composable
fun AccountDeletionScreen(
    currentUser: FirebaseUser?,
    ordersState: UiState<List<Order>>,
    deletionRequestsState: UiState<List<AccountDeletionRequest>>,
    language: AppLanguage,
    isSubmitting: Boolean,
    isSignedIn: Boolean = currentUser != null,
    onBack: () -> Unit,
    onAuthSuccess: (FirebaseUser) -> Unit,
    onSubmitDeletion: (
        reason: DeletionReason,
        customReasonText: String,
        details: String?,
        onCompleted: (AccountDeletionRequest) -> Unit
    ) -> Unit,
    onCancelDeletionRequest: (String) -> Unit,
    onAccountDeletedSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN

    var selectedReason by remember { mutableStateOf<DeletionReason?>(null) }
    var detailsInput by remember { mutableStateOf("") }
    var understoodChecked by remember { mutableStateOf(false) }
    var keywordInput by remember { mutableStateOf("") }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val orders = (ordersState as? UiState.Success)?.data ?: emptyList()
    val pendingOrders = remember(orders) {
        orders.filter {
            val status = OrderStatus.fromRaw(it.orderStatus)
            status != OrderStatus.DELIVERED && status != OrderStatus.CANCELLED
        }
    }
    val existingRequests = (deletionRequestsState as? UiState.Success)?.data ?: emptyList()
    val hasActiveRequest = existingRequests.any {
        val status = DeletionRequestStatus.fromRaw(it.status)
        status == DeletionRequestStatus.PENDING_REVIEW || status == DeletionRequestStatus.SCHEDULED_AFTER_ORDERS
    }

    val isKeywordValid = remember(keywordInput) {
        val normalized = keywordInput.trim()
        normalized.equals("DELETE", ignoreCase = true) || normalized == "মুছুন"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SettingsPalette.CanvasWhite)
            .navigationBarsPadding()
    ) {
        LightBlueGradientHeader(
            title = if (isBn) "অ্যাকাউন্ট মুছে ফেলার অনুরোধ" else "Request Account Deletion",
            subtitle = if (isBn) "ডাটা সুরক্ষা ও অ্যাকাউন্ট বন্ধের প্রক্রিয়া" else "Data retention notice & deletion workflow",
            onBack = onBack,
            backTestTag = "account_deletion_back_button"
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
                        titleBn = if (isBn) "অ্যাকাউন্ট মুছতে সাইন ইন করুন" else "Sign in to Manage Account Deletion",
                        subtitleBn = if (isBn) {
                            "নিরাপত্তার জন্য আগে আপনার Google অ্যাকাউন্ট দিয়ে সাইন ইন করতে হবে।"
                        } else {
                            "Please sign in with Google to submit or check an account deletion request."
                        },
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
                    // Pending Orders Warning (if any)
                    if (pendingOrders.isNotEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFFFFBEB),
                                border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("deletion_pending_orders_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.WarningAmber,
                                        contentDescription = null,
                                        tint = Color(0xFFD97706)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = if (isBn) {
                                                "চলমান ${pendingOrders.size}টি অর্ডার রয়েছে — ডেলিভারির পর মুছে ফেলা হবে"
                                            } else {
                                                "${pendingOrders.size} Pending Order(s) Active — Deletion Will Be Delayed"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF92400E)
                                        )
                                        Text(
                                            text = if (isBn) {
                                                "আপনার চলমান অর্ডার (${pendingOrders.joinToString { it.orderNumber.ifBlank { it.id.take(8) } }}) ডেলিভারি বা বাতিল হওয়া পর্যন্ত অর্ডার সম্পন্ন করার জন্য অ্যাকাউন্ট সক্রিয় রাখা হবে। অনুরোধ জমা দিলে ডেলিভারি শেষেই স্বয়ংক্রিয়ভাবে ডাটা প্রক্রিয়া করা হবে।"
                                            } else {
                                                "Active orders (${pendingOrders.joinToString { it.orderNumber.ifBlank { it.id.take(8) } }}) must be delivered or cancelled before full erasure. Your request will be marked Scheduled After Pending Orders."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF78350F)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Existing Deletion Requests Status
                    if (existingRequests.isNotEmpty()) {
                        item {
                            SettingsSectionCard {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = if (isBn) "পূর্ববর্তী অনুরোধের অবস্থা" else "Your Deletion Request Status",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = SettingsPalette.InkPrimary
                                    )
                                    existingRequests.forEach { req ->
                                        val reqStatus = DeletionRequestStatus.fromRaw(req.status)
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = SettingsPalette.CanvasSoft,
                                            border = BorderStroke(1.dp, SettingsPalette.CardBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("deletion_request_card_${req.id}")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = if (isBn) reqStatus.bn else reqStatus.en,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (reqStatus == DeletionRequestStatus.CANCELLED) SettingsPalette.InkSecondary else SettingsPalette.AccentBlue
                                                )
                                                Text(
                                                    text = if (isBn) "কারণ: ${req.reasonText}" else "Reason: ${req.reasonText}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = SettingsPalette.InkPrimary
                                                )
                                                if (!req.adminNote.isNullOrBlank()) {
                                                    Text(
                                                        text = if (isBn) "স্টোর নোট: ${req.adminNote}" else "Store Note: ${req.adminNote}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = SettingsPalette.AccentBlue
                                                    )
                                                }
                                                if (reqStatus == DeletionRequestStatus.PENDING_REVIEW || reqStatus == DeletionRequestStatus.SCHEDULED_AFTER_ORDERS) {
                                                    OutlinedButton(
                                                        onClick = { onCancelDeletionRequest(req.id) },
                                                        modifier = Modifier.testTag("cancel_deletion_${req.id}")
                                                    ) {
                                                        Text(
                                                            text = if (isBn) "অনুরোধ বাতিল করুন" else "Cancel Request",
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

                    // Transparent Data Explanation Card
                    item {
                        SettingsSectionCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Info,
                                        contentDescription = null,
                                        tint = SettingsPalette.AccentBlue
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isBn) "কোন ডাটা মুছে ফেলা হবে ও কী সংরক্ষিত থাকবে?" else "What Data Will Be Deleted vs Retained",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = SettingsPalette.InkPrimary
                                    )
                                }
                                HorizontalDivider(color = SettingsPalette.Divider)
                                Text(
                                    text = if (isBn) {
                                        "• স্থায়ীভাবে মুছে ফেলা হবে: প্রোফাইলের নাম, মোবাইল নম্বর, লিঙ্গ, জন্মতারিখ, সংরক্ষিত ঠিকানা বই, শপিং কার্ট, উইশলিস্ট ও নোটিফিকেশন তালিকা।"
                                    } else {
                                        "• Permanently Deleted: Your profile name, phone number, gender, date of birth, saved addresses, cart, wishlist, and notifications."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SettingsPalette.InkPrimary
                                )
                                Text(
                                    text = if (isBn) {
                                        "• সংরক্ষিত/বেনামী (Anonymized) ডাটা: আইনগত হিসাব, ট্যাক্স ও ওয়ারেন্টি রেকর্ডের জন্য পূর্ববর্তী সম্পন্ন অর্ডারের ব্যক্তিগত শনাক্তকারী তথ্য মুছে বেনামী হিসেবে রাখা হবে। চলমান অর্ডার থাকলে ডেলিভারি না হওয়া পর্যন্ত মুছে ফেলা স্থগিত থাকবে।"
                                    } else {
                                        "• Retained & Anonymized: Completed order invoices are stripped of personal identifiers and retained solely for statutory tax, refund, and warranty compliance per our Privacy Policy."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SettingsPalette.InkSecondary
                                )
                            }
                        }
                    }

                    // Reason Selector + Explicit Confirmation Form
                    item {
                        SettingsSectionCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (isBn) "১. অ্যাকাউন্ট মুছে ফেলার কারণ নির্বাচন করুন *" else "1. Select a Deletion Reason *",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SettingsPalette.InkPrimary
                                )

                                DeletionReason.entries.forEach { reason ->
                                    val selected = selectedReason == reason
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) SettingsPalette.AccentBlueSoft else SettingsPalette.CanvasSoft,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) SettingsPalette.AccentBlue else SettingsPalette.CardBorder
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedReason = reason
                                                validationError = null
                                            }
                                            .testTag("deletion_reason_${reason.name}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = selected,
                                                onClick = {
                                                    selectedReason = reason
                                                    validationError = null
                                                },
                                                colors = RadioButtonDefaults.colors(selectedColor = SettingsPalette.AccentBlue)
                                            )
                                            Text(
                                                text = if (isBn) reason.bn else reason.en,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = SettingsPalette.InkPrimary
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = detailsInput,
                                    onValueChange = { detailsInput = it.take(500) },
                                    label = { Text(if (isBn) "অতিরিক্ত মন্তব্য (ঐচ্ছিক)" else "Additional Details (Optional)") },
                                    minLines = 2,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("deletion_details_input")
                                )

                                HorizontalDivider(color = SettingsPalette.Divider)

                                Text(
                                    text = if (isBn) "২. চূড়ান্ত নিশ্চিতকরণ *" else "2. Explicit Confirmation *",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SettingsPalette.InkPrimary
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            understoodChecked = !understoodChecked
                                            validationError = null
                                        },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = understoodChecked,
                                        onCheckedChange = {
                                            understoodChecked = it
                                            validationError = null
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = SettingsPalette.DangerRed),
                                        modifier = Modifier.testTag("deletion_confirm_checkbox")
                                    )
                                    Text(
                                        text = if (isBn) {
                                            "আমি বুঝেছি যে অ্যাকাউন্ট মুছে ফেললে ঠিকানা বই, কার্ট ও উইশলিস্ট আর ফিরে পাওয়া যাবে না।"
                                        } else {
                                            "I understand this permanently deletes or anonymizes my personal data and cannot be undone."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SettingsPalette.InkPrimary
                                    )
                                }

                                OutlinedTextField(
                                    value = keywordInput,
                                    onValueChange = {
                                        keywordInput = it
                                        validationError = null
                                    },
                                    label = {
                                        Text(
                                            if (isBn) {
                                                "নিশ্চিত করতে DELETE অথবা মুছুন লিখুন *"
                                            } else {
                                                "Type DELETE to confirm *"
                                            }
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("deletion_confirm_keyword_input")
                                )

                                if (validationError != null) {
                                    Text(
                                        text = validationError!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SettingsPalette.DangerRed,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Button(
                                    onClick = {
                                        when {
                                            selectedReason == null -> {
                                                validationError = if (isBn) "অনুগ্রহ করে একটি কারণ নির্বাচন করুন" else "Please select a deletion reason"
                                            }
                                            !understoodChecked -> {
                                                validationError = if (isBn) "অনুগ্রহ করে সম্মতি বক্সে টিক দিন" else "Please check the confirmation checkbox"
                                            }
                                            !isKeywordValid -> {
                                                validationError = if (isBn) "নিশ্চিত করতে DELETE বা মুছুন লিখুন" else "Please type DELETE to confirm"
                                            }
                                            else -> {
                                                validationError = null
                                                showConfirmDialog = true
                                            }
                                        }
                                    },
                                    enabled = !isSubmitting && !hasActiveRequest,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SettingsPalette.DangerRed,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("deletion_submit_button")
                                ) {
                                    if (isSubmitting) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = when {
                                                hasActiveRequest -> if (isBn) "ইতিমধ্যে একটি অনুরোধ প্রক্রিয়াধীন" else "Deletion Request Already Active"
                                                pendingOrders.isNotEmpty() -> if (isBn) "অর্ডার পরবর্তী মুছে ফেলার অনুরোধ দিন" else "Schedule Account Deletion"
                                                else -> if (isBn) "অ্যাকাউন্ট মুছে ফেলার অনুরোধ জমা দিন" else "Submit Account Deletion Request"
                                            },
                                            fontWeight = FontWeight.Bold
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

    if (showConfirmDialog && selectedReason != null) {
        val reason = selectedReason!!
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            containerColor = SettingsPalette.CanvasWhite,
            title = {
                Text(
                    text = if (isBn) "চূড়ান্ত সতর্কতা" else "Final Confirmation",
                    color = SettingsPalette.DangerRed,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (pendingOrders.isNotEmpty()) {
                        if (isBn) {
                            "আপনার চলমান অর্ডার থাকায় ডেলিভারি শেষ হওয়ার পর অ্যাকাউন্ট মুছে ফেলা হবে। নিশ্চিত করতে এগিয়ে যান।"
                        } else {
                            "Because you have active orders, deletion will be scheduled after order completion. Proceed?"
                        }
                    } else {
                        if (isBn) {
                            "আপনি কি নিশ্চিতভাবে NAHID Zone অ্যাকাউন্ট এবং সংরক্ষিত ব্যক্তিগত তথ্য স্থায়ীভাবে মুছে ফেলতে চান?"
                        } else {
                            "Are you completely sure you want to permanently delete your NAHID Zone account and erase your saved personal data?"
                        }
                    },
                    color = SettingsPalette.InkPrimary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        val reasonLabel = if (isBn) reason.bn else reason.en
                        onSubmitDeletion(
                            reason,
                            reasonLabel,
                            detailsInput.takeIf { it.isNotBlank() }
                        ) { completedRequest ->
                            if (!completedRequest.hasPendingOrders && completedRequest.status == DeletionRequestStatus.COMPLETED.name) {
                                onAccountDeletedSignOut()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SettingsPalette.DangerRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("deletion_dialog_confirm_button")
                ) {
                    Text(if (isBn) "হ্যাঁ, নিশ্চিত" else "Yes, Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text(if (isBn) "ফিরে যান" else "Cancel")
                }
            }
        )
    }
}
