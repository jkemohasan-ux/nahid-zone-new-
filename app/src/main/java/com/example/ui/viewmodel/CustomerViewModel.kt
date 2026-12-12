package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.OwnerConstants
import com.example.data.firebase.toUserFriendlyErrorMessage
import com.example.data.firebase.unwrapFirestoreError
import com.example.data.repository.AdminRepository
import com.example.data.repository.CustomerRepository
import com.example.data.repository.StoreCatalogRepository
import com.example.domain.model.AccountDeletionRequest
import com.example.domain.model.Address
import com.example.domain.model.CartItem
import com.example.domain.model.Coupon
import com.example.domain.model.DeletionReason
import com.example.domain.model.Order
import com.example.domain.model.OrderItemSnapshot
import com.example.domain.model.PaymentMethod
import com.example.domain.model.Product
import com.example.domain.model.SupportCategory
import com.example.domain.model.SupportTicket
import com.example.domain.model.UiState
import com.example.domain.model.UserGender
import com.example.domain.model.UserNotification
import com.example.domain.model.UserProfile
import com.example.domain.model.WishlistItem
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CustomerViewModel(
    private val currentUserId: String,
    private val customerRepository: CustomerRepository,
    private val catalogRepository: StoreCatalogRepository,
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    private val retryTrigger = MutableStateFlow(0)

    val userProfile: StateFlow<UserProfile?> = retryTrigger
        .flatMapLatest {
            customerRepository.observeUserProfile(currentUserId)
                .catch { emit(null) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val addressesState: StateFlow<UiState<List<Address>>> = retryTrigger
        .flatMapLatest {
            customerRepository.observeAddresses(currentUserId)
                .map<List<Address>, UiState<List<Address>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    emit(UiState.Error(toUserFriendlyErrorMessage(root)))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val cartState: StateFlow<UiState<List<CartItem>>> = retryTrigger
        .flatMapLatest {
            customerRepository.observeCart(currentUserId)
                .map<List<CartItem>, UiState<List<CartItem>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    emit(UiState.Error(toUserFriendlyErrorMessage(root)))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val wishlistState: StateFlow<UiState<List<WishlistItem>>> = retryTrigger
        .flatMapLatest {
            customerRepository.observeWishlist(currentUserId)
                .map<List<WishlistItem>, UiState<List<WishlistItem>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    emit(UiState.Error(toUserFriendlyErrorMessage(root)))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val notificationsState: StateFlow<UiState<List<UserNotification>>> = retryTrigger
        .flatMapLatest {
            customerRepository.observeNotifications(currentUserId)
                .map<List<UserNotification>, UiState<List<UserNotification>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    emit(UiState.Error(toUserFriendlyErrorMessage(root)))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val ordersState: StateFlow<UiState<List<Order>>> = retryTrigger
        .flatMapLatest {
            customerRepository.observeCustomerOrders(currentUserId)
                .map<List<Order>, UiState<List<Order>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    emit(UiState.Error(toUserFriendlyErrorMessage(root)))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val ticketsState: StateFlow<UiState<List<SupportTicket>>> = retryTrigger
        .flatMapLatest {
            customerRepository.observeCustomerTickets(currentUserId)
                .map<List<SupportTicket>, UiState<List<SupportTicket>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    emit(UiState.Error(toUserFriendlyErrorMessage(root)))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val deletionRequestsState: StateFlow<UiState<List<AccountDeletionRequest>>> = retryTrigger
        .flatMapLatest {
            customerRepository.observeAccountDeletionRequests(currentUserId)
                .map<List<AccountDeletionRequest>, UiState<List<AccountDeletionRequest>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    emit(UiState.Error(toUserFriendlyErrorMessage(root)))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _buyNowItem = MutableStateFlow<OrderItemSnapshot?>(null)
    val buyNowItem: StateFlow<OrderItemSnapshot?> = _buyNowItem.asStateFlow()

    private val _appliedCoupon = MutableStateFlow<Coupon?>(null)
    val appliedCoupon: StateFlow<Coupon?> = _appliedCoupon.asStateFlow()

    private val _isSubmittingOrder = MutableStateFlow(false)
    val isSubmittingOrder: StateFlow<Boolean> = _isSubmittingOrder.asStateFlow()

    private val _isSubmittingTicket = MutableStateFlow(false)
    val isSubmittingTicket: StateFlow<Boolean> = _isSubmittingTicket.asStateFlow()

    private val _isSavingAccount = MutableStateFlow(false)
    val isSavingAccount: StateFlow<Boolean> = _isSavingAccount.asStateFlow()

    private val _isSubmittingDeletion = MutableStateFlow(false)
    val isSubmittingDeletion: StateFlow<Boolean> = _isSubmittingDeletion.asStateFlow()

    init {
        val currentUser = Firebase.auth.currentUser
        if (currentUser != null && currentUser.uid == currentUserId) {
            viewModelScope.launch {
                customerRepository.syncUserProfile(currentUser)
                if (OwnerConstants.resolveOwnerStatus(currentUser)) {
                    adminRepository.ensureOwnerBootstrappedAndSeeded()
                }
            }
        }
    }

    fun retryLoading() {
        retryTrigger.value += 1
        val currentUser = Firebase.auth.currentUser
        if (currentUser != null && currentUser.uid == currentUserId) {
            viewModelScope.launch {
                customerRepository.syncUserProfile(currentUser)
            }
        }
    }

    fun mergeGuestCart(entries: List<GuestCartEntry>) {
        if (entries.isEmpty()) return
        viewModelScope.launch {
            entries.forEach { entry ->
                customerRepository.addToCart(entry.product, entry.quantity)
            }
        }
    }

    fun addToCart(product: Product, quantity: Long = 1L) {
        if (product.stock <= 0L) {
            _events.tryEmit("পণ্যটি বর্তমানে স্টক আউট")
            return
        }
        viewModelScope.launch {
            customerRepository.addToCart(product, quantity)
                .onSuccess { _events.tryEmit("কার্টে যোগ করা হয়েছে") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "কার্টে যোগ করতে সমস্যা হয়েছে") }
        }
    }

    fun updateCartQuantity(productId: String, newQty: Long) {
        viewModelScope.launch {
            customerRepository.updateCartQuantity(productId, newQty)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "পরিমাণ পরিবর্তন করা যায়নি") }
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            customerRepository.removeFromCart(productId)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "কার্ট থেকে সরানো যায়নি") }
        }
    }

    fun toggleWishlist(product: Product, currentlySaved: Boolean) {
        viewModelScope.launch {
            customerRepository.toggleWishlist(product, currentlySaved)
                .onSuccess { added ->
                    _events.tryEmit(if (added) "উইশলিস্টে সংরক্ষণ করা হয়েছে" else "উইশলিস্ট থেকে সরানো হয়েছে")
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "উইশলিস্ট আপডেট ব্যর্থ") }
        }
    }

    fun saveAddress(address: Address, onSaved: () -> Unit = {}) {
        val currentList = (addressesState.value as? UiState.Success)?.data ?: emptyList()
        viewModelScope.launch {
            customerRepository.saveAddress(address, currentList)
                .onSuccess {
                    _events.tryEmit("ঠিকানা সফলভাবে সংরক্ষিত হয়েছে")
                    onSaved()
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "ঠিকানা সংরক্ষণ ব্যর্থ হয়েছে") }
        }
    }

    fun deleteAddress(addressId: String) {
        viewModelScope.launch {
            customerRepository.deleteAddress(addressId)
                .onSuccess { _events.tryEmit("ঠিকানা মুছে ফেলা হয়েছে") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "ঠিকানা মুছতে সমস্যা হয়েছে") }
        }
    }

    fun startBuyNow(product: Product, quantity: Long) {
        _buyNowItem.value = OrderItemSnapshot(
            productId = product.id,
            titleBn = product.titleBn,
            titleEn = product.titleEn,
            price = product.price,
            quantity = quantity.coerceIn(1L, product.stock.coerceAtLeast(1L)),
            imageUrl = product.imageUrl,
            presetDrawable = product.presetDrawable
        )
    }

    fun clearBuyNow() {
        _buyNowItem.value = null
    }

    fun applyCoupon(code: String, subtotal: Double) {
        viewModelScope.launch {
            catalogRepository.validateCoupon(code)
                .onSuccess { coupon ->
                    if (subtotal < coupon.minOrderAmount) {
                        _events.tryEmit("এই কুপনের জন্য ন্যূনতম ৳${coupon.minOrderAmount.toInt()} টাকার অর্ডার প্রয়োজন")
                    } else {
                        _appliedCoupon.value = coupon
                        _events.tryEmit("কুপন ${coupon.code} প্রয়োগ হয়েছে!")
                    }
                }
                .onFailure {
                    _events.tryEmit(it.localizedMessage ?: "কুপন কোড সঠিক নয়")
                }
        }
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
    }

    fun placeOrder(
        items: List<OrderItemSnapshot>,
        address: Address,
        subtotal: Double,
        deliveryCharge: Double,
        discountAmount: Double,
        couponCode: String?,
        paymentMethod: PaymentMethod,
        mfsSenderNumber: String?,
        mfsTrxId: String?,
        notes: String?,
        fromBuyNow: Boolean,
        customerName: String? = null,
        customerPhone: String? = null,
        onOrderSuccess: (String) -> Unit
    ) {
        if (_isSubmittingOrder.value) return
        _isSubmittingOrder.value = true
        viewModelScope.launch {
            customerRepository.placeOrder(
                items = items,
                address = address,
                subtotal = subtotal,
                deliveryCharge = deliveryCharge,
                discountAmount = discountAmount,
                couponCode = couponCode,
                paymentMethod = paymentMethod,
                mfsSenderNumber = mfsSenderNumber,
                mfsTrxId = mfsTrxId,
                notes = notes,
                clearCartAfterOrder = !fromBuyNow,
                customerNameOverride = customerName,
                customerPhoneOverride = customerPhone
            ).onSuccess { orderNumber ->
                _isSubmittingOrder.value = false
                if (fromBuyNow) _buyNowItem.value = null
                _appliedCoupon.value = null
                _events.tryEmit("অর্ডার সফল হয়েছে: $orderNumber")
                onOrderSuccess(orderNumber)
            }.onFailure { err ->
                _isSubmittingOrder.value = false
                _events.tryEmit(err.localizedMessage ?: "অর্ডার সম্পন্ন করা যায়নি")
            }
        }
    }

    fun submitSupportTicket(
        category: SupportCategory,
        orderNumber: String?,
        subject: String,
        message: String,
        phone: String,
        onSuccess: () -> Unit = {}
    ) {
        if (_isSubmittingTicket.value) return
        _isSubmittingTicket.value = true
        viewModelScope.launch {
            val user = Firebase.auth.currentUser
            val profile = userProfile.value
            val ticket = SupportTicket(
                customerName = profile?.displayName?.ifBlank { user?.displayName.orEmpty() }
                    ?: user?.displayName.orEmpty(),
                customerEmail = user?.email.orEmpty(),
                customerPhone = phone.ifBlank { profile?.phone.orEmpty() },
                category = category.name,
                orderNumber = orderNumber?.takeIf { it.isNotBlank() },
                subject = subject,
                message = message
            )
            customerRepository.submitSupportTicket(ticket)
                .onSuccess {
                    _isSubmittingTicket.value = false
                    _events.tryEmit("আপনার বার্তা/টিকিট পাঠানো হয়েছে")
                    onSuccess()
                }
                .onFailure { err ->
                    _isSubmittingTicket.value = false
                    _events.tryEmit(err.localizedMessage ?: "বার্তা পাঠানো যায়নি")
                }
        }
    }

    fun cancelPendingOrder(orderId: String) {
        viewModelScope.launch {
            customerRepository.cancelPendingOrder(orderId)
                .onSuccess { _events.tryEmit("অর্ডার বাতিল করা হয়েছে") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "অর্ডার বাতিল করা যায়নি") }
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            customerRepository.markNotificationRead(notificationId)
        }
    }

    fun updateProfilePhone(phone: String, languageCode: String) {
        viewModelScope.launch {
            customerRepository.updateProfileDetails(phone, languageCode)
                .onSuccess { _events.tryEmit("প্রোফাইল আপডেট হয়েছে") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "প্রোফাইল আপডেট ব্যর্থ") }
        }
    }

    fun updateAccountInformation(
        displayName: String,
        phone: String,
        gender: UserGender,
        dateOfBirth: String,
        preferredLanguage: String? = null,
        onSaved: () -> Unit = {}
    ) {
        if (_isSavingAccount.value) return
        _isSavingAccount.value = true
        viewModelScope.launch {
            customerRepository.updateAccountInformation(
                displayName = displayName,
                phone = phone,
                gender = gender,
                dateOfBirth = dateOfBirth,
                preferredLanguage = preferredLanguage
            ).onSuccess {
                _isSavingAccount.value = false
                _events.tryEmit("অ্যাকাউন্ট তথ্য সফলভাবে আপডেট হয়েছে")
                onSaved()
            }.onFailure { err ->
                _isSavingAccount.value = false
                _events.tryEmit(err.localizedMessage ?: "অ্যাকাউন্ট তথ্য আপডেট ব্যর্থ")
            }
        }
    }

    fun updateNotificationSettings(
        masterEnabled: Boolean,
        ordersEnabled: Boolean,
        chatEnabled: Boolean,
        promoEnabled: Boolean
    ) {
        viewModelScope.launch {
            customerRepository.updateNotificationSettings(
                masterEnabled = masterEnabled,
                ordersEnabled = ordersEnabled,
                chatEnabled = chatEnabled,
                promoEnabled = promoEnabled
            ).onSuccess {
                _events.tryEmit("নোটিফিকেশন সেটিংস সংরক্ষিত হয়েছে")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "নোটিফিকেশন সেটিংস সেভ ব্যর্থ")
            }
        }
    }

    fun submitAccountDeletion(
        reason: DeletionReason,
        customReasonText: String,
        details: String?,
        onCompleted: (AccountDeletionRequest) -> Unit
    ) {
        if (_isSubmittingDeletion.value) return
        _isSubmittingDeletion.value = true
        val currentOrders = (ordersState.value as? UiState.Success)?.data ?: emptyList()
        viewModelScope.launch {
            customerRepository.submitAccountDeletionRequest(
                reason = reason,
                customReasonText = customReasonText,
                details = details,
                orders = currentOrders
            ).onSuccess { req ->
                _isSubmittingDeletion.value = false
                _events.tryEmit(
                    if (req.hasPendingOrders) {
                        "চলমান অর্ডার থাকায় ডেলিভারি শেষে অ্যাকাউন্ট মুছে ফেলার অনুরোধ নির্ধারিত হয়েছে"
                    } else {
                        "অ্যাকাউন্ট মুছে ফেলার অনুরোধ ও ডাটা প্রক্রিয়াকরণ সম্পন্ন হয়েছে"
                    }
                )
                onCompleted(req)
            }.onFailure { err ->
                _isSubmittingDeletion.value = false
                _events.tryEmit(err.localizedMessage ?: "অনুরোধ জমা দেওয়া যায়নি")
            }
        }
    }

    fun cancelDeletionRequest(requestId: String) {
        viewModelScope.launch {
            customerRepository.cancelAccountDeletionRequest(requestId)
                .onSuccess { _events.tryEmit("অ্যাকাউন্ট মুছে ফেলার অনুরোধ বাতিল হয়েছে") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "অনুরোধ বাতিল করা যায়নি") }
        }
    }
}
