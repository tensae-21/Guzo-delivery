package com.example.guzoexpress.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FreeBreakfast
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.KebabDining
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.RamenDining
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RiceBowl
import androidx.compose.material.icons.filled.SetMeal
import androidx.compose.material.icons.filled.Tapas
import androidx.compose.material.icons.filled.WineBar
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.model.FoodCategory
import com.example.guzoexpress.ui.theme.HotelOrange
import com.example.guzoexpress.ui.theme.TextPrimaryDark

@Composable
fun CategoryChipsRow(
    categories: List<FoodCategory>,
    selectedCategoryId: String,
    currentLanguage: AppLanguage,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(categories, key = { it.id }) { category ->
            val isSelected = category.id == selectedCategoryId
            CategoryCardItem(
                category = category,
                isSelected = isSelected,
                currentLanguage = currentLanguage,
                onClick = { onCategorySelected(category.id) }
            )
        }
    }
}

@Composable
fun CategoryCardItem(
    category: FoodCategory,
    isSelected: Boolean,
    currentLanguage: AppLanguage,
    onClick: () -> Unit
) {
    val cardBg = if (isSelected) HotelOrange else Color.White
    val contentColor = if (isSelected) Color.White else TextPrimaryDark
    val iconColor = if (isSelected) Color.White else HotelOrange

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        shadowElevation = if (isSelected) 6.dp else 2.dp,
        border = if (!isSelected) BorderStroke(1.dp, Color(0xFFEAD9B4)) else null,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon only (No image)
            Icon(
                imageVector = getCategoryIconVector(category.iconName),
                contentDescription = category.getName(currentLanguage),
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = category.getName(currentLanguage),
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                color = contentColor
            )
        }
    }
}

private fun getCategoryIconVector(iconName: String): ImageVector {
    return when (iconName) {
        "restaurant" -> Icons.Default.Restaurant
        "dinner" -> Icons.Default.DinnerDining
        "breakfast" -> Icons.Default.FreeBreakfast
        "burger" -> Icons.Default.LunchDining
        "pizza" -> Icons.Default.LocalPizza
        "chicken" -> Icons.Default.KebabDining
        "pasta" -> Icons.Default.RamenDining
        "sandwich" -> Icons.Default.BakeryDining
        "fish" -> Icons.Default.SetMeal
        "meat" -> Icons.Default.Tapas
        "vegetarian" -> Icons.Default.Grass
        "salad" -> Icons.Default.RiceBowl
        "snack" -> Icons.Default.Fastfood
        "juice" -> Icons.Default.LocalBar
        "drink" -> Icons.Default.LocalDrink
        "wine" -> Icons.Default.WineBar
        "coffee" -> Icons.Default.Coffee
        "cake" -> Icons.Default.Cake
        else -> Icons.Default.Restaurant
    }
}
