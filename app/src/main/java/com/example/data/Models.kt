package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AppLang { HI, EN }

enum class UserRole { CUSTOMER, FARMER, ADMIN }

enum class AccountStatus { ACTIVE, PENDING, SUSPENDED }

enum class VegCategory { ALL, DAILY, GREENS, SEASONAL, HERBS }

enum class OrderStatus(val stepIndex: Int) {
    PLACED(0),
    FARMER_ACCEPTED(1),
    ADMIN_CONFIRMED(2),
    PREPARING(3),
    OUT_FOR_DELIVERY(4),
    DELIVERED(5),
    SUCCESSFUL(6),
    REJECTED(-1),
    CANCELLED(-2);

    val isTerminal: Boolean get() = this == SUCCESSFUL || this == REJECTED || this == CANCELLED
    val isActive: Boolean get() = stepIndex in 0..5
}

enum class PaymentStatus { PENDING, CASH_RECEIVED, UPI_RECEIVED, COMPLETED }

enum class PaymentMethod {
    CASH_ON_DELIVERY,
    UPI_AT_DELIVERY,
    GOOGLE_PAY,
    PHONE_PE,
    PAYTM,
    OTHER_UPI,
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val mobile: String,
    val passwordHash: String,
    val passwordSalt: String,
    val role: UserRole,
    val village: String,
    val fullAddress: String,
    val houseNumber: String = "",
    val landmark: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val profilePhotoPath: String? = null,
    val accountStatus: AccountStatus = AccountStatus.ACTIVE,
    val avgRating: Double = 0.0,
    val ratingCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "market_prices")
data class MarketPriceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vegKey: String,
    val nameEn: String,
    val nameHi: String,
    val category: VegCategory,
    val localVillagePrice: Double,
    val maxApprovedPrice: Double,
    val marketName: String,
    val location: String,
    val verifiedDate: String,
    val updatedByAdminId: String,
    val isActive: Boolean = true,
)

@Entity(tableName = "vegetables")
data class VegetableEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val farmerId: String,
    val farmerName: String,
    val farmerVillage: String,
    val farmerMobile: String,
    val marketPriceId: Long,
    val nameEn: String,
    val nameHi: String,
    val category: VegCategory,
    val pricePerKg: Double,
    val maxAllowedPrice: Double,
    val availableKg: Double,
    val drawableName: String,
    val customPhotoPath: String? = null,
    val isPopular: Boolean = false,
    val isFresh: Boolean = true,
    val isAvailable: Boolean = true,
    val avgRating: Double = 4.5,
    val ratingCount: Int = 0,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "delivery_addresses")
data class DeliveryAddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val label: String,
    val houseNumber: String,
    val village: String,
    val landmark: String,
    val fullAddress: String,
    val mobile: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val isDefault: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: String,
    val vegetableId: Long,
    val quantityKg: Double,
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderCode: String,
    val customerId: String,
    val customerName: String,
    val customerMobile: String,
    val farmerId: String,
    val farmerName: String,
    val farmerMobile: String,
    val farmerVillage: String,
    val deliveryAddress: String,
    val houseNumber: String,
    val landmark: String,
    val deliveryVillage: String,
    val deliveryLat: Double = 0.0,
    val deliveryLng: Double = 0.0,
    val distanceKm: Double = 0.0,
    val itemsTotal: Double,
    val deliveryCharge: Double = 0.0,
    val commissionAmount: Double = 0.0,
    val grandTotal: Double,
    val status: OrderStatus = OrderStatus.PLACED,
    val farmerConfirmed: Boolean = false,
    val adminConfirmed: Boolean = false,
    val customerConfirmedReceipt: Boolean = false,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH_ON_DELIVERY,
    val paymentStatus: PaymentStatus = PaymentStatus.PENDING,
    val rejectionReason: String = "",
    val isRated: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "order_items")
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val vegetableId: Long,
    val vegNameEn: String,
    val vegNameHi: String,
    val quantityKg: Double,
    val pricePerKg: Double,
    val lineTotal: Double,
    val farmerId: String,
)

@Entity(tableName = "ratings")
data class RatingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val customerId: String,
    val customerName: String,
    val farmerId: String,
    val stars: Int,
    val feedback: String,
    val wasFresh: Boolean,
    val wasQualityGood: Boolean,
    val wasQuantityCorrect: Boolean,
    val wasDeliverySatisfactory: Boolean,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val titleEn: String,
    val titleHi: String,
    val bodyEn: String,
    val bodyHi: String,
    val orderId: Long? = null,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val deliveryChargeEnabled: Boolean = false,
    val defaultDeliveryCharge: Double = 0.0,
    val commissionEnabled: Boolean = false,
    val commissionPercent: Double = 0.0,
    val activeMarketLocation: String = "Kisan Mandi, Sitapur",
    val merchantUpiId: String = "sabzisetu.mandi@upi",
    val deliveryBoysEnabled: Boolean = false,
    val multiVillageEnabled: Boolean = false,
    val analyticsEnabled: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)

data class CartItemDetail(
    val cartItem: CartItemEntity,
    val vegetable: VegetableEntity,
) {
    val lineTotal: Double get() = cartItem.quantityKg * vegetable.pricePerKg
}

data class OrderWithItems(
    val order: OrderEntity,
    val items: List<OrderItemEntity>,
)
