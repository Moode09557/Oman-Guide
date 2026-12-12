package com.example.data.remote

import com.example.BuildConfig
import com.example.data.model.*
import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*

data class TourDto(
    val id: String,
    @Json(name = "title_ar") val titleAr: String,
    @Json(name = "title_en") val titleEn: String,
    @Json(name = "subtitle_ar") val subtitleAr: String,
    @Json(name = "subtitle_en") val subtitleEn: String,
    @Json(name = "description_ar") val descriptionAr: String,
    @Json(name = "description_en") val descriptionEn: String,
    val governorate: String,
    val category: String,
    @Json(name = "price_omr") val priceOmr: Double,
    @Json(name = "duration_hours") val durationHours: Int,
    val rating: Double,
    @Json(name = "reviews_count") val reviewsCount: Int,
    @Json(name = "guide_id") val guideId: String,
    @Json(name = "guide_name_ar") val guideNameAr: String,
    @Json(name = "guide_name_en") val guideNameEn: String,
    @Json(name = "guide_phone") val guidePhone: String,
    @Json(name = "meeting_point_ar") val meetingPointAr: String,
    @Json(name = "meeting_point_en") val meetingPointEn: String,
    @Json(name = "included_services_ar") val includedServicesAr: List<String> = emptyList(),
    @Json(name = "highlights_ar") val highlightsAr: List<String> = emptyList(),
    @Json(name = "max_group_size") val maxGroupSize: Int,
    @Json(name = "next_available_slot") val nextAvailableSlot: String,
    val difficulty: String,
    @Json(name = "illustration_type") val illustrationType: String,
    @Json(name = "is_active") val isActive: Boolean = true
) {
    fun toDomain(): Tour = Tour(
        id = id,
        titleAr = titleAr,
        titleEn = titleEn,
        subtitleAr = subtitleAr,
        subtitleEn = subtitleEn,
        descriptionAr = descriptionAr,
        descriptionEn = descriptionEn,
        governorate = runCatching { OmanGovernorate.valueOf(governorate) }.getOrDefault(OmanGovernorate.MUSCAT),
        category = runCatching { TourCategory.valueOf(category) }.getOrDefault(TourCategory.HERITAGE),
        priceOmr = priceOmr,
        durationHours = durationHours,
        rating = rating,
        reviewsCount = reviewsCount,
        guideId = guideId,
        guideNameAr = guideNameAr,
        guideNameEn = guideNameEn,
        guidePhone = guidePhone,
        meetingPointAr = meetingPointAr,
        meetingPointEn = meetingPointEn,
        includedServicesAr = includedServicesAr,
        highlightsAr = highlightsAr,
        maxGroupSize = maxGroupSize,
        nextAvailableSlot = nextAvailableSlot,
        difficulty = runCatching { DifficultyLevel.valueOf(difficulty) }.getOrDefault(DifficultyLevel.EASY),
        illustrationType = illustrationType,
        isActive = isActive
    )
}

data class TourGuideDto(
    val id: String,
    @Json(name = "name_ar") val nameAr: String,
    @Json(name = "name_en") val nameEn: String,
    @Json(name = "title_ar") val titleAr: String,
    @Json(name = "title_en") val titleEn: String,
    @Json(name = "bio_ar") val bioAr: String,
    @Json(name = "bio_en") val bioEn: String,
    val rating: Double,
    @Json(name = "tours_completed") val toursCompleted: Int,
    @Json(name = "experience_years") val experienceYears: Int,
    val phone: String,
    @Json(name = "license_number") val licenseNumber: String,
    val languages: List<String> = emptyList(),
    val governorate: String,
    @Json(name = "is_available") val isAvailable: Boolean = true,
    @Json(name = "is_verified") val isVerified: Boolean = true
) {
    fun toDomain(): TourGuide = TourGuide(
        id = id,
        nameAr = nameAr,
        nameEn = nameEn,
        titleAr = titleAr,
        titleEn = titleEn,
        bioAr = bioAr,
        bioEn = bioEn,
        rating = rating,
        toursCompleted = toursCompleted,
        experienceYears = experienceYears,
        phone = phone,
        licenseNumber = licenseNumber,
        languages = languages,
        governorate = runCatching { OmanGovernorate.valueOf(governorate) }.getOrDefault(OmanGovernorate.MUSCAT),
        isAvailable = isAvailable,
        isVerified = isVerified
    )
}

data class BookingDto(
    val id: String,
    @Json(name = "tour_id") val tourId: String,
    @Json(name = "tour_title_ar") val tourTitleAr: String,
    @Json(name = "tour_title_en") val tourTitleEn: String,
    @Json(name = "guide_name_ar") val guideNameAr: String,
    val date: String,
    @Json(name = "time_slot") val timeSlot: String,
    @Json(name = "guests_count") val guestsCount: Int,
    @Json(name = "total_amount_omr") val totalAmountOmr: Double,
    val status: String,
    @Json(name = "payment_method") val paymentMethod: String,
    @Json(name = "customer_name") val customerName: String,
    @Json(name = "customer_phone") val customerPhone: String,
    @Json(name = "special_notes") val specialNotes: String = "",
    @Json(name = "qr_code_seed") val qrCodeSeed: String = ""
) {
    fun toDomain(): Booking = Booking(
        id = id,
        tourId = tourId,
        tourTitleAr = tourTitleAr,
        tourTitleEn = tourTitleEn,
        guideNameAr = guideNameAr,
        date = date,
        timeSlot = timeSlot,
        guestsCount = guestsCount,
        totalAmountOmr = totalAmountOmr,
        status = runCatching { BookingStatus.valueOf(status) }.getOrDefault(BookingStatus.CONFIRMED),
        paymentMethod = paymentMethod,
        customerName = customerName,
        customerPhone = customerPhone,
        specialNotes = specialNotes,
        qrCodeSeed = qrCodeSeed
    )
}

fun Booking.toDto(): BookingDto = BookingDto(
    id = id,
    tourId = tourId,
    tourTitleAr = tourTitleAr,
    tourTitleEn = tourTitleEn,
    guideNameAr = guideNameAr,
    date = date,
    timeSlot = timeSlot,
    guestsCount = guestsCount,
    totalAmountOmr = totalAmountOmr,
    status = status.name,
    paymentMethod = paymentMethod,
    customerName = customerName,
    customerPhone = customerPhone,
    specialNotes = specialNotes,
    qrCodeSeed = qrCodeSeed
)

interface SupabaseApiService {
    @GET("rest/v1/tours?select=*")
    suspend fun getTours(): List<TourDto>

    @PATCH("rest/v1/tours")
    suspend fun updateTour(
        @Query("id") idFilter: String,
        @Body updates: Map<String, @JvmSuppressWildcards Any>
    ): List<TourDto>

    @GET("rest/v1/tour_guides?select=*")
    suspend fun getGuides(): List<TourGuideDto>

    @PATCH("rest/v1/tour_guides")
    suspend fun updateGuide(
        @Query("id") idFilter: String,
        @Body updates: Map<String, @JvmSuppressWildcards Any>
    ): List<TourGuideDto>

    @GET("rest/v1/tour_bookings?select=*&order=created_at.desc")
    suspend fun getBookings(): List<BookingDto>

    @POST("rest/v1/tour_bookings")
    suspend fun createBooking(@Body booking: BookingDto): List<BookingDto>

    @PATCH("rest/v1/tour_bookings")
    suspend fun updateBookingStatus(
        @Query("id") idFilter: String,
        @Body updates: Map<String, String>
    ): List<BookingDto>
}

object SupabaseClient {
    val isConfigured: Boolean
        get() = BuildConfig.SUPABASE_URL.startsWith("https://") &&
            !BuildConfig.SUPABASE_URL.contains("YOUR_PROJECT_ID") &&
            BuildConfig.SUPABASE_ANON_KEY.isNotBlank() &&
            !BuildConfig.SUPABASE_ANON_KEY.contains("YOUR_SUPABASE_ANON_KEY")

    val api: SupabaseApiService? by lazy {
        if (!isConfigured) return@lazy null

        val baseUrl = if (BuildConfig.SUPABASE_URL.endsWith("/")) {
            BuildConfig.SUPABASE_URL
        } else {
            "${BuildConfig.SUPABASE_URL}/"
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    .addHeader("Authorization", "Bearer ${BuildConfig.SUPABASE_ANON_KEY}")
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Prefer", "return=representation")
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(logging)
            .build()

        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SupabaseApiService::class.java)
    }
}
