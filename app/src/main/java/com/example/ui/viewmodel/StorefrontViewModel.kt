package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.unwrapFirestoreError
import com.example.data.local.LanguagePreferences
import com.example.data.repository.StoreCatalogRepository
import com.example.domain.model.Announcement
import com.example.domain.model.AppLanguage
import com.example.domain.model.Banner
import com.example.domain.model.Category
import com.example.domain.model.Product
import com.example.domain.model.StoreSettings
import com.example.domain.model.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ProductSortOption(val bn: String, val en: String) {
    POPULAR("জনপ্রিয়", "Popular"),
    PRICE_LOW_HIGH("কম দাম আগে", "Price: Low to High"),
    PRICE_HIGH_LOW("বেশি দাম আগে", "Price: High to Low"),
    DISCOUNT("সর্বোচ্চ ছাড়", "Biggest Discount")
}

data class GuestCartEntry(
    val product: Product,
    val quantity: Long
)

class StorefrontViewModel(
    private val catalogRepository: StoreCatalogRepository,
    private val languagePreferences: LanguagePreferences
) : ViewModel() {

    val storeSettings: StateFlow<StoreSettings> = catalogRepository.observeStoreSettings()
        .catch { emit(StoreSettings()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), StoreSettings())

    val categoriesState: StateFlow<UiState<List<Category>>> = catalogRepository.observeCategories()
        .map<List<Category>, UiState<List<Category>>> { UiState.Success(it.filter { cat -> cat.active }) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            emit(UiState.Error(root.message ?: "ক্যাটাগরি লোড করা যায়নি"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val bannersState: StateFlow<UiState<List<Banner>>> = catalogRepository.observeBanners()
        .map<List<Banner>, UiState<List<Banner>>> { UiState.Success(it.filter { b -> b.active }) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            emit(UiState.Error(root.message ?: "ব্যানার লোড করা যায়নি"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val productsState: StateFlow<UiState<List<Product>>> = catalogRepository.observeProducts()
        .map<List<Product>, UiState<List<Product>>> { UiState.Success(it.filter { p -> p.active }) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            emit(UiState.Error(root.message ?: "পণ্য লোড করা যায়নি"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val announcementsState: StateFlow<List<Announcement>> = catalogRepository.observeAnnouncements()
        .map { list -> list.filter { it.active } }
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<String?>(null)
    val selectedCategoryId: StateFlow<String?> = _selectedCategoryId.asStateFlow()

    private val _sortOption = MutableStateFlow(ProductSortOption.POPULAR)
    val sortOption: StateFlow<ProductSortOption> = _sortOption.asStateFlow()

    private val _onlyInStock = MutableStateFlow(false)
    val onlyInStock: StateFlow<Boolean> = _onlyInStock.asStateFlow()

    private val _guestCart = MutableStateFlow<Map<String, GuestCartEntry>>(emptyMap())
    val guestCart: StateFlow<Map<String, GuestCartEntry>> = _guestCart.asStateFlow()

    val appLanguage: StateFlow<AppLanguage> = combine(
        languagePreferences.languageFlow,
        storeSettings
    ) { userPref, settings ->
        userPref ?: AppLanguage.fromRaw(settings.defaultLanguage)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppLanguage.BN)

    val filteredProducts: StateFlow<List<Product>> = combine(
        productsState,
        _searchQuery,
        _selectedCategoryId,
        _sortOption,
        _onlyInStock
    ) { state, query, categoryId, sort, inStockOnly ->
        val all = (state as? UiState.Success)?.data ?: emptyList()
        val q = query.trim()
        all.filter { product ->
            val matchesCategory = categoryId == null || product.categoryId == categoryId
            val matchesStock = !inStockOnly || product.stock > 0L
            val matchesQuery = q.isBlank() ||
                product.titleBn.contains(q, ignoreCase = true) ||
                product.titleEn.contains(q, ignoreCase = true) ||
                product.categoryNameBn.contains(q, ignoreCase = true) ||
                product.descriptionBn.contains(q, ignoreCase = true) ||
                product.tags.any { it.contains(q, ignoreCase = true) }
            matchesCategory && matchesStock && matchesQuery
        }.let { list ->
            when (sort) {
                ProductSortOption.POPULAR -> list.sortedByDescending { it.soldCount }
                ProductSortOption.PRICE_LOW_HIGH -> list.sortedBy { it.price }
                ProductSortOption.PRICE_HIGH_LOW -> list.sortedByDescending { it.price }
                ProductSortOption.DISCOUNT -> list.sortedByDescending { it.discountPercent }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(categoryId: String?) {
        _selectedCategoryId.value = categoryId
    }

    fun setSortOption(option: ProductSortOption) {
        _sortOption.value = option
    }

    fun setOnlyInStock(inStock: Boolean) {
        _onlyInStock.value = inStock
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            languagePreferences.setLanguage(language)
        }
    }

    fun addToGuestCart(product: Product, quantity: Long = 1L) {
        _guestCart.update { current ->
            val existing = current[product.id]?.quantity ?: 0L
            val maxAllowed = product.stock.coerceAtLeast(1L).coerceAtMost(99L)
            val updatedQty = (existing + quantity).coerceIn(1L, maxAllowed)
            current + (product.id to GuestCartEntry(product, updatedQty))
        }
    }

    fun updateGuestCartQuantity(productId: String, newQty: Long) {
        _guestCart.update { current ->
            val existing = current[productId] ?: return@update current
            if (newQty <= 0L) current - productId
            else current + (productId to existing.copy(quantity = newQty.coerceIn(1L, 99L)))
        }
    }

    fun consumeGuestCart(): List<GuestCartEntry> {
        val entries = _guestCart.value.values.toList()
        _guestCart.value = emptyMap()
        return entries
    }
}
