package com.example.ui.screens

import android.Manifest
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.AppStrings
import com.example.core.LocationHelper
import com.example.core.t
import com.example.data.AppLang
import com.example.data.MarketPriceEntity
import com.example.data.NotificationEntity
import com.example.data.OrderEntity
import com.example.data.OrderStatus
import com.example.data.OrderWithItems
import com.example.data.RatingEntity
import com.example.data.SabziRepository
import com.example.data.UserEntity
import com.example.data.VegetableEntity
import com.example.ui.SabziViewModel
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MiniMapCard
import com.example.ui.components.NotificationBellButton
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.PaymentBadge
import com.example.ui.components.RatingChip
import com.example.ui.components.StatusPill
import com.example.ui.components.VegPhoto
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmerDashboardScreen(
    user: UserEntity,
    lang: AppLang,
    marketPrices: List<MarketPriceEntity>,
    myVegetables: List<VegetableEntity>,
    orders: List<OrderWithItems>,
    ratings: List<RatingEntity>,
    notifications: List<NotificationEntity>,
    viewModel: SabziViewModel,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showNotifications by remember { mutableStateOf(false) }
    var showAddVegDialog by remember { mutableStateOf(false) }
    var editingVeg by remember { mutableStateOf<VegetableEntity?>(null) }
    var rejectingOrder by remember { mutableStateOf<OrderEntity?>(null) }

    if (selectedTab != 0) BackHandler { selectedTab = 0 }

    val unreadCount = notifications.count { !it.isRead }
    val pendingOrdersCount = orders.count { it.order.status == OrderStatus.PLACED }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BrandLogoMark(size = 34.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(t(lang, "Farmer Dashboard", "किसान डैशबोर्ड"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Text("${user.fullName} • ${user.village}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                actions = {
                    NotificationBellButton(unreadCount, onClick = { showNotifications = true }, lang = lang)
                },
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = { showAddVegDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("farmer_add_veg_fab"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = t(lang, "Add vegetable", "सब्ज़ी जोड़ें"))
                }
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Filled.Agriculture, contentDescription = null) },
                    label = { Text(t(lang, "Produce", "सब्ज़ियाँ")) },
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Filled.ReceiptLong, contentDescription = null) },
                    label = {
                        Text(
                            if (pendingOrdersCount > 0) "${t(lang, "Orders", "ऑर्डर")} ($pendingOrdersCount)"
                            else t(lang, "Orders", "ऑर्डर")
                        )
                    },
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Filled.Star, contentDescription = null) },
                    label = { Text(t(lang, "Ratings", "रेटिंग")) },
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> FarmerProduceTab(
                    user = user,
                    lang = lang,
                    vegetables = myVegetables,
                    marketPrices = marketPrices,
                    orders = orders,
                    onEdit = { editingVeg = it },
                    onRemove = { viewModel.removeVegetable(it) },
                )
                1 -> FarmerOrdersTab(
                    lang = lang,
                    orders = orders,
                    onAccept = { viewModel.farmerAcceptOrder(it) },
                    onReject = { rejectingOrder = it },
                )
                2 -> FarmerRatingsAndProfileTab(
                    user = user,
                    lang = lang,
                    ratings = ratings,
                    orders = orders,
                    viewModel = viewModel,
                )
            }
        }
    }

    if (showNotifications) {
        NotificationsSheet(notifications, lang, { showNotifications = false }) { viewModel.markNotificationsRead() }
    }

    if (showAddVegDialog && marketPrices.isNotEmpty()) {
        FarmerAddVegetableDialog(
            lang = lang,
            marketPrices = marketPrices,
            viewModel = viewModel,
            onDismiss = { showAddVegDialog = false },
        )
    }

    editingVeg?.let { veg ->
        val market = marketPrices.firstOrNull { it.id == veg.marketPriceId }
        FarmerEditPriceStockDialog(
            veg = veg,
            maxAllowed = market?.maxApprovedPrice ?: veg.maxAllowedPrice,
            villagePrice = market?.localVillagePrice ?: veg.pricePerKg,
            lang = lang,
            onDismiss = { editingVeg = null },
            onSave = { price, stock, setErr ->
                viewModel.updateVegPriceStock(veg, price, stock) { res ->
                    res.onSuccess { editingVeg = null }
                    res.onFailure { setErr(it.message ?: "Invalid price") }
                }
            },
        )
    }

    rejectingOrder?.let { order ->
        RejectOrderDialog(
            orderCode = order.orderCode,
            lang = lang,
            onDismiss = { rejectingOrder = null },
            onConfirmReject = { reason ->
                viewModel.farmerRejectOrder(order, reason)
                rejectingOrder = null
            },
        )
    }
}

@Composable
private fun FarmerProduceTab(
    user: UserEntity,
    lang: AppLang,
    vegetables: List<VegetableEntity>,
    marketPrices: List<MarketPriceEntity>,
    orders: List<OrderWithItems>,
    onEdit: (VegetableEntity) -> Unit,
    onRemove: (VegetableEntity) -> Unit,
) {
    val activeOrders = orders.count { it.order.status.isActive }
    val completedOrders = orders.count { it.order.status == OrderStatus.SUCCESSFUL || it.order.status == OrderStatus.DELIVERED }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                FarmerStatCard(t(lang, "Listed", "सूचीबद्ध"), "${vegetables.size}", Modifier.weight(1f))
                FarmerStatCard(t(lang, "Active", "चालू ऑर्डर"), "$activeOrders", Modifier.weight(1f))
                FarmerStatCard(t(lang, "Done", "पूर्ण"), "$completedOrders", Modifier.weight(1f))
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        t(
                            lang,
                            "Price Control Rule: You may set any price from ₹1/kg up to the Admin-verified maximum market price. Higher prices are blocked.",
                            "मूल्य नियंत्रण नियम: आप ₹1/किग्रा से लेकर एडमिन द्वारा सत्यापित अधिकतम मंडी भाव तक कोई भी कीमत रख सकते हैं। अधिक कीमत की अनुमति नहीं है।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }
        }

        if (vegetables.isEmpty()) {
            item {
                EmptyStateCard(
                    title = t(lang, "No vegetables added yet", "अभी कोई सब्ज़ी नहीं जोड़ी गई"),
                    subtitle = t(lang, "Tap + to list fresh harvest within approved market prices.", "ताज़ी सब्ज़ियाँ जोड़ने के लिए + बटन दबाएँ।"),
                    icon = Icons.Filled.Agriculture,
                )
            }
        } else {
            items(vegetables, key = { it.id }) { veg ->
                val mp = marketPrices.firstOrNull { it.id == veg.marketPriceId }
                val cap = mp?.maxApprovedPrice ?: veg.maxAllowedPrice
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        VegPhoto(
                            drawableName = veg.drawableName,
                            customPhotoPath = veg.customPhotoPath,
                            contentDescription = veg.nameEn,
                            modifier = Modifier.size(76.dp).clip(RoundedCornerShape(12.dp)),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(if (lang == AppLang.HI) veg.nameHi else veg.nameEn, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${t(lang, "Your Price", "आपका भाव")}: ₹${veg.pricePerKg.toInt()}/kg  •  ${t(lang, "Max", "अधिकतम")}: ₹${cap.toInt()}/kg",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                "${t(lang, "Stock", "स्टॉक")}: ${SabziRepository.formatKg(veg.availableKg)} kg",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (veg.availableKg > 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                            )
                        }
                        Column {
                            IconButton(onClick = { onEdit(veg) }) {
                                Icon(Icons.Filled.Edit, contentDescription = t(lang, "Edit price & stock", "भाव व स्टॉक बदलें"), tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { onRemove(veg) }) {
                                Icon(Icons.Filled.Delete, contentDescription = t(lang, "Remove", "हटाएँ"), tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FarmerStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun FarmerOrdersTab(
    lang: AppLang,
    orders: List<OrderWithItems>,
    onAccept: (OrderEntity) -> Unit,
    onReject: (OrderEntity) -> Unit,
) {
    val context = LocalContext.current
    if (orders.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            EmptyStateCard(
                title = t(lang, "No orders received yet", "अभी कोई ऑर्डर नहीं आया"),
                subtitle = t(lang, "New customer orders will appear here for Step 1 acceptance.", "नए ग्राहक ऑर्डर स्वीकार करने के लिए यहाँ दिखेंगे।"),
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
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("#${o.orderCode} • ${o.customerName}", style = MaterialTheme.typography.titleMedium)
                            Text("${o.deliveryVillage} • ₹${o.grandTotal.toInt()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        }
                        StatusPill(o.status, lang)
                    }
                    row.items.forEach { item ->
                        Text(
                            "• ${if (lang == AppLang.HI) item.vegNameHi else item.vegNameEn}: ${SabziRepository.formatKg(item.quantityKg)} kg × ₹${item.pricePerKg.toInt()} = ₹${item.lineTotal.toInt()}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(t(lang, "Customer Address", "ग्राहक का पता"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(o.deliveryAddress, style = MaterialTheme.typography.bodySmall)
                            if (o.landmark.isNotBlank()) {
                                Text("${t(lang, "Landmark", "पहचान")}: ${o.landmark}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(onClick = { LocationHelper.dialPhone(context, o.customerMobile) }) {
                            Icon(Icons.Filled.Phone, contentDescription = t(lang, "Call customer", "ग्राहक को कॉल करें"), tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(AppStrings.paymentMethodLabel(lang, o.paymentMethod), style = MaterialTheme.typography.labelSmall)
                        PaymentBadge(o.paymentStatus, lang)
                    }
                    if (o.status == OrderStatus.PLACED) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { onReject(o) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(t(lang, "Reject", "अस्वीकार"))
                            }
                            Button(
                                onClick = { onAccept(o) },
                                modifier = Modifier.weight(1f).testTag("farmer_accept_${o.id}"),
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(t(lang, "Accept", "स्वीकार"))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FarmerRatingsAndProfileTab(
    user: UserEntity,
    lang: AppLang,
    ratings: List<RatingEntity>,
    orders: List<OrderWithItems>,
    viewModel: SabziViewModel,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var gpsStatus by remember { mutableStateOf<String?>(null) }

    val locLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val ok = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (ok) {
            scope.launch {
                val res = viewModel.fetchGps(context)
                if (res != null) {
                    viewModel.updateFarmerLocation(
                        village = res.village.ifBlank { user.village },
                        fullAddress = res.fullAddress.ifBlank { user.fullAddress },
                        lat = res.latitude,
                        lng = res.longitude,
                    )
                    gpsStatus = t(lang, "Farm location updated ✓", "खेत की लोकेशन अपडेट हुई ✓")
                } else {
                    gpsStatus = t(lang, "GPS unavailable right now.", "GPS उपलब्ध नहीं है।")
                }
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.fullName, style = MaterialTheme.typography.titleMedium)
                            Text("${user.village} • ${user.mobile}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        RatingChip(user.avgRating, user.ratingCount)
                    }
                    MiniMapCard(
                        lat = user.latitude,
                        lng = user.longitude,
                        label = user.fullAddress,
                        lang = lang,
                        onOpenMaps = { LocationHelper.openInMaps(context, user.latitude, user.longitude, user.fullAddress) },
                    )
                    OutlinedButton(
                        onClick = {
                            locLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(t(lang, "Update Farm GPS Location", "खेत की GPS लोकेशन अपडेट करें"))
                    }
                    if (gpsStatus != null) Text(gpsStatus!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FilterChip(
                            selected = lang == AppLang.HI,
                            onClick = { viewModel.selectLanguage(AppLang.HI) },
                            label = { Text("हिन्दी") },
                            modifier = Modifier.weight(1f),
                        )
                        FilterChip(
                            selected = lang == AppLang.EN,
                            onClick = { viewModel.selectLanguage(AppLang.EN) },
                            label = { Text("English") },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    OutlinedButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(t(lang, "Sign Out", "लॉग आउट"))
                    }
                }
            }
        }

        item {
            Text(t(lang, "Customer Quality Ratings (${ratings.size})", "ग्राहक रेटिंग (${ratings.size})"), style = MaterialTheme.typography.titleMedium)
        }
        if (ratings.isEmpty()) {
            item {
                EmptyStateCard(
                    title = t(lang, "No ratings yet", "अभी कोई रेटिंग नहीं"),
                    subtitle = t(lang, "Deliver fresh vegetables to receive customer reviews.", "ताज़ी सब्ज़ियाँ पहुँचाएँ और ग्राहक समीक्षाएँ पाएँ।"),
                    icon = Icons.Filled.Star,
                )
            }
        } else {
            items(ratings, key = { it.id }) { r ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(r.customerName, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            RatingChip(r.stars.toDouble(), 0)
                        }
                        if (r.feedback.isNotBlank()) Text(r.feedback, style = MaterialTheme.typography.bodySmall)
                        Text(
                            listOfNotNull(
                                if (r.wasFresh) t(lang, "✓ Fresh", "✓ ताज़ी") else null,
                                if (r.wasQualityGood) t(lang, "✓ Good Quality", "✓ उत्तम गुणवत्ता") else null,
                                if (r.wasQuantityCorrect) t(lang, "✓ Exact Weight", "✓ सही वज़न") else null,
                                if (r.wasDeliverySatisfactory) t(lang, "✓ Good Delivery", "✓ संतोषजनक डिलीवरी") else null,
                            ).joinToString("  •  "),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FarmerAddVegetableDialog(
    lang: AppLang,
    marketPrices: List<MarketPriceEntity>,
    viewModel: SabziViewModel,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var expanded by remember { mutableStateOf(false) }
    var selectedMp by remember { mutableStateOf(marketPrices.first()) }
    var priceText by remember { mutableStateOf(selectedMp.localVillagePrice.toInt().toString()) }
    var stockText by remember { mutableStateOf("25") }
    var photoPath by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch { photoPath = viewModel.savePickedImage(context, uri, "veg") }
        }
    }

    val enteredPrice = priceText.toDoubleOrNull()
    val priceInvalid = enteredPrice == null || enteredPrice < 1.0 || enteredPrice > selectedMp.maxApprovedPrice

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(t(lang, "Add Vegetable Listing", "नई सब्ज़ी जोड़ें")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = if (lang == AppLang.HI) "${selectedMp.nameHi} (${selectedMp.nameEn})" else "${selectedMp.nameEn} (${selectedMp.nameHi})",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(t(lang, "Select Vegetable", "सब्ज़ी चुनें")) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        marketPrices.forEach { mp ->
                            DropdownMenuItem(
                                text = {
                                    Text("${if (lang == AppLang.HI) mp.nameHi else mp.nameEn} (Max ₹${mp.maxApprovedPrice.toInt()}/kg)")
                                },
                                onClick = {
                                    selectedMp = mp
                                    priceText = mp.localVillagePrice.toInt().toString()
                                    expanded = false
                                    errorMsg = null
                                },
                            )
                        }
                    }
                }

                // Clear official market price cap banner
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            "${t(lang, "Village Market Price", "स्थानीय गाँव भाव")}: ₹${selectedMp.localVillagePrice.toInt()}/kg",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text(
                            "${t(lang, "MAX ALLOWED PRICE", "अधिकतम स्वीकृत मूल्य")}: ₹${selectedMp.maxApprovedPrice.toInt()}/kg",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "${selectedMp.marketName}, ${selectedMp.location} • ${selectedMp.verifiedDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Photo Picker
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        if (photoPath != null && File(photoPath!!).exists()) {
                            AsyncImage(model = File(photoPath!!), contentDescription = "Selected photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else {
                            Icon(Icons.Filled.PhotoCamera, contentDescription = null)
                        }
                    }
                    OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                        Text(t(lang, "Upload Photo", "फोटो अपलोड करें"))
                    }
                }

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() || ch == '.' }; errorMsg = null },
                    label = { Text(t(lang, "Your Selling Price (₹/kg)", "आपका बिक्री भाव (₹/किग्रा)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = priceInvalid,
                    supportingText = {
                        if (enteredPrice != null && enteredPrice > selectedMp.maxApprovedPrice) {
                            Text(
                                t(
                                    lang,
                                    "NOT ALLOWED! Cannot exceed ₹${selectedMp.maxApprovedPrice.toInt()}/kg.",
                                    "अनुमति नहीं! ₹${selectedMp.maxApprovedPrice.toInt()}/किग्रा से अधिक नहीं रख सकते।"
                                ),
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold,
                            )
                        } else {
                            Text(t(lang, "Allowed: ₹1 to ₹${selectedMp.maxApprovedPrice.toInt()}/kg", "स्वीकृत सीमा: ₹1 से ₹${selectedMp.maxApprovedPrice.toInt()}/किग्रा"))
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("farmer_price_input"),
                )

                OutlinedTextField(
                    value = stockText,
                    onValueChange = { stockText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(t(lang, "Available Quantity (kg)", "उपलब्ध मात्रा (किग्रा)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = priceText.toDoubleOrNull() ?: 0.0
                    val s = stockText.toDoubleOrNull() ?: 0.0
                    viewModel.saveFarmerVegetable(selectedMp, p, s, photoPath) { res ->
                        res.onSuccess { onDismiss() }
                        res.onFailure { errorMsg = it.message }
                    }
                },
                enabled = !priceInvalid && (stockText.toDoubleOrNull() ?: 0.0) >= 0.0,
                modifier = Modifier.testTag("farmer_save_veg_button"),
            ) {
                Text(t(lang, "Save Listing", "सब्ज़ी सहेजें"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(t(lang, "Cancel", "रद्द करें")) }
        },
    )
}

@Composable
private fun FarmerEditPriceStockDialog(
    veg: VegetableEntity,
    maxAllowed: Double,
    villagePrice: Double,
    lang: AppLang,
    onDismiss: () -> Unit,
    onSave: (Double, Double, (String) -> Unit) -> Unit,
) {
    var priceText by remember { mutableStateOf(veg.pricePerKg.toInt().toString()) }
    var stockText by remember { mutableStateOf(SabziRepository.formatKg(veg.availableKg)) }
    var err by remember { mutableStateOf<String?>(null) }
    val pVal = priceText.toDoubleOrNull()
    val overCap = pVal != null && pVal > maxAllowed

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${t(lang, "Update", "अपडेट")}: ${if (lang == AppLang.HI) veg.nameHi else veg.nameEn}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "${t(lang, "Village", "गाँव")}: ₹${villagePrice.toInt()}/kg  •  ${t(lang, "Max Allowed", "अधिकतम सीमा")}: ₹${maxAllowed.toInt()}/kg",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() || ch == '.' }; err = null },
                    label = { Text(t(lang, "Price per kg (₹)", "भाव प्रति किग्रा (₹)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = overCap || (pVal ?: 0.0) < 1.0,
                    supportingText = {
                        if (overCap) {
                            Text(
                                t(lang, "Blocked! Max approved price is ₹${maxAllowed.toInt()}/kg.", "अस्वीकृत! अधिकतम भाव ₹${maxAllowed.toInt()}/किग्रा है।"),
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = stockText,
                    onValueChange = { stockText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(t(lang, "Available Stock (kg)", "उपलब्ध स्टॉक (किग्रा)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(priceText.toDoubleOrNull() ?: 0.0, stockText.toDoubleOrNull() ?: 0.0) { err = it } },
                enabled = !overCap && (pVal ?: 0.0) >= 1.0,
            ) {
                Text(t(lang, "Update", "अपडेट करें"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(t(lang, "Cancel", "रद्द करें")) } },
    )
}

@Composable
private fun RejectOrderDialog(
    orderCode: String,
    lang: AppLang,
    onDismiss: () -> Unit,
    onConfirmReject: (String) -> Unit,
) {
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(t(lang, "Reject Order #$orderCode", "ऑर्डर अस्वीकार करें #$orderCode")) },
        text = {
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text(t(lang, "Reason (optional)", "कारण (वैकल्पिक)")) },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirmReject(reason) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            ) {
                Text(t(lang, "Reject", "अस्वीकार करें"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(t(lang, "Cancel", "रद्द करें")) } },
    )
}
