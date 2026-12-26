package com.example.guzoexpress.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.model.AppStrings
import com.example.guzoexpress.model.MenuItem
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelAmber
import com.example.guzoexpress.ui.theme.HotelOrange
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelAmber
import com.example.guzoexpress.ui.theme.HotelOrange

data class OfferBanner(
    val id: String,
    val title: String,
    val titleAm: String,
    val discountText: String,
    val discountTextAm: String,
    val promoCode: String,
    val bgColors: List<Color>,
    val imageUrl: String,
    val iconType: String
)

// Yellow / Gold Background Banners with Real Food Images
val sampleOffers = listOf(
    OfferBanner(
        id = "1",
        title = "GuzoExpress Royal Injera Feast",
        titleAm = "ጉዞኤክስፕረስ ሮያል ማዕድ ቅናሽ",
        discountText = "GET 20% OFF",
        discountTextAm = "20% ቅናሽ ያግኙ",
        promoCode = "GUZO20",
        bgColors = listOf(Color(0xFFFFE082), Color(0xFFFFB300)),
        imageUrl = "https://images.unsplash.com/photo-1541518763669-27fef04b14e8?w=500&auto=format&fit=crop",
        iconType = "injera"
    ),
    OfferBanner(
        id = "2",
        title = "Italian Pizza & Drink Special",
        titleAm = "ጣፋጭ ፒዛ እና መጠጥ ቅናሽ",
        discountText = "GET 30% OFF",
        discountTextAm = "30% ቅናሽ ያግኙ",
        promoCode = "PIZZA30",
        bgColors = listOf(Color(0xFFFFD54F), Color(0xFFFF9800)),
        imageUrl = "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=500&auto=format&fit=crop",
        iconType = "pizza"
    ),
    OfferBanner(
        id = "3",
        title = "Weekend Shekla Tibs Combo",
        titleAm = "የሳምንት መጨረሻ የጥብስ ቅናሽ",
        discountText = "FREE JUICE INCLUDED",
        discountTextAm = "ነፃ ጭማቂ ተካቷል",
        promoCode = "TIBSJUICE",
        bgColors = listOf(Color(0xFFFFCA28), Color(0xFFF57C00)),
        imageUrl = "https://images.unsplash.com/photo-1544025162-d76694265947?w=500&auto=format&fit=crop",
        iconType = "tibs"
    ),
    OfferBanner(
        id = "4",
        title = "Classic Beef Burger Delight",
        titleAm = "የክላሲክ በርገር ቅናሽ",
        discountText = "GET 15% OFF",
        discountTextAm = "15% ቅናሽ ያግኙ",
        promoCode = "BURGER15",
        bgColors = listOf(Color(0xFFFFF099), Color(0xFFFFC107)),
        imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=500&auto=format&fit=crop",
        iconType = "burger"
    )
)

@Composable
fun SpecialOffersSection(
    currentLanguage: AppLanguage,
    onOfferClick: (OfferBanner) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = AppStrings.specialOffers(currentLanguage),
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DarkBrown
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(sampleOffers, key = { it.id }) { offer ->
                OfferCard(
                    offer = offer,
                    currentLanguage = currentLanguage,
                    onClick = { onOfferClick(offer) }
                )
            }
        }
    }
}

@Composable
fun OfferCard(
    offer: OfferBanner,
    currentLanguage: AppLanguage,
    onClick: () -> Unit
) {
    val titleText = if (currentLanguage == AppLanguage.AMHARIC) offer.titleAm else offer.title
    val discountText = if (currentLanguage == AppLanguage.AMHARIC) offer.discountTextAm else offer.discountText

    Card(
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier
            .width(280.dp)
            .height(130.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = Brush.horizontalGradient(colors = offer.bgColors))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = DarkBrown,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalOffer,
                                contentDescription = null,
                                tint = HotelAmber,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = discountText,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = titleText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkBrown,
                        lineHeight = 18.sp,
                        maxLines = 2
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "${AppStrings.code(currentLanguage)}: ${offer.promoCode}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = HotelOrange
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                FoodImage(
                    imageUrl = offer.imageUrl,
                    iconType = offer.iconType,
                    contentDescription = titleText,
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            }
        }
    }
}

@Composable
fun RecommendedSection(
    items: List<MenuItem>,
    favorites: List<String>,
    currentLanguage: AppLanguage,
    onFavoriteToggle: (MenuItem) -> Unit,
    onAddToCart: (MenuItem) -> Unit,
    onCardClick: (MenuItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = AppStrings.recommended(currentLanguage),
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DarkBrown
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(items, key = { it.id }) { dish ->
                val isFav = favorites.contains(dish.id)
                PopularDishCard(
                    item = dish,
                    isFavorite = isFav,
                    currentLanguage = currentLanguage,
                    onFavoriteToggle = { onFavoriteToggle(dish) },
                    onAddToCart = { onAddToCart(dish) },
                    onCardClick = { onCardClick(dish) }
                )
            }
        }
    }
}
