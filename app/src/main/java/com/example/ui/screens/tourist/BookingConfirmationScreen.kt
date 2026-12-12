package com.example.ui.screens.tourist

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.Booking
import com.example.ui.theme.OmanGreenPrimary

@Composable
fun BookingConfirmationScreen(
    booking: Booking,
    currentLanguage: AppLanguage,
    onViewBookings: () -> Unit
) {
    BackHandler { onViewBookings() }
    val isAr = currentLanguage == AppLanguage.ARABIC
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(20.dp)
            .testTag("booking_confirmation_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Success Icon Circle
        Surface(
            color = OmanGreenPrimary,
            shape = CircleShape,
            modifier = Modifier.size(76.dp),
            shadowElevation = 6.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Success",
                    tint = Color.White,
                    modifier = Modifier.size(46.dp)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = if (isAr) "تم تأكيد حجزك بنجاح! 🇴🇲" else "Booking Confirmed! 🇴🇲",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = OmanGreenPrimary
            )
            Text(
                text = if (isAr) "تم إرسال تذكرة الجولة وتفاصيل المرشد إلى هاتفك" else "Tour pass & guide details sent to your mobile",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Ticket Card with QR Code
        ElevatedCard(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Booking Ref ID
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${if (isAr) "رقم الحجز: " else "Booking Ref: "}${booking.id}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                // QR Code Graphic Canvas
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(150.dp)
                ) {
                    Box(modifier = Modifier.padding(14.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val cellSize = w / 7f

                            // Simulated QR squares
                            for (i in 0 until 7) {
                                for (j in 0 until 7) {
                                    val isDark = ((i == 0 || i == 6) && (j == 0 || j == 6)) ||
                                            (i in 2..4 && j in 2..4) ||
                                            ((i + j) % 3 == 0)
                                    if (isDark) {
                                        drawRect(
                                            color = Color.Black,
                                            topLeft = Offset(i * cellSize, j * cellSize),
                                            size = Size(cellSize * 0.88f, cellSize * 0.88f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Text(
                    text = if (isAr) "أظهر هذا الرمز للمرشد عند نقطة التجمع للتحضير" else "Present this QR pass to your guide upon arrival",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                // Trip Details Table
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DetailRow(if (isAr) "الجولة السياحية" else "Tour", if (isAr) booking.tourTitleAr else booking.tourTitleEn)
                    DetailRow(if (isAr) "المرشد العماني" else "Tour Guide", booking.guideNameAr)
                    DetailRow(if (isAr) "تاريخ الانطلاق" else "Date", booking.date)
                    DetailRow(if (isAr) "وقت التجمع" else "Time", booking.timeSlot)
                    DetailRow(if (isAr) "عدد الضيوف" else "Guests", "${booking.guestsCount} ${if (isAr) "أشخاص" else "guests"}")
                    DetailRow(if (isAr) "المبلغ المدفوع" else "Total Paid", String.format("%.2f %s", booking.totalAmountOmr, if (isAr) "ر.ع" else "OMR"), isHighlight = true)
                    DetailRow(if (isAr) "وسيلة الدفع" else "Payment Method", booking.paymentMethod)
                }
            }
        }

        // Action Buttons
        Button(
            onClick = onViewBookings,
            colors = ButtonDefaults.buttonColors(containerColor = OmanGreenPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("confirmation_view_bookings_button")
        ) {
            Icon(imageVector = Icons.Default.ConfirmationNumber, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isAr) "عرض في قائمة حجوزاتي" else "View in My Bookings",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun DetailRow(title: String, value: String, isHighlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Text(
            text = value,
            style = if (isHighlight) MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold, color = OmanGreenPrimary)
            else MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
        )
    }
}
