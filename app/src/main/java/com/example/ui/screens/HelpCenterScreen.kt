package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.HelpArticle
import com.example.domain.model.HelpCategory
import com.example.domain.model.StoreSettings
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LightBlueGradientHeader
import com.example.ui.components.SettingsPalette
import com.example.ui.components.SettingsSectionCard
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HelpCenterScreen(
    articles: List<HelpArticle>,
    storeSettings: StoreSettings,
    language: AppLanguage,
    onBack: () -> Unit,
    onOpenCustomerService: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<HelpCategory?>(null) }
    var expandedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var launchFeedback by remember { mutableStateOf<String?>(null) }

    fun launchUri(uri: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            launchFeedback = if (isBn) {
                "লিঙ্কটি খোলার জন্য উপযুক্ত অ্যাপ পাওয়া যায়নি।"
            } else {
                "No compatible app found to open this contact link."
            }
        }
    }

    val filteredArticles = remember(articles, searchQuery, selectedCategory) {
        val q = searchQuery.trim()
        articles.filter { article ->
            val matchesCat = selectedCategory == null || article.category == selectedCategory?.name
            val matchesQuery = q.isBlank() ||
                article.titleBn.contains(q, ignoreCase = true) ||
                article.titleEn.contains(q, ignoreCase = true) ||
                article.bodyBn.contains(q, ignoreCase = true) ||
                article.bodyEn.contains(q, ignoreCase = true)
            article.active && matchesCat && matchesQuery
        }.sortedBy { it.sortOrder }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SettingsPalette.CanvasWhite)
            .navigationBarsPadding()
    ) {
        LightBlueGradientHeader(
            title = if (isBn) "হেল্প সেন্টার (Help Center)" else "Help Center",
            subtitle = if (isBn) "প্রশ্নোত্তর অনুসন্ধান করুন ও সরাসরি যোগাযোগ করুন" else "Searchable FAQ & direct store support",
            onBack = onBack,
            backTestTag = "help_center_back_button"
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
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = if (isBn) "প্রশ্ন বা বিষয় লিখে খুঁজুন (যেমন রিফান্ড, অর্ডার)..." else "Search help articles (e.g., refund, order)...",
                                color = SettingsPalette.InkSecondary
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = SettingsPalette.AccentBlue)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.testTag("help_search_clear_button")
                                ) {
                                    Icon(
                                        Icons.Filled.Clear,
                                        contentDescription = if (isBn) "পরিষ্কার করুন" else "Clear search",
                                        tint = SettingsPalette.InkSecondary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SettingsPalette.CanvasWhite,
                            unfocusedContainerColor = SettingsPalette.CanvasWhite,
                            focusedBorderColor = SettingsPalette.AccentBlue,
                            unfocusedBorderColor = SettingsPalette.CardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("help_search_input")
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isBn) "সহায়তার বিভাগসমূহ" else "Help Categories",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = SettingsPalette.InkPrimary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null },
                                label = { Text(if (isBn) "সকল বিষয়" else "All Topics") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SettingsPalette.AccentBlueSoft,
                                    selectedLabelColor = SettingsPalette.InkPrimary
                                ),
                                modifier = Modifier.testTag("help_category_ALL")
                            )
                            HelpCategory.entries.forEach { category ->
                                FilterChip(
                                    selected = selectedCategory == category,
                                    onClick = {
                                        selectedCategory = if (selectedCategory == category) null else category
                                    },
                                    label = { Text(if (isBn) category.bn else category.en) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SettingsPalette.AccentBlueSoft,
                                        selectedLabelColor = SettingsPalette.InkPrimary
                                    ),
                                    modifier = Modifier.testTag("help_category_${category.name}")
                                )
                            }
                        }
                    }
                }

                if (filteredArticles.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            title = if (isBn) "কোনো মিল পাওয়া যায়নি" else "No matching help articles",
                            subtitle = if (isBn) {
                                "অন্য কীওয়ার্ড দিয়ে খুঁজুন অথবা নিচের কাস্টমার সাপোর্ট অপশন ব্যবহার করুন।"
                            } else {
                                "Try another keyword or contact our support team below."
                            }
                        )
                    }
                } else {
                    items(filteredArticles, key = { it.id.ifBlank { "${it.category}_${it.titleEn}" } }) { article ->
                        val cat = HelpCategory.fromRaw(article.category)
                        val articleKey = article.id.ifBlank { "${article.category}_${article.titleEn}" }
                        val expanded = articleKey in expandedIds

                        SettingsSectionCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expandedIds = if (expanded) expandedIds - articleKey else expandedIds + articleKey
                                    }
                                    .padding(14.dp)
                                    .testTag("help_article_$articleKey"),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Surface(
                                        color = SettingsPalette.AccentBlueSoft,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = if (isBn) cat.bn else cat.en,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SettingsPalette.AccentBlue,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Icon(
                                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        contentDescription = if (expanded) {
                                            if (isBn) "সংকুচিত করুন" else "Collapse"
                                        } else {
                                            if (isBn) "বিস্তারিত দেখুন" else "Expand"
                                        },
                                        tint = SettingsPalette.InkSecondary
                                    )
                                }

                                Text(
                                    text = if (isBn) article.titleBn.ifBlank { article.titleEn } else article.titleEn.ifBlank { article.titleBn },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SettingsPalette.InkPrimary
                                )

                                AnimatedVisibility(visible = expanded) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        HorizontalDivider(color = SettingsPalette.Divider)
                                        Text(
                                            text = if (isBn) article.bodyBn.ifBlank { article.bodyEn } else article.bodyEn.ifBlank { article.bodyBn },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SettingsPalette.InkSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Direct Support: Call Us & Configurable Social Channels
                item {
                    SettingsSectionCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (isBn) "সরাসরি সহায়তা ও কল" else "Need More Help? Contact Us",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SettingsPalette.InkPrimary
                            )
                            Text(
                                text = if (isBn) {
                                    "সাপোর্ট সময়: ${storeSettings.supportHoursBn.ifBlank { "সকাল ১০টা – রাত ১০টা" }}"
                                } else {
                                    "Support Hours: ${storeSettings.supportHoursEn.ifBlank { storeSettings.supportHoursBn }}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = SettingsPalette.InkSecondary
                            )

                            if (!launchFeedback.isNullOrBlank()) {
                                Text(
                                    text = launchFeedback!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SettingsPalette.DangerRed,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            val hasPhone = storeSettings.supportPhoneEnabled && storeSettings.supportPhone.isNotBlank()
                            Button(
                                onClick = {
                                    if (hasPhone) {
                                        val clean = storeSettings.supportPhone.filter { it.isDigit() || it == '+' }
                                        if (clean.isNotBlank()) {
                                            launchUri("tel:$clean")
                                        }
                                    } else {
                                        launchFeedback = if (isBn) {
                                            "ফোন নম্বর বর্তমানে কনফিগার করা হয়নি। নিচে সাপোর্ট টিকিট পাঠান।"
                                        } else {
                                            "Support phone number is not configured yet. Please send a support ticket."
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SettingsPalette.AccentBlue,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("help_call_us_button")
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (hasPhone) {
                                        if (isBn) "আমাদের কল করুন (${storeSettings.supportPhone})" else "Call Us (${storeSettings.supportPhone})"
                                    } else {
                                        if (isBn) "আমাদের কল করুন (Call Us)" else "Call Us"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (storeSettings.whatsappEnabled && storeSettings.whatsappNumber.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            buildWhatsAppUri(storeSettings.whatsappNumber)?.let(::launchUri)
                                        },
                                        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.5f)),
                                        modifier = Modifier.height(48.dp).testTag("help_whatsapp_button")
                                    ) {
                                        Icon(Icons.Filled.Chat, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("WhatsApp", color = SettingsPalette.InkPrimary)
                                    }
                                }
                                if (storeSettings.facebookEnabled && storeSettings.facebookUrl.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            normalizeWebUrl(storeSettings.facebookUrl)?.let(::launchUri)
                                        },
                                        border = BorderStroke(1.dp, Color(0xFF1877F2).copy(alpha = 0.5f)),
                                        modifier = Modifier.height(48.dp).testTag("help_facebook_button")
                                    ) {
                                        Icon(Icons.Filled.Public, contentDescription = null, tint = Color(0xFF1877F2), modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Facebook", color = SettingsPalette.InkPrimary)
                                    }
                                }
                                if (storeSettings.instagramEnabled && storeSettings.instagramUrl.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            normalizeInstagramUrl(storeSettings.instagramUrl)?.let(::launchUri)
                                        },
                                        border = BorderStroke(1.dp, Color(0xFFE1306C).copy(alpha = 0.5f)),
                                        modifier = Modifier.height(48.dp).testTag("help_instagram_button")
                                    ) {
                                        Icon(Icons.Filled.Share, contentDescription = null, tint = Color(0xFFE1306C), modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Instagram", color = SettingsPalette.InkPrimary)
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = onOpenCustomerService,
                                border = BorderStroke(1.dp, SettingsPalette.CardBorder),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("help_open_support_button")
                            ) {
                                Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = SettingsPalette.AccentBlue, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isBn) "সাপোর্ট টিকিট / বার্তা পাঠান" else "Send Support Message / Ticket",
                                    color = SettingsPalette.InkPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
