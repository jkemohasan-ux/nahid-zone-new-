package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.Announcement
import com.example.domain.model.AppLanguage
import com.example.domain.model.Banner
import com.example.domain.model.Category
import com.example.domain.model.Coupon
import com.example.domain.model.Order
import com.example.domain.model.OrderStatus
import com.example.domain.model.PaymentMethod
import com.example.domain.model.PaymentStatus
import com.example.domain.model.Product
import com.example.domain.model.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StoreMediaImage
import com.example.ui.components.compressImageUriToDataUrl
import com.example.ui.components.formatBdt
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    isVerifiedOwner: Boolean,
    language: AppLanguage,
    products: List<Product>,
    categories: List<Category>,
    banners: List<Banner>,
    coupons: List<Coupon>,
    announcements: List<Announcement>,
    ordersState: UiState<List<Order>>,
    onBack: () -> Unit,
    onOpenMasterControl: () -> Unit,
    onSeedStarterData: () -> Unit,
    onSaveProduct: (Product, () -> Unit) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onSaveCategory: (Category, () -> Unit) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveBanner: (Banner, () -> Unit) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onSaveCoupon: (Coupon, () -> Unit) -> Unit,
    onDeleteCoupon: (String) -> Unit,
    onSaveAnnouncement: (Announcement, () -> Unit) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onUpdateOrder: (Order, OrderStatus, PaymentStatus, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BN
    if (!isVerifiedOwner) {
        Scaffold(modifier = modifier.fillMaxSize()) { inner ->
            Box(modifier = Modifier.fillMaxSize().padding(inner), contentAlignment = Alignment.Center) {
                EmptyStateView(
                    icon = Icons.Filled.Inventory2,
                    title = if (isBn) "অ্যাক্সেস অনুমোদিত নয়" else "Access Denied",
                    subtitle = if (isBn) "শুধুমাত্র ভেরিফায়েড স্টোর মালিক অ্যাডমিন ড্যাশবোর্ড ব্যবহার করতে পারবেন।"
                    else "Only the verified store owner can access the Admin Dashboard.",
                    actionLabel = if (isBn) "ফিরে যান" else "Go Back",
                    onAction = onBack
                )
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showProductDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var editingBanner by remember { mutableStateOf<Banner?>(null) }
    var showBannerDialog by remember { mutableStateOf(false) }
    var editingCoupon by remember { mutableStateOf<Coupon?>(null) }
    var showCouponDialog by remember { mutableStateOf(false) }
    var editingAnnouncement by remember { mutableStateOf<Announcement?>(null) }
    var showAnnouncementDialog by remember { mutableStateOf(false) }
    var managingOrder by remember { mutableStateOf<Order?>(null) }

    val orders = (ordersState as? UiState.Success)?.data.orEmpty()
    val tabs = if (isBn) {
        listOf("সংক্ষিপ্ত", "পণ্য (${products.size})", "ক্যাটাগরি", "অর্ডার (${orders.size})", "মার্কেটিং")
    } else {
        listOf("Overview", "Products (${products.size})", "Categories", "Orders (${orders.size})", "Marketing")
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (isBn) "ফিরে যান" else "Back")
                        }
                        Text(
                            text = if (isBn) "অ্যাডমিন ড্যাশবোর্ড" else "Admin Dashboard",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onOpenMasterControl,
                            modifier = Modifier.testTag("admin_master_control_button")
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isBn) "মাস্টার কন্ট্রোল" else "Master")
                        }
                    }
                    PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                text = { Text(title, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            when (selectedTab) {
                1 -> FloatingActionButton(
                    onClick = {
                        editingProduct = Product(
                            categoryId = categories.firstOrNull()?.id.orEmpty(),
                            categoryNameBn = categories.firstOrNull()?.nameBn.orEmpty(),
                            presetDrawable = "product_electronics",
                            stock = 10L
                        )
                        showProductDialog = true
                    },
                    modifier = Modifier.testTag("admin_add_product_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = if (isBn) "নতুন পণ্য" else "Add Product")
                }
                2 -> FloatingActionButton(
                    onClick = {
                        editingCategory = Category(sortOrder = (categories.size + 1).toLong())
                        showCategoryDialog = true
                    },
                    modifier = Modifier.testTag("admin_add_category_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = if (isBn) "নতুন ক্যাটাগরি" else "Add Category")
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (selectedTab) {
                0 -> AdminOverviewTab(
                    isBn = isBn,
                    products = products,
                    categories = categories,
                    orders = orders,
                    onSeedStarterData = onSeedStarterData,
                    onOpenMasterControl = onOpenMasterControl
                )
                1 -> AdminProductsTab(
                    isBn = isBn,
                    products = products,
                    onEdit = {
                        editingProduct = it
                        showProductDialog = true
                    },
                    onDelete = onDeleteProduct
                )
                2 -> AdminCategoriesTab(
                    isBn = isBn,
                    categories = categories,
                    onEdit = {
                        editingCategory = it
                        showCategoryDialog = true
                    },
                    onDelete = onDeleteCategory
                )
                3 -> AdminOrdersTab(
                    isBn = isBn,
                    ordersState = ordersState,
                    onManageOrder = { managingOrder = it }
                )
                4 -> AdminMarketingTab(
                    isBn = isBn,
                    banners = banners,
                    coupons = coupons,
                    announcements = announcements,
                    onAddBanner = {
                        editingBanner = Banner(presetDrawable = "banner_mega_sale", sortOrder = (banners.size + 1).toLong())
                        showBannerDialog = true
                    },
                    onEditBanner = {
                        editingBanner = it
                        showBannerDialog = true
                    },
                    onDeleteBanner = onDeleteBanner,
                    onAddCoupon = {
                        editingCoupon = Coupon(discountType = "PERCENT", discountValue = 10.0, minOrderAmount = 500.0, maxDiscount = 300.0)
                        showCouponDialog = true
                    },
                    onEditCoupon = {
                        editingCoupon = it
                        showCouponDialog = true
                    },
                    onDeleteCoupon = onDeleteCoupon,
                    onAddAnnouncement = {
                        editingAnnouncement = Announcement()
                        showAnnouncementDialog = true
                    },
                    onDeleteAnnouncement = onDeleteAnnouncement
                )
            }
        }
    }

    if (showProductDialog && editingProduct != null) {
        ProductEditorDialog(
            initial = editingProduct!!,
            categories = categories,
            isBn = isBn,
            onDismiss = { showProductDialog = false },
            onSave = { product ->
                onSaveProduct(product) { showProductDialog = false }
            }
        )
    }

    if (showCategoryDialog && editingCategory != null) {
        CategoryEditorDialog(
            initial = editingCategory!!,
            isBn = isBn,
            onDismiss = { showCategoryDialog = false },
            onSave = { cat -> onSaveCategory(cat) { showCategoryDialog = false } }
        )
    }

    if (showBannerDialog && editingBanner != null) {
        BannerEditorDialog(
            initial = editingBanner!!,
            categories = categories,
            isBn = isBn,
            onDismiss = { showBannerDialog = false },
            onSave = { banner -> onSaveBanner(banner) { showBannerDialog = false } }
        )
    }

    if (showCouponDialog && editingCoupon != null) {
        CouponEditorDialog(
            initial = editingCoupon!!,
            isBn = isBn,
            onDismiss = { showCouponDialog = false },
            onSave = { coupon -> onSaveCoupon(coupon) { showCouponDialog = false } }
        )
    }

    if (showAnnouncementDialog && editingAnnouncement != null) {
        AnnouncementEditorDialog(
            initial = editingAnnouncement!!,
            isBn = isBn,
            onDismiss = { showAnnouncementDialog = false },
            onSave = { ann -> onSaveAnnouncement(ann) { showAnnouncementDialog = false } }
        )
    }

    if (managingOrder != null) {
        AdminOrderManageDialog(
            order = managingOrder!!,
            isBn = isBn,
            onDismiss = { managingOrder = null },
            onSave = { status, payStatus, note ->
                onUpdateOrder(managingOrder!!, status, payStatus, note)
                managingOrder = null
            }
        )
    }
}

@Composable
private fun AdminOverviewTab(
    isBn: Boolean,
    products: List<Product>,
    categories: List<Category>,
    orders: List<Order>,
    onSeedStarterData: () -> Unit,
    onOpenMasterControl: () -> Unit
) {
    val totalRevenue = orders.filter { OrderStatus.fromRaw(it.orderStatus) != OrderStatus.CANCELLED }.sumOf { it.totalAmount }
    val pendingOrders = orders.count { OrderStatus.fromRaw(it.orderStatus) == OrderStatus.PENDING }
    val pendingMfs = orders.count { PaymentStatus.fromRaw(it.paymentStatus) == PaymentStatus.PENDING_VERIFICATION }
    val lowStock = products.count { it.stock <= 5L }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminMetricCard(
                    title = if (isBn) "মোট বিক্রি" else "Revenue",
                    value = formatBdt(totalRevenue),
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    title = if (isBn) "মোট অর্ডার" else "Total Orders",
                    value = "${orders.size}",
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminMetricCard(
                    title = if (isBn) "নতুন অর্ডার" else "Pending Orders",
                    value = "$pendingOrders",
                    accent = WarningAmber,
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    title = if (isBn) "MFS যাচাই বাকি" else "MFS To Verify",
                    value = "$pendingMfs",
                    accent = ErrorRed,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminMetricCard(
                    title = if (isBn) "মোট পণ্য / ক্যাটাগরি" else "Products / Categories",
                    value = "${products.size} / ${categories.size}",
                    accent = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    title = if (isBn) "কম স্টক (≤৫)" else "Low Stock (≤5)",
                    value = "$lowStock",
                    accent = WarningAmber,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isBn) "দ্রুত অ্যাকশন" else "Quick Actions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = onOpenMasterControl,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isBn) "মাস্টার কন্ট্রোল প্যানেল (থিম, চার্জ ও সেটিংস)" else "Open Master Control Panel")
                    }
                    OutlinedButton(
                        onClick = onSeedStarterData,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_seed_data_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isBn) "স্টার্টার ক্যাটালগ ও সেটিংস লোড/রিসেট করুন" else "Load / Reset Starter Catalog")
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMetricCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = accent)
        }
    }
}

@Composable
private fun AdminProductsTab(
    isBn: Boolean,
    products: List<Product>,
    onEdit: (Product) -> Unit,
    onDelete: (String) -> Unit
) {
    if (products.isEmpty()) {
        EmptyStateView(
            icon = Icons.Filled.Inventory2,
            title = if (isBn) "কোনো পণ্য নেই" else "No products yet",
            subtitle = if (isBn) "নিচের + বাটনে চাপ দিয়ে প্রথম পণ্য যোগ করুন।" else "Tap + to add your first product."
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(products, key = { it.id }) { product ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StoreMediaImage(
                            imageUrl = product.imageUrl,
                            presetDrawable = product.presetDrawable,
                            contentDescription = product.titleBn,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (isBn) product.titleBn else product.titleEn,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatBdt(product.price)} • ${if (isBn) "স্টক" else "Stock"}: ${product.stock} • ${if (product.active) "সক্রিয়" else "নিষ্ক্রিয়"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (product.stock <= 5L) ErrorRed else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onEdit(product) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "সম্পাদনা")
                        }
                        IconButton(onClick = { onDelete(product.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "মুছুন", tint = ErrorRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCategoriesTab(
    isBn: Boolean,
    categories: List<Category>,
    onEdit: (Category) -> Unit,
    onDelete: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(categories, key = { it.id }) { cat ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Category, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${cat.nameBn} (${cat.nameEn})", fontWeight = FontWeight.Bold)
                        Text(
                            text = "${if (isBn) "ক্রম" else "Order"}: ${cat.sortOrder} • ${if (cat.active) "সক্রিয়" else "বন্ধ"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onEdit(cat) }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { onDelete(cat.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = ErrorRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminOrdersTab(
    isBn: Boolean,
    ordersState: UiState<List<Order>>,
    onManageOrder: (Order) -> Unit
) {
    var statusFilter by remember { mutableStateOf<OrderStatus?>(null) }

    when (ordersState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        is UiState.Error -> EmptyStateView(
            icon = Icons.Filled.ReceiptLong,
            title = if (isBn) "অর্ডার লোড করা যায়নি" else "Failed to load orders",
            subtitle = ordersState.message
        )
        is UiState.Success -> {
            val filtered = ordersState.data.filter {
                statusFilter == null || OrderStatus.fromRaw(it.orderStatus) == statusFilter
            }
            Column(modifier = Modifier.fillMaxSize()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = statusFilter == null,
                            onClick = { statusFilter = null },
                            label = { Text(if (isBn) "সব (${ordersState.data.size})" else "All") }
                        )
                    }
                    items(OrderStatus.entries) { status ->
                        FilterChip(
                            selected = statusFilter == status,
                            onClick = { statusFilter = status },
                            label = { Text(if (isBn) status.bn else status.en) }
                        )
                    }
                }
                if (filtered.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Filled.ReceiptLong,
                        title = if (isBn) "কোনো অর্ডার নেই" else "No matching orders",
                        subtitle = if (isBn) "কাস্টমাররা অর্ডার করলে এখানে দেখতে পাবেন।" else "Customer orders will appear here."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { order ->
                            val status = OrderStatus.fromRaw(order.orderStatus)
                            val payStatus = PaymentStatus.fromRaw(order.paymentStatus)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onManageOrder(order) },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(order.orderNumber, fontWeight = FontWeight.Bold)
                                        Text(
                                            formatBdt(order.totalAmount),
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text("${order.customerName} • ${order.customerPhone}", style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        "${status.bn} • ${PaymentMethod.fromRaw(order.paymentMethod).bn} (${payStatus.bn})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (payStatus == PaymentStatus.PENDING_VERIFICATION) ErrorRed else MaterialTheme.colorScheme.primary
                                    )
                                    if (!order.mfsTrxId.isNullOrBlank()) {
                                        Text(
                                            "TrxID: ${order.mfsTrxId} • Sender: ${order.mfsSenderNumber ?: "-"}",
                                            style = MaterialTheme.typography.bodySmall,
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
    }
}

@Composable
private fun AdminMarketingTab(
    isBn: Boolean,
    banners: List<Banner>,
    coupons: List<Coupon>,
    announcements: List<Announcement>,
    onAddBanner: () -> Unit,
    onEditBanner: (Banner) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onAddCoupon: () -> Unit,
    onEditCoupon: (Coupon) -> Unit,
    onDeleteCoupon: (String) -> Unit,
    onAddAnnouncement: () -> Unit,
    onDeleteAnnouncement: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Banners Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isBn) "হোম ব্যানার (${banners.size})" else "Banners", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = onAddBanner) { Text(if (isBn) "+ নতুন ব্যানার" else "+ Add Banner") }
            }
        }
        items(banners, key = { "b_${it.id}" }) { banner ->
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(banner.titleBn, fontWeight = FontWeight.Bold)
                        Text(banner.subtitleBn, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                    }
                    IconButton(onClick = { onEditBanner(banner) }) { Icon(Icons.Filled.Edit, contentDescription = "Edit") }
                    IconButton(onClick = { onDeleteBanner(banner.id) }) { Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = ErrorRed) }
                }
            }
        }

        // Coupons Section
        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isBn) "কুপন কোড (${coupons.size})" else "Coupons", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = onAddCoupon) { Text(if (isBn) "+ নতুন কুপন" else "+ Add Coupon") }
            }
        }
        items(coupons, key = { "c_${it.id}" }) { coupon ->
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${coupon.code} (${if (coupon.active) "সক্রিয়" else "বন্ধ"})", fontWeight = FontWeight.Bold)
                        Text(coupon.titleBn, style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { onEditCoupon(coupon) }) { Icon(Icons.Filled.Edit, contentDescription = "Edit") }
                    IconButton(onClick = { onDeleteCoupon(coupon.id) }) { Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = ErrorRed) }
                }
            }
        }

        // Broadcast Notifications Section
        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isBn) "নোটিফিকেশন / ঘোষণা (${announcements.size})" else "Announcements", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = onAddAnnouncement) { Text(if (isBn) "+ ঘোষণা পাঠান" else "+ Send") }
            }
        }
        items(announcements, key = { "a_${it.id}" }) { ann ->
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ann.titleBn, fontWeight = FontWeight.Bold)
                        Text(ann.bodyBn, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                    }
                    IconButton(onClick = { onDeleteAnnouncement(ann.id) }) { Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = ErrorRed) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductEditorDialog(
    initial: Product,
    categories: List<Category>,
    isBn: Boolean,
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit
) {
    val context = LocalContext.current
    var titleBn by remember { mutableStateOf(initial.titleBn) }
    var titleEn by remember { mutableStateOf(initial.titleEn) }
    var descBn by remember { mutableStateOf(initial.descriptionBn) }
    var priceText by remember { mutableStateOf(if (initial.price > 0) initial.price.toInt().toString() else "") }
    var originalPriceText by remember { mutableStateOf(if (initial.originalPrice > 0) initial.originalPrice.toInt().toString() else "") }
    var stockText by remember { mutableStateOf(initial.stock.toString()) }
    var imageUrl by remember { mutableStateOf(initial.imageUrl.orEmpty()) }
    var presetDrawable by remember { mutableStateOf(initial.presetDrawable ?: "product_electronics") }
    var selectedCategory by remember {
        mutableStateOf(categories.firstOrNull { it.id == initial.categoryId } ?: categories.firstOrNull())
    }
    var catExpanded by remember { mutableStateOf(false) }
    var active by remember { mutableStateOf(initial.active) }
    var featured by remember { mutableStateOf(initial.featured) }
    var flashDeal by remember { mutableStateOf(initial.flashDeal) }
    var error by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val encoded = compressImageUriToDataUrl(context, uri, maxDim = 340)
            if (encoded != null && encoded.length <= 39000) {
                imageUrl = encoded
            } else {
                error = "ছবি আকার বড় হয়ে গেছে; ছোট ছবি বা HTTPS লিংক ব্যবহার করুন।"
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) (if (isBn) "নতুন পণ্য যোগ" else "Add Product") else (if (isBn) "পণ্য সম্পাদনা" else "Edit Product")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!error.isNullOrBlank()) {
                    Text(error!!, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text("পণ্যের নাম (বাংলা) *") }, singleLine = true)
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Product Name (English) *") }, singleLine = true)
                OutlinedTextField(value = descBn, onValueChange = { descBn = it }, label = { Text("বিবরণ *") }, minLines = 2)

                if (categories.isNotEmpty()) {
                    ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }) {
                        OutlinedTextField(
                            value = selectedCategory?.nameBn ?: "ক্যাটাগরি বাছাই",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("ক্যাটাগরি") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text("${cat.nameBn} (${cat.nameEn})") },
                                    onClick = {
                                        selectedCategory = cat
                                        catExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = priceText, onValueChange = { priceText = it.filter(Char::isDigit) }, label = { Text("মূল্য (৳)*") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = originalPriceText, onValueChange = { originalPriceText = it.filter(Char::isDigit) }, label = { Text("আগের দাম") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = stockText, onValueChange = { stockText = it.filter(Char::isDigit) }, label = { Text("স্টক সংখ্যা") }, singleLine = true)

                OutlinedButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isBn) "গ্যালারি থেকে ছবি বাছাই (Photo Picker)" else "Pick Image")
                }
                OutlinedTextField(
                    value = if (imageUrl.startsWith("data:image/")) "(গ্যালারি ছবি সংযুক্ত)" else imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("অথবা ছবির HTTPS URL") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("product_electronics" to "Electronics", "product_fashion" to "Fashion").forEach { (key, label) ->
                        FilterChip(
                            selected = presetDrawable == key,
                            onClick = { presetDrawable = key },
                            label = { Text(label) }
                        )
                    }
                }
                SwitchRow("সক্রিয় (Active)", active) { active = it }
                SwitchRow("ফিচার্ড (Featured)", featured) { featured = it }
                SwitchRow("ফ্ল্যাশ ডিল (Flash Deal)", flashDeal) { flashDeal = it }
            }
        },
        confirmButton = {
            Button(onClick = {
                val p = priceText.toDoubleOrNull() ?: 0.0
                val op = originalPriceText.toDoubleOrNull()?.coerceAtLeast(p) ?: p
                val st = stockText.toLongOrNull() ?: 0L
                val cat = selectedCategory
                when {
                    titleBn.isBlank() || titleEn.isBlank() || descBn.isBlank() -> error = "নাম ও বিবরণ পূরণ করুন"
                    p <= 0.0 -> error = "সঠিক মূল্য দিন"
                    cat == null -> error = "আগে একটি ক্যাটাগরি তৈরি করুন"
                    else -> {
                        onSave(
                            initial.copy(
                                titleBn = titleBn.trim(),
                                titleEn = titleEn.trim(),
                                descriptionBn = descBn.trim(),
                                categoryId = cat.id,
                                categoryNameBn = cat.nameBn,
                                price = p,
                                originalPrice = op,
                                stock = st,
                                imageUrl = imageUrl.takeIf { it.isNotBlank() && !it.startsWith("(গ্যালারি") },
                                presetDrawable = presetDrawable,
                                active = active,
                                featured = featured,
                                flashDeal = flashDeal
                            )
                        )
                    }
                }
            }) {
                Text(if (isBn) "সংরক্ষণ" else "Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (isBn) "বাতিল" else "Cancel") } }
    )
}

@Composable
private fun CategoryEditorDialog(
    initial: Category,
    isBn: Boolean,
    onDismiss: () -> Unit,
    onSave: (Category) -> Unit
) {
    var nameBn by remember { mutableStateOf(initial.nameBn) }
    var nameEn by remember { mutableStateOf(initial.nameEn) }
    var iconKey by remember { mutableStateOf(initial.iconKey) }
    var sortText by remember { mutableStateOf(initial.sortOrder.toString()) }
    var active by remember { mutableStateOf(initial.active) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "নতুন ক্যাটাগরি" else "ক্যাটাগরি সম্পাদনা") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = nameBn, onValueChange = { nameBn = it }, label = { Text("বাংলা নাম *") }, singleLine = true)
                OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("English Name *") }, singleLine = true)
                OutlinedTextField(value = iconKey, onValueChange = { iconKey = it }, label = { Text("Icon Key (headphones/checkroom/watch/home/spa)") }, singleLine = true)
                OutlinedTextField(value = sortText, onValueChange = { sortText = it.filter(Char::isDigit) }, label = { Text("ক্রম (Sort Order)") }, singleLine = true)
                SwitchRow("সক্রিয়", active) { active = it }
            }
        },
        confirmButton = {
            Button(
                enabled = nameBn.isNotBlank() && nameEn.isNotBlank(),
                onClick = {
                    onSave(
                        initial.copy(
                            nameBn = nameBn.trim(),
                            nameEn = nameEn.trim(),
                            iconKey = iconKey.ifBlank { "category" },
                            sortOrder = sortText.toLongOrNull() ?: 0L,
                            active = active
                        )
                    )
                }
            ) { Text(if (isBn) "সংরক্ষণ" else "Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (isBn) "বাতিল" else "Cancel") } }
    )
}

@Composable
private fun BannerEditorDialog(
    initial: Banner,
    categories: List<Category>,
    isBn: Boolean,
    onDismiss: () -> Unit,
    onSave: (Banner) -> Unit
) {
    var titleBn by remember { mutableStateOf(initial.titleBn) }
    var titleEn by remember { mutableStateOf(initial.titleEn) }
    var subtitleBn by remember { mutableStateOf(initial.subtitleBn) }
    var ctaBn by remember { mutableStateOf(initial.ctaTextBn) }
    var imageUrl by remember { mutableStateOf(initial.imageUrl.orEmpty()) }
    var preset by remember { mutableStateOf(initial.presetDrawable ?: "banner_mega_sale") }
    var active by remember { mutableStateOf(initial.active) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "নতুন ব্যানার" else "ব্যানার সম্পাদনা") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text("শিরোনাম (বাংলা) *") }, singleLine = true)
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (English) *") }, singleLine = true)
                OutlinedTextField(value = subtitleBn, onValueChange = { subtitleBn = it }, label = { Text("সাবটাইটেল (বাংলা) *") })
                OutlinedTextField(value = ctaBn, onValueChange = { ctaBn = it }, label = { Text("বাটন টেক্সট") }, singleLine = true)
                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("ছবির URL (ঐচ্ছিক)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("banner_mega_sale" to "Mega Sale", "banner_fashion" to "Fashion").forEach { (k, l) ->
                        FilterChip(selected = preset == k, onClick = { preset = k }, label = { Text(l) })
                    }
                }
                SwitchRow("সক্রিয়", active) { active = it }
            }
        },
        confirmButton = {
            Button(
                enabled = titleBn.isNotBlank() && titleEn.isNotBlank() && subtitleBn.isNotBlank(),
                onClick = {
                    onSave(
                        initial.copy(
                            titleBn = titleBn,
                            titleEn = titleEn,
                            subtitleBn = subtitleBn,
                            ctaTextBn = ctaBn.ifBlank { "এখনই কিনুন" },
                            imageUrl = imageUrl.ifBlank { null },
                            presetDrawable = preset,
                            targetCategoryId = initial.targetCategoryId ?: categories.firstOrNull()?.id,
                            active = active
                        )
                    )
                }
            ) { Text(if (isBn) "সংরক্ষণ" else "Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (isBn) "বাতিল" else "Cancel") } }
    )
}

@Composable
private fun CouponEditorDialog(
    initial: Coupon,
    isBn: Boolean,
    onDismiss: () -> Unit,
    onSave: (Coupon) -> Unit
) {
    var code by remember { mutableStateOf(initial.code) }
    var titleBn by remember { mutableStateOf(initial.titleBn) }
    var discountType by remember { mutableStateOf(initial.discountType) }
    var valueText by remember { mutableStateOf(if (initial.discountValue > 0) initial.discountValue.toInt().toString() else "") }
    var minOrderText by remember { mutableStateOf(initial.minOrderAmount.toInt().toString()) }
    var maxDiscountText by remember { mutableStateOf(initial.maxDiscount.toInt().toString()) }
    var active by remember { mutableStateOf(initial.active) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("কুপন সেটিংস") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = code, onValueChange = { code = it.uppercase() }, label = { Text("কুপন কোড (ইংরেজি)*") }, singleLine = true)
                OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text("বিবরণ (বাংলা)*") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = discountType == "PERCENT", onClick = { discountType = "PERCENT" }, label = { Text("শতাংশ (%)") })
                    FilterChip(selected = discountType == "FIXED", onClick = { discountType = "FIXED" }, label = { Text("নির্দিষ্ট (৳)") })
                }
                OutlinedTextField(value = valueText, onValueChange = { valueText = it.filter(Char::isDigit) }, label = { Text("ছাড়ের পরিমাণ *") }, singleLine = true)
                OutlinedTextField(value = minOrderText, onValueChange = { minOrderText = it.filter(Char::isDigit) }, label = { Text("ন্যূনতম অর্ডার (৳)") }, singleLine = true)
                OutlinedTextField(value = maxDiscountText, onValueChange = { maxDiscountText = it.filter(Char::isDigit) }, label = { Text("সর্বোচ্চ ছাড় (৳)") }, singleLine = true)
                SwitchRow("সক্রিয়", active) { active = it }
            }
        },
        confirmButton = {
            Button(
                enabled = code.isNotBlank() && titleBn.isNotBlank() && (valueText.toDoubleOrNull() ?: 0.0) > 0.0,
                onClick = {
                    onSave(
                        initial.copy(
                            code = code.trim().uppercase(),
                            titleBn = titleBn.trim(),
                            discountType = discountType,
                            discountValue = valueText.toDoubleOrNull() ?: 10.0,
                            minOrderAmount = minOrderText.toDoubleOrNull() ?: 0.0,
                            maxDiscount = maxDiscountText.toDoubleOrNull() ?: 0.0,
                            active = active
                        )
                    )
                }
            ) { Text(if (isBn) "সংরক্ষণ" else "Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (isBn) "বাতিল" else "Cancel") } }
    )
}

@Composable
private fun AnnouncementEditorDialog(
    initial: Announcement,
    isBn: Boolean,
    onDismiss: () -> Unit,
    onSave: (Announcement) -> Unit
) {
    var titleBn by remember { mutableStateOf(initial.titleBn) }
    var bodyBn by remember { mutableStateOf(initial.bodyBn) }
    var type by remember { mutableStateOf(initial.type) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("সকল গ্রাহককে নোটিফিকেশন পাঠান") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text("শিরোনাম *") }, singleLine = true)
                OutlinedTextField(value = bodyBn, onValueChange = { bodyBn = it }, label = { Text("বার্তা *") }, minLines = 2)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("PROMO", "INFO", "DELIVERY").forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = titleBn.isNotBlank() && bodyBn.isNotBlank(),
                onClick = { onSave(initial.copy(titleBn = titleBn, bodyBn = bodyBn, type = type, active = true)) }
            ) { Text(if (isBn) "পাঠান" else "Send") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (isBn) "বাতিল" else "Cancel") } }
    )
}

@Composable
private fun AdminOrderManageDialog(
    order: Order,
    isBn: Boolean,
    onDismiss: () -> Unit,
    onSave: (OrderStatus, PaymentStatus, String?) -> Unit
) {
    var orderStatus by remember { mutableStateOf(OrderStatus.fromRaw(order.orderStatus)) }
    var paymentStatus by remember { mutableStateOf(PaymentStatus.fromRaw(order.paymentStatus)) }
    var adminNote by remember { mutableStateOf(order.adminNote.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${order.orderNumber} পরিচালনা") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("${order.customerName} (${order.customerPhone}) • ${formatBdt(order.totalAmount)}", fontWeight = FontWeight.Bold)
                Text("${order.address.streetOrVillage}, ${order.address.upazilaBn}, ${order.address.districtBn}", style = MaterialTheme.typography.bodySmall)
                if (!order.mfsTrxId.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("${PaymentMethod.fromRaw(order.paymentMethod).bn} বিবরণ:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                            Text("প্রেরক: ${order.mfsSenderNumber ?: "-"}", style = MaterialTheme.typography.bodySmall)
                            Text("TrxID: ${order.mfsTrxId}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text("অর্ডার স্ট্যাটাস:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                OrderStatus.entries.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        pair.forEach { st ->
                            FilterChip(
                                selected = orderStatus == st,
                                onClick = { orderStatus = st },
                                label = { Text(st.bn, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                Text("পেমেন্ট স্ট্যাটাস:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                PaymentStatus.entries.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        pair.forEach { ps ->
                            FilterChip(
                                selected = paymentStatus == ps,
                                onClick = { paymentStatus = ps },
                                label = { Text(ps.bn, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = adminNote,
                    onValueChange = { adminNote = it },
                    label = { Text("অ্যাডমিন নোট (গ্রাহক দেখতে পাবে)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(orderStatus, paymentStatus, adminNote.takeIf { it.isNotBlank() }) }) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isBn) "আপডেট করুন" else "Update")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (isBn) "বন্ধ" else "Close") } }
    )
}

@Composable
fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
