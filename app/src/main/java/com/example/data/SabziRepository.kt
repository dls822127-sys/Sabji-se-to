package com.example.data

import android.content.Context
import com.example.core.NotificationHelper
import com.example.core.SecurityUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class SabziRepository(
    private val context: Context,
    private val dao: SabziDao,
) {
    val marketPrices: Flow<List<MarketPriceEntity>> = dao.observeMarketPrices()
    val availableVegetables: Flow<List<VegetableEntity>> = dao.observeAvailableVegetables()
    val allVegetables: Flow<List<VegetableEntity>> = dao.observeAllVegetables()
    val allUsers: Flow<List<UserEntity>> = dao.observeAllUsers()
    val farmers: Flow<List<UserEntity>> = dao.observeUsersByRole(UserRole.FARMER)
    val customers: Flow<List<UserEntity>> = dao.observeUsersByRole(UserRole.CUSTOMER)
    val allRatings: Flow<List<RatingEntity>> = dao.observeAllRatings()
    val settings: Flow<AppSettingsEntity> = dao.observeSettings().map { it ?: AppSettingsEntity() }

    fun observeUser(userId: String): Flow<UserEntity?> = dao.observeUser(userId)
    fun observeFarmerVegetables(farmerId: String): Flow<List<VegetableEntity>> = dao.observeFarmerVegetables(farmerId)
    fun observeAddresses(userId: String): Flow<List<DeliveryAddressEntity>> = dao.observeAddresses(userId)
    fun observeNotifications(userId: String): Flow<List<NotificationEntity>> = dao.observeNotifications(userId)
    fun observeFarmerRatings(farmerId: String): Flow<List<RatingEntity>> = dao.observeFarmerRatings(farmerId)

    fun observeCartDetails(customerId: String): Flow<List<CartItemDetail>> =
        combine(dao.observeCart(customerId), dao.observeAllVegetables()) { cart, vegs ->
            val vegMap = vegs.associateBy { it.id }
            cart.mapNotNull { item -> vegMap[item.vegetableId]?.let { CartItemDetail(item, it) } }
        }

    fun observeCustomerOrders(customerId: String): Flow<List<OrderWithItems>> =
        combine(dao.observeCustomerOrders(customerId), dao.observeAllOrderItems()) { orders, items ->
            val byOrder = items.groupBy { it.orderId }
            orders.map { OrderWithItems(it, byOrder[it.id].orEmpty()) }
        }

    fun observeFarmerOrders(farmerId: String): Flow<List<OrderWithItems>> =
        combine(dao.observeFarmerOrders(farmerId), dao.observeAllOrderItems()) { orders, items ->
            val byOrder = items.groupBy { it.orderId }
            orders.map { OrderWithItems(it, byOrder[it.id].orEmpty()) }
        }

    fun observeAllOrders(): Flow<List<OrderWithItems>> =
        combine(dao.observeAllOrders(), dao.observeAllOrderItems()) { orders, items ->
            val byOrder = items.groupBy { it.orderId }
            orders.map { OrderWithItems(it, byOrder[it.id].orEmpty()) }
        }

    // ---- Auth ----
    suspend fun login(mobile: String, password: String): Result<UserEntity> {
        val cleanMobile = mobile.trim()
        if (cleanMobile.length < 10) return Result.failure(IllegalArgumentException("Enter a valid 10-digit mobile number."))
        val user = dao.getUserByMobile(cleanMobile)
            ?: return Result.failure(IllegalArgumentException("Account not found for this mobile number."))
        if (user.accountStatus == AccountStatus.SUSPENDED) {
            return Result.failure(IllegalStateException("This account has been suspended by Admin."))
        }
        val ok = SecurityUtils.verifyPassword(password, user.passwordSalt, user.passwordHash)
        return if (ok) Result.success(user) else Result.failure(IllegalArgumentException("Incorrect password."))
    }

    suspend fun register(
        fullName: String,
        mobile: String,
        password: String,
        role: UserRole,
        village: String,
        fullAddress: String,
        profilePhotoPath: String?,
        latitude: Double = 0.0,
        longitude: Double = 0.0,
    ): Result<UserEntity> {
        val cleanMobile = mobile.trim()
        if (fullName.isBlank()) return Result.failure(IllegalArgumentException("Full name is required."))
        if (cleanMobile.length != 10 || !cleanMobile.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("Mobile number must be 10 digits."))
        }
        if (password.length < 4) return Result.failure(IllegalArgumentException("Password must be at least 4 characters."))
        if (village.isBlank()) return Result.failure(IllegalArgumentException("Village is required."))
        if (fullAddress.isBlank()) return Result.failure(IllegalArgumentException("Full address is required."))
        if (dao.getUserByMobile(cleanMobile) != null) {
            return Result.failure(IllegalStateException("This mobile number is already registered."))
        }

        val salt = SecurityUtils.generateSalt()
        val user = UserEntity(
            id = "${role.name.lowercase()}_${UUID.randomUUID().toString().take(8)}",
            fullName = fullName.trim(),
            mobile = cleanMobile,
            passwordHash = SecurityUtils.hashPassword(password, salt),
            passwordSalt = salt,
            role = role,
            village = village.trim(),
            fullAddress = fullAddress.trim(),
            latitude = latitude,
            longitude = longitude,
            profilePhotoPath = profilePhotoPath,
            accountStatus = AccountStatus.ACTIVE,
        )
        dao.insertUser(user)
        if (role == UserRole.CUSTOMER) {
            dao.insertAddress(
                DeliveryAddressEntity(
                    userId = user.id,
                    label = "Home / घर",
                    houseNumber = "",
                    village = user.village,
                    landmark = "",
                    fullAddress = user.fullAddress,
                    mobile = user.mobile,
                    latitude = latitude,
                    longitude = longitude,
                    isDefault = true,
                )
            )
        }
        return Result.success(user)
    }

    suspend fun updateUserProfile(user: UserEntity) {
        dao.updateUser(user)
    }

    // ---- Address ----
    suspend fun saveAddress(address: DeliveryAddressEntity) {
        if (address.isDefault) dao.clearDefaultAddresses(address.userId)
        val id = dao.insertAddress(address)
        if (address.isDefault) dao.markDefaultAddress(id)
    }

    suspend fun setDefaultAddress(userId: String, addressId: Long) {
        dao.clearDefaultAddresses(userId)
        dao.markDefaultAddress(addressId)
    }

    suspend fun deleteAddress(address: DeliveryAddressEntity) = dao.deleteAddress(address)

    // ---- Cart ----
    suspend fun addToCart(customerId: String, veg: VegetableEntity, qtyKg: Double = 0.5): Result<Unit> {
        if (!veg.isAvailable || veg.availableKg <= 0.0) {
            return Result.failure(IllegalStateException("This vegetable is currently out of stock."))
        }
        val existing = dao.getCartItem(customerId, veg.id)
        val newQty = (existing?.quantityKg ?: 0.0) + qtyKg
        if (newQty > veg.availableKg) {
            return Result.failure(IllegalArgumentException("Only ${formatKg(veg.availableKg)} kg available."))
        }
        if (existing == null) {
            dao.insertCartItem(CartItemEntity(customerId = customerId, vegetableId = veg.id, quantityKg = newQty))
        } else {
            dao.updateCartItem(existing.copy(quantityKg = newQty))
        }
        return Result.success(Unit)
    }

    suspend fun updateCartQty(cartItem: CartItemEntity, veg: VegetableEntity, newQtyKg: Double): Result<Unit> {
        if (newQtyKg <= 0.0) {
            dao.deleteCartItem(cartItem)
            return Result.success(Unit)
        }
        if (newQtyKg > veg.availableKg) {
            return Result.failure(IllegalArgumentException("Max available stock is ${formatKg(veg.availableKg)} kg."))
        }
        dao.updateCartItem(cartItem.copy(quantityKg = newQtyKg))
        return Result.success(Unit)
    }

    suspend fun removeCartItem(item: CartItemEntity) = dao.deleteCartItem(item)

    // ---- Place Order (Pay After Delivery Only — Groups by Farmer cleanly) ----
    suspend fun placeOrdersFromCart(
        customer: UserEntity,
        cartDetails: List<CartItemDetail>,
        address: DeliveryAddressEntity,
        paymentMethod: PaymentMethod,
        lang: AppLang,
    ): Result<List<OrderEntity>> {
        if (cartDetails.isEmpty()) return Result.failure(IllegalArgumentException("Cart is empty."))
        val settings = dao.getSettings() ?: AppSettingsEntity()
        val grouped = cartDetails.groupBy { it.vegetable.farmerId }
        val createdOrders = mutableListOf<OrderEntity>()

        for ((farmerId, groupItems) in grouped) {
            val farmer = dao.getUserById(farmerId)
            val itemsTotal = groupItems.sumOf { it.lineTotal }
            val deliveryCharge = if (settings.deliveryChargeEnabled) settings.defaultDeliveryCharge else 0.0
            val commission = if (settings.commissionEnabled) itemsTotal * (settings.commissionPercent / 100.0) else 0.0
            val grandTotal = itemsTotal + deliveryCharge
            val dist = if (farmer != null) {
                SecurityUtils.distanceKm(farmer.latitude, farmer.longitude, address.latitude, address.longitude)
            } else 0.0
            val code = "SS-${(1000..9999).random()}"

            val order = OrderEntity(
                orderCode = code,
                customerId = customer.id,
                customerName = customer.fullName,
                customerMobile = address.mobile.ifBlank { customer.mobile },
                farmerId = farmerId,
                farmerName = farmer?.fullName ?: groupItems.first().vegetable.farmerName,
                farmerMobile = farmer?.mobile ?: groupItems.first().vegetable.farmerMobile,
                farmerVillage = farmer?.village ?: groupItems.first().vegetable.farmerVillage,
                deliveryAddress = address.fullAddress,
                houseNumber = address.houseNumber,
                landmark = address.landmark,
                deliveryVillage = address.village,
                deliveryLat = address.latitude,
                deliveryLng = address.longitude,
                distanceKm = dist,
                itemsTotal = itemsTotal,
                deliveryCharge = deliveryCharge,
                commissionAmount = commission,
                grandTotal = grandTotal,
                status = OrderStatus.PLACED,
                farmerConfirmed = false,
                adminConfirmed = false,
                paymentMethod = paymentMethod,
                paymentStatus = PaymentStatus.PENDING, // Strict pay-after-delivery rule
            )
            val orderId = dao.insertOrder(order)
            dao.insertOrderItems(
                groupItems.map { detail ->
                    OrderItemEntity(
                        orderId = orderId,
                        vegetableId = detail.vegetable.id,
                        vegNameEn = detail.vegetable.nameEn,
                        vegNameHi = detail.vegetable.nameHi,
                        quantityKg = detail.cartItem.quantityKg,
                        pricePerKg = detail.vegetable.pricePerKg,
                        lineTotal = detail.lineTotal,
                        farmerId = farmerId,
                    )
                }
            )

            // Deduct stock immediately
            for (detail in groupItems) {
                val updatedStock = (detail.vegetable.availableKg - detail.cartItem.quantityKg).coerceAtLeast(0.0)
                dao.updateVegetable(
                    detail.vegetable.copy(
                        availableKg = updatedStock,
                        isAvailable = updatedStock > 0.0,
                        updatedAt = System.currentTimeMillis(),
                    )
                )
            }

            createdOrders.add(order.copy(id = orderId))

            notifyUser(
                userId = customer.id,
                titleEn = "New Order Placed #$code",
                titleHi = "नया ऑर्डर #$code दिया गया",
                bodyEn = "Pay after delivery only (₹${grandTotal.toInt()}). Waiting for Farmer acceptance.",
                bodyHi = "केवल डिलीवरी के बाद भुगतान (₹${grandTotal.toInt()})। किसान की स्वीकृति की प्रतीक्षा है।",
                orderId = orderId,
                lang = lang,
            )
            notifyUser(
                userId = farmerId,
                titleEn = "New Order Received #$code",
                titleHi = "नया ऑर्डर प्राप्त हुआ #$code",
                bodyEn = "${customer.fullName} ordered ${groupItems.size} item(s). Please accept or reject.",
                bodyHi = "${customer.fullName} ने ${groupItems.size} सब्ज़ी ऑर्डर की हैं। कृपया स्वीकार या अस्वीकार करें।",
                orderId = orderId,
                lang = lang,
            )
        }
        dao.clearCart(customer.id)
        return Result.success(createdOrders)
    }

    // ---- Farmer Price-Controlled Vegetable CRUD ----
    suspend fun saveFarmerVegetable(
        farmer: UserEntity,
        marketPrice: MarketPriceEntity,
        sellingPricePerKg: Double,
        availableKg: Double,
        customPhotoPath: String?,
        existingId: Long? = null,
        drawableName: String? = null,
    ): Result<Unit> {
        if (sellingPricePerKg < 1.0) {
            return Result.failure(IllegalArgumentException("Selling price must be at least ₹1/kg."))
        }
        if (sellingPricePerKg > marketPrice.maxApprovedPrice) {
            return Result.failure(
                IllegalArgumentException(
                    "Price ₹${sellingPricePerKg.toInt()}/kg exceeds maximum approved market price of ₹${marketPrice.maxApprovedPrice.toInt()}/kg."
                )
            )
        }
        if (availableKg < 0.0) {
            return Result.failure(IllegalArgumentException("Available quantity cannot be negative."))
        }

        val resolvedDrawable = drawableName ?: guessDrawableForKey(marketPrice.vegKey)
        val veg = VegetableEntity(
            id = existingId ?: 0L,
            farmerId = farmer.id,
            farmerName = farmer.fullName,
            farmerVillage = farmer.village,
            farmerMobile = farmer.mobile,
            marketPriceId = marketPrice.id,
            nameEn = marketPrice.nameEn,
            nameHi = marketPrice.nameHi,
            category = marketPrice.category,
            pricePerKg = sellingPricePerKg,
            maxAllowedPrice = marketPrice.maxApprovedPrice,
            availableKg = availableKg,
            drawableName = resolvedDrawable,
            customPhotoPath = customPhotoPath,
            isPopular = false,
            isFresh = true,
            isAvailable = availableKg > 0.0,
            avgRating = if (farmer.avgRating > 0) farmer.avgRating else 4.5,
            ratingCount = farmer.ratingCount,
            updatedAt = System.currentTimeMillis(),
        )
        dao.insertVegetable(veg)
        return Result.success(Unit)
    }

    suspend fun removeVegetable(veg: VegetableEntity) {
        dao.deleteVegetable(veg)
    }

    suspend fun updateVegetablePriceAndStock(
        veg: VegetableEntity,
        newPricePerKg: Double,
        newStockKg: Double,
    ): Result<Unit> {
        val market = dao.getMarketPriceById(veg.marketPriceId)
        val maxAllowed = market?.maxApprovedPrice ?: veg.maxAllowedPrice
        if (newPricePerKg < 1.0) {
            return Result.failure(IllegalArgumentException("Minimum price is ₹1/kg."))
        }
        if (newPricePerKg > maxAllowed) {
            return Result.failure(
                IllegalArgumentException("Not allowed! Maximum approved price is ₹${maxAllowed.toInt()}/kg.")
            )
        }
        dao.updateVegetable(
            veg.copy(
                pricePerKg = newPricePerKg,
                maxAllowedPrice = maxAllowed,
                availableKg = newStockKg.coerceAtLeast(0.0),
                isAvailable = newStockKg > 0.0,
                updatedAt = System.currentTimeMillis(),
            )
        )
        return Result.success(Unit)
    }

    // ---- Double Order Confirmation & Status Flow ----
    suspend fun farmerAcceptOrder(order: OrderEntity, lang: AppLang) {
        dao.updateOrder(
            order.copy(
                status = OrderStatus.FARMER_ACCEPTED,
                farmerConfirmed = true,
                updatedAt = System.currentTimeMillis(),
            )
        )
        notifyUser(
            userId = order.customerId,
            titleEn = "Farmer Accepted #${order.orderCode}",
            titleHi = "किसान ने ऑर्डर #${order.orderCode} स्वीकार किया",
            bodyEn = "Step 1 complete! Waiting for Admin confirmation.",
            bodyHi = "चरण 1 पूरा! अब एडमिन पुष्टि की प्रतीक्षा है।",
            orderId = order.id,
            lang = lang,
        )
        notifyUser(
            userId = "admin_1",
            titleEn = "Double Check Pending #${order.orderCode}",
            titleHi = "एडमिन पुष्टि लंबित #${order.orderCode}",
            bodyEn = "Farmer ${order.farmerName} accepted. Confirm to notify customer.",
            bodyHi = "किसान ${order.farmerName} ने स्वीकार किया। कृपया अंतिम पुष्टि करें।",
            orderId = order.id,
            lang = lang,
        )
    }

    suspend fun farmerRejectOrder(order: OrderEntity, reason: String, lang: AppLang) {
        dao.updateOrder(
            order.copy(
                status = OrderStatus.REJECTED,
                farmerConfirmed = false,
                rejectionReason = reason,
                updatedAt = System.currentTimeMillis(),
            )
        )
        restoreStockForOrder(order.id)
        notifyUser(
            userId = order.customerId,
            titleEn = "Order Rejected #${order.orderCode}",
            titleHi = "ऑर्डर अस्वीकृत #${order.orderCode}",
            bodyEn = reason.ifBlank { "Farmer could not fulfill this order right now." },
            bodyHi = reason.ifBlank { "किसान अभी यह ऑर्डर पूरा नहीं कर सके।" },
            orderId = order.id,
            lang = lang,
        )
    }

    suspend fun adminConfirmOrder(order: OrderEntity, lang: AppLang) {
        dao.updateOrder(
            order.copy(
                status = OrderStatus.ADMIN_CONFIRMED,
                adminConfirmed = true,
                updatedAt = System.currentTimeMillis(),
            )
        )
        notifyUser(
            userId = order.customerId,
            titleEn = "Order Confirmed #${order.orderCode}!",
            titleHi = "ऑर्डर की पुष्टि हो गई #${order.orderCode}!",
            bodyEn = "Both Farmer and Admin confirmed your order. Fresh veggies will be packed shortly.",
            bodyHi = "किसान और एडमिन दोनों ने आपके ऑर्डर की पुष्टि कर दी है।",
            orderId = order.id,
            lang = lang,
        )
    }

    suspend fun adminRejectOrCancelOrder(order: OrderEntity, reason: String, lang: AppLang) {
        dao.updateOrder(
            order.copy(
                status = OrderStatus.CANCELLED,
                rejectionReason = reason,
                updatedAt = System.currentTimeMillis(),
            )
        )
        restoreStockForOrder(order.id)
        notifyUser(
            userId = order.customerId,
            titleEn = "Order Cancelled #${order.orderCode}",
            titleHi = "ऑर्डर रद्द #${order.orderCode}",
            bodyEn = reason.ifBlank { "Cancelled by Admin." },
            bodyHi = reason.ifBlank { "एडमिन द्वारा रद्द किया गया।" },
            orderId = order.id,
            lang = lang,
        )
    }

    suspend fun adminAdvanceStatus(order: OrderEntity, newStatus: OrderStatus, lang: AppLang) {
        dao.updateOrder(
            order.copy(
                status = newStatus,
                adminConfirmed = order.adminConfirmed || newStatus.stepIndex >= OrderStatus.ADMIN_CONFIRMED.stepIndex,
                farmerConfirmed = order.farmerConfirmed || newStatus.stepIndex >= OrderStatus.FARMER_ACCEPTED.stepIndex,
                updatedAt = System.currentTimeMillis(),
            )
        )
        when (newStatus) {
            OrderStatus.OUT_FOR_DELIVERY -> notifyUser(
                userId = order.customerId,
                titleEn = "Out for Delivery #${order.orderCode}",
                titleHi = "डिलीवरी के लिए निकला #${order.orderCode}",
                bodyEn = "Fresh vegetables are on the way! Keep Cash or UPI ready for doorstep payment.",
                bodyHi = "ताज़ी सब्ज़ियाँ रास्ते में हैं! कृपया डिलीवरी पर नकद या UPI तैयार रखें।",
                orderId = order.id,
                lang = lang,
            )
            OrderStatus.DELIVERED -> notifyUser(
                userId = order.customerId,
                titleEn = "Order Delivered #${order.orderCode}",
                titleHi = "ऑर्डर डिलीवर हो गया #${order.orderCode}",
                bodyEn = "Your order has been successfully delivered to your home. / आपका ऑर्डर आपके घर तक पहुँचा दिया गया है।",
                bodyHi = "आपका ऑर्डर आपके घर तक पहुँचा दिया गया है।",
                orderId = order.id,
                lang = lang,
            )
            else -> Unit
        }
    }

    suspend fun customerConfirmReceipt(order: OrderEntity, lang: AppLang) {
        val nextStatus = if (order.paymentStatus == PaymentStatus.COMPLETED) OrderStatus.SUCCESSFUL else order.status
        dao.updateOrder(
            order.copy(
                customerConfirmedReceipt = true,
                status = if (nextStatus == OrderStatus.DELIVERED) OrderStatus.SUCCESSFUL else nextStatus,
                updatedAt = System.currentTimeMillis(),
            )
        )
        notifyUser(
            userId = order.farmerId,
            titleEn = "Customer Received Order #${order.orderCode}",
            titleHi = "ग्राहक को ऑर्डर मिला #${order.orderCode}",
            bodyEn = "${order.customerName} confirmed home delivery.",
            bodyHi = "${order.customerName} ने डिलीवरी प्राप्त होने की पुष्टि की।",
            orderId = order.id,
            lang = lang,
        )
    }

    suspend fun updateOrderPayment(
        order: OrderEntity,
        method: PaymentMethod,
        paymentStatus: PaymentStatus,
        lang: AppLang,
    ) {
        val nextOrderStatus = if (paymentStatus == PaymentStatus.COMPLETED &&
            (order.status == OrderStatus.DELIVERED || order.customerConfirmedReceipt)
        ) {
            OrderStatus.SUCCESSFUL
        } else order.status
        dao.updateOrder(
            order.copy(
                paymentMethod = method,
                paymentStatus = paymentStatus,
                status = nextOrderStatus,
                updatedAt = System.currentTimeMillis(),
            )
        )
        if (paymentStatus == PaymentStatus.COMPLETED) {
            notifyUser(
                userId = order.customerId,
                titleEn = "Payment Completed #${order.orderCode}",
                titleHi = "भुगतान पूर्ण #${order.orderCode}",
                bodyEn = "Payment of ₹${order.grandTotal.toInt()} verified after delivery.",
                bodyHi = "डिलीवरी के बाद ₹${order.grandTotal.toInt()} का भुगतान सत्यापित हो गया।",
                orderId = order.id,
                lang = lang,
            )
        }
    }

    // ---- Ratings ----
    suspend fun submitRating(
        order: OrderEntity,
        customer: UserEntity,
        stars: Int,
        feedback: String,
        wasFresh: Boolean,
        wasQualityGood: Boolean,
        wasQuantityCorrect: Boolean,
        wasDeliverySatisfactory: Boolean,
    ): Result<Unit> {
        if (order.customerId != customer.id) {
            return Result.failure(IllegalStateException("Only the ordering customer can rate."))
        }
        if (order.status != OrderStatus.DELIVERED && order.status != OrderStatus.SUCCESSFUL) {
            return Result.failure(IllegalStateException("You can only rate delivered orders."))
        }
        if (order.isRated) {
            return Result.failure(IllegalStateException("You already rated this order."))
        }
        dao.insertRating(
            RatingEntity(
                orderId = order.id,
                customerId = customer.id,
                customerName = customer.fullName,
                farmerId = order.farmerId,
                stars = stars.coerceIn(1, 5),
                feedback = feedback.trim(),
                wasFresh = wasFresh,
                wasQualityGood = wasQualityGood,
                wasQuantityCorrect = wasQuantityCorrect,
                wasDeliverySatisfactory = wasDeliverySatisfactory,
            )
        )
        dao.updateOrder(order.copy(isRated = true, status = OrderStatus.SUCCESSFUL, updatedAt = System.currentTimeMillis()))

        // Update farmer average rating
        val farmer = dao.getUserById(order.farmerId)
        if (farmer != null) {
            val totalScore = (farmer.avgRating * farmer.ratingCount) + stars
            val newCount = farmer.ratingCount + 1
            val newAvg = ((totalScore / newCount) * 10.0).toInt() / 10.0
            dao.updateUserRating(farmer.id, newAvg, newCount)
            dao.updateFarmerVegRatings(farmer.id, newAvg, newCount)
        }
        return Result.success(Unit)
    }

    // ---- Admin Market Prices & Controls ----
    suspend fun upsertMarketPrice(
        existingId: Long?,
        nameEn: String,
        nameHi: String,
        category: VegCategory,
        localVillagePrice: Double,
        maxApprovedPrice: Double,
        marketName: String,
        location: String,
        adminId: String,
    ): Result<Unit> {
        if (nameEn.isBlank() || nameHi.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter both English and Hindi names."))
        }
        if (maxApprovedPrice < 1.0 || localVillagePrice < 1.0) {
            return Result.failure(IllegalArgumentException("Prices must be at least ₹1/kg."))
        }
        if (localVillagePrice > maxApprovedPrice) {
            return Result.failure(IllegalArgumentException("Village price cannot exceed max approved price."))
        }
        val today = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
        val key = nameEn.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_").trim('_')
        val entity = MarketPriceEntity(
            id = existingId ?: 0L,
            vegKey = key,
            nameEn = nameEn.trim(),
            nameHi = nameHi.trim(),
            category = category,
            localVillagePrice = localVillagePrice,
            maxApprovedPrice = maxApprovedPrice,
            marketName = marketName.trim().ifBlank { "Kisan Mandi" },
            location = location.trim().ifBlank { "Sitapur" },
            verifiedDate = today,
            updatedByAdminId = adminId,
        )
        val savedId = dao.insertMarketPrice(entity)
        // Propagate new max cap to farmer listings & clamp any exceeding prices
        val affected = dao.getVegetablesByMarketPrice(existingId ?: savedId)
        for (veg in affected) {
            val clamped = veg.pricePerKg.coerceAtMost(maxApprovedPrice)
            dao.updateVegetable(veg.copy(maxAllowedPrice = maxApprovedPrice, pricePerKg = clamped))
        }
        return Result.success(Unit)
    }

    suspend fun updateAccountStatus(userId: String, status: AccountStatus) {
        dao.updateAccountStatus(userId, status)
    }

    suspend fun saveSettings(settings: AppSettingsEntity) {
        dao.saveSettings(settings.copy(id = 1, updatedAt = System.currentTimeMillis()))
    }

    suspend fun markNotificationsRead(userId: String) {
        dao.markAllNotificationsRead(userId)
    }

    private suspend fun restoreStockForOrder(orderId: Long) {
        val items = dao.getOrderItems(orderId)
        for (item in items) {
            val veg = dao.getVegetableById(item.vegetableId) ?: continue
            dao.updateVegetable(
                veg.copy(
                    availableKg = veg.availableKg + item.quantityKg,
                    isAvailable = true,
                    updatedAt = System.currentTimeMillis(),
                )
            )
        }
    }

    private suspend fun notifyUser(
        userId: String,
        titleEn: String,
        titleHi: String,
        bodyEn: String,
        bodyHi: String,
        orderId: Long?,
        lang: AppLang,
    ) {
        val notifId = dao.insertNotification(
            NotificationEntity(
                userId = userId,
                titleEn = titleEn,
                titleHi = titleHi,
                bodyEn = bodyEn,
                bodyHi = bodyHi,
                orderId = orderId,
            )
        )
        NotificationHelper.showLocalNotification(
            context = context,
            title = if (lang == AppLang.HI) titleHi else titleEn,
            body = if (lang == AppLang.HI) bodyHi else bodyEn,
            notificationId = notifId.toInt(),
        )
    }

    companion object {
        fun formatKg(kg: Double): String =
            if (kg % 1.0 == 0.0) kg.toInt().toString() else String.format(Locale.US, "%.1f", kg)

        fun guessDrawableForKey(key: String): String = when {
            key.contains("potato") -> "img_veg_potato"
            key.contains("onion") -> "img_veg_onion"
            key.contains("tomato") -> "img_veg_tomato"
            key.contains("brinjal") || key.contains("eggplant") -> "img_veg_brinjal"
            key.contains("okra") || key.contains("bhindi") -> "img_veg_okra"
            key.contains("cauliflower") -> "img_veg_cauliflower"
            key.contains("cabbage") -> "img_veg_cabbage"
            key.contains("carrot") -> "img_veg_carrot"
            key.contains("pea") -> "img_veg_peas"
            key.contains("pumpkin") -> "img_veg_pumpkin"
            key.contains("bottle") || key.contains("lauki") -> "img_veg_bottle_gourd"
            key.contains("cucumber") -> "img_veg_cucumber"
            key.contains("bitter") || key.contains("karela") -> "img_veg_bitter_gourd"
            key.contains("chilli") || key.contains("mirch") -> "img_veg_chilli"
            key.contains("coriander") || key.contains("dhaniya") -> "img_veg_coriander"
            else -> "img_veg_greens"
        }
    }
}
