package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.toUserFriendlyErrorMessage
import com.example.data.firebase.unwrapFirestoreError
import com.example.data.repository.AdminRepository
import com.example.data.repository.StorageRepository
import com.example.data.repository.StoreCatalogRepository
import com.example.domain.model.AccountDeletionRequest
import com.example.domain.model.Announcement
import com.example.domain.model.Banner
import com.example.domain.model.Category
import com.example.domain.model.Coupon
import com.example.domain.model.DeletionRequestStatus
import com.example.domain.model.HelpArticle
import com.example.domain.model.Order
import com.example.domain.model.OrderStatus
import com.example.domain.model.PaymentStatus
import com.example.domain.model.Product
import com.example.domain.model.StoreContentDefaults
import com.example.domain.model.StorePolicyDoc
import com.example.domain.model.StoreSettings
import com.example.domain.model.SupportTicket
import com.example.domain.model.SupportTicketStatus
import com.example.domain.model.UiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AdminViewModel(
    private val adminRepository: AdminRepository,
    catalogRepository: StoreCatalogRepository,
    private val storageRepository: StorageRepository
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    private val retryTrigger = MutableStateFlow(0)

    val allProducts: StateFlow<List<Product>> = retryTrigger
        .flatMapLatest {
            catalogRepository.observeProducts()
                .catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allCategories: StateFlow<List<Category>> = retryTrigger
        .flatMapLatest {
            catalogRepository.observeCategories()
                .catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allBanners: StateFlow<List<Banner>> = retryTrigger
        .flatMapLatest {
            catalogRepository.observeBanners()
                .catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allAnnouncements: StateFlow<List<Announcement>> = retryTrigger
        .flatMapLatest {
            catalogRepository.observeAnnouncements()
                .catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allCoupons: StateFlow<List<Coupon>> = retryTrigger
        .flatMapLatest {
            adminRepository.observeCoupons()
                .catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allOrdersState: StateFlow<UiState<List<Order>>> = retryTrigger
        .flatMapLatest {
            adminRepository.observeAllOrders()
                .map<List<Order>, UiState<List<Order>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    emit(UiState.Error(toUserFriendlyErrorMessage(root)))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val allTicketsState: StateFlow<UiState<List<SupportTicket>>> = retryTrigger
        .flatMapLatest {
            adminRepository.observeAllSupportTickets()
                .map<List<SupportTicket>, UiState<List<SupportTicket>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    emit(UiState.Error(toUserFriendlyErrorMessage(root)))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val allHelpArticles: StateFlow<List<HelpArticle>> = retryTrigger
        .flatMapLatest {
            catalogRepository.observeHelpArticles()
                .catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allPolicies: StateFlow<List<StorePolicyDoc>> = retryTrigger
        .flatMapLatest {
            catalogRepository.observePolicies()
                .map { remote ->
                    val byKey = remote.associateBy { it.policyKey }
                    StoreContentDefaults.defaultPolicies().map { byKey[it.policyKey] ?: it }
                }
                .catch { emit(StoreContentDefaults.defaultPolicies()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), StoreContentDefaults.defaultPolicies())

    val allDeletionRequestsState: StateFlow<UiState<List<AccountDeletionRequest>>> = retryTrigger
        .flatMapLatest {
            adminRepository.observeAllDeletionRequests()
                .map<List<AccountDeletionRequest>, UiState<List<AccountDeletionRequest>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    emit(UiState.Error(toUserFriendlyErrorMessage(root)))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    fun retryOrders() {
        retryTrigger.value += 1
    }

    suspend fun uploadImage(folder: String, itemId: String, uri: Uri): Result<String> {
        return storageRepository.uploadImage(folder, itemId, uri)
    }

    fun seedStarterData() {
        viewModelScope.launch {
            adminRepository.seedInitialStoreData()
                .onSuccess { _events.tryEmit("স্টার্টার স্টোর ডাটা সফলভাবে লোড হয়েছে") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "ডাটা লোড ব্যর্থ") }
        }
    }

    fun saveProduct(product: Product, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            adminRepository.saveProduct(product)
                .onSuccess {
                    _events.tryEmit("পণ্য সংরক্ষিত হয়েছে")
                    onSuccess()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "পণ্য সংরক্ষণ ব্যর্থ") }
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            adminRepository.deleteProduct(productId)
                .onSuccess { _events.tryEmit("পণ্য মুছে ফেলা হয়েছে") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "পণ্য মুছতে ব্যর্থ") }
        }
    }

    fun saveCategory(category: Category, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            adminRepository.saveCategory(category)
                .onSuccess {
                    _events.tryEmit("ক্যাটাগরি সংরক্ষিত হয়েছে")
                    onSuccess()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "ক্যাটাগরি সংরক্ষণ ব্যর্থ") }
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            adminRepository.deleteCategory(categoryId)
                .onSuccess { _events.tryEmit("ক্যাটাগরি মুছে ফেলা হয়েছে") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "ক্যাটাগরি মুছতে ব্যর্থ") }
        }
    }

    fun saveBanner(banner: Banner, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            adminRepository.saveBanner(banner)
                .onSuccess {
                    _events.tryEmit("ব্যানার সংরক্ষিত হয়েছে")
                    onSuccess()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "ব্যানার সংরক্ষণ ব্যর্থ") }
        }
    }

    fun deleteBanner(bannerId: String) {
        viewModelScope.launch {
            adminRepository.deleteBanner(bannerId)
                .onSuccess { _events.tryEmit("ব্যানার মুছে ফেলা হয়েছে") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "ব্যানার মুছতে ব্যর্থ") }
        }
    }

    fun saveCoupon(coupon: Coupon, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            adminRepository.saveCoupon(coupon)
                .onSuccess {
                    _events.tryEmit("কুপন সংরক্ষিত হয়েছে")
                    onSuccess()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "কুপন সংরক্ষণ ব্যর্থ") }
        }
    }

    fun deleteCoupon(couponId: String) {
        viewModelScope.launch {
            adminRepository.deleteCoupon(couponId)
                .onSuccess { _events.tryEmit("কুপন মুছে ফেলা হয়েছে") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "কুপন মুছতে ব্যর্থ") }
        }
    }

    fun saveAnnouncement(announcement: Announcement, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            adminRepository.saveAnnouncement(announcement)
                .onSuccess {
                    _events.tryEmit("নোটিফিকেশন পাঠানো হয়েছে")
                    onSuccess()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "নোটিফিকেশন পাঠাতে ব্যর্থ") }
        }
    }

    fun deleteAnnouncement(id: String) {
        viewModelScope.launch {
            adminRepository.deleteAnnouncement(id)
                .onSuccess { _events.tryEmit("নোটিফিকেশন মুছে ফেলা হয়েছে") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "মুছতে ব্যর্থ") }
        }
    }

    fun updateStoreSettings(settings: StoreSettings, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            adminRepository.updateStoreSettings(settings)
                .onSuccess {
                    _events.tryEmit("স্টোর সেটিংস আপডেট হয়েছে")
                    onSuccess()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "সেটিংস সেভ ব্যর্থ") }
        }
    }

    fun updateOrder(
        order: Order,
        newStatus: OrderStatus,
        newPaymentStatus: PaymentStatus,
        adminNote: String?
    ) {
        viewModelScope.launch {
            adminRepository.updateOrderStatusAndPayment(order, newStatus, newPaymentStatus, adminNote)
                .onSuccess { _events.tryEmit("অর্ডার আপডেট হয়েছে") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "অর্ডার আপডেট ব্যর্থ") }
        }
    }

    fun updateSupportTicket(
        ticket: SupportTicket,
        newStatus: SupportTicketStatus,
        adminReply: String?
    ) {
        viewModelScope.launch {
            adminRepository.updateSupportTicket(ticket, newStatus, adminReply)
                .onSuccess { _events.tryEmit("সাপোর্ট টিকিট আপডেট হয়েছে") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "টিকিট আপডেট ব্যর্থ") }
        }
    }

    fun sendDirectNotification(
        userId: String,
        titleBn: String,
        bodyBn: String,
        orderId: String? = null,
        notificationType: String = if (!orderId.isNullOrBlank()) "ORDER" else "PROMO",
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            adminRepository.sendDirectCustomerNotification(
                userId = userId,
                titleBn = titleBn,
                titleEn = null,
                bodyBn = bodyBn,
                orderId = orderId,
                notificationType = notificationType
            ).onSuccess {
                _events.tryEmit("গ্রাহককে নোটিফিকেশন পাঠানো হয়েছে")
                onSuccess()
            }.onFailure {
                _events.tryEmit(it.localizedMessage ?: "নোটিফিকেশন পাঠাতে ব্যর্থ")
            }
        }
    }

    fun seedHelpAndPolicies() {
        viewModelScope.launch {
            adminRepository.seedDefaultHelpAndPolicies()
                .onSuccess { _events.tryEmit("ডিফল্ট হেল্প ও নীতিমালা লোড হয়েছে") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "লোড ব্যর্থ হয়েছে") }
        }
    }

    fun saveHelpArticle(article: HelpArticle, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            adminRepository.saveHelpArticle(article)
                .onSuccess {
                    _events.tryEmit("হেল্প প্রশ্ন সংরক্ষিত হয়েছে")
                    onSuccess()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "সংরক্ষণ ব্যর্থ হয়েছে") }
        }
    }

    fun deleteHelpArticle(articleId: String) {
        viewModelScope.launch {
            adminRepository.deleteHelpArticle(articleId)
                .onSuccess { _events.tryEmit("হেল্প প্রশ্ন মুছে ফেলা হয়েছে") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "মুছতে ব্যর্থ হয়েছে") }
        }
    }

    fun savePolicy(policy: StorePolicyDoc, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            adminRepository.savePolicy(policy)
                .onSuccess {
                    _events.tryEmit("নীতিমালা সংরক্ষিত হয়েছে")
                    onSuccess()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "নীতিমালা সংরক্ষণ ব্যর্থ") }
        }
    }

    fun updateDeletionRequest(
        request: AccountDeletionRequest,
        newStatus: DeletionRequestStatus,
        adminNote: String?
    ) {
        viewModelScope.launch {
            adminRepository.updateDeletionRequest(request, newStatus, adminNote)
                .onSuccess { _events.tryEmit("ডিলিশন অনুরোধ আপডেট হয়েছে") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "আপডেট ব্যর্থ হয়েছে") }
        }
    }
}
