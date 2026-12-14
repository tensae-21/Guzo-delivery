package com.example.guzoexpress.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.model.CartItem
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelOrange
import com.example.guzoexpress.ui.theme.TextPrimaryDark
import com.example.guzoexpress.ui.theme.TextSecondaryDark
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

private val ChapaGreen = Color(0xFF00B074)
private val ChapaMintBg = Color(0xFFE8F8F2)
private val PaymentGradientBg = Brush.verticalGradient(
    colors = listOf(Color(0xFFFFFBF5), Color(0xFFF6F7F9))
)
private val SoftOrangeBadge = Color(0xFFFFF1E0)
private val EthiopianPhonePattern = Regex("^\\+251[79]\\d{8}$")

data class ChapaInitResponse(
    val checkoutUrl: String,
    val txRef: String
)

data class ChapaVerifyResponse(
    val verified: Boolean,
    val status: String,
    val message: String? = null
)

interface ChapaPaymentBackend {
    suspend fun initializeHostedCheckout(
        txRef: String,
        amountETB: Double,
        fullName: String,
        primaryPhone: String,
        address: DeliveryAddressDetails,
        items: List<CartItem>
    ): Result<ChapaInitResponse>

    suspend fun verifyTransaction(txRef: String): Result<ChapaVerifyResponse>
}

class DefaultChapaPaymentBackend(
    private val baseUrl: String = "https://your-backend-domain.com"
) : ChapaPaymentBackend {

    override suspend fun initializeHostedCheckout(
        txRef: String,
        amountETB: Double,
        fullName: String,
        primaryPhone: String,
        address: DeliveryAddressDetails,
        items: List<CartItem>
    ): Result<ChapaInitResponse> = withContext(Dispatchers.IO) {
        runCatching {
            // Connect to your backend POST $baseUrl/api/payments/chapa/initialize
            // Keep your Chapa secret key strictly on your backend server.
            error("Configure backend endpoint at $baseUrl/api/payments/chapa/initialize before live payments.")
        }
    }

    override suspend fun verifyTransaction(txRef: String): Result<ChapaVerifyResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                // Connect to your backend GET $baseUrl/api/payments/chapa/verify/$txRef
                ChapaVerifyResponse(
                    verified = false,
                    status = "PENDING",
                    message = "Backend verification endpoint not configured yet."
                )
            }
        }
}

private enum class PaymentExecutionState {
    IDLE,
    INITIALIZING,
    AWAITING_VERIFICATION,
    FAILED
}

@Composable
fun ChapaPaymentScreen(
    cartItems: List<CartItem>,
    deliveryAddress: DeliveryAddressDetails = DeliveryAddressDetails(),
    deliveryOption: String = "Standard",
    pricing: CheckoutPricing,
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    initialFullName: String = "",
    initialPrimaryPhone: String = "",
    paymentBackend: ChapaPaymentBackend = remember { DefaultChapaPaymentBackend() },
    onBackClick: () -> Unit = {},
    onChangeAddressClick: () -> Unit = {},
    onAddCardClick: () -> Unit = {},
    onPaymentVerified: (
        txRef: String,
        fullName: String,
        primaryPhone: String
    ) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var fullName by remember { mutableStateOf(initialFullName) }
    var primaryPhone by remember {
        mutableStateOf(if (initialPrimaryPhone.isNotBlank()) initialPrimaryPhone else "+251")
    }

    var txRef by remember {
        mutableStateOf("GZO-${UUID.randomUUID().toString().replace("-", "").take(12).uppercase()}")
    }
    var stepState by remember { mutableStateOf(PaymentExecutionState.IDLE) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val isBusy = stepState == PaymentExecutionState.INITIALIZING ||
            stepState == PaymentExecutionState.AWAITING_VERIFICATION

    fun validateCustomerAndOrder(): String? {
        if (fullName.trim().length < 2) {
            return "Please enter your full name."
        }
        val primary = primaryPhone.trim()
        if (!EthiopianPhonePattern.matches(primary)) {
            return "Phone number must use +251 format (+2519XXXXXXXX or +2517XXXXXXXX)."
        }
        if (cartItems.isEmpty() || pricing.finalTotal <= 0.0) {
            return "Cart is empty or order total is invalid."
        }
        return null
    }

    fun initiateHostedCheckoutAndVerify() {
        if (isBusy) return

        val validationError = validateCustomerAndOrder()
        if (validationError != null) {
            errorMessage = validationError
            stepState = PaymentExecutionState.FAILED
            return
        }

        errorMessage = null
        stepState = PaymentExecutionState.INITIALIZING

        scope.launch {
            val initResult = paymentBackend.initializeHostedCheckout(
                txRef = txRef,
                amountETB = pricing.finalTotal,
                fullName = fullName.trim(),
                primaryPhone = primaryPhone.trim(),
                address = deliveryAddress,
                items = cartItems
            )

            initResult.onSuccess { initData ->
                val activeRef = initData.txRef.ifBlank { txRef }
                txRef = activeRef

                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(initData.checkoutUrl)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)

                stepState = PaymentExecutionState.AWAITING_VERIFICATION

                val verifyResult = paymentBackend.verifyTransaction(activeRef)
                verifyResult.onSuccess { verifyData ->
                    if (verifyData.verified && verifyData.status.equals("SUCCESS", ignoreCase = true)) {
                        stepState = PaymentExecutionState.IDLE
                        onPaymentVerified(
                            activeRef,
                            fullName.trim(),
                            primaryPhone.trim()
                        )
                    } else {
                        stepState = PaymentExecutionState.FAILED
                        errorMessage = verifyData.message
                            ?: "Payment was not verified as successful. Order was not confirmed."
                        txRef = "GZO-${UUID.randomUUID().toString().replace("-", "").take(12).uppercase()}"
                    }
                }.onFailure { err ->
                    stepState = PaymentExecutionState.FAILED
                    errorMessage = err.message ?: "Unable to verify payment with backend. Please retry."
                }
            }.onFailure { err ->
                stepState = PaymentExecutionState.FAILED
                errorMessage = err.message ?: "Failed to start Chapa checkout. Please try again."
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PaymentGradientBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // TOP HEADER
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    IconButton(onClick = onBackClick, enabled = !isBusy) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = HotelOrange
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                ChapaIconBox(icon = Icons.Default.Payment)

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = if (currentLanguage == AppLanguage.AMHARIC) "የቻፓ ክፍያ" else "Chapa Payment",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = DarkBrown
                    )
                    Text(
                        text = "Enter payer details & continue to Chapa",
                        fontSize = 11.sp,
                        color = TextSecondaryDark
                    )
                }
            }

            // 1. ADD CARD SECTION (WITH ICON + FULL NAME & PHONE SIDE BY SIDE)
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isBusy) { onAddCardClick() },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ChapaIconBox(
                                icon = Icons.Default.AddCard,
                                tint = HotelOrange,
                                bg = SoftOrangeBadge
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (currentLanguage == AppLanguage.AMHARIC) "ካርድ ያክሉ" else "Add Card",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DarkBrown
                                )
                                Text(
                                    text = "Payer name & phone for Chapa checkout",
                                    fontSize = 11.sp,
                                    color = TextSecondaryDark
                                )
                            }
                        }

                        Surface(
                            color = SoftOrangeBadge,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CreditCard,
                                    contentDescription = "Add Card",
                                    tint = HotelOrange,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Add Card",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HotelOrange
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // FULL NAME (LEFT) & PHONE NUMBER (RIGHT) SIDE BY SIDE
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                if (errorMessage != null) errorMessage = null
                            },
                            label = { Text("Full Name *") },
                            leadingIcon = {
                                Icon(Icons.Default.Person, contentDescription = null, tint = HotelOrange)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HotelOrange,
                                focusedLabelColor = HotelOrange,
                                unfocusedBorderColor = Color(0xFFE6E6E6)
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = primaryPhone,
                            onValueChange = {
                                primaryPhone = it
                                if (errorMessage != null) errorMessage = null
                            },
                            label = { Text("Phone (+251...) *") },
                            placeholder = { Text("+251911223344") },
                            leadingIcon = {
                                Icon(Icons.Default.Phone, contentDescription = null, tint = HotelOrange)
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HotelOrange,
                                focusedLabelColor = HotelOrange,
                                unfocusedBorderColor = Color(0xFFE6E6E6)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. ORDER PAYMENT SUMMARY CARD
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ChapaIconBox(
                            icon = Icons.Default.ReceiptLong,
                            tint = HotelOrange,
                            bg = SoftOrangeBadge
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Order Payment Summary",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkBrown
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    PriceRow(title = "Order Subtotal", amount = pricing.subtotal, icon = Icons.Default.ShoppingCart)
                    PriceRow(title = "Delivery Fee ($deliveryOption)", amount = pricing.deliveryFee, icon = Icons.Default.AccountBalanceWallet)
                    PriceRow(title = "Service Tax (5%)", amount = pricing.taxAmount, icon = Icons.Default.ReceiptLong)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF0F0F0))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Final Amount to Pay", fontSize = 15.sp, fontWeight = FontWeight.Black, color = DarkBrown)
                        Text("${pricing.finalTotal.toInt()} ETB", fontSize = 18.sp, fontWeight = FontWeight.Black, color = HotelOrange)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. CHAPA HOSTED CHECKOUT CARD
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.5.dp, ChapaGreen),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = ChapaGreen,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Chapa Hosted Checkout",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DarkBrown
                            )
                        }

                        Surface(
                            color = ChapaMintBg,
                            shape = CircleShape
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Secure",
                                tint = ChapaGreen,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Complete your payment securely on Chapa's hosted checkout page. Available payment options depend on your merchant Chapa settings.",
                        fontSize = 12.sp,
                        color = TextSecondaryDark
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = ChapaGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Payment Amount: ${pricing.finalTotal.toInt()} ETB",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            tint = TextSecondaryDark,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Transaction Reference: $txRef",
                            fontSize = 12.sp,
                            color = TextSecondaryDark
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { initiateHostedCheckoutAndVerify() },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChapaGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (stepState == PaymentExecutionState.AWAITING_VERIFICATION) {
                                    "Verifying Payment..."
                                } else {
                                    "Starting Chapa..."
                                },
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Payment,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Continue to Chapa (${pricing.finalTotal.toInt()} ETB)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (stepState == PaymentExecutionState.FAILED && errorMessage != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = Color(0xFFFFEBEE),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = errorMessage!!,
                                    color = Color(0xFFB71C1C),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { initiateHostedCheckoutAndVerify() }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null,
                                        tint = Color(0xFFB71C1C),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Retry Payment",
                                        color = Color(0xFFB71C1C),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun ChapaIconBox(
    icon: ImageVector,
    tint: Color = ChapaGreen,
    bg: Color = ChapaMintBg
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.size(36.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}