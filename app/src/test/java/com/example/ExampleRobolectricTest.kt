package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.BookingStatus
import com.example.data.repository.OmanGuideRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Oman Guide", appName)
    }

    @Test
    fun `repository loads initial authentic Omani tours`() {
        val repo = OmanGuideRepository()
        val tours = repo.tours.value
        assertTrue("Should have seeded Omani tours", tours.isNotEmpty())
        val desertTour = tours.firstOrNull { it.id == "tour_1" }
        assertNotNull("Desert tour should exist", desertTour)
        assertEquals(45.0, desertTour!!.priceOmr, 0.01)
    }

    @Test
    fun `create booking updates bookings list and confirms status`() {
        val repo = OmanGuideRepository()
        val initialCount = repo.bookings.value.size
        val tour = repo.tours.value.first()
        val booking = repo.createBooking(
            tour = tour,
            date = "25 أكتوبر 2026",
            timeSlot = "08:30 ص",
            guestsCount = 2,
            customerName = "أحمد البلوشي",
            customerPhone = "+968 91234567",
            paymentMethod = "ثواني (Thawani Pay)"
        )
        assertEquals(initialCount + 1, repo.bookings.value.size)
        assertEquals(BookingStatus.CONFIRMED, booking.status)
        assertEquals(tour.priceOmr * 2, booking.totalAmountOmr, 0.01)
    }
}
