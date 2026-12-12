package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.CartItem
import com.example.domain.model.Product
import com.example.domain.model.StoreSettings
import com.example.domain.model.UiState
import com.example.domain.model.WishlistItem
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GoogleSignInPromptCard
import com.example.ui.components.StoreMediaImage
import com.example.ui.components.formatBdt
import com.example.ui.theme.SuccessGreen
import com.google.firebase.auth.FirebaseUser

data class UnifiedCartRow(
    val productId: String,
    val titleBn: String,
    val titleEn: String,
    val price: Double,
    val imageUrl: String?,
    val presetDrawable: String?,
    val quantity: Long
)

@Composable
fun CartScreen(
    items: List<UnifiedCartRow>,
    storeSettings: StoreSettings,
    language: AppLanguage,
    isSignedIn: Boolean,
    cartState: UiState<List<UnifiedCartRow>> = UiState.Success(items),
    onRetry: () -> Unit = {},
    onUpdateQuantity: (String, Long) -> Unit,
    onRemoveItem: (String) -> Unit,
    onCheckoutClick: () -> Unit,
    onBrowseProducts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN
    val subtotal = items.sumOf { it.price * it.quantity }
    val threshold = storeSettings.freeDeliveryThreshold.toDouble()

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBn) "শপিং কার্ট (${items.sumOf { it.quantity }})" else "Shopping Cart (${items.sumOf { it.quantity }})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (subtotal > 0) {
                    Text(
                        text = formatBdt(subtotal),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (isSignedIn && cartState is UiState.Loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (isSignedIn && cartState is UiState.Error) {
            EmptyStateView(
                icon = Icons.Filled.ShoppingCartCheckout,
                title = if (isBn) "কার্ট লোড করা যায়নি" else "Failed to load cart",
                subtitle = cartState.message,
                actionLabel = if (isBn) "আবার চেষ্টা করুন" else "Retry",
                onAction = onRetry
            )
        } else if (items.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.ShoppingCartCheckout,
                title = if (isBn) "আপনার কার্ট বর্তমানে খালি" else "Your cart is empty",
                subtitle = if (isBn) "পছন্দের পণ্য কার্টে যোগ করে সহজে অর্ডার করুন।" else "Add products to your cart to place an order.",
                actionLabel = if (isBn) "কেনাকাটা শুরু করুন" else "Start Shopping",
                onAction = onBrowseProducts
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (threshold > 0) {
                    item {
                        val remaining = (threshold - subtotal).coerceAtLeast(0.0)
                        val progress = (subtotal / threshold).toFloat().coerceIn(0f, 1f)
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (remaining <= 0.0) {
                                        if (isBn) "অভিনন্দন! আপনি ফ্রি ডেলিভারি পাচ্ছেন 🎉" else "Congrats! You unlocked Free Delivery 🎉"
                                    } else {
                                        if (isBn) "আরো ${formatBdt(remaining)} টাকার পণ্য যোগ করলে ফ্রি ডেলিভারি!" else "Add ${formatBdt(remaining)} more for Free Delivery!"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }
                }

                items(items, key = { it.productId }) { item ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StoreMediaImage(
                                imageUrl = item.imageUrl,
                                presetDrawable = item.presetDrawable,
                                contentDescription = item.titleBn,
                                modifier = Modifier
                                    .size(82.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isBn) item.titleBn else item.titleEn.ifBlank { item.titleBn },
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatBdt(item.price),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        IconButton(
                                            onClick = { onUpdateQuantity(item.productId, item.quantity - 1L) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Filled.Remove, contentDescription = "কম", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Text(
                                        text = "${item.quantity}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        IconButton(
                                            onClick = { onUpdateQuantity(item.productId, item.quantity + 1L) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.Add,
                                                contentDescription = "বেশি",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            IconButton(onClick = { onRemoveItem(item.productId) }) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = if (isBn) "সরান" else "Remove",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(if (isBn) "মোট পণ্যের মূল্য" else "Subtotal", style = MaterialTheme.typography.titleSmall)
                        Text(
                            formatBdt(subtotal),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = onCheckoutClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("cart_checkout_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (isSignedIn) {
                                if (isBn) "চেকআউটে যান" else "Proceed to Checkout"
                            } else {
                                if (isBn) "Google দিয়ে সাইন ইন করে চেকআউট করুন" else "Sign in with Google to Checkout"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WishlistScreen(
    currentUser: FirebaseUser?,
    wishlistItems: List<WishlistItem>,
    products: List<Product>,
    language: AppLanguage,
    wishlistState: UiState<List<WishlistItem>> = UiState.Success(wishlistItems),
    onRetry: () -> Unit = {},
    onAuthSuccess: (FirebaseUser) -> Unit,
    onProductClick: (Product) -> Unit,
    onMoveToCart: (Product) -> Unit,
    onRemoveWishlist: (Product) -> Unit,
    onBrowseProducts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN
    val productMap = products.associateBy { it.id }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBn) "উইশলিস্ট (${wishlistItems.size})" else "Wishlist (${wishlistItems.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (currentUser == null) {
            GoogleSignInPromptCard(
                titleBn = if (isBn) "উইশলিস্ট দেখতে সাইন ইন করুন" else "Sign in to view Wishlist",
                subtitleBn = if (isBn) "আপনার পছন্দের পণ্যগুলো সংরক্ষণ করতে Google দিয়ে সাইন ইন করুন।" else "Sign in with Google to save your favorite items.",
                onAuthSuccess = onAuthSuccess
            )
        } else if (wishlistState is UiState.Loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (wishlistState is UiState.Error) {
            EmptyStateView(
                icon = Icons.Filled.FavoriteBorder,
                title = if (isBn) "উইশলিস্ট লোড করা যায়নি" else "Failed to load wishlist",
                subtitle = wishlistState.message,
                actionLabel = if (isBn) "আবার চেষ্টা করুন" else "Retry",
                onAction = onRetry
            )
        } else if (wishlistItems.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.FavoriteBorder,
                title = if (isBn) "উইশলিস্ট খালি" else "Your wishlist is empty",
                subtitle = if (isBn) "পছন্দের পণ্যের ❤️ বাটনে ট্যাপ করে এখানে সংরক্ষণ করুন।" else "Tap the heart icon on products to save them here.",
                actionLabel = if (isBn) "পণ্য দেখুন" else "Explore Products",
                onAction = onBrowseProducts
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(wishlistItems, key = { it.productId }) { item ->
                    val liveProduct = productMap[item.productId] ?: Product(
                        id = item.productId,
                        titleBn = item.titleBn,
                        titleEn = item.titleEn,
                        price = item.price,
                        originalPrice = item.originalPrice,
                        stock = 10L,
                        imageUrl = item.imageUrl,
                        presetDrawable = item.presetDrawable
                    )
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onProductClick(liveProduct) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StoreMediaImage(
                                imageUrl = liveProduct.imageUrl,
                                presetDrawable = liveProduct.presetDrawable,
                                contentDescription = liveProduct.titleBn,
                                modifier = Modifier
                                    .size(78.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (isBn) liveProduct.titleBn else liveProduct.titleEn.ifBlank { liveProduct.titleBn },
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = formatBdt(liveProduct.price),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (liveProduct.originalPrice > liveProduct.price) {
                                        Text(
                                            text = formatBdt(liveProduct.originalPrice),
                                            style = MaterialTheme.typography.labelSmall,
                                            textDecoration = TextDecoration.LineThrough,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            IconButton(onClick = { onMoveToCart(liveProduct) }) {
                                Icon(
                                    Icons.Filled.AddShoppingCart,
                                    contentDescription = if (isBn) "কার্টে যোগ" else "Add to Cart",
                                    tint = SuccessGreen
                                )
                            }
                            IconButton(onClick = { onRemoveWishlist(liveProduct) }) {
                                Icon(
                                    Icons.Filled.DeleteOutline,
                                    contentDescription = if (isBn) "সরান" else "Remove",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
