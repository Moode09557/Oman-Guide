package com.example.data.repository

import com.example.data.model.*
import com.example.data.remote.SupabaseClient
import com.example.data.remote.toDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.*

class OmanGuideRepository {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    suspend fun syncFromSupabase() {
        val api = SupabaseClient.api ?: return
        runCatching {
            val remoteTours = api.getTours()
            if (remoteTours.isNotEmpty()) {
                _tours.value = remoteTours.map { it.toDomain() }
            }
        }
        runCatching {
            val remoteGuides = api.getGuides()
            if (remoteGuides.isNotEmpty()) {
                _guides.value = remoteGuides.map { it.toDomain() }
            }
        }
        runCatching {
            val remoteBookings = api.getBookings()
            if (remoteBookings.isNotEmpty()) {
                _bookings.value = remoteBookings.map { it.toDomain() }
            }
        }
    }

    private val _tours = MutableStateFlow<List<Tour>>(createInitialTours())
    val tours: StateFlow<List<Tour>> = _tours.asStateFlow()

    private val _guides = MutableStateFlow<List<TourGuide>>(createInitialGuides())
    val guides: StateFlow<List<TourGuide>> = _guides.asStateFlow()

    private val _bookings = MutableStateFlow<List<Booking>>(createInitialBookings())
    val bookings: StateFlow<List<Booking>> = _bookings.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<String>>(setOf("tour_1", "tour_3", "tour_5"))
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    private val _currentRole = MutableStateFlow<UserRole>(UserRole.TOURIST)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    private val _currentLanguage = MutableStateFlow<AppLanguage>(AppLanguage.ARABIC)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val _supportMessages = MutableStateFlow<List<SupportMessage>>(createInitialSupportMessages())
    val supportMessages: StateFlow<List<SupportMessage>> = _supportMessages.asStateFlow()

    fun setRole(role: UserRole) {
        _currentRole.value = role
    }

    fun setLanguage(language: AppLanguage) {
        _currentLanguage.value = language
    }

    fun toggleFavorite(tourId: String) {
        val current = _favoriteIds.value.toMutableSet()
        if (current.contains(tourId)) {
            current.remove(tourId)
        } else {
            current.add(tourId)
        }
        _favoriteIds.value = current
    }

    fun isFavorite(tourId: String): Boolean {
        return _favoriteIds.value.contains(tourId)
    }

    fun createBooking(
        tour: Tour,
        date: String,
        timeSlot: String,
        guestsCount: Int,
        customerName: String,
        customerPhone: String,
        paymentMethod: String,
        notes: String = ""
    ): Booking {
        val total = tour.priceOmr * guestsCount
        val id = "OM-" + UUID.randomUUID().toString().take(6).uppercase()
        val newBooking = Booking(
            id = id,
            tourId = tour.id,
            tourTitleAr = tour.titleAr,
            tourTitleEn = tour.titleEn,
            guideNameAr = tour.guideNameAr,
            date = date,
            timeSlot = timeSlot,
            guestsCount = guestsCount,
            totalAmountOmr = total,
            status = BookingStatus.CONFIRMED,
            paymentMethod = paymentMethod,
            customerName = customerName,
            customerPhone = customerPhone,
            specialNotes = notes,
            qrCodeSeed = "$id-${tour.id}-$guestsCount"
        )
        _bookings.value = listOf(newBooking) + _bookings.value
        ioScope.launch {
            runCatching { SupabaseClient.api?.createBooking(newBooking.toDto()) }
        }
        return newBooking
    }

    fun cancelBooking(bookingId: String) {
        _bookings.value = _bookings.value.map {
            if (it.id == bookingId) it.copy(status = BookingStatus.CANCELLED) else it
        }
        ioScope.launch {
            runCatching {
                SupabaseClient.api?.updateBookingStatus("eq.$bookingId", mapOf("status" to BookingStatus.CANCELLED.name))
            }
        }
    }

    fun updateBookingStatus(bookingId: String, newStatus: BookingStatus) {
        _bookings.value = _bookings.value.map {
            if (it.id == bookingId) it.copy(status = newStatus) else it
        }
        ioScope.launch {
            runCatching {
                SupabaseClient.api?.updateBookingStatus("eq.$bookingId", mapOf("status" to newStatus.name))
            }
        }
    }

    fun toggleTourActive(tourId: String) {
        var updatedActive: Boolean? = null
        _tours.value = _tours.value.map {
            if (it.id == tourId) {
                val next = !it.isActive
                updatedActive = next
                it.copy(isActive = next)
            } else it
        }
        updatedActive?.let { active ->
            ioScope.launch {
                runCatching {
                    SupabaseClient.api?.updateTour("eq.$tourId", mapOf("is_active" to active))
                }
            }
        }
    }

    fun updateTourPrice(tourId: String, newPrice: Double) {
        _tours.value = _tours.value.map {
            if (it.id == tourId) it.copy(priceOmr = newPrice) else it
        }
        ioScope.launch {
            runCatching {
                SupabaseClient.api?.updateTour("eq.$tourId", mapOf("price_omr" to newPrice))
            }
        }
    }

    fun toggleGuideAvailability(guideId: String) {
        var updatedAvail: Boolean? = null
        _guides.value = _guides.value.map {
            if (it.id == guideId) {
                val next = !it.isAvailable
                updatedAvail = next
                it.copy(isAvailable = next)
            } else it
        }
        updatedAvail?.let { available ->
            ioScope.launch {
                runCatching {
                    SupabaseClient.api?.updateGuide("eq.$guideId", mapOf("is_available" to available))
                }
            }
        }
    }

    fun sendSupportMessage(text: String) {
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val userMsg = SupportMessage(UUID.randomUUID().toString(), text, true, time)
        val current = _supportMessages.value.toMutableList()
        current.add(userMsg)

        // Generate helpful contextual tourism reply
        val replyText = when {
            text.contains("صلالة") || text.contains("خريف") ->
                "مرحباً بك! موسم خريف صلالة يبدأ عادةً من أواخر يونيو إلى منتصف سبتمبر، حيث تكسو الخضرة جبال ظفار وتتدفق شلالات دربات وتكون درجات الحرارة معتدلة ورائعة."
            text.contains("تأشيرة") || text.contains("visa", ignoreCase = true) ->
                "تمنح سلطنة عمان رعايا أكثر من 100 دولة إعفاءً من التأشيرة لمدة تصل إلى 14 يوماً وفق شروط معينة، ويمكنك التقديم عبر شرطة عمان السلطانية (evisa.rop.gov.om)."
            text.contains("حجز") || text.contains("إلغاء") ->
                "يمكنك إلغاء الحجز مجاناً قبل 24 ساعة من موعد الجولة واسترداد المبلغ بالكامل إلى وسيلة الدفع."
            text.contains("مرشد") || text.contains("guide", ignoreCase = true) ->
                "جميع المرشدين في منصة 'مرشد عمان' مواطنون عمانيون مرخصون ومعتمدون من وزارة التراث والسياحة ويحملون شارات الكفاءة الميدانية."
            else ->
                "أهلاً بك في منصة مرشد عمان! تم استلام استفسارك وسيقوم فريق الدعم السياحي أو مرشدك بالرد عليك فوراً. هل ترغب بمساعدة إضافية؟"
        }

        val autoReply = SupportMessage(UUID.randomUUID().toString(), replyText, false, time)
        current.add(autoReply)
        _supportMessages.value = current
    }

    private fun createInitialTours(): List<Tour> {
        return listOf(
            Tour(
                id = "tour_1",
                titleAr = "سفاري رمال الشرقية والتخييم البدوي",
                titleEn = "Wahiba Sands Desert Safari & Bedouin Camp",
                subtitleAr = "كثبان رملية ذهبية وغروب ساحر مع القهوة العمانية",
                subtitleEn = "Golden sand dunes, camel ride & sunset majlis",
                descriptionAr = "انطلق في مغامرة أصيلة عبر صحراء بدية ورمال الشرقية بمركبات الدفع الرباعي. استمتع بتحدي صعود الكثبان، وركوب الإبل، ومسامرة النجوم حول النار في مخيم بدوي أصيل مع تذوق القهوة العمانية المتبلة بالهيل والزعفران والحلوى العمانية الفاخرة.",
                descriptionEn = "Venture into the majestic Wahiba Sands dunes with expert 4x4 drivers. Enjoy dune bashing, camel trekking, stargazing around the campfire, and traditional Omani hospitality with cardamom coffee and fresh halwa.",
                governorate = OmanGovernorate.SHARQIYAH,
                category = TourCategory.DESERT,
                priceOmr = 45.0,
                durationHours = 8,
                rating = 4.9,
                reviewsCount = 184,
                guideId = "guide_1",
                guideNameAr = "سالم بن ناصر الوهيبي",
                guideNameEn = "Salim Al-Wahaibi",
                guidePhone = "+968 9123 4567",
                meetingPointAr = "ولاية بدية - مكتب الاستقبال السياحي",
                meetingPointEn = "Bidiya Oasis Welcome Center",
                includedServicesAr = listOf("نقل دفع رباعي 4x4", "مرشد عماني محلي خبير", "وجبة عشاء بدوي تقليدي", "ركوب جمال وتزلج رمال", "مياه ومشروبات ضيافة"),
                highlightsAr = listOf("مشاهدة غروب الشمس فوق الكثبان العالية", "جلسة سمر مع كبار البادية", "رصد النجوم في سماء خالية من التلوث الضوئي"),
                maxGroupSize = 6,
                nextAvailableSlot = "غداً 02:00 م",
                difficulty = DifficultyLevel.MODERATE,
                illustrationType = "DESERT"
            ),
            Tour(
                id = "tour_2",
                titleAr = "سحر خريف صلالة وشلالات وادي دربات",
                titleEn = "Salalah Khareef & Wadi Darbat Waterfalls",
                subtitleAr = "أجواء استوائية خضراء، عيون ماء وبساتين النارجيل",
                subtitleEn = "Mist, waterfalls, lush mountains and frankincense",
                descriptionAr = "استكشف جنة عمان الخضراء في موسم الخريف بظفار. نزور وادي دربات وبحيرته وشلالاته البديعة، جبل سمحان وإطلالته الشاهقة فوق السحاب، شاطئ المغسيل والنافورات الطبيعية، وزيارة سوق الحافة التاريخي للبان الظفاري الحوجري الفاخر.",
                descriptionEn = "Immerse in Dhofar's monsoon misty paradise. Visit scenic Wadi Darbat, cascades, Jebel Samhan mountain peak above the clouds, Mughsail blowholes, and the aromatic Haffah Frankincense Souq.",
                governorate = OmanGovernorate.DHOFAR,
                category = TourCategory.NATURE,
                priceOmr = 38.0,
                durationHours = 7,
                rating = 5.0,
                reviewsCount = 295,
                guideId = "guide_2",
                guideNameAr = "أحمد بن سعيد المعشني",
                guideNameEn = "Ahmed Al-Mashani",
                guidePhone = "+968 9234 5678",
                meetingPointAr = "صلالة - برج النهضة أو فندق الإقامة",
                meetingPointEn = "Salalah Renaissance Clock Tower or Hotel Pickup",
                includedServicesAr = listOf("سيارة دفع رباعي مكيفة", "مرشد سياحي ظفاري مرخص", "تذاكر القوارب في دربات", "وجبة مضبي ظفاري أصيل", "عينات من اللبان الحوجري"),
                highlightsAr = listOf("التقاط أروع الصور وسط الضباب ورذاذ الخريف", "ركوب القوارب في بحيرة دربات", "تذوق جوز الهند الطازج (النارجيل) من البساتين"),
                maxGroupSize = 8,
                nextAvailableSlot = "يومياً 08:30 ص",
                difficulty = DifficultyLevel.EASY,
                illustrationType = "WADI"
            ),
            Tour(
                id = "tour_3",
                titleAr = "جولة مسقط التاريخية وسوق مطرح العريق",
                titleEn = "Historic Muscat & Mutrah Souq Heritage Walk",
                subtitleAr = "جامع السلطان قابوس، قصر العلم، وقلعتي الجلالي والميراني",
                subtitleEn = "Grand Mosque, Royal Opera, Al Alam Palace & old port",
                descriptionAr = "رحلة إلى قلب العاصمة العمانية تجمع بين العمارة الإسلامية الفذة والتراث البحري المجيد. نبدأ بجامع السلطان قابوس الأكبر بثرياه وسجادته الشهيرة، ثم دار الأوبرا السلطانية، والممشى البحري بمطرح، والتجول في أزقة سوق مطرح لاقتناء الفضيات واللبان، وختاماً بقصر العلم التاريخي.",
                descriptionEn = "Explore the vibrant Omani capital. Marvel at the Sultan Qaboos Grand Mosque, Royal Opera House, stroll Mutrah Corniche, bargain in the ancient incense-scented souq, and visit Al Alam Palace flanked by historic Portuguese forts.",
                governorate = OmanGovernorate.MUSCAT,
                category = TourCategory.HERITAGE,
                priceOmr = 25.0,
                durationHours = 5,
                rating = 4.8,
                reviewsCount = 210,
                guideId = "guide_3",
                guideNameAr = "فاطمة بنت حمود البلوشية",
                guideNameEn = "Fatima Al-Balushi",
                guidePhone = "+968 9345 6789",
                meetingPointAr = "المدخل الرئيسي لجامع السلطان قابوس الأكبر - بوشر",
                meetingPointEn = "Sultan Qaboos Grand Mosque Main Entrance",
                includedServicesAr = listOf("حافلة سياحية مريحة ومكيفة", "شرح تاريخي متعمق", "زيارة متحف بيت الزبير", "قهوة عمانية وحلوى في مقهى تراثي"),
                highlightsAr = listOf("التعرف على فنون العمارة العمانية التقليدية", "اكتشاف الحرف اليدوية وصناعة الخناجر العمانية", "مشاهدة السفن الخشبية التراثية في ميناء مطرح"),
                maxGroupSize = 12,
                nextAvailableSlot = "اليوم 04:00 م",
                difficulty = DifficultyLevel.EASY,
                illustrationType = "FORT"
            ),
            Tour(
                id = "tour_4",
                titleAr = "مضائق مسندم وجولة السفينة الخشبية (الداو)",
                titleEn = "Musandam Fjords & Dhow Cruise with Dolphins",
                subtitleAr = "نرويج الشرق الأوسط، جبال ملتقية بالبحر وسباحة مع الدلافين",
                subtitleEn = "Fjords of Arabia, traditional dhow, snorkeling & dolphins",
                descriptionAr = "أبحر في مياه مضيق هرمز الهادئة على متن سفينة داو عمانية تقليدية مفروشة بالسجاد والوسائد المريحة. شاهد أسراب الدلافين وهي تقفز بمحاذاة القارب، وتوقف للسباحة والغوص السطحي في جزيرة التلغراف التاريخية المحاطة بالشعاب المرجانية والأسماك الملونة.",
                descriptionEn = "Sail through the dramatic limestone fjords of Khasab on a hand-crafted Omani dhow. Play alongside wild dolphins, discover Telegraph Island, and snorkel in crystal waters teeming with tropical marine life.",
                governorate = OmanGovernorate.MUSANDAM,
                category = TourCategory.MARINE,
                priceOmr = 35.0,
                durationHours = 6,
                rating = 4.9,
                reviewsCount = 142,
                guideId = "guide_4",
                guideNameAr = "محمد بن راشد الشحي",
                guideNameEn = "Mohammed Al-Shehhi",
                guidePhone = "+968 9456 7890",
                meetingPointAr = "ميناء خصب البحري - رصيف السفن السياحية",
                meetingPointEn = "Khasab Port Tourism Berth",
                includedServicesAr = listOf("رحلة بحرية بسفينة الداو التراثية", "وجبة غداء بوفيه بحري طازج", "معدات السباحة والغوص السطحي", "فواكه طازجة وشاي وقهوة طوال الرحلة"),
                highlightsAr = listOf("مشاهدة عائلات دلافين المحيط الهندي الحدباء", "السباحة في الخلجان البحرية الهادئة", "استكشاف أسرار جزيرة التلغراف الأولى بين لندن وبومباي"),
                maxGroupSize = 20,
                nextAvailableSlot = "السبت 09:30 ص",
                difficulty = DifficultyLevel.EASY,
                illustrationType = "DHOW"
            ),
            Tour(
                id = "tour_5",
                titleAr = "مسار قمة جبل شمس وجراند كانيون عُمان",
                titleEn = "Jebel Shams Balcony Walk & Oman Grand Canyon",
                subtitleAr = "أعلى قمة في عمان (3009 م) ووادي النخر السحيق",
                subtitleEn = "Highest peak in Oman with breathtaking canyon views",
                descriptionAr = "تحدي الهايكنج الأكثر شهرة في شبه الجزيرة العربية! نمشي على المسار المعلق (Balcony Walk) المنحوت في الصخر المطل على وادي النخر بعمق 1000 متر وصولاً إلى قرية الساب المهجورة وشلال بركة الموت. هواء جبلي نقي ومشاهد بانورامية لا تُنسى.",
                descriptionEn = "Trek the iconic Balcony Walk along the edge of Wadi Nakhr, Arabia's Grand Canyon. Reaching 3000m altitude, hike through ancient limestone ledges to the abandoned cliffside village of As Sab and hidden pool.",
                governorate = OmanGovernorate.DAKHILIYA,
                category = TourCategory.MOUNTAIN,
                priceOmr = 50.0,
                durationHours = 9,
                rating = 4.9,
                reviewsCount = 168,
                guideId = "guide_5",
                guideNameAr = "خالد بن خلفان العبري",
                guideNameEn = "Khalid Al-Abri",
                guidePhone = "+968 9567 8901",
                meetingPointAr = "ولاية الحمراء أو منتجع جبل شمس",
                meetingPointEn = "Al Hamra Old Quarter or Jebel Shams Resort",
                includedServicesAr = listOf("مرشد جبلي معتمد ومسعف أولي", "عصي مشي وحقيبة إسعافات", "وجبة غداء خفيفة ومكسرات طاقة", "نقل بسيارة دفع رباعي من الحمراء إلى القمة"),
                highlightsAr = listOf("إطلالة مهيبة على فالق وادي النخر الممتد لعدة كيلومترات", "زيارة بيوت الساب الحجرية العتيقة الملتصقة بالجرف", "أجواء باردة منعشة حتى في فصل الصيف"),
                maxGroupSize = 8,
                nextAvailableSlot = "الجمعة 06:00 ص",
                difficulty = DifficultyLevel.CHALLENGING,
                illustrationType = "MOUNTAIN"
            ),
            Tour(
                id = "tour_6",
                titleAr = "تراث نزوى، قلعة الشهباء وسوق الحرفيين",
                titleEn = "Historic Nizwa Fort, Falcon Market & Silver Souq",
                subtitleAr = "عاصمة عمان التاريخية ومركز الفنون والخناجر الفضية",
                subtitleEn = "Ancient capital of Oman, circular cannon tower & crafts",
                descriptionAr = "رحلة عبر التاريخ العماني في مدينة نزوى العريقة. اصعد إلى برج قلعة نزوى الدائري الأضخم، وتعرف على أفلاج الري المدرجة في اليونسكو (فلج دارس)، وتجول في سوق نزوى لشراء الفخار وصناعات السعفيات وأجود أنواع التمور العمانية والخناجر المصنوعة يدوياً.",
                descriptionEn = "Journey into Oman's historical and cultural capital. Climb the imposing circular tower of Nizwa Fort, learn about UNESCO-listed Aflaj water channels, and wander through bustling date, spice, and silver dagger markets.",
                governorate = OmanGovernorate.DAKHILIYA,
                category = TourCategory.HERITAGE,
                priceOmr = 30.0,
                durationHours = 6,
                rating = 4.7,
                reviewsCount = 135,
                guideId = "guide_5",
                guideNameAr = "خالد بن خلفان العبري",
                guideNameEn = "Khalid Al-Abri",
                guidePhone = "+968 9567 8901",
                meetingPointAr = "بوابة قلعة نزوى التاريخية",
                meetingPointEn = "Nizwa Fort Main Gate",
                includedServicesAr = listOf("تذاكر دخول القلعة وحصن نزوى", "مرشد تراثي متخصص", "تذوق 5 أصناف من التمور العمانية الفاخرة مع القهوة", "عرض حي لصانعي الحلوى العمانية في المرجل"),
                highlightsAr = listOf("مشاهدة مدافع القلعة الأثرية والهندسة الدفاعية الذكية", "سوق الأغنام والجمال التقليدي (أيام الجمعة)", "زيارة مصنع الحلوى النزوانية الساخنة"),
                maxGroupSize = 10,
                nextAvailableSlot = "غداً 08:00 ص",
                difficulty = DifficultyLevel.EASY,
                illustrationType = "FORT"
            ),
            Tour(
                id = "tour_7",
                titleAr = "محمية جزر الديمانيات للغوص والسباحة مع السلاحف",
                titleEn = "Daymaniyat Islands Snorkeling & Sea Turtles Safari",
                subtitleAr = "مياه فيروزية بكر ومحمية بحرية طبيعية مصنفة عالمياً",
                subtitleEn = "Crystal waters, coral reefs, sea turtles and stingrays",
                descriptionAr = "انطلق على متن قارب سريع من مارينا مسقط نحو أرخبيل جزر الديمانيات الساحر. استمتع بالسباحة والغوص السطحي في مياه نقية لا مثيل لها برفقة السلاحف الخضراء وأسماك القرش النمرية اللطيفة والشعاب المرجانية العذراء.",
                descriptionEn = "Speedboat trip from Muscat to the UNESCO-protected Daymaniyat Nature Reserve. Swim alongside majestic green sea turtles, harmless reef sharks, and vibrant coral gardens in aquarium-clear waters.",
                governorate = OmanGovernorate.MUSCAT,
                category = TourCategory.MARINE,
                priceOmr = 42.0,
                durationHours = 5,
                rating = 5.0,
                reviewsCount = 312,
                guideId = "guide_3",
                guideNameAr = "فاطمة بنت حمود البلوشية",
                guideNameEn = "Fatima Al-Balushi",
                guidePhone = "+968 9345 6789",
                meetingPointAr = "موج مسقط - مارينا الموج",
                meetingPointEn = "Al Mouj Marina Muscat",
                includedServicesAr = listOf("تصاريح دخول المحمية الطبيعية", "معدات سنوركلينج عالية الجودة وسترات نجاة", "ساندويتشات وعصائر طازجة", "تصوير فوتوغرافي مجاني تحت الماء"),
                highlightsAr = listOf("السباحة بجانب السلاحف البحرية في موطنها الطبيعي", "شواطئ رملية بيضاء نقية ومياه فيروزية لا توصف", "مناسبة جداً للمبتدئين والعائلات"),
                maxGroupSize = 10,
                nextAvailableSlot = "الأحد 07:30 ص",
                difficulty = DifficultyLevel.EASY,
                illustrationType = "DHOW"
            ),
            Tour(
                id = "tour_8",
                titleAr = "مغامرة وادي شاب والكهف المائي السري",
                titleEn = "Wadi Shab Canyon Hike & Hidden Waterfall Cave",
                subtitleAr = "برك زمردية صخرية، سباحة بين المضائق وشلال الكهف",
                subtitleEn = "Emerald pools hike, canyon swimming & secret waterfall cave",
                descriptionAr = "إحدى أجمل المغامرات الطبيعية في العالم! عبور بالقارب النهري، ثم هايكنج ممتع بين بساتين النخيل والمنحدرات الجبلية وصولاً إلى سلسلة من البرك الزمردية الرقراقة حيث يمكنك السباحة عبر ممر مائي ضيق يقود إلى كهف سري يسقط فيه شلال مائي عجيب.",
                descriptionEn = "A legendary hike and swim inside Wadi Shab. Cross the river on a small boat, hike through sheer limestone gorges, then swim through a sequence of serene turquoise pools and through a narrow slot into a hidden cavern with an inside waterfall.",
                governorate = OmanGovernorate.SHARQIYAH,
                category = TourCategory.NATURE,
                priceOmr = 32.0,
                durationHours = 6,
                rating = 4.9,
                reviewsCount = 277,
                guideId = "guide_1",
                guideNameAr = "سالم بن ناصر الوهيبي",
                guideNameEn = "Salim Al-Wahaibi",
                guidePhone = "+968 9123 4567",
                meetingPointAr = "مدخل وادي شاب - ولاية صور / طيوي",
                meetingPointEn = "Wadi Shab Entrance Parking, Tiwi",
                includedServicesAr = listOf("قارب العبور في الوادي", "حقيبة مضادة للماء لحفظ الهواتف", "سترات طفو للسباحة الآمنة", "مرشد سباحة ومغامرات محلي"),
                highlightsAr = listOf("السباحة في الكهف المائي الخفي", "الانتعاش في مياه جبلية نقية صيفاً وشتاءً", "توقف سريع عند هوية نجم (Bimmah Sinkhole)"),
                maxGroupSize = 8,
                nextAvailableSlot = "الاثنين 08:00 ص",
                difficulty = DifficultyLevel.MODERATE,
                illustrationType = "WADI"
            )
        )
    }

    private fun createInitialGuides(): List<TourGuide> {
        return listOf(
            TourGuide(
                id = "guide_1",
                nameAr = "سالم بن ناصر الوهيبي",
                nameEn = "Salim Al-Wahaibi",
                titleAr = "مرشد مغامرات وصحراء معتمد (الشرقية)",
                titleEn = "Desert Safari & Wilderness Specialist",
                bioAr = "ابن البادية العمانية، خبرة 12 عاماً في قيادة القوافل وسيارات الدفع الرباعي عبر رمال آل وهيبة والأودية الجارفة. مرخص من وزارة التراث والسياحة ومعتمد في الإسعافات الخلوية.",
                bioEn = "Native of the Wahiba Sands with 12+ years expertise in 4x4 dune navigation, Bedouin heritage storytelling, and desert safety.",
                rating = 4.9,
                toursCompleted = 420,
                experienceYears = 12,
                phone = "+968 9123 4567",
                licenseNumber = "MHT-2015-084",
                languages = listOf("العربية", "English", "Deutsch"),
                governorate = OmanGovernorate.SHARQIYAH,
                isAvailable = true
            ),
            TourGuide(
                id = "guide_2",
                nameAr = "أحمد بن سعيد المعشني",
                nameEn = "Ahmed Al-Mashani",
                titleAr = "خبير طبيعة وجبال ظفار (صلالة)",
                titleEn = "Dhofar Flora & Mountain Guide",
                bioAr = "عاشق لطبيعة ظفار ومسارات شلالات دربات وجبال القمر. باحث في أشجار اللبان النادرة والنباتات العطرية، ومصور للحياة الفطرية في جبل سمحان.",
                bioEn = "Dhofari naturalist guide specializing in frankincense trails, Khareef waterfalls, and Jebel Samhan wildlife.",
                rating = 5.0,
                toursCompleted = 380,
                experienceYears = 9,
                phone = "+968 9234 5678",
                licenseNumber = "MHT-2017-112",
                languages = listOf("العربية", "English", "الشحرية (الجبالية)"),
                governorate = OmanGovernorate.DHOFAR,
                isAvailable = true
            ),
            TourGuide(
                id = "guide_3",
                nameAr = "فاطمة بنت حمود البلوشية",
                nameEn = "Fatima Al-Balushi",
                titleAr = "مرشدة تراث ومعالم بحرية (مسقط)",
                titleEn = "Cultural Heritage & Marine Specialist",
                bioAr = "خريجة إرشاد سياحي من جامعة السلطان قابوس، غواصة معتمدة PADI. شغوفة بتعريف زوار مسقط بتاريخ مطرح وقلعتي الجلالي والميراني ومحمية الديمانيات.",
                bioEn = "Sultan Qaboos University graduate & certified PADI diver. Passionate about Muscat port history, traditional architecture, and coral reef conservation.",
                rating = 4.9,
                toursCompleted = 510,
                experienceYears = 8,
                phone = "+968 9345 6789",
                licenseNumber = "MHT-2018-043",
                languages = listOf("العربية", "English", "Français"),
                governorate = OmanGovernorate.MUSCAT,
                isAvailable = true
            ),
            TourGuide(
                id = "guide_4",
                nameAr = "محمد بن راشد الشحي",
                nameEn = "Mohammed Al-Shehhi",
                titleAr = "نوخذة ومرشد بحري في مسندم (خصب)",
                titleEn = "Musandam Captain & Fjord Guide",
                bioAr = "نوخذة عماني متوارث قيادة السفن التراثية في مضائق خصب. يعرف كل زاوية في خور شم وخور نجد وأماكن تواجد الدلافين التاريخية.",
                bioEn = "Traditional Omani Dhow captain with deep knowledge of Musandam fjords, Telegraph Island history, and dolphin colonies.",
                rating = 4.9,
                toursCompleted = 330,
                experienceYears = 15,
                phone = "+968 9456 7890",
                licenseNumber = "MHT-2012-019",
                languages = listOf("العربية", "English"),
                governorate = OmanGovernorate.MUSANDAM,
                isAvailable = true
            ),
            TourGuide(
                id = "guide_5",
                nameAr = "خالد بن خلفان العبري",
                nameEn = "Khalid Al-Abri",
                titleAr = "قائد مسارات هايكنج جبلية وتاريخ نزوى",
                titleEn = "Alpine Trekking & Nizwa Historian",
                bioAr = "متسلق جبال محترف قاد مئات المجموعات في قمة جبل شمس والجبل الأخضر. خبير في تاريخ نزوى وعادات أهل الجبال ونظام الأفلاج العمانية القديمة.",
                bioEn = "Certified mountain guide with hundreds of successful summits across Jebel Shams and Jebel Akhdar. Deep knowledge of Nizwa fort and ancient aflaj.",
                rating = 4.8,
                toursCompleted = 460,
                experienceYears = 11,
                phone = "+968 9567 8901",
                licenseNumber = "MHT-2014-077",
                languages = listOf("العربية", "English"),
                governorate = OmanGovernorate.DAKHILIYA,
                isAvailable = true
            )
        )
    }

    private fun createInitialBookings(): List<Booking> {
        return listOf(
            Booking(
                id = "OM-88219",
                tourId = "tour_1",
                tourTitleAr = "سفاري رمال الشرقية والتخييم البدوي",
                tourTitleEn = "Wahiba Sands Desert Safari & Bedouin Camp",
                guideNameAr = "سالم بن ناصر الوهيبي",
                date = "22 أكتوبر 2026",
                timeSlot = "02:00 م",
                guestsCount = 2,
                totalAmountOmr = 90.0,
                status = BookingStatus.CONFIRMED,
                paymentMethod = "ثواني (Thawani Pay)",
                customerName = "عبدالله بن علي المعمري",
                customerPhone = "+968 9911 2233",
                specialNotes = "نفضل جلسة الغروب على أعلى كثيب رملي",
                qrCodeSeed = "OM-88219-tour_1-2"
            ),
            Booking(
                id = "OM-77402",
                tourId = "tour_3",
                tourTitleAr = "جولة مسقط التاريخية وسوق مطرح العريق",
                tourTitleEn = "Historic Muscat & Mutrah Souq Heritage Walk",
                guideNameAr = "فاطمة بنت حمود البلوشية",
                date = "15 أكتوبر 2026",
                timeSlot = "04:00 م",
                guestsCount = 3,
                totalAmountOmr = 75.0,
                status = BookingStatus.COMPLETED,
                paymentMethod = "بطاقة فيزا الائتمانية",
                customerName = "عبدالله بن علي المعمري",
                customerPhone = "+968 9911 2233",
                specialNotes = "",
                qrCodeSeed = "OM-77402-tour_3-3"
            )
        )
    }

    private fun createInitialSupportMessages(): List<SupportMessage> {
        return listOf(
            SupportMessage(
                id = "msg_1",
                text = "مرحباً بك في منصة 'مرشد عمان'! كيف يمكننا مساعدتك اليوم في التخطيط لرحلتك القادمة في أرض الأصالة والجمال؟",
                isUser = false,
                timeFormatted = "09:00 ص"
            )
        )
    }
}
