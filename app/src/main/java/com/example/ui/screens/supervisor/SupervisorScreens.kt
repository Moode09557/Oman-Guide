package com.example.ui.screens.supervisor

import androidx.compose.foundation.background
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
import com.example.ui.viewmodel.SupervisorTab

@Composable
fun SupervisorScreens(
    supervisorTab: SupervisorTab,
    tours: List<Tour>,
    guides: List<TourGuide>,
    bookings: List<Booking>,
    currentLanguage: AppLanguage,
    onShowSnackbar: (String) -> Unit
) {
    val isAr = currentLanguage == AppLanguage.ARABIC

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("supervisor_main_screens")
    ) {
        when (supervisorTab) {
            SupervisorTab.OPERATIONS -> SupervisorOperationsTab(tours, isAr, onShowSnackbar)
            SupervisorTab.DISPATCH -> SupervisorDispatchTab(guides, tours, isAr, onShowSnackbar)
            SupervisorTab.SAFETY -> SupervisorSafetyTab(isAr, onShowSnackbar)
        }
    }
}

@Composable
private fun SupervisorOperationsTab(
    tours: List<Tour>,
    isAr: Boolean,
    onShowSnackbar: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Operational Overview Header
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(
                    title = if (isAr) "الجولات الميدانية النشطة" else "Active Field Tours",
                    value = "8 جولات",
                    subtitle = "في 5 محافظات عمانية",
                    icon = Icons.Default.Sensors,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = if (isAr) "إجمالي السياح بالميدان" else "Tourists in Field",
                    value = "42 سائح",
                    subtitle = "جميع الفرق متصلة GPS",
                    icon = Icons.Default.Groups,
                    accentColor = OmanGoldSecondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Weather & Safety Alert Card
        item {
            ElevatedCard(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFFFFF8E1))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color(0xFFF57F17),
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "تنبيه الأرصاد الجوية العُمانية" else "Oman Met Weather Advisory",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                        )
                        Text(
                            text = if (isAr) "احتمالية هطول أمطار رعدية خفيفة على جبال الحجر الشرقي. تم توجيه مرشدي وادي شاب بأخذ الحيطة والتنسيق مع الدفاع المدني."
                            else "Mild rain alert near Al Hajar mountains. Guides advised to monitor wadi water levels.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF4E342E)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = if (isAr) "متابعة مسارات الجولات والفرق الميدانية" else "Live Field Tours Radar",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(tours) { tour ->
            ElevatedCard(shape = RoundedCornerShape(14.dp)) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = OmanGreenPrimary.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = tour.governorate.labelAr,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = OmanGreenPrimary),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(color = Color(0xFF4CAF50), shape = CircleShape, modifier = Modifier.size(8.dp)) {}
                            Text(text = "مباشر (متصل)", style = MaterialTheme.typography.labelSmall, color = Color(0xFF2E7D32))
                        }
                    }

                    Text(text = tour.titleAr, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(text = "المرشد المسؤول: ${tour.guideNameAr} (${tour.guidePhone})", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "نقطة التجمع: ${tour.meetingPointAr}", style = MaterialTheme.typography.labelSmall)
                        OutlinedButton(
                            onClick = { onShowSnackbar("تم إرسال إشارة تفقد للاتصال بالمرشد الميداني") },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text(if (isAr) "تواصل لاسلكي" else "Ping Radio", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SupervisorDispatchTab(
    guides: List<TourGuide>,
    tours: List<Tour>,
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
            text = if (isAr) "غرفة التوزيع والتعيين الميداني للمرشدين" else "Guide Dispatch & Assignment",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(guides) { guide ->
                ElevatedCard(shape = RoundedCornerShape(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = OmanGreenPrimary,
                            shape = CircleShape,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = Color.White)
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = guide.nameAr, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(text = guide.governorate.labelAr, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text(
                                text = if (guide.isAvailable) "جاهز للتعيين الميداني" else "في مهمة جولة حالية",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (guide.isAvailable) Color(0xFF2E7D32) else Color(0xFFE65100)
                            )
                        }

                        Button(
                            onClick = { onShowSnackbar("تم تعيين ${guide.nameAr} للجولة القادمة") },
                            colors = ButtonDefaults.buttonColors(containerColor = OmanGreenPrimary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(if (isAr) "تعيين" else "Dispatch", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SupervisorSafetyTab(isAr: Boolean, onShowSnackbar: (String) -> Unit) {
    val checklist = remember {
        mutableStateListOf(
            "فحص ترخيص وزارة التراث والسياحة لكافة المرشدين" to true,
            "التأكد من توفر حقيبة إسعافات أولية متكاملة وجهاز اتصال لاسلكي" to true,
            "سلامة إطارات مركبات الدفع الرباعي 4x4 وتوفر رافعة صحراوية" to true,
            "توفر سترات نجاة بحرية معتمدة لرحلات الداو والغوص" to true,
            "التنسيق المسبق مع حراس المحميات الطبيعية (الديمانيات وظفار)" to false,
            "مراجعة النشرة الجوية وتأكيد عدم وجود جريان جارف للأودية" to true
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (isAr) "قائمة التحقق اليومية للأمان والجودة السياحية" else "Daily Safety & Tourism Compliance Checklist",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(checklist.indices.toList()) { index ->
                val (item, isChecked) = checklist[index]
                ElevatedCard(shape = RoundedCornerShape(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { checked ->
                                checklist[index] = item to checked
                                onShowSnackbar("تم تحديث حالة بند السلامة")
                            },
                            colors = CheckboxDefaults.colors(checkedColor = OmanGreenPrimary)
                        )
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
