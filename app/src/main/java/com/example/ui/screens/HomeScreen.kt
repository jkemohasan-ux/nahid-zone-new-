package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.Announcement
import com.example.domain.model.AppLanguage
import com.example.domain.model.Banner
import com.example.domain.model.Category
import com.example.domain.model.Product
import com.example.domain.model.StoreSettings
import com.example.domain.model.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.OnlineErrorBanner
import com.example.ui.components.ProductCard
import com.example.ui.components.StoreMediaImage
import com.example.ui.components.resolveCategoryIcon
import com.example.ui.viewmodel.ProductSortOption

@Composable
fun HomeScreen(
    storeSettings: StoreSettings,
    language: AppLanguage,
    categoriesState: UiState<List<Category>>,
    bannersState: UiState<List<Banner>>,
    productsState: UiState<List<Product>>,
    filteredProducts: List<Product>,
    announcements: List<Announcement>,
    selectedCategoryId: String?,
    sortOption: ProductSortOption,
    wishlistedIds: Set<String>,
    cartCount: Int,
    unreadNotificationsCount: Int,
    isOwner: Boolean,
    settingsError: String? = null,
    onRetry: () -> Unit = {},
    onSearchClick: () -> Unit,
    onCartClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSelectCategory: (String?) -> Unit,
    onSelectSort: (ProductSortOption) -> Unit,
    onProductClick: (Product) -> Unit,
    onToggleWishlist: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onSeedCatalogForOwner: () -> Unit,
    onOpenSignIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN
    val categories = (categoriesState as? UiState.Success)?.data.orEmpty()
    val banners = (bannersState as? UiState.Success)?.data.orEmpty()
    val allProducts = (productsState as? UiState.Success)?.data.orEmpty()
    val flashDeals = allProducts.filter { it.flashDeal }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Branded Gradient Store Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.84f),
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.nahid_zone_logo),
                            contentDescription = if (isBn) "নাহিদ জোন লোগো" else "NAHID Zone Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isBn) storeSettings.storeNameBn else storeSettings.storeNameEn,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.testTag("home_own_store_badge")
                            ) {
                                Text(
                                    text = "শুধুমাত্র আমাদের নিজস্ব স্টোর",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(onClick = onToggleLanguage)
                                .testTag("language_toggle_pill"),
                            color = Color.White.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = if (isBn) "বাং/EN" else "EN/বাং",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }

                        IconButton(
                            onClick = onNotificationsClick,
                            modifier = Modifier.testTag("home_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotificationsCount > 0) {
                                        Badge { Text("$unreadNotificationsCount") }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = if (isBn) "নোটিফিকেশন" else "Notifications",
                                    tint = Color.White
                                )
                            }
                        }

                        IconButton(
                            onClick = onCartClick,
                            modifier = Modifier.testTag("home_cart_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (cartCount > 0) {
                                        Badge { Text("$cartCount") }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ShoppingCart,
                                    contentDescription = if (isBn) "কার্ট" else "Cart",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                // Search bar trigger
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onSearchClick)
                        .testTag("home_search_bar"),
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(12.dp),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isBn) "NAHID Zone-এ পণ্য খুঁজুন..." else "Search products in NAHID Zone...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Scrollable Marketplace Feed
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val inlineError = settingsError
                ?: (bannersState as? UiState.Error)?.message
                ?: (categoriesState as? UiState.Error)?.message
            if (!inlineError.isNullOrBlank() && productsState !is UiState.Error) {
                item {
                    OnlineErrorBanner(
                        message = inlineError,
                        isBn = isBn,
                        onRetry = onRetry,
                        modifier = Modifier.padding(horizontal = 14.dp).padding(top = 8.dp)
                    )
                }
            }

            if (announcements.isNotEmpty()) {
                item {
                    val topAnn = announcements.first()
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .padding(top = 10.dp)
                            .clickable(onClick = onNotificationsClick),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBn) topAnn.bodyBn else (topAnn.bodyEn ?: topAnn.bodyBn),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Promotional Banners Carousel
            if (storeSettings.showBanners && banners.isNotEmpty()) {
                item {
                    BannerCarousel(
                        banners = banners,
                        isBn = isBn,
                        onBannerClick = { banner ->
                            banner.targetCategoryId?.let { onSelectCategory(it) }
                        }
                    )
                }
            }

            // Trust Badges Strip
            if (storeSettings.showTrustStrip) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TrustPill(
                            icon = Icons.Filled.Payments,
                            label = if (isBn) "COD ও বিকাশ/নগদ" else "COD & MFS",
                            modifier = Modifier.weight(1f)
                        )
                        TrustPill(
                            icon = Icons.Filled.LocalShipping,
                            label = if (isBn) "সারা বাংলাদেশে ডেলিভারি" else "Nationwide Delivery",
                            modifier = Modifier.weight(1f)
                        )
                        TrustPill(
                            icon = Icons.Filled.VerifiedUser,
                            label = if (isBn) "১০০% আসল পণ্য" else "100% Authentic",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Categories Horizontal Strip
            if (storeSettings.showCategories && categories.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(
                            title = if (isBn) "ক্যাটাগরি" else "Categories",
                            actionText = if (selectedCategoryId != null) (if (isBn) "সব দেখুন" else "View All") else null,
                            onActionClick = { onSelectCategory(null) }
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                CategoryChipCard(
                                    name = if (isBn) "সকল" else "All",
                                    icon = Icons.Filled.Storefront,
                                    selected = selectedCategoryId == null,
                                    onClick = { onSelectCategory(null) }
                                )
                            }
                            items(categories, key = { it.id }) { cat ->
                                CategoryChipCard(
                                    name = if (isBn) cat.nameBn else cat.nameEn.ifBlank { cat.nameBn },
                                    icon = resolveCategoryIcon(cat.iconKey),
                                    selected = selectedCategoryId == cat.id,
                                    onClick = {
                                        onSelectCategory(if (selectedCategoryId == cat.id) null else cat.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Flash Deals Carousel
            if (storeSettings.showFlashDeals && flashDeals.isNotEmpty() && selectedCategoryId == null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isBn) "ফ্ল্যাশ ডিল ⚡" else "Flash Deals ⚡",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(flashDeals, key = { "flash_${it.id}" }) { product ->
                                ProductCard(
                                    product = product,
                                    language = language,
                                    isWishlisted = wishlistedIds.contains(product.id),
                                    showWishlist = storeSettings.wishlistEnabled,
                                    onClick = { onProductClick(product) },
                                    onToggleWishlist = { onToggleWishlist(product) },
                                    onAddToCart = { onAddToCart(product) },
                                    modifier = Modifier.width(168.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Featured & All Products Section Header + Sort Chips
            if (storeSettings.showFeaturedProducts) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(
                            title = if (isBn) "আপনার জন্য সেরা পণ্য" else "Just For You",
                            actionText = if (isBn) "${filteredProducts.size}টি পণ্য" else "${filteredProducts.size} items",
                            onActionClick = null
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(ProductSortOption.entries) { option ->
                                FilterChip(
                                    selected = sortOption == option,
                                    onClick = { onSelectSort(option) },
                                    label = { Text(if (isBn) option.bn else option.en) }
                                )
                            }
                        }
                    }
                }

                when (productsState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            EmptyStateView(
                                icon = Icons.Filled.Storefront,
                                title = if (isBn) "পণ্য লোড করা যায়নি" else "Could not load products",
                                subtitle = productsState.message,
                                actionLabel = if (isBn) "আবার চেষ্টা করুন" else "Retry",
                                onAction = onRetry,
                                modifier = Modifier.testTag("home_products_error_view")
                            )
                        }
                    }
                    is UiState.Success -> {
                        if (filteredProducts.isEmpty()) {
                            item {
                                EmptyStateView(
                                    icon = Icons.Filled.Storefront,
                                    title = if (isBn) "এখনও কোনো পণ্য যুক্ত হয়নি" else "No products yet",
                                    subtitle = if (isOwner) {
                                        if (isBn) "স্টার্টার ক্যাটালগ লোড করুন বা অ্যাডমিন থেকে নতুন পণ্য যোগ করুন।"
                                        else "Seed the starter catalog or add products from Admin."
                                    } else {
                                        if (isBn) "স্টোর মালিক শীঘ্রই নতুন পণ্য যোগ করবেন অথবা অ্যাডমিন সাইন ইন করুন।"
                                        else "Check back soon for new arrivals or sign in as store owner."
                                    },
                                    actionLabel = if (isOwner) {
                                        if (isBn) "স্টার্টার ক্যাটালগ লোড করুন" else "Load Starter Catalog"
                                    } else {
                                        if (isBn) "Google দিয়ে সাইন ইন" else "Sign in with Google"
                                    },
                                    onAction = if (isOwner) onSeedCatalogForOwner else onOpenSignIn
                                )
                            }
                        } else {
                            item {
                                ResponsiveProductGrid(
                                    products = filteredProducts,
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
}

@Composable
private fun BannerCarousel(
    banners: List<Banner>,
    isBn: Boolean,
    onBannerClick: (Banner) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { banners.size })
    Column(
        modifier = Modifier.padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 14.dp),
            pageSpacing = 10.dp
        ) { page ->
            val banner = banners[page]
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(166.dp)
                    .clickable { onBannerClick(banner) },
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    StoreMediaImage(
                        imageUrl = banner.imageUrl,
                        presetDrawable = banner.presetDrawable,
                        contentDescription = if (isBn) banner.titleBn else banner.titleEn,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Black.copy(alpha = 0.72f),
                                        Color.Black.copy(alpha = 0.25f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth(0.68f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isBn) banner.titleBn else banner.titleEn.ifBlank { banner.titleBn },
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2
                        )
                        Text(
                            text = if (isBn) banner.subtitleBn else (banner.subtitleEn ?: banner.subtitleBn),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Button(
                            onClick = { onBannerClick(banner) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(banner.ctaTextBn, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
        if (banners.size > 1) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(banners.size) { idx ->
                    val selected = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (selected) 20.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun TrustPill(icon: ImageVector, label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CategoryChipCard(
    name: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(86.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        tonalElevation = if (selected) 3.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                modifier = Modifier.size(38.dp),
                shape = CircleShape,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = name,
                        tint = if (selected) Color.White else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionText: String?,
    onActionClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        if (actionText != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = if (onActionClick != null) Modifier.clickable(onClick = onActionClick) else Modifier
            )
        }
    }
}

@Composable
fun ResponsiveProductGrid(
    products: List<Product>,
    language: AppLanguage,
    wishlistedIds: Set<String>,
    showWishlist: Boolean,
    onProductClick: (Product) -> Unit,
    onToggleWishlist: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
    ) {
        val columns = when {
            maxWidth >= 840.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }
        val rows = products.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { product ->
                        ProductCard(
                            product = product,
                            language = language,
                            isWishlisted = wishlistedIds.contains(product.id),
                            showWishlist = showWishlist,
                            onClick = { onProductClick(product) },
                            onToggleWishlist = { onToggleWishlist(product) },
                            onAddToCart = { onAddToCart(product) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
