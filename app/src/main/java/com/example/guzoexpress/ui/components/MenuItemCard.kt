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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.model.AppStrings
import com.example.guzoexpress.model.MenuItem
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelAmber
import com.example.guzoexpress.ui.theme.HotelGold
import com.example.guzoexpress.ui.theme.HotelOrange
import com.example.guzoexpress.ui.theme.HotelRed
import com.example.guzoexpress.ui.theme.StarYellow
import com.example.guzoexpress.ui.theme.TextPrimaryDark
import com.example.guzoexpress.ui.theme.TextSecondaryDark

/**
 * MANDATORY REQUIREMENT:
 * Popular Dishes on Homepage MUST be displayed in EXACTLY ONE HORIZONTAL SCROLLING ROW.
 */
@Composable
fun PopularDishesRow(
    items: List<MenuItem>,
    favorites: List<String>,
    currentLanguage: AppLanguage,
    onFavoriteToggle: (MenuItem) -> Unit,
    onAddToCart: (MenuItem) -> Unit,
    onCardClick: (MenuItem) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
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

@Composable
fun PopularDishCard(
    item: MenuItem,
    isFavorite: Boolean,
    currentLanguage: AppLanguage,
    onFavoriteToggle: () -> Unit,
    onAddToCart: () -> Unit,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(200.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable { onCardClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Food Image Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(135.dp)
            ) {
                FoodImage(
                    imageRes = item.imageRes,
                    imageUrl = item.imageUrl,
                    iconType = item.iconType,
                    contentDescription = item.getName(currentLanguage),
                    modifier = Modifier.fillMaxSize()
                )

                // Special Badge (e.g. CHEF'S SIGNATURE, BESTSELLER)
                item.badge?.let { badgeText ->
                    Surface(
                        color = HotelOrange,
                        shape = RoundedCornerShape(topStart = 16.dp, bottomEnd = 12.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Favorite Heart Toggle Button
                IconButton(
                    onClick = onFavoriteToggle,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) HotelRed else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Prep Time Tag overlay
                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = HotelAmber,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = item.prepTime,
                            fontSize = 10.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.getCategoryName(currentLanguage),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = HotelOrange,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = StarYellow,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${item.rating}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.getName(currentLanguage),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = item.getDescription(currentLanguage),
                    fontSize = 11.sp,
                    color = TextSecondaryDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(vertical = 4.dp),
                    lineHeight = 14.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${item.price.toInt()} ${AppStrings.currency(currentLanguage)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkBrown
                    )

                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onAddToCart() },
                        color = HotelOrange,
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add to Cart",
                            tint = Color.White,
                            modifier = Modifier
                                .padding(6.dp)
                                .size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MenuItemGridCard(
    item: MenuItem,
    isFavorite: Boolean,
    currentLanguage: AppLanguage,
    onFavoriteToggle: () -> Unit,
    onAddToCart: () -> Unit,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PopularDishCard(
        item = item,
        isFavorite = isFavorite,
        currentLanguage = currentLanguage,
        onFavoriteToggle = onFavoriteToggle,
        onAddToCart = onAddToCart,
        onCardClick = onCardClick,
        modifier = modifier.fillMaxWidth()
    )
}
