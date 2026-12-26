package com.example.guzoexpress.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.guzoexpress.R
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.model.AppStrings
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelGoldLight
import com.example.guzoexpress.ui.theme.HotelOrange
import com.example.guzoexpress.ui.theme.HotelRed
import com.example.guzoexpress.ui.theme.TextPrimaryDark
import com.example.guzoexpress.ui.theme.TextSecondaryDark

@Composable
fun ProfileScreen(
    currentLanguage: AppLanguage,
    userName: String = "GuzoExpress VIP Guest",
    userEmail: String = "guest@guzoexpress.com",
    userPhone: String = "+251 91 123 4567",
    onBackClick: () -> Unit = {},
    onLanguageToggle: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onSaveProfileDetails: (name: String, email: String, phone: String) -> Unit = { _, _, _ -> },
    onLogoutClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAccountDetailsPage by remember { mutableStateOf(false) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedGender by remember { mutableStateOf("Male") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            Toast.makeText(context, "Profile image updated successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    if (showAccountDetailsPage) {
        // DETAILED ACCOUNT DETAILS PAGE WITH FULL ATTRACTIVE STYLING
        AccountDetailsPage(
            currentLanguage = currentLanguage,
            userName = userName,
            userEmail = userEmail,
            userPhone = userPhone,
            selectedGender = selectedGender,
            selectedImageUri = selectedImageUri,
            onGenderSelected = { selectedGender = it },
            onBackClick = { showAccountDetailsPage = false },
            onUploadPhoto = { photoPickerLauncher.launch("image/*") },
            onLogoutClick = {
                onLogoutClick()
                showAccountDetailsPage = false
            },
            onSaveProfileDetails = { newName, newEmail, newPhone ->
                onSaveProfileDetails(newName, newEmail, newPhone)
                showAccountDetailsPage = false
            }
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // TOP HEADER ROW: Back Button & Registration Name (GuzoExpress text & Settings Icon Removed)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = HotelOrange,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = userName,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = DarkBrown
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 1. REGISTERED USER PROFILE HEADER CARD (CLICK TO GO TO ACCOUNT DETAILS PAGE)
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            border = BorderStroke(1.dp, Color(0xFFEAD9B4)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showAccountDetailsPage = true }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Profile Avatar Image with Upload Button
                Box {
                    Surface(
                        shape = CircleShape,
                        color = HotelGoldLight,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .size(76.dp)
                            .clickable { photoPickerLauncher.launch("image/*") }
                    ) {
                        if (selectedImageUri != null) {
                            AsyncImage(
                                model = selectedImageUri,
                                contentDescription = "Uploaded Profile Image",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.clip(CircleShape)
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.image1),
                                contentDescription = "Default Profile Image",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.clip(CircleShape)
                            )
                        }
                    }

                    Surface(
                        color = HotelOrange,
                        shape = CircleShape,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(26.dp)
                            .clickable { photoPickerLauncher.launch("image/*") }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Upload Profile Image",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = userName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimaryDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = userEmail,
                        fontSize = 12.sp,
                        color = TextSecondaryDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = userPhone,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = HotelOrange
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Open Account Details",
                    tint = HotelOrange,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 2. HORIZONTAL SIDE-BY-SIDE QUICK FEATURE CARDS (WALLET & MY ORDERS)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // WALLET CARD
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                border = BorderStroke(1.dp, Color(0xFFEAD9B4)),
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        Toast.makeText(context, "Guzo Wallet: ETB 1,250.00 Active Balance", Toast.LENGTH_SHORT).show()
                    }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = HotelOrange.copy(alpha = 0.12f),
                        shape = CircleShape,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = "Wallet",
                                tint = HotelOrange,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = if (currentLanguage == AppLanguage.AMHARIC) "ቦርሳ (Wallet)" else "Wallet",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimaryDark
                        )
                        Text(
                            text = "ETB 1,250.00",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = HotelOrange
                        )
                    }
                }
            }

            // MY ORDERS CARD
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                border = BorderStroke(1.dp, Color(0xFFEAD9B4)),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigateToOrders() }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = HotelOrange.copy(alpha = 0.12f),
                        shape = CircleShape,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.ShoppingBag,
                                contentDescription = "My Orders",
                                tint = HotelOrange,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = if (currentLanguage == AppLanguage.AMHARIC) "ትዕዛዞች" else "My Orders",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimaryDark
                        )
                        Text(
                            text = if (currentLanguage == AppLanguage.AMHARIC) "የትዕዛዝ ታሪክ" else "History & Status",
                            fontSize = 11.sp,
                            color = TextSecondaryDark
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 3. FEATURE OPTIONS CARD WITH CLEAN ICONS (HELP & ABOUT REMOVED)
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            border = BorderStroke(1.dp, Color(0xFFEAD9B4)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(8.dp)) {

                // 1. Payment Method
                ProfileOptionRow(
                    icon = Icons.Default.CreditCard,
                    title = if (currentLanguage == AppLanguage.AMHARIC) "የክፍያ መንገዶች" else "Payment Method",
                    subtitle = "Telebirr, CBE Birr, Chapa",
                    onClick = {
                        Toast.makeText(context, "Payment Method: Telebirr & CBE Birr", Toast.LENGTH_SHORT).show()
                    }
                )

                // 2. My Address
                ProfileOptionRow(
                    icon = Icons.Default.LocationOn,
                    title = if (currentLanguage == AppLanguage.AMHARIC) "የእኔ አድራሻዎች" else "My Address",
                    subtitle = "Room 304, Ayele Degu Hotel • Dilla Campus",
                    onClick = {
                        Toast.makeText(context, "Address: Room 304, Ayele Degu Hotel", Toast.LENGTH_SHORT).show()
                    }
                )

                // 3. My Favorite
                ProfileOptionRow(
                    icon = Icons.Default.Favorite,
                    title = if (currentLanguage == AppLanguage.AMHARIC) "የምወዳቸው ምግቦች" else "My Favorite",
                    subtitle = if (currentLanguage == AppLanguage.AMHARIC) "የተቀመጡ የምግብ ምርጫዎች" else "Saved favorite dishes",
                    onClick = onNavigateToFavorites
                )

                // 4. Language (With ON/OFF Switch on Bottom Navbar Icon List)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onLanguageToggle() }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = HotelOrange.copy(alpha = 0.12f),
                        shape = CircleShape,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = null,
                                tint = HotelOrange,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.languagePreference(currentLanguage),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                        Text(
                            text = if (currentLanguage == AppLanguage.ENGLISH) "ON: English (🇬🇧)" else "OFF: አማርኛ (🇪🇹)",
                            fontSize = 11.sp,
                            color = TextSecondaryDark
                        )
                    }

                    Switch(
                        checked = currentLanguage == AppLanguage.ENGLISH,
                        onCheckedChange = { onLanguageToggle() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = HotelOrange,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = DarkBrown
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // LOG OUT BUTTON
        Button(
            onClick = {
                onLogoutClick()
                Toast.makeText(
                    context,
                    if (currentLanguage == AppLanguage.AMHARIC) "ወደ መነሻ ገጽ ተመልሰዋል" else "Logged out successfully.",
                    Toast.LENGTH_SHORT
                ).show()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFF8E7),
                contentColor = DarkBrown
            ),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, HotelOrange),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = "Log Out",
                    tint = HotelOrange,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = AppStrings.logout(currentLanguage),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = DarkBrown
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// -----------------------------------------------------------------------------
// DETAILED ACCOUNT DETAILS PAGE (NAME, EMAIL, PHONE, GENDER, SAVE, DELETE & LOGOUT)
// -----------------------------------------------------------------------------
@Composable
fun AccountDetailsPage(
    currentLanguage: AppLanguage,
    userName: String,
    userEmail: String,
    userPhone: String,
    selectedGender: String,
    selectedImageUri: Uri?,
    onGenderSelected: (String) -> Unit,
    onBackClick: () -> Unit,
    onUploadPhoto: () -> Unit,
    onLogoutClick: () -> Unit,
    onSaveProfileDetails: (name: String, email: String, phone: String) -> Unit
) {
    val context = LocalContext.current
    var nameState by remember { mutableStateOf(userName) }
    var emailState by remember { mutableStateOf(userEmail) }
    var phoneState by remember { mutableStateOf(userPhone) }

    Column(
        modifier = Modifier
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
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // TOP HEADER ROW WITH BACK BUTTON & REGISTRATION NAME
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = HotelOrange,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (currentLanguage == AppLanguage.AMHARIC) "የመለያ ዝርዝር" else "Account Details",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DarkBrown
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // PROFILE AVATAR WITH UPLOAD BUTTON
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box {
                Surface(
                    shape = CircleShape,
                    color = HotelGoldLight,
                    shadowElevation = 6.dp,
                    border = BorderStroke(2.dp, HotelOrange),
                    modifier = Modifier
                        .size(96.dp)
                        .clickable { onUploadPhoto() }
                ) {
                    if (selectedImageUri != null) {
                        AsyncImage(
                            model = selectedImageUri,
                            contentDescription = "Uploaded Profile Image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.clip(CircleShape)
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.image1),
                            contentDescription = "Default Profile Image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.clip(CircleShape)
                        )
                    }
                }

                Surface(
                    color = HotelOrange,
                    shape = CircleShape,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(32.dp)
                        .clickable { onUploadPhoto() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Upload Profile Photo",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ATTRACTIVE CSS-STYLED ACCOUNT FIELDS CARD
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            border = BorderStroke(1.5.dp, Color(0xFFEAD9B4)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(22.dp)) {

                // 1. FULL NAME INPUT BOX
                Text(
                    text = if (currentLanguage == AppLanguage.AMHARIC) "ሙሉ ስም (Full Name)" else "Full Name",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimaryDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = nameState,
                    onValueChange = { nameState = it },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = HotelOrange)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HotelOrange,
                        unfocusedBorderColor = Color(0xFFEAD9B4),
                        focusedContainerColor = Color(0xFFFFFDF8),
                        unfocusedContainerColor = Color(0xFFFAF8F5)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 2. EMAIL ADDRESS INPUT BOX
                Text(
                    text = if (currentLanguage == AppLanguage.AMHARIC) "ኢሜይል አድራሻ (Email Address)" else "Email Address",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimaryDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = emailState,
                    onValueChange = { emailState = it },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = HotelOrange)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HotelOrange,
                        unfocusedBorderColor = Color(0xFFEAD9B4),
                        focusedContainerColor = Color(0xFFFFFDF8),
                        unfocusedContainerColor = Color(0xFFFAF8F5)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 3. PHONE NUMBER INPUT BOX
                Text(
                    text = if (currentLanguage == AppLanguage.AMHARIC) "ስልክ ቁጥር (Phone Number)" else "Phone Number",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimaryDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = phoneState,
                    onValueChange = { phoneState = it },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = HotelOrange)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HotelOrange,
                        unfocusedBorderColor = Color(0xFFEAD9B4),
                        focusedContainerColor = Color(0xFFFFFDF8),
                        unfocusedContainerColor = Color(0xFFFAF8F5)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 4. GENDER SELECTOR
                Text(
                    text = if (currentLanguage == AppLanguage.AMHARIC) "ጾታ (Gender)" else "Gender",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimaryDark
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val genderOptions = listOf("Male", "Female", "Other")
                    genderOptions.forEach { gender ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onGenderSelected(gender) }
                                .padding(vertical = 4.dp, horizontal = 6.dp)
                        ) {
                            RadioButton(
                                selected = selectedGender == gender,
                                onClick = { onGenderSelected(gender) },
                                colors = RadioButtonDefaults.colors(selectedColor = HotelOrange)
                            )
                            Icon(
                                imageVector = if (gender == "Female") Icons.Default.Female else Icons.Default.Male,
                                contentDescription = null,
                                tint = HotelOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = gender,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // CLICK TO SAVE PROFILE CHANGES BUTTON
        Button(
            onClick = {
                onSaveProfileDetails(nameState.trim(), emailState.trim(), phoneState.trim())
                Toast.makeText(
                    context,
                    if (currentLanguage == AppLanguage.AMHARIC) "የመለያ መረጃዎ በተሳካ ሁኔታ ተቀይሯል!" else "Profile updated successfully!",
                    Toast.LENGTH_SHORT
                ).show()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFC107),
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = if (currentLanguage == AppLanguage.AMHARIC) "ፕሮፋይል ይቀይሩ (Save Profile)" else "Save Profile Changes",
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // DELETE ACCOUNT BUTTON
        OutlinedButton(
            onClick = {
                Toast.makeText(
                    context,
                    if (currentLanguage == AppLanguage.AMHARIC) "የመለያ ማጥፋት ጥያቄ ተልኳል" else "Delete Account Request Sent.",
                    Toast.LENGTH_SHORT
                ).show()
            },
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color(0xFFFFEBEE),
                contentColor = HotelRed
            ),
            border = BorderStroke(1.5.dp, HotelRed),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Account",
                    tint = HotelRed,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (currentLanguage == AppLanguage.AMHARIC) "መለያ ያጥፉ (Delete Account)" else "Delete Account",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = HotelRed
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // LOG OUT BUTTON AT THE VERY LAST
        Button(
            onClick = {
                onLogoutClick()
                Toast.makeText(
                    context,
                    if (currentLanguage == AppLanguage.AMHARIC) "ወደ መነሻ ገጽ ተመልሰዋል" else "Logged out successfully.",
                    Toast.LENGTH_SHORT
                ).show()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = DarkBrown
            ),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, HotelOrange),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = "Log Out",
                    tint = HotelOrange,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = AppStrings.logout(currentLanguage),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = DarkBrown
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun ProfileOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = HotelOrange.copy(alpha = 0.12f),
            shape = CircleShape,
            modifier = Modifier.size(40.dp)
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

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryDark
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = TextSecondaryDark
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = TextSecondaryDark,
            modifier = Modifier.size(18.dp)
        )
    }
}
