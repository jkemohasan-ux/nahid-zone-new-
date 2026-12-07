package com.example.ui

import android.app.Application
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.auth.attemptAutoSignIn
import com.example.data.auth.authStateFlow
import com.example.data.firebase.OwnerConstants
import com.example.data.local.LanguagePreferences
import com.example.data.repository.AdminRepository
import com.example.data.repository.CustomerRepository
import com.example.data.repository.StoreCatalogRepository
import com.example.domain.model.Address
import com.example.domain.model.AppLanguage
import com.example.domain.model.OrderItemSnapshot
import com.example.domain.model.Product
import com.example.domain.model.UiState
import com.example.ui.components.GoogleSignInPromptCard
import com.example.ui.screens.AddressEditorScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MasterControlPanelScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OrderDetailScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedAddressesScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.UnifiedCartRow
import com.example.ui.screens.WishlistScreen
import com.example.ui.theme.NahidZoneTheme
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePreset
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.CustomerViewModel
import com.example.ui.viewmodel.StorefrontViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

enum class MainTab {
    HOME, SEARCH, WISHLIST, CART, PROFILE
}

sealed interface OverlayRoute {
    data class ProductDetail(val product: Product) : OverlayRoute
    data object SavedAddresses : OverlayRoute
    data class AddressEditor(val initialAddress: Address?) : OverlayRoute
    data class Checkout(val fromBuyNow: Boolean) : OverlayRoute
    data object Orders : OverlayRoute
    data class OrderDetail(val orderId: String) : OverlayRoute
    data object Notifications : OverlayRoute
    data object AdminDashboard : OverlayRoute
    data object MasterControlPanel : OverlayRoute
}

@Composable
fun NahidZoneApp() {
    val context = LocalContext.current
    val appContext = context.applicationContext as Application
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val catalogRepository = remember(appContext) { StoreCatalogRepository(appContext) }
    val customerRepository = remember(appContext) { CustomerRepository(appContext) }
    val adminRepository = remember(appContext) { AdminRepository(appContext) }
    val languagePreferences = remember(appContext) { LanguagePreferences(appContext) }

    val storefrontVm: StorefrontViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return StorefrontViewModel(catalogRepository, languagePreferences) as T
            }
        }
    )

    val currentUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    LaunchedEffect(Unit) {
        val credentialManager = CredentialManager.create(appContext)
        attemptAutoSignIn(
            context = appContext,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = {},
            onUnauthenticated = {}
        )
    }

    val storeSettings by storefrontVm.storeSettings.collectAsStateWithLifecycle()
    val language by storefrontVm.appLanguage.collectAsStateWithLifecycle()
    val isBn = language == AppLanguage.BN

    val categoriesState by storefrontVm.categoriesState.collectAsStateWithLifecycle()
    val bannersState by storefrontVm.bannersState.collectAsStateWithLifecycle()
    val productsState by storefrontVm.productsState.collectAsStateWithLifecycle()
    val filteredProducts by storefrontVm.filteredProducts.collectAsStateWithLifecycle()
    val announcements by storefrontVm.announcementsState.collectAsStateWithLifecycle()
    val searchQuery by storefrontVm.searchQuery.collectAsStateWithLifecycle()
    val selectedCategoryId by storefrontVm.selectedCategoryId.collectAsStateWithLifecycle()
    val sortOption by storefrontVm.sortOption.collectAsStateWithLifecycle()
    val onlyInStock by storefrontVm.onlyInStock.collectAsStateWithLifecycle()
    val guestCart by storefrontVm.guestCart.collectAsStateWithLifecycle()

    val isOwner = OwnerConstants.isVerifiedOwner(currentUser)
    var showSignInDialog by remember { mutableStateOf(false) }
    var pendingBuyNowAfterAuth by remember { mutableStateOf<Pair<Product, Long>?>(null) }
    var pendingCheckoutAfterAuth by remember { mutableStateOf(false) }

    val overlayStack = remember { mutableStateListOf<OverlayRoute>() }
    var currentTab by remember { mutableStateOf(MainTab.HOME) }

    NahidZoneTheme(
        preset = ThemePreset.fromRaw(storeSettings.themePreset),
        themeMode = ThemeMode.fromRaw(storeSettings.themeMode)
    ) {
        if (currentUser != null) {
            val uid = currentUser!!.uid
            key(uid) {
                val customerVm: CustomerViewModel = viewModel(
                    key = "customer_$uid",
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return CustomerViewModel(uid, customerRepository, catalogRepository, adminRepository) as T
                        }
                    }
                )

                val adminVm: AdminViewModel? = if (isOwner) {
                    viewModel(
                        key = "admin_$uid",
                        factory = object : ViewModelProvider.Factory {
                            @Suppress("UNCHECKED_CAST")
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return AdminViewModel(adminRepository, catalogRepository) as T
                            }
                        }
                    )
                } else null

                LaunchedEffect(uid) {
                    customerVm.mergeGuestCart(storefrontVm.consumeGuestCart())
                    pendingBuyNowAfterAuth?.let { (prod, qty) ->
                        pendingBuyNowAfterAuth = null
                        customerVm.startBuyNow(prod, qty)
                        overlayStack.add(OverlayRoute.Checkout(fromBuyNow = true))
                    }
                    if (pendingCheckoutAfterAuth) {
                        pendingCheckoutAfterAuth = false
                        overlayStack.add(OverlayRoute.Checkout(fromBuyNow = false))
                    }
                }

                LaunchedEffect(customerVm) {
                    customerVm.events.collect { msg ->
                        snackbarHostState.showSnackbar(msg)
                    }
                }
                LaunchedEffect(adminVm) {
                    adminVm?.events?.collect { msg ->
                        snackbarHostState.showSnackbar(msg)
                    }
                }

                val userProfile by customerVm.userProfile.collectAsStateWithLifecycle()
                val addressesState by customerVm.addressesState.collectAsStateWithLifecycle()
                val cartState by customerVm.cartState.collectAsStateWithLifecycle()
                val wishlistState by customerVm.wishlistState.collectAsStateWithLifecycle()
                val notificationsState by customerVm.notificationsState.collectAsStateWithLifecycle()
                val ordersState by customerVm.ordersState.collectAsStateWithLifecycle()
                val buyNowItem by customerVm.buyNowItem.collectAsStateWithLifecycle()
                val appliedCoupon by customerVm.appliedCoupon.collectAsStateWithLifecycle()
                val isSubmittingOrder by customerVm.isSubmittingOrder.collectAsStateWithLifecycle()

                val addresses = (addressesState as? UiState.Success)?.data.orEmpty()
                val cartItems = (cartState as? UiState.Success)?.data.orEmpty()
                val wishlistItems = (wishlistState as? UiState.Success)?.data.orEmpty()
                val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
                val orders = (ordersState as? UiState.Success)?.data.orEmpty()

                val unifiedCart = cartItems.map {
                    UnifiedCartRow(
                        productId = it.productId,
                        titleBn = it.titleBn,
                        titleEn = it.titleEn,
                        price = it.price,
                        imageUrl = it.imageUrl,
                        presetDrawable = it.presetDrawable,
                        quantity = it.quantity
                    )
                }

                val emptyProductsFlow = remember { kotlinx.coroutines.flow.MutableStateFlow<List<com.example.domain.model.Product>>(emptyList()) }
                val emptyCategoriesFlow = remember { kotlinx.coroutines.flow.MutableStateFlow<List<com.example.domain.model.Category>>(emptyList()) }
                val emptyBannersFlow = remember { kotlinx.coroutines.flow.MutableStateFlow<List<com.example.domain.model.Banner>>(emptyList()) }
                val emptyCouponsFlow = remember { kotlinx.coroutines.flow.MutableStateFlow<List<com.example.domain.model.Coupon>>(emptyList()) }
                val emptyAnnouncementsFlow = remember { kotlinx.coroutines.flow.MutableStateFlow<List<com.example.domain.model.Announcement>>(emptyList()) }
                val loadingOrdersFlow = remember { kotlinx.coroutines.flow.MutableStateFlow<UiState<List<com.example.domain.model.Order>>>(UiState.Loading) }

                val adminProducts by (adminVm?.allProducts ?: emptyProductsFlow).collectAsStateWithLifecycle()
                val adminCategories by (adminVm?.allCategories ?: emptyCategoriesFlow).collectAsStateWithLifecycle()
                val adminBanners by (adminVm?.allBanners ?: emptyBannersFlow).collectAsStateWithLifecycle()
                val adminCoupons by (adminVm?.allCoupons ?: emptyCouponsFlow).collectAsStateWithLifecycle()
                val adminAnnouncements by (adminVm?.allAnnouncements ?: emptyAnnouncementsFlow).collectAsStateWithLifecycle()
                val adminOrdersState by (adminVm?.allOrdersState ?: loadingOrdersFlow).collectAsStateWithLifecycle()

                NahidZoneShell(
                    currentUser = currentUser,
                    isOwner = isOwner,
                    storeSettings = storeSettings,
                    language = language,
                    currentTab = currentTab,
                    onTabSelected = { tab ->
                        overlayStack.clear()
                        currentTab = tab
                    },
                    overlayStack = overlayStack,
                    snackbarHostState = snackbarHostState,
                    categories = (categoriesState as? UiState.Success)?.data.orEmpty(),
                    categoriesState = categoriesState,
                    bannersState = bannersState,
                    productsState = productsState,
                    filteredProducts = filteredProducts,
                    announcements = announcements,
                    searchQuery = searchQuery,
                    selectedCategoryId = selectedCategoryId,
                    sortOption = sortOption,
                    onlyInStock = onlyInStock,
                    unifiedCart = unifiedCart,
                    wishlistItems = wishlistItems,
                    addresses = addresses,
                    notifications = notifications,
                    orders = orders,
                    userProfile = userProfile,
                    buyNowItem = buyNowItem,
                    appliedCoupon = appliedCoupon,
                    isSubmittingOrder = isSubmittingOrder,
                    adminProducts = adminProducts,
                    adminCategories = adminCategories,
                    adminBanners = adminBanners,
                    adminCoupons = adminCoupons,
                    adminAnnouncements = adminAnnouncements,
                    adminOrdersState = adminOrdersState,
                    onSearchQueryChange = storefrontVm::setSearchQuery,
                    onSelectCategory = storefrontVm::selectCategory,
                    onSelectSort = storefrontVm::setSortOption,
                    onToggleInStock = storefrontVm::setOnlyInStock,
                    onToggleLanguage = {
                        storefrontVm.setLanguage(if (isBn) AppLanguage.EN else AppLanguage.BN)
                    },
                    onToggleWishlist = { product ->
                        val saved = wishlistItems.any { it.productId == product.id }
                        customerVm.toggleWishlist(product, saved)
                    },
                    onAddToCart = { product, qty ->
                        customerVm.addToCart(product, qty)
                    },
                    onBuyNow = { product, qty ->
                        customerVm.startBuyNow(product, qty)
                        overlayStack.add(OverlayRoute.Checkout(fromBuyNow = true))
                    },
                    onUpdateCartQty = customerVm::updateCartQuantity,
                    onRemoveCartItem = customerVm::removeFromCart,
                    onCheckoutFromCart = {
                        customerVm.clearBuyNow()
                        overlayStack.add(OverlayRoute.Checkout(fromBuyNow = false))
                    },
                    onSaveAddress = customerVm::saveAddress,
                    onDeleteAddress = customerVm::deleteAddress,
                    onApplyCoupon = customerVm::applyCoupon,
                    onRemoveCoupon = customerVm::removeCoupon,
                    onPlaceOrder = { addr, sub, del, disc, method, sender, trx, notes, fromBuyNow ->
                        val orderItems = if (fromBuyNow) {
                            listOfNotNull(buyNowItem)
                        } else {
                            cartItems.map {
                                OrderItemSnapshot(
                                    productId = it.productId,
                                    titleBn = it.titleBn,
                                    titleEn = it.titleEn,
                                    price = it.price,
                                    quantity = it.quantity,
                                    imageUrl = it.imageUrl,
                                    presetDrawable = it.presetDrawable
                                )
                            }
                        }
                        customerVm.placeOrder(
                            items = orderItems,
                            address = addr,
                            subtotal = sub,
                            deliveryCharge = del,
                            discountAmount = disc,
                            couponCode = appliedCoupon?.code,
                            paymentMethod = method,
                            mfsSenderNumber = sender,
                            mfsTrxId = trx,
                            notes = notes,
                            fromBuyNow = fromBuyNow,
                            onOrderSuccess = { _ ->
                                overlayStack.clear()
                                overlayStack.add(OverlayRoute.Orders)
                            }
                        )
                    },
                    onCancelOrder = customerVm::cancelPendingOrder,
                    onMarkNotificationRead = customerVm::markNotificationRead,
                    onUpdatePhone = { phone -> customerVm.updateProfilePhone(phone, language.code) },
                    onSeedData = { adminVm?.seedStarterData() },
                    onAdminSaveProduct = { p, done -> adminVm?.saveProduct(p, done) },
                    onAdminDeleteProduct = { id -> adminVm?.deleteProduct(id) },
                    onAdminSaveCategory = { c, done -> adminVm?.saveCategory(c, done) },
                    onAdminDeleteCategory = { id -> adminVm?.deleteCategory(id) },
                    onAdminSaveBanner = { b, done -> adminVm?.saveBanner(b, done) },
                    onAdminDeleteBanner = { id -> adminVm?.deleteBanner(id) },
                    onAdminSaveCoupon = { c, done -> adminVm?.saveCoupon(c, done) },
                    onAdminDeleteCoupon = { id -> adminVm?.deleteCoupon(id) },
                    onAdminSaveAnnouncement = { a, done -> adminVm?.saveAnnouncement(a, done) },
                    onAdminDeleteAnnouncement = { id -> adminVm?.deleteAnnouncement(id) },
                    onAdminUpdateOrder = { o, st, ps, note -> adminVm?.updateOrder(o, st, ps, note) },
                    onAdminUpdateSettings = { s -> adminVm?.updateStoreSettings(s) },
                    onRequireSignIn = { showSignInDialog = true },
                    onSignedOut = {
                        overlayStack.clear()
                        currentTab = MainTab.HOME
                    }
                )
            }
        } else {
            val guestUnifiedCart = guestCart.values.map { entry ->
                UnifiedCartRow(
                    productId = entry.product.id,
                    titleBn = entry.product.titleBn,
                    titleEn = entry.product.titleEn,
                    price = entry.product.price,
                    imageUrl = entry.product.imageUrl,
                    presetDrawable = entry.product.presetDrawable,
                    quantity = entry.quantity
                )
            }

            NahidZoneShell(
                currentUser = null,
                isOwner = false,
                storeSettings = storeSettings,
                language = language,
                currentTab = currentTab,
                onTabSelected = { tab ->
                    overlayStack.clear()
                    currentTab = tab
                },
                overlayStack = overlayStack,
                snackbarHostState = snackbarHostState,
                categories = (categoriesState as? UiState.Success)?.data.orEmpty(),
                categoriesState = categoriesState,
                bannersState = bannersState,
                productsState = productsState,
                filteredProducts = filteredProducts,
                announcements = announcements,
                searchQuery = searchQuery,
                selectedCategoryId = selectedCategoryId,
                sortOption = sortOption,
                onlyInStock = onlyInStock,
                unifiedCart = guestUnifiedCart,
                wishlistItems = emptyList(),
                addresses = emptyList(),
                notifications = emptyList(),
                orders = emptyList(),
                userProfile = null,
                buyNowItem = null,
                appliedCoupon = null,
                isSubmittingOrder = false,
                adminProducts = emptyList(),
                adminCategories = emptyList(),
                adminBanners = emptyList(),
                adminCoupons = emptyList(),
                adminAnnouncements = emptyList(),
                adminOrdersState = UiState.Loading,
                onSearchQueryChange = storefrontVm::setSearchQuery,
                onSelectCategory = storefrontVm::selectCategory,
                onSelectSort = storefrontVm::setSortOption,
                onToggleInStock = storefrontVm::setOnlyInStock,
                onToggleLanguage = {
                    storefrontVm.setLanguage(if (isBn) AppLanguage.EN else AppLanguage.BN)
                },
                onToggleWishlist = { showSignInDialog = true },
                onAddToCart = { product, qty ->
                    if (product.stock <= 0L) {
                        scope.launch { snackbarHostState.showSnackbar("পণ্যটি বর্তমানে স্টক আউট") }
                    } else {
                        storefrontVm.addToGuestCart(product, qty)
                        scope.launch { snackbarHostState.showSnackbar("কার্টে যোগ করা হয়েছে") }
                    }
                },
                onBuyNow = { product, qty ->
                    pendingBuyNowAfterAuth = product to qty
                    showSignInDialog = true
                },
                onUpdateCartQty = storefrontVm::updateGuestCartQuantity,
                onRemoveCartItem = { id -> storefrontVm.updateGuestCartQuantity(id, 0L) },
                onCheckoutFromCart = {
                    pendingCheckoutAfterAuth = true
                    showSignInDialog = true
                },
                onSaveAddress = { _, _ -> showSignInDialog = true },
                onDeleteAddress = { showSignInDialog = true },
                onApplyCoupon = { _, _ -> showSignInDialog = true },
                onRemoveCoupon = {},
                onPlaceOrder = { _, _, _, _, _, _, _, _, _ -> showSignInDialog = true },
                onCancelOrder = { showSignInDialog = true },
                onMarkNotificationRead = {},
                onUpdatePhone = {},
                onSeedData = {},
                onAdminSaveProduct = { _, _ -> },
                onAdminDeleteProduct = {},
                onAdminSaveCategory = { _, _ -> },
                onAdminDeleteCategory = {},
                onAdminSaveBanner = { _, _ -> },
                onAdminDeleteBanner = {},
                onAdminSaveCoupon = { _, _ -> },
                onAdminDeleteCoupon = {},
                onAdminSaveAnnouncement = { _, _ -> },
                onAdminDeleteAnnouncement = {},
                onAdminUpdateOrder = { _, _, _, _ -> },
                onAdminUpdateSettings = {},
                onRequireSignIn = { showSignInDialog = true },
                onSignedOut = {}
            )
        }

        if (showSignInDialog && currentUser == null) {
            AlertDialog(
                onDismissRequest = {
                    showSignInDialog = false
                    pendingBuyNowAfterAuth = null
                    pendingCheckoutAfterAuth = false
                },
                title = { Text(if (isBn) "সাইন ইন করুন" else "Sign In Required") },
                text = {
                    GoogleSignInPromptCard(
                        titleBn = if (isBn) "NAHID Zone অ্যাকাউন্ট" else "NAHID Zone Account",
                        subtitleBn = if (isBn) "অর্ডার, ঠিকানা ও উইশলিস্টের জন্য Google দিয়ে সাইন ইন করুন।" else "Sign in with Google to continue checkout and save your orders.",
                        onAuthSuccess = { _ ->
                            showSignInDialog = false
                        }
                    )
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = {
                        showSignInDialog = false
                        pendingBuyNowAfterAuth = null
                        pendingCheckoutAfterAuth = false
                    }) {
                        Text(if (isBn) "পরে করব" else "Later")
                    }
                }
            )
        }
    }
}

@Composable
private fun NahidZoneShell(
    currentUser: FirebaseUser?,
    isOwner: Boolean,
    storeSettings: com.example.domain.model.StoreSettings,
    language: AppLanguage,
    currentTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    overlayStack: MutableList<OverlayRoute>,
    snackbarHostState: SnackbarHostState,
    categories: List<com.example.domain.model.Category>,
    categoriesState: UiState<List<com.example.domain.model.Category>>,
    bannersState: UiState<List<com.example.domain.model.Banner>>,
    productsState: UiState<List<Product>>,
    filteredProducts: List<Product>,
    announcements: List<com.example.domain.model.Announcement>,
    searchQuery: String,
    selectedCategoryId: String?,
    sortOption: com.example.ui.viewmodel.ProductSortOption,
    onlyInStock: Boolean,
    unifiedCart: List<UnifiedCartRow>,
    wishlistItems: List<com.example.domain.model.WishlistItem>,
    addresses: List<Address>,
    notifications: List<com.example.domain.model.UserNotification>,
    orders: List<com.example.domain.model.Order>,
    userProfile: com.example.domain.model.UserProfile?,
    buyNowItem: OrderItemSnapshot?,
    appliedCoupon: com.example.domain.model.Coupon?,
    isSubmittingOrder: Boolean,
    adminProducts: List<Product>,
    adminCategories: List<com.example.domain.model.Category>,
    adminBanners: List<com.example.domain.model.Banner>,
    adminCoupons: List<com.example.domain.model.Coupon>,
    adminAnnouncements: List<com.example.domain.model.Announcement>,
    adminOrdersState: UiState<List<com.example.domain.model.Order>>,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onSelectSort: (com.example.ui.viewmodel.ProductSortOption) -> Unit,
    onToggleInStock: (Boolean) -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleWishlist: (Product) -> Unit,
    onAddToCart: (Product, Long) -> Unit,
    onBuyNow: (Product, Long) -> Unit,
    onUpdateCartQty: (String, Long) -> Unit,
    onRemoveCartItem: (String) -> Unit,
    onCheckoutFromCart: () -> Unit,
    onSaveAddress: (Address, () -> Unit) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onApplyCoupon: (String, Double) -> Unit,
    onRemoveCoupon: () -> Unit,
    onPlaceOrder: (Address, Double, Double, Double, com.example.domain.model.PaymentMethod, String?, String?, String?, Boolean) -> Unit,
    onCancelOrder: (String) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onUpdatePhone: (String) -> Unit,
    onSeedData: () -> Unit,
    onAdminSaveProduct: (Product, () -> Unit) -> Unit,
    onAdminDeleteProduct: (String) -> Unit,
    onAdminSaveCategory: (com.example.domain.model.Category, () -> Unit) -> Unit,
    onAdminDeleteCategory: (String) -> Unit,
    onAdminSaveBanner: (com.example.domain.model.Banner, () -> Unit) -> Unit,
    onAdminDeleteBanner: (String) -> Unit,
    onAdminSaveCoupon: (com.example.domain.model.Coupon, () -> Unit) -> Unit,
    onAdminDeleteCoupon: (String) -> Unit,
    onAdminSaveAnnouncement: (com.example.domain.model.Announcement, () -> Unit) -> Unit,
    onAdminDeleteAnnouncement: (String) -> Unit,
    onAdminUpdateOrder: (com.example.domain.model.Order, com.example.domain.model.OrderStatus, com.example.domain.model.PaymentStatus, String?) -> Unit,
    onAdminUpdateSettings: (com.example.domain.model.StoreSettings) -> Unit,
    onRequireSignIn: () -> Unit,
    onSignedOut: () -> Unit
) {
    val isBn = language == AppLanguage.BN
    val topOverlay = overlayStack.lastOrNull()
    val wishlistedIds = remember(wishlistItems) { wishlistItems.map { it.productId }.toSet() }
    val cartCount = remember(unifiedCart) { unifiedCart.sumOf { it.quantity }.toInt() }
    val unreadNotificationsCount = remember(notifications) { notifications.count { !it.read } }

    BackHandler(enabled = overlayStack.isNotEmpty() || currentTab != MainTab.HOME) {
        if (overlayStack.isNotEmpty()) {
            overlayStack.removeAt(overlayStack.lastIndex)
        } else {
            onTabSelected(MainTab.HOME)
        }
    }

    if (storeSettings.maintenanceMode && !isOwner) {
        Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { inner ->
            Box(
                modifier = Modifier.fillMaxSize().padding(inner).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 420.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(72.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                        }
                    }
                    Text(
                        text = if (isBn) storeSettings.storeNameBn else storeSettings.storeNameEn,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = storeSettings.maintenanceMessageBn,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                    if (currentUser == null) {
                        Button(onClick = onRequireSignIn) {
                            Text(if (isBn) "মালিক সাইন ইন" else "Owner Sign In")
                        }
                    }
                }
            }
        }
        return
    }

    if (!storeSettings.guestBrowsingEnabled && currentUser == null) {
        Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { inner ->
            Box(modifier = Modifier.fillMaxSize().padding(inner), contentAlignment = Alignment.Center) {
                GoogleSignInPromptCard(
                    titleBn = if (isBn) "NAHID Zone-এ সাইন ইন করুন" else "Sign in to NAHID Zone",
                    subtitleBn = if (isBn) "স্টোরটি দেখতে অনুগ্রহ করে Google অ্যাকাউন্ট দিয়ে সাইন ইন করুন।" else "Please sign in with Google to access the store.",
                    onAuthSuccess = {}
                )
            }
        }
        return
    }

    val visibleTabs = remember(storeSettings.wishlistEnabled) {
        buildList {
            add(MainTab.HOME)
            add(MainTab.SEARCH)
            if (storeSettings.wishlistEnabled) add(MainTab.WISHLIST)
            add(MainTab.CART)
            add(MainTab.PROFILE)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (topOverlay == null && !useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        visibleTabs.forEach { tab ->
                            val selected = currentTab == tab
                            val label = when (tab) {
                                MainTab.HOME -> if (isBn) "হোম" else "Home"
                                MainTab.SEARCH -> if (isBn) "খুঁজুন" else "Explore"
                                MainTab.WISHLIST -> if (isBn) "পছন্দ" else "Wishlist"
                                MainTab.CART -> if (isBn) "কার্ট" else "Cart"
                                MainTab.PROFILE -> if (isBn) "প্রোফাইল" else "Profile"
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onTabSelected(tab) },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_tab_${tab.name}"),
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = selected,
                                        cartCount = cartCount
                                    )
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (topOverlay == null && useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        Spacer(modifier = Modifier.height(12.dp))
                        visibleTabs.forEach { tab ->
                            val selected = currentTab == tab
                            val label = when (tab) {
                                MainTab.HOME -> if (isBn) "হোম" else "Home"
                                MainTab.SEARCH -> if (isBn) "খুঁজুন" else "Explore"
                                MainTab.WISHLIST -> if (isBn) "পছন্দ" else "Wishlist"
                                MainTab.CART -> if (isBn) "কার্ট" else "Cart"
                                MainTab.PROFILE -> if (isBn) "প্রোফাইল" else "Profile"
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { onTabSelected(tab) },
                                label = { Text(label) },
                                icon = { TabIconWithBadge(tab, selected, cartCount) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (topOverlay) {
                        is OverlayRoute.ProductDetail -> {
                            val prod = topOverlay.product
                            ProductDetailScreen(
                                product = prod,
                                storeSettings = storeSettings,
                                language = language,
                                isWishlisted = wishlistedIds.contains(prod.id),
                                onBack = { overlayStack.removeAt(overlayStack.lastIndex) },
                                onToggleWishlist = { onToggleWishlist(prod) },
                                onAddToCart = { qty -> onAddToCart(prod, qty) },
                                onBuyNow = { qty -> onBuyNow(prod, qty) }
                            )
                        }
                        OverlayRoute.SavedAddresses -> {
                            SavedAddressesScreen(
                                addresses = addresses,
                                language = language,
                                onBack = { overlayStack.removeAt(overlayStack.lastIndex) },
                                onAddNew = { overlayStack.add(OverlayRoute.AddressEditor(null)) },
                                onEditAddress = { addr -> overlayStack.add(OverlayRoute.AddressEditor(addr)) },
                                onDeleteAddress = onDeleteAddress,
                                onSetDefault = { addr -> onSaveAddress(addr) {} }
                            )
                        }
                        is OverlayRoute.AddressEditor -> {
                            AddressEditorScreen(
                                initialAddress = topOverlay.initialAddress,
                                defaultName = userProfile?.displayName ?: currentUser?.displayName.orEmpty(),
                                language = language,
                                onBack = { overlayStack.removeAt(overlayStack.lastIndex) },
                                onSave = { addr ->
                                    onSaveAddress(addr) {
                                        overlayStack.removeAt(overlayStack.lastIndex)
                                    }
                                }
                            )
                        }
                        is OverlayRoute.Checkout -> {
                            val checkoutItems = if (topOverlay.fromBuyNow) {
                                listOfNotNull(buyNowItem)
                            } else {
                                unifiedCart.map {
                                    OrderItemSnapshot(
                                        productId = it.productId,
                                        titleBn = it.titleBn,
                                        titleEn = it.titleEn,
                                        price = it.price,
                                        quantity = it.quantity,
                                        imageUrl = it.imageUrl,
                                        presetDrawable = it.presetDrawable
                                    )
                                }
                            }
                            CheckoutScreen(
                                items = checkoutItems,
                                addresses = addresses,
                                storeSettings = storeSettings,
                                appliedCoupon = appliedCoupon,
                                isSubmitting = isSubmittingOrder,
                                language = language,
                                onBack = { overlayStack.removeAt(overlayStack.lastIndex) },
                                onAddAddress = { overlayStack.add(OverlayRoute.AddressEditor(null)) },
                                onApplyCoupon = onApplyCoupon,
                                onRemoveCoupon = onRemoveCoupon,
                                onPlaceOrder = { addr, sub, del, disc, method, sender, trx, notes ->
                                    onPlaceOrder(addr, sub, del, disc, method, sender, trx, notes, topOverlay.fromBuyNow)
                                }
                            )
                        }
                        OverlayRoute.Orders -> {
                            OrdersScreen(
                                orders = orders,
                                language = language,
                                onBack = { overlayStack.removeAt(overlayStack.lastIndex) },
                                onOrderClick = { ord -> overlayStack.add(OverlayRoute.OrderDetail(ord.id)) }
                            )
                        }
                        is OverlayRoute.OrderDetail -> {
                            val ord = orders.firstOrNull { it.id == topOverlay.orderId }
                            if (ord != null) {
                                OrderDetailScreen(
                                    order = ord,
                                    language = language,
                                    onBack = { overlayStack.removeAt(overlayStack.lastIndex) },
                                    onCancelOrder = onCancelOrder
                                )
                            } else {
                                overlayStack.removeAt(overlayStack.lastIndex)
                            }
                        }
                        OverlayRoute.Notifications -> {
                            NotificationsScreen(
                                currentUser = currentUser,
                                announcements = announcements,
                                notifications = notifications,
                                language = language,
                                onBack = { overlayStack.removeAt(overlayStack.lastIndex) },
                                onMarkRead = onMarkNotificationRead,
                                onAuthSuccess = {}
                            )
                        }
                        OverlayRoute.AdminDashboard -> {
                            AdminDashboardScreen(
                                isVerifiedOwner = isOwner,
                                language = language,
                                products = adminProducts,
                                categories = adminCategories,
                                banners = adminBanners,
                                coupons = adminCoupons,
                                announcements = adminAnnouncements,
                                ordersState = adminOrdersState,
                                onBack = { overlayStack.removeAt(overlayStack.lastIndex) },
                                onOpenMasterControl = { overlayStack.add(OverlayRoute.MasterControlPanel) },
                                onSeedStarterData = onSeedData,
                                onSaveProduct = onAdminSaveProduct,
                                onDeleteProduct = onAdminDeleteProduct,
                                onSaveCategory = onAdminSaveCategory,
                                onDeleteCategory = onAdminDeleteCategory,
                                onSaveBanner = onAdminSaveBanner,
                                onDeleteBanner = onAdminDeleteBanner,
                                onSaveCoupon = onAdminSaveCoupon,
                                onDeleteCoupon = onAdminDeleteCoupon,
                                onSaveAnnouncement = onAdminSaveAnnouncement,
                                onDeleteAnnouncement = onAdminDeleteAnnouncement,
                                onUpdateOrder = onAdminUpdateOrder
                            )
                        }
                        OverlayRoute.MasterControlPanel -> {
                            MasterControlPanelScreen(
                                isVerifiedOwner = isOwner,
                                initialSettings = storeSettings,
                                language = language,
                                onBack = { overlayStack.removeAt(overlayStack.lastIndex) },
                                onSaveSettings = onAdminUpdateSettings
                            )
                        }
                        null -> {
                            when (currentTab) {
                                MainTab.HOME -> {
                                    HomeScreen(
                                        storeSettings = storeSettings,
                                        language = language,
                                        categoriesState = categoriesState,
                                        bannersState = bannersState,
                                        productsState = productsState,
                                        filteredProducts = filteredProducts,
                                        announcements = announcements,
                                        selectedCategoryId = selectedCategoryId,
                                        sortOption = sortOption,
                                        wishlistedIds = wishlistedIds,
                                        cartCount = cartCount,
                                        unreadNotificationsCount = unreadNotificationsCount,
                                        isOwner = isOwner,
                                        onSearchClick = { onTabSelected(MainTab.SEARCH) },
                                        onCartClick = { onTabSelected(MainTab.CART) },
                                        onNotificationsClick = { overlayStack.add(OverlayRoute.Notifications) },
                                        onToggleLanguage = onToggleLanguage,
                                        onSelectCategory = onSelectCategory,
                                        onSelectSort = onSelectSort,
                                        onProductClick = { prod -> overlayStack.add(OverlayRoute.ProductDetail(prod)) },
                                        onToggleWishlist = onToggleWishlist,
                                        onAddToCart = { prod -> onAddToCart(prod, 1L) },
                                        onSeedCatalogForOwner = onSeedData,
                                        onOpenSignIn = onRequireSignIn
                                    )
                                }
                                MainTab.SEARCH -> {
                                    SearchScreen(
                                        query = searchQuery,
                                        categories = categories,
                                        selectedCategoryId = selectedCategoryId,
                                        sortOption = sortOption,
                                        onlyInStock = onlyInStock,
                                        products = filteredProducts,
                                        language = language,
                                        storeSettings = storeSettings,
                                        wishlistedIds = wishlistedIds,
                                        onQueryChange = onSearchQueryChange,
                                        onSelectCategory = onSelectCategory,
                                        onSelectSort = onSelectSort,
                                        onToggleInStock = onToggleInStock,
                                        onProductClick = { prod -> overlayStack.add(OverlayRoute.ProductDetail(prod)) },
                                        onToggleWishlist = onToggleWishlist,
                                        onAddToCart = { prod -> onAddToCart(prod, 1L) }
                                    )
                                }
                                MainTab.WISHLIST -> {
                                    WishlistScreen(
                                        currentUser = currentUser,
                                        wishlistItems = wishlistItems,
                                        products = (productsState as? UiState.Success)?.data.orEmpty(),
                                        language = language,
                                        onAuthSuccess = {},
                                        onProductClick = { prod -> overlayStack.add(OverlayRoute.ProductDetail(prod)) },
                                        onMoveToCart = { prod -> onAddToCart(prod, 1L) },
                                        onRemoveWishlist = onToggleWishlist,
                                        onBrowseProducts = { onTabSelected(MainTab.HOME) }
                                    )
                                }
                                MainTab.CART -> {
                                    CartScreen(
                                        items = unifiedCart,
                                        storeSettings = storeSettings,
                                        language = language,
                                        isSignedIn = currentUser != null,
                                        onUpdateQuantity = onUpdateCartQty,
                                        onRemoveItem = onRemoveCartItem,
                                        onCheckoutClick = onCheckoutFromCart,
                                        onBrowseProducts = { onTabSelected(MainTab.HOME) }
                                    )
                                }
                                MainTab.PROFILE -> {
                                    ProfileScreen(
                                        currentUser = currentUser,
                                        userProfile = userProfile,
                                        storeSettings = storeSettings,
                                        language = language,
                                        isOwner = isOwner,
                                        ordersCount = orders.size,
                                        addressesCount = addresses.size,
                                        wishlistCount = wishlistItems.size,
                                        unreadNotificationsCount = unreadNotificationsCount,
                                        onAuthSuccess = {},
                                        onUpdatePhone = onUpdatePhone,
                                        onToggleLanguage = onToggleLanguage,
                                        onOpenAddresses = { overlayStack.add(OverlayRoute.SavedAddresses) },
                                        onOpenOrders = { overlayStack.add(OverlayRoute.Orders) },
                                        onOpenWishlist = { onTabSelected(MainTab.WISHLIST) },
                                        onOpenNotifications = { overlayStack.add(OverlayRoute.Notifications) },
                                        onOpenAdminDashboard = { overlayStack.add(OverlayRoute.AdminDashboard) },
                                        onOpenMasterControl = { overlayStack.add(OverlayRoute.MasterControlPanel) },
                                        onSignedOut = onSignedOut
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

@Composable
private fun TabIconWithBadge(
    tab: MainTab,
    selected: Boolean,
    cartCount: Int
) {
    val icon = when (tab) {
        MainTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        MainTab.SEARCH -> if (selected) Icons.Filled.Search else Icons.Outlined.Search
        MainTab.WISHLIST -> if (selected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder
        MainTab.CART -> if (selected) Icons.Filled.ShoppingCart else Icons.Outlined.ShoppingCart
        MainTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
    }
    if (tab == MainTab.CART && cartCount > 0) {
        BadgedBox(badge = { Badge { Text("$cartCount") } }) {
            Icon(icon, contentDescription = null)
        }
    } else {
        Icon(icon, contentDescription = null)
    }
}

