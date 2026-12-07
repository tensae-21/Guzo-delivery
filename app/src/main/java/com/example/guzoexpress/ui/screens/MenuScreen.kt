package com.example.guzoexpress.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.model.AppStrings
import com.example.guzoexpress.model.MenuItem
import com.example.guzoexpress.model.SampleData
import com.example.guzoexpress.ui.components.CategoryChipsRow
import com.example.guzoexpress.ui.components.HotelSearchBar
import com.example.guzoexpress.ui.components.PopularDishCard
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelOrange
import com.example.guzoexpress.ui.theme.TextSecondaryDark

@Composable
fun MenuScreen(
    initialCategoryId: String = "all",
    favorites: List<String>,
    currentLanguage: AppLanguage,
    onBackClick: () -> Unit = {},
    onFavoriteToggle: (MenuItem) -> Unit,
    onAddToCart: (MenuItem) -> Unit,
    onCardClick: (MenuItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategoryId by remember { mutableStateOf(initialCategoryId) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredMenuItems by remember(selectedCategoryId, searchQuery, currentLanguage) {
        derivedStateOf {
            SampleData.menuItems.filter { item ->
                val matchesCategory = when (selectedCategoryId) {
                    "all" -> true
                    else -> item.categoryId == selectedCategoryId
                }
                val matchesSearch = searchQuery.isBlank() ||
                        item.name.contains(searchQuery, ignoreCase = true) ||
                        item.nameAm.contains(searchQuery, ignoreCase = true) ||
                        item.description.contains(searchQuery, ignoreCase = true) ||
                        item.category.contains(searchQuery, ignoreCase = true)

                matchesCategory && matchesSearch
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Top Row with Back Button Icon & Search Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, start = 8.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = HotelOrange,
                    modifier = Modifier.size(22.dp)
                )
            }
            HotelSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                currentLanguage = currentLanguage,
                modifier = Modifier.weight(1f)
            )
        }

        // Horizontal Category Filter Tabs (Single Row)
        CategoryChipsRow(
            categories = SampleData.categories,
            selectedCategoryId = selectedCategoryId,
            currentLanguage = currentLanguage,
            onCategorySelected = { selectedCategoryId = it },
            modifier = Modifier.padding(vertical = 4.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${AppStrings.exploreMenu(currentLanguage)} (${filteredMenuItems.size})",
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DarkBrown
            )
        }

        if (filteredMenuItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No dishes found matching '$searchQuery'",
                    color = TextSecondaryDark,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredMenuItems, key = { it.id }) { item ->
                    val isFav = favorites.contains(item.id)
                    PopularDishCard(
                        item = item,
                        isFavorite = isFav,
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
