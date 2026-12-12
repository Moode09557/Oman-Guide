package com.example.ui.screens.guide

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.KpiCard
import com.example.ui.theme.OmanGoldSecondary
import com.example.ui.theme.OmanGreenPrimary
import com.example.ui.viewmodel.GuideTab

@Composable
fun GuideScreens(
    guideTab: GuideTab,
    bookings: List<Booking>,
    guides: List<TourGuide>,
    currentLanguage: AppLanguage,
    onToggleAvailability: (String) -> Unit,
    onUpdateBookingStatus: (String, BookingStatus) -> Unit,
    onShowSnackbar: (String) -> Unit
) {
    val isAr = currentLanguage == AppLanguage.ARABIC
    val currentGuide = guides.firstOrNull() ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("guide_main_screens")
    ) {
        when (guideTab) {
            GuideTab.SCHEDULE -> GuideScheduleTab(bookings, currentGuide, isAr, onUpdateBookingStatus)
            GuideTab.ROSTER -> GuideRosterTab(bookings, isAr, onUpdateBookingStatus, onShowSnackbar)
            GuideTab.EARNINGS -> GuideEarningsTab(bookings, isAr)
            GuideTab.PROFILE -> GuideProfileTab(currentGuide, isAr, onToggleAvailability)
        }
    }
}

@Composable
private fun GuideScheduleTab(
    bookings: List<Booking>,
    guide: TourGuide,
    isAr: Boolean,
    onUpdateBookingStatus: (String, BookingStatus) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = OmanGreenPrimary
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isAr) "مرحباً بك يا ${guide.nameAr} 🇴🇲" else "Welcome ${guide.nameEn} 🇴🇲",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = if (isAr) "لديك جولة ميدانية مؤكدة اليوم في رمال الشرقية • 6 سياح" else "You have 1 active tour departure today in Wahiba Sands • 6 travelers",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isAr) "موعد الانطلاق القادم: اليوم 02:00 م" else "Next departure: Today 02:00 PM",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = if (isAr) "الجولات المجدولة وحجوزات السياح" else "Scheduled Tours & Bookings",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(bookings) { booking ->
            ElevatedCard(
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = booking.id,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = OmanGreenPrimary)
                        )
                        Surface(
                            color = if (booking.status == BookingStatus.CONFIRMED) Color(0xFFE8F5E9) else Color(0xFFECEFF1),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isAr) booking.status.labelAr else booking.status.labelEn,
                                color = if (booking.status == BookingStatus.CONFIRMED) Color(0xFF2E7D32) else Color.DarkGray,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = if (isAr) booking.tourTitleAr else booking.tourTitleEn,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "📅 ${booking.date} (${booking.timeSlot})", style = MaterialTheme.typography.bodySmall)
                        Text(text = "👥 ${booking.guestsCount} ضيوف", style = MaterialTheme.typography.bodySmall)
                    }

                    Text(
                        text = "المسافر: ${booking.customerName} (${booking.customerPhone})",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )

                    if (booking.status == BookingStatus.CONFIRMED) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onUpdateBookingStatus(booking.id, BookingStatus.COMPLETED) },
                                colors = ButtonDefaults.buttonColors(containerColor = OmanGreenPrimary),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(if (isAr) "إتمام الجولة بنجاح" else "Complete Tour", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideRosterTab(
    bookings: List<Booking>,
    isAr: Boolean,
    onUpdateBookingStatus: (String, BookingStatus) -> Unit,
    onShowSnackbar: (String) -> Unit
) {
    val confirmedBookings = bookings.filter { it.status == BookingStatus.CONFIRMED }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ElevatedCard(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = null,
                    tint = OmanGreenPrimary,
                    modifier = Modifier.size(32.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAr) "مسح تذاكر وباركود السياح (QR Check-in)" else "QR Ticket Scanner",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (isAr) "تحضير فوري للمسافرين عند نقطة التجمع" else "Instant traveler attendance check",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { onShowSnackbar(if (isAr) "تم مسح تذكرة السائح وتأكيد الحضور بنجاح" else "Pass scanned: Guest Checked In") },
                    colors = ButtonDefaults.buttonColors(containerColor = OmanGreenPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (isAr) "مسح QR" else "Scan")
                }
            }
        }

        Text(
            text = if (isAr) "قائمة الحضور للمجموعات الحالية" else "Active Travelers Attendance List",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(confirmedBookings) { booking ->
                ElevatedCard(shape = RoundedCornerShape(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = booking.customerName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(text = "${booking.guestsCount} ضيوف • ${booking.tourTitleAr}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            Text(text = "هاتف: ${booking.customerPhone}", style = MaterialTheme.typography.labelSmall, color = OmanGreenPrimary)
                        }

                        Surface(
                            color = Color(0xFFE8F5E9),
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Check, contentDescription = "Present", tint = Color(0xFF2E7D32))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideEarningsTab(bookings: List<Booking>, isAr: Boolean) {
    val totalRevenue = bookings.sumOf { it.totalAmountOmr }
    val guideShare = totalRevenue * 0.85 // 85% payout to local Omani guide

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (isAr) "العوائد المالية للمرشد" else "Guide Financials & Payouts",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KpiCard(
                title = if (isAr) "صافي الأرباح (ر.ع)" else "Net Earnings",
                value = String.format("%.1f ر.ع", guideShare),
                subtitle = "+18% عن الشهر السابق",
                icon = Icons.Default.Payments,
                modifier = Modifier.weight(1f)
            )
            KpiCard(
                title = if (isAr) "الجولات المنفذة" else "Tours Completed",
                value = "${bookings.size}",
                subtitle = "تقييم 5 نجوم ممتاز",
                icon = Icons.Default.MilitaryTech,
                accentColor = OmanGoldSecondary,
                modifier = Modifier.weight(1f)
            )
        }

        ElevatedCard(shape = RoundedCornerShape(14.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isAr) "تفاصيل التحويل البنكي القادم" else "Upcoming Direct Bank Transfer",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "بنك مسقط (Bank Muscat) •••••••• 4402",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Text(
                    text = if (isAr) "يتم إيداع العوائد تلقائياً كل أسبوعين إلى حساب المرشد البنكي" else "Earnings deposited bi-weekly directly to bank",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun GuideProfileTab(
    guide: TourGuide,
    isAr: Boolean,
    onToggleAvailability: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ElevatedCard(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = OmanGreenPrimary,
                        shape = CircleShape,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Hiking, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = if (isAr) guide.nameAr else guide.nameEn, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.Verified, contentDescription = null, tint = OmanGreenPrimary, modifier = Modifier.size(18.dp))
                        }
                        Text(text = "رقم ترخيص وزارة التراث: ${guide.licenseNumber}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Text(text = "المحافظة: ${guide.governorate.labelAr}", style = MaterialTheme.typography.labelSmall, color = OmanGreenPrimary)
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = if (isAr) "حالة التوافر للجولات الجديدة" else "Tour Booking Availability", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                        Text(
                            text = if (guide.isAvailable) "متاح لاستقبال الحجوزات الميدانية" else "غير متاح حالياً (في إجازة)",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (guide.isAvailable) OmanGreenPrimary else Color.Red
                        )
                    }

                    Switch(
                        checked = guide.isAvailable,
                        onCheckedChange = { onToggleAvailability(guide.id) }
                    )
                }

                HorizontalDivider()

                Text(text = if (isAr) "اللغات المعتمدة" else "Certified Languages", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    guide.languages.forEach { lang ->
                        SuggestionChip(onClick = {}, label = { Text(lang) })
                    }
                }
            }
        }
    }
}
