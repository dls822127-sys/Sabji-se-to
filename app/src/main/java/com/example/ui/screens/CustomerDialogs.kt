package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.LocationHelper
import com.example.core.t
import com.example.data.AppLang
import com.example.data.DeliveryAddressEntity
import com.example.data.OrderEntity
import com.example.data.UserEntity
import kotlinx.coroutines.launch

@Composable
fun AddAddressDialog(
    user: UserEntity,
    lang: AppLang,
    onDismiss: () -> Unit,
    onSave: (DeliveryAddressEntity) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var label by remember { mutableStateOf(t(lang, "Home", "घर")) }
    var house by remember { mutableStateOf(user.houseNumber) }
    var village by remember { mutableStateOf(user.village) }
    var landmark by remember { mutableStateOf(user.landmark) }
    var fullAddr by remember { mutableStateOf(user.fullAddress) }
    var mobile by remember { mutableStateOf(user.mobile) }
    var lat by remember { mutableDoubleStateOf(user.latitude) }
    var lng by remember { mutableDoubleStateOf(user.longitude) }
    var gpsMsg by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            gpsMsg = t(lang, "Fetching GPS...", "GPS लोकेशन मिल रही है...")
            scope.launch {
                val loc = LocationHelper.fetchCurrentLocation(context)
                if (loc != null) {
                    lat = loc.latitude
                    lng = loc.longitude
                    if (loc.village.isNotBlank()) village = loc.village
                    if (loc.fullAddress.isNotBlank()) fullAddr = loc.fullAddress
                    gpsMsg = t(lang, "GPS location captured ✓", "GPS लोकेशन जुड़ गई ✓")
                } else {
                    gpsMsg = t(lang, "GPS unavailable — please edit manually.", "GPS उपलब्ध नहीं — कृपया पता स्वयं लिखें।")
                }
            }
        } else {
            gpsMsg = t(lang, "Location denied — enter address manually.", "अनुमति अस्वीकृत — पता स्वयं लिखें।")
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(t(lang, "Add Delivery Address", "डिलीवरी पता जोड़ें")) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                OutlinedButton(
                    onClick = {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(t(lang, "Use Current GPS Location", "वर्तमान GPS लोकेशन लें"))
                }
                if (gpsMsg != null) {
                    Text(gpsMsg!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(t(lang, "Label (Home / Shop)", "नाम (घर / दुकान)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = house,
                    onValueChange = { house = it },
                    label = { Text(t(lang, "House Number", "मकान नंबर")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = village,
                    onValueChange = { village = it },
                    label = { Text(t(lang, "Village / Locality", "गाँव / मोहल्ला")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = landmark,
                    onValueChange = { landmark = it },
                    label = { Text(t(lang, "Landmark", "नज़दीकी पहचान")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = fullAddr,
                    onValueChange = { fullAddr = it },
                    label = { Text(t(lang, "Full Address", "पूरा पता")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { if (it.length <= 10) mobile = it.filter(Char::isDigit) },
                    label = { Text(t(lang, "Mobile Number", "मोबाइल नंबर")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val composed = fullAddr.ifBlank { listOf(house, village, landmark).filter { it.isNotBlank() }.joinToString(", ") }
                    onSave(
                        DeliveryAddressEntity(
                            userId = user.id,
                            label = label.ifBlank { t(lang, "Home", "घर") },
                            houseNumber = house.trim(),
                            village = village.trim(),
                            landmark = landmark.trim(),
                            fullAddress = composed,
                            mobile = mobile.ifBlank { user.mobile },
                            latitude = lat,
                            longitude = lng,
                            isDefault = true,
                        )
                    )
                },
                enabled = village.isNotBlank() || fullAddr.isNotBlank(),
            ) {
                Text(t(lang, "Save", "सहेजें"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(t(lang, "Cancel", "रद्द करें"))
            }
        },
    )
}

@Composable
fun RateOrderDialog(
    order: OrderEntity,
    lang: AppLang,
    onDismiss: () -> Unit,
    onSubmit: (Int, String, Boolean, Boolean, Boolean, Boolean) -> Unit,
) {
    var stars by remember { mutableIntStateOf(5) }
    var feedback by remember { mutableStateOf("") }
    var wasFresh by remember { mutableStateOf(true) }
    var wasQualityGood by remember { mutableStateOf(true) }
    var wasQuantityCorrect by remember { mutableStateOf(true) }
    var wasDeliveryOk by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(t(lang, "Rate Quality • #${order.orderCode}", "गुणवत्ता रेटिंग • #${order.orderCode}")) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                Text(
                    t(lang, "How were ${order.farmerName}'s vegetables?", "${order.farmerName} की सब्ज़ियाँ कैसी थीं?"),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    (1..5).forEach { value ->
                        IconButton(onClick = { stars = value }) {
                            Icon(
                                imageVector = if (value <= stars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = "$value stars",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }
                }
                RatingCheckRow(t(lang, "Was the vegetable fresh?", "क्या सब्ज़ी ताज़ी थी?"), wasFresh) { wasFresh = it }
                RatingCheckRow(t(lang, "Was the quality good?", "क्या गुणवत्ता अच्छी थी?"), wasQualityGood) { wasQualityGood = it }
                RatingCheckRow(t(lang, "Was the quantity correct?", "क्या मात्रा/वज़न सही था?"), wasQuantityCorrect) { wasQuantityCorrect = it }
                RatingCheckRow(t(lang, "Was the delivery satisfactory?", "क्या डिलीवरी संतोषजनक थी?"), wasDeliveryOk) { wasDeliveryOk = it }
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    label = { Text(t(lang, "Write feedback (optional)", "अपनी टिप्पणी लिखें (वैकल्पिक)")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(stars, feedback, wasFresh, wasQualityGood, wasQuantityCorrect, wasDeliveryOk)
                }
            ) {
                Text(t(lang, "Submit Rating", "रेटिंग भेजें"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(t(lang, "Later", "बाद में"))
            }
        },
    )
}

@Composable
private fun RatingCheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        ) {
            Checkbox(checked = checked, onCheckedChange = onChange)
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (checked) FontWeight.Medium else FontWeight.Normal,
            )
        }
    }
}
