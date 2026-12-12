package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.Address
import com.example.domain.model.AppLanguage
import com.example.domain.model.Coupon
import com.example.domain.model.OrderItemSnapshot
import com.example.domain.model.PaymentMethod
import com.example.domain.model.StoreSettings
import com.example.ui.components.formatBdt
import com.example.ui.theme.BkashPink
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.RocketPurple
import com.example.ui.theme.SuccessGreen

@Composable
fun CheckoutScreen(
    items: List<OrderItemSnapshot>,
    addresses: List<Address>,
    storeSettings: StoreSettings,
    appliedCoupon: Coupon?,
    isSubmitting: Boolean,
    language: AppLanguage,
    defaultCustomerName: String = "",
    defaultCustomerPhone: String = "",
    onBack: () -> Unit,
    onAddAddress: () -> Unit,
    onApplyCoupon: (String, Double) -> Unit,
    onRemoveCoupon: () -> Unit,
    onPlaceOrder: (
        address: Address,
        subtotal: Double,
        deliveryCharge: Double,
        discountAmount: Double,
        paymentMethod: PaymentMethod,
        mfsSender: String?,
        mfsTrxId: String?,
        notes: String?,
        customerName: String,
        customerPhone: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN
    val clipboard = LocalClipboardManager.current

    var selectedAddressId by remember(addresses) {
        mutableStateOf(
            addresses.firstOrNull { it.defaultAddress }?.id ?: addresses.firstOrNull()?.id
        )
    }
    val selectedAddress = addresses.firstOrNull { it.id == selectedAddressId } ?: addresses.firstOrNull()

    var customerName by remember(selectedAddress?.id, defaultCustomerName) {
        mutableStateOf(
            selectedAddress?.recipientName?.ifBlank { defaultCustomerName }
                ?: defaultCustomerName
        )
    }
    var customerPhone by remember(selectedAddress?.id, defaultCustomerPhone) {
        mutableStateOf(
            selectedAddress?.phone?.ifBlank { defaultCustomerPhone }
                ?: defaultCustomerPhone
        )
    }

    val availablePaymentMethods = remember(storeSettings) {
        buildList {
            if (storeSettings.codEnabled) add(PaymentMethod.COD)
            if (storeSettings.mfsEnabled) {
                if (storeSettings.bkashNumber.isNotBlank()) add(PaymentMethod.BKASH)
                if (storeSettings.nagadNumber.isNotBlank()) add(PaymentMethod.NAGAD)
                if (storeSettings.rocketNumber.isNotBlank()) add(PaymentMethod.ROCKET)
            }
            if (isEmpty() && storeSettings.mfsEnabled) {
                add(PaymentMethod.BKASH)
                add(PaymentMethod.NAGAD)
                add(PaymentMethod.ROCKET)
            } else if (isEmpty()) {
                add(PaymentMethod.COD)
            }
        }
    }

    var selectedPayment by remember(availablePaymentMethods) {
        mutableStateOf(availablePaymentMethods.first())
    }
    var mfsSenderNumber by remember { mutableStateOf("") }
    var mfsTrxId by remember { mutableStateOf("") }
    var couponInput by remember { mutableStateOf("") }
    var orderNotes by remember { mutableStateOf("") }
    var errorBanner by remember { mutableStateOf<String?>(null) }

    val selectedMfsMerchantNumber = when (selectedPayment) {
        PaymentMethod.BKASH -> storeSettings.bkashNumber
        PaymentMethod.NAGAD -> storeSettings.nagadNumber
        PaymentMethod.ROCKET -> storeSettings.rocketNumber
        PaymentMethod.COD -> ""
    }

    val subtotal = items.sumOf { it.price * it.quantity }
    val deliveryCharge = storeSettings.resolveDeliveryCharge(selectedAddress, subtotal)
    val discountAmount = appliedCoupon?.calculateDiscount(subtotal) ?: 0.0
    val totalAmount = (subtotal + deliveryCharge - discountAmount).coerceAtLeast(1.0)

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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("checkout_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (isBn) "ফিরে যান" else "Back")
                    }
                    Text(
                        text = if (isBn) "চেকআউট" else "Checkout",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 6.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(if (isBn) "সর্বমোট পরিশোধযোগ্য" else "Grand Total", style = MaterialTheme.typography.titleSmall)
                        Text(
                            formatBdt(totalAmount),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = {
                            when {
                                customerName.trim().length < 2 ->
                                    errorBanner = if (isBn) "গ্রাহকের সঠিক নাম লিখুন" else "Enter customer name"
                                customerPhone.trim().length < 10 ->
                                    errorBanner = if (isBn) "সঠিক মোবাইল নম্বর (01XXXXXXXXX) লিখুন" else "Enter valid mobile number"
                                selectedAddress == null ->
                                    errorBanner = if (isBn) "ডেলিভারির জন্য একটি ঠিকানা যোগ করুন" else "Add a delivery address"
                                selectedPayment != PaymentMethod.COD && selectedMfsMerchantNumber.isBlank() ->
                                    errorBanner = if (isBn) "মালিক এখনও এই MFS নম্বরটি সেট করেননি। অনুগ্রহ করে COD নির্বাচন করুন।" else "Merchant MFS number not configured yet. Choose COD."
                                selectedPayment != PaymentMethod.COD && mfsSenderNumber.trim().length < 10 ->
                                    errorBanner = if (isBn) "সঠিক MFS প্রেরক নম্বর (01XXXXXXXXX) লিখুন" else "Enter valid sender MFS number"
                                selectedPayment != PaymentMethod.COD && mfsTrxId.trim().length < 5 ->
                                    errorBanner = if (isBn) "সঠিক Transaction ID (TrxID) লিখুন" else "Enter valid TrxID"
                                else -> {
                                    errorBanner = null
                                    onPlaceOrder(
                                        selectedAddress,
                                        subtotal,
                                        deliveryCharge,
                                        discountAmount,
                                        selectedPayment,
                                        mfsSenderNumber.takeIf { selectedPayment != PaymentMethod.COD },
                                        mfsTrxId.takeIf { selectedPayment != PaymentMethod.COD },
                                        orderNotes.takeIf { it.isNotBlank() },
                                        customerName.trim(),
                                        customerPhone.trim()
                                    )
                                }
                            }
                        },
                        enabled = !isSubmitting && items.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("place_order_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Text(if (isBn) "অর্ডার নিশ্চিত করুন" else "Confirm Order", fontWeight = FontWeight.Bold)
                        }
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!errorBanner.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = errorBanner!!,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Customer Contact Details (Name & Phone)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isBn) "গ্রাহকের তথ্য" else "Customer Information",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text(if (isBn) "আপনার নাম *" else "Customer Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_customer_name_input")
                    )
                    OutlinedTextField(
                        value = customerPhone,
                        onValueChange = { customerPhone = it },
                        label = { Text(if (isBn) "মোবাইল নম্বর *" else "Phone Number *") },
                        placeholder = { Text("017XXXXXXXX") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_customer_phone_input")
                    )
                }
            }

            // Delivery Address Section
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBn) "ডেলিভারি ঠিকানা" else "Delivery Address",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = onAddAddress, modifier = Modifier.testTag("checkout_add_address")) {
                            Icon(Icons.Filled.AddLocationAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isBn) "নতুন ঠিকানা" else "New Address")
                        }
                    }

                    if (addresses.isEmpty()) {
                        OutlinedButton(
                            onClick = onAddAddress,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isBn) "ডেলিভারি ঠিকানা যোগ করুন" else "Add Delivery Address")
                        }
                    } else {
                        addresses.forEach { addr ->
                            val isSelected = selectedAddress?.id == addr.id
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedAddressId = addr.id },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                ),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                else MaterialTheme.colorScheme.surface
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = isSelected, onClick = { selectedAddressId = addr.id })
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${addr.label} • ${addr.recipientName} (${addr.phone})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                        Text(addr.formattedSummary(isBn), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Order Items Summary
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isBn) "অর্ডারকৃত পণ্য (${items.sumOf { it.quantity }}টি)" else "Order Items",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    items.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${if (isBn) item.titleBn else item.titleEn} x${item.quantity}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(formatBdt(item.price * item.quantity), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Coupon Section
            if (storeSettings.couponsEnabled) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isBn) "কুপন কোড" else "Coupon Code", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        if (appliedCoupon != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${appliedCoupon.code} (${appliedCoupon.titleBn}) — -${formatBdt(discountAmount)}",
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                TextButton(onClick = onRemoveCoupon) { Text(if (isBn) "সরান" else "Remove") }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = couponInput,
                                    onValueChange = { couponInput = it.uppercase() },
                                    placeholder = { Text("NAHID10") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("checkout_coupon_input")
                                )
                                Button(
                                    onClick = { onApplyCoupon(couponInput, subtotal) },
                                    enabled = couponInput.isNotBlank(),
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Text(if (isBn) "প্রয়োগ" else "Apply")
                                }
                            }
                        }
                    }
                }
            }

            // Payment Method Selection (COD + Manual MFS)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Payments, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isBn) "পেমেন্ট মাধ্যম" else "Payment Method", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    availablePaymentMethods.forEach { method ->
                        val selected = selectedPayment == method
                        val accent = when (method) {
                            PaymentMethod.BKASH -> BkashPink
                            PaymentMethod.NAGAD -> NagadOrange
                            PaymentMethod.ROCKET -> RocketPurple
                            PaymentMethod.COD -> SuccessGreen
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedPayment = method }
                                .testTag("payment_method_${method.name}"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, if (selected) accent else MaterialTheme.colorScheme.outline),
                            color = if (selected) accent.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selected, onClick = { selectedPayment = method })
                                Text(
                                    text = if (isBn) method.bn else method.en,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    if (selectedPayment != PaymentMethod.COD) {
                        val merchantNumber = selectedMfsMerchantNumber
                        if (merchantNumber.isBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (isBn) {
                                        "মালিক এখনও ${selectedPayment.bn} নম্বর নির্ধারণ করেননি। অনুগ্রহ করে ক্যাশ অন ডেলিভারি ব্যবহার করুন।"
                                    } else {
                                        "Owner has not configured a ${selectedPayment.en} number yet. Please select Cash on Delivery."
                                    },
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp).testTag("mfs_unconfigured_warning")
                                )
                            }
                        } else {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(storeSettings.mfsInstructionsBn, style = MaterialTheme.typography.bodySmall)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${selectedPayment.bn} নম্বর: $merchantNumber",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        IconButton(onClick = { clipboard.setText(AnnotatedString(merchantNumber)) }) {
                                            Icon(Icons.Filled.ContentCopy, contentDescription = "কপি করুন", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Text(
                                        text = if (isBn) "পরিশোধযোগ্য পরিমাণ: ${formatBdt(totalAmount)}" else "Amount to Pay: ${formatBdt(totalAmount)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = mfsSenderNumber,
                                onValueChange = { mfsSenderNumber = it },
                                label = { Text(if (isBn) "আপনার ${selectedPayment.bn} নম্বর *" else "Your Sender Number *") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("mfs_sender_input")
                            )
                            OutlinedTextField(
                                value = mfsTrxId,
                                onValueChange = { mfsTrxId = it.uppercase() },
                                label = { Text(if (isBn) "Transaction ID (TrxID) *" else "Transaction ID (TrxID) *") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("mfs_trx_input")
                            )
                        }
                    }
                }
            }

            // Order Notes & Price Breakdown
            OutlinedTextField(
                value = orderNotes,
                onValueChange = { orderNotes = it },
                label = { Text(if (isBn) "ডেলিভারি নোট (ঐচ্ছিক)" else "Order Notes (Optional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PriceRow(if (isBn) "পণ্যের মূল্য" else "Subtotal", formatBdt(subtotal))
                    PriceRow(
                        if (isBn) "ডেলিভারি চার্জ" else "Delivery Charge",
                        if (deliveryCharge == 0.0) (if (isBn) "ফ্রি" else "FREE") else formatBdt(deliveryCharge)
                    )
                    if (discountAmount > 0) {
                        PriceRow(if (isBn) "কুপন ছাড়" else "Coupon Discount", "-${formatBdt(discountAmount)}")
                    }
                    HorizontalDivider()
                    PriceRow(if (isBn) "সর্বমোট" else "Total", formatBdt(totalAmount), bold = true)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PriceRow(label: String, value: String, bold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(
            value,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            color = if (bold) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
