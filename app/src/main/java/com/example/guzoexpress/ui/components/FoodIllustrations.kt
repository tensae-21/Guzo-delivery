package com.example.guzoexpress.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelAmber
import com.example.guzoexpress.ui.theme.HotelGold
import com.example.guzoexpress.ui.theme.HotelOrange

@Composable
fun FoodImage(
    imageRes: Int? = null,
    imageUrl: String? = null,
    iconType: String = "default",
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF231713))
    ) {
        when {
            imageRes != null -> {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            !imageUrl.isNullOrEmpty() -> {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                FoodIllustration(
                    iconType = iconType,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun FoodIllustration(
    iconType: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        DarkBrown,
                        Color(0xFF1F110D)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val center = Offset(width / 2f, height / 2f)

            when (iconType) {
                "injera", "dorowat" -> {
                    // Outer Injera Plate
                    drawCircle(
                        color = Color(0xFFD7CCC8),
                        radius = width * 0.38f,
                        center = center
                    )
                    drawCircle(
                        color = Color(0xFFBCAAA4),
                        radius = width * 0.35f,
                        center = center,
                        style = Stroke(width = 4.dp.toPx())
                    )
                    // Teff Injera base
                    drawCircle(
                        color = Color(0xFFE0D5C1),
                        radius = width * 0.33f,
                        center = center
                    )
                    // Doro Wat stew dip
                    drawCircle(
                        color = Color(0xFFB71C1C),
                        radius = width * 0.12f,
                        center = Offset(center.x, center.y - 12.dp.toPx())
                    )
                    // Boiled egg center
                    drawCircle(
                        color = Color.White,
                        radius = width * 0.05f,
                        center = Offset(center.x, center.y - 12.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFFFFB300),
                        radius = width * 0.025f,
                        center = Offset(center.x, center.y - 12.dp.toPx())
                    )
                    // Kitfo & Shiro dips
                    drawCircle(
                        color = Color(0xFF8D6E63),
                        radius = width * 0.08f,
                        center = Offset(center.x - 22.dp.toPx(), center.y + 12.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFFFB8C00),
                        radius = width * 0.08f,
                        center = Offset(center.x + 22.dp.toPx(), center.y + 12.dp.toPx())
                    )
                }
                "tibs" -> {
                    // Clay Pot (Shekla)
                    drawCircle(
                        color = Color(0xFF5D4037),
                        radius = width * 0.38f,
                        center = center
                    )
                    drawCircle(
                        color = Color(0xFF3E2723),
                        radius = width * 0.34f,
                        center = center
                    )
                    // Sauteed Beef Tibs pieces
                    val tibsColors = listOf(Color(0xFF8D6E63), Color(0xFF5D4037), Color(0xFF4E342E))
                    for (i in 0..6) {
                        val angle = i * (2 * Math.PI / 7)
                        val r = width * 0.18f
                        val x = center.x + (r * Math.cos(angle)).toFloat()
                        val y = center.y + (r * Math.sin(angle)).toFloat()
                        drawCircle(
                            color = tibsColors[i % 3],
                            radius = width * 0.06f,
                            center = Offset(x, y)
                        )
                    }
                    // Green chili garnish
                    drawCircle(
                        color = Color(0xFF4CAF50),
                        radius = width * 0.04f,
                        center = center
                    )
                }
                "burger" -> {
                    // Bun top
                    drawArc(
                        color = Color(0xFFFFB74D),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(center.x - width * 0.25f, center.y - height * 0.25f),
                        size = Size(width * 0.5f, height * 0.3f)
                    )
                    // Patty
                    drawRoundRect(
                        color = Color(0xFF4E342E),
                        topLeft = Offset(center.x - width * 0.26f, center.y - height * 0.02f),
                        size = Size(width * 0.52f, height * 0.1f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
                    )
                    // Cheese
                    drawRoundRect(
                        color = Color(0xFFFFC107),
                        topLeft = Offset(center.x - width * 0.27f, center.y + height * 0.08f),
                        size = Size(width * 0.54f, height * 0.04f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
                    )
                    // Bun bottom
                    drawRoundRect(
                        color = Color(0xFFFFB74D),
                        topLeft = Offset(center.x - width * 0.24f, center.y + height * 0.13f),
                        size = Size(width * 0.48f, height * 0.1f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
                    )
                }
                "pizza" -> {
                    // Pizza Base Circle
                    drawCircle(
                        color = Color(0xFFFFB74D),
                        radius = width * 0.36f,
                        center = center
                    )
                    drawCircle(
                        color = Color(0xFFE65100),
                        radius = width * 0.31f,
                        center = center
                    )
                    drawCircle(
                        color = Color(0xFFFFE082),
                        radius = width * 0.29f,
                        center = center
                    )
                    // Pepperoni Slices
                    val pPoints = listOf(
                        Offset(center.x - 12.dp.toPx(), center.y - 12.dp.toPx()),
                        Offset(center.x + 14.dp.toPx(), center.y - 8.dp.toPx()),
                        Offset(center.x - 5.dp.toPx(), center.y + 14.dp.toPx()),
                        Offset(center.x + 16.dp.toPx(), center.y + 12.dp.toPx())
                    )
                    pPoints.forEach { pt ->
                        drawCircle(color = Color(0xFFD32F2F), radius = width * 0.05f, center = pt)
                    }
                }
                "chicken" -> {
                    // Fried Chicken Leg
                    drawCircle(
                        color = Color(0xFFD7CCC8),
                        radius = width * 0.35f,
                        center = center
                    )
                    drawRoundRect(
                        color = Color(0xFFE65100),
                        topLeft = Offset(center.x - width * 0.18f, center.y - height * 0.15f),
                        size = Size(width * 0.36f, height * 0.28f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFFFFB74D),
                        radius = width * 0.12f,
                        center = Offset(center.x, center.y - height * 0.05f)
                    )
                }
                "juice", "cocktail" -> {
                    val glassPath = Path().apply {
                        moveTo(center.x - width * 0.18f, center.y - height * 0.25f)
                        lineTo(center.x + width * 0.18f, center.y - height * 0.25f)
                        lineTo(center.x + width * 0.12f, center.y + height * 0.22f)
                        lineTo(center.x - width * 0.12f, center.y + height * 0.22f)
                        close()
                    }
                    drawPath(glassPath, color = HotelOrange)
                    drawPath(glassPath, color = Color.White, style = Stroke(width = 3.dp.toPx()))
                    // Straw
                    drawLine(
                        color = Color.White,
                        start = Offset(center.x + 10.dp.toPx(), center.y - height * 0.3f),
                        end = Offset(center.x - 5.dp.toPx(), center.y + height * 0.1f),
                        strokeWidth = 4.dp.toPx()
                    )
                }
                "coffee" -> {
                    // Jebena / Coffee Cup
                    drawCircle(
                        color = Color(0xFF5D4037),
                        radius = width * 0.22f,
                        center = Offset(center.x, center.y + height * 0.05f)
                    )
                    drawRect(
                        color = Color(0xFF3E2723),
                        topLeft = Offset(center.x - width * 0.06f, center.y - height * 0.2f),
                        size = Size(width * 0.12f, height * 0.25f)
                    )
                    drawCircle(
                        color = Color(0xFFFFB300),
                        radius = width * 0.04f,
                        center = Offset(center.x, center.y - height * 0.2f)
                    )
                }
                "steak" -> {
                    drawCircle(
                        color = Color(0xFFECEFF1),
                        radius = width * 0.38f,
                        center = center
                    )
                    val steakPath = Path().apply {
                        moveTo(center.x - width * 0.22f, center.y - height * 0.1f)
                        cubicTo(
                            center.x - width * 0.1f, center.y - height * 0.25f,
                            center.x + width * 0.25f, center.y - height * 0.12f,
                            center.x + width * 0.2f, center.y + height * 0.15f
                        )
                        cubicTo(
                            center.x + width * 0.1f, center.y + height * 0.25f,
                            center.x - width * 0.2f, center.y + height * 0.2f,
                            center.x - width * 0.22f, center.y - height * 0.1f
                        )
                    }
                    drawPath(steakPath, color = Color(0xFF4E342E))
                    drawLine(
                        color = Color(0xFF3E2723),
                        start = Offset(center.x - 15.dp.toPx(), center.y - 15.dp.toPx()),
                        end = Offset(center.x + 15.dp.toPx(), center.y + 15.dp.toPx()),
                        strokeWidth = 3.dp.toPx()
                    )
                }
                "pasta" -> {
                    drawCircle(
                        color = Color(0xFFFFFFFF),
                        radius = width * 0.38f,
                        center = center
                    )
                    val pastaPath = Path().apply {
                        moveTo(center.x - 20.dp.toPx(), center.y)
                        quadraticTo(center.x, center.y - 25.dp.toPx(), center.x + 20.dp.toPx(), center.y)
                        quadraticTo(center.x, center.y + 25.dp.toPx(), center.x - 20.dp.toPx(), center.y)
                    }
                    drawPath(pastaPath, color = Color(0xFFFFE082), style = Stroke(width = 8.dp.toPx()))
                    drawCircle(
                        color = Color(0xFFFF7043),
                        radius = width * 0.05f,
                        center = Offset(center.x - 12.dp.toPx(), center.y - 10.dp.toPx())
                    )
                }
                "dessert" -> {
                    drawCircle(
                        color = Color(0xFFFAFAFA),
                        radius = width * 0.38f,
                        center = center
                    )
                    val cakePath = Path().apply {
                        moveTo(center.x - width * 0.15f, center.y + height * 0.12f)
                        lineTo(center.x + width * 0.15f, center.y + height * 0.12f)
                        lineTo(center.x, center.y - height * 0.18f)
                        close()
                    }
                    drawPath(cakePath, color = Color(0xFFFFB74D))
                    drawLine(
                        color = Color(0xFF8D6E63),
                        start = Offset(center.x - width * 0.1f, center.y + height * 0.02f),
                        end = Offset(center.x + width * 0.1f, center.y + height * 0.02f),
                        strokeWidth = 3.dp.toPx()
                    )
                }
                else -> {
                    drawCircle(
                        color = HotelGold,
                        radius = width * 0.32f,
                        center = center,
                        style = Stroke(width = 3.dp.toPx())
                    )
                    drawCircle(
                        color = HotelOrange,
                        radius = width * 0.25f,
                        center = center
                    )
                }
            }
        }
    }
}
