package com.example.guzoexpress.ui.screens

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.model.AppStrings
import com.example.guzoexpress.model.MenuItem
import com.example.guzoexpress.model.SampleData
import com.example.guzoexpress.ui.components.PopularDishCard
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelOrange

@Composable
fun FavoritesScreen(
    favoriteIds: List<String>,
    currentLanguage: AppLanguage,
    onBackClick: () -> Unit = {},
    onFavoriteToggle: (MenuItem) -> Unit,
    onAddToCart: (MenuItem) -> Unit,
    onCardClick: (MenuItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val favoritedDishes = SampleData.menuItems.filter { favoriteIds.contains(it.id) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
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
                Text(
                    text = AppStrings.favorites(currentLanguage),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkBrown
                )
            }

            Text(
                text = "${favoritedDishes.size} dishes",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = HotelOrange,
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        if (favoritedDishes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        color = HotelOrange.copy(alpha = 0.12f),
                        shape = CircleShape,
                        modifier = Modifier.size(80.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = HotelOrange,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "No favorite dishes yet",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBrown
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(favoritedDishes, key = { it.id }) { item ->
                    PopularDishCard(
                        item = item,
                        isFavorite = true,
                        currentLanguage = currentLanguage,
                        onFavoriteToggle = { onFavoriteToggle(item) },
                        onAddToCart = { onAddToCart(item) },
                        onCardClick = { onCardClick(item) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
