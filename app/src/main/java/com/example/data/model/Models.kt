package com.example.data.model

enum class UserRole(val labelAr: String, val labelEn: String) {
    TOURIST("السائح", "Tourist"),
    GUIDE("مرشد سياحي", "Tour Guide"),
    SUPERVISOR("مشرف العمليات", "Operations Supervisor"),
    ADMIN("مدير المنصة", "Platform Admin")
}

enum class AppLanguage(val code: String, val label: String) {
    ARABIC("ar", "العربية"),
    ENGLISH("en", "English")
}

enum class TourCategory(val labelAr: String, val labelEn: String) {
    ALL("الكل", "All"),
    HERITAGE("تراث وقلاع", "Heritage & Forts"),
    DESERT("مغامرات الصحراء", "Desert Safari"),
    MOUNTAIN("قمم وجبال", "Mountain Hikes"),
    MARINE("بحار وجزر", "Marine & Islands"),
    NATURE("أودية وطبيعة", "Wadis & Nature"),
    FOOD("المطبخ العماني", "Omani Culinary")
}

enum class OmanGovernorate(val labelAr: String, val labelEn: String) {
    ALL("جميع المحافظات", "All Regions"),
    MUSCAT("محافظة مسقط", "Muscat"),
    DHOFAR("محافظة ظفار (صلالة)", "Dhofar (Salalah)"),
    DAKHILIYA("محافظة الداخلية (نزوى)", "Al Dakhiliyah (Nizwa)"),
    SHARQIYAH("محافظة الشرقية (بدية)", "Al Sharqiyah (Bidiya)"),
    MUSANDAM("محافظة مسندم (خصب)", "Musandam (Khasab)"),
    BATINAH("محافظة الباطنة", "Al Batinah")
}

enum class DifficultyLevel(val labelAr: String, val labelEn: String) {
    EASY("سهل ومناسب للعائلات", "Easy / Family"),
    MODERATE("متوسط النشاط", "Moderate"),
    CHALLENGING("مغامرة تتطلب لياقة", "Challenging / Adventure")
}

enum class BookingStatus(val labelAr: String, val labelEn: String) {
    PENDING("قيد التأكيد", "Pending"),
    CONFIRMED("مؤكد ومسجل", "Confirmed"),
    COMPLETED("مكتمل", "Completed"),
    CANCELLED("ملغي", "Cancelled")
}

data class Tour(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val governorate: OmanGovernorate,
    val category: TourCategory,
    val priceOmr: Double,
    val durationHours: Int,
    val rating: Double,
    val reviewsCount: Int,
    val guideId: String,
    val guideNameAr: String,
    val guideNameEn: String,
    val guidePhone: String,
    val meetingPointAr: String,
    val meetingPointEn: String,
    val includedServicesAr: List<String>,
    val highlightsAr: List<String>,
    val maxGroupSize: Int,
    val nextAvailableSlot: String,
    val difficulty: DifficultyLevel,
    val illustrationType: String, // "DESERT", "FORT", "DHOW", "WADI", "MOUNTAIN"
    val isActive: Boolean = true
)

data class TourGuide(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val titleAr: String,
    val titleEn: String,
    val bioAr: String,
    val bioEn: String,
    val rating: Double,
    val toursCompleted: Int,
    val experienceYears: Int,
    val phone: String,
    val licenseNumber: String,
    val languages: List<String>,
    val governorate: OmanGovernorate,
    val isAvailable: Boolean = true,
    val isVerified: Boolean = true
)

data class Booking(
    val id: String,
    val tourId: String,
    val tourTitleAr: String,
    val tourTitleEn: String,
    val guideNameAr: String,
    val date: String,
    val timeSlot: String,
    val guestsCount: Int,
    val totalAmountOmr: Double,
    val status: BookingStatus,
    val paymentMethod: String,
    val customerName: String,
    val customerPhone: String,
    val specialNotes: String = "",
    val qrCodeSeed: String = ""
)

data class Review(
    val id: String,
    val tourId: String,
    val authorName: String,
    val authorCountry: String,
    val rating: Double,
    val commentAr: String,
    val commentEn: String,
    val date: String
)

data class SupportMessage(
    val id: String,
    val text: String,
    val isUser: Boolean,
    val timeFormatted: String
)

data class PlatformMetric(
    val titleAr: String,
    val titleEn: String,
    val value: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val isPositiveTrend: Boolean = true
)
