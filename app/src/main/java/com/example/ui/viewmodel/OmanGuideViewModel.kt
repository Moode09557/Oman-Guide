package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.OmanGuideRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class TouristTab(val labelAr: String, val labelEn: String) {
    HOME("الرئيسية", "Home"),
    EXPLORE("استكشاف", "Explore"),
    BOOKINGS("حجوزاتي", "My Trips"),
    FAVORITES("المفضلة", "Saved"),
    PROFILE("حسابي", "Profile")
}

enum class GuideTab(val labelAr: String, val labelEn: String) {
    SCHEDULE("جدول الجولات", "Schedule"),
    ROSTER("تحضير السياح", "Guest Check-in"),
    EARNINGS("العوائد المالية", "Earnings"),
    PROFILE("ملف المرشد", "Guide Profile")
}

enum class SupervisorTab(val labelAr: String, val labelEn: String) {
    OPERATIONS("العمليات الميدانية", "Live Ops"),
    DISPATCH("توزيع وتعيين", "Dispatch"),
    SAFETY("الأمان والجودة", "Safety & Standards")
}

enum class AdminTab(val labelAr: String, val labelEn: String) {
    DASHBOARD("المؤشرات والنمو", "Analytics"),
    TOURS_MGMT("إدارة الجولات", "Tours Catalog"),
    GUIDES_MGMT("المرخصين والاعتماد", "Guide Licensing")
}

class OmanGuideViewModel(
    private val repository: OmanGuideRepository = OmanGuideRepository()
) : ViewModel() {

    val tours: StateFlow<List<Tour>> = repository.tours
    val guides: StateFlow<List<TourGuide>> = repository.guides
    val bookings: StateFlow<List<Booking>> = repository.bookings
    val favoriteIds: StateFlow<Set<String>> = repository.favoriteIds
    val currentRole: StateFlow<UserRole> = repository.currentRole
    val currentLanguage: StateFlow<AppLanguage> = repository.currentLanguage
    val supportMessages: StateFlow<List<SupportMessage>> = repository.supportMessages

    init {
        viewModelScope.launch {
            repository.syncFromSupabase()
        }
    }

    // UI state for Tourist
    private val _touristTab = MutableStateFlow(TouristTab.HOME)
    val touristTab: StateFlow<TouristTab> = _touristTab.asStateFlow()

    private val _guideTab = MutableStateFlow(GuideTab.SCHEDULE)
    val guideTab: StateFlow<GuideTab> = _guideTab.asStateFlow()

    private val _supervisorTab = MutableStateFlow(SupervisorTab.OPERATIONS)
    val supervisorTab: StateFlow<SupervisorTab> = _supervisorTab.asStateFlow()

    private val _adminTab = MutableStateFlow(AdminTab.DASHBOARD)
    val adminTab: StateFlow<AdminTab> = _adminTab.asStateFlow()

    // Search and filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(TourCategory.ALL)
    val selectedCategory: StateFlow<TourCategory> = _selectedCategory.asStateFlow()

    private val _selectedGovernorate = MutableStateFlow(OmanGovernorate.ALL)
    val selectedGovernorate: StateFlow<OmanGovernorate> = _selectedGovernorate.asStateFlow()

    // Detail & Checkout navigation
    private val _selectedTour = MutableStateFlow<Tour?>(null)
    val selectedTour: StateFlow<Tour?> = _selectedTour.asStateFlow()

    private val _isCheckingOut = MutableStateFlow(false)
    val isCheckingOut: StateFlow<Boolean> = _isCheckingOut.asStateFlow()

    private val _isPaymentSandboxOpen = MutableStateFlow(false)
    val isPaymentSandboxOpen: StateFlow<Boolean> = _isPaymentSandboxOpen.asStateFlow()

    private val _isPaymentProcessing = MutableStateFlow(false)
    val isPaymentProcessing: StateFlow<Boolean> = _isPaymentProcessing.asStateFlow()

    private val _lastConfirmedBooking = MutableStateFlow<Booking?>(null)
    val lastConfirmedBooking: StateFlow<Booking?> = _lastConfirmedBooking.asStateFlow()

    private val _isSupportOpen = MutableStateFlow(false)
    val isSupportOpen: StateFlow<Boolean> = _isSupportOpen.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    // Booking input fields
    private val _bookingDate = MutableStateFlow("24 أكتوبر 2026")
    val bookingDate: StateFlow<String> = _bookingDate.asStateFlow()

    private val _bookingTimeSlot = MutableStateFlow("08:30 ص")
    val bookingTimeSlot: StateFlow<String> = _bookingTimeSlot.asStateFlow()

    private val _bookingGuestsCount = MutableStateFlow(2)
    val bookingGuestsCount: StateFlow<Int> = _bookingGuestsCount.asStateFlow()

    private val _bookingCustomerName = MutableStateFlow("عبدالله المعمري")
    val bookingCustomerName: StateFlow<String> = _bookingCustomerName.asStateFlow()

    private val _bookingCustomerPhone = MutableStateFlow("+968 9911 2233")
    val bookingCustomerPhone: StateFlow<String> = _bookingCustomerPhone.asStateFlow()

    private val _bookingSpecialNotes = MutableStateFlow("")
    val bookingSpecialNotes: StateFlow<String> = _bookingSpecialNotes.asStateFlow()

    private val _selectedPaymentMethod = MutableStateFlow("ثواني (Thawani Pay)")
    val selectedPaymentMethod: StateFlow<String> = _selectedPaymentMethod.asStateFlow()

    // Filtered Tours Flow
    val filteredTours: StateFlow<List<Tour>> = combine(
        tours,
        searchQuery,
        selectedCategory,
        selectedGovernorate
    ) { allTours, query, category, governorate ->
        allTours.filter { tour ->
            val matchesQuery = query.isBlank() ||
                    tour.titleAr.contains(query, ignoreCase = true) ||
                    tour.titleEn.contains(query, ignoreCase = true) ||
                    tour.descriptionAr.contains(query, ignoreCase = true) ||
                    tour.meetingPointAr.contains(query, ignoreCase = true) ||
                    tour.guideNameAr.contains(query, ignoreCase = true)

            val matchesCategory = (category == TourCategory.ALL) || (tour.category == category)
            val matchesGovernorate = (governorate == OmanGovernorate.ALL) || (tour.governorate == governorate)

            matchesQuery && matchesCategory && matchesGovernorate && tour.isActive
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Actions
    fun setTouristTab(tab: TouristTab) {
        _touristTab.value = tab
        _selectedTour.value = null
        _isCheckingOut.value = false
        _isPaymentSandboxOpen.value = false
        _lastConfirmedBooking.value = null
    }

    fun setGuideTab(tab: GuideTab) { _guideTab.value = tab }
    fun setSupervisorTab(tab: SupervisorTab) { _supervisorTab.value = tab }
    fun setAdminTab(tab: AdminTab) { _adminTab.value = tab }

    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setCategory(category: TourCategory) { _selectedCategory.value = category }
    fun setGovernorate(gov: OmanGovernorate) { _selectedGovernorate.value = gov }

    fun selectTour(tour: Tour?) {
        _selectedTour.value = tour
        _isCheckingOut.value = false
        _isPaymentSandboxOpen.value = false
    }

    fun toggleFavorite(tourId: String) {
        val willBeFav = !repository.isFavorite(tourId)
        repository.toggleFavorite(tourId)
        val msg = if (willBeFav) "تمت إضافة الجولة إلى المفضلة" else "تمت إزالة الجولة من المفضلة"
        showSnackbar(msg)
    }

    fun isFavorite(tourId: String): Boolean = repository.isFavorite(tourId)

    fun switchRole(role: UserRole) {
        repository.setRole(role)
        showSnackbar("تم التبديل إلى واجهة: ${role.labelAr}")
    }

    fun switchLanguage(lang: AppLanguage) {
        repository.setLanguage(lang)
    }

    fun startCheckout(tour: Tour) {
        _selectedTour.value = tour
        _bookingGuestsCount.value = 2
        _bookingDate.value = "24 أكتوبر 2026"
        _bookingTimeSlot.value = tour.nextAvailableSlot
        _isCheckingOut.value = true
        _isPaymentSandboxOpen.value = false
    }

    fun setBookingDate(date: String) { _bookingDate.value = date }
    fun setBookingTimeSlot(slot: String) { _bookingTimeSlot.value = slot }
    fun setBookingGuestsCount(count: Int) { _bookingGuestsCount.value = count.coerceIn(1, 15) }
    fun setBookingCustomerName(name: String) { _bookingCustomerName.value = name }
    fun setBookingCustomerPhone(phone: String) { _bookingCustomerPhone.value = phone }
    fun setBookingNotes(notes: String) { _bookingSpecialNotes.value = notes }
    fun setPaymentMethod(method: String) { _selectedPaymentMethod.value = method }

    fun proceedToPayment() {
        _isPaymentSandboxOpen.value = true
    }

    fun confirmPaymentAndBook() {
        val tour = _selectedTour.value ?: return
        viewModelScope.launch {
            _isPaymentProcessing.value = true
            delay(1200) // Realistic simulated payment network latency
            _isPaymentProcessing.value = false

            val newBooking = repository.createBooking(
                tour = tour,
                date = _bookingDate.value,
                timeSlot = _bookingTimeSlot.value,
                guestsCount = _bookingGuestsCount.value,
                customerName = _bookingCustomerName.value,
                customerPhone = _bookingCustomerPhone.value,
                paymentMethod = _selectedPaymentMethod.value,
                notes = _bookingSpecialNotes.value
            )
            _lastConfirmedBooking.value = newBooking
            _isPaymentSandboxOpen.value = false
            _isCheckingOut.value = false
            showSnackbar("تم تأكيد الحجز بنجاح! رقم الحجز: ${newBooking.id}")
        }
    }

    fun closeConfirmation() {
        _lastConfirmedBooking.value = null
        _selectedTour.value = null
        _touristTab.value = TouristTab.BOOKINGS
    }

    fun cancelBooking(bookingId: String) {
        repository.cancelBooking(bookingId)
        showSnackbar("تم إلغاء الحجز بنجاح")
    }

    fun updateBookingStatus(bookingId: String, status: BookingStatus) {
        repository.updateBookingStatus(bookingId, status)
        showSnackbar("تم تحديث حالة الحجز إلى: ${status.labelAr}")
    }

    fun toggleTourActive(tourId: String) {
        repository.toggleTourActive(tourId)
    }

    fun updateTourPrice(tourId: String, price: Double) {
        repository.updateTourPrice(tourId, price)
        showSnackbar("تم تحديث سعر الجولة إلى $price ر.ع")
    }

    fun toggleGuideAvailability(guideId: String) {
        repository.toggleGuideAvailability(guideId)
        showSnackbar("تم تحديث حالة تواجد المرشد")
    }

    fun openSupport(open: Boolean) {
        _isSupportOpen.value = open
    }

    fun sendSupportMessage(text: String) {
        if (text.isNotBlank()) {
            repository.sendSupportMessage(text)
        }
    }

    fun showSnackbar(message: String) {
        _snackbarMessage.value = message
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun handleBack(): Boolean {
        if (_isSupportOpen.value) {
            _isSupportOpen.value = false
            return true
        }
        if (_lastConfirmedBooking.value != null) {
            _lastConfirmedBooking.value = null
            _touristTab.value = TouristTab.BOOKINGS
            return true
        }
        if (_isPaymentSandboxOpen.value) {
            _isPaymentSandboxOpen.value = false
            return true
        }
        if (_isCheckingOut.value) {
            _isCheckingOut.value = false
            return true
        }
        if (_selectedTour.value != null) {
            _selectedTour.value = null
            return true
        }
        if (_touristTab.value != TouristTab.HOME) {
            _touristTab.value = TouristTab.HOME
            return true
        }
        return false
    }
}
