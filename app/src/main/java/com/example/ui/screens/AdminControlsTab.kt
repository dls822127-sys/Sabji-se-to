package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.AppStrings
import com.example.core.t
import com.example.data.AccountStatus
import com.example.data.AppLang
import com.example.data.AppSettingsEntity
import com.example.data.MarketPriceEntity
import com.example.data.RatingEntity
import com.example.data.SabziRepository
import com.example.data.UserEntity
import com.example.data.VegCategory
import com.example.ui.SabziViewModel
import com.example.ui.components.RatingChip

@Composable
fun AdminPricesTab(
    lang: AppLang,
    marketPrices: List<MarketPriceEntity>,
    onEdit: (MarketPriceEntity) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    t(
                        lang,
                        "Admin-Verified Market Prices (Not Amazon). Updating a max cap immediately prevents farmers from listing higher prices.",
                        "एडमिन-सत्यापित मंडी भाव। अधिकतम सीमा बदलने पर किसानों के सभी भाव तुरंत उसी सीमा के अंदर रहते हैं।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
        items(marketPrices, key = { it.id }) { mp ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(14.dp),
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "${if (lang == AppLang.HI) mp.nameHi else mp.nameEn} • ${AppStrings.categoryLabel(lang, mp.category)}",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            "${t(lang, "Village", "गाँव")}: ₹${mp.localVillagePrice.toInt()}/kg  •  ${t(lang, "Max Cap", "अधिकतम सीमा")}: ₹${mp.maxApprovedPrice.toInt()}/kg",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "${mp.marketName}, ${mp.location} • ${mp.verifiedDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { onEdit(mp) }) {
                        Icon(Icons.Filled.Edit, contentDescription = t(lang, "Edit price", "भाव बदलें"), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminUsersAndReviewsTab(
    lang: AppLang,
    farmers: List<UserEntity>,
    customers: List<UserEntity>,
    ratings: List<RatingEntity>,
    onUpdateStatus: (String, AccountStatus) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(t(lang, "Farmers (${farmers.size})", "किसान (${farmers.size})"), style = MaterialTheme.typography.titleMedium)
        }
        items(farmers, key = { it.id }) { f ->
            UserAdminCard(f, lang, onUpdateStatus)
        }
        item {
            Spacer(Modifier.height(4.dp))
            Text(t(lang, "Customers (${customers.size})", "ग्राहक (${customers.size})"), style = MaterialTheme.typography.titleMedium)
        }
        items(customers, key = { it.id }) { c ->
            UserAdminCard(c, lang, onUpdateStatus)
        }
        item {
            Spacer(Modifier.height(4.dp))
            Text(t(lang, "Customer Reviews (${ratings.size})", "ग्राहक समीक्षाएँ (${ratings.size})"), style = MaterialTheme.typography.titleMedium)
        }
        items(ratings, key = { "r_${it.id}" }) { r ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(r.customerName, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        RatingChip(r.stars.toDouble(), 0)
                    }
                    if (r.feedback.isNotBlank()) Text(r.feedback, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun UserAdminCard(
    u: UserEntity,
    lang: AppLang,
    onUpdateStatus: (String, AccountStatus) -> Unit,
) {
    val active = u.accountStatus == AccountStatus.ACTIVE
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
            Column(modifier = Modifier.weight(1f)) {
                Text(u.fullName, style = MaterialTheme.typography.titleSmall)
                Text("${u.mobile} • ${u.village}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    if (active) t(lang, "Status: Active", "स्थिति: सक्रिय") else t(lang, "Status: Suspended", "स्थिति: निलंबित"),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                )
            }
            if (active) {
                OutlinedButton(
                    onClick = { onUpdateStatus(u.id, AccountStatus.SUSPENDED) },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(t(lang, "Suspend", "रोकें"))
                }
            } else {
                Button(onClick = { onUpdateStatus(u.id, AccountStatus.ACTIVE) }) {
                    Text(t(lang, "Approve", "सक्रिय करें"))
                }
            }
        }
    }
}

@Composable
fun AdminSettingsTab(
    lang: AppLang,
    settings: AppSettingsEntity,
    viewModel: SabziViewModel,
) {
    var deliveryEnabled by remember(settings) { mutableStateOf(settings.deliveryChargeEnabled) }
    var deliveryChargeText by remember(settings) { mutableStateOf(settings.defaultDeliveryCharge.toInt().toString()) }
    var commissionEnabled by remember(settings) { mutableStateOf(settings.commissionEnabled) }
    var commissionText by remember(settings) { mutableStateOf(settings.commissionPercent.toString()) }
    var marketLoc by remember(settings) { mutableStateOf(settings.activeMarketLocation) }
    var upiId by remember(settings) { mutableStateOf(settings.merchantUpiId) }
    var deliveryBoysEnabled by remember(settings) { mutableStateOf(settings.deliveryBoysEnabled) }
    var multiVillageEnabled by remember(settings) { mutableStateOf(settings.multiVillageEnabled) }
    var analyticsEnabled by remember(settings) { mutableStateOf(settings.analyticsEnabled) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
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
                        Text(t(lang, "Language / भाषा", "भाषा / Language"), style = MaterialTheme.typography.titleSmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FilterChip(selected = lang == AppLang.HI, onClick = { viewModel.selectLanguage(AppLang.HI) }, label = { Text("हिन्दी") }, modifier = Modifier.weight(1f))
                        FilterChip(selected = lang == AppLang.EN, onClick = { viewModel.selectLanguage(AppLang.EN) }, label = { Text("English") }, modifier = Modifier.weight(1f))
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
                    Text(t(lang, "Market & Doorstep UPI Config", "मंडी व UPI सेटिंग"), style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = marketLoc,
                        onValueChange = { marketLoc = it },
                        label = { Text(t(lang, "Active Market Location", "सक्रिय मंडी स्थान")) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { upiId = it },
                        label = { Text(t(lang, "Merchant UPI ID (Doorstep QR)", "व्यापारी UPI ID")) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ToggleSettingRow(
                        label = t(lang, "Enable Delivery Charges (OFF initially)", "डिलीवरी शुल्क चालू करें"),
                        checked = deliveryEnabled,
                        onChange = { deliveryEnabled = it },
                    )
                    if (deliveryEnabled) {
                        OutlinedTextField(
                            value = deliveryChargeText,
                            onValueChange = { deliveryChargeText = it.filter(Char::isDigit) },
                            label = { Text(t(lang, "Delivery Charge (₹)", "डिलीवरी शुल्क (₹)")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    ToggleSettingRow(
                        label = t(lang, "Enable Farmer Commission (0% initially)", "किसान कमीशन चालू करें (प्रारंभ में 0%)"),
                        checked = commissionEnabled,
                        onChange = { commissionEnabled = it },
                    )
                    if (commissionEnabled) {
                        OutlinedTextField(
                            value = commissionText,
                            onValueChange = { commissionText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text(t(lang, "Commission (%)", "कमीशन (%)")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(t(lang, "Future Expansion Modules (Disabled by Default)", "भविष्य के विस्तार विकल्प"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    ToggleSettingRow(t(lang, "Delivery Boy Accounts", "डिलीवरी बॉय खाते"), deliveryBoysEnabled) { deliveryBoysEnabled = it }
                    ToggleSettingRow(t(lang, "Multiple Villages / Cities", "अनेक गाँव व शहर"), multiVillageEnabled) { multiVillageEnabled = it }
                    ToggleSettingRow(t(lang, "Business Analytics Dashboard", "व्यवसाय एनालिटिक्स"), analyticsEnabled) { analyticsEnabled = it }

                    Button(
                        onClick = {
                            viewModel.saveSettings(
                                settings.copy(
                                    deliveryChargeEnabled = deliveryEnabled,
                                    defaultDeliveryCharge = deliveryChargeText.toDoubleOrNull() ?: 0.0,
                                    commissionEnabled = commissionEnabled,
                                    commissionPercent = commissionText.toDoubleOrNull() ?: 0.0,
                                    activeMarketLocation = marketLoc.trim(),
                                    merchantUpiId = upiId.trim(),
                                    deliveryBoysEnabled = deliveryBoysEnabled,
                                    multiVillageEnabled = multiVillageEnabled,
                                    analyticsEnabled = analyticsEnabled,
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(t(lang, "Save Admin Settings", "एडमिन सेटिंग्स सहेजें"))
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { viewModel.logout() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(t(lang, "Sign Out", "लॉग आउट"))
            }
        }
    }
}

@Composable
private fun ToggleSettingRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun AdminMarketPriceDialog(
    existing: MarketPriceEntity?,
    defaultLocation: String,
    lang: AppLang,
    onDismiss: () -> Unit,
    onSave: (String, String, VegCategory, Double, Double, String, String, (String) -> Unit) -> Unit,
) {
    var nameEn by remember { mutableStateOf(existing?.nameEn ?: "") }
    var nameHi by remember { mutableStateOf(existing?.nameHi ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: VegCategory.DAILY) }
    var villagePrice by remember { mutableStateOf(existing?.localVillagePrice?.toInt()?.toString() ?: "20") }
    var maxPrice by remember { mutableStateOf(existing?.maxApprovedPrice?.toInt()?.toString() ?: "25") }
    var marketName by remember { mutableStateOf(existing?.marketName ?: "Kisan Mandi") }
    var location by remember { mutableStateOf(existing?.location ?: defaultLocation) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) t(lang, "Add Market Price", "नया मंडी भाव जोड़ें") else t(lang, "Update Market Price", "मंडी भाव अपडेट करें")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("Name (English)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = nameHi, onValueChange = { nameHi = it }, label = { Text("नाम (हिन्दी)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(VegCategory.DAILY, VegCategory.GREENS, VegCategory.SEASONAL).forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(AppStrings.categoryLabel(lang, cat), maxLines = 1) })
                    }
                }
                OutlinedTextField(
                    value = villagePrice,
                    onValueChange = { villagePrice = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(t(lang, "Local Village Price (₹/kg)", "गाँव बाज़ार भाव (₹/किग्रा)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = maxPrice,
                    onValueChange = { maxPrice = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(t(lang, "Max Approved Market Price (₹/kg)", "अधिकतम स्वीकृत भाव (₹/किग्रा)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(value = marketName, onValueChange = { marketName = it }, label = { Text(t(lang, "Market Name", "मंडी का नाम")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text(t(lang, "Location", "स्थान")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        nameEn,
                        nameHi,
                        category,
                        villagePrice.toDoubleOrNull() ?: 0.0,
                        maxPrice.toDoubleOrNull() ?: 0.0,
                        marketName,
                        location,
                    ) { err = it }
                }
            ) { Text(t(lang, "Save", "सहेजें")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(t(lang, "Cancel", "रद्द करें")) } },
    )
}
