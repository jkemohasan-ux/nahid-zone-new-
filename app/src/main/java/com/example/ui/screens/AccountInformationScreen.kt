package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.domain.model.AppLanguage
import com.example.domain.model.UserGender
import com.example.domain.model.UserProfile
import com.example.ui.components.GoogleSignInPromptCard
import com.example.ui.components.LightBlueGradientHeader
import com.example.ui.components.SettingsPalette
import com.example.ui.components.SettingsSectionCard
import com.google.firebase.auth.FirebaseUser
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AccountInformationScreen(
    currentUser: FirebaseUser?,
    userProfile: UserProfile?,
    language: AppLanguage,
    isSaving: Boolean,
    isSignedIn: Boolean = currentUser != null,
    accountEmail: String = currentUser?.email.orEmpty(),
    onBack: () -> Unit,
    onAuthSuccess: (FirebaseUser) -> Unit,
    onSaveAccountInfo: (
        displayName: String,
        phone: String,
        gender: UserGender,
        dateOfBirth: String,
        onSaved: () -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN

    var fullName by remember(userProfile?.displayName, currentUser?.displayName) {
        mutableStateOf(
            userProfile?.displayName?.ifBlank { currentUser?.displayName.orEmpty() }
                ?: currentUser?.displayName.orEmpty()
        )
    }
    var phone by remember(userProfile?.phone) {
        mutableStateOf(userProfile?.phone.orEmpty())
    }
    var gender by remember(userProfile?.gender) {
        mutableStateOf(UserGender.fromRaw(userProfile?.gender))
    }
    var dateOfBirth by remember(userProfile?.dateOfBirth) {
        mutableStateOf(userProfile?.dateOfBirth.orEmpty())
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SettingsPalette.CanvasWhite)
            .navigationBarsPadding()
    ) {
        LightBlueGradientHeader(
            title = if (isBn) "অ্যাকাউন্ট তথ্য" else "Account Information",
            subtitle = if (isBn) "আপনার ব্যক্তিগত তথ্য দেখুন ও আপডেট করুন" else "View & securely update your profile details",
            onBack = onBack,
            backTestTag = "account_info_back_button"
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
                        titleBn = if (isBn) "অ্যাকাউন্ট তথ্য দেখতে সাইন ইন করুন" else "Sign in to view Account Info",
                        subtitleBn = if (isBn) "আপনার Google অ্যাকাউন্ট দিয়ে লগইন করুন।" else "Sign in with Google to edit your details.",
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
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(62.dp),
                                    shape = CircleShape,
                                    color = SettingsPalette.AccentBlueSoft
                                ) {
                                    val photo = userProfile?.photoUrl?.takeIf { it.isNotBlank() }
                                        ?: currentUser?.photoUrl?.toString()
                                    if (!photo.isNullOrBlank()) {
                                        AsyncImage(
                                            model = photo,
                                            contentDescription = if (isBn) "প্রোফাইল ছবি" else "Profile photo",
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.Person,
                                                contentDescription = null,
                                                tint = SettingsPalette.AccentBlue,
                                                modifier = Modifier.size(30.dp)
                                            )
                                        }
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = fullName.ifBlank { currentUser?.displayName ?: "NAHID Zone Customer" },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = SettingsPalette.InkPrimary
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = null,
                                            tint = SettingsPalette.AccentBlue,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isBn) "Google যাচাইকৃত অ্যাকাউন্ট" else "Google Verified Account",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SettingsPalette.AccentBlue
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        SettingsSectionCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = {
                                        fullName = it
                                        errorText = null
                                    },
                                    label = { Text(if (isBn) "পূর্ণ নাম *" else "Full Name *") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Person, contentDescription = null, tint = SettingsPalette.AccentBlue)
                                    },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("account_info_name_input")
                                )

                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = {
                                        phone = it.filter { ch -> ch.isDigit() || ch == '+' || ch == '-' || ch == ' ' }.take(20)
                                        errorText = null
                                    },
                                    label = { Text(if (isBn) "মোবাইল নম্বর" else "Phone Number") },
                                    placeholder = { Text("01XXXXXXXXX") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Phone, contentDescription = null, tint = SettingsPalette.AccentBlue)
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("account_info_phone_input")
                                )

                                OutlinedTextField(
                                    value = accountEmail,
                                    onValueChange = {},
                                    readOnly = true,
                                    enabled = false,
                                    label = { Text(if (isBn) "ইমেইল (পরিবর্তনযোগ্য নয়)" else "Email (Verified & Fixed)") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Email, contentDescription = null, tint = SettingsPalette.InkSecondary)
                                    },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("account_info_email_readonly")
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = if (isBn) "লিঙ্গ (Gender)" else "Gender",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SettingsPalette.InkPrimary
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        UserGender.entries.forEach { option ->
                                            val selected = gender == option
                                            FilterChip(
                                                selected = selected,
                                                onClick = { gender = option },
                                                label = { Text(if (isBn) option.bn else option.en) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = SettingsPalette.AccentBlueSoft,
                                                    selectedLabelColor = SettingsPalette.InkPrimary
                                                ),
                                                modifier = Modifier.testTag("account_info_gender_${option.name}")
                                            )
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = if (isBn) "জন্মতারিখ (Date of Birth)" else "Date of Birth",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SettingsPalette.InkPrimary
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { showDatePicker = true },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, SettingsPalette.CardBorder),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(50.dp)
                                                .testTag("account_info_dob_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CalendarMonth,
                                                contentDescription = null,
                                                tint = SettingsPalette.AccentBlue
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = dateOfBirth.ifBlank {
                                                    if (isBn) "জন্মতারিখ নির্বাচন করুন" else "Select Date of Birth"
                                                },
                                                color = if (dateOfBirth.isBlank()) SettingsPalette.InkSecondary else SettingsPalette.InkPrimary
                                            )
                                        }
                                        if (dateOfBirth.isNotBlank()) {
                                            IconButton(
                                                onClick = { dateOfBirth = "" },
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("account_info_clear_dob_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Clear,
                                                    contentDescription = if (isBn) "মুছুন" else "Clear DOB",
                                                    tint = SettingsPalette.InkSecondary
                                                )
                                            }
                                        }
                                    }
                                }

                                if (errorText != null) {
                                    Text(
                                        text = errorText!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SettingsPalette.DangerRed,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Button(
                                    onClick = {
                                        val cleanName = fullName.trim()
                                        val cleanPhone = phone.trim()
                                        when {
                                            cleanName.length < 2 -> {
                                                errorText = if (isBn) "অনুগ্রহ করে সঠিক পূর্ণ নাম লিখুন" else "Please enter a valid full name"
                                            }
                                            cleanPhone.isNotEmpty() && cleanPhone.length < 10 -> {
                                                errorText = if (isBn) "সঠিক ১০-১১ সংখ্যার মোবাইল নম্বর দিন" else "Please enter a valid phone number"
                                            }
                                            else -> {
                                                errorText = null
                                                onSaveAccountInfo(cleanName, cleanPhone, gender, dateOfBirth) {}
                                            }
                                        }
                                    },
                                    enabled = !isSaving,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SettingsPalette.AccentBlue,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("account_info_save_button")
                                ) {
                                    if (isSaving) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp,
                                            color = Color.White
                                        )
                                    } else {
                                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isBn) "তথ্য সংরক্ষণ করুন" else "Save Changes",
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

    if (showDatePicker) {
        val initialMillis = remember(dateOfBirth) {
            runCatching {
                if (dateOfBirth.isBlank()) null
                else SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(dateOfBirth)?.time
            }.getOrNull()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            dateOfBirth = fmt.format(Date(millis))
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("dob_picker_confirm_button")
                ) {
                    Text(if (isBn) "নিশ্চিত" else "Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(if (isBn) "বাতিল" else "Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
