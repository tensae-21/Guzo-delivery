package com.example.guzoexpress.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditLocationAlt
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.model.CartItem
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelOrange
import com.example.guzoexpress.ui.theme.TextPrimaryDark
import com.example.guzoexpress.ui.theme.TextSecondaryDark

private val ChapaGreenColor = Color(0xFF00B074)
private val ChapaSoftBg = Color(0xFFE8F8F2)
private val CheckoutGradientBg = Brush.verticalGradient(
    colors = listOf(Color(0xFFFFFBF5), Color(0xFFF6F7F9))
)
private val SoftOrangeIconBg = Color(0xFFFFF1E0)

data class CheckoutPricing(
    val subtotal: Double,
    val deliveryFee: Double,
    val taxAmount: Double,
    val finalTotal: Double
)

@Composable
fun CheckoutScreen(
    cartItems: List<CartItem>,
    currentLanguage: AppLanguage,
    selectedAddress: DeliveryAddressDetails = DeliveryAddressDetails(),
    savedUserEmail: String = "",
    savedUserPhone: String = "",
    savedUserName: String = "",
    isUserLoggedIn: Boolean = false,
    onBackClick: () -> Unit = {},
    onEditOrder: () -> Unit = {},
    onSelectDeliveryAddress: () -> Unit = {},
    onSaveUserSession: (email: String, phone: String, name: String) -> Unit = { _, _, _ -> },
    onNavigateToChapaPayment: (
        address: DeliveryAddressDetails,
        deliveryOption: String,
        pricing: CheckoutPricing
    ) -> Unit = { _, _, _ -> },
    onConfirmOrder: (name: String, phone: String, address: String, paymentMethod: String) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // SECTION 2. Delivery Options State ("Standard", "Express", "Scheduled")
    var selectedDeliveryOption by remember { mutableStateOf("Standard") }
    val deliveryFee = when (selectedDeliveryOption) {
        "Express" -> 90.0
        "Scheduled" -> 60.0
        else -> 50.0
    }

    // Calculations
    val subtotal = cartItems.sumOf { it.menuItem.price * it.quantity }
    val taxAmount = subtotal * 0.05 // 5% Service Tax
    val finalTotal = (subtotal + deliveryFee + taxAmount).coerceAtLeast(0.0)
    val pricing = CheckoutPricing(
        subtotal = subtotal,
        deliveryFee = deliveryFee,
        taxAmount = taxAmount,
        finalTotal = finalTotal
    )

    fun validateAndContinueToPaymentScreen() {
        if (cartItems.isEmpty()) {
            Toast.makeText(
                context,
                if (currentLanguage == AppLanguage.AMHARIC) "የግዢ ቦርሳዎ ባዶ ነው" else "Your cart is empty.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        if (selectedAddress.addressLine.isBlank()) {
            Toast.makeText(
                context,
                if (currentLanguage == AppLanguage.AMHARIC) "እባክዎን የማድረሻ አድራሻ ይምረጡ" else "Please select a delivery address.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        onNavigateToChapaPayment(selectedAddress, selectedDeliveryOption, pricing)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CheckoutGradientBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp)
        ) {
            // TOP APP BAR
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = HotelOrange,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                SectionIconBox(icon = Icons.Default.ShoppingBag)

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = if (currentLanguage == AppLanguage.AMHARIC) "የትዕዛዝ ማረጋገጫ" else "Order Checkout",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = DarkBrown
                    )
                    Text(
                        text = "Select delivery address, speed & pay",
                        fontSize = 11.sp,
                        color = TextSecondaryDark
                    )
                }
            }

            // 1. CLICKABLE SELECT DELIVERY ADDRESS AREA
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.2.dp, HotelOrange.copy(alpha = 0.45f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onSelectDeliveryAddress() }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            SectionIconBox(icon = Icons.Default.LocationOn)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (currentLanguage == AppLanguage.AMHARIC) "የማድረሻ አድራሻ ይምረጡ" else "Select Delivery Address",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DarkBrown
                                )
                                Text(
                                    text = if (currentLanguage == AppLanguage.AMHARIC) "አድራሻ ለመምረጥ ወይም ለመቀየር ይጫኑ" else "Tap anywhere to choose or update location",
                                    fontSize = 11.sp,
                                    color = TextSecondaryDark
                                )
                            }
                        }

                        Surface(
                            color = SoftOrangeIconBg,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EditLocationAlt,
                                    contentDescription = "Select Delivery Address",
                                    tint = HotelOrange,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = HotelOrange,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    if (selectedAddress.addressLine.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = Color(0xFFFFF8E7),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = selectedAddress.addressType.icon,
                                    contentDescription = null,
                                    tint = HotelOrange,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${selectedAddress.addressType.label}: ${selectedAddress.addressLine}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryDark,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. SECTION 2: DELIVERY OPTIONS
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SectionIconBox(icon = Icons.Default.DirectionsBike)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (currentLanguage == AppLanguage.AMHARIC) "2. የማድረሻ መንገድ" else "2. Delivery Options",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkBrown
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    DeliveryOptionRow(
                        title = "Standard Delivery",
                        timeStr = "Est. 20–30 mins • Standard courier",
                        priceStr = "50 ETB",
                        icon = Icons.Default.DirectionsBike,
                        isSelected = selectedDeliveryOption == "Standard",
                        onSelect = { selectedDeliveryOption = "Standard" }
                    )

                    DeliveryOptionRow(
                        title = "Priority Express",
                        timeStr = "Est. 10–15 mins • Fast track dispatch",
                        priceStr = "90 ETB",
                        icon = Icons.Default.FlashOn,
                        isSelected = selectedDeliveryOption == "Express",
                        onSelect = { selectedDeliveryOption = "Express" }
                    )

                    DeliveryOptionRow(
                        title = "Scheduled Delivery",
                        timeStr = "Est. 30–60 mins • Planned delivery window",
                        priceStr = "60 ETB",
                        icon = Icons.Default.Schedule,
                        isSelected = selectedDeliveryOption == "Scheduled",
                        onSelect = { selectedDeliveryOption = "Scheduled" }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. SECTION 3: ORDER SUMMARY
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SectionIconBox(icon = Icons.Default.ShoppingCart)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (currentLanguage == AppLanguage.AMHARIC) "3. የትዕዛዝ ማጠቃለያ" else "3. Order Summary",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DarkBrown
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(SoftOrangeIconBg)
                                .clickable { onEditOrder() }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Cart",
                                tint = HotelOrange,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Edit Cart",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = HotelOrange
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    cartItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = item.menuItem.imageUrl,
                                contentDescription = item.menuItem.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFEEEEEE))
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (currentLanguage == AppLanguage.AMHARIC) item.menuItem.nameAm else item.menuItem.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryDark
                                )
                                Text(
                                    text = "${item.menuItem.price.toInt()} ETB x ${item.quantity}",
                                    fontSize = 11.sp,
                                    color = TextSecondaryDark
                                )
                            }

                            Text(
                                text = "${(item.menuItem.price * item.quantity).toInt()} ETB",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DarkBrown
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF0F0F0))

                    PriceRow(title = "Subtotal", amount = subtotal, icon = Icons.Default.ReceiptLong)
                    PriceRow(title = "Delivery Fee ($selectedDeliveryOption)", amount = deliveryFee, icon = Icons.Default.DirectionsBike)
                    PriceRow(title = "Service Tax (5%)", amount = taxAmount, icon = Icons.Default.ReceiptLong)

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF0F0F0))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Amount", fontSize = 16.sp, fontWeight = FontWeight.Black, color = DarkBrown)
                        Text("${finalTotal.toInt()} ETB", fontSize = 18.sp, fontWeight = FontWeight.Black, color = HotelOrange)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. SECTION 4: CHAPA PAYMENT NAVIGATION CARD
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SectionIconBox(icon = Icons.Default.Payment)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (currentLanguage == AppLanguage.AMHARIC) "4. የክፍያ መንገድ" else "4. Payment Method",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkBrown
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ChapaSoftBg,
                        border = BorderStroke(1.5.dp, ChapaGreenColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { validateAndContinueToPaymentScreen() }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = ChapaGreenColor,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Payment,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Chapa",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column {
                                    Text(
                                        text = "Chapa Online Payment",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = DarkBrown
                                    )
                                    Text(
                                        text = "Continue to Chapa payment screen",
                                        fontSize = 11.sp,
                                        color = TextSecondaryDark
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Open Chapa Payment",
                                tint = ChapaGreenColor,
                                modifier = Modifier
                                    .size(26.dp)
                                    .clickable { validateAndContinueToPaymentScreen() }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // FIXED BOTTOM ACTION BAR -> NAVIGATES TO CHAPA PAYMENT SCREEN
        Surface(
            color = Color.White,
            shadowElevation = 14.dp,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                Button(
                    onClick = { validateAndContinueToPaymentScreen() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HotelOrange,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(18.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Payment,
                                contentDescription = "Continue to Payment",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (currentLanguage == AppLanguage.AMHARIC) "ወደ ክፍያ ይቀጥሉ" else "Continue to Payment",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }

                        Surface(
                            color = Color.White.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "${finalTotal.toInt()} ETB",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionIconBox(icon: ImageVector) {
    Surface(
        color = SoftOrangeIconBg,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.size(36.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = HotelOrange,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun DeliveryOptionRow(
    title: String,
    timeStr: String,
    priceStr: String,
    icon: ImageVector = Icons.Default.DirectionsBike,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) Color(0xFFFFF8E7) else Color.White,
        border = BorderStroke(1.2.dp, if (isSelected) HotelOrange else Color(0xFFE8E8E8)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onSelect() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onSelect,
                colors = RadioButtonDefaults.colors(selectedColor = HotelOrange)
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) HotelOrange else TextSecondaryDark,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimaryDark)
                Text(timeStr, fontSize = 11.sp, color = TextSecondaryDark)
            }
            Text(priceStr, fontWeight = FontWeight.Black, fontSize = 13.sp, color = HotelOrange)
        }
    }
}

@Composable
fun PriceRow(
    title: String,
    amount: Double,
    icon: ImageVector? = null,
    isDiscount: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TextSecondaryDark,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(title, fontSize = 13.sp, color = TextSecondaryDark)
        }
        Text(
            text = "${if (isDiscount) "-" else ""}${amount.toInt()} ETB",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDiscount) Color(0xFF00A878) else TextPrimaryDark
        )
    }
}