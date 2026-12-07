package com.example.guzoexpress.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guzoexpress.R
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.model.AppStrings
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelGoldLight
import com.example.guzoexpress.ui.theme.HotelOrange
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
    onLogoutClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // TOP HEADER ROW: Back Icon, AyeleGO Logo (Left) and Settings Icon (Right)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = HotelOrange,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "GuzoExpress",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = HotelOrange,
                    letterSpacing = 0.5.sp
                )
            }

            IconButton(
                onClick = {
                    Toast.makeText(context, "Settings Opened", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings Icon",
                    tint = DarkBrown,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 1. REGISTERED USER PROFILE CARD (SAVED NAME, EMAIL, PHONE NUMBER)
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Profile Avatar Image
                Box {
                    Surface(
                        shape = CircleShape,
                        color = HotelGoldLight,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(72.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.image1),
                            contentDescription = "Profile Image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.clip(CircleShape)
                        )
                    }

                    Surface(
                        color = HotelOrange,
                        shape = CircleShape,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Profile",
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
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
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 2. ACCOUNT & APP OPTIONS CARD (ALL WITH ICONS)
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(8.dp)) {

                // 1. My Address
                ProfileOptionRow(
                    icon = Icons.Default.LocationOn,
                    title = if (currentLanguage == AppLanguage.AMHARIC) "የእኔ አድራሻዎች" else "My Address",
                    subtitle = "Room 304, Ayele Degu Hotel • Dilla Campus",
                    onClick = {
                        Toast.makeText(context, "Address: Room 304, Ayele Degu Hotel", Toast.LENGTH_SHORT).show()
                    }
                )

                // 2. Payment Method
                ProfileOptionRow(
                    icon = Icons.Default.CreditCard,
                    title = if (currentLanguage == AppLanguage.AMHARIC) "የክፍያ መንገዶች" else "Payment Method",
                    subtitle = "Telebirr, CBE Birr, Cash on Delivery",
                    onClick = {
                        Toast.makeText(context, "Payment Method: Telebirr & CBE Birr", Toast.LENGTH_SHORT).show()
                    }
                )

                // 3. My Favorite
                ProfileOptionRow(
                    icon = Icons.Default.Favorite,
                    title = if (currentLanguage == AppLanguage.AMHARIC) "የምወዳቸው ምግቦች" else "My Favorite",
                    subtitle = if (currentLanguage == AppLanguage.AMHARIC) "የተቀመጡ የምግብ ምርጫዎች" else "Saved favorite dishes",
                    onClick = onNavigateToFavorites
                )

                // 4. My Order
                ProfileOptionRow(
                    icon = Icons.Default.ReceiptLong,
                    title = if (currentLanguage == AppLanguage.AMHARIC) "የእኔ ትዕዛዞች" else "My Order",
                    subtitle = if (currentLanguage == AppLanguage.AMHARIC) "የቀደሙ ትዕዛዞች እና ደረሰኞች" else "Past orders & receipts",
                    onClick = onNavigateToOrders
                )

                // 5. Notification
                ProfileOptionRow(
                    icon = Icons.Default.Notifications,
                    title = if (currentLanguage == AppLanguage.AMHARIC) "ማስታወቂያዎች" else "Notification",
                    subtitle = if (currentLanguage == AppLanguage.AMHARIC) "የ 20% ቅናሽ ማስታወቂያዎች በርተዋል" else "Discount notifications & offers enabled",
                    onClick = {
                        Toast.makeText(context, "Notifications Enabled", Toast.LENGTH_SHORT).show()
                    }
                )

                // 6. Language (With ON/OFF Switch)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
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

                // 7. Help & Support
                ProfileOptionRow(
                    icon = Icons.Default.HelpOutline,
                    title = if (currentLanguage == AppLanguage.AMHARIC) "እርዳታ እና ድጋፍ" else "Help & Support",
                    subtitle = "+251 46 331 2233",
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL).apply {
                            data = Uri.parse("tel:+251463312233")
                        }
                        context.startActivity(intent)
                    }
                )

                // 8. About GuzoExpress
                ProfileOptionRow(
                    icon = Icons.Default.Info,
                    title = if (currentLanguage == AppLanguage.AMHARIC) "ስለ ጉዞኤክስፕረስ ደሊቨሪ" else "About GuzoExpress",
                    subtitle = "v1.0 • GuzoExpress Delivery Dilla",
                    onClick = {
                        Toast.makeText(context, "GuzoExpress Delivery v1.0 • Dilla, Ethiopia", Toast.LENGTH_LONG).show()
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // LOG OUT BUTTON WITH LIGHT YELLOW BACKGROUND CONTAINER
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
