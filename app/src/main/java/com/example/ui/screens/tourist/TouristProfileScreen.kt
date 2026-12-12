package com.example.ui.screens.tourist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.UserRole
import com.example.ui.theme.OmanGoldSecondary
import com.example.ui.theme.OmanGreenPrimary

@Composable
fun TouristProfileScreen(
    currentLanguage: AppLanguage,
    currentRole: UserRole,
    onLanguageToggle: () -> Unit,
    onRoleChange: (UserRole) -> Unit,
    onOpenSupport: () -> Unit
) {
    val isAr = currentLanguage == AppLanguage.ARABIC
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
            .testTag("tourist_profile_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // User Profile Header
        ElevatedCard(
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    color = OmanGreenPrimary,
                    shape = CircleShape,
                    modifier = Modifier.size(62.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isAr) "عبدالله بن علي المعمري" else "Abdullah Al-Maamari",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Text(
                        text = "+968 9911 2233",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (isAr) "مسافر موثق • سلطنة عُمان" else "Verified Traveler • Oman",
                        style = MaterialTheme.typography.labelSmall,
                        color = OmanGreenPrimary
                    )
                }
            }
        }

        // Wallet Balance Card
        ElevatedCard(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isAr) "رصيد المحفظة السياحية" else "Tourism Wallet Balance",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "35.00 ${if (isAr) "ر.ع" else "OMR"}",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = OmanGreenPrimary
                        )
                    )
                }

                FilledTonalButton(
                    onClick = { /* Top up wallet */ },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (isAr) "شحن الرصيد" else "Top Up")
                }
            }
        }

        // Role Switcher Section (Allows demoing other user journeys)
        Text(
            text = if (isAr) "تبديل واجهة المستخدم (حسب الصلاحية)" else "Switch Persona / Role",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
        )

        ElevatedCard(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                UserRole.values().forEach { role ->
                    val isSelected = role == currentRole
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onRoleChange(role) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = when (role) {
                                    UserRole.TOURIST -> Icons.Default.Person
                                    UserRole.GUIDE -> Icons.Default.Hiking
                                    UserRole.SUPERVISOR -> Icons.Default.Security
                                    UserRole.ADMIN -> Icons.Default.AdminPanelSettings
                                },
                                contentDescription = null,
                                tint = if (isSelected) OmanGreenPrimary else Color.Gray,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isAr) role.labelAr else role.labelEn,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Active",
                                    tint = OmanGreenPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Settings & Support Rows
        ElevatedCard(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(8.dp)) {
                // Language
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLanguageToggle() }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = OmanGreenPrimary)
                        Text(if (isAr) "لغة التطبيق" else "App Language", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(
                        text = if (isAr) "العربية" else "English",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = OmanGreenPrimary
                    )
                }

                HorizontalDivider()

                // Concierge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenSupport() }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.SupportAgent, contentDescription = null, tint = OmanGoldSecondary)
                        Text(if (isAr) "المساعد السياحي والدعم 24/7" else "Tourism Concierge & Support", style = MaterialTheme.typography.bodyMedium)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
                }
            }
        }

        // Emergency Contacts in Oman
        Text(
            text = if (isAr) "أرقام الطوارئ السياحية في عُمان" else "Emergency Tourism Contacts",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
        )

        ElevatedCard(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EmergencyRow("شرطة عمان السلطانية والإسعاف", "9999", Icons.Default.LocalPolice)
                EmergencyRow("وزارة التراث والسياحة (الخط الساخن)", "80077799", Icons.Default.PhoneCallback)
                EmergencyRow("طوارئ الأودية والدفاع المدني", "9999", Icons.Default.Emergency)
            }
        }

        // Copyright
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "مرشد عمان • الإصدار 1.0.0",
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )
            Text(
                text = "جميع الحقوق محفوظة لسلطنة عُمان 2026",
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun EmergencyRow(title: String, number: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = OmanGreenPrimary, modifier = Modifier.size(20.dp))
            Text(text = title, style = MaterialTheme.typography.bodySmall)
        }
        Text(text = number, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = OmanGreenPrimary))
    }
}
