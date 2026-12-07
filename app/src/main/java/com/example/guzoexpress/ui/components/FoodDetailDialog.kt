package com.example.guzoexpress.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.model.MenuItem
import com.example.guzoexpress.ui.theme.HotelOrange
import com.example.guzoexpress.ui.theme.StarYellow
import com.example.guzoexpress.ui.theme.TextPrimaryDark
import com.example.guzoexpress.ui.theme.TextSecondaryDark

@Composable
fun FoodDetailDialog(
    item: MenuItem,
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    onDismiss: () -> Unit,
    onAddToCart: (MenuItem, Int) -> Unit
) {
    // Quantity constrained between 1 and 5 max
    var quantity by remember { mutableIntStateOf(1) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFFFFFDF5)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 90.dp)
                ) {
                    // 1. Food Image
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                    ) {
                        FoodImage(
                            imageRes = item.imageRes,
                            imageUrl = item.imageUrl,
                            iconType = item.iconType,
                            contentDescription = item.getName(currentLanguage),
                            modifier = Modifier.fillMaxSize()
                        )

                        // Top Back Button Overlay (Shows previous page on click)
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .padding(top = 40.dp, start = 16.dp)
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Previous",
                                tint = Color.White
                            )
                        }

                        // Category Badge Overlay
                        Surface(
                            color = HotelOrange,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = item.getCategoryName(currentLanguage).uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Content Details Section in Exact Requested Order
                    Column(modifier = Modifier.padding(20.dp)) {
                        // 2. Name of Food
                        Text(
                            text = item.getName(currentLanguage),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimaryDark,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // 3. Rate & Reviews
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = Color(0xFFFFF3C4),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Rating",
                                        tint = StarYellow,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${item.rating}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TextPrimaryDark
                                    )
                                }
                            }

                            Text(
                                text = "(${item.reviewCount} ${if (currentLanguage == AppLanguage.AMHARIC) "አስተያየቶች" else "reviews"})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextSecondaryDark
                            )

                            Text(text = "•", color = TextSecondaryDark)

                            Text(
                                text = "⏱ ${item.prepTime}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextSecondaryDark
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // 4. Price in ETB (Unit Price)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (currentLanguage == AppLanguage.AMHARIC) "የአንዱ ዋጋ" else "Unit Price",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondaryDark
                            )

                            Text(
                                text = "${item.price.toInt()} ETB",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = HotelOrange
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // 5. Description About That Image
                        Text(
                            text = if (currentLanguage == AppLanguage.AMHARIC) "የምግብ መግለጫ" else "Description",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = item.getDescription(currentLanguage),
                            fontSize = 14.sp,
                            color = TextSecondaryDark,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // 6. Quantity by Icon (- and + icons)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (currentLanguage == AppLanguage.AMHARIC) "የምግብ ብዛት (እስከ 5)" else "Quantity (Up to 5)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .background(Color.White, CircleShape)
                                    .border(1.dp, Color(0xFFEAD9B4), CircleShape)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                IconButton(
                                    onClick = { if (quantity > 1) quantity-- },
                                    enabled = quantity > 1,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Decrease",
                                        tint = if (quantity > 1) TextPrimaryDark else Color.LightGray
                                    )
                                }

                                Text(
                                    text = "$quantity",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimaryDark,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )

                                IconButton(
                                    onClick = { if (quantity < 5) quantity++ },
                                    enabled = quantity < 5,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Increase",
                                        tint = if (quantity < 5) HotelOrange else Color.LightGray
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Total Price Display
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (currentLanguage == AppLanguage.AMHARIC) "ጠቅላላ ክፍያ" else "Total Amount",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )

                            Text(
                                text = "${(item.price * quantity).toInt()} ETB",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = HotelOrange
                            )
                        }
                    }
                }

                // 7. CENTERED ADD TO CART BUTTON (Fixed Bottom Bar)
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    color = Color.White,
                    shadowElevation = 16.dp,
                    border = borderStroke()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Button(
                            onClick = {
                                onAddToCart(item, quantity)
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HotelOrange,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = "Add to Cart",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (currentLanguage == AppLanguage.AMHARIC)
                                        "ወደ ካርት ጨምር • ${(item.price * quantity).toInt()} ETB ($quantity)"
                                    else
                                        "Add to Cart • ${(item.price * quantity).toInt()} ETB ($quantity)",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun borderStroke() = BorderStroke(1.dp, Color(0xFFEAD9B4))
