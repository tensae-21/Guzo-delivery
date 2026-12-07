package com.example.guzoexpress.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.SentimentVerySatisfied
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guzoexpress.R
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.ui.theme.DarkBrown
import kotlinx.coroutines.launch

val BrandOrange = Color(0xFFF37021)
val DarkText = Color(0xFF1E1E1E)
val MutedSubtext = Color(0xFF555555)

@Composable
fun WelcomeScreen(
    currentLanguage: AppLanguage,
    onLanguageToggle: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 3 })

    // Full Screen Light Yellow Background Gradient
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFFDF5),
                        Color(0xFFFFF8E7),
                        Color(0xFFFFF2D0)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Header (Dragged Downwards with Top Padding): AyeleGO & Language Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // AyeleGO Logo Badge (Dragged Down)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = BrandOrange,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.SentimentVerySatisfied,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GuzoExpress",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = BrandOrange,
                        letterSpacing = 0.5.sp
                    )
                }

                // Language Toggle Switch (Dragged Down)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DarkBrown,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onLanguageToggle() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = currentLanguage.flag, fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (currentLanguage == AppLanguage.ENGLISH) "AM" else "EN",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // Horizontal Pager for Smooth Swiping
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                when (page) {
                    0 -> ScreenOneContent(currentLanguage)
                    1 -> ScreenTwoContent(currentLanguage)
                    else -> ScreenThreeContent(currentLanguage)
                }
            }

            // Bottom Action Bar (< Prev, Circular Orange Next Button, Next / Get Now)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Action: < Prev
                if (pagerState.currentPage > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Prev",
                            tint = DarkText,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (currentLanguage == AppLanguage.AMHARIC) "ተመለስ" else "Prev",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(50.dp))
                }

                // Center Action: Circular Orange Next Button with Ring Arc
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .clickable {
                            scope.launch {
                                if (pagerState.currentPage < 2) {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                } else {
                                    onNavigateToLogin()
                                }
                            }
                        }
                ) {
                    // Orange Outer Ring Arc
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = BrandOrange,
                            startAngle = -90f,
                            sweepAngle = (pagerState.currentPage + 1) * 120f,
                            useCenter = false,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }

                    // Circular Solid Orange Button
                    Surface(
                        shape = CircleShape,
                        color = BrandOrange,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Next",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Right Action: "Next" or "Get Now"
                if (pagerState.currentPage < 2) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    ) {
                        Text(
                            text = if (currentLanguage == AppLanguage.AMHARIC) "ቀጣይ" else "Next",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Next",
                            tint = DarkText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    // "Get Now" Button on Screen 3
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = BrandOrange,
                        shadowElevation = 4.dp,
                        modifier = Modifier.clickable { onNavigateToLogin() }
                    ) {
                        Text(
                            text = if (currentLanguage == AppLanguage.AMHARIC) "አሁኑኑ ይጀምሩ" else "Get Start",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// SCREEN 1 CONTENT: "Grab a Delicious Bite, Order Now!"
// -----------------------------------------------------------------------------
@Composable
fun ScreenOneContent(currentLanguage: AppLanguage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Full Image clipped in a clean Circle (No background color or border on circle)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(220.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.image1),
                contentDescription = "Onboarding Image 1",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = if (currentLanguage == AppLanguage.AMHARIC) "ጣፋጭ ምግብ አሁኑኑ ይዘዙ!" else "Grab a Delicious Bite,\nOrder Now!",
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            color = DarkText,
            lineHeight = 30.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = if (currentLanguage == AppLanguage.AMHARIC)
                "ከቁርስ እስከ ጣፋጭ ምግቦች ድረስ የተለያየ አማራጭ በሆቴላችን ሜኑ ላይ ይገኛል።"
            else
                "We have a variety of choice in our menu, from a simple breakfast to a sweet dessert that will satisfy your taste.",
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
            color = MutedSubtext,
            lineHeight = 18.sp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// -----------------------------------------------------------------------------
// SCREEN 2 CONTENT: "Track Your Order"
// -----------------------------------------------------------------------------
@Composable
fun ScreenTwoContent(currentLanguage: AppLanguage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Full Image clipped in a clean Circle (No background color or border on circle)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(220.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.image2),
                contentDescription = "Onboarding Image 2",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = if (currentLanguage == AppLanguage.AMHARIC) "የትዕዛዝዎን ሁኔታ ይከታተሉ" else "Track Your Order",
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            color = DarkText,
            lineHeight = 30.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = if (currentLanguage == AppLanguage.AMHARIC)
                "የትዕዛዝዎን ሁኔታ እና የአሽከርካሪውን ወቅታዊ ቦታ በካርታው ላይ መከታተል ይችላሉ።"
            else
                "You can track your order status and see the driver's current position from the map.",
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
            color = MutedSubtext,
            lineHeight = 18.sp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// -----------------------------------------------------------------------------
// SCREEN 3 CONTENT: "Fast Delivery Speed"
// -----------------------------------------------------------------------------
@Composable
fun ScreenThreeContent(currentLanguage: AppLanguage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Full Image clipped in a clean Circle (No background color or border on circle)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(220.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.image3),
                contentDescription = "Onboarding Image 3",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = if (currentLanguage == AppLanguage.AMHARIC) "ከፍተኛ የፈጣን ማድረስ ፍጥነት" else "Fast Delivery Speed",
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            color = DarkText,
            lineHeight = 30.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = if (currentLanguage == AppLanguage.AMHARIC)
                "ምግብዎ ከ20 ደቂቃ ባነሰ ጊዜ ውስጥ እንደሚደርስልዎ እናረጋግጣለን።"
            else
                "We guarantee you that your food will be delivered in less than 20 minutes. Otherwise, you will be given a discount coupon after.",
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
            color = MutedSubtext,
            lineHeight = 18.sp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
