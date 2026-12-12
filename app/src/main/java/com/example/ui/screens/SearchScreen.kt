package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.Category
import com.example.domain.model.Product
import com.example.domain.model.StoreSettings
import com.example.domain.model.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.viewmodel.ProductSortOption

@Composable
fun SearchScreen(
    query: String,
    categories: List<Category>,
    selectedCategoryId: String?,
    sortOption: ProductSortOption,
    onlyInStock: Boolean,
    products: List<Product>,
    productsState: UiState<List<Product>> = UiState.Success(products),
    language: AppLanguage,
    storeSettings: StoreSettings,
    wishlistedIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onSelectSort: (ProductSortOption) -> Unit,
    onToggleInStock: (Boolean) -> Unit,
    onProductClick: (Product) -> Unit,
    onToggleWishlist: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onRetry: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBack != null) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("search_back_button")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isBn) "ফিরে যান" else "Back"
                            )
                        }
                    }
                    OutlinedTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        placeholder = {
                            Text(if (isBn) "বাংলা বা ইংরেজিতে পণ্য খুঁজুন..." else "Search in Bengali or English...")
                        },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = if (isBn) "মুছুন" else "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_input_field")
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategoryId == null,
                            onClick = { onSelectCategory(null) },
                            label = { Text(if (isBn) "সব ক্যাটাগরি" else "All Categories") }
                        )
                    }
                    items(categories, key = { it.id }) { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = {
                                onSelectCategory(if (selectedCategoryId == cat.id) null else cat.id)
                            },
                            label = { Text(if (isBn) cat.nameBn else cat.nameEn.ifBlank { cat.nameBn }) }
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = onlyInStock,
                            onClick = { onToggleInStock(!onlyInStock) },
                            label = { Text(if (isBn) "শুধু স্টকে আছে" else "In Stock Only") }
                        )
                    }
                    items(ProductSortOption.entries) { opt ->
                        FilterChip(
                            selected = sortOption == opt,
                            onClick = { onSelectSort(opt) },
                            label = { Text(if (isBn) opt.bn else opt.en) }
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            when (productsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        EmptyStateView(
                            icon = Icons.Filled.SearchOff,
                            title = if (isBn) "পণ্য লোড করা যায়নি" else "Could not load products",
                            subtitle = productsState.message,
                            actionLabel = if (isBn) "আবার চেষ্টা করুন" else "Retry",
                            onAction = onRetry
                        )
                    }
                }
                is UiState.Success -> {
                    if (products.isEmpty()) {
                        item {
                            EmptyStateView(
                                icon = Icons.Filled.SearchOff,
                                title = if (isBn) "কোনো পণ্য পাওয়া যায়নি" else "No matching products",
                                subtitle = if (isBn) "অন্য শব্দ বা ক্যাটাগরি দিয়ে আবার চেষ্টা করুন।" else "Try another keyword or clear filters.",
                                actionLabel = if (isBn) "ফিল্টার রিসেট করুন" else "Reset Filters",
                                onAction = {
                                    onQueryChange("")
                                    onSelectCategory(null)
                                    onToggleInStock(false)
                                }
                            )
                        }
                    } else {
                        item {
                            ResponsiveProductGrid(
                                products = products,
                                language = language,
                                wishlistedIds = wishlistedIds,
                                showWishlist = storeSettings.wishlistEnabled,
                                onProductClick = onProductClick,
                                onToggleWishlist = onToggleWishlist,
                                onAddToCart = onAddToCart
                            )
                        }
                    }
                }
            }
        }
    }
}
