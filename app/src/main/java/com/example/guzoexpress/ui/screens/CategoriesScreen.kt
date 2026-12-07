package com.example.guzoexpress.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.guzoexpress.model.FoodCategory
import com.example.guzoexpress.model.SampleData
import com.example.guzoexpress.ui.components.FoodImage
import com.example.guzoexpress.ui.components.HotelSearchBar
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelOrange
import com.example.guzoexpress.ui.theme.TextPrimaryDark
import com.example.guzoexpress.ui.theme.TextSecondaryDark

@Composable
fun CategoriesScreen(
    currentLanguage: AppLanguage,
    onBackClick: () -> Unit = {},
    onCategoryClick: (FoodCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }

    val filteredCategories = remember(query, currentLanguage) {
        SampleData.categories.filter { cat ->
            query.isBlank() ||
                    cat.name.contains(query, ignoreCase = true) ||
                    cat.nameAm.contains(query, ignoreCase = true)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Search Header
        HotelSearchBar(
            query = query,
            onQueryChange = { query = it },
            currentLanguage = currentLanguage
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Header Row with Back Button Icon
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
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

            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = "${AppStrings.foodCategories(currentLanguage)} (${filteredCategories.size})",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DarkBrown
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredCategories, key = { it.id }) { category ->
                FullCategoryCard(
                    category = category,
                    currentLanguage = currentLanguage,
                    onClick = { onCategoryClick(category) }
                )
            }
        }
    }
}

@Composable
fun FullCategoryCard(
    category: FoodCategory,
    currentLanguage: AppLanguage,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FoodImage(
                imageUrl = category.imageUrl,
                iconType = category.iconType,
                contentDescription = category.getName(currentLanguage),
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.getName(currentLanguage),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "${category.dishCount} Dishes",
                    fontSize = 11.sp,
                    color = TextSecondaryDark
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = HotelOrange,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
