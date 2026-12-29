package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.AppStrings
import com.example.core.LocationHelper
import com.example.core.t
import com.example.data.AppLang
import com.example.data.AppSettingsEntity
import com.example.data.CartItemDetail
import com.example.data.DeliveryAddressEntity
import com.example.data.NotificationEntity
import com.example.data.OrderEntity
import com.example.data.OrderStatus
import com.example.data.OrderWithItems
import com.example.data.PaymentMethod
import com.example.data.SabziRepository
import com.example.data.UserEntity
import com.example.data.VegCategory
import com.example.data.VegetableEntity
import com.example.ui.SabziViewModel
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MiniMapCard
import com.example.ui.components.NotificationBellButton
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.OrderProgressTimeline
import com.example.ui.components.PaymentBadge
import com.example.ui.components.RatingChip
import com.example.ui.components.StatusPill
import com.example.ui.components.UpiQrCard
import com.example.ui.components.VegPhoto
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDashboardScreen(
    user: UserEntity,
    lang: AppLang,
    vegetables: List<VegetableEntity>,
    cartDetails: List<CartItemDetail>,
    orders: List<OrderWithItems>,
    addresses: List<DeliveryAddressEntity>,
    notifications: List<NotificationEntity>,
    settings: AppSettingsEntity,
    viewModel: SabziViewModel,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showNotifications by remember { mutableStateOf(false) }
    var showAddAddress by remember { mutableStateOf(false) }
    var ratingOrder by remember { mutableStateOf<OrderEntity?>(null) }

    if (selectedTab != 0) {
        BackHandler { selectedTab = 0 }
    }

    val unreadCount = notifications.count { !it.isRead }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BrandLogoMark(size = 34.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(AppStrings.appName(lang), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Text(
                                user.village.ifBlank { AppStrings.tagline(lang) },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                },
                actions = {
                    NotificationBellButton(unreadCount = unreadCount, lang = lang, onClick = { showNotifications = true })
                },
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text(t(lang, "Market", "बाज़ार")) },
                    modifier = Modifier.testTag("nav_customer_market"),
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        BadgedBox(badge = { if (cartDetails.isNotEmpty()) Badge { Text("${cartDetails.size}") } }) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = null)
                        }
                    },
                    label = { Text(t(lang, "Cart", "कार्ट")) },
                    modifier = Modifier.testTag("nav_customer_cart"),
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Filled.ReceiptLong, contentDescription = null) },
                    label = { Text(t(lang, "Orders", "ऑर्डर")) },
                    modifier = Modifier.testTag("nav_customer_orders"),
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    label = { Text(t(lang, "Profile", "प्रोफ़ाइल")) },
                    modifier = Modifier.testTag("nav_customer_profile"),
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> CustomerMarketTab(
                    lang = lang,
                    vegetables = vegetables,
                    onAddToCart = { veg, qty -> viewModel.addToCart(veg, qty) },
                )
                1 -> CustomerCartTab(
                    user = user,
                    lang = lang,
                    cartDetails = cartDetails,
                    addresses = addresses,
                    settings = settings,
                    onUpdateQty = { item, veg, qty -> viewModel.updateCartQty(item, veg, qty) },
                    onRemove = { viewModel.removeCartItem(it) },
                    onAddAddress = { showAddAddress = true },
                    onSelectAddress = { viewModel.setDefaultAddress(it) },
                    onPlaceOrder = { addr, method ->
                        viewModel.placeOrder(addr, method) { selectedTab = 2 }
                    },
                )
                2 -> CustomerOrdersTab(
                    lang = lang,
                    orders = orders,
                    upiId = settings.merchantUpiId,
                    onConfirmReceipt = { viewModel.customerConfirmReceipt(it) },
                    onRateClick = { ratingOrder = it },
                )
                3 -> CustomerProfileTab(
                    user = user,
                    lang = lang,
                    addresses = addresses,
                    viewModel = viewModel,
                    onAddAddress = { showAddAddress = true },
                )
            }
        }
    }

    if (showNotifications) {
        NotificationsSheet(
            notifications = notifications,
            lang = lang,
            onDismiss = { showNotifications = false },
            onMarkAllRead = { viewModel.markNotificationsRead() },
        )
    }

    if (showAddAddress) {
        AddAddressDialog(
            user = user,
            lang = lang,
            onDismiss = { showAddAddress = false },
            onSave = { addr ->
                viewModel.saveAddress(addr)
                showAddAddress = false
            },
        )
    }

    ratingOrder?.let { order ->
        RateOrderDialog(
            order = order,
            lang = lang,
            onDismiss = { ratingOrder = null },
            onSubmit = { stars, fb, fresh, quality, qtyOk, delOk ->
                viewModel.submitRating(order, stars, fb, fresh, quality, qtyOk, delOk) {
                    ratingOrder = null
                }
            },
        )
    }
}

@Composable
private fun CustomerMarketTab(
    lang: AppLang,
    vegetables: List<VegetableEntity>,
    onAddToCart: (VegetableEntity, Double) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(VegCategory.ALL) }
    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_farm) else null

    val filtered by remember(vegetables, query, selectedCategory) {
        derivedStateOf {
            vegetables.filter { v ->
                val catOk = selectedCategory == VegCategory.ALL || v.category == selectedCategory
                val q = query.trim().lowercase()
                val qOk = q.isEmpty() ||
                    v.nameEn.lowercase().contains(q) ||
                    v.nameHi.contains(q) ||
                    v.farmerName.lowercase().contains(q) ||
                    v.farmerVillage.lowercase().contains(q)
                catOk && qOk
            }
        }
    }
    val popular by remember(vegetables) {
        derivedStateOf { vegetables.filter { it.isPopular } }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(t(lang, "Search potato, tomato, farmer...", "आलू, टमाटर, किसान खोजें...")) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("market_search_input"),
            )
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(22.dp)),
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_farm,
                    contentDescription = "Farm fresh vegetables banner",
                    placeholder = previewHero,
                    error = previewHero,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.horizontalGradient(listOf(Color.Black.copy(0.68f), Color.Black.copy(0.12f))))
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(99.dp),
                    ) {
                        Text(
                            t(lang, "Pay After Delivery Only", "केवल डिलीवरी के बाद भुगतान"),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        t(lang, "Morning Harvest\nDirect from Local Farms", "सुबह की ताज़ी सब्ज़ी\nसीधे किसान के खेत से"),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                    Text(
                        t(lang, "Verified mandi price caps • Zero middlemen", "सत्यापित मंडी भाव सीमा • कोई बिचौलिया नहीं"),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(0.9f),
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(VegCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(AppStrings.categoryLabel(lang, cat)) },
                    )
                }
            }
        }

        if (query.isBlank() && selectedCategory == VegCategory.ALL && popular.isNotEmpty()) {
            item {
                Text(
                    t(lang, "Popular Fresh Vegetables", "लोकप्रिय ताज़ी सब्ज़ियाँ"),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(popular, key = { "pop_${it.id}" }) { veg ->
                        PopularVegCard(veg = veg, lang = lang, onAdd = { onAddToCart(veg, 1.0) })
                    }
                }
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    t(lang, "All Fresh Produce (${filtered.size})", "सभी ताज़ी सब्ज़ियाँ (${filtered.size})"),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    title = t(lang, "No vegetables found", "कोई सब्ज़ी नहीं मिली"),
                    subtitle = t(lang, "Try another search or category.", "कोई दूसरा नाम या श्रेणी आज़माएँ।"),
                    icon = Icons.Filled.Eco,
                )
            }
        } else {
            items(filtered, key = { it.id }) { veg ->
                VegetableListCard(veg = veg, lang = lang, onAdd = { qty -> onAddToCart(veg, qty) })
            }
        }
    }
}

@Composable
private fun PopularVegCard(
    veg: VegetableEntity,
    lang: AppLang,
    onAdd: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.width(156.dp),
    ) {
        Column {
            VegPhoto(
                drawableName = veg.drawableName,
                customPhotoPath = veg.customPhotoPath,
                contentDescription = veg.nameEn,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(102.dp),
            )
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = if (lang == AppLang.HI) veg.nameHi else veg.nameEn,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "₹${veg.pricePerKg.toInt()}/kg",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Button(
                    onClick = onAdd,
                    contentPadding = PaddingValues(vertical = 4.dp, horizontal = 8.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(t(lang, "+1 kg Add", "+1 किलो जोड़ें"), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun VegetableListCard(
    veg: VegetableEntity,
    lang: AppLang,
    onAdd: (Double) -> Unit,
) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("veg_card_${veg.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VegPhoto(
                drawableName = veg.drawableName,
                customPhotoPath = veg.customPhotoPath,
                contentDescription = veg.nameEn,
                modifier = Modifier
                    .size(94.dp)
                    .clip(RoundedCornerShape(14.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (lang == AppLang.HI) veg.nameHi else veg.nameEn,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    RatingChip(veg.avgRating, veg.ratingCount)
                }
                Text(
                    text = "${veg.farmerName} • ${veg.farmerVillage}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "₹${veg.pricePerKg.toInt()}/kg",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    if (veg.maxAllowedPrice > veg.pricePerKg) {
                        Text(
                            text = "₹${veg.maxAllowedPrice.toInt()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = TextDecoration.LineThrough,
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "${SabziRepository.formatKg(veg.availableKg)} kg",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { onAdd(0.5) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("add_veg_${veg.id}"),
                    ) {
                        Text(t(lang, "+ 0.5 kg", "+ 0.5 किलो"), style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = { onAdd(1.0) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(t(lang, "+ 1 kg", "+ 1 किलो"), style = MaterialTheme.typography.labelMedium)
                    }
                    IconButton(onClick = { LocationHelper.dialPhone(context, veg.farmerMobile) }) {
                        Icon(
                            Icons.Filled.Phone,
                            contentDescription = t(lang, "Call farmer", "किसान को कॉल करें"),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerCartTab(
    user: UserEntity,
    lang: AppLang,
    cartDetails: List<CartItemDetail>,
    addresses: List<DeliveryAddressEntity>,
    settings: AppSettingsEntity,
    onUpdateQty: (com.example.data.CartItemEntity, VegetableEntity, Double) -> Unit,
    onRemove: (com.example.data.CartItemEntity) -> Unit,
    onAddAddress: () -> Unit,
    onSelectAddress: (Long) -> Unit,
    onPlaceOrder: (DeliveryAddressEntity, PaymentMethod) -> Unit,
) {
    val defaultAddress = addresses.firstOrNull { it.isDefault } ?: addresses.firstOrNull()
    var paymentMethod by remember { mutableStateOf(PaymentMethod.CASH_ON_DELIVERY) }
    val itemsTotal = cartDetails.sumOf { it.lineTotal }
    val farmerGroups = cartDetails.groupBy { it.vegetable.farmerId }.size
    val deliveryFee = if (settings.deliveryChargeEnabled) settings.defaultDeliveryCharge * farmerGroups else 0.0
    val grandTotal = itemsTotal + deliveryFee

    if (cartDetails.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            EmptyStateCard(
                title = t(lang, "Your cart is empty", "आपका कार्ट खाली है"),
                subtitle = t(lang, "Add fresh farm vegetables to order with Pay After Delivery.", "ताज़ी सब्ज़ियाँ जोड़ें और डिलीवरी के बाद भुगतान करें।"),
                icon = Icons.Filled.ShoppingCart,
            )
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(12.dp),
                ) {
                    Icon(Icons.Filled.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        AppStrings.payAfterDeliveryNote(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        items(cartDetails, key = { it.cartItem.id }) { detail ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(12.dp),
                ) {
                    VegPhoto(
                        drawableName = detail.vegetable.drawableName,
                        customPhotoPath = detail.vegetable.customPhotoPath,
                        contentDescription = detail.vegetable.nameEn,
                        modifier = Modifier.size(62.dp).clip(RoundedCornerShape(12.dp)),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (lang == AppLang.HI) detail.vegetable.nameHi else detail.vegetable.nameEn,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            "₹${detail.vegetable.pricePerKg.toInt()}/kg • ${detail.vegetable.farmerName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            "₹${detail.lineTotal.toInt()}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onUpdateQty(detail.cartItem, detail.vegetable, detail.cartItem.quantityKg - 0.5) }) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity")
                        }
                        Text(
                            "${SabziRepository.formatKg(detail.cartItem.quantityKg)}kg",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        IconButton(onClick = { onUpdateQty(detail.cartItem, detail.vegetable, detail.cartItem.quantityKg + 0.5) }) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase quantity")
                        }
                        IconButton(onClick = { onRemove(detail.cartItem) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Remove item", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        // Delivery address selection
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(6.dp))
                        Text(t(lang, "Delivery Address", "डिलीवरी पता"), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        TextButton(onClick = onAddAddress) {
                            Icon(Icons.Filled.AddLocationAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(t(lang, "Add / GPS", "नया / GPS"))
                        }
                    }
                    if (addresses.isEmpty()) {
                        Text(
                            t(lang, "Please add a delivery address.", "कृपया डिलीवरी पता जोड़ें।"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    } else {
                        addresses.forEach { addr ->
                            val selected = addr.id == defaultAddress?.id
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectAddress(addr.id) }
                                    .padding(vertical = 4.dp),
                            ) {
                                RadioButton(selected = selected, onClick = { onSelectAddress(addr.id) })
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${addr.label} • ${addr.village}", style = MaterialTheme.typography.labelLarge)
                                    Text(addr.fullAddress, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pay After Delivery Payment Options (NO advance payment!)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Payments, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            t(lang, "Choose Doorstep Payment Method", "डिलीवरी के बाद भुगतान विकल्प"),
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                    Text(
                        t(lang, "Nothing is charged now. Pay only when vegetables reach your home.", "अभी कोई पैसा नहीं कटेगा। सब्ज़ी घर पहुँचने पर ही भुगतान करें।"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    PaymentMethod.entries.forEach { method ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { paymentMethod = method },
                        ) {
                            RadioButton(selected = paymentMethod == method, onClick = { paymentMethod = method })
                            Text(AppStrings.paymentMethodLabel(lang, method), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        // Order Summary
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SummaryRow(t(lang, "Vegetables Total", "सब्ज़ियों का मूल्य"), "₹${itemsTotal.toInt()}")
                    SummaryRow(
                        t(lang, "Delivery Charge", "डिलीवरी शुल्क"),
                        if (deliveryFee == 0.0) t(lang, "FREE (Admin Managed)", "निःशुल्क") else "₹${deliveryFee.toInt()}",
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SummaryRow(
                        t(lang, "Pay at Delivery", "डिलीवरी पर देय राशि"),
                        "₹${grandTotal.toInt()}",
                        bold = true,
                    )
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = {
                            val chosen = defaultAddress ?: DeliveryAddressEntity(
                                userId = user.id,
                                label = "Home",
                                houseNumber = user.houseNumber,
                                village = user.village,
                                landmark = user.landmark,
                                fullAddress = user.fullAddress,
                                mobile = user.mobile,
                                latitude = user.latitude,
                                longitude = user.longitude,
                                isDefault = true,
                            )
                            onPlaceOrder(chosen, paymentMethod)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("place_order_button"),
                    ) {
                        Text(
                            t(lang, "Place Order (Pay ₹0 Now)", "ऑर्डर करें (अभी ₹0 भुगतान)"),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, bold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        )
        Text(
            value,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (bold) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

@Composable
private fun CustomerOrdersTab(
    lang: AppLang,
    orders: List<OrderWithItems>,
    upiId: String,
    onConfirmReceipt: (OrderEntity) -> Unit,
    onRateClick: (OrderEntity) -> Unit,
) {
    val context = LocalContext.current
    if (orders.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            EmptyStateCard(
                title = t(lang, "No orders yet", "अभी कोई ऑर्डर नहीं"),
                subtitle = t(lang, "Order fresh vegetables directly from local farmers.", "स्थानीय किसानों से ताज़ी सब्ज़ियाँ ऑर्डर करें।"),
                icon = Icons.Filled.ReceiptLong,
            )
        }
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        items(orders, key = { it.order.id }) { row ->
            val o = row.order
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("#${o.orderCode}", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${o.farmerName} • ${o.farmerVillage}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        StatusPill(o.status, lang)
                    }

                    if (o.status == OrderStatus.DELIVERED || o.status == OrderStatus.SUCCESSFUL) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp),
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    AppStrings.deliveredBannerMessage(lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        row.items.forEach { item ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    "${if (lang == AppLang.HI) item.vegNameHi else item.vegNameEn} × ${SabziRepository.formatKg(item.quantityKg)} kg",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Text("₹${item.lineTotal.toInt()}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(
                                "${t(lang, "Total", "कुल")}: ₹${o.grandTotal.toInt()}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                AppStrings.paymentMethodLabel(lang, o.paymentMethod),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        PaymentBadge(o.paymentStatus, lang)
                    }

                    OrderProgressTimeline(
                        status = o.status,
                        farmerConfirmed = o.farmerConfirmed,
                        adminConfirmed = o.adminConfirmed,
                        lang = lang,
                    )

                    if ((o.status == OrderStatus.DELIVERED || o.status == OrderStatus.OUT_FOR_DELIVERY) &&
                        o.paymentMethod != PaymentMethod.CASH_ON_DELIVERY &&
                        o.paymentStatus != com.example.data.PaymentStatus.COMPLETED
                    ) {
                        UpiQrCard(upiId = upiId, amount = o.grandTotal, orderCode = o.orderCode, lang = lang)
                        OutlinedButton(
                            onClick = {
                                val pkg = when (o.paymentMethod) {
                                    PaymentMethod.GOOGLE_PAY -> "com.google.android.apps.nbu.paisa.user"
                                    PaymentMethod.PHONE_PE -> "com.phonepe.app"
                                    PaymentMethod.PAYTM -> "net.one97.paytm"
                                    else -> null
                                }
                                LocationHelper.launchUpiApp(
                                    context = context,
                                    upiId = upiId,
                                    payeeName = "SabziSetu Mandi",
                                    amount = o.grandTotal,
                                    note = "Order ${o.orderCode}",
                                    packageName = pkg,
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(t(lang, "Open UPI App (At Doorstep)", "UPI ऐप खोलें (डिलीवरी पर)"))
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        if (o.status == OrderStatus.DELIVERED && !o.customerConfirmedReceipt) {
                            Button(
                                onClick = { onConfirmReceipt(o) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(t(lang, "Confirm Receipt", "ऑर्डर मिला"))
                            }
                        }
                        if ((o.status == OrderStatus.DELIVERED || o.status == OrderStatus.SUCCESSFUL) && !o.isRated) {
                            Button(
                                onClick = { onRateClick(o) },
                                modifier = Modifier.weight(1f).testTag("rate_order_${o.id}"),
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(t(lang, "Rate Quality", "रेटिंग दें"))
                            }
                        }
                    }
                    if (o.isRated) {
                        Text(
                            t(lang, "✓ Thank you for rating this order!", "✓ इस ऑर्डर की रेटिंग के लिए धन्यवाद!"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerProfileTab(
    user: UserEntity,
    lang: AppLang,
    addresses: List<DeliveryAddressEntity>,
    viewModel: SabziViewModel,
    onAddAddress: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val path = viewModel.savePickedImage(context, uri, "customer")
                if (path != null) viewModel.updateProfilePhoto(path)
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(18.dp)) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                    ) {
                        if (user.profilePhotoPath != null && File(user.profilePhotoPath).exists()) {
                            AsyncImage(
                                model = File(user.profilePhotoPath),
                                contentDescription = "Profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Icon(Icons.Filled.PhotoCamera, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user.fullName, style = MaterialTheme.typography.titleMedium)
                        Text(user.mobile, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${user.village} • ${AppStrings.roleLabel(lang, user.role)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(t(lang, "App Language / भाषा बदलें", "ऐप भाषा / App Language"), style = MaterialTheme.typography.titleSmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        FilterChip(
                            selected = lang == AppLang.HI,
                            onClick = { viewModel.selectLanguage(AppLang.HI) },
                            label = { Text("हिन्दी (Hindi)") },
                            modifier = Modifier.weight(1f).testTag("settings_lang_hi"),
                        )
                        FilterChip(
                            selected = lang == AppLang.EN,
                            onClick = { viewModel.selectLanguage(AppLang.EN) },
                            label = { Text("English") },
                            modifier = Modifier.weight(1f).testTag("settings_lang_en"),
                        )
                    }
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(t(lang, "Saved Delivery Locations", "सहेजे गए डिलीवरी पते"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                TextButton(onClick = onAddAddress) {
                    Text(t(lang, "+ Add GPS Address", "+ नया GPS पता"))
                }
            }
        }

        items(addresses, key = { it.id }) { addr ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MiniMapCard(
                    lat = addr.latitude,
                    lng = addr.longitude,
                    label = "${addr.label} — ${addr.fullAddress}",
                    lang = lang,
                    onOpenMaps = { LocationHelper.openInMaps(context, addr.latitude, addr.longitude, addr.fullAddress) },
                )
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    if (!addr.isDefault) {
                        TextButton(onClick = { viewModel.setDefaultAddress(addr.id) }) {
                            Text(t(lang, "Set Default", "मुख्य बनाएँ"))
                        }
                    }
                    if (addresses.size > 1) {
                        TextButton(onClick = { viewModel.deleteAddress(addr) }) {
                            Text(t(lang, "Delete", "हटाएँ"), color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { viewModel.logout() },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("logout_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(t(lang, "Sign Out", "लॉग आउट"))
            }
        }
    }
}
