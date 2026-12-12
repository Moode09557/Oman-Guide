package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.UserRole
import com.example.ui.viewmodel.*

@Composable
fun AppBottomNavigation(
    currentRole: UserRole,
    currentLanguage: AppLanguage,
    touristTab: TouristTab,
    guideTab: GuideTab,
    supervisorTab: SupervisorTab,
    adminTab: AdminTab,
    onTouristTabSelect: (TouristTab) -> Unit,
    onGuideTabSelect: (GuideTab) -> Unit,
    onSupervisorTabSelect: (SupervisorTab) -> Unit,
    onAdminTabSelect: (AdminTab) -> Unit
) {
    NavigationBar(
        tonalElevation = 6.dp
    ) {
        val isAr = currentLanguage == AppLanguage.ARABIC

        when (currentRole) {
            UserRole.TOURIST -> {
                TouristTab.values().forEach { tab ->
                    val selected = tab == touristTab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onTouristTabSelect(tab) },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    TouristTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                                    TouristTab.EXPLORE -> if (selected) Icons.Filled.TravelExplore else Icons.Outlined.TravelExplore
                                    TouristTab.BOOKINGS -> if (selected) Icons.Filled.ConfirmationNumber else Icons.Outlined.ConfirmationNumber
                                    TouristTab.FAVORITES -> if (selected) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder
                                    TouristTab.PROFILE -> if (selected) Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle
                                },
                                contentDescription = if (isAr) tab.labelAr else tab.labelEn
                            )
                        },
                        label = {
                            Text(
                                text = if (isAr) tab.labelAr else tab.labelEn,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("nav_tourist_${tab.name.lowercase()}")
                    )
                }
            }

            UserRole.GUIDE -> {
                GuideTab.values().forEach { tab ->
                    val selected = tab == guideTab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onGuideTabSelect(tab) },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    GuideTab.SCHEDULE -> if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
                                    GuideTab.ROSTER -> if (selected) Icons.Filled.HowToReg else Icons.Outlined.HowToReg
                                    GuideTab.EARNINGS -> if (selected) Icons.Filled.Payments else Icons.Outlined.Payments
                                    GuideTab.PROFILE -> if (selected) Icons.Filled.Badge else Icons.Outlined.Badge
                                },
                                contentDescription = if (isAr) tab.labelAr else tab.labelEn
                            )
                        },
                        label = {
                            Text(
                                text = if (isAr) tab.labelAr else tab.labelEn,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("nav_guide_${tab.name.lowercase()}")
                    )
                }
            }

            UserRole.SUPERVISOR -> {
                SupervisorTab.values().forEach { tab ->
                    val selected = tab == supervisorTab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSupervisorTabSelect(tab) },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    SupervisorTab.OPERATIONS -> if (selected) Icons.Filled.Sensors else Icons.Outlined.Sensors
                                    SupervisorTab.DISPATCH -> if (selected) Icons.Filled.AssignmentInd else Icons.Outlined.AssignmentInd
                                    SupervisorTab.SAFETY -> if (selected) Icons.Filled.HealthAndSafety else Icons.Outlined.HealthAndSafety
                                },
                                contentDescription = if (isAr) tab.labelAr else tab.labelEn
                            )
                        },
                        label = {
                            Text(
                                text = if (isAr) tab.labelAr else tab.labelEn,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("nav_supervisor_${tab.name.lowercase()}")
                    )
                }
            }

            UserRole.ADMIN -> {
                AdminTab.values().forEach { tab ->
                    val selected = tab == adminTab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onAdminTabSelect(tab) },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    AdminTab.DASHBOARD -> if (selected) Icons.Filled.Leaderboard else Icons.Outlined.Leaderboard
                                    AdminTab.TOURS_MGMT -> if (selected) Icons.Filled.Place else Icons.Outlined.Place
                                    AdminTab.GUIDES_MGMT -> if (selected) Icons.Filled.VerifiedUser else Icons.Outlined.VerifiedUser
                                },
                                contentDescription = if (isAr) tab.labelAr else tab.labelEn
                            )
                        },
                        label = {
                            Text(
                                text = if (isAr) tab.labelAr else tab.labelEn,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("nav_admin_${tab.name.lowercase()}")
                    )
                }
            }
        }
    }
}
