package com.example.ui.screens.tourist

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.Tour
import com.example.ui.theme.OmanGreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingCheckoutScreen(
    tour: Tour,
    selectedDate: String,
    selectedTimeSlot: String,
    guestsCount: Int,
    customerName: String,
    customerPhone: String,
    notes: String,
    currentLanguage: AppLanguage,
    onDateChange: (String) -> Unit,
    onTimeSlotChange: (String) -> Unit,
    onGuestsCountChange: (Int) -> Unit,
    onCustomerNameChange: (String) -> Unit,
    onCustomerPhoneChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onBack: () -> Unit,
    onProceedToPayment: () -> Unit
) {
    BackHandler { onBack() }
    val isAr = currentLanguage == AppLanguage.ARABIC
    val scrollState = rememberScrollState()

    val availableDates = listOf("24 أكتوبر 2026", "25 أكتوبر 2026", "26 أكتوبر 2026", "28 أكتوبر 2026", "30 أكتوبر 2026")
    val availableSlots = listOf("08:30 ص", "02:00 م", "04:30 م")

    val subtotal = tour.priceOmr * guestsCount
    val vatAmount = subtotal * 0.05
    val grandTotal = subtotal + vatAmount

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isAr) "تأكيد تفاصيل الحجز" else "Booking Checkout",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isAr) "الإجمالي شامل الضريبة" else "Total (incl. VAT)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format("%.2f %s", grandTotal, if (isAr) "ر.ع" else "OMR"),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = OmanGreenPrimary
                            )
                        )
                    }

                    Button(
                        onClick = onProceedToPayment,
                        colors = ButtonDefaults.buttonColors(containerColor = OmanGreenPrimary),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                        modifier = Modifier.testTag("checkout_proceed_button")
                    ) {
                        Text(
                            text = if (isAr) "المتابعة إلى الدفع" else "Proceed to Payment",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Tour Short Summary Box
            ElevatedCard(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = OmanGreenPrimary,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Tour,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) tour.titleAr else tour.titleEn,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                        Text(
                            text = "${if (isAr) tour.governorate.labelAr else tour.governorate.labelEn} • ${tour.durationHours} ${if (isAr) "ساعات" else "hrs"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${tour.priceOmr.toInt()} ${if (isAr) "ر.ع للشخص" else "OMR per person"}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = OmanGreenPrimary
                        )
                    }
                }
            }

            // Step 1: Select Date
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isAr) "1. اختر تاريخ الجولة" else "1. Select Tour Date",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availableDates) { date ->
                        FilterChip(
                            selected = date == selectedDate,
                            onClick = { onDateChange(date) },
                            label = { Text(date) },
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(14.dp))
                            }
                        )
                    }
                }
            }

            // Step 2: Time Slot
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isAr) "2. فترة الانطلاق والتجمع" else "2. Departure Time Slot",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    availableSlots.forEach { slot ->
                        FilterChip(
                            selected = slot == selectedTimeSlot,
                            onClick = { onTimeSlotChange(slot) },
                            label = { Text(slot) },
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(14.dp))
                            }
                        )
                    }
                }
            }

            // Step 3: Guests Counter
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isAr) "3. عدد المشاركين في الرحلة" else "3. Number of Guests",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )

                ElevatedCard(shape = RoundedCornerShape(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isAr) "المسافرين والضيوف" else "Adults & Children",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = if (isAr) "الحد الأقصى للمجموعة: ${tour.maxGroupSize} أشخاص" else "Max group size: ${tour.maxGroupSize}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconButton(
                                onClick = { if (guestsCount > 1) onGuestsCountChange(guestsCount - 1) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease")
                            }

                            Text(
                                text = "$guestsCount",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )

                            IconButton(
                                onClick = { if (guestsCount < tour.maxGroupSize) onGuestsCountChange(guestsCount + 1) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = "Increase")
                            }
                        }
                    }
                }
            }

            // Step 4: Tourist Contact Form
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isAr) "4. بيانات التواصل للمسافر الرئيسي" else "4. Lead Traveler Contact",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )

                OutlinedTextField(
                    value = customerName,
                    onValueChange = onCustomerNameChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (isAr) "الاسم الكامل" else "Full Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = onCustomerPhoneChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (isAr) "رقم الهاتف / واتساب للتواصل الميداني" else "Phone / WhatsApp for coordination") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = onNotesChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (isAr) "ملاحظات إضافية أو حمية غذائية خاصة (اختياري)" else "Special requests or dietary notes (Optional)") },
                    leadingIcon = { Icon(Icons.Default.EditNote, contentDescription = null) },
                    shape = RoundedCornerShape(10.dp),
                    maxLines = 3
                )
            }

            // Price Breakdown Card
            ElevatedCard(shape = RoundedCornerShape(14.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isAr) "تفاصيل الرسوم والحساب" else "Price Breakdown",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "${tour.priceOmr.toInt()} ر.ع × $guestsCount أشخاص", color = Color.Gray)
                        Text(text = String.format("%.2f ر.ع", subtotal), fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "ضريبة القيمة المضافة (5% VAT سلطنة عمان)", color = Color.Gray)
                        Text(text = String.format("%.2f ر.ع", vatAmount), fontWeight = FontWeight.Bold)
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = if (isAr) "الإجمالي النهائي" else "Grand Total", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text(
                            text = String.format("%.2f %s", grandTotal, if (isAr) "ر.ع" else "OMR"),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = OmanGreenPrimary
                            )
                        )
                    }
                }
            }
        }
    }
}
