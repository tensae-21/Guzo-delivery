package com.example.guzoexpress.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import com.example.guzoexpress.model.CartItem
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.TextSecondaryDark

val YellowButtonColor = Color(0xFFFFC107)

@Composable
fun CartSummaryBar(
    cartItems: List<CartItem>,
    onCheckoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
) {
    if (cartItems.isEmpty()) return

    val totalCount = cartItems.sumOf { (_, quantity) -> quantity }
    val totalPrice = cartItems.sumOf { (item, quantity) -> item.price * quantity }

    // Categories of foods in cart
    val categoriesText = cartItems
        .map { it.menuItem.getCategoryName(currentLanguage) }
        .distinct()
        .take(3)
        .joinToString(", ")

    val checkoutText = if (currentLanguage == AppLanguage.AMHARIC)
        "ክፍያ ፈጽም (Checkout)"
    else
        "Checkout Order"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable { onCheckoutClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFEAD9B4)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(modifier = Modifier.size(46.dp)) {
                    Surface(
                        color = YellowButtonColor,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(40.dp)
                            .align(Alignment.BottomStart)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Cart",
                                tint = DarkBrown,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Count Badge
                    Surface(
                        color = Color.Black,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(18.dp)
                            .align(Alignment.TopEnd)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = totalCount.toString(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = categoriesText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondaryDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${totalPrice.toInt()} ${AppStrings.currency(currentLanguage)}",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = DarkBrown
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // YELLOW / GOLD Checkout Button with Dark Text
            Surface(
                color = YellowButtonColor,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 3.dp
            ) {
                Text(
                    text = checkoutText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = DarkBrown,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}
