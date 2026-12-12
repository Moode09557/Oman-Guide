package com.example.ui.screens.tourist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.ui.theme.OmanGreenPrimary

@Composable
fun TouristBookingsScreen(
    bookings: List<Booking>,
    currentLanguage: AppLanguage,
    onCancelBooking: (String) -> Unit,
    onExploreTours: () -> Unit
) {
    val isAr = currentLanguage == AppLanguage.ARABIC
    var selectedFilter by remember { mutableStateOf<BookingStatus?>(null) }
    var bookingToCancel by remember { mutableStateOf<Booking?>(null) }

    val filteredBookings = remember(bookings, selectedFilter) {
        if (selectedFilter == null) bookings else bookings.filter { it.status == selectedFilter }
    }

    if (bookingToCancel != null) {
        AlertDialog(
            onDismissRequest = { bookingToCancel = null },
            title = { Text(if (isAr) "تأكيد إلغاء الحجز" else "Cancel Booking") },
            text = {
                Text(
                    if (isAr) "هل أنت متأكد من رغبتك في إلغاء حجز ${bookingToCancel?.tourTitleAr}؟ سيتم استرداد المبلغ كاملاً إلى وسيلة الدفع خلال 24 ساعة."
                    else "Are you sure you want to cancel ${bookingToCancel?.tourTitleEn}? A full refund will be processed to your original payment method."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        bookingToCancel?.let { onCancelBooking(it.id) }
                        bookingToCancel = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(if (isAr) "نعم، إلغاء الحجز" else "Confirm Cancel")
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingToCancel = null }) {
                    Text(if (isAr) "تراجع" else "Keep")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("tourist_bookings_screen")
    ) {
        // Status Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { selectedFilter = null },
                    label = { Text(if (isAr) "جميع الحجوزات (${bookings.size})" else "All (${bookings.size})") }
                )
            }
            items(BookingStatus.values()) { status ->
                val count = bookings.count { it.status == status }
                FilterChip(
                    selected = selectedFilter == status,
                    onClick = { selectedFilter = status },
                    label = { Text("${if (isAr) status.labelAr else status.labelEn} ($count)") }
                )
            }
        }

        if (filteredBookings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ConfirmationNumber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = if (isAr) "لا توجد حجوزات في هذه القائمة" else "No bookings found in this category",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Button(
                        onClick = onExploreTours,
                        colors = ButtonDefaults.buttonColors(containerColor = OmanGreenPrimary)
                    ) {
                        Text(if (isAr) "استكشف جولات عمان واحجز رحلتك" else "Explore Oman Tours")
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredBookings) { booking ->
                    BookingItemCard(
                        booking = booking,
                        isAr = isAr,
                        onCancelClick = { bookingToCancel = booking }
                    )
                }
            }
        }
    }
}

@Composable
private fun BookingItemCard(
    booking: Booking,
    isAr: Boolean,
    onCancelClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header: ID and Status Chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = booking.id,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = OmanGreenPrimary
                    )
                )

                Surface(
                    color = when (booking.status) {
                        BookingStatus.CONFIRMED -> Color(0xFFE8F5E9)
                        BookingStatus.COMPLETED -> Color(0xFFE3F2FD)
                        BookingStatus.CANCELLED -> Color(0xFFFFEBEE)
                        BookingStatus.PENDING -> Color(0xFFFFF3E0)
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (isAr) booking.status.labelAr else booking.status.labelEn,
                        color = when (booking.status) {
                            BookingStatus.CONFIRMED -> Color(0xFF2E7D32)
                            BookingStatus.COMPLETED -> Color(0xFF1565C0)
                            BookingStatus.CANCELLED -> Color(0xFFC62828)
                            BookingStatus.PENDING -> Color(0xFFEF6C00)
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Title
            Text(
                text = if (isAr) booking.tourTitleAr else booking.tourTitleEn,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            // Info rows
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = if (isAr) "التاريخ والوقت" else "Date & Time", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(text = "${booking.date} • ${booking.timeSlot}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = if (isAr) "المرشد العماني" else "Guide", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(text = booking.guideNameAr, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = if (isAr) "الضيوف" else "Guests", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(text = "${booking.guestsCount} ${if (isAr) "أشخاص" else "guests"}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = if (isAr) "المبلغ" else "Total Amount", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(
                        text = String.format("%.2f %s", booking.totalAmountOmr, if (isAr) "ر.ع" else "OMR"),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold, color = OmanGreenPrimary)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.Payment, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                    Text(text = booking.paymentMethod, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }

                if (booking.status == BookingStatus.CONFIRMED) {
                    OutlinedButton(
                        onClick = onCancelClick,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(if (isAr) "إلغاء الحجز" else "Cancel", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
