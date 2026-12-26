package com.example.guzoexpress.ui.screens

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.accounts.AccountManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.guzoexpress.R
import com.example.guzoexpress.data.AuthOtpManager
import com.example.guzoexpress.data.AuthVerificationService
import com.example.guzoexpress.data.FirebaseEmailAuthRepository
import com.example.guzoexpress.data.FirebaseRepository
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelOrange
import com.example.guzoexpress.ui.theme.HotelRed
import com.example.guzoexpress.ui.theme.TextPrimaryDark
import com.example.guzoexpress.ui.theme.TextSecondaryDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.google.firebase.auth.PhoneAuthProvider

val YellowButtonBg = Color(0xFFFFC107)

@Composable
fun RegisterScreen(
    currentLanguage: AppLanguage,
    onLanguageToggle: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onRegisterSuccess: (email: String, phone: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Toggle between Email mode (default) and Phone mode
    var isPhoneMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var showEmailDropdown by remember { mutableStateOf(false) }

    // Native Google Account Picker Activity Result Launcher
    val accountPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val selectedAccount = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
            if (!selectedAccount.isNullOrBlank()) {
                email = selectedAccount.trim()
                showEmailDropdown = false
            }
        }
    }

    fun launchNativeGoogleAccountPicker() {
        try {
            val intent = AccountManager.newChooseAccountIntent(
                null,
                null,
                arrayOf("com.google"),
                true,
                null,
                null,
                null,
                null
            )
            accountPickerLauncher.launch(intent)
        } catch (e: Exception) {
            Log.e("RegisterScreen", "Could not launch native AccountPicker", e)
            showEmailDropdown = true
        }
    }
    var phoneNumber by remember { mutableStateOf("+251 ") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var otpErrorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    // Unified 6-Digit OTP State, Expiration & Resend Cooldown
    var showOtpSection by remember { mutableStateOf(false) }
    var isEmailVerificationPending by remember { mutableStateOf(false) }
    var isEmailOtpPending by remember { mutableStateOf(false) }
    var phoneVerificationId by remember { mutableStateOf("") }
    var phoneResendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var otpTimestamp by remember { mutableLongStateOf(0L) }
    var resendTimer by remember { mutableIntStateOf(60) }
    var isTimerRunning by remember { mutableStateOf(false) }

    val otpDigits = remember { mutableStateListOf("", "", "", "", "", "") }
    val focusRequesters = remember { List(6) { FocusRequester() } }

    // 60-Second Resend Cooldown Countdown Timer
    LaunchedEffect(isTimerRunning, resendTimer) {
        if (isTimerRunning && resendTimer > 0) {
            delay(1000L)
            resendTimer -= 1
        } else if (resendTimer == 0) {
            isTimerRunning = false
        }
    }

    fun performContinue() {
        if (isLoading) return
        if (isPhoneMode) {
            if (phoneNumber.isBlank() || phoneNumber == "+251 ") {
                errorMessage = if (currentLanguage == AppLanguage.AMHARIC) "እባክዎን የኢትዮጵያ ስልክ ቁጥርዎን ያስገቡ" else "Please enter your phone number."
                return
            }
        } else {
            if (email.isBlank() || !email.contains("@")) {
                errorMessage = if (currentLanguage == AppLanguage.AMHARIC) "እባክዎን ትክክለኛ ኢሜይል ያስገቡ" else "Please enter a valid email address."
                return
            }
        }

        errorMessage = null
        otpErrorMessage = null
        isLoading = true

        for (i in 0 until 6) {
            otpDigits[i] = ""
        }

        if (isPhoneMode) {
            val activity = context as? Activity
            if (activity == null) {
                isLoading = false
                errorMessage = "Phone verification requires an Android activity."
                return
            }
            val onPhoneCodeSent: (String, PhoneAuthProvider.ForceResendingToken) -> Unit = { id, token ->
                phoneVerificationId = id
                phoneResendToken = token
                otpTimestamp = System.currentTimeMillis()
                isEmailVerificationPending = false
                showOtpSection = true
                isLoading = false
                resendTimer = 60
                isTimerRunning = true
            }
            AuthOtpManager.sendPhoneOtpViaFirebase(
                activity = activity,
                phoneNumber = phoneNumber,
                onCodeSent = onPhoneCodeSent,
                onError = { message ->
                    isLoading = false
                    errorMessage = message
                }
            )
        } else {
            val targetEmail = email.trim()
            scope.launch {
                val result = AuthVerificationService.sendEmailOtpApi(targetEmail)
                result.fold(
                    onSuccess = { message ->
                        isEmailOtpPending = true
                        isEmailVerificationPending = false
                        otpTimestamp = System.currentTimeMillis()
                        showOtpSection = true
                        resendTimer = 60
                        isTimerRunning = true
                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    },
                    onFailure = { error ->
                        Log.e("RegisterScreen", "Email OTP send failed", error)
                        errorMessage = error.localizedMessage ?: "Could not send the verification code."
                    }
                )
                isLoading = false
            }
        }
    }

    fun performResendOtp() {
        if (isLoading || isTimerRunning) return
        otpErrorMessage = null
        isLoading = true

        if (isEmailOtpPending) {
            val targetEmail = email.trim()
            scope.launch {
                val result = AuthVerificationService.sendEmailOtpApi(targetEmail)
                result.fold(
                    onSuccess = { message ->
                        otpTimestamp = System.currentTimeMillis()
                        resendTimer = 60
                        isTimerRunning = true
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    },
                    onFailure = { error ->
                        Log.e("RegisterScreen", "Email OTP resend failed", error)
                        otpErrorMessage = error.localizedMessage ?: "Could not resend verification code."
                    }
                )
                isLoading = false
            }
        } else if (isEmailVerificationPending) {
            scope.launch {
                try {
                    FirebaseEmailAuthRepository.sendVerificationEmail()
                    otpTimestamp = System.currentTimeMillis()
                    resendTimer = 60
                    isTimerRunning = true
                    Toast.makeText(context, "Verification email sent to ${email.trim()}.", Toast.LENGTH_SHORT).show()
                } catch (error: Exception) {
                    Log.e("RegisterScreen", "Firebase verification email resend failed", error)
                    otpErrorMessage = error.localizedMessage ?: error.message ?: "Could not resend the verification email."
                } finally {
                    isLoading = false
                }
            }
        } else {
            val activity = context as? Activity
            if (activity == null) {
                isLoading = false
                otpErrorMessage = "Phone verification requires an Android activity."
                return
            }
            for (i in 0 until 6) otpDigits[i] = ""
            AuthOtpManager.sendPhoneOtpViaFirebase(
                activity = activity,
                phoneNumber = phoneNumber,
                resendToken = phoneResendToken,
                onCodeSent = { id, token ->
                    phoneVerificationId = id
                    phoneResendToken = token
                    otpTimestamp = System.currentTimeMillis()
                    resendTimer = 60
                    isTimerRunning = true
                    isLoading = false
                },
                onError = { message ->
                    otpErrorMessage = message
                    isLoading = false
                }
            )
        }
    }

    fun verifyOtpAndComplete() {
        if (isLoading || isEmailVerificationPending) return
        val userEnteredCode = otpDigits.joinToString("")
        if (userEnteredCode.length < 6) return

        otpErrorMessage = null

        // Validate 5-minute expiration time (300,000 milliseconds)
        val currentTime = System.currentTimeMillis()
        if (otpTimestamp > 0 && (currentTime - otpTimestamp > 5 * 60 * 1000)) {
            otpErrorMessage = if (currentLanguage == AppLanguage.AMHARIC)
                "የማረጋገጫ ኮዱ ጊዜው አልፎታል። እባክዎን አዲስ ኮድ ለመላክ 'ኮድ እንደገና ላክ' የሚለውን ይጫኑ።"
            else
                "Verification code has expired (valid for 5 mins). Please click 'Resend Code'."
            return
        }

        isLoading = true

        scope.launch {
            if (isEmailOtpPending) {
                val result = AuthVerificationService.verifyEmailOtpApi(email.trim(), userEnteredCode)
                result.fold(
                    onSuccess = {
                        try {
                            // Firebase Account Creation & Profile Save Integration
                            try {
                                FirebaseEmailAuthRepository.createAccount(email.trim(), "GuzoExpressPass123!")
                            } catch (e: Exception) {
                                Log.d("RegisterScreen", "Firebase email account exists or info: ${e.message}")
                            }
                            val userId = email.trim().replace(".", "_")
                            val userName = email.trim().substringBefore("@").replaceFirstChar { it.uppercase() }
                            FirebaseRepository.saveUserProfile(userId, userName, email.trim(), phoneNumber.trim())

                            isLoading = false
                            Toast.makeText(
                                context,
                                if (currentLanguage == AppLanguage.AMHARIC) "ማረጋገጫው ተሳክቷል! እንኳን ወደ አየለጎ ደሊቨሪ በደህና መጡ!" else "Verification successful! Welcome to AyeleGo Delivery!",
                                Toast.LENGTH_SHORT
                            ).show()
                            onRegisterSuccess(email.trim(), phoneNumber.trim())
                        } catch (e: Exception) {
                            isLoading = false
                            Log.e("RegisterScreen", "Firebase post-verification setup error", e)
                            onRegisterSuccess(email.trim(), phoneNumber.trim())
                        }
                    },
                    onFailure = { error ->
                        isLoading = false
                        Log.e("RegisterScreen", "Email OTP verification failed", error)
                        otpErrorMessage = error.localizedMessage ?: error.message ?: "Invalid verification code."
                    }
                )
            } else if (phoneVerificationId.isNotBlank()) {
                try {
                    val user = AuthOtpManager.verifyPhoneOtp(phoneVerificationId, userEnteredCode)
                    val phoneStr = user.phoneNumber ?: phoneNumber.trim()
                    val userId = phoneStr.replace("+", "").replace(" ", "")
                    val userName = "Customer (${phoneStr.takeLast(4)})"
                    FirebaseRepository.saveUserProfile(userId, userName, user.email.orEmpty(), phoneStr)

                    isLoading = false
                    Toast.makeText(
                        context,
                        if (currentLanguage == AppLanguage.AMHARIC) "ማረጋገጫው ተሳክቷል! እንኳን ወደ አየለጎ ደሊቨሪ በደህና መጡ!" else "Verification successful! Welcome to AyeleGo Delivery!",
                        Toast.LENGTH_SHORT
                    ).show()
                    onRegisterSuccess(user.email.orEmpty(), phoneStr)
                } catch (error: Exception) {
                    isLoading = false
                    Log.e("RegisterScreen", "Firebase phone OTP verification failed", error)
                    otpErrorMessage = error.localizedMessage ?: error.message ?: "Invalid verification code."
                }
            } else {
                isLoading = false
                otpErrorMessage = "Verification session invalid. Please retry."
            }
        }
    }

    fun checkEmailVerification() {
        if (isLoading) return
        isLoading = true
        otpErrorMessage = null
        scope.launch {
            try {
                if (FirebaseEmailAuthRepository.reloadAndIsEmailVerified()) {
                    onRegisterSuccess(email.trim(), phoneNumber.trim())
                } else {
                    otpErrorMessage = "Email is not verified yet. Open the link in your inbox, then try again."
                }
            } catch (error: Exception) {
                Log.e("RegisterScreen", "Firebase email verification status check failed", error)
                otpErrorMessage = error.localizedMessage ?: error.message ?: "Could not check email verification."
            } finally {
                isLoading = false
            }
        }
    }

    // Light Yellow Background Gradient
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFFDF5),
                        Color(0xFFFFF8E7),
                        Color(0xFFFFF0C2)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Full Banner Logo Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color.White)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "GuzoExpress Banner Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )

                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .padding(top = 36.dp, start = 16.dp)
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.9f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back Icon",
                        tint = HotelOrange,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (currentLanguage == AppLanguage.AMHARIC) "ተመዝገቡ ወይም ይግቡ" else "Sign Up or Login",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = DarkBrown,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            // FORM CARD CONTAINER
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFEAD9B4)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(22.dp)) {

                    if (!showOtpSection) {
                        // STEP 1: PHONE / EMAIL INPUT FORM
                        Text(
                            text = if (isPhoneMode)
                                if (currentLanguage == AppLanguage.AMHARIC) "የስልክ ቁጥር ያስገቡ" else "Enter Phone Number"
                            else
                                if (currentLanguage == AppLanguage.AMHARIC) "ኢሜይል አድራሻ ያስገቡ" else "Enter Email Address",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimaryDark
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        if (errorMessage != null) {
                            Surface(
                                color = Color(0xFFFFEBEE),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                            ) {
                                Text(
                                    text = errorMessage!!,
                                    color = HotelRed,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        if (isPhoneMode) {
                            OutlinedTextField(
                                value = phoneNumber,
                                onValueChange = { phoneNumber = it },
                                label = { Text(if (currentLanguage == AppLanguage.AMHARIC) "ስልክ ቁጥር (+251)" else "Phone Number (+251)") },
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
                                enabled = !isLoading,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = HotelOrange,
                                    unfocusedBorderColor = Color(0xFFEAD9B4)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text(if (currentLanguage == AppLanguage.AMHARIC) "ኢሜይል አድራሻ ያስገቡ" else "Insert Email Address") },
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
                                enabled = !isLoading,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = HotelOrange,
                                    unfocusedBorderColor = Color(0xFFEAD9B4)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { launchNativeGoogleAccountPicker() }
                                    .onFocusChanged { focusState ->
                                        if (focusState.isFocused && email.isBlank()) {
                                            launchNativeGoogleAccountPicker()
                                        }
                                    }
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // CONTINUE BUTTON WITH LOADING INDICATOR
                        Button(
                            onClick = { performContinue() },
                            enabled = !isLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = YellowButtonBg,
                                contentColor = Color.Black,
                                disabledContainerColor = YellowButtonBg.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.Black,
                                    strokeWidth = 2.5.dp
                                )
                            } else {
                                Text(
                                    text = if (currentLanguage == AppLanguage.AMHARIC) "ቀጥል" else "Continue",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.Black
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = Color.LightGray.copy(alpha = 0.6f)
                            )
                            Text(
                                text = if (currentLanguage == AppLanguage.AMHARIC) " ወይም " else " Or ",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondaryDark
                            )
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = Color.LightGray.copy(alpha = 0.6f)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedButton(
                            onClick = { isPhoneMode = !isPhoneMode },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, HotelOrange),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = HotelOrange
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (isPhoneMode) Icons.Default.Email else Icons.Default.Phone,
                                    contentDescription = null,
                                    tint = HotelOrange,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (isPhoneMode)
                                        if (currentLanguage == AppLanguage.AMHARIC) "በኢሜይል ይቀጥሉ" else "Continue with Email"
                                    else
                                        if (currentLanguage == AppLanguage.AMHARIC) "በስልክ ቁጥር ይቀጥሉ (+251)" else "Continue with Phone Number (+251)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HotelOrange
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = if (currentLanguage == AppLanguage.AMHARIC)
                                "የማረጋገጫ ኮድ በ Gmail እንልካለን።"
                            else
                                if (isPhoneMode) "We'll send an SMS verification code to your phone."
                                else "We'll send a verification link to your email inbox.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondaryDark,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        if (isEmailVerificationPending) {
                            Text(
                                text = if (currentLanguage == AppLanguage.AMHARIC) "ኢሜይልዎን ያረጋግጡ" else "Verify your email",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                color = DarkBrown,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Open the verification link sent to ${email.trim()}, then return here and tap “I've verified my email”.",
                                fontSize = 13.sp,
                                color = TextSecondaryDark,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            if (otpErrorMessage != null) {
                                Surface(
                                    color = Color(0xFFFFEBEE),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                ) {
                                    Text(
                                        text = otpErrorMessage!!,
                                        color = HotelRed,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(10.dp),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { performResendOtp() },
                                enabled = !isLoading && !isTimerRunning,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (isTimerRunning) "Resend available in 00:${String.format("%02d", resendTimer)}"
                                    else "Resend verification email"
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = { checkEmailVerification() },
                                enabled = !isLoading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = Color.White,
                                        strokeWidth = 2.5.dp
                                    )
                                } else {
                                    Text("I've verified my email — Continue")
                                }
                            }
                        } else {
                        // STEP 2: PHONE 6-DIGIT VERIFICATION CODE SECTION
                        Text(
                            text = if (currentLanguage == AppLanguage.AMHARIC) "ባለ 6-አሃዝ ማረጋገጫ ኮድ ያስገቡ" else "Enter 6-Digit Verification Code",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = DarkBrown,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (currentLanguage == AppLanguage.AMHARIC)
                                if (isPhoneMode) "ወደ $phoneNumber የተላከውን ኮድ ያስገቡ"
                                else "ወደ ኢሜይልዎ (${email.ifBlank { "Gmail" }}) የተላከውን ኮድ ያስገቡ"
                            else
                                if (isPhoneMode) "Enter the verification code sent by SMS to $phoneNumber."
                                else "Enter the 6-digit verification code sent to your email (${email.ifBlank { "inbox" }}).",
                            fontSize = 12.sp,
                            color = TextSecondaryDark,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // ERROR MESSAGE BANNER
                        if (otpErrorMessage != null) {
                            Surface(
                                color = Color(0xFFFFEBEE),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                            ) {
                                Text(
                                    text = otpErrorMessage!!,
                                    color = HotelRed,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(10.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Auto focus first box when section opens
                        LaunchedEffect(showOtpSection) {
                            if (showOtpSection) {
                                focusRequesters[0].requestFocus()
                            }
                        }

                        // 6 INDIVIDUAL OTP DIGIT BOXES
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (i in 0 until 6) {
                                OtpDigitBox(
                                    value = otpDigits[i],
                                    onValueChange = { input ->
                                        if (isLoading) return@OtpDigitBox
                                        val digitsOnly = input.filter { it.isDigit() }
                                        if (digitsOnly.length > 1) {
                                            val startIndex = if (digitsOnly.length >= 6) 0 else i
                                            for (j in 0 until minOf(6 - startIndex, digitsOnly.length)) {
                                                otpDigits[startIndex + j] = digitsOnly[j].toString()
                                            }
                                            val targetIndex = minOf(5, startIndex + digitsOnly.length - 1)
                                            focusRequesters[targetIndex].requestFocus()

                                            if (otpDigits.joinToString("").length == 6) {
                                                verifyOtpAndComplete()
                                            }
                                        } else if (digitsOnly.length == 1) {
                                            otpDigits[i] = digitsOnly
                                            if (i < 5) {
                                                focusRequesters[i + 1].requestFocus()
                                            }
                                            if (otpDigits.joinToString("").length == 6) {
                                                verifyOtpAndComplete()
                                            }
                                        } else if (input.isEmpty()) {
                                            otpDigits[i] = ""
                                            if (i > 0) {
                                                focusRequesters[i - 1].requestFocus()
                                            }
                                        }
                                    },
                                    onBackspace = {
                                        if (isLoading) return@OtpDigitBox
                                        if (otpDigits[i].isEmpty() && i > 0) {
                                            otpDigits[i - 1] = ""
                                            focusRequesters[i - 1].requestFocus()
                                        } else if (otpDigits[i].isNotEmpty()) {
                                            otpDigits[i] = ""
                                            if (i > 0) {
                                                focusRequesters[i - 1].requestFocus()
                                            }
                                        }
                                    },
                                    focusRequester = focusRequesters[i]
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // RESEND OTP & COOLDOWN TIMER
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (currentLanguage == AppLanguage.AMHARIC) "ኮድ አልደረሰዎትም? " else "Didn't receive code? ",
                                fontSize = 12.sp,
                                color = TextSecondaryDark
                            )
                            if (isTimerRunning && resendTimer > 0) {
                                Text(
                                    text = "Resend in 00:${String.format("%02d", resendTimer)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray
                                )
                            } else {
                                Text(
                                    text = if (currentLanguage == AppLanguage.AMHARIC) "ኮድ እንደገና ላክ (Resend Code)" else "Resend Code",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HotelOrange,
                                    modifier = Modifier.clickable { performResendOtp() }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        val isOtpComplete = otpDigits.joinToString("").length == 6

                        // VERIFY & COMPLETE BUTTON WITH LOADING STATE
                        Button(
                            onClick = { verifyOtpAndComplete() },
                            enabled = isOtpComplete && !isLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = YellowButtonBg,
                                contentColor = Color.Black,
                                disabledContainerColor = YellowButtonBg.copy(alpha = 0.5f),
                                disabledContentColor = Color.DarkGray.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.Black,
                                    strokeWidth = 2.5.dp
                                )
                            } else {
                                Text(
                                    text = if (currentLanguage == AppLanguage.AMHARIC) "አረጋግጥ እና ጨርስ (Verify & Complete)" else "Verify & Complete",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isOtpComplete) Color.Black else Color.DarkGray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // CHANGE EMAIL / PHONE NUMBER LINK
                        Text(
                            text = if (currentLanguage == AppLanguage.AMHARIC) "ኢሜይል ወይም ስልክ ለመቀየር" else "Change Email / Phone Number",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = HotelOrange,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (!isLoading) {
                                        if (isEmailVerificationPending) {
                                            FirebaseEmailAuthRepository.signOut()
                                            isEmailVerificationPending = false
                                        }
                                        showOtpSection = false
                                        otpErrorMessage = null
                                    }
                                }
                                .padding(vertical = 6.dp)
                        )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun OtpDigitBox(
    value: String,
    onValueChange: (String) -> Unit,
    onBackspace: () -> Unit,
    focusRequester: FocusRequester
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = DarkBrown
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = HotelOrange.copy(alpha = 0.85f),
            unfocusedBorderColor = Color(0xFFE5DAC9).copy(alpha = 0.7f),
            focusedContainerColor = Color(0xFFFFFDF8),
            unfocusedContainerColor = Color(0xFFFAF8F5),
            cursorColor = HotelOrange,
            focusedTextColor = DarkBrown,
            unfocusedTextColor = DarkBrown
        ),
        modifier = Modifier
            .size(44.dp, 50.dp)
            .focusRequester(focusRequester)
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown && keyEvent.key == Key.Backspace) {
                    onBackspace()
                    true
                } else {
                    false
                }
            }
    )
}
