package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppStrings
import com.example.core.LocationHelper
import com.example.core.t
import com.example.data.AppLang
import com.example.data.AppSettingsEntity
import com.example.data.MarketPriceEntity
import com.example.data.NotificationEntity
import com.example.data.OrderEntity
import com.example.data.OrderStatus
import com.example.data.OrderWithItems
import com.example.data.PaymentStatus
import com.example.data.RatingEntity
import com.example.data.SabziRepository
import com.example.data.UserEntity
import com.example.ui.SabziViewModel
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MiniMapCard
import com.example.ui.components.NotificationBellButton
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.PaymentBadge
import com.example.ui.components.StatusPill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    user: UserEntity,
    lang: AppLang,
    orders: List<OrderWithItems>,
    marketPrices: List<MarketPriceEntity>,
    farmers: List<UserEntity>,
    customers: List<UserEntity>,
    ratings: List<RatingEntity>,
    notifications: List<NotificationEntity>,
    settings: AppSettingsEntity,
    viewModel: SabziViewModel,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showNotifications by remember { mutableStateOf(false) }
    var editingPrice by remember { mutableStateOf<MarketPriceEntity?>(null) }
    var showNewPriceDialog by remember { mutableStateOf(false) }

    if (selectedTab != 0) BackHandler { selectedTab = 0 }

    val unreadCount = notifications.count { !it.isRead }
    val pendingConfirmCount = orders.count { it.order.status == OrderStatus.FARMER_ACCEPTED }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BrandLogoMark(size = 34.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(t(lang, "Admin Control", "एडमिन नियंत्रण"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Text(settings.activeMarketLocation, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                actions = {
                    NotificationBellButton(unreadCount, onClick = { showNotifications = true }, lang = lang)
                },
            )
        },
        floatingActionButton = {
            if (selectedTab == 1) {
                FloatingActionButton(
                    onClick = { showNewPriceDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("admin_add_price_fab"),
                ) {
                    Icon(Icons.Filled.PriceChange, contentDescription = t(lang, "Add market price", "नया मंडी भाव जोड़ें"))
                }
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Filled.ReceiptLong, contentDescription = null) },
                    label = {
                        Text(
                            if (pendingConfirmCount > 0) "${t(lang, "Orders", "ऑर्डर")} ($pendingConfirmCount)"
                            else t(lang, "Orders", "ऑर्डर")
                        )
                    },
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Filled.CurrencyRupee, contentDescription = null) },
                    label = { Text(t(lang, "Prices", "मंडी भाव")) },
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Filled.People, contentDescription = null) },
                    label = { Text(t(lang, "Users", "उपयोगकर्ता")) },
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                    label = { Text(t(lang, "Settings", "सेटिंग्स")) },
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> AdminOrdersTab(lang = lang, orders = orders, viewModel = viewModel)
                1 -> AdminPricesTab(
                    lang = lang,
                    marketPrices = marketPrices,
                    onEdit = { editingPrice = it },
                )
                2 -> AdminUsersAndReviewsTab(
                    lang = lang,
                    farmers = farmers,
                    customers = customers,
                    ratings = ratings,
                    onUpdateStatus = { uid, st -> viewModel.updateAccountStatus(uid, st) },
                )
                3 -> AdminSettingsTab(
                    lang = lang,
                    settings = settings,
                    viewModel = viewModel,
                )
            }
        }
    }

    if (showNotifications) {
        NotificationsSheet(notifications, lang, { showNotifications = false }) { viewModel.markNotificationsRead() }
    }

    if (showNewPriceDialog) {
        AdminMarketPriceDialog(
            existing = null,
            defaultLocation = settings.activeMarketLocation,
            lang = lang,
            onDismiss = { showNewPriceDialog = false },
            onSave = { nameEn, nameHi, cat, villageP, maxP, market, loc, setErr ->
                viewModel.upsertMarketPrice(null, nameEn, nameHi, cat, villageP, maxP, market, loc) { res ->
                    res.onSuccess { showNewPriceDialog = false }
                    res.onFailure { setErr(it.message ?: "Error") }
                }
            },
        )
    }

    editingPrice?.let { mp ->
        AdminMarketPriceDialog(
            existing = mp,
            defaultLocation = mp.location,
            lang = lang,
            onDismiss = { editingPrice = null },
            onSave = { nameEn, nameHi, cat, villageP, maxP, market, loc, setErr ->
                viewModel.upsertMarketPrice(mp.id, nameEn, nameHi, cat, villageP, maxP, market, loc) { res ->
                    res.onSuccess { editingPrice = null }
                    res.onFailure { setErr(it.message ?: "Error") }
                }
            },
        )
    }
}

@Composable
private fun AdminOrdersTab(
    lang: AppLang,
    orders: List<OrderWithItems>,
    viewModel: SabziViewModel,
) {
    val context = LocalContext.current
    var filterMode by remember { mutableIntStateOf(0) } // 0=All, 1=Needs Confirm, 2=Active Delivery, 3=Delivered

    val filtered = orders.filter { row ->
        when (filterMode) {
            1 -> row.order.status == OrderStatus.FARMER_ACCEPTED
            2 -> row.order.status in listOf(OrderStatus.ADMIN_CONFIRMED, OrderStatus.PREPARING, OrderStatus.OUT_FOR_DELIVERY)
            3 -> row.order.status in listOf(OrderStatus.DELIVERED, OrderStatus.SUCCESSFUL)
            else -> true
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                AdminMiniStat(t(lang, "All", "कुल"), "${orders.size}", Modifier.weight(1f))
                AdminMiniStat(t(lang, "Confirm", "पुष्टि"), "${orders.count { it.order.status == OrderStatus.FARMER_ACCEPTED }}", Modifier.weight(1f))
                AdminMiniStat(t(lang, "Delivered", "पूर्ण"), "${orders.count { it.order.status == OrderStatus.DELIVERED || it.order.status == OrderStatus.SUCCESSFUL }}", Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    t(lang, "All", "सभी"),
                    t(lang, "Pending", "पुष्टि"),
                    t(lang, "Active", "रास्ते में"),
                    t(lang, "Done", "पूर्ण"),
                ).forEachIndexed { idx, label ->
                    FilterChip(
                        selected = filterMode == idx,
                        onClick = { filterMode = idx },
                        label = { Text(label, maxLines = 1) },
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    title = t(lang, "No orders in this filter", "यहाँ कोई ऑर्डर नहीं"),
                    subtitle = t(lang, "Switch filter to see all SabziSetu orders.", "सभी ऑर्डर देखने के लिए फ़िल्टर बदलें।"),
                    icon = Icons.Filled.ReceiptLong,
                )
            }
        } else {
            items(filtered, key = { it.order.id }) { row ->
                AdminOrderCard(orderRow = row, lang = lang, viewModel = viewModel, onOpenMap = { o ->
                    LocationHelper.openInMaps(context, o.deliveryLat, o.deliveryLng, o.deliveryAddress)
                }, onCall = { phone ->
                    LocationHelper.dialPhone(context, phone)
                })
            }
        }
    }
}

@Composable
private fun AdminMiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(12.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AdminOrderCard(
    orderRow: OrderWithItems,
    lang: AppLang,
    viewModel: SabziViewModel,
    onOpenMap: (OrderEntity) -> Unit,
    onCall: (String) -> Unit,
) {
    val o = orderRow.order
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("#${o.orderCode} • ₹${o.grandTotal.toInt()}", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${t(lang, "Farmer", "किसान")}: ${o.farmerName}  →  ${t(lang, "Customer", "ग्राहक")}: ${o.customerName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusPill(o.status, lang)
            }

            orderRow.items.forEach { item ->
                Text(
                    "• ${if (lang == AppLang.HI) item.vegNameHi else item.vegNameEn}: ${SabziRepository.formatKg(item.quantityKg)} kg (₹${item.lineTotal.toInt()})",
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            MiniMapCard(
                lat = o.deliveryLat,
                lng = o.deliveryLng,
                label = "${o.deliveryAddress}" + if (o.landmark.isNotBlank()) " (${o.landmark})" else "",
                lang = lang,
                distanceKm = o.distanceKm,
                onOpenMaps = { onOpenMap(o) },
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { onCall(o.customerMobile) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                    Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(t(lang, "Customer", "ग्राहक"), style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(onClick = { onCall(o.farmerMobile) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                    Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(t(lang, "Farmer", "किसान"), style = MaterialTheme.typography.labelSmall)
                }
                Spacer(Modifier.weight(1f))
                PaymentBadge(o.paymentStatus, lang)
            }

            // Double Confirmation & Status Progression Actions
            when (o.status) {
                OrderStatus.FARMER_ACCEPTED -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { viewModel.adminCancelOrder(o, "Cancelled during admin verification") },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(t(lang, "Reject", "रद्द"))
                        }
                        Button(
                            onClick = { viewModel.adminConfirmOrder(o) },
                            modifier = Modifier.weight(1f).testTag("admin_confirm_${o.id}"),
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(t(lang, "Confirm Order", "पुष्टि करें"))
                        }
                    }
                }
                OrderStatus.ADMIN_CONFIRMED -> {
                    Button(
                        onClick = { viewModel.adminAdvanceStatus(o, OrderStatus.PREPARING) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(t(lang, "Start Preparing Order", "ऑर्डर तैयार करना शुरू करें"))
                    }
                }
                OrderStatus.PREPARING -> {
                    Button(
                        onClick = { viewModel.adminAdvanceStatus(o, OrderStatus.OUT_FOR_DELIVERY) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.DeliveryDining, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(t(lang, "Mark Out for Delivery", "डिलीवरी के लिए रवाना करें"))
                    }
                }
                OrderStatus.OUT_FOR_DELIVERY -> {
                    Button(
                        onClick = { viewModel.adminAdvanceStatus(o, OrderStatus.DELIVERED) },
                        modifier = Modifier.fillMaxWidth().testTag("admin_mark_delivered_${o.id}"),
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(t(lang, "Mark as Delivered", "डिलीवर किया गया"))
                    }
                }
                OrderStatus.PLACED -> {
                    Text(
                        t(lang, "Waiting for Step 1: Farmer acceptance", "चरण 1 लंबित: किसान की स्वीकृति की प्रतीक्षा"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
                else -> Unit
            }

            // Verify Doorstep Payment after delivery
            if (o.status == OrderStatus.DELIVERED || o.status == OrderStatus.SUCCESSFUL || o.status == OrderStatus.OUT_FOR_DELIVERY) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    t(lang, "Verify Doorstep Payment (After Delivery Only)", "डिलीवरी के बाद भुगतान सत्यापन"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = o.paymentStatus == PaymentStatus.CASH_RECEIVED,
                        onClick = { viewModel.updateOrderPayment(o, o.paymentMethod, PaymentStatus.CASH_RECEIVED) },
                        label = { Text(t(lang, "Cash Rcvd", "नकद"), maxLines = 1) },
                    )
                    FilterChip(
                        selected = o.paymentStatus == PaymentStatus.UPI_RECEIVED,
                        onClick = { viewModel.updateOrderPayment(o, o.paymentMethod, PaymentStatus.UPI_RECEIVED) },
                        label = { Text(t(lang, "UPI Rcvd", "UPI"), maxLines = 1) },
                    )
                    FilterChip(
                        selected = o.paymentStatus == PaymentStatus.COMPLETED,
                        onClick = { viewModel.updateOrderPayment(o, o.paymentMethod, PaymentStatus.COMPLETED) },
                        label = { Text(t(lang, "Completed", "पूर्ण"), maxLines = 1) },
                    )
                }
            }
        }
    }
}
