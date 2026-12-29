package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.ImageStorage
import com.example.core.LocationHelper
import com.example.core.t
import com.example.data.AccountStatus
import com.example.data.AppLang
import com.example.data.AppSettingsEntity
import com.example.data.CartItemDetail
import com.example.data.CartItemEntity
import com.example.data.DeliveryAddressEntity
import com.example.data.MarketPriceEntity
import com.example.data.NotificationEntity
import com.example.data.OrderEntity
import com.example.data.OrderStatus
import com.example.data.OrderWithItems
import com.example.data.PaymentMethod
import com.example.data.PaymentStatus
import com.example.data.RatingEntity
import com.example.data.SabziDatabase
import com.example.data.SabziRepository
import com.example.data.SessionState
import com.example.data.SessionStore
import com.example.data.UserEntity
import com.example.data.UserRole
import com.example.data.VegCategory
import com.example.data.VegetableEntity
import android.net.Uri
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SabziViewModel(application: Application) : AndroidViewModel(application) {
    private val db = SabziDatabase.getInstance(application)
    val repo = SabziRepository(application, db.sabziDao())
    private val sessionStore = SessionStore(application)

    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    val session: StateFlow<SessionState> = sessionStore.sessionFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        SessionState(),
    )

    val currentUser: StateFlow<UserEntity?> = session.flatMapLatest { s ->
        val uid = s.currentUserId
        if (uid.isNullOrBlank()) flowOf(null) else repo.observeUser(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val marketPrices: StateFlow<List<MarketPriceEntity>> = repo.marketPrices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val availableVegetables: StateFlow<List<VegetableEntity>> = repo.availableVegetables
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allVegetables: StateFlow<List<VegetableEntity>> = repo.allVegetables
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val farmers: StateFlow<List<UserEntity>> = repo.farmers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val customers: StateFlow<List<UserEntity>> = repo.customers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allRatings: StateFlow<List<RatingEntity>> = repo.allRatings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val settings: StateFlow<AppSettingsEntity> = repo.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppSettingsEntity())

    val allOrders: StateFlow<List<OrderWithItems>> = repo.observeAllOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val cartDetails: StateFlow<List<CartItemDetail>> = currentUser.flatMapLatest { u ->
        if (u == null || u.role != UserRole.CUSTOMER) flowOf(emptyList()) else repo.observeCartDetails(u.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val customerOrders: StateFlow<List<OrderWithItems>> = currentUser.flatMapLatest { u ->
        if (u == null || u.role != UserRole.CUSTOMER) flowOf(emptyList()) else repo.observeCustomerOrders(u.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val farmerOrders: StateFlow<List<OrderWithItems>> = currentUser.flatMapLatest { u ->
        if (u == null || u.role != UserRole.FARMER) flowOf(emptyList()) else repo.observeFarmerOrders(u.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val farmerVegetables: StateFlow<List<VegetableEntity>> = currentUser.flatMapLatest { u ->
        if (u == null || u.role != UserRole.FARMER) flowOf(emptyList()) else repo.observeFarmerVegetables(u.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val farmerRatings: StateFlow<List<RatingEntity>> = currentUser.flatMapLatest { u ->
        if (u == null || u.role != UserRole.FARMER) flowOf(emptyList()) else repo.observeFarmerRatings(u.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val addresses: StateFlow<List<DeliveryAddressEntity>> = currentUser.flatMapLatest { u ->
        if (u == null) flowOf(emptyList()) else repo.observeAddresses(u.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = currentUser.flatMapLatest { u ->
        if (u == null) flowOf(emptyList()) else repo.observeNotifications(u.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _toast = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toast = _toast.asSharedFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    init {
        viewModelScope.launch {
            SabziDatabase.seedIfNeeded(db)
            _ready.value = true
        }
    }

    private fun currentLang(): AppLang = session.value.lang

    fun clearAuthError() { _authError.value = null }

    fun selectLanguage(lang: AppLang) {
        viewModelScope.launch {
            sessionStore.setLanguage(lang)
        }
    }

    fun login(mobile: String, password: String) {
        viewModelScope.launch {
            _authError.value = null
            repo.login(mobile, password)
                .onSuccess { user ->
                    sessionStore.setCurrentUser(user.id)
                    _toast.tryEmit(t(currentLang(), "Welcome, ${user.fullName}!", "स्वागत है, ${user.fullName}!"))
                }
                .onFailure { err ->
                    _authError.value = err.message ?: t(currentLang(), "Login failed", "लॉगिन विफल")
                }
        }
    }

    fun register(
        fullName: String,
        mobile: String,
        password: String,
        role: UserRole,
        village: String,
        fullAddress: String,
        photoPath: String?,
        lat: Double,
        lng: Double,
    ) {
        viewModelScope.launch {
            _authError.value = null
            repo.register(fullName, mobile, password, role, village, fullAddress, photoPath, lat, lng)
                .onSuccess { user ->
                    sessionStore.setCurrentUser(user.id)
                    _toast.tryEmit(t(currentLang(), "Account created!", "खाता बन गया!"))
                }
                .onFailure { err ->
                    _authError.value = err.message ?: t(currentLang(), "Registration failed", "पंजीकरण विफल")
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            sessionStore.setCurrentUser(null)
            _authError.value = null
        }
    }

    suspend fun savePickedImage(context: Context, uri: Uri, prefix: String): String? =
        ImageStorage.savePickedImage(context, uri, prefix)

    suspend fun fetchGps(context: Context) = LocationHelper.fetchCurrentLocation(context)

    fun addToCart(veg: VegetableEntity, qtyKg: Double = 0.5) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repo.addToCart(user.id, veg, qtyKg)
                .onSuccess {
                    val label = if (currentLang() == AppLang.HI) veg.nameHi else veg.nameEn
                    _toast.tryEmit(t(currentLang(), "$label added to cart", "$label कार्ट में जोड़ा गया"))
                }
                .onFailure { err ->
                    _toast.tryEmit(err.message ?: t(currentLang(), "Could not add", "जोड़ने में त्रुटि"))
                }
        }
    }

    fun updateCartQty(item: CartItemEntity, veg: VegetableEntity, newQty: Double) {
        viewModelScope.launch {
            repo.updateCartQty(item, veg, newQty)
                .onFailure { err -> _toast.tryEmit(err.message ?: "Error") }
        }
    }

    fun removeCartItem(item: CartItemEntity) {
        viewModelScope.launch { repo.removeCartItem(item) }
    }

    fun placeOrder(address: DeliveryAddressEntity, paymentMethod: PaymentMethod, onDone: () -> Unit) {
        val user = currentUser.value ?: return
        val items = cartDetails.value
        viewModelScope.launch {
            repo.placeOrdersFromCart(user, items, address, paymentMethod, currentLang())
                .onSuccess { created ->
                    _toast.tryEmit(
                        t(
                            currentLang(),
                            "${created.size} order(s) placed! Pay after delivery only.",
                            "${created.size} ऑर्डर दिया गया! केवल डिलीवरी के बाद भुगतान।"
                        )
                    )
                    onDone()
                }
                .onFailure { err ->
                    _toast.tryEmit(err.message ?: t(currentLang(), "Order failed", "ऑर्डर विफल"))
                }
        }
    }

    fun saveAddress(address: DeliveryAddressEntity) {
        viewModelScope.launch {
            repo.saveAddress(address)
            _toast.tryEmit(t(currentLang(), "Address saved", "पता सहेजा गया"))
        }
    }

    fun setDefaultAddress(addressId: Long) {
        val uid = currentUser.value?.id ?: return
        viewModelScope.launch { repo.setDefaultAddress(uid, addressId) }
    }

    fun deleteAddress(address: DeliveryAddressEntity) {
        viewModelScope.launch { repo.deleteAddress(address) }
    }

    fun updateProfilePhoto(path: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repo.updateUserProfile(user.copy(profilePhotoPath = path))
            _toast.tryEmit(t(currentLang(), "Profile photo updated", "प्रोफ़ाइल फोटो अपडेट हुई"))
        }
    }

    fun updateFarmerLocation(village: String, fullAddress: String, lat: Double, lng: Double) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repo.updateUserProfile(
                user.copy(village = village.trim(), fullAddress = fullAddress.trim(), latitude = lat, longitude = lng)
            )
            _toast.tryEmit(t(currentLang(), "Location updated", "लोकेशन अपडेट हो गई"))
        }
    }

    // Farmer Actions
    fun saveFarmerVegetable(
        marketPrice: MarketPriceEntity,
        pricePerKg: Double,
        availableKg: Double,
        customPhotoPath: String?,
        existingId: Long? = null,
        drawableName: String? = null,
        onResult: (Result<Unit>) -> Unit,
    ) {
        val farmer = currentUser.value ?: return
        viewModelScope.launch {
            val res = repo.saveFarmerVegetable(
                farmer = farmer,
                marketPrice = marketPrice,
                sellingPricePerKg = pricePerKg,
                availableKg = availableKg,
                customPhotoPath = customPhotoPath,
                existingId = existingId,
                drawableName = drawableName,
            )
            res.onSuccess {
                _toast.tryEmit(t(currentLang(), "Vegetable saved!", "सब्ज़ी सहेजी गई!"))
            }
            onResult(res)
        }
    }

    fun updateVegPriceStock(veg: VegetableEntity, price: Double, stock: Double, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val res = repo.updateVegetablePriceAndStock(veg, price, stock)
            res.onSuccess {
                _toast.tryEmit(t(currentLang(), "Price & stock updated", "भाव व स्टॉक अपडेट हुआ"))
            }
            onResult(res)
        }
    }

    fun removeVegetable(veg: VegetableEntity) {
        viewModelScope.launch {
            repo.removeVegetable(veg)
            _toast.tryEmit(t(currentLang(), "Vegetable removed", "सब्ज़ी हटाई गई"))
        }
    }

    fun farmerAcceptOrder(order: OrderEntity) {
        viewModelScope.launch {
            repo.farmerAcceptOrder(order, currentLang())
            _toast.tryEmit(t(currentLang(), "Accepted! Sent to Admin for confirmation.", "स्वीकार किया! एडमिन पुष्टि हेतु भेजा।"))
        }
    }

    fun farmerRejectOrder(order: OrderEntity, reason: String) {
        viewModelScope.launch {
            repo.farmerRejectOrder(order, reason, currentLang())
            _toast.tryEmit(t(currentLang(), "Order rejected", "ऑर्डर अस्वीकृत"))
        }
    }

    // Customer Post-Delivery
    fun customerConfirmReceipt(order: OrderEntity) {
        viewModelScope.launch {
            repo.customerConfirmReceipt(order, currentLang())
            _toast.tryEmit(t(currentLang(), "Receipt confirmed! Thank you.", "प्राप्ति की पुष्टि हुई! धन्यवाद।"))
        }
    }

    fun submitRating(
        order: OrderEntity,
        stars: Int,
        feedback: String,
        wasFresh: Boolean,
        wasQualityGood: Boolean,
        wasQuantityCorrect: Boolean,
        wasDeliverySatisfactory: Boolean,
        onDone: () -> Unit,
    ) {
        val customer = currentUser.value ?: return
        viewModelScope.launch {
            repo.submitRating(order, customer, stars, feedback, wasFresh, wasQualityGood, wasQuantityCorrect, wasDeliverySatisfactory)
                .onSuccess {
                    _toast.tryEmit(t(currentLang(), "Thank you for rating!", "रेटिंग देने के लिए धन्यवाद!"))
                    onDone()
                }
                .onFailure { err ->
                    _toast.tryEmit(err.message ?: "Rating error")
                }
        }
    }

    // Admin Actions
    fun adminConfirmOrder(order: OrderEntity) {
        viewModelScope.launch {
            repo.adminConfirmOrder(order, currentLang())
            _toast.tryEmit(t(currentLang(), "Order confirmed & customer notified!", "ऑर्डर की पुष्टि हो गई!"))
        }
    }

    fun adminCancelOrder(order: OrderEntity, reason: String) {
        viewModelScope.launch {
            repo.adminRejectOrCancelOrder(order, reason, currentLang())
            _toast.tryEmit(t(currentLang(), "Order cancelled", "ऑर्डर रद्द किया गया"))
        }
    }

    fun adminAdvanceStatus(order: OrderEntity, status: OrderStatus) {
        viewModelScope.launch {
            repo.adminAdvanceStatus(order, status, currentLang())
            _toast.tryEmit(t(currentLang(), "Status updated", "स्थिति अपडेट हुई"))
        }
    }

    fun updateOrderPayment(order: OrderEntity, method: PaymentMethod, paymentStatus: PaymentStatus) {
        viewModelScope.launch {
            repo.updateOrderPayment(order, method, paymentStatus, currentLang())
            _toast.tryEmit(t(currentLang(), "Payment updated", "भुगतान स्थिति अपडेट हुई"))
        }
    }

    fun upsertMarketPrice(
        existingId: Long?,
        nameEn: String,
        nameHi: String,
        category: VegCategory,
        villagePrice: Double,
        maxPrice: Double,
        marketName: String,
        location: String,
        onResult: (Result<Unit>) -> Unit,
    ) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repo.upsertMarketPrice(existingId, nameEn, nameHi, category, villagePrice, maxPrice, marketName, location, admin.id)
            res.onSuccess {
                _toast.tryEmit(t(currentLang(), "Approved market price saved", "मंडी भाव सहेजा गया"))
            }
            onResult(res)
        }
    }

    fun updateAccountStatus(userId: String, status: AccountStatus) {
        viewModelScope.launch {
            repo.updateAccountStatus(userId, status)
            _toast.tryEmit(t(currentLang(), "Account status updated", "खाते की स्थिति अपडेट हुई"))
        }
    }

    fun saveSettings(settings: AppSettingsEntity) {
        viewModelScope.launch {
            repo.saveSettings(settings)
            _toast.tryEmit(t(currentLang(), "Settings saved", "सेटिंग्स सहेजी गईं"))
        }
    }

    fun markNotificationsRead() {
        val uid = currentUser.value?.id ?: return
        viewModelScope.launch { repo.markNotificationsRead(uid) }
    }
}
