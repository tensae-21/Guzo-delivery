package com.example.guzoexpress.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.guzoexpress.R
import com.example.guzoexpress.data.AuthOtpManager
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.model.AppStrings
import com.example.guzoexpress.model.CartItem
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelOrange
import com.example.guzoexpress.ui.theme.TextPrimaryDark
import com.example.guzoexpress.ui.theme.TextSecondaryDark
import kotlinx.coroutines.launch

@Composable
fun CheckoutScreen(
    cartItems: List<CartItem>,
    currentLanguage: AppLanguage,
    savedUserEmail: String = "",
    savedUserPhone: String = "",
    savedUserName: String = "",
    isUserLoggedIn: Boolean = false,
    onBackClick: () -> Unit = {},
    onSaveUserSession: (email: String, phone: String, name: String) -> Unit = { _, _, _ -> },
    onContinueToPayment: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Form Fields: Contact Info & Simple Delivery Address
    var fullName by remember { mutableStateOf(if (savedUserName.isNotBlank() && savedUserName != "GuzoExpress Customer") savedUserName else "Customer") }
    var email by remember { mutableStateOf(if (savedUserEmail.isNotBlank() && savedUserEmail != "guest@guzoexpress.com") savedUserEmail else "") }
    var phone by remember { mutableStateOf(if (savedUserPhone.isNotBlank() && savedUserPhone != "+251 91 123 4567") savedUserPhone else "+251 ") }
    var deliveryAddress by remember { mutableStateOf("Dilla University Main Campus • Near Ayele Degu Hotel") }

    // OTP Verification Card State
    var showOtpSection by remember { mutableStateOf(false) }
    var otpInput by remember { mutableStateOf("") }
    var currentGeneratedOtp by remember { mutableStateOf("") }
    var isLoadingOtp by remember { mutableStateOf(false) }
    var otpErrorMessage by remember { mutableStateOf<String?>(null) }

    val subtotal = cartItems.sumOf { it.menuItem.price * it.quantity }
    val deliveryFee = 50.0
    val total = subtotal + deliveryFee

    fun triggerSendOtp() {
        val targetEmail = if (email.isNotBlank()) email.trim() else "guest@guzoexpress.com"

        if (email.isBlank() && (phone.isBlank() || phone == "+251 ")) {
            Toast.makeText(
                context,
                if (currentLanguage == AppLanguage.AMHARIC) "እባክዎን ኢሜይል ወይም የስልክ ቁጥር ያስገቡ" else "Please enter your Email or Phone Number.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        isLoadingOtp = true
        otpErrorMessage = null
        currentGeneratedOtp = AuthOtpManager.generate6DigitOtp()

        scope.launch {
            AuthOtpManager.sendEmailOtpViaNodeJs(targetEmail, currentGeneratedOtp)
            isLoadingOtp = false
            showOtpSection = true
            val msg = if (currentLanguage == AppLanguage.AMHARIC)
                "የ 6 ዲጂት ማረጋገጫ ኮድ ተልኳል!"
            else
                "6-digit verification OTP sent!"
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
    }

    fun verifyOtpAndProceed() {
        if (otpInput.length < 6) {
            otpErrorMessage = if (currentLanguage == AppLanguage.AMHARIC) "እባክዎን ባለ 6 አሃዝ ኮድ ያስገቡ" else "Please enter full 6-digit code."
            return
        }

        val isValid = AuthOtpManager.verify6DigitCode(otpInput, currentGeneratedOtp)
        if (isValid) {
            val cleanEmail = if (email.isNotBlank()) email.trim() else "guest@guzoexpress.com"
            val cleanPhone = if (phone.isNotBlank() && phone != "+251 ") phone.trim() else "+251911234567"
            val cleanName = if (fullName.isNotBlank()) fullName.trim() else "Customer"

            onSaveUserSession(cleanEmail, cleanPhone, cleanName)
            Toast.makeText(
                context,
                if (currentLanguage == AppLanguage.AMHARIC) "ማረጋገጫው ተሳክቷል! መረጃዎ ተቀምጧል" else "Verification successful! Session saved.",
                Toast.LENGTH_SHORT
            ).show()
            onContinueToPayment(cleanName, cleanPhone, deliveryAddress)
        } else {
            otpErrorMessage = if (currentLanguage == AppLanguage.AMHARIC) "የተሳሳተ ኮድ! እባክዎን እንደገና ይሞክሩ" else "Invalid OTP code. Please check your inbox."
        }
    }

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
                text = AppStrings.checkoutTitle(currentLanguage),
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DarkBrown
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 1. DELIVERY ADDRESS INPUT CARD
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = "Map Icon",
                        tint = HotelOrange,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (currentLanguage == AppLanguage.AMHARIC) "የማድረሻ አድራሻ (Delivery Address)" else "Delivery Address",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkBrown
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = deliveryAddress,
                    onValueChange = { deliveryAddress = it },
                    label = { Text(if (currentLanguage == AppLanguage.AMHARIC) "የማድረሻ አድራሻ" else "Delivery Address Details", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = HotelOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = HotelOrange),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. CONTACT INFORMATION IN DIFFERENT INPUT BOXES (NAME, PHONE, EMAIL)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Contact Info Icon",
                            tint = HotelOrange,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (currentLanguage == AppLanguage.AMHARIC) "የእውቂያ መረጃ (Contact Information)" else "Contact Information",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkBrown
                        )
                    }

                    if (isUserLoggedIn) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFE8F5E9)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Verified",
                                    tint = Color(0xFF2E7D32),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (currentLanguage == AppLanguage.AMHARIC) "የተረጋገጠ" else "Verified User",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // BOX 1: FULL NAME INPUT BOX
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text(if (currentLanguage == AppLanguage.AMHARIC) "ሙሉ ስም (Full Name)" else "Full Name", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = HotelOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = HotelOrange),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // BOX 2: PHONE NUMBER INPUT BOX
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(AppStrings.phoneLabel(currentLanguage), fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null,
                            tint = HotelOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = HotelOrange),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // BOX 3: EMAIL ADDRESS INPUT BOX
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address / Gmail", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            tint = HotelOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = HotelOrange),
                    modifier = Modifier.fillMaxWidth()
                )

                // Inline OTP Input Field (Shows only when user is NOT logged in & triggered OTP)
                if (!isUserLoggedIn && showOtpSection) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFFF8E7),
                        border = BorderStroke(1.dp, HotelOrange)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (currentLanguage == AppLanguage.AMHARIC) "በኢሜይል/SMS የተላከውን ባለ 6 አሃዝ OTP ይክተቱ" else "Enter 6-Digit OTP sent to Gmail/SMS",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkBrown
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = otpInput,
                                onValueChange = { if (it.length <= 6) otpInput = it },
                                label = { Text("6-Digit OTP Code", fontSize = 11.sp) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = HotelOrange,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = HotelOrange),
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (otpErrorMessage != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = otpErrorMessage ?: "",
                                    fontSize = 11.sp,
                                    color = Color.Red
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. ORDER SUMMARY WITH FOOD IMAGES
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Fastfood,
                        contentDescription = "Food Summary Icon",
                        tint = HotelOrange,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (currentLanguage == AppLanguage.AMHARIC) "የትዕዛዝ ማጠቃለያ (Order Summary)" else "Order Summary",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkBrown
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                cartItems.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Food Image Thumbnail in Order Summary
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFFF8E7),
                            modifier = Modifier.size(46.dp)
                        ) {
                            if (!item.menuItem.imageUrl.isNull_or_blank()) {
                                AsyncImage(
                                    model = item.menuItem.imageUrl,
                                    contentDescription = item.menuItem.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = R.drawable.image1),
                                    contentDescription = item.menuItem.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.menuItem.getName(currentLanguage),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )
                            Text(
                                text = "${item.quantity}x • ${item.menuItem.price.toInt()} ETB",
                                fontSize = 12.sp,
                                color = TextSecondaryDark
                            )
                        }

                        Text(
                            text = "${(item.menuItem.price * item.quantity).toInt()} ETB",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = HotelOrange
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.total(currentLanguage),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = DarkBrown
                    )
                    Text(
                        text = "${total.toInt()} ETB",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = HotelOrange
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 4. CONTINUE TO PAYMENT BUTTON
        Button(
            onClick = {
                if (isUserLoggedIn) {
                    // Repeat User: Proceed straight to payment!
                    onContinueToPayment(fullName, phone, deliveryAddress)
                } else {
                    // First Time User at Checkout: Verification Flow
                    if (!showOtpSection) {
                        triggerSendOtp()
                    } else {
                        verifyOtpAndProceed()
                    }
                }
            },
            enabled = !isLoadingOtp,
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
            if (isLoadingOtp) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text(
                    text = if (isUserLoggedIn) {
                        if (currentLanguage == AppLanguage.AMHARIC) "ወደ ክፍያ ቀጥል (Continue to Payment)" else "Continue to Payment"
                    } else {
                        if (!showOtpSection) {
                            if (currentLanguage == AppLanguage.AMHARIC) "የ OTP ማረጋገጫ ኮድ ላክ" else "Send OTP & Continue"
                        } else {
                            if (currentLanguage == AppLanguage.AMHARIC) "ኮድ አረጋግጥ እና ወደ ክፍያ ቀጥል" else "Verify OTP & Pay"
                        }
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }
    }
}

// Extension function for String isNullOrBlank safely
private fun String?.isNull_or_blank(): Boolean {
    return this == null || this.trim().isEmpty()
}
