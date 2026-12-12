package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import com.example.data.model.AppLanguage
import com.example.data.model.UserRole
import com.example.ui.theme.OmanGreenPrimary
import com.example.ui.theme.OmanGoldSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    currentRole: UserRole,
    currentLanguage: AppLanguage,
    onRoleSelect: (UserRole) -> Unit,
    onLanguageToggle: () -> Unit,
    onOpenSupport: () -> Unit,
    onBackClick: (() -> Unit)? = null
) {
    var showRoleMenu by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Back button or App Logo & Brand
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (onBackClick != null) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("top_bar_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "الرجوع / Back"
                        )
                    }
                }

                // Oman Heritage Brand Badge
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(OmanGreenPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = "Oman Guide Logo",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column {
                    Text(
                        text = if (currentLanguage == AppLanguage.ARABIC) "مُرشد عُمان" else "Oman Guide",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (currentLanguage == AppLanguage.ARABIC) "أرض الأصالة والجمال" else "Sultanate Tourism",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Right: Actions (Role Dropdown, Language, Support)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Role Selector Pill Button
                Box {
                    AssistChip(
                        onClick = { showRoleMenu = true },
                        label = {
                            Text(
                                text = if (currentLanguage == AppLanguage.ARABIC) currentRole.labelAr else currentRole.labelEn,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = when (currentRole) {
                                    UserRole.TOURIST -> Icons.Default.Person
                                    UserRole.GUIDE -> Icons.Default.Hiking
                                    UserRole.SUPERVISOR -> Icons.Default.Security
                                    UserRole.ADMIN -> Icons.Default.AdminPanelSettings
                                },
                                contentDescription = "Role",
                                modifier = Modifier.size(16.dp),
                                tint = OmanGreenPrimary
                            )
                        },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Select Role",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("role_selector_chip"),
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )

                    DropdownMenu(
                        expanded = showRoleMenu,
                        onDismissRequest = { showRoleMenu = false }
                    ) {
                        UserRole.values().forEach { role ->
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = when (role) {
                                                UserRole.TOURIST -> Icons.Default.Person
                                                UserRole.GUIDE -> Icons.Default.Hiking
                                                UserRole.SUPERVISOR -> Icons.Default.Security
                                                UserRole.ADMIN -> Icons.Default.AdminPanelSettings
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                            tint = if (role == currentRole) OmanGreenPrimary else Color.Gray
                                        )
                                        Column {
                                            Text(
                                                text = if (currentLanguage == AppLanguage.ARABIC) role.labelAr else role.labelEn,
                                                fontWeight = if (role == currentRole) FontWeight.Bold else FontWeight.Normal
                                            )
                                            Text(
                                                text = when (role) {
                                                    UserRole.TOURIST -> "تصفح وحجز الرحلات"
                                                    UserRole.GUIDE -> "إدارة الرحلات والتحضير"
                                                    UserRole.SUPERVISOR -> "متابعة العمليات والأمان"
                                                    UserRole.ADMIN -> "مؤشرات المنصة والجولات"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    showRoleMenu = false
                                    onRoleSelect(role)
                                }
                            )
                        }
                    }
                }

                // Support Concierge Icon Button
                IconButton(
                    onClick = onOpenSupport,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("top_bar_support_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.HeadsetMic,
                        contentDescription = "الدعم السياحي / Tourism Support",
                        tint = OmanGoldSecondary
                    )
                }

                // Language Toggle (ع / EN)
                FilledTonalButton(
                    onClick = onLanguageToggle,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("language_toggle_button"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (currentLanguage == AppLanguage.ARABIC) "EN" else "عربي",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
