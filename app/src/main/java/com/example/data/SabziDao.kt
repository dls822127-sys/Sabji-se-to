package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.TypeConverter
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

class SabziConverters {
    @TypeConverter fun fromLang(v: AppLang): String = v.name
    @TypeConverter fun toLang(v: String): AppLang = runCatching { AppLang.valueOf(v) }.getOrDefault(AppLang.HI)

    @TypeConverter fun fromRole(v: UserRole): String = v.name
    @TypeConverter fun toRole(v: String): UserRole = runCatching { UserRole.valueOf(v) }.getOrDefault(UserRole.CUSTOMER)

    @TypeConverter fun fromAccountStatus(v: AccountStatus): String = v.name
    @TypeConverter fun toAccountStatus(v: String): AccountStatus = runCatching { AccountStatus.valueOf(v) }.getOrDefault(AccountStatus.ACTIVE)

    @TypeConverter fun fromCategory(v: VegCategory): String = v.name
    @TypeConverter fun toCategory(v: String): VegCategory = runCatching { VegCategory.valueOf(v) }.getOrDefault(VegCategory.DAILY)

    @TypeConverter fun fromOrderStatus(v: OrderStatus): String = v.name
    @TypeConverter fun toOrderStatus(v: String): OrderStatus = runCatching { OrderStatus.valueOf(v) }.getOrDefault(OrderStatus.PLACED)

    @TypeConverter fun fromPaymentStatus(v: PaymentStatus): String = v.name
    @TypeConverter fun toPaymentStatus(v: String): PaymentStatus = runCatching { PaymentStatus.valueOf(v) }.getOrDefault(PaymentStatus.PENDING)

    @TypeConverter fun fromPaymentMethod(v: PaymentMethod): String = v.name
    @TypeConverter fun toPaymentMethod(v: String): PaymentMethod = runCatching { PaymentMethod.valueOf(v) }.getOrDefault(PaymentMethod.CASH_ON_DELIVERY)
}

@Dao
interface SabziDao {
    // Users
    @Query("SELECT * FROM users WHERE mobile = :mobile LIMIT 1")
    suspend fun getUserByMobile(mobile: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUser(id: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE role = :role ORDER BY createdAt DESC")
    fun observeUsersByRole(role: UserRole): Flow<List<UserEntity>>

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET accountStatus = :status WHERE id = :userId")
    suspend fun updateAccountStatus(userId: String, status: AccountStatus)

    @Query("UPDATE users SET avgRating = :avg, ratingCount = :count WHERE id = :userId")
    suspend fun updateUserRating(userId: String, avg: Double, count: Int)

    // Market Prices
    @Query("SELECT * FROM market_prices ORDER BY nameEn ASC")
    fun observeMarketPrices(): Flow<List<MarketPriceEntity>>

    @Query("SELECT * FROM market_prices WHERE id = :id LIMIT 1")
    suspend fun getMarketPriceById(id: Long): MarketPriceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarketPrice(price: MarketPriceEntity): Long

    @Update
    suspend fun updateMarketPrice(price: MarketPriceEntity)

    // Vegetables
    @Query("SELECT * FROM vegetables WHERE isAvailable = 1 ORDER BY isPopular DESC, isFresh DESC, nameEn ASC")
    fun observeAvailableVegetables(): Flow<List<VegetableEntity>>

    @Query("SELECT * FROM vegetables ORDER BY updatedAt DESC")
    fun observeAllVegetables(): Flow<List<VegetableEntity>>

    @Query("SELECT * FROM vegetables WHERE farmerId = :farmerId ORDER BY updatedAt DESC")
    fun observeFarmerVegetables(farmerId: String): Flow<List<VegetableEntity>>

    @Query("SELECT * FROM vegetables WHERE id = :id LIMIT 1")
    suspend fun getVegetableById(id: Long): VegetableEntity?

    @Query("SELECT * FROM vegetables WHERE marketPriceId = :marketPriceId")
    suspend fun getVegetablesByMarketPrice(marketPriceId: Long): List<VegetableEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVegetable(veg: VegetableEntity): Long

    @Update
    suspend fun updateVegetable(veg: VegetableEntity)

    @Delete
    suspend fun deleteVegetable(veg: VegetableEntity)

    @Query("UPDATE vegetables SET avgRating = :avg, ratingCount = :count WHERE farmerId = :farmerId")
    suspend fun updateFarmerVegRatings(farmerId: String, avg: Double, count: Int)

    // Delivery Addresses
    @Query("SELECT * FROM delivery_addresses WHERE userId = :userId ORDER BY isDefault DESC, createdAt DESC")
    fun observeAddresses(userId: String): Flow<List<DeliveryAddressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddress(address: DeliveryAddressEntity): Long

    @Query("UPDATE delivery_addresses SET isDefault = 0 WHERE userId = :userId")
    suspend fun clearDefaultAddresses(userId: String)

    @Query("UPDATE delivery_addresses SET isDefault = 1 WHERE id = :addressId")
    suspend fun markDefaultAddress(addressId: Long)

    @Delete
    suspend fun deleteAddress(address: DeliveryAddressEntity)

    // Cart
    @Query("SELECT * FROM cart_items WHERE customerId = :customerId")
    fun observeCart(customerId: String): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE customerId = :customerId AND vegetableId = :vegetableId LIMIT 1")
    suspend fun getCartItem(customerId: String, vegetableId: Long): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(item: CartItemEntity): Long

    @Update
    suspend fun updateCartItem(item: CartItemEntity)

    @Delete
    suspend fun deleteCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE customerId = :customerId")
    suspend fun clearCart(customerId: String)

    // Orders
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE customerId = :customerId ORDER BY createdAt DESC")
    fun observeCustomerOrders(customerId: String): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE farmerId = :farmerId ORDER BY createdAt DESC")
    fun observeFarmerOrders(farmerId: String): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: Long): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Update
    suspend fun updateOrder(order: OrderEntity)

    // Order Items
    @Query("SELECT * FROM order_items")
    fun observeAllOrderItems(): Flow<List<OrderItemEntity>>

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    suspend fun getOrderItems(orderId: Long): List<OrderItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(items: List<OrderItemEntity>)

    // Ratings
    @Query("SELECT * FROM ratings ORDER BY createdAt DESC")
    fun observeAllRatings(): Flow<List<RatingEntity>>

    @Query("SELECT * FROM ratings WHERE farmerId = :farmerId ORDER BY createdAt DESC")
    fun observeFarmerRatings(farmerId: String): Flow<List<RatingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRating(rating: RatingEntity): Long

    // Notifications
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeNotifications(userId: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllNotificationsRead(userId: String)

    // Settings
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: AppSettingsEntity)
}
