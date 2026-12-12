package com.example.ui.screens.tourist

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.ui.theme.OmanGoldSecondary
import com.example.ui.theme.OmanGreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentSandboxScreen(
    tour: Tour,
    guestsCount: Int,
    selectedPaymentMethod: String,
    isProcessing: Boolean,
    currentLanguage: AppLanguage,
    onPaymentMethodChange: (String) -> Unit,
    onBack: () -> Unit,
    onConfirmPayment: () -> Unit
) {
    BackHandler(enabled = !isProcessing) { onBack() }
    val isAr = currentLanguage == AppLanguage.ARABIC
    val scrollState = rememberScrollState()

    val subtotal = tour.priceOmr * guestsCount
    val grandTotal = subtotal + (subtotal * 0.05)

    var cardNumber by remember { mutableStateOf("4500 •••• •••• 9281") }
    var cardExpiry by remember { mutableStateOf("12/28") }
    var thawaniPhone by remember { mutableStateOf("+968 9911 2233") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isAr) "بوابة الدفع الآمنة (سلطنة عمان)" else "Secure Payment Gateway",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !isProcessing) {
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) "المبلغ المطلوب سداده" else "Amount to Pay",
                            style = MaterialTheme.typography.bodyMedium,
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
                        onClick = onConfirmPayment,
                        enabled = !isProcessing,
                        colors = ButtonDefaults.buttonColors(containerColor = OmanGreenPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("confirm_payment_button")
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = if (isAr) "جاري معالجة الدفع عبر البنك المركزي..." else "Processing via Central Bank of Oman...",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        } else {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isAr) "تأكيد الدفع وإصدار الحجز الآن" else "Confirm & Issue Booking",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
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
            // Security badge header
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = "SSL Secure",
                        tint = OmanGreenPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = if (isAr) "دفع إلكتروني آمن ومشفر 100%" else "100% Encrypted & PCI-DSS Compliant",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (isAr) "متوافق مع معايير شبكة عُمان الرقمية (OmanNet)" else "Protected under Central Bank of Oman regulations",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = if (isAr) "اختر وسيلة الدفع المناسبة" else "Select Payment Method",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            // Method 1: Thawani Pay (Local Omani Fintech)
            PaymentMethodCard(
                title = "محفظة ثواني (Thawani Pay 🇴🇲)",
                subtitle = "بوابة الدفع العمانية الرائدة - خصم فوري عبر رقم الهاتف",
                isSelected = selectedPaymentMethod.contains("Thawani") || selectedPaymentMethod.contains("ثواني"),
                icon = Icons.Default.AccountBalanceWallet,
                onClick = { onPaymentMethodChange("ثواني (Thawani Pay)") }
            )

            if (selectedPaymentMethod.contains("Thawani") || selectedPaymentMethod.contains("ثواني")) {
                OutlinedTextField(
                    value = thawaniPhone,
                    onValueChange = { thawaniPhone = it },
                    label = { Text("رقم الهاتف المسجل في ثواني (+968)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    leadingIcon = { Icon(Icons.Default.PhoneIphone, contentDescription = null) }
                )
            }

            // Method 2: Bank Card (Visa / Mastercard / OmanNet)
            PaymentMethodCard(
                title = "البطاقات البنكية (OmanNet / Visa / Mastercard)",
                subtitle = "بطاقات الخصم المباشر والائتمان الصادرة من البنوك العمانية والدولية",
                isSelected = selectedPaymentMethod.contains("فيزا") || selectedPaymentMethod.contains("Card"),
                icon = Icons.Default.CreditCard,
                onClick = { onPaymentMethodChange("بطاقة بنكية (Visa/Mastercard)") }
            )

            if (selectedPaymentMethod.contains("فيزا") || selectedPaymentMethod.contains("Card")) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cardNumber,
                        onValueChange = { cardNumber = it },
                        label = { Text("رقم البطاقة") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = cardExpiry,
                            onValueChange = { cardExpiry = it },
                            label = { Text("تاريخ الانتهاء") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = "•••",
                            onValueChange = { },
                            label = { Text("CVV") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            }

            // Method 3: Apple Pay / Google Pay
            PaymentMethodCard(
                title = "Apple Pay / Google Pay",
                subtitle = "دفع سلس وبلمسة واحدة عبر المحفظة الرقمية",
                isSelected = selectedPaymentMethod.contains("Apple") || selectedPaymentMethod.contains("Google"),
                icon = Icons.Default.Fingerprint,
                onClick = { onPaymentMethodChange("Apple Pay / Google Pay") }
            )

            // Method 4: Cash upon Arrival
            PaymentMethodCard(
                title = "الدفع نقداً للمرشد السياحي عند الوصول",
                subtitle = "تسليم المبلغ نقداً بالريال العماني للمرشد عند نقطة التجمع",
                isSelected = selectedPaymentMethod.contains("نقداً") || selectedPaymentMethod.contains("Cash"),
                icon = Icons.Default.Payments,
                onClick = { onPaymentMethodChange("الدفع نقداً عند الوصول") }
            )
        }
    }
}

@Composable
private fun PaymentMethodCard(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) OmanGreenPrimary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = OmanGreenPrimary)
            )

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) OmanGreenPrimary else Color.Gray,
                modifier = Modifier.size(24.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
