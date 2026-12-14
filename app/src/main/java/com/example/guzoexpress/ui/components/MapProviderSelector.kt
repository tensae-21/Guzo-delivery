package com.example.guzoexpress.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.model.MapProvider
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelOrange

@Composable
fun MapProviderSelector(
    selectedProvider: MapProvider,
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    onProviderSelected: (MapProvider) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = DarkBrown.copy(alpha = 0.9f),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MapProviderTab(
                title = if (currentLanguage == AppLanguage.AMHARIC) MapProvider.GOOGLE_MAPS.providerNameAm else MapProvider.GOOGLE_MAPS.displayName,
                icon = Icons.Default.Map,
                isSelected = selectedProvider == MapProvider.GOOGLE_MAPS,
                onClick = { onProviderSelected(MapProvider.GOOGLE_MAPS) }
            )

            Spacer(modifier = Modifier.width(4.dp))

            MapProviderTab(
                title = if (currentLanguage == AppLanguage.AMHARIC) MapProvider.TOMTOM.providerNameAm else MapProvider.TOMTOM.displayName,
                icon = Icons.Default.Navigation,
                isSelected = selectedProvider == MapProvider.TOMTOM,
                onClick = { onProviderSelected(MapProvider.TOMTOM) }
            )
        }
    }
}

@Composable
private fun MapProviderTab(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) HotelOrange else Color.Transparent,
        label = "tabBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color.White.copy(alpha = 0.75f),
        label = "tabText"
    )

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = textColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                color = textColor
            )
        }
    }
}
