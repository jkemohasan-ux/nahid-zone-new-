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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.location.BangladeshLocationRepository
import com.example.data.location.BdCityCorporation
import com.example.data.location.BdDistrict
import com.example.data.location.BdDivision
import com.example.data.location.BdMunicipality
import com.example.data.location.BdUnion
import com.example.data.location.BdUpazila
import com.example.data.location.BdWard
import com.example.domain.model.Address
import com.example.domain.model.AddressType
import com.example.domain.model.AppLanguage
import com.example.domain.model.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LightBlueGradientHeader
import com.example.ui.components.SettingsPalette
import com.example.ui.theme.SuccessGreen

@Composable
fun SavedAddressesScreen(
    addresses: List<Address>,
    language: AppLanguage,
    addressesState: UiState<List<Address>> = UiState.Success(addresses),
    onRetry: () -> Unit = {},
    onBack: () -> Unit,
    onAddNew: () -> Unit,
    onEditAddress: (Address) -> Unit,
    onCloneAddress: (Address) -> Unit = {},
    onDeleteAddress: (String) -> Unit,
    onSetDefault: (Address) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = SettingsPalette.CanvasSoft,
        topBar = {
            LightBlueGradientHeader(
                title = if (isBn) "ঠিকানা বই (${addresses.size})" else "Address Book (${addresses.size})",
                subtitle = if (isBn) "বাংলাদেশ ডেলিভারি ঠিকানা পরিচালনা ও ক্লোন" else "Manage & clone Bangladesh delivery addresses",
                onBack = onBack,
                backTestTag = "addresses_back_button"
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddNew,
                containerColor = SettingsPalette.AccentBlue,
                contentColor = androidx.compose.ui.graphics.Color.White,
                modifier = Modifier.testTag("add_address_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = if (isBn) "নতুন ঠিকানা" else "Add Address")
            }
        }
    ) { innerPadding ->
        when (addressesState) {
            is UiState.Loading -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            is UiState.Error -> EmptyStateView(
                icon = Icons.Filled.LocationOn,
                title = if (isBn) "ঠিকানা লোড করা যায়নি" else "Failed to load addresses",
                subtitle = addressesState.message,
                actionLabel = if (isBn) "আবার চেষ্টা করুন" else "Retry",
                onAction = onRetry,
                modifier = Modifier.padding(innerPadding)
            )
            is UiState.Success -> if (addresses.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Filled.LocationOn,
                    title = if (isBn) "কোনো ঠিকানা সংরক্ষিত নেই" else "No saved addresses",
                    subtitle = if (isBn) "ডেলিভারির জন্য আপনার বিভাগ, জেলা ও উপজেলাসহ ঠিকানা যোগ করুন।" else "Add your Bangladesh delivery address.",
                    actionLabel = if (isBn) "ঠিকানা যোগ করুন" else "Add Address",
                    onAction = onAddNew,
                    modifier = Modifier.padding(innerPadding)
                )
            } else {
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(addresses, key = { it.id }) { addr ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SettingsPalette.CanvasWhite),
                        border = BorderStroke(1.dp, SettingsPalette.CardBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        color = SettingsPalette.AccentBlueSoft,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = addr.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SettingsPalette.AccentBlue,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    if (addr.defaultAddress) {
                                        Surface(
                                            color = SuccessGreen.copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = if (isBn) "ডিফল্ট" else "Default",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SuccessGreen,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }

                                Row {
                                    IconButton(
                                        onClick = { onCloneAddress(addr) },
                                        modifier = Modifier.testTag("clone_address_${addr.id}")
                                    ) {
                                        Icon(
                                            Icons.Filled.ContentCopy,
                                            contentDescription = if (isBn) "ক্লোন করুন" else "Clone",
                                            tint = SettingsPalette.AccentBlue
                                        )
                                    }
                                    IconButton(
                                        onClick = { onEditAddress(addr) },
                                        modifier = Modifier.testTag("edit_address_${addr.id}")
                                    ) {
                                        Icon(
                                            Icons.Filled.Edit,
                                            contentDescription = if (isBn) "সম্পাদনা" else "Edit",
                                            tint = SettingsPalette.InkPrimary
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteAddress(addr.id) },
                                        modifier = Modifier.testTag("delete_address_${addr.id}")
                                    ) {
                                        Icon(
                                            Icons.Filled.DeleteOutline,
                                            contentDescription = if (isBn) "মুছুন" else "Delete",
                                            tint = SettingsPalette.DangerRed
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "${addr.recipientName} • ${addr.phone}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = SettingsPalette.InkPrimary
                            )
                            Text(
                                text = addr.formattedSummary(isBn),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SettingsPalette.InkSecondary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!addr.defaultAddress) {
                                    TextButton(
                                        onClick = { onSetDefault(addr.copy(defaultAddress = true)) },
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                        modifier = Modifier.testTag("set_default_address_${addr.id}")
                                    ) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isBn) "ডিফল্ট ঠিকানা করুন" else "Set as Default")
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(1.dp))
                                }
                                TextButton(
                                    onClick = { onCloneAddress(addr) },
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                    modifier = Modifier.testTag("clone_address_text_${addr.id}")
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isBn) "ঠিকানা ক্লোন" else "Clone Address")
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

private enum class ActiveLocationPicker {
    DIVISION, DISTRICT, UPAZILA, CITY_CORP, MUNICIPALITY, UNION, WARD
}

@Composable
fun AddressEditorScreen(
    initialAddress: Address?,
    defaultName: String,
    language: AppLanguage,
    isClone: Boolean = false,
    onBack: () -> Unit,
    onSave: (Address) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN
    val context = LocalContext.current
    val dataset = remember(context) { BangladeshLocationRepository.load(context) }

    var label by remember(initialAddress, isClone) {
        mutableStateOf(
            when {
                initialAddress == null -> "বাসা"
                isClone -> "${initialAddress.label} (কপি)"
                else -> initialAddress.label
            }
        )
    }
    var recipientName by remember(initialAddress) { mutableStateOf(initialAddress?.recipientName ?: defaultName) }
    var phone by remember(initialAddress) { mutableStateOf(initialAddress?.phone ?: "") }
    var addressType by remember(initialAddress) {
        mutableStateOf(AddressType.fromRaw(initialAddress?.addressType))
    }

    var selectedDivision by remember(initialAddress) {
        mutableStateOf(
            dataset.divisions.firstOrNull {
                it.bn == initialAddress?.divisionBn || it.en == initialAddress?.divisionEn
            } ?: dataset.divisions.first()
        )
    }

    var selectedDistrict by remember(initialAddress, selectedDivision) {
        mutableStateOf(
            dataset.districtsForDivision(selectedDivision.id).firstOrNull {
                it.bn == initialAddress?.districtBn || it.en == initialAddress?.districtEn
            } ?: dataset.districtsForDivision(selectedDivision.id).first()
        )
    }

    var selectedUpazila by remember(initialAddress, selectedDistrict) {
        mutableStateOf(
            selectedDistrict.upazilas.firstOrNull {
                it.bn == initialAddress?.upazilaBn || it.en == initialAddress?.upazilaEn
            } ?: selectedDistrict.upazilas.first()
        )
    }

    val districtCityCorps = remember(selectedDistrict) {
        dataset.cityCorporationsForDistrict(selectedDistrict.id)
    }

    var selectedCityCorp by remember(initialAddress, districtCityCorps) {
        mutableStateOf(
            districtCityCorps.firstOrNull {
                it.bn == initialAddress?.cityCorpOrPourashavaBn
            } ?: districtCityCorps.firstOrNull()
        )
    }

    var selectedMunicipality by remember(initialAddress, selectedDistrict) {
        mutableStateOf(
            selectedDistrict.municipalities.firstOrNull {
                it.bn == initialAddress?.cityCorpOrPourashavaBn
            } ?: selectedDistrict.municipalities.firstOrNull()
                ?: BdMunicipality("${selectedDistrict.bn} পৌরসভা", "${selectedDistrict.en} Pourashava")
        )
    }

    var selectedUnion by remember(initialAddress, selectedUpazila) {
        mutableStateOf(
            selectedUpazila.unions.firstOrNull {
                it.bn == initialAddress?.unionBn
            } ?: selectedUpazila.unions.first()
        )
    }
    var customUnionText by remember(initialAddress) { mutableStateOf("") }

    val maxWards = when (addressType) {
        AddressType.CITY_CORPORATION -> selectedCityCorp?.wardCount ?: 30
        AddressType.MUNICIPALITY -> 9
        AddressType.RURAL_UNION -> 9
    }
    val wardOptions = remember(maxWards) { dataset.wards(maxWards) }
    var selectedWard by remember(initialAddress, wardOptions) {
        mutableStateOf(
            wardOptions.firstOrNull { it.bn == initialAddress?.wardBn || it.en == initialAddress?.wardEn }
                ?: wardOptions.first()
        )
    }

    var streetOrVillage by remember(initialAddress) { mutableStateOf(initialAddress?.streetOrVillage ?: "") }
    var landmark by remember(initialAddress) { mutableStateOf(initialAddress?.landmark ?: "") }
    var postalCode by remember(initialAddress) { mutableStateOf(initialAddress?.postalCode ?: "") }
    var isDefault by remember(initialAddress) { mutableStateOf(initialAddress?.defaultAddress ?: true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    var activePicker by remember { mutableStateOf<ActiveLocationPicker?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = SettingsPalette.CanvasSoft,
        topBar = {
            LightBlueGradientHeader(
                title = when {
                    isClone -> if (isBn) "ঠিকানা ক্লোন করুন" else "Clone Delivery Address"
                    initialAddress == null -> if (isBn) "নতুন ঠিকানা যোগ করুন" else "Add Delivery Address"
                    else -> if (isBn) "ঠিকানা সম্পাদনা" else "Edit Delivery Address"
                },
                onBack = onBack,
                backTestTag = "address_editor_back"
            )
        },
        bottomBar = {
            Surface(color = SettingsPalette.CanvasWhite, tonalElevation = 6.dp) {
                Button(
                    onClick = {
                        when {
                            recipientName.isBlank() -> validationError = "প্রাপকের নাম লিখুন"
                            phone.trim().length < 10 -> validationError = "সঠিক ১১ ডিজিটের মোবাইল নম্বর লিখুন"
                            streetOrVillage.isBlank() -> validationError = "বাড়ি/রোড বা গ্রামের নাম লিখুন"
                            else -> {
                                validationError = null
                                val finalUnionBn = if (addressType == AddressType.RURAL_UNION) {
                                    customUnionText.trim().ifBlank { selectedUnion.bn }
                                } else null
                                val finalUnionEn = if (addressType == AddressType.RURAL_UNION) {
                                    customUnionText.trim().ifBlank { selectedUnion.en }
                                } else null
                                val finalAreaBn = when (addressType) {
                                    AddressType.CITY_CORPORATION -> selectedCityCorp?.bn ?: selectedUpazila.bn
                                    AddressType.MUNICIPALITY -> selectedMunicipality.bn
                                    AddressType.RURAL_UNION -> null
                                }
                                val finalAreaEn = when (addressType) {
                                    AddressType.CITY_CORPORATION -> selectedCityCorp?.en ?: selectedUpazila.en
                                    AddressType.MUNICIPALITY -> selectedMunicipality.en
                                    AddressType.RURAL_UNION -> null
                                }

                                onSave(
                                    Address(
                                        id = if (isClone) "" else (initialAddress?.id ?: ""),
                                        label = label,
                                        recipientName = recipientName.trim(),
                                        phone = phone.trim(),
                                        addressType = addressType.name,
                                        divisionBn = selectedDivision.bn,
                                        divisionEn = selectedDivision.en,
                                        districtBn = selectedDistrict.bn,
                                        districtEn = selectedDistrict.en,
                                        upazilaBn = selectedUpazila.bn,
                                        upazilaEn = selectedUpazila.en,
                                        cityCorpOrPourashavaBn = finalAreaBn,
                                        cityCorpOrPourashavaEn = finalAreaEn,
                                        unionBn = finalUnionBn,
                                        unionEn = finalUnionEn,
                                        wardBn = selectedWard.bn,
                                        wardEn = selectedWard.en,
                                        streetOrVillage = streetOrVillage.trim(),
                                        landmark = landmark.trim().ifBlank { null },
                                        postalCode = postalCode.trim().ifBlank { null },
                                        insideDhaka = selectedDistrict.insideDhaka,
                                        defaultAddress = isDefault
                                    )
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(14.dp)
                        .height(48.dp)
                        .testTag("save_address_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (isBn) "ঠিকানা সংরক্ষণ করুন" else "Save Address", fontWeight = FontWeight.Bold)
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
            if (!validationError.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = validationError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Label chips
            Text(if (isBn) "ঠিকানার ধরন / লেবেল" else "Address Label", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("বাসা", "অফিস", "অন্যান্য").forEach { tag ->
                    FilterChip(
                        selected = label == tag,
                        onClick = { label = tag },
                        label = { Text(tag) }
                    )
                }
            }

            OutlinedTextField(
                value = recipientName,
                onValueChange = { recipientName = it },
                label = { Text(if (isBn) "প্রাপকের নাম *" else "Recipient Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("address_recipient_input")
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text(if (isBn) "মোবাইল নম্বর (যেমন 017...) *" else "Phone Number *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("address_phone_input")
            )

            HorizontalDivider()

            Text(
                text = if (isBn) "এলাকার ধরন (শহর / পৌরসভা / গ্রাম)" else "Area Type (Urban / Rural)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AddressType.entries.forEach { type ->
                    FilterChip(
                        selected = addressType == type,
                        onClick = {
                            addressType = type
                            selectedWard = dataset.wards(
                                when (type) {
                                    AddressType.CITY_CORPORATION -> selectedCityCorp?.wardCount ?: 30
                                    AddressType.MUNICIPALITY -> 9
                                    AddressType.RURAL_UNION -> 9
                                }
                            ).first()
                        },
                        label = { Text(if (isBn) type.bn else type.en) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Searchable Administrative Selectors
            LocationSelectorField(
                label = if (isBn) "বিভাগ (Division)" else "Division",
                value = "${selectedDivision.bn} (${selectedDivision.en})",
                onClick = { activePicker = ActiveLocationPicker.DIVISION },
                testTag = "select_division_field"
            )

            LocationSelectorField(
                label = if (isBn) "জেলা (District)" else "District",
                value = "${selectedDistrict.bn} (${selectedDistrict.en})",
                onClick = { activePicker = ActiveLocationPicker.DISTRICT },
                testTag = "select_district_field"
            )

            LocationSelectorField(
                label = if (isBn) "উপজেলা / থানা (Upazila)" else "Upazila / Thana",
                value = "${selectedUpazila.bn} (${selectedUpazila.en})",
                onClick = { activePicker = ActiveLocationPicker.UPAZILA },
                testTag = "select_upazila_field"
            )

            when (addressType) {
                AddressType.CITY_CORPORATION -> {
                    if (districtCityCorps.isNotEmpty()) {
                        LocationSelectorField(
                            label = if (isBn) "সিটি কর্পোরেশন" else "City Corporation",
                            value = selectedCityCorp?.let { "${it.bn} (${it.en})" } ?: "",
                            onClick = { activePicker = ActiveLocationPicker.CITY_CORP },
                            testTag = "select_city_corp_field"
                        )
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (isBn) "${selectedDistrict.bn} জেলায় সিটি কর্পোরেশন নেই — পৌরসভা বা ইউনিয়ন নির্বাচন করতে পারেন, অথবা নিচে ওয়ার্ড লিখুন।"
                                else "${selectedDistrict.en} has no City Corporation; you may pick Municipality or Union.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
                AddressType.MUNICIPALITY -> {
                    LocationSelectorField(
                        label = if (isBn) "পৌরসভা (Municipality)" else "Municipality",
                        value = "${selectedMunicipality.bn} (${selectedMunicipality.en})",
                        onClick = { activePicker = ActiveLocationPicker.MUNICIPALITY },
                        testTag = "select_municipality_field"
                    )
                }
                AddressType.RURAL_UNION -> {
                    LocationSelectorField(
                        label = if (isBn) "ইউনিয়ন পরিষদ (Union Parishad)" else "Union Parishad",
                        value = customUnionText.ifBlank { "${selectedUnion.bn} (${selectedUnion.en})" },
                        onClick = { activePicker = ActiveLocationPicker.UNION },
                        testTag = "select_union_field"
                    )
                    OutlinedTextField(
                        value = customUnionText,
                        onValueChange = { customUnionText = it },
                        label = { Text(if (isBn) "অথবা নির্দিষ্ট ইউনিয়নের নাম লিখুন (ঐচ্ছিক)" else "Or enter exact Union name (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            LocationSelectorField(
                label = if (isBn) "ওয়ার্ড নম্বর (Ward)" else "Ward Number",
                value = "${selectedWard.bn} (${selectedWard.en})",
                onClick = { activePicker = ActiveLocationPicker.WARD },
                testTag = "select_ward_field"
            )

            OutlinedTextField(
                value = streetOrVillage,
                onValueChange = { streetOrVillage = it },
                label = {
                    Text(
                        if (addressType == AddressType.RURAL_UNION) {
                            if (isBn) "গ্রাম / পাড়া / বাড়ির নাম *" else "Village / Para / House *"
                        } else {
                            if (isBn) "বাসা নং, রোড নং, সেক্টর/ব্লক *" else "House, Road, Sector/Block *"
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth().testTag("address_street_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = landmark,
                    onValueChange = { landmark = it },
                    label = { Text(if (isBn) "পরিচিত স্থান (ঐচ্ছিক)" else "Landmark") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = postalCode,
                    onValueChange = { postalCode = it },
                    label = { Text(if (isBn) "পোস্ট কোড" else "Post Code") },
                    singleLine = true,
                    modifier = Modifier.weight(0.6f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(if (isBn) "ডিফল্ট ঠিকানা হিসেবে সেট করুন" else "Set as Default Address", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = if (selectedDistrict.insideDhaka) {
                            if (isBn) "ঢাকা জোন ডেলিভারি রেট প্রযোজ্য" else "Dhaka zone delivery fee applies"
                        } else {
                            if (isBn) "ঢাকার বাইরে ডেলিভারি রেট প্রযোজ্য" else "Outside Dhaka delivery fee applies"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = isDefault, onCheckedChange = { isDefault = it })
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Searchable Bengali & English Picker Dialog
    activePicker?.let { picker ->
        when (picker) {
            ActiveLocationPicker.DIVISION -> {
                SearchablePickerDialog(
                    title = if (isBn) "বিভাগ খুঁজুন (বাংলা / English)" else "Search Division",
                    items = dataset.divisions,
                    itemText = { "${it.bn} — ${it.en}" },
                    matches = { item, q -> item.matches(q) },
                    onSelect = { div ->
                        selectedDivision = div
                        val firstDist = dataset.districtsForDivision(div.id).first()
                        selectedDistrict = firstDist
                        selectedUpazila = firstDist.upazilas.first()
                        selectedCityCorp = dataset.cityCorporationsForDistrict(firstDist.id).firstOrNull()
                        selectedMunicipality = firstDist.municipalities.firstOrNull()
                            ?: BdMunicipality("${firstDist.bn} পৌরসভা", "${firstDist.en} Pourashava")
                        selectedUnion = selectedUpazila.unions.first()
                        activePicker = null
                    },
                    onDismiss = { activePicker = null }
                )
            }
            ActiveLocationPicker.DISTRICT -> {
                val list = dataset.districtsForDivision(selectedDivision.id)
                SearchablePickerDialog(
                    title = if (isBn) "জেলা খুঁজুন (বাংলা / English)" else "Search District",
                    items = list,
                    itemText = { "${it.bn} — ${it.en}" },
                    matches = { item, q -> item.matches(q) },
                    onSelect = { dist ->
                        selectedDistrict = dist
                        selectedUpazila = dist.upazilas.first()
                        selectedCityCorp = dataset.cityCorporationsForDistrict(dist.id).firstOrNull()
                        selectedMunicipality = dist.municipalities.firstOrNull()
                            ?: BdMunicipality("${dist.bn} পৌরসভা", "${dist.en} Pourashava")
                        selectedUnion = selectedUpazila.unions.first()
                        activePicker = null
                    },
                    onDismiss = { activePicker = null }
                )
            }
            ActiveLocationPicker.UPAZILA -> {
                SearchablePickerDialog(
                    title = if (isBn) "উপজেলা / থানা খুঁজুন" else "Search Upazila / Thana",
                    items = selectedDistrict.upazilas,
                    itemText = { "${it.bn} — ${it.en}" },
                    matches = { item, q -> item.matches(q) },
                    onSelect = { upa ->
                        selectedUpazila = upa
                        selectedUnion = upa.unions.first()
                        activePicker = null
                    },
                    onDismiss = { activePicker = null }
                )
            }
            ActiveLocationPicker.CITY_CORP -> {
                SearchablePickerDialog(
                    title = if (isBn) "সিটি কর্পোরেশন খুঁজুন" else "Select City Corporation",
                    items = districtCityCorps,
                    itemText = { "${it.bn} — ${it.en}" },
                    matches = { item, q -> item.matches(q) },
                    onSelect = { cc ->
                        selectedCityCorp = cc
                        selectedWard = dataset.wards(cc.wardCount).first()
                        activePicker = null
                    },
                    onDismiss = { activePicker = null }
                )
            }
            ActiveLocationPicker.MUNICIPALITY -> {
                val list = selectedDistrict.municipalities.ifEmpty {
                    listOf(BdMunicipality("${selectedDistrict.bn} পৌরসভা", "${selectedDistrict.en} Pourashava"))
                }
                SearchablePickerDialog(
                    title = if (isBn) "পৌরসভা খুঁজুন" else "Search Municipality",
                    items = list,
                    itemText = { "${it.bn} — ${it.en}" },
                    matches = { item, q -> item.matches(q) },
                    onSelect = { mun ->
                        selectedMunicipality = mun
                        activePicker = null
                    },
                    onDismiss = { activePicker = null }
                )
            }
            ActiveLocationPicker.UNION -> {
                SearchablePickerDialog(
                    title = if (isBn) "ইউনিয়ন পরিষদ খুঁজুন" else "Search Union Parishad",
                    items = selectedUpazila.unions,
                    itemText = { "${it.bn} — ${it.en}" },
                    matches = { item, q -> item.matches(q) },
                    onSelect = { uni ->
                        selectedUnion = uni
                        customUnionText = ""
                        activePicker = null
                    },
                    onDismiss = { activePicker = null }
                )
            }
            ActiveLocationPicker.WARD -> {
                SearchablePickerDialog(
                    title = if (isBn) "ওয়ার্ড খুঁজুন" else "Search Ward",
                    items = wardOptions,
                    itemText = { "${it.bn} (${it.en})" },
                    matches = { item, q -> item.matches(q) },
                    onSelect = { w ->
                        selectedWard = w
                        activePicker = null
                    },
                    onDismiss = { activePicker = null }
                )
            }
        }
    }
}

@Composable
private fun LocationSelectorField(
    label: String,
    value: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = value.ifBlank { "-" },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
            }
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
        }
    }
}

@Composable
private fun <T> SearchablePickerDialog(
    title: String,
    items: List<T>,
    itemText: (T) -> String,
    matches: (T, String) -> Boolean,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(items, search) {
        items.filter { matches(it, search) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("খুঁজুন / Search...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("location_picker_search")
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filtered) { item ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(item) },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Text(
                                text = itemText(item),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("বন্ধ করুন")
            }
        }
    )
}
