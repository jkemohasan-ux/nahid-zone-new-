package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SupportAgent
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.AccountDeletionRequest
import com.example.domain.model.Announcement
import com.example.domain.model.AppLanguage
import com.example.domain.model.Banner
import com.example.domain.model.Category
import com.example.domain.model.Coupon
import com.example.domain.model.DeletionRequestStatus
import com.example.domain.model.HelpArticle
import com.example.domain.model.HelpCategory
import com.example.domain.model.Order
import com.example.domain.model.OrderStatus
import com.example.domain.model.PaymentMethod
import com.example.domain.model.PaymentStatus
import com.example.domain.model.PolicyKey
import com.example.domain.model.Product
import com.example.domain.model.StorePolicyDoc
import com.example.domain.model.SupportCategory
import com.example.domain.model.SupportTicket
import com.example.domain.model.SupportTicketStatus
import com.example.domain.model.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StoreMediaImage
import com.example.ui.components.formatBdt
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.launch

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
    ticketsState: UiState<List<SupportTicket>> = UiState.Success(emptyList()),
    helpArticles: List<HelpArticle> = emptyList(),
    policies: List<StorePolicyDoc> = emptyList(),
    deletionRequestsState: UiState<List<AccountDeletionRequest>> = UiState.Success(emptyList()),
    onBack: () -> Unit,
    onOpenMasterControl: () -> Unit,
    onSeedStarterData: () -> Unit,
    onSeedHelpAndPolicies: () -> Unit = {},
    onUploadImage: suspend (String, String, Uri) -> Result<String>,
    onRetryOrders: () -> Unit = {},
    onRetryTickets: () -> Unit = {},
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
    onUpdateSupportTicket: (SupportTicket, SupportTicketStatus, String?) -> Unit = { _, _, _ -> },
    onSendDirectNotification: (userId: String, titleBn: String, bodyBn: String, orderId: String?, notificationType: String, onSuccess: () -> Unit) -> Unit = { _, _, _, _, _, _ -> },
    onSaveHelpArticle: (HelpArticle, () -> Unit) -> Unit = { _, _ -> },
    onDeleteHelpArticle: (String) -> Unit = {},
    onSavePolicy: (StorePolicyDoc, () -> Unit) -> Unit = { _, _ -> },
    onUpdateDeletionRequest: (AccountDeletionRequest, DeletionRequestStatus, String?) -> Unit = { _, _, _ -> },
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
    var managingTicket by remember { mutableStateOf<SupportTicket?>(null) }
    var directNotifyTarget by remember { mutableStateOf<Triple<String, String, String?>?>(null) }
    var editingHelpArticle by remember { mutableStateOf<HelpArticle?>(null) }
    var showHelpArticleDialog by remember { mutableStateOf(false) }
    var editingPolicy by remember { mutableStateOf<StorePolicyDoc?>(null) }
    var managingDeletionRequest by remember { mutableStateOf<AccountDeletionRequest?>(null) }

    val orders = (ordersState as? UiState.Success)?.data.orEmpty()
    val tickets = (ticketsState as? UiState.Success)?.data.orEmpty()
    val deletionRequests = (deletionRequestsState as? UiState.Success)?.data.orEmpty()
    val openTicketCount = tickets.count { SupportTicketStatus.fromRaw(it.status) != SupportTicketStatus.RESOLVED }
    val pendingDeletionCount = deletionRequests.count {
        val st = DeletionRequestStatus.fromRaw(it.status)
        st == DeletionRequestStatus.PENDING_REVIEW || st == DeletionRequestStatus.SCHEDULED_AFTER_ORDERS
    }
    val tabs = if (isBn) {
        listOf(
            "রিপোর্ট ও সারসংক্ষেপ",
            "পণ্য (${products.size})",
            "ক্যাটাগরি",
            "অর্ডার (${orders.size})",
            "মার্কেটিং",
            "সাপোর্ট ($openTicketCount)",
            "হেল্প ও নীতি",
            "ডিলিশন ($pendingDeletionCount)"
        )
    } else {
        listOf(
            "Reports & Overview",
            "Products (${products.size})",
            "Categories",
            "Orders (${orders.size})",
            "Marketing",
            "Support ($openTicketCount)",
            "Help & Policies",
            "Deletions ($pendingDeletionCount)"
        )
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
                6 -> FloatingActionButton(
                    onClick = {
                        editingHelpArticle = HelpArticle(sortOrder = (helpArticles.size + 1).toLong())
                        showHelpArticleDialog = true
                    },
                    modifier = Modifier.testTag("admin_add_help_article_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = if (isBn) "নতুন হেল্প প্রশ্ন" else "Add Help Article")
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
                    tickets = tickets,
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
                    onRetry = onRetryOrders,
                    onManageOrder = { managingOrder = it }
                )
                4 -> AdminMarketingTab(
                    isBn = isBn,
                    banners = banners,
                    coupons = coupons,
                    announcements = announcements,
                    recentCustomers = orders.distinctBy { it.userId }.map { it.userId to "${it.customerName} (${it.orderNumber})" },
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
                    onDeleteAnnouncement = onDeleteAnnouncement,
                    onOpenDirectNotification = { uid, name ->
                        directNotifyTarget = Triple(uid, name, null)
                    }
                )
                5 -> AdminSupportTicketsTab(
                    isBn = isBn,
                    ticketsState = ticketsState,
                    onRetry = onRetryTickets,
                    onManageTicket = { managingTicket = it }
                )
                6 -> AdminHelpAndPoliciesTab(
                    isBn = isBn,
                    helpArticles = helpArticles,
                    policies = policies,
                    onSeedDefaults = onSeedHelpAndPolicies,
                    onEditArticle = {
                        editingHelpArticle = it
                        showHelpArticleDialog = true
                    },
                    onDeleteArticle = onDeleteHelpArticle,
                    onEditPolicy = { editingPolicy = it }
                )
                7 -> AdminDeletionRequestsTab(
                    isBn = isBn,
                    deletionRequestsState = deletionRequestsState,
                    onRetry = onRetryOrders,
                    onManageRequest = { managingDeletionRequest = it }
                )
            }
        }
    }

    if (showProductDialog && editingProduct != null) {
        ProductEditorDialog(
            initial = editingProduct!!,
            categories = categories,
            isBn = isBn,
            onUploadImage = { uri -> onUploadImage("products", editingProduct!!.id, uri) },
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
            onUploadImage = { uri -> onUploadImage("banners", editingBanner!!.id, uri) },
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
        val currentOrd = managingOrder!!
        AdminOrderManageDialog(
            order = currentOrd,
            isBn = isBn,
            onDismiss = { managingOrder = null },
            onNotifyCustomer = {
                managingOrder = null
                directNotifyTarget = Triple(currentOrd.userId, currentOrd.customerName, currentOrd.id)
            },
            onSave = { status, payStatus, note ->
                onUpdateOrder(currentOrd, status, payStatus, note)
                managingOrder = null
            }
        )
    }

    if (managingTicket != null) {
        AdminSupportTicketManageDialog(
            ticket = managingTicket!!,
            isBn = isBn,
            onDismiss = { managingTicket = null },
            onSave = { status, reply ->
                onUpdateSupportTicket(managingTicket!!, status, reply)
                managingTicket = null
            }
        )
    }

    if (directNotifyTarget != null) {
        val (targetUid, targetName, orderId) = directNotifyTarget!!
        DirectCustomerNotificationDialog(
            customerLabel = targetName,
            initialUid = targetUid,
            defaultType = if (!orderId.isNullOrBlank()) "ORDER" else "CHAT",
            isBn = isBn,
            onDismiss = { directNotifyTarget = null },
            onSend = { uid, title, body, notifType ->
                onSendDirectNotification(uid, title, body, orderId, notifType) {
                    directNotifyTarget = null
                }
            }
        )
    }

    if (showHelpArticleDialog && editingHelpArticle != null) {
        HelpArticleEditorDialog(
            initial = editingHelpArticle!!,
            isBn = isBn,
            onDismiss = { showHelpArticleDialog = false },
            onSave = { article ->
                onSaveHelpArticle(article) { showHelpArticleDialog = false }
            }
        )
    }

    if (editingPolicy != null) {
        PolicyEditorDialog(
            initial = editingPolicy!!,
            isBn = isBn,
            onDismiss = { editingPolicy = null },
            onSave = { policy ->
                onSavePolicy(policy) { editingPolicy = null }
            }
        )
    }

    if (managingDeletionRequest != null) {
        DeletionRequestManageDialog(
            request = managingDeletionRequest!!,
            isBn = isBn,
            onDismiss = { managingDeletionRequest = null },
            onSave = { status, note ->
                onUpdateDeletionRequest(managingDeletionRequest!!, status, note)
                managingDeletionRequest = null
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
    tickets: List<SupportTicket>,
    onSeedStarterData: () -> Unit,
    onOpenMasterControl: () -> Unit
) {
    val activeOrders = orders.filter { OrderStatus.fromRaw(it.orderStatus) != OrderStatus.CANCELLED }
    val totalRevenue = activeOrders.sumOf { it.totalAmount }
    val deliveredRevenue = orders.filter { OrderStatus.fromRaw(it.orderStatus) == OrderStatus.DELIVERED }.sumOf { it.totalAmount }
    val codOrders = activeOrders.filter { PaymentMethod.fromRaw(it.paymentMethod) == PaymentMethod.COD }
    val mfsOrders = activeOrders.filter { PaymentMethod.fromRaw(it.paymentMethod) != PaymentMethod.COD }
    val pendingOrders = orders.count { OrderStatus.fromRaw(it.orderStatus) == OrderStatus.PENDING }
    val pendingMfs = orders.count { PaymentStatus.fromRaw(it.paymentStatus) == PaymentStatus.PENDING_VERIFICATION }
    val lowStock = products.count { it.stock <= 5L }
    val openTickets = tickets.count { SupportTicketStatus.fromRaw(it.status) != SupportTicketStatus.RESOLVED }
    val topProducts = products.sortedByDescending { it.soldCount }.take(4)

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("admin_reports_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminMetricCard(
                    title = if (isBn) "সক্রিয় মোট বিক্রি" else "Active Revenue",
                    value = formatBdt(totalRevenue),
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    title = if (isBn) "ডেলিভারি আয়" else "Delivered Revenue",
                    value = formatBdt(deliveredRevenue),
                    accent = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminMetricCard(
                    title = if (isBn) "মোট অর্ডার / নতুন" else "Orders / Pending",
                    value = "${orders.size} / $pendingOrders",
                    accent = WarningAmber,
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    title = if (isBn) "MFS যাচাই / সাপোর্ট" else "MFS / Support",
                    value = "$pendingMfs / $openTickets",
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

        // Sales & Order Breakdown Report Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isBn) "বিক্রয় ও অর্ডার রিপোর্ট" else "Sales & Order Report",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    ReportRow(
                        label = if (isBn) "ক্যাশ অন ডেলিভারি (COD)" else "Cash on Delivery",
                        value = "${codOrders.size} টি • ${formatBdt(codOrders.sumOf { it.totalAmount })}"
                    )
                    ReportRow(
                        label = if (isBn) "ম্যানুয়াল MFS (বিকাশ/নগদ/রকেট)" else "Manual MFS",
                        value = "${mfsOrders.size} টি • ${formatBdt(mfsOrders.sumOf { it.totalAmount })}"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    OrderStatus.entries.forEach { st ->
                        val count = orders.count { OrderStatus.fromRaw(it.orderStatus) == st }
                        ReportRow(label = if (isBn) st.bn else st.en, value = "$count")
                    }
                    if (topProducts.isNotEmpty()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            text = if (isBn) "সর্বাধিক বিক্রিত পণ্য" else "Top Selling Products",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        topProducts.forEach { prod ->
                            ReportRow(
                                label = if (isBn) prod.titleBn else prod.titleEn,
                                value = if (isBn) "${prod.soldCount}টি বিক্রি • স্টক ${prod.stock}" else "${prod.soldCount} sold • Stock ${prod.stock}"
                            )
                        }
                    }
                }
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
                        Text(if (isBn) "মাস্টার কন্ট্রোল প্যানেল (থিম, চার্জ, অ্যাডস ও কন্টাক্ট)" else "Open Master Control Panel")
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
private fun ReportRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(modifier = Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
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
    onRetry: () -> Unit,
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
            subtitle = ordersState.message,
            actionLabel = if (isBn) "আবার চেষ্টা করুন" else "Retry",
            onAction = onRetry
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
    recentCustomers: List<Pair<String, String>>,
    onAddBanner: () -> Unit,
    onEditBanner: (Banner) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onAddCoupon: () -> Unit,
    onEditCoupon: (Coupon) -> Unit,
    onDeleteCoupon: (String) -> Unit,
    onAddAnnouncement: () -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onOpenDirectNotification: (uid: String, label: String) -> Unit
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

        // Broadcast & Direct Notifications Section
        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isBn) "নোটিফিকেশন / ঘোষণা (${announcements.size})" else "Announcements", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row {
                    TextButton(onClick = { onOpenDirectNotification("", if (isBn) "নির্দিষ্ট গ্রাহক" else "Customer") }) {
                        Text(if (isBn) "+ ব্যক্তিগত" else "+ Direct")
                    }
                    TextButton(onClick = onAddAnnouncement) { Text(if (isBn) "+ সবার জন্য" else "+ Broadcast") }
                }
            }
            if (recentCustomers.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(recentCustomers, key = { it.first }) { (uid, label) ->
                        FilterChip(
                            selected = false,
                            onClick = { onOpenDirectNotification(uid, label) },
                            label = { Text(label, maxLines = 1) },
                            leadingIcon = { Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                }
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

@Composable
private fun AdminSupportTicketsTab(
    isBn: Boolean,
    ticketsState: UiState<List<SupportTicket>>,
    onRetry: () -> Unit,
    onManageTicket: (SupportTicket) -> Unit
) {
    when (ticketsState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        is UiState.Error -> EmptyStateView(
            icon = Icons.Filled.SupportAgent,
            title = if (isBn) "সাপোর্ট টিকিট লোড করা যায়নি" else "Failed to load tickets",
            subtitle = ticketsState.message,
            actionLabel = if (isBn) "আবার চেষ্টা করুন" else "Retry",
            onAction = onRetry
        )
        is UiState.Success -> {
            if (ticketsState.data.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Filled.SupportAgent,
                    title = if (isBn) "কোনো সাপোর্ট টিকিট নেই" else "No support tickets",
                    subtitle = if (isBn) "গ্রাহকেরা কোনো বার্তা বা অভিযোগ পাঠালে এখানে দেখাবে।" else "Customer tickets appear here."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().testTag("admin_support_tickets_list"),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ticketsState.data, key = { it.id }) { ticket ->
                        val st = SupportTicketStatus.fromRaw(ticket.status)
                        val cat = SupportCategory.fromRaw(ticket.category)
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onManageTicket(ticket) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(if (isBn) cat.bn else cat.en, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    Text(
                                        if (isBn) st.bn else st.en,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (st == SupportTicketStatus.RESOLVED) SuccessGreen else WarningAmber
                                    )
                                }
                                Text(ticket.subject, fontWeight = FontWeight.Bold)
                                Text("${ticket.customerName} • ${ticket.customerPhone.ifBlank { ticket.customerEmail }}", style = MaterialTheme.typography.bodySmall)
                                Text(ticket.message, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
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
    onUploadImage: suspend (Uri) -> Result<String>,
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit
) {
    val scope = rememberCoroutineScope()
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
    var isUploadingImage by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            error = null
            isUploadingImage = true
            scope.launch {
                onUploadImage(uri)
                    .onSuccess { downloadUrl ->
                        imageUrl = downloadUrl
                        isUploadingImage = false
                    }
                    .onFailure { err ->
                        isUploadingImage = false
                        error = err.localizedMessage ?: "Firebase Storage-এ ছবি আপলোড ব্যর্থ হয়েছে"
                    }
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isUploadingImage) onDismiss() },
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
                    enabled = !isUploadingImage,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isUploadingImage) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isBn) "Firebase Storage-এ আপলোড হচ্ছে..." else "Uploading to Firebase Storage...")
                    } else {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isBn) "Firebase Storage-এ ছবি আপলোড করুন" else "Upload Photo to Storage")
                    }
                }
                OutlinedTextField(
                    value = imageUrl,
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
            Button(
                enabled = !isUploadingImage,
                onClick = {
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
                                    imageUrl = imageUrl.trim().takeIf { it.isNotBlank() },
                                    presetDrawable = presetDrawable,
                                    active = active,
                                    featured = featured,
                                    flashDeal = flashDeal
                                )
                            )
                        }
                    }
                }
            ) {
                Text(if (isBn) "সংরক্ষণ" else "Save")
            }
        },
        dismissButton = {
            TextButton(enabled = !isUploadingImage, onClick = onDismiss) {
                Text(if (isBn) "বাতিল" else "Cancel")
            }
        }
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
    onUploadImage: suspend (Uri) -> Result<String>,
    onDismiss: () -> Unit,
    onSave: (Banner) -> Unit
) {
    val scope = rememberCoroutineScope()
    var titleBn by remember { mutableStateOf(initial.titleBn) }
    var titleEn by remember { mutableStateOf(initial.titleEn) }
    var subtitleBn by remember { mutableStateOf(initial.subtitleBn) }
    var ctaBn by remember { mutableStateOf(initial.ctaTextBn) }
    var imageUrl by remember { mutableStateOf(initial.imageUrl.orEmpty()) }
    var preset by remember { mutableStateOf(initial.presetDrawable ?: "banner_mega_sale") }
    var active by remember { mutableStateOf(initial.active) }
    var isUploadingImage by remember { mutableStateOf(false) }
    var uploadError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            uploadError = null
            isUploadingImage = true
            scope.launch {
                onUploadImage(uri)
                    .onSuccess { url ->
                        imageUrl = url
                        isUploadingImage = false
                    }
                    .onFailure { err ->
                        isUploadingImage = false
                        uploadError = err.localizedMessage ?: "Firebase Storage-এ ব্যানার ছবি আপলোড ব্যর্থ হয়েছে"
                    }
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isUploadingImage) onDismiss() },
        title = { Text(if (initial.id.isBlank()) "নতুন ব্যানার" else "ব্যানার সম্পাদনা") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!uploadError.isNullOrBlank()) {
                    Text(uploadError!!, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text("শিরোনাম (বাংলা) *") }, singleLine = true)
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (English) *") }, singleLine = true)
                OutlinedTextField(value = subtitleBn, onValueChange = { subtitleBn = it }, label = { Text("সাবটাইটেল (বাংলা) *") })
                OutlinedTextField(value = ctaBn, onValueChange = { ctaBn = it }, label = { Text("বাটন টেক্সট") }, singleLine = true)
                OutlinedButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    enabled = !isUploadingImage,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isUploadingImage) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isBn) "Firebase Storage-এ আপলোড হচ্ছে..." else "Uploading...")
                    } else {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isBn) "Firebase Storage-এ ব্যানার ছবি আপলোড" else "Upload Banner Image")
                    }
                }
                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("ছবির HTTPS URL (ঐচ্ছিক)") }, singleLine = true)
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
                enabled = !isUploadingImage && titleBn.isNotBlank() && titleEn.isNotBlank() && subtitleBn.isNotBlank(),
                onClick = {
                    onSave(
                        initial.copy(
                            titleBn = titleBn,
                            titleEn = titleEn,
                            subtitleBn = subtitleBn,
                            ctaTextBn = ctaBn.ifBlank { "এখনই কিনুন" },
                            imageUrl = imageUrl.trim().ifBlank { null },
                            presetDrawable = preset,
                            targetCategoryId = initial.targetCategoryId ?: categories.firstOrNull()?.id,
                            active = active
                        )
                    )
                }
            ) { Text(if (isBn) "সংরক্ষণ" else "Save") }
        },
        dismissButton = {
            TextButton(enabled = !isUploadingImage, onClick = onDismiss) {
                Text(if (isBn) "বাতিল" else "Cancel")
            }
        }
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
    onNotifyCustomer: () -> Unit,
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
                OutlinedButton(
                    onClick = onNotifyCustomer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isBn) "গ্রাহককে ব্যক্তিগত নোটিফিকেশন পাঠান" else "Notify Customer Directly")
                }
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
private fun AdminSupportTicketManageDialog(
    ticket: SupportTicket,
    isBn: Boolean,
    onDismiss: () -> Unit,
    onSave: (SupportTicketStatus, String?) -> Unit
) {
    var status by remember { mutableStateOf(SupportTicketStatus.fromRaw(ticket.status)) }
    var reply by remember { mutableStateOf(ticket.adminReply.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) "সাপোর্ট টিকিট উত্তর" else "Reply Support Ticket") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(ticket.subject, fontWeight = FontWeight.Bold)
                Text("${ticket.customerName} • ${ticket.customerPhone.ifBlank { ticket.customerEmail }}", style = MaterialTheme.typography.bodySmall)
                if (!ticket.orderNumber.isNullOrBlank()) {
                    Text("Order: ${ticket.orderNumber}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                }
                Text(ticket.message, style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SupportTicketStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(if (isBn) st.bn else st.en, maxLines = 1) }
                        )
                    }
                }
                OutlinedTextField(
                    value = reply,
                    onValueChange = { reply = it },
                    label = { Text(if (isBn) "মালিকের উত্তর (গ্রাহক দেখতে পাবে)" else "Owner Reply") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(status, reply.takeIf { it.isNotBlank() }) }) {
                Text(if (isBn) "সংরক্ষণ" else "Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (isBn) "বন্ধ" else "Close") } }
    )
}

@Composable
private fun DirectCustomerNotificationDialog(
    customerLabel: String,
    initialUid: String,
    defaultType: String = "CHAT",
    isBn: Boolean,
    onDismiss: () -> Unit,
    onSend: (uid: String, titleBn: String, bodyBn: String, notificationType: String) -> Unit
) {
    var uid by remember { mutableStateOf(initialUid) }
    var titleBn by remember { mutableStateOf("") }
    var bodyBn by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(defaultType) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) "গ্রাহক নোটিফিকেশন ($customerLabel)" else "Direct Customer Notification") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = uid,
                    onValueChange = { uid = it },
                    label = { Text(if (isBn) "গ্রাহকের User ID *" else "Customer User ID *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ORDER" to "Orders", "CHAT" to "Chat", "PROMO" to "Offers").forEach { (typeKey, label) ->
                        FilterChip(
                            selected = selectedType == typeKey,
                            onClick = { selectedType = typeKey },
                            label = { Text(label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = titleBn,
                    onValueChange = { titleBn = it },
                    label = { Text(if (isBn) "শিরোনাম *" else "Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bodyBn,
                    onValueChange = { bodyBn = it },
                    label = { Text(if (isBn) "বার্তা *" else "Message *") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = uid.isNotBlank() && titleBn.isNotBlank() && bodyBn.isNotBlank(),
                onClick = { onSend(uid.trim(), titleBn.trim(), bodyBn.trim(), selectedType) }
            ) {
                Text(if (isBn) "পাঠান" else "Send")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (isBn) "বাতিল" else "Cancel") } }
    )
}

@Composable
private fun AdminHelpAndPoliciesTab(
    isBn: Boolean,
    helpArticles: List<HelpArticle>,
    policies: List<StorePolicyDoc>,
    onSeedDefaults: () -> Unit,
    onEditArticle: (HelpArticle) -> Unit,
    onDeleteArticle: (String) -> Unit,
    onEditPolicy: (StorePolicyDoc) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("admin_help_policies_list"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedButton(
                onClick = onSeedDefaults,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_seed_help_policies_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (isBn) "ডিফল্ট হেল্প প্রশ্ন ও নীতিমালা লোড করুন" else "Seed Default Help & Policies")
            }
        }

        item {
            Text(
                text = if (isBn) "স্টোর নীতিমালা (${policies.size})" else "Store Policies (${policies.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(policies, key = { "pol_${it.policyKey}" }) { policy ->
            val key = PolicyKey.fromRaw(policy.policyKey)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBn) policy.titleBn.ifBlank { key.bn } else policy.titleEn.ifBlank { key.en },
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (policy.active) (if (isBn) "সক্রিয়" else "Active") else (if (isBn) "নিষ্ক্রিয়" else "Hidden"),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (policy.active) SuccessGreen else ErrorRed
                        )
                    }
                    IconButton(
                        onClick = { onEditPolicy(policy) },
                        modifier = Modifier.testTag("admin_edit_policy_${policy.policyKey}")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit Policy")
                    }
                }
            }
        }

        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text(
                text = if (isBn) "হেল্প সেন্টার প্রশ্নোত্তর (${helpArticles.size})" else "Help Center Articles (${helpArticles.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        if (helpArticles.isEmpty()) {
            item {
                Text(
                    text = if (isBn) "এখনও কাস্টম প্রশ্ন যোগ করা হয়নি। উপরে 'ডিফল্ট লোড' বা নিচের + বাটন চাপুন।" else "No custom articles yet. Seed defaults or tap + to add.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(helpArticles, key = { "help_${it.id}" }) { article ->
                val cat = HelpCategory.fromRaw(article.category)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.HelpOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBn) cat.bn else cat.en,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isBn) article.titleBn else article.titleEn,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onEditArticle(article) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit Article")
                        }
                        IconButton(onClick = { onDeleteArticle(article.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete Article", tint = ErrorRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminDeletionRequestsTab(
    isBn: Boolean,
    deletionRequestsState: UiState<List<AccountDeletionRequest>>,
    onRetry: () -> Unit,
    onManageRequest: (AccountDeletionRequest) -> Unit
) {
    when (deletionRequestsState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        is UiState.Error -> EmptyStateView(
            icon = Icons.Filled.DeleteForever,
            title = if (isBn) "ডিলিশন অনুরোধ লোড করা যায়নি" else "Failed to load deletion requests",
            subtitle = deletionRequestsState.message,
            actionLabel = if (isBn) "আবার চেষ্টা করুন" else "Retry",
            onAction = onRetry
        )
        is UiState.Success -> {
            if (deletionRequestsState.data.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Filled.DeleteForever,
                    title = if (isBn) "কোনো অ্যাকাউন্ট মুছে ফেলার অনুরোধ নেই" else "No account deletion requests",
                    subtitle = if (isBn) "গ্রাহক অনুরোধ পাঠালে এখানে দেখতে ও পরিচালনা করতে পারবেন।" else "Submitted customer deletion requests appear here."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().testTag("admin_deletion_requests_list"),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(deletionRequestsState.data, key = { it.id }) { req ->
                        val st = DeletionRequestStatus.fromRaw(req.status)
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onManageRequest(req) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(req.customerName.ifBlank { req.customerEmail }, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (isBn) st.bn else st.en,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (st == DeletionRequestStatus.COMPLETED) SuccessGreen else ErrorRed
                                    )
                                }
                                Text(req.customerEmail, style = MaterialTheme.typography.bodySmall)
                                Text("${if (isBn) "কারণ" else "Reason"}: ${req.reasonText}", style = MaterialTheme.typography.bodySmall)
                                if (req.hasPendingOrders) {
                                    Text(
                                        text = if (isBn) "চলমান অর্ডার (${req.pendingOrdersCount}): ${req.pendingOrderNumbers.joinToString()}" else "Pending orders (${req.pendingOrdersCount}): ${req.pendingOrderNumbers.joinToString()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarningAmber,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HelpArticleEditorDialog(
    initial: HelpArticle,
    isBn: Boolean,
    onDismiss: () -> Unit,
    onSave: (HelpArticle) -> Unit
) {
    var category by remember { mutableStateOf(HelpCategory.fromRaw(initial.category)) }
    var catExpanded by remember { mutableStateOf(false) }
    var titleBn by remember { mutableStateOf(initial.titleBn) }
    var titleEn by remember { mutableStateOf(initial.titleEn) }
    var bodyBn by remember { mutableStateOf(initial.bodyBn) }
    var bodyEn by remember { mutableStateOf(initial.bodyEn) }
    var sortText by remember { mutableStateOf(initial.sortOrder.toString()) }
    var active by remember { mutableStateOf(initial.active) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) (if (isBn) "নতুন হেল্প প্রশ্ন" else "New Help Article") else (if (isBn) "হেল্প প্রশ্ন সম্পাদনা" else "Edit Help Article")) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }) {
                    OutlinedTextField(
                        value = if (isBn) category.bn else category.en,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(if (isBn) "বিভাগ" else "Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        HelpCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text("${cat.bn} (${cat.en})") },
                                onClick = {
                                    category = cat
                                    catExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text("প্রশ্ন / শিরোনাম (বাংলা) *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (English) *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bodyBn, onValueChange = { bodyBn = it }, label = { Text("উত্তর / বিবরণ (বাংলা) *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bodyEn, onValueChange = { bodyEn = it }, label = { Text("Answer (English) *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = sortText, onValueChange = { sortText = it.filter(Char::isDigit) }, label = { Text("Sort Order") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                SwitchRow("সক্রিয় (Active)", active) { active = it }
            }
        },
        confirmButton = {
            Button(
                enabled = titleBn.isNotBlank() && titleEn.isNotBlank() && bodyBn.isNotBlank() && bodyEn.isNotBlank(),
                onClick = {
                    onSave(
                        initial.copy(
                            category = category.name,
                            titleBn = titleBn.trim(),
                            titleEn = titleEn.trim(),
                            bodyBn = bodyBn.trim(),
                            bodyEn = bodyEn.trim(),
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
private fun PolicyEditorDialog(
    initial: StorePolicyDoc,
    isBn: Boolean,
    onDismiss: () -> Unit,
    onSave: (StorePolicyDoc) -> Unit
) {
    var titleBn by remember { mutableStateOf(initial.titleBn) }
    var titleEn by remember { mutableStateOf(initial.titleEn) }
    var bodyBn by remember { mutableStateOf(initial.bodyBn) }
    var bodyEn by remember { mutableStateOf(initial.bodyEn) }
    var active by remember { mutableStateOf(initial.active) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) "নীতিমালা সম্পাদনা" else "Edit Policy") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text("শিরোনাম (বাংলা) *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (English) *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bodyBn, onValueChange = { bodyBn = it }, label = { Text("বিস্তারিত নীতিমালা (বাংলা) *") }, minLines = 4, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bodyEn, onValueChange = { bodyEn = it }, label = { Text("Policy Content (English) *") }, minLines = 4, modifier = Modifier.fillMaxWidth())
                SwitchRow("সক্রিয় (Active)", active) { active = it }
            }
        },
        confirmButton = {
            Button(
                enabled = titleBn.isNotBlank() && titleEn.isNotBlank() && bodyBn.isNotBlank() && bodyEn.isNotBlank(),
                onClick = {
                    onSave(
                        initial.copy(
                            titleBn = titleBn.trim(),
                            titleEn = titleEn.trim(),
                            bodyBn = bodyBn.trim(),
                            bodyEn = bodyEn.trim(),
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
private fun DeletionRequestManageDialog(
    request: AccountDeletionRequest,
    isBn: Boolean,
    onDismiss: () -> Unit,
    onSave: (DeletionRequestStatus, String?) -> Unit
) {
    var status by remember { mutableStateOf(DeletionRequestStatus.fromRaw(request.status)) }
    var adminNote by remember { mutableStateOf(request.adminNote.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) "ডিলিশন অনুরোধ পরিচালনা" else "Manage Deletion Request") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${request.customerName} (${request.customerEmail})", fontWeight = FontWeight.Bold)
                Text("${if (isBn) "কারণ" else "Reason"}: ${request.reasonText}", style = MaterialTheme.typography.bodySmall)
                if (!request.details.isNullOrBlank()) {
                    Text(request.details, style = MaterialTheme.typography.bodySmall)
                }
                if (request.hasPendingOrders) {
                    Text(
                        text = "Pending orders: ${request.pendingOrderNumbers.joinToString()}",
                        color = WarningAmber,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                DeletionRequestStatus.entries.forEach { st ->
                    FilterChip(
                        selected = status == st,
                        onClick = { status = st },
                        label = { Text(if (isBn) st.bn else st.en) }
                    )
                }
                OutlinedTextField(
                    value = adminNote,
                    onValueChange = { adminNote = it },
                    label = { Text(if (isBn) "অ্যাডমিন নোট" else "Admin Note") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(status, adminNote.takeIf { it.isNotBlank() }) }) {
                Text(if (isBn) "আপডেট করুন" else "Update")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (isBn) "বন্ধ" else "Close") } }
    )
}

@Composable
fun SwitchRow(
    label: String,
    checked: Boolean,
    testTag: String? = null,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}
