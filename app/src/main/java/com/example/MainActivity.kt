package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppLanguage
import com.example.data.model.UserRole
import com.example.ui.components.AppBottomNavigation
import com.example.ui.components.AppTopBar
import com.example.ui.screens.admin.AdminScreens
import com.example.ui.screens.guide.GuideScreens
import com.example.ui.screens.supervisor.SupervisorScreens
import com.example.ui.screens.tourist.*
import com.example.ui.theme.OmanGuideTheme
import com.example.ui.viewmodel.OmanGuideViewModel
import com.example.ui.viewmodel.TouristTab

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OmanGuideApp()
        }
    }
}

@Composable
fun OmanGuideApp(
    viewModel: OmanGuideViewModel = viewModel()
) {
    val tours by viewModel.tours.collectAsStateWithLifecycle()
    val filteredTours by viewModel.filteredTours.collectAsStateWithLifecycle()
    val guides by viewModel.guides.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val supportMessages by viewModel.supportMessages.collectAsStateWithLifecycle()

    val touristTab by viewModel.touristTab.collectAsStateWithLifecycle()
    val guideTab by viewModel.guideTab.collectAsStateWithLifecycle()
    val supervisorTab by viewModel.supervisorTab.collectAsStateWithLifecycle()
    val adminTab by viewModel.adminTab.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedGovernorate by viewModel.selectedGovernorate.collectAsStateWithLifecycle()

    val selectedTour by viewModel.selectedTour.collectAsStateWithLifecycle()
    val isCheckingOut by viewModel.isCheckingOut.collectAsStateWithLifecycle()
    val isPaymentSandboxOpen by viewModel.isPaymentSandboxOpen.collectAsStateWithLifecycle()
    val isPaymentProcessing by viewModel.isPaymentProcessing.collectAsStateWithLifecycle()
    val lastConfirmedBooking by viewModel.lastConfirmedBooking.collectAsStateWithLifecycle()
    val isSupportOpen by viewModel.isSupportOpen.collectAsStateWithLifecycle()

    val bookingDate by viewModel.bookingDate.collectAsStateWithLifecycle()
    val bookingTimeSlot by viewModel.bookingTimeSlot.collectAsStateWithLifecycle()
    val bookingGuestsCount by viewModel.bookingGuestsCount.collectAsStateWithLifecycle()
    val bookingCustomerName by viewModel.bookingCustomerName.collectAsStateWithLifecycle()
    val bookingCustomerPhone by viewModel.bookingCustomerPhone.collectAsStateWithLifecycle()
    val bookingSpecialNotes by viewModel.bookingSpecialNotes.collectAsStateWithLifecycle()
    val selectedPaymentMethod by viewModel.selectedPaymentMethod.collectAsStateWithLifecycle()

    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    val layoutDirection = if (currentLanguage == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        OmanGuideTheme {
            val isSubscreenOpen = selectedTour != null || isCheckingOut || isPaymentSandboxOpen || lastConfirmedBooking != null || isSupportOpen

            BackHandler(enabled = isSubscreenOpen || (currentRole == UserRole.TOURIST && touristTab != TouristTab.HOME)) {
                viewModel.handleBack()
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    if (!isCheckingOut && !isPaymentSandboxOpen && lastConfirmedBooking == null && !isSupportOpen && selectedTour == null) {
                        AppTopBar(
                            currentRole = currentRole,
                            currentLanguage = currentLanguage,
                            onRoleSelect = { viewModel.switchRole(it) },
                            onLanguageToggle = {
                                val next = if (currentLanguage == AppLanguage.ARABIC) AppLanguage.ENGLISH else AppLanguage.ARABIC
                                viewModel.switchLanguage(next)
                            },
                            onOpenSupport = { viewModel.openSupport(true) }
                        )
                    }
                },
                bottomBar = {
                    if (!isSubscreenOpen) {
                        AppBottomNavigation(
                            currentRole = currentRole,
                            currentLanguage = currentLanguage,
                            touristTab = touristTab,
                            guideTab = guideTab,
                            supervisorTab = supervisorTab,
                            adminTab = adminTab,
                            onTouristTabSelect = { viewModel.setTouristTab(it) },
                            onGuideTabSelect = { viewModel.setGuideTab(it) },
                            onSupervisorTabSelect = { viewModel.setSupervisorTab(it) },
                            onAdminTabSelect = { viewModel.setAdminTab(it) }
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when {
                        // Subscreens
                        isSupportOpen -> {
                            CustomerSupportScreen(
                                messages = supportMessages,
                                currentLanguage = currentLanguage,
                                onSendMessage = { viewModel.sendSupportMessage(it) },
                                onBack = { viewModel.openSupport(false) }
                            )
                        }

                        lastConfirmedBooking != null -> {
                            BookingConfirmationScreen(
                                booking = lastConfirmedBooking!!,
                                currentLanguage = currentLanguage,
                                onViewBookings = { viewModel.closeConfirmation() }
                            )
                        }

                        selectedTour != null && isPaymentSandboxOpen -> {
                            PaymentSandboxScreen(
                                tour = selectedTour!!,
                                guestsCount = bookingGuestsCount,
                                selectedPaymentMethod = selectedPaymentMethod,
                                isProcessing = isPaymentProcessing,
                                currentLanguage = currentLanguage,
                                onPaymentMethodChange = { viewModel.setPaymentMethod(it) },
                                onBack = { viewModel.handleBack() },
                                onConfirmPayment = { viewModel.confirmPaymentAndBook() }
                            )
                        }

                        selectedTour != null && isCheckingOut -> {
                            BookingCheckoutScreen(
                                tour = selectedTour!!,
                                selectedDate = bookingDate,
                                selectedTimeSlot = bookingTimeSlot,
                                guestsCount = bookingGuestsCount,
                                customerName = bookingCustomerName,
                                customerPhone = bookingCustomerPhone,
                                notes = bookingSpecialNotes,
                                currentLanguage = currentLanguage,
                                onDateChange = { viewModel.setBookingDate(it) },
                                onTimeSlotChange = { viewModel.setBookingTimeSlot(it) },
                                onGuestsCountChange = { viewModel.setBookingGuestsCount(it) },
                                onCustomerNameChange = { viewModel.setBookingCustomerName(it) },
                                onCustomerPhoneChange = { viewModel.setBookingCustomerPhone(it) },
                                onNotesChange = { viewModel.setBookingNotes(it) },
                                onBack = { viewModel.handleBack() },
                                onProceedToPayment = { viewModel.proceedToPayment() }
                            )
                        }

                        selectedTour != null -> {
                            TourDetailScreen(
                                tour = selectedTour!!,
                                isFavorite = viewModel.isFavorite(selectedTour!!.id),
                                currentLanguage = currentLanguage,
                                onBack = { viewModel.selectTour(null) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onStartBooking = { viewModel.startCheckout(it) }
                            )
                        }

                        // Role Based Main Screen
                        else -> {
                            when (currentRole) {
                                UserRole.TOURIST -> {
                                    when (touristTab) {
                                        TouristTab.HOME -> {
                                            TouristHomeScreen(
                                                tours = tours,
                                                guides = guides,
                                                favoriteIds = favoriteIds,
                                                currentLanguage = currentLanguage,
                                                onTourClick = { viewModel.selectTour(it) },
                                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                                onExploreCategory = { cat ->
                                                    viewModel.setCategory(cat)
                                                    viewModel.setTouristTab(TouristTab.EXPLORE)
                                                },
                                                onExploreGovernorate = { gov ->
                                                    viewModel.setGovernorate(gov)
                                                    viewModel.setTouristTab(TouristTab.EXPLORE)
                                                },
                                                onSearchClick = { viewModel.setTouristTab(TouristTab.EXPLORE) }
                                            )
                                        }

                                        TouristTab.EXPLORE -> {
                                            TouristExploreScreen(
                                                tours = filteredTours,
                                                favoriteIds = favoriteIds,
                                                searchQuery = searchQuery,
                                                selectedCategory = selectedCategory,
                                                selectedGovernorate = selectedGovernorate,
                                                currentLanguage = currentLanguage,
                                                onSearchChange = { viewModel.setSearchQuery(it) },
                                                onCategoryChange = { viewModel.setCategory(it) },
                                                onGovernorateChange = { viewModel.setGovernorate(it) },
                                                onTourClick = { viewModel.selectTour(it) },
                                                onToggleFavorite = { viewModel.toggleFavorite(it) }
                                            )
                                        }

                                        TouristTab.BOOKINGS -> {
                                            TouristBookingsScreen(
                                                bookings = bookings,
                                                currentLanguage = currentLanguage,
                                                onCancelBooking = { viewModel.cancelBooking(it) },
                                                onExploreTours = { viewModel.setTouristTab(TouristTab.EXPLORE) }
                                            )
                                        }

                                        TouristTab.FAVORITES -> {
                                            TouristFavoritesScreen(
                                                tours = tours,
                                                favoriteIds = favoriteIds,
                                                currentLanguage = currentLanguage,
                                                onTourClick = { viewModel.selectTour(it) },
                                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                                onExploreTours = { viewModel.setTouristTab(TouristTab.EXPLORE) }
                                            )
                                        }

                                        TouristTab.PROFILE -> {
                                            TouristProfileScreen(
                                                currentLanguage = currentLanguage,
                                                currentRole = currentRole,
                                                onLanguageToggle = {
                                                    val next = if (currentLanguage == AppLanguage.ARABIC) AppLanguage.ENGLISH else AppLanguage.ARABIC
                                                    viewModel.switchLanguage(next)
                                                },
                                                onRoleChange = { viewModel.switchRole(it) },
                                                onOpenSupport = { viewModel.openSupport(true) }
                                            )
                                        }
                                    }
                                }

                                UserRole.GUIDE -> {
                                    GuideScreens(
                                        guideTab = guideTab,
                                        bookings = bookings,
                                        guides = guides,
                                        currentLanguage = currentLanguage,
                                        onToggleAvailability = { viewModel.toggleGuideAvailability(it) },
                                        onUpdateBookingStatus = { id, status -> viewModel.updateBookingStatus(id, status) },
                                        onShowSnackbar = { viewModel.showSnackbar(it) }
                                    )
                                }

                                UserRole.SUPERVISOR -> {
                                    SupervisorScreens(
                                        supervisorTab = supervisorTab,
                                        tours = tours,
                                        guides = guides,
                                        bookings = bookings,
                                        currentLanguage = currentLanguage,
                                        onShowSnackbar = { viewModel.showSnackbar(it) }
                                    )
                                }

                                UserRole.ADMIN -> {
                                    AdminScreens(
                                        adminTab = adminTab,
                                        tours = tours,
                                        guides = guides,
                                        bookings = bookings,
                                        currentLanguage = currentLanguage,
                                        onToggleTourActive = { viewModel.toggleTourActive(it) },
                                        onUpdateTourPrice = { id, price -> viewModel.updateTourPrice(id, price) },
                                        onShowSnackbar = { viewModel.showSnackbar(it) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
