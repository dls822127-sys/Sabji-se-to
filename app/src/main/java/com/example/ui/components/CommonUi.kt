package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.AppStrings
import com.example.core.t
import com.example.data.AppLang
import com.example.data.NotificationEntity
import com.example.data.OrderStatus
import com.example.data.PaymentStatus
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

fun resolveVegDrawable(name: String): Int = when (name) {
    "img_veg_potato" -> R.drawable.img_veg_potato
    "img_veg_onion" -> R.drawable.img_veg_onion
    "img_veg_tomato" -> R.drawable.img_veg_tomato
    "img_veg_brinjal" -> R.drawable.img_veg_brinjal
    "img_veg_okra" -> R.drawable.img_veg_okra
    "img_veg_cauliflower" -> R.drawable.img_veg_cauliflower
    "img_veg_cabbage" -> R.drawable.img_veg_cabbage
    "img_veg_carrot" -> R.drawable.img_veg_carrot
    "img_veg_peas" -> R.drawable.img_veg_peas
    "img_veg_pumpkin" -> R.drawable.img_veg_pumpkin
    "img_veg_bottle_gourd" -> R.drawable.img_veg_bottle_gourd
    "img_veg_cucumber" -> R.drawable.img_veg_cucumber
    "img_veg_bitter_gourd" -> R.drawable.img_veg_bitter_gourd
    "img_veg_chilli" -> R.drawable.img_veg_chilli
    "img_veg_coriander" -> R.drawable.img_veg_coriander
    "img_veg_staples" -> R.drawable.img_veg_staples
    "img_veg_seasonal" -> R.drawable.img_veg_seasonal
    else -> R.drawable.img_veg_greens
}

@Composable
fun VegPhoto(
    drawableName: String,
    customPhotoPath: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val fallbackRes = resolveVegDrawable(drawableName)
    val previewPainter = if (LocalInspectionMode.current) painterResource(fallbackRes) else null
    val model: Any = customPhotoPath?.takeIf { File(it).exists() }?.let { File(it) } ?: fallbackRes
    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}

@Composable
fun BrandLogoMark(size: Dp = 56.dp, modifier: Modifier = Modifier) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.ic_sabzisetu_icon) else null
    AsyncImage(
        model = R.drawable.ic_sabzisetu_icon,
        contentDescription = "SabziSetu Logo",
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f)),
    )
}

@Composable
fun StatusPill(
    status: OrderStatus,
    lang: AppLang,
    modifier: Modifier = Modifier,
) {
    val (bg, fg) = when (status) {
        OrderStatus.PLACED -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        OrderStatus.FARMER_ACCEPTED -> Color(0xFFE3F2FD) to Color(0xFF0D47A1)
        OrderStatus.ADMIN_CONFIRMED, OrderStatus.PREPARING -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        OrderStatus.OUT_FOR_DELIVERY -> Color(0xFFFFF3E0) to Color(0xFFBF360C)
        OrderStatus.DELIVERED, OrderStatus.SUCCESSFUL -> Color(0xFFD7F2DF) to Color(0xFF0B5D27)
        OrderStatus.REJECTED, OrderStatus.CANCELLED -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(99.dp),
        modifier = modifier,
    ) {
        Text(
            text = AppStrings.statusLabel(lang, status),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

@Composable
fun PaymentBadge(paymentStatus: PaymentStatus, lang: AppLang) {
    val (bg, fg) = when (paymentStatus) {
        PaymentStatus.PENDING -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        PaymentStatus.CASH_RECEIVED, PaymentStatus.UPI_RECEIVED -> Color(0xFFE3F2FD) to Color(0xFF0D47A1)
        PaymentStatus.COMPLETED -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    }
    Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
        Text(
            text = AppStrings.paymentStatusLabel(lang, paymentStatus),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun RatingChip(rating: Double, count: Int) {
    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shape = RoundedCornerShape(99.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(13.dp),
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = String.format(Locale.US, "%.1f", if (rating > 0) rating else 4.5) +
                    if (count > 0) " ($count)" else "",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun OrderProgressTimeline(
    status: OrderStatus,
    farmerConfirmed: Boolean,
    adminConfirmed: Boolean,
    lang: AppLang,
    modifier: Modifier = Modifier,
) {
    val steps = listOf(
        OrderStatus.PLACED,
        OrderStatus.FARMER_ACCEPTED,
        OrderStatus.ADMIN_CONFIRMED,
        OrderStatus.PREPARING,
        OrderStatus.OUT_FOR_DELIVERY,
        OrderStatus.DELIVERED,
        OrderStatus.SUCCESSFUL,
    )
    if (status == OrderStatus.REJECTED || status == OrderStatus.CANCELLED) {
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(12.dp),
            ) {
                Icon(Icons.Filled.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(8.dp))
                Text(
                    AppStrings.statusLabel(lang, status),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }
        return
    }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Double confirmation summary row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ConfirmationChip(
                label = t(lang, "1. Farmer", "1. किसान"),
                confirmed = farmerConfirmed,
                modifier = Modifier.weight(1f),
            )
            ConfirmationChip(
                label = t(lang, "2. Admin", "2. एडमिन"),
                confirmed = adminConfirmed,
                modifier = Modifier.weight(1f),
            )
        }

        steps.forEachIndexed { idx, step ->
            val reached = status.stepIndex >= step.stepIndex
            val isCurrent = status == step
            val dotColor = if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                ) {
                    if (reached) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "${idx + 1}. ${AppStrings.statusLabel(lang, step)}",
                    style = if (isCurrent) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
                    color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
}

@Composable
private fun ConfirmationChip(label: String, confirmed: Boolean, modifier: Modifier = Modifier) {
    Surface(
        color = if (confirmed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            1.dp,
            if (confirmed) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
        ) {
            Icon(
                imageVector = if (confirmed) Icons.Filled.Check else Icons.Filled.LocationOn,
                contentDescription = null,
                tint = if (confirmed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = "$label: " + if (confirmed) "✓" else "…",
                style = MaterialTheme.typography.labelMedium,
                color = if (confirmed) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun MiniMapCard(
    lat: Double,
    lng: Double,
    label: String,
    lang: AppLang,
    distanceKm: Double = 0.0,
    onOpenMaps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val bgTint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    val roadColor = MaterialTheme.colorScheme.surface
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgTint),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpenMaps() },
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Stylized village/city map grid
                    val w = size.width
                    val h = size.height
                    for (i in 1..4) {
                        drawLine(
                            color = roadColor.copy(alpha = 0.75f),
                            start = Offset(0f, h * i / 5f),
                            end = Offset(w, h * i / 5f + (if (i % 2 == 0) 6f else -6f)),
                            strokeWidth = if (i == 2) 10f else 5f,
                        )
                    }
                    for (i in 1..5) {
                        drawLine(
                            color = roadColor.copy(alpha = 0.75f),
                            start = Offset(w * i / 6f, 0f),
                            end = Offset(w * i / 6f + 12f, h),
                            strokeWidth = if (i == 3) 9f else 5f,
                        )
                    }
                    // Route curve
                    val path = Path().apply {
                        moveTo(w * 0.22f, h * 0.72f)
                        quadraticTo(w * 0.5f, h * 0.25f, w * 0.72f, h * 0.52f)
                    }
                    drawPath(path, color = primary, style = Stroke(width = 6f))
                    // Origin marker (Farm)
                    drawCircle(color = Color(0xFFD98218), radius = 10f, center = Offset(w * 0.22f, h * 0.72f))
                    drawCircle(color = Color.White, radius = 4f, center = Offset(w * 0.22f, h * 0.72f))
                    // Destination marker (Home)
                    drawCircle(color = primary, radius = 14f, center = Offset(w * 0.72f, h * 0.52f))
                    drawCircle(color = Color.White, radius = 6f, center = Offset(w * 0.72f, h * 0.52f))
                }
                if (distanceKm > 0.0) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(99.dp),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp),
                    ) {
                        Text(
                            text = "${distanceKm} km",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Icon(
                    Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label.ifBlank { t(lang, "Open Location on Map", "मैप पर लोकेशन देखें") },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (lat != 0.0 || lng != 0.0) {
                        Text(
                            text = String.format(Locale.US, "%.4f, %.4f", lat, lng),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = t(lang, "Open Map", "मैप खोलें"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
fun UpiQrCard(
    upiId: String,
    amount: Double,
    orderCode: String,
    lang: AppLang,
) {
    val fg = MaterialTheme.colorScheme.onSurface
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.QrCode2, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(6.dp))
                Text(
                    t(lang, "Doorstep Merchant UPI QR", "डिलीवरी पर व्यापारी UPI QR"),
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            Spacer(Modifier.height(10.dp))
            // Deterministic QR-style pattern seeded by orderCode + upiId
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .padding(10.dp),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val grid = 15
                    val cell = size.width / grid
                    val seed = abs((upiId + orderCode).hashCode())
                    fun drawFinder(ox: Int, oy: Int) {
                        drawRect(fg, topLeft = Offset(ox * cell, oy * cell), size = Size(cell * 4, cell * 4))
                        drawRect(Color.White, topLeft = Offset((ox + 0.7f) * cell, (oy + 0.7f) * cell), size = Size(cell * 2.6f, cell * 2.6f))
                        drawRect(fg, topLeft = Offset((ox + 1.3f) * cell, (oy + 1.3f) * cell), size = Size(cell * 1.4f, cell * 1.4f))
                    }
                    drawFinder(0, 0)
                    drawFinder(grid - 4, 0)
                    drawFinder(0, grid - 4)
                    for (r in 0 until grid) {
                        for (c in 0 until grid) {
                            val inFinder = (r < 5 && c < 5) || (r < 5 && c >= grid - 5) || (r >= grid - 5 && c < 5)
                            if (inFinder) continue
                            val bit = ((r * 31 + c * 17 + seed) xor (r * c + 7)) % 3 == 0
                            if (bit) {
                                drawRect(
                                    color = fg,
                                    topLeft = Offset(c * cell, r * cell),
                                    size = Size(cell * 0.92f, cell * 0.92f),
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "UPI: $upiId",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = t(lang, "Pay ₹${amount.toInt()} only AFTER receiving vegetables", "सब्ज़ी मिलने के बाद ही ₹${amount.toInt()} का भुगतान करें"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun NotificationBellButton(
    unreadCount: Int,
    onClick: () -> Unit,
    lang: AppLang,
) {
    IconButton(onClick = onClick) {
        BadgedBox(
            badge = {
                if (unreadCount > 0) {
                    Badge { Text(unreadCount.coerceAtMost(9).toString()) }
                }
            }
        ) {
            Icon(
                imageVector = Icons.Filled.Notifications,
                contentDescription = t(lang, "Notifications", "सूचनाएँ"),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    notifications: List<NotificationEntity>,
    lang: AppLang,
    onDismiss: () -> Unit,
    onMarkAllRead: () -> Unit,
) {
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    t(lang, "Notifications", "सूचनाएँ"),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                if (notifications.any { !it.isRead }) {
                    TextButton(onClick = onMarkAllRead) {
                        Text(t(lang, "Mark all read", "सभी पढ़ें"))
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            if (notifications.isEmpty()) {
                Text(
                    t(lang, "No notifications yet.", "अभी कोई सूचना नहीं है।"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp),
                )
            } else {
                notifications.take(15).forEach { n ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (!n.isRead) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                else Color.Transparent,
                                RoundedCornerShape(10.dp),
                            )
                            .padding(10.dp),
                    ) {
                        Text(
                            text = if (lang == AppLang.HI) n.titleHi else n.titleEn,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (lang == AppLang.HI) n.bodyHi else n.bodyEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = sdf.format(Date(n.createdAt)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text(t(lang, "Close", "बंद करें"))
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(28.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
