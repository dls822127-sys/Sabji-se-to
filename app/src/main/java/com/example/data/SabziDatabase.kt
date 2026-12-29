package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.core.SecurityUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Database(
    entities = [
        UserEntity::class,
        MarketPriceEntity::class,
        VegetableEntity::class,
        DeliveryAddressEntity::class,
        CartItemEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        RatingEntity::class,
        NotificationEntity::class,
        AppSettingsEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(SabziConverters::class)
abstract class SabziDatabase : RoomDatabase() {
    abstract fun sabziDao(): SabziDao

    companion object {
        @Volatile private var instance: SabziDatabase? = null

        fun getInstance(context: Context): SabziDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SabziDatabase::class.java,
                    "sabzisetu.db",
                ).build().also { instance = it }
            }

        suspend fun seedIfNeeded(db: SabziDatabase) {
            val dao = db.sabziDao()
            if (dao.countUsers() > 0) return

            val today = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
            val now = System.currentTimeMillis()

            // Default Settings — zero commission, admin-managed delivery
            dao.saveSettings(
                AppSettingsEntity(
                    id = 1,
                    deliveryChargeEnabled = false,
                    defaultDeliveryCharge = 0.0,
                    commissionEnabled = false,
                    commissionPercent = 0.0,
                    activeMarketLocation = "Kisan Mandi, Sitapur",
                    merchantUpiId = "sabzisetu.mandi@upi",
                    updatedAt = now,
                )
            )

            // Sample Accounts (password printed as helper on Auth screen for testing flow)
            fun mkUser(
                id: String,
                name: String,
                mobile: String,
                password: String,
                role: UserRole,
                village: String,
                address: String,
                house: String,
                landmark: String,
                lat: Double,
                lng: Double,
                rating: Double = 0.0,
                count: Int = 0,
            ): UserEntity {
                val salt = SecurityUtils.generateSalt()
                return UserEntity(
                    id = id,
                    fullName = name,
                    mobile = mobile,
                    passwordHash = SecurityUtils.hashPassword(password, salt),
                    passwordSalt = salt,
                    role = role,
                    village = village,
                    fullAddress = address,
                    houseNumber = house,
                    landmark = landmark,
                    latitude = lat,
                    longitude = lng,
                    accountStatus = AccountStatus.ACTIVE,
                    avgRating = rating,
                    ratingCount = count,
                    createdAt = now,
                )
            }

            val admin = mkUser(
                id = "admin_1",
                name = "Rajesh Verma (Admin)",
                mobile = "9000000001",
                password = "admin",
                role = UserRole.ADMIN,
                village = "Sitapur Mandi",
                address = "Mandi Samiti Office, Civil Lines, Sitapur",
                house = "Office 4",
                landmark = "Near Grain Gate",
                lat = 27.5620,
                lng = 80.6820,
            )
            val farmer1 = mkUser(
                id = "farmer_1",
                name = "Ramesh Kumar",
                mobile = "9876543210",
                password = "1234",
                role = UserRole.FARMER,
                village = "Rampur Kalan",
                address = "Green Belt Farm, Rampur Kalan, Sitapur",
                house = "Plot 12",
                landmark = "Near Canal Bridge",
                lat = 27.5815,
                lng = 80.6540,
                rating = 4.8,
                count = 24,
            )
            val farmer2 = mkUser(
                id = "farmer_2",
                name = "Sunita Devi",
                mobile = "9876543211",
                password = "1234",
                role = UserRole.FARMER,
                village = "Khairabad",
                address = "Organic Patch, Khairabad Road, Sitapur",
                house = "Khet 7",
                landmark = "Behind Primary School",
                lat = 27.5305,
                lng = 80.7420,
                rating = 4.7,
                count = 19,
            )
            val customer = mkUser(
                id = "customer_1",
                name = "Anita Sharma",
                mobile = "9999988888",
                password = "1234",
                role = UserRole.CUSTOMER,
                village = "Civil Lines",
                address = "14/2 Shastri Nagar, Civil Lines, Sitapur",
                house = "14/2",
                landmark = "Opposite Park Gate",
                lat = 27.5680,
                lng = 80.6890,
            )
            listOf(admin, farmer1, farmer2, customer).forEach { dao.insertUser(it) }

            dao.insertAddress(
                DeliveryAddressEntity(
                    userId = customer.id,
                    label = "Home / घर",
                    houseNumber = "14/2",
                    village = "Civil Lines",
                    landmark = "Opposite Park Gate",
                    fullAddress = "14/2 Shastri Nagar, Civil Lines, Sitapur",
                    mobile = customer.mobile,
                    latitude = customer.latitude,
                    longitude = customer.longitude,
                    isDefault = true,
                )
            )

            // Official Admin-Verified Market Price List (Local Village Price vs Max Approved City Price)
            data class VegSeed(
                val key: String,
                val nameEn: String,
                val nameHi: String,
                val category: VegCategory,
                val villagePrice: Double,
                val maxPrice: Double,
                val sellPrice: Double,
                val stockKg: Double,
                val drawable: String,
                val popular: Boolean,
                val farmer: UserEntity,
            )

            val seeds = listOf(
                VegSeed("potato", "Potato", "आलू", VegCategory.DAILY, 20.0, 25.0, 20.0, 120.0, "img_veg_potato", true, farmer1),
                VegSeed("onion", "Onion", "प्याज़", VegCategory.DAILY, 28.0, 35.0, 30.0, 90.0, "img_veg_onion", true, farmer1),
                VegSeed("tomato", "Tomato", "टमाटर", VegCategory.DAILY, 24.0, 32.0, 26.0, 65.0, "img_veg_tomato", true, farmer1),
                VegSeed("brinjal", "Brinjal", "बैंगन", VegCategory.SEASONAL, 26.0, 34.0, 28.0, 40.0, "img_veg_brinjal", false, farmer2),
                VegSeed("okra", "Okra (Bhindi)", "भिंडी", VegCategory.GREENS, 36.0, 45.0, 38.0, 35.0, "img_veg_okra", true, farmer2),
                VegSeed("cauliflower", "Cauliflower", "फूलगोभी", VegCategory.SEASONAL, 30.0, 38.0, 32.0, 50.0, "img_veg_cauliflower", true, farmer1),
                VegSeed("cabbage", "Cabbage", "पत्तागोभी", VegCategory.SEASONAL, 20.0, 28.0, 22.0, 45.0, "img_veg_cabbage", false, farmer1),
                VegSeed("carrot", "Carrot", "गाजर", VegCategory.SEASONAL, 30.0, 40.0, 32.0, 55.0, "img_veg_carrot", true, farmer2),
                VegSeed("peas", "Green Peas", "हरी मटर", VegCategory.GREENS, 45.0, 60.0, 50.0, 30.0, "img_veg_peas", true, farmer1),
                VegSeed("pumpkin", "Pumpkin", "कद्दू", VegCategory.SEASONAL, 18.0, 25.0, 20.0, 60.0, "img_veg_pumpkin", false, farmer2),
                VegSeed("bottle_gourd", "Bottle Gourd", "लौकी", VegCategory.GREENS, 22.0, 30.0, 24.0, 42.0, "img_veg_bottle_gourd", false, farmer2),
                VegSeed("cucumber", "Cucumber", "खीरा", VegCategory.GREENS, 24.0, 32.0, 26.0, 48.0, "img_veg_cucumber", true, farmer2),
                VegSeed("bitter_gourd", "Bitter Gourd", "करेला", VegCategory.GREENS, 38.0, 48.0, 40.0, 25.0, "img_veg_bitter_gourd", false, farmer2),
                VegSeed("green_chilli", "Green Chilli", "हरी मिर्च", VegCategory.HERBS, 55.0, 75.0, 60.0, 18.0, "img_veg_chilli", true, farmer1),
                VegSeed("coriander", "Fresh Coriander", "हरा धनिया", VegCategory.HERBS, 30.0, 45.0, 35.0, 22.0, "img_veg_coriander", false, farmer2),
            )

            val vegIds = mutableMapOf<String, Long>()
            for (s in seeds) {
                val mpId = dao.insertMarketPrice(
                    MarketPriceEntity(
                        vegKey = s.key,
                        nameEn = s.nameEn,
                        nameHi = s.nameHi,
                        category = s.category,
                        localVillagePrice = s.villagePrice,
                        maxApprovedPrice = s.maxPrice,
                        marketName = "Kisan Mandi",
                        location = "Sitapur",
                        verifiedDate = today,
                        updatedByAdminId = admin.id,
                    )
                )
                val vId = dao.insertVegetable(
                    VegetableEntity(
                        farmerId = s.farmer.id,
                        farmerName = s.farmer.fullName,
                        farmerVillage = s.farmer.village,
                        farmerMobile = s.farmer.mobile,
                        marketPriceId = mpId,
                        nameEn = s.nameEn,
                        nameHi = s.nameHi,
                        category = s.category,
                        pricePerKg = s.sellPrice,
                        maxAllowedPrice = s.maxPrice,
                        availableKg = s.stockKg,
                        drawableName = s.drawable,
                        isPopular = s.popular,
                        isFresh = true,
                        isAvailable = true,
                        avgRating = s.farmer.avgRating,
                        ratingCount = s.farmer.ratingCount,
                        updatedAt = now,
                    )
                )
                vegIds[s.key] = vId
            }

            // Seed 1 active order awaiting Admin Confirmation (shows double confirmation workflow immediately)
            val dist1 = SecurityUtils.distanceKm(farmer1.latitude, farmer1.longitude, customer.latitude, customer.longitude)
            val o1Id = dao.insertOrder(
                OrderEntity(
                    orderCode = "SS-1001",
                    customerId = customer.id,
                    customerName = customer.fullName,
                    customerMobile = customer.mobile,
                    farmerId = farmer1.id,
                    farmerName = farmer1.fullName,
                    farmerMobile = farmer1.mobile,
                    farmerVillage = farmer1.village,
                    deliveryAddress = customer.fullAddress,
                    houseNumber = customer.houseNumber,
                    landmark = customer.landmark,
                    deliveryVillage = customer.village,
                    deliveryLat = customer.latitude,
                    deliveryLng = customer.longitude,
                    distanceKm = dist1,
                    itemsTotal = 122.0,
                    deliveryCharge = 0.0,
                    commissionAmount = 0.0,
                    grandTotal = 122.0,
                    status = OrderStatus.FARMER_ACCEPTED,
                    farmerConfirmed = true,
                    adminConfirmed = false,
                    paymentMethod = PaymentMethod.UPI_AT_DELIVERY,
                    paymentStatus = PaymentStatus.PENDING,
                    createdAt = now - 3600_000L,
                    updatedAt = now - 1800_000L,
                )
            )
            dao.insertOrderItems(
                listOf(
                    OrderItemEntity(
                        orderId = o1Id,
                        vegetableId = vegIds["potato"] ?: 1L,
                        vegNameEn = "Potato",
                        vegNameHi = "आलू",
                        quantityKg = 2.0,
                        pricePerKg = 20.0,
                        lineTotal = 40.0,
                        farmerId = farmer1.id,
                    ),
                    OrderItemEntity(
                        orderId = o1Id,
                        vegetableId = vegIds["tomato"] ?: 3L,
                        vegNameEn = "Tomato",
                        vegNameHi = "टमाटर",
                        quantityKg = 2.0,
                        pricePerKg = 26.0,
                        lineTotal = 52.0,
                        farmerId = farmer1.id,
                    ),
                    OrderItemEntity(
                        orderId = o1Id,
                        vegetableId = vegIds["onion"] ?: 2L,
                        vegNameEn = "Onion",
                        vegNameHi = "प्याज़",
                        quantityKg = 1.0,
                        pricePerKg = 30.0,
                        lineTotal = 30.0,
                        farmerId = farmer1.id,
                    ),
                )
            )

            // Seed 1 delivered order ready to rate by Customer!
            val dist2 = SecurityUtils.distanceKm(farmer2.latitude, farmer2.longitude, customer.latitude, customer.longitude)
            val o2Id = dao.insertOrder(
                OrderEntity(
                    orderCode = "SS-1002",
                    customerId = customer.id,
                    customerName = customer.fullName,
                    customerMobile = customer.mobile,
                    farmerId = farmer2.id,
                    farmerName = farmer2.fullName,
                    farmerMobile = farmer2.mobile,
                    farmerVillage = farmer2.village,
                    deliveryAddress = customer.fullAddress,
                    houseNumber = customer.houseNumber,
                    landmark = customer.landmark,
                    deliveryVillage = customer.village,
                    deliveryLat = customer.latitude,
                    deliveryLng = customer.longitude,
                    distanceKm = dist2,
                    itemsTotal = 102.0,
                    deliveryCharge = 0.0,
                    commissionAmount = 0.0,
                    grandTotal = 102.0,
                    status = OrderStatus.DELIVERED,
                    farmerConfirmed = true,
                    adminConfirmed = true,
                    customerConfirmedReceipt = false,
                    paymentMethod = PaymentMethod.CASH_ON_DELIVERY,
                    paymentStatus = PaymentStatus.PENDING,
                    isRated = false,
                    createdAt = now - 86400_000L,
                    updatedAt = now - 7200_000L,
                )
            )
            dao.insertOrderItems(
                listOf(
                    OrderItemEntity(
                        orderId = o2Id,
                        vegetableId = vegIds["okra"] ?: 5L,
                        vegNameEn = "Okra (Bhindi)",
                        vegNameHi = "भिंडी",
                        quantityKg = 1.0,
                        pricePerKg = 38.0,
                        lineTotal = 38.0,
                        farmerId = farmer2.id,
                    ),
                    OrderItemEntity(
                        orderId = o2Id,
                        vegetableId = vegIds["carrot"] ?: 8L,
                        vegNameEn = "Carrot",
                        vegNameHi = "गाजर",
                        quantityKg = 2.0,
                        pricePerKg = 32.0,
                        lineTotal = 64.0,
                        farmerId = farmer2.id,
                    ),
                )
            )

            // Welcome notifications
            dao.insertNotification(
                NotificationEntity(
                    userId = customer.id,
                    titleEn = "Farmer Accepted Order #SS-1001",
                    titleHi = "किसान ने ऑर्डर #SS-1001 स्वीकार किया",
                    bodyEn = "Waiting for Admin confirmation before final dispatch.",
                    bodyHi = "अंतिम पुष्टि के लिए एडमिन स्वीकृति की प्रतीक्षा है।",
                    orderId = o1Id,
                )
            )
            dao.insertNotification(
                NotificationEntity(
                    userId = customer.id,
                    titleEn = "Order #SS-1002 Delivered!",
                    titleHi = "ऑर्डर #SS-1002 डिलीवर हो गया!",
                    bodyEn = "Your order has been successfully delivered to your home. Please pay at doorstep and rate quality.",
                    bodyHi = "आपका ऑर्डर आपके घर तक पहुँचा दिया गया है। कृपया भुगतान करें और गुणवत्ता रेटिंग दें।",
                    orderId = o2Id,
                )
            )
            dao.insertNotification(
                NotificationEntity(
                    userId = admin.id,
                    titleEn = "Admin Confirmation Pending",
                    titleHi = "एडमिन पुष्टि लंबित है",
                    bodyEn = "Order #SS-1001 was accepted by Ramesh Kumar and needs your approval.",
                    bodyHi = "ऑर्डर #SS-1001 किसान रमेश कुमार ने स्वीकार किया है, कृपया पुष्टि करें।",
                    orderId = o1Id,
                )
            )
            dao.insertNotification(
                NotificationEntity(
                    userId = farmer1.id,
                    titleEn = "Order #SS-1001 Accepted",
                    titleHi = "ऑर्डर #SS-1001 स्वीकार किया गया",
                    bodyEn = "Sent to Admin for final confirmation.",
                    bodyHi = "अंतिम पुष्टि हेतु एडमिन को भेजा गया है।",
                    orderId = o1Id,
                )
            )

            // Seed one existing rating so farmer profiles & reviews screen look vibrant
            dao.insertRating(
                RatingEntity(
                    orderId = 0L,
                    customerId = customer.id,
                    customerName = "Anita Sharma",
                    farmerId = farmer1.id,
                    stars = 5,
                    feedback = "एकदम ताज़ी और मीठी सब्ज़ियाँ मिलीं, वज़न भी बिल्कुल सही था।",
                    wasFresh = true,
                    wasQualityGood = true,
                    wasQuantityCorrect = true,
                    wasDeliverySatisfactory = true,
                    createdAt = now - 172800_000L,
                )
            )
        }
    }
}
