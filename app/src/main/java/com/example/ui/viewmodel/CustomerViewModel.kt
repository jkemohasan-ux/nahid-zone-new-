package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.OwnerConstants
import com.example.data.firebase.unwrapFirestoreError
import com.example.data.repository.AdminRepository
import com.example.data.repository.CustomerRepository
import com.example.data.repository.StoreCatalogRepository
import com.example.domain.model.Address
import com.example.domain.model.CartItem
import com.example.domain.model.Coupon
import com.example.domain.model.Order
import com.example.domain.model.OrderItemSnapshot
import com.example.domain.model.PaymentMethod
import com.example.domain.model.Product
import com.example.domain.model.UiState
import com.example.domain.model.UserNotification
import com.example.domain.model.UserProfile
import com.example.domain.model.WishlistItem
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CustomerViewModel(
    private val currentUserId: String,
    private val customerRepository: CustomerRepository,
    private val catalogRepository: StoreCatalogRepository,
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    val userProfile: StateFlow<UserProfile?> = customerRepository.observeUserProfile(currentUserId)
        .catch { emit(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val addressesState: StateFlow<UiState<List<Address>>> = customerRepository.observeAddresses(currentUserId)
        .map<List<Address>, UiState<List<Address>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            emit(UiState.Error(root.message ?: "ঠিকানা লোড করা যায়নি"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val cartState: StateFlow<UiState<List<CartItem>>> = customerRepository.observeCart(currentUserId)
        .map<List<CartItem>, UiState<List<CartItem>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            emit(UiState.Error(root.message ?: "কার্ট লোড করা যায়নি"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val wishlistState: StateFlow<UiState<List<WishlistItem>>> = customerRepository.observeWishlist(currentUserId)
        .map<List<WishlistItem>, UiState<List<WishlistItem>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            emit(UiState.Error(root.message ?: "উইশলিস্ট লোড করা যায়নি"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val notificationsState: StateFlow<UiState<List<UserNotification>>> = customerRepository.observeNotifications(currentUserId)
        .map<List<UserNotification>, UiState<List<UserNotification>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            emit(UiState.Error(root.message ?: "নোটিফিকেশন লোড করা যায়নি"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val ordersState: StateFlow<UiState<List<Order>>> = customerRepository.observeCustomerOrders(currentUserId)
        .map<List<Order>, UiState<List<Order>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            emit(UiState.Error(root.message ?: "অর্ডার তালিকা লোড করা যায়নি"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _buyNowItem = MutableStateFlow<OrderItemSnapshot?>(null)
    val buyNowItem: StateFlow<OrderItemSnapshot?> = _buyNowItem.asStateFlow()

    private val _appliedCoupon = MutableStateFlow<Coupon?>(null)
    val appliedCoupon: StateFlow<Coupon?> = _appliedCoupon.asStateFlow()

    private val _isSubmittingOrder = MutableStateFlow(false)
    val isSubmittingOrder: StateFlow<Boolean> = _isSubmittingOrder.asStateFlow()

    init {
        val currentUser = Firebase.auth.currentUser
        if (currentUser != null && currentUser.uid == currentUserId) {
            viewModelScope.launch {
                customerRepository.syncUserProfile(currentUser)
                if (OwnerConstants.isVerifiedOwner(currentUser)) {
                    adminRepository.ensureOwnerBootstrappedAndSeeded()
                }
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
                clearCartAfterOrder = !fromBuyNow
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
}
