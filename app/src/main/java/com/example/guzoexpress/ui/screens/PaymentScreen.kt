package com.example.guzoexpress.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.model.AppStrings
import com.example.guzoexpress.model.CartItem
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelOrange
import com.example.guzoexpress.ui.theme.TextPrimaryDark
import com.example.guzoexpress.ui.theme.TextSecondaryDark

@Composable
fun PaymentScreen(
    cartItems: List<CartItem>,
    currentLanguage: AppLanguage,
    onBackClick: () -> Unit = {},
    onConfirmOrder: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedPaymentMethod by remember { mutableStateOf("telebirr") } // "telebirr", "chapa", "bankcard", "cash"

    val subtotal = cartItems.sumOf { it.menuItem.price * it.quantity }
    val deliveryFee = 50.0
    val totalPayment = subtotal + deliveryFee

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header Row with Back Button Icon
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 6.dp)
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = HotelOrange,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = if (currentLanguage == AppLanguage.AMHARIC) "የክፍያ መንገድ ይምረጡ" else "Select Payment Method",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DarkBrown
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // CHOOSE PAYMENT METHOD CARD (Recognizing Telebirr, Chapa, CBE Birr & Cash)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = AppStrings.paymentMethod(currentLanguage),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkBrown
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 1. TELEBIRR
                PaymentCardRow(
                    title = "Telebirr (ቴሌብር)",
                    subtitle = if (currentLanguage == AppLanguage.AMHARIC) "በቴሌብር ሞባይል አፕሊኬሽን ክፍያ" else "Instant Payment via Telebirr SuperApp",
                    icon = Icons.Default.PhoneAndroid,
                    badgeText = "Telebirr",
                    badgeColor = Color(0xFF0072CE),
                    isSelected = selectedPaymentMethod == "telebirr",
                    onClick = { selectedPaymentMethod = "telebirr" }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 2. CHAPA PAYMENT GATEWAY
                PaymentCardRow(
                    title = "Chapa Payment Gateway (ቻፓ)",
                    subtitle = if (currentLanguage == AppLanguage.AMHARIC) "በቻፓ በኩል በቪዛ፣ ማስተርካርድ፣ ቴሌብር ወይም በባንክ ይክፈሉ" else "Pay via Chapa: Cards, Telebirr, CBE Birr & Banks",
                    icon = Icons.Default.AccountBalanceWallet,
                    badgeText = "Chapa",
                    badgeColor = Color(0xFF00B074),
                    isSelected = selectedPaymentMethod == "chapa",
                    onClick = { selectedPaymentMethod = "chapa" }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 3. BANK CARD / CBE BIRR
                PaymentCardRow(
                    title = if (currentLanguage == AppLanguage.AMHARIC) "የባንክ ካርድ / ሲቢኢ ብር (CBE Birr)" else "Bank Card / CBE Birr",
                    subtitle = if (currentLanguage == AppLanguage.AMHARIC) "በሲቢኢ ብር፣ ቪዛ ወይም ማስተርካርድ ይክፈሉ" else "Pay via CBE Birr, Visa or MasterCard",
                    icon = Icons.Default.CreditCard,
                    badgeText = "CBE Birr",
                    badgeColor = Color(0xFF8E24AA),
                    isSelected = selectedPaymentMethod == "bankcard",
                    onClick = { selectedPaymentMethod = "bankcard" }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 4. CASH ON DELIVERY
                PaymentCardRow(
                    title = AppStrings.cashOnDelivery(currentLanguage),
                    subtitle = if (currentLanguage == AppLanguage.AMHARIC) "ምግቡ ሲደርስልዎ በጥሬ ገንዘብ ይክፈሉ" else "Pay in cash upon food delivery",
                    icon = Icons.Default.Money,
                    badgeText = "Cash",
                    badgeColor = DarkBrown,
                    isSelected = selectedPaymentMethod == "cash",
                    onClick = { selectedPaymentMethod = "cash" }
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // PAYMENT SUMMARY CARD
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = if (currentLanguage == AppLanguage.AMHARIC) "የክፍያ ማጠቃለያ" else "Payment Summary",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkBrown
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = AppStrings.subtotal(currentLanguage), fontSize = 13.sp, color = TextSecondaryDark)
                    Text(text = "${subtotal.toInt()} ETB", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = AppStrings.deliveryFee(currentLanguage), fontSize = 13.sp, color = TextSecondaryDark)
                    Text(text = "${deliveryFee.toInt()} ETB", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (currentLanguage == AppLanguage.AMHARIC) "ጠቅላላ ክፍያ" else "Total Payment",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimaryDark
                    )
                    Text(
                        text = "${totalPayment.toInt()} ETB",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = HotelOrange
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // CONFIRM ORDER BUTTON
        Button(
            onClick = {
                val methodMsg = when (selectedPaymentMethod) {
                    "telebirr" -> if (currentLanguage == AppLanguage.AMHARIC) "በቴሌብር ትዕዛዝ እየተካሄደ ነው..." else "Connecting to Telebirr Payment..."
                    "chapa" -> if (currentLanguage == AppLanguage.AMHARIC) "በቻፓ (Chapa) ትዕዛዝ እየተካሄደ ነው..." else "Connecting to Chapa Payment Gateway..."
                    "bankcard" -> if (currentLanguage == AppLanguage.AMHARIC) "በባንክ ካርድ/CBE Birr ትዕዛዝ እየተካሄደ ነው..." else "Processing via CBE Birr / Bank Card..."
                    else -> if (currentLanguage == AppLanguage.AMHARIC) "በጥሬ ገንዘብ ትዕዛዝ ተረጋግጧል" else "Order confirmed with Cash on Delivery!"
                }
                Toast.makeText(context, methodMsg, Toast.LENGTH_SHORT).show()
                onConfirmOrder(selectedPaymentMethod)
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = HotelOrange,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = if (currentLanguage == AppLanguage.AMHARIC) "ትዕዛዝ አረጋግጥ (Confirm Order)" else "Confirm Order",
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun PaymentCardRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeText: String,
    badgeColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) Color(0xFFFFF8E7) else Color.White,
        border = BorderStroke(1.5.dp, if (isSelected) HotelOrange else Color(0xFFEAD9B4)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = HotelOrange)
            )

            Spacer(modifier = Modifier.width(6.dp))

            Surface(
                color = badgeColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = badgeColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        color = badgeColor,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = TextSecondaryDark
                )
            }
        }
    }
}
