package com.example.guzoexpress.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.model.AppStrings
import com.example.guzoexpress.model.MenuItem
import com.example.guzoexpress.model.SampleData
import com.example.guzoexpress.ui.components.CategoryChipsRow
import com.example.guzoexpress.ui.components.FoodHeroCarousel
import com.example.guzoexpress.ui.components.HotelSearchBar
import com.example.guzoexpress.ui.components.PopularDishesRow
import com.example.guzoexpress.ui.components.RecommendedSection
import com.example.guzoexpress.ui.components.SpecialOffersSection
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelOrange

@Composable
fun HomeScreen(
    selectedCategoryId: String,
    searchQuery: String,
    favorites: List<String>,
    currentLanguage: AppLanguage,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onFavoriteToggle: (MenuItem) -> Unit,
    onAddToCart: (MenuItem) -> Unit,
    onCardClick: (MenuItem) -> Unit,
    onSeeAllCategoriesClick: () -> Unit,
    onSeeAllMenuClick: () -> Unit,
    onFilterClick: () -> Unit,
    onLanguageToggle: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val popularDishes = rememberPopularDishes(searchQuery, selectedCategoryId)
    val recommendedDishes = rememberRecommendedDishes()

    Column(modifier = modifier.fillMaxSize()) {
        // Search Bar with Notification Icon in Front / Beside
        HotelSearchBar(
            query = searchQuery,
            onQueryChange = onSearchQueryChange,
            currentLanguage = currentLanguage,
            onNotificationClick = {
                val msg = if (currentLanguage == AppLanguage.AMHARIC)
                    "ልዩ 20% ቅናሽ በሮያል ሜኑ ላይ ተተግብሯል!"
                else
                    "Special 20% discount applied on Royal Menu!"
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // 1. Homepage Hero Carousel
            item {
                FoodHeroCarousel(
                    currentLanguage = currentLanguage,
                    onOrderClick = {
                        onSeeAllMenuClick()
                    }
                )
            }

            // 2. Food Categories Section (ONE HORIZONTAL ROW ONLY)
            item {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.foodCategories(currentLanguage),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkBrown
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onSeeAllCategoriesClick() }
                        ) {
                            Text(
                                text = AppStrings.seeAll(currentLanguage),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = HotelOrange
                            )
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "See All Categories",
                                tint = HotelOrange,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // SINGLE HORIZONTAL ROW OF CATEGORIES
                    CategoryChipsRow(
                        categories = SampleData.categories,
                        selectedCategoryId = selectedCategoryId,
                        currentLanguage = currentLanguage,
                        onCategorySelected = onCategorySelected
                    )
                }
            }

            // 3. Popular Dishes Section (ONE HORIZONTAL ROW ONLY)
            item {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.popularDishes(currentLanguage),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkBrown
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onSeeAllMenuClick() }
                        ) {
                            Text(
                                text = AppStrings.seeAll(currentLanguage),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = HotelOrange
                            )
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "See All Popular Dishes",
                                tint = HotelOrange,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // SINGLE HORIZONTAL ROW OF POPULAR DISHES
                    PopularDishesRow(
                        items = popularDishes,
                        favorites = favorites,
                        currentLanguage = currentLanguage,
                        onFavoriteToggle = onFavoriteToggle,
                        onAddToCart = onAddToCart,
                        onCardClick = onCardClick
                    )
                }
            }

            // 4. Special Offers & Discounts Section
            item {
                Spacer(modifier = Modifier.height(10.dp))
                SpecialOffersSection(
                    currentLanguage = currentLanguage,
                    onOfferClick = { onSeeAllMenuClick() }
                )
            }

            // 5. Recommended For You Section
            item {
                Spacer(modifier = Modifier.height(10.dp))
                RecommendedSection(
                    items = recommendedDishes,
                    favorites = favorites,
                    currentLanguage = currentLanguage,
                    onFavoriteToggle = onFavoriteToggle,
                    onAddToCart = onAddToCart,
                    onCardClick = onCardClick
                )
            }
        }
    }
}

private fun rememberPopularDishes(searchQuery: String, selectedCategoryId: String): List<MenuItem> {
    return SampleData.menuItems.filter { item ->
        val matchesPopular = item.isPopular || item.isChefSpecial
        val matchesCategory = if (selectedCategoryId == "all") true else item.categoryId == selectedCategoryId
        val matchesSearch = searchQuery.isBlank() ||
                item.name.contains(searchQuery, ignoreCase = true) ||
                item.nameAm.contains(searchQuery, ignoreCase = true)

        matchesPopular && matchesCategory && matchesSearch
    }
}

private fun rememberRecommendedDishes(): List<MenuItem> {
    return SampleData.menuItems.filter { it.isRecommended || it.rating >= 4.8 }
}
