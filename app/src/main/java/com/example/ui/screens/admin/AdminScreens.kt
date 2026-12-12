package com.example.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.KpiCard
import com.example.ui.theme.OmanGoldSecondary
import com.example.ui.theme.OmanGreenPrimary
import com.example.ui.viewmodel.AdminTab

@Composable
fun AdminScreens(
    adminTab: AdminTab,
    tours: List<Tour>,
    guides: List<TourGuide>,
    bookings: List<Booking>,
    currentLanguage: AppLanguage,
    onToggleTourActive: (String) -> Unit,
    onUpdateTourPrice: (String, Double) -> Unit,
    onShowSnackbar: (String) -> Unit
) {
    val isAr = currentLanguage == AppLanguage.ARABIC

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_main_screens")
    ) {
        when (adminTab) {
            AdminTab.DASHBOARD -> AdminDashboardTab(tours, guides, bookings, isAr)
            AdminTab.TOURS_MGMT -> AdminToursMgmtTab(tours, isAr, onToggleTourActive, onUpdateTourPrice)
            AdminTab.GUIDES_MGMT -> AdminGuidesMgmtTab(guides, isAr, onShowSnackbar)
        }
    }
}

@Composable
private fun AdminDashboardTab(
    tours: List<Tour>,
    guides: List<TourGuide>,
    bookings: List<Booking>,
    isAr: Boolean
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = if (isAr) "لوحة المؤشرات والنمو السياحي (منصة مرشد عُمان)" else "Oman Tourism Platform Analytics",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(
                    title = if (isAr) "إجمالي الإيرادات السياحية" else "Platform Revenue",
                    value = "48,950 ر.ع",
                    subtitle = "+24% نمو موسمي",
                    icon = Icons.Default.MonetizationOn,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = if (isAr) "الحجوزات المؤكدة" else "Total Bookings",
                    value = "1,280 حجز",
                    subtitle = "معدل إلغاء منخفض 1.2%",
                    icon = Icons.Default.ConfirmationNumber,
                    accentColor = OmanGoldSecondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(
                    title = if (isAr) "المرشدين العمانيين المعتمدين" else "Licensed Omani Guides",
                    value = "${guides.size} مرشد",
                    subtitle = "100% تراخيص سارية",
                    icon = Icons.Default.VerifiedUser,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = if (isAr) "رضا السياح العام" else "Traveler Satisfaction",
                    value = "98.4%",
                    subtitle = "تقييم ممتاز 4.9/5",
                    icon = Icons.Default.SentimentSatisfiedAlt,
                    accentColor = OmanGreenPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isAr) "توزيع الحجوزات حسب محافظات السلطنة" else "Bookings Distribution by Governorate",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )

                    RegionProgressRow("محافظة ظفار (خريف صلالة)", 0.38f, "38%")
                    RegionProgressRow("محافظة الشرقية (رمال بدية وأودية صور)", 0.26f, "26%")
                    RegionProgressRow("محافظة الداخلية (نزوى وجبل شمس)", 0.20f, "20%")
                    RegionProgressRow("محافظة مسقط وجزر الديمانيات", 0.16f, "16%")
                }
            }
        }
    }
}

@Composable
private fun RegionProgressRow(name: String, progress: Float, percentText: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = name, style = MaterialTheme.typography.bodySmall)
            Text(text = percentText, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = OmanGreenPrimary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun AdminToursMgmtTab(
    tours: List<Tour>,
    isAr: Boolean,
    onToggleTourActive: (String) -> Unit,
    onUpdateTourPrice: (String, Double) -> Unit
) {
    var editingTour by remember { mutableStateOf<Tour?>(null) }
    var newPriceText by remember { mutableStateOf("") }

    if (editingTour != null) {
        AlertDialog(
            onDismissRequest = { editingTour = null },
            title = { Text(if (isAr) "تعديل سعر الجولة السياحية" else "Edit Tour Price") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = editingTour?.titleAr ?: "")
                    OutlinedTextField(
                        value = newPriceText,
                        onValueChange = { newPriceText = it },
                        label = { Text(if (isAr) "السعر الجديد بالريال العماني (ر.ع)" else "New Price in OMR") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val p = newPriceText.toDoubleOrNull()
                        if (p != null && editingTour != null) {
                            onUpdateTourPrice(editingTour!!.id, p)
                        }
                        editingTour = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OmanGreenPrimary)
                ) {
                    Text(if (isAr) "حفظ التعديل" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTour = null }) {
                    Text(if (isAr) "إلغاء" else "Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (isAr) "إدارة كتالوج الجولات والتسعير" else "Tours Catalog & Pricing Controls",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(tours) { tour ->
                ElevatedCard(shape = RoundedCornerShape(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = tour.titleAr, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(text = "${tour.governorate.labelAr} • ${tour.priceOmr.toInt()} ر.ع للشخص", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            Text(
                                text = if (tour.isActive) "منشورة ومتاحة للحجز" else "موقوفة مؤقتاً",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (tour.isActive) OmanGreenPrimary else Color.Red
                            )
                        }

                        IconButton(
                            onClick = {
                                editingTour = tour
                                newPriceText = tour.priceOmr.toInt().toString()
                            }
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Price", tint = OmanGoldSecondary)
                        }

                        Switch(
                            checked = tour.isActive,
                            onCheckedChange = { onToggleTourActive(tour.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminGuidesMgmtTab(
    guides: List<TourGuide>,
    isAr: Boolean,
    onShowSnackbar: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (isAr) "سجل تراخيص المرشدين السياحيين العمانيين" else "Omani Tour Guides Licensing Registry",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(guides) { guide ->
                ElevatedCard(shape = RoundedCornerShape(14.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = guide.nameAr, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.Verified, contentDescription = null, tint = OmanGreenPrimary, modifier = Modifier.size(16.dp))
                            }
                            Surface(
                                color = Color(0xFFE8F5E9),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "مرخص رسمياً",
                                    color = Color(0xFF2E7D32),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(text = "رقم الاعتماد: ${guide.licenseNumber} • خبرة ${guide.experienceYears} سنوات", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Text(text = "المحافظة: ${guide.governorate.labelAr} • اللغات: ${guide.languages.joinToString("، ")}", style = MaterialTheme.typography.labelSmall)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            OutlinedButton(
                                onClick = { onShowSnackbar("تم تجديد صلاحية ترخيص المرشد لعام 2027") },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text(if (isAr) "تجديد الاعتماد" else "Renew License", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
