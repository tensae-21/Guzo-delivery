package com.example.guzoexpress.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guzoexpress.R
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelAmber
import com.example.guzoexpress.ui.theme.HotelOrange
import kotlinx.coroutines.delay

data class CarouselSlide(
    val title: String,
    val hotelName: String = "GUZOEXPRESS DELIVERY",
    val subtitle: String,
    val badge: String,
    val promoCode: String,
    val imageUrl: String,
    val iconType: String
)

val sampleSlides = listOf(
    CarouselSlide(
        title = "Royal Injera Feast & Ribeye Steaks",
        hotelName = "GUZOEXPRESS DELIVERY",
        subtitle = "Experience 5-Star Dining & Express Orders",
        badge = "20% OFF SPECIAL",
        promoCode = "Code: GUZOEXPRESS",
        imageUrl = "https://images.unsplash.com/photo-1541518763669-27fef04b14e8?w=600&auto=format&fit=crop",
        iconType = "injera"
    ),
    CarouselSlide(
        title = "Authentic Shekla Tibs & Doro Wat",
        hotelName = "GUZOEXPRESS DELIVERY",
        subtitle = "Crafted by Ethiopian Master Chefs",
        badge = "CHEF'S SIGNATURE",
        promoCode = "Code: CHEFSPECIAL",
        imageUrl = "https://images.unsplash.com/photo-1544025162-d76694265947?w=600&auto=format&fit=crop",
        iconType = "tibs"
    ),
    CarouselSlide(
        title = "Guzo Gold Cocktails & Desserts",
        hotelName = "GUZOEXPRESS DELIVERY",
        subtitle = "Handcrafted Drinks & Gourmet Honey Cake",
        badge = "VIP LOUNGE",
        promoCode = "Code: GUZOGOLD",
        imageUrl = "https://images.unsplash.com/photo-1514362545857-3bc16c4c7d1b?w=600&auto=format&fit=crop",
        iconType = "cocktail"
    )
)

@Composable
fun FoodHeroCarousel(
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    slides: List<CarouselSlide> = sampleSlides,
    onOrderClick: (CarouselSlide) -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { slides.size })

    // Auto-scroll animation effect
    LaunchedEffect(pagerState) {
        while (true) {
            delay(3500)
            val nextPage = (pagerState.currentPage + 1) % slides.size
            pagerState.animateScrollToPage(
                page = nextPage,
                animationSpec = tween(durationMillis = 800)
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) { page ->
            val slide = slides[page]
            CarouselCard(
                slide = slide,
                onOrderClick = { onOrderClick(slide) }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Animated Page Indicator Dots
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in slides.indices) {
                val isSelected = i == pagerState.currentPage
                val widthAnimated by animateDpAsState(
                    targetValue = if (isSelected) 24.dp else 8.dp,
                    animationSpec = tween(durationMillis = 300),
                    label = "dotWidth"
                )

                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .height(8.dp)
                        .width(widthAnimated)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) HotelOrange else Color(0xFFD4C8AE)
                        )
                )
            }
        }
    }
}

@Composable
fun CarouselCard(
    slide: CarouselSlide,
    onOrderClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Yellow / Gold Background Gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFFFE082),
                            Color(0xFFFFB300),
                            Color(0xFFFFC107)
                        )
                    )
                )
        ) {
            // Right Side Food Graphic Illustration / Real Image
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = 10.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                FoodImage(
                    imageUrl = slide.imageUrl,
                    iconType = slide.iconType,
                    contentDescription = slide.title,
                    modifier = Modifier
                        .size(135.dp)
                        .clip(RoundedCornerShape(20.dp))
                )
            }

            // Canvas Background Stars & Light Glow
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
                        center = Offset(w * 0.75f, h * 0.5f),
                        radius = w * 0.35f
                    ),
                    center = Offset(w * 0.75f, h * 0.5f),
                    radius = w * 0.35f
                )
            }

            // Card Content Overlay
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.fillMaxWidth(0.65f)) {
                    // Badge Header & Hotel Logo
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier.size(20.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.image1),
                                contentDescription = "Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.clip(CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = DarkBrown,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = HotelAmber,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = slide.badge,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = slide.hotelName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        color = DarkBrown,
                        letterSpacing = 1.1.sp
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = slide.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = DarkBrown,
                        lineHeight = 19.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = slide.promoCode,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = HotelOrange
                    )

                    Button(
                        onClick = onOrderClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DarkBrown,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Order Food",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
