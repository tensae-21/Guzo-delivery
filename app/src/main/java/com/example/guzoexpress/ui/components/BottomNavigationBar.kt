package com.example.guzoexpress.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.model.AppStrings
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelOrange
import com.example.guzoexpress.ui.theme.TextSecondaryDark

enum class NavTab {
    HOME,
    CATEGORIES,
    CART,
    ORDERS,
    PROFILE;

    fun getIcon(): ImageVector = when (this) {
        HOME -> Icons.Default.Home
        CATEGORIES -> Icons.Default.Category
        CART -> Icons.Default.ShoppingCart
        ORDERS -> Icons.Default.ReceiptLong
        PROFILE -> Icons.Default.Person
    }

    fun getTitle(lang: AppLanguage): String = when (this) {
        HOME -> AppStrings.navHome(lang)
        CATEGORIES -> AppStrings.navCategories(lang)
        CART -> AppStrings.navCart(lang)
        ORDERS -> AppStrings.navOrders(lang)
        PROFILE -> AppStrings.navProfile(lang)
    }
}

@Composable
fun HotelBottomNavigation(
    selectedTab: NavTab,
    onTabSelected: (NavTab) -> Unit,
    currentLanguage: AppLanguage,
    cartCount: Int = 0,
    orderCount: Int = 0,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 16.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTab.values().forEach { tab ->
                val isSelected = tab == selectedTab
                val contentColor = if (isSelected) HotelOrange else TextSecondaryDark

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onTabSelected(tab) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Box {
                        Icon(
                            imageVector = tab.getIcon(),
                            contentDescription = tab.getTitle(currentLanguage),
                            tint = contentColor,
                            modifier = Modifier.size(22.dp)
                        )

                        val badgeCount = when (tab) {
                            NavTab.CART -> cartCount
                            NavTab.ORDERS -> orderCount
                            else -> 0
                        }

                        if (badgeCount > 0) {
                            Surface(
                                color = HotelOrange,
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(15.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$badgeCount",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = tab.getTitle(currentLanguage),
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                        color = contentColor
                    )

                    // Selection dot removed per user requirement
                }
            }
        }
    }
}
