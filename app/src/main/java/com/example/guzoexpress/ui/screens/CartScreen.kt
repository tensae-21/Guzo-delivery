package com.example.guzoexpress.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import com.example.guzoexpress.model.CartItem
import com.example.guzoexpress.ui.components.FoodImage
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelOrange
import com.example.guzoexpress.ui.theme.TextPrimaryDark
import com.example.guzoexpress.ui.theme.TextSecondaryDark

@Composable
fun CartScreen(
    cartItems: List<CartItem>,
    currentLanguage: AppLanguage,
    onBackClick: () -> Unit = {},
    onQuantityChange: (CartItem, Int) -> Unit,
    onRemoveItem: (CartItem) -> Unit,
    onProceedToCheckout: () -> Unit,
    onStartOrdering: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subtotal = cartItems.sumOf { it.menuItem.price * it.quantity }
    val discount = if (cartItems.size >= 3) subtotal * 0.15 else 0.0
    val deliveryFee = if (cartItems.isNotEmpty()) 50.0 else 0.0
    val totalPayment = (subtotal - discount + deliveryFee).coerceAtLeast(0.0)

    if (cartItems.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    color = HotelOrange.copy(alpha = 0.12f),
                    shape = CircleShape,
                    modifier = Modifier.size(90.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = HotelOrange,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = AppStrings.emptyCart(currentLanguage),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBrown
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onStartOrdering,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HotelOrange,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = AppStrings.startOrdering(currentLanguage),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    } else {
        Column(modifier = modifier.fillMaxSize()) {
            // Top Header Bar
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
                        text = AppStrings.myCart(currentLanguage),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkBrown
                    )
                }
                Text(
                    text = "${cartItems.sumOf { it.quantity }} items",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = HotelOrange,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cartItems, key = { it.menuItem.id }) { item ->
                    CartItemRow(
                        item = item,
                        currentLanguage = currentLanguage,
                        onQuantityChange = { qty -> onQuantityChange(item, qty) },
                        onRemove = { onRemoveItem(item) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))

                    // Payment Summary Card (Subtotal, Delivery Charge, Discount, Total Payment)
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = if (currentLanguage == AppLanguage.AMHARIC) "የክፍያ ማጠቃለያ" else "Payment Summary",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DarkBrown
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // 1. Subtotal
                            SummaryLine(
                                label = AppStrings.subtotal(currentLanguage),
                                amount = "${subtotal.toInt()} ETB"
                            )

                            // 2. Delivery Charge
                            SummaryLine(
                                label = if (currentLanguage == AppLanguage.AMHARIC) "የማድረሻ ክፍያ" else "Delivery Charge",
                                amount = "${deliveryFee.toInt()} ETB"
                            )

                            // 3. Discount
                            if (discount > 0) {
                                SummaryLine(
                                    label = if (currentLanguage == AppLanguage.AMHARIC) "ቅናሽ (15%)" else "Discount (15%)",
                                    amount = "-${discount.toInt()} ETB",
                                    isDiscount = true
                                )
                            } else {
                                SummaryLine(
                                    label = if (currentLanguage == AppLanguage.AMHARIC) "ቅናሽ" else "Discount",
                                    amount = "0 ETB",
                                    isDiscount = true
                                )
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                            // 4. Total Payment
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (currentLanguage == AppLanguage.AMHARIC) "ጠቅላላ ክፍያ" else "Total Payment",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    color = TextPrimaryDark
                                )
                                Text(
                                    text = "${totalPayment.toInt()} ETB",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = HotelOrange
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Checkout Button
                    Button(
                        onClick = onProceedToCheckout,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HotelOrange,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Text(
                            text = if (currentLanguage == AppLanguage.AMHARIC) "ወደ ክፍያ ቀጥል (Checkout)" else "Checkout",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
fun CartItemRow(
    item: CartItem,
    currentLanguage: AppLanguage,
    onQuantityChange: (Int) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FoodImage(
                imageRes = item.menuItem.imageRes,
                imageUrl = item.menuItem.imageUrl,
                iconType = item.menuItem.iconType,
                contentDescription = item.menuItem.getName(currentLanguage),
                modifier = Modifier
                    .size(65.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.menuItem.getName(currentLanguage),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "${item.menuItem.price.toInt()} ETB",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = HotelOrange
                )
            }

            // Quantity Control Buttons (+ / -)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.05f), CircleShape)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                IconButton(
                    onClick = {
                        if (item.quantity > 1) onQuantityChange(item.quantity - 1)
                        else onRemove()
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (item.quantity == 1) Icons.Default.DeleteOutline else Icons.Default.Remove,
                        contentDescription = "Decrease",
                        tint = TextPrimaryDark,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = "${item.quantity}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                IconButton(
                    onClick = { onQuantityChange(item.quantity + 1) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Increase",
                        tint = HotelOrange,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryLine(label: String, amount: String, isDiscount: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = TextSecondaryDark
        )
        Text(
            text = amount,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDiscount) Color(0xFF2E7D32) else TextPrimaryDark
        )
    }
}
