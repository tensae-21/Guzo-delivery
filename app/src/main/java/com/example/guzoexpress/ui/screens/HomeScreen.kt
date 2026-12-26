package com.example.guzoexpress.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guzoexpress.R
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.model.AppStrings
import com.example.guzoexpress.model.MenuItem
import com.example.guzoexpress.model.SampleData
import com.example.guzoexpress.ui.components.CategoryChipsRow
import com.example.guzoexpress.ui.components.FoodHeroCarousel
import com.example.guzoexpress.ui.components.FoodImage
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelAmber
import com.example.guzoexpress.ui.theme.HotelOrange
import com.example.guzoexpress.ui.theme.HotelRed
import com.example.guzoexpress.ui.theme.TextPrimaryDark
import com.example.guzoexpress.ui.theme.TextSecondaryDark
import java.util.Calendar

@Composable
fun HomeScreen(
    selectedCategoryId: String = "all",
    searchQuery: String = "",
    favorites: List<String> = emptyList(),
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    userName: String = "GuzoExpress VIP Customer",
    deliveryAddress: String = "Room 304, Ayele Degu Hotel • Dilla Campus",
    cartCount: Int = 0,
    onCartClick: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onCategorySelected: (String) -> Unit = {},
    onFavoriteToggle: (MenuItem) -> Unit = {},
    onAddToCart: (MenuItem) -> Unit = {},
    onCardClick: (MenuItem) -> Unit = {},
    onSeeAllCategoriesClick: () -> Unit = {},
    onSeeAllMenuClick: () -> Unit = {},
    onFilterClick: () -> Unit = {},
    onDeliveryAddressClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onLanguageToggle: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val popularDishes = rememberPopularDishes(searchQuery, selectedCategoryId)
    val recentlyOrderedDishes = rememberRecentlyOrderedDishes()

    Column(modifier = modifier.fillMaxSize()) {
        // 1. WELCOME HEADER (GOOD MORNING GREETING, REGISTERED NAME, TOP RIGHT CART ICON & BACKGROUND IMAGE OVERLAY)
        GuzoHomeHeader(
            currentLanguage = currentLanguage,
            userName = userName,
            deliveryAddress = deliveryAddress,
            cartCount = cartCount,
            onCartClick = onCartClick,
            onDeliveryAddressClick = onDeliveryAddressClick,
            onNotificationClick = onNotificationClick
        )

        // 2. SMART ROUNDED SEARCH BAR & FILTER
        SmartSearchBar(
            query = searchQuery,
            onQueryChange = onSearchQueryChange,
            currentLanguage = currentLanguage,
            onFilterClick = onFilterClick
        )

        // MAIN CONTENT SCROLLABLE CONTAINER
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // 3. PREMIUM HERO PROMOTIONAL CAROUSEL (50% OFF BANNER)
            item {
                FoodHeroCarousel(
                    currentLanguage = currentLanguage,
                    onOrderClick = { onSeeAllMenuClick() }
                )
            }

            // 4. FOOD CATEGORIES SINGLE HORIZONTAL SCROLLING ROW (BURGERS, PIZZA, TRADITIONAL FOOD, DRINKS...)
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
                            text = AppStrings.foodCategories(currentLanguage),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = DarkBrown
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onSeeAllCategoriesClick() }
                        ) {
                            Text(
                                text = AppStrings.seeAll(currentLanguage),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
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

                    CategoryChipsRow(
                        categories = SampleData.categories,
                        selectedCategoryId = selectedCategoryId,
                        currentLanguage = currentLanguage,
                        onCategorySelected = onCategorySelected
                    )
                }
            }

            // 5. SERVICE TRUST FEATURES ROW (FAST DELIVERY, SECURE PAYMENT, 24/7 SUPPORT, BEST OFFERS)
            item {
                Spacer(modifier = Modifier.height(10.dp))
                ServiceTrustFeaturesRow()
            }

            // 6. POPULAR FOODS 2-COLUMN GRID (BEEF BURGER, MARGHERITA PIZZA, FRIED CHICKEN, SPAGHETTI)
            item {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val activeCategoryName = SampleData.categories.find { it.id == selectedCategoryId }?.getName(currentLanguage)
                        Text(
                            text = if (selectedCategoryId != "all" && !activeCategoryName.isNullOrBlank())
                                "🔥 $activeCategoryName (${popularDishes.size})"
                            else
                                "🔥 Popular Foods",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = DarkBrown
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onSeeAllMenuClick() }
                        ) {
                            Text(
                                text = AppStrings.seeAll(currentLanguage),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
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

                    if (popularDishes.isEmpty()) {
                        EmptySearchState(
                            query = searchQuery,
                            currentLanguage = currentLanguage
                        )
                    } else {
                        // 2-COLUMN GRID DISPLAY MATCHING SCREENSHOT
                        val chunkedDishes = popularDishes.chunked(2)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            chunkedDishes.forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    pair.forEach { dish ->
                                        val isFav = favorites.contains(dish.id)
                                        Box(modifier = Modifier.weight(1f)) {
                                            PopularDishGridCard(
                                                item = dish,
                                                isFavorite = isFav,
                                                currentLanguage = currentLanguage,
                                                onFavoriteToggle = { onFavoriteToggle(dish) },
                                                onAddToCart = { onAddToCart(dish) },
                                                onCardClick = { onCardClick(dish) }
                                            )
                                        }
                                    }
                                    if (pair.size < 2) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 7. BOTTOM FEATURE CARDS (TRACK ORDER IN REAL-TIME & SPECIAL OFFER GIFT)
            item {
                Spacer(modifier = Modifier.height(14.dp))
                BottomFeatureCardsRow(
                    onTrackOrderClick = { onSeeAllMenuClick() },
                    onClaimOfferClick = { onSeeAllMenuClick() }
                )
            }

            // 8. RECENTLY ORDERED QUICK REORDER SECTION
            item {
                Spacer(modifier = Modifier.height(14.dp))
                RecentlyOrderedSection(
                    items = recentlyOrderedDishes,
                    currentLanguage = currentLanguage,
                    onReorderClick = { dish ->
                        onAddToCart(dish)
                        Toast.makeText(
                            context,
                            if (currentLanguage == AppLanguage.AMHARIC) "ትዕዛዝ እንደገና ተጨምሯል፡ ${dish.getName(currentLanguage)}" else "Reordered ${dish.name}!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 1. WELCOME HEADER (GOOD MORNING GREETING, REGISTERED USER NAME, TOP RIGHT CART ICON & BACKGROUND OVERLAY IMAGE)
// -----------------------------------------------------------------------------
@Composable
fun GuzoHomeHeader(
    currentLanguage: AppLanguage,
    userName: String,
    deliveryAddress: String,
    cartCount: Int,
    onCartClick: () -> Unit,
    onDeliveryAddressClick: () -> Unit,
    onNotificationClick: () -> Unit
) {
    val timeGreeting = getTimeGreeting(currentLanguage)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFFFDF5))
    ) {
        // TOP RIGHT CORNER PARTIAL DECORATIVE BACKGROUND IMAGE OVERLAY
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(140.dp, 110.dp)
                .clip(RoundedCornerShape(bottomStart = 40.dp))
                .alpha(0.25f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.image1),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 8.dp)
        ) {
            // TOP ROW: GREETING WITH REGISTERED USER NAME & RIGHT CART / NOTIFICATION ICONS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$timeGreeting 👋",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondaryDark
                    )
                    Text(
                        text = userName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = DarkBrown
                    )
                }

                // TOP RIGHT SIDE: CART ICON BUTTON WITH BADGE & NOTIFICATION BELL
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // TOP RIGHT CART ICON BUTTON WITH ITEM COUNT BADGE
                    Box {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            shadowElevation = 3.dp,
                            border = BorderStroke(1.dp, Color(0xFFEAD9B4)),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onCartClick() }
                        ) {
                            Box(
                                modifier = Modifier.padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = "Cart",
                                    tint = HotelOrange,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        if (cartCount > 0) {
                            Surface(
                                color = HotelOrange,
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(16.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$cartCount",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // LOCATION ROW (MATCHING SCREENSHOT)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT SIDE: Location Pin + Deliver to: Address + Dropdown Arrow
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onDeliveryAddressClick() }
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Delivery Address",
                        tint = HotelOrange,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Deliver to: ",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondaryDark
                    )
                    Text(
                        text = deliveryAddress.substringBefore("•").trim().ifBlank { "Dilla University" },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Select Location",
                        tint = TextPrimaryDark,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // RIGHT SIDE: GPS Target Icon + "Current Location" Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onDeliveryAddressClick() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = "Current Location",
                        tint = HotelOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Current Location",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 2. SMART SEARCH BAR
// -----------------------------------------------------------------------------
@Composable
fun SmartSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    currentLanguage: AppLanguage,
    onFilterClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = {
                Text(
                    text = if (currentLanguage == AppLanguage.AMHARIC) "ምግብ፣ ሆቴል ወይም መጠጥ ይፈልጉ..." else "Search food, restaurants, drinks...",
                    color = TextSecondaryDark,
                    fontSize = 13.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = HotelOrange
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear",
                            tint = TextSecondaryDark
                        )
                    }
                }
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = HotelOrange,
                unfocusedBorderColor = Color(0xFFEAD9B4),
                focusedTextColor = TextPrimaryDark,
                unfocusedTextColor = TextPrimaryDark
            ),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(10.dp))

        // Advanced Filter Button
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            shadowElevation = 3.dp,
            border = BorderStroke(1.dp, Color(0xFFEAD9B4)),
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .clickable { onFilterClick() }
        ) {
            Box(
                modifier = Modifier.padding(13.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = "Filter",
                    tint = HotelOrange,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 5. SERVICE TRUST FEATURES ROW (FAST DELIVERY, SECURE PAYMENT, 24/7 SUPPORT, BEST OFFERS)
// -----------------------------------------------------------------------------
@Composable
fun ServiceTrustFeaturesRow() {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF5)),
        border = BorderStroke(1.dp, Color(0xFFEAD9B4)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrustBadgeItem(
                icon = Icons.Default.TwoWheeler,
                title = "Fast Delivery",
                subtitle = "Within 30–45 min"
            )
            TrustBadgeItem(
                icon = Icons.Default.VerifiedUser,
                title = "Secure Payment",
                subtitle = "With Chapa"
            )
            TrustBadgeItem(
                icon = Icons.Default.HeadsetMic,
                title = "24/7 Support",
                subtitle = "Always here"
            )
            TrustBadgeItem(
                icon = Icons.Default.LocalOffer,
                title = "Best Offers",
                subtitle = "Save More"
            )
        }
    }
}

@Composable
fun TrustBadgeItem(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 2.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xFFFFF3E0),
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = HotelOrange,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimaryDark
        )
        Text(
            text = subtitle,
            fontSize = 8.sp,
            color = TextSecondaryDark
        )
    }
}

// -----------------------------------------------------------------------------
// 6. POPULAR DISH GRID CARD (2-COLUMN GRID DISPLAY MATCHING SCREENSHOT)
// -----------------------------------------------------------------------------
@Composable
fun PopularDishGridCard(
    item: MenuItem,
    isFavorite: Boolean,
    currentLanguage: AppLanguage,
    onFavoriteToggle: () -> Unit,
    onAddToCart: () -> Unit,
    onCardClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.dp, Color(0xFFEAD9B4)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable { onCardClick() }
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                FoodImage(
                    imageRes = item.imageRes,
                    imageUrl = item.imageUrl,
                    iconType = item.iconType,
                    contentDescription = item.getName(currentLanguage),
                    modifier = Modifier.fillMaxSize()
                )

                // Rating Badge (⭐ 4.8) on Top Right
                Surface(
                    color = Color.Black.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${item.rating}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = item.getName(currentLanguage),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimaryDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ETB ${item.price.toInt()}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimaryDark
                    )

                    // Yellow Cart Button (🛒) Matching Screenshot
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFFFC107),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable { onAddToCart() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Add to Cart",
                                tint = Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 7. BOTTOM FEATURE CARDS (TRACK ORDER IN REAL-TIME & GIFT SPECIAL OFFER)
// -----------------------------------------------------------------------------
@Composable
fun BottomFeatureCardsRow(
    onTrackOrderClick: () -> Unit,
    onClaimOfferClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // LEFT CARD: Track Your Order in Real-Time (Dark Scooter Card)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF151515)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .weight(1f)
                .height(130.dp)
                .clickable { onTrackOrderClick() }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Track Your Order",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "in Real-Time",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFFFC107)
                        )
                        Text(
                            text = "From kitchen to door",
                            fontSize = 9.sp,
                            color = Color.LightGray
                        )
                    }

                    Surface(
                        color = Color(0xFFFFC107),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Track Order ➔",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // RIGHT CARD: Special Offer Gift Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFC107)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .weight(1f)
                .height(130.dp)
                .clickable { onClaimOfferClick() }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Special Offer!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Get 20% Extra Discount on next order",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3E2723),
                            lineHeight = 13.sp
                        )
                    }

                    Surface(
                        color = Color(0xFFD32F2F),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Claim Now ➔",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 9. RECENTLY ORDERED SECTION
// -----------------------------------------------------------------------------
@Composable
fun RecentlyOrderedSection(
    items: List<MenuItem>,
    currentLanguage: AppLanguage,
    onReorderClick: (MenuItem) -> Unit
) {
    if (items.isEmpty()) return

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (currentLanguage == AppLanguage.AMHARIC) "በቅርቡ የታዘዙ (Order Again)" else "Recently Ordered",
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = DarkBrown,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { "recent_${it.id}" }) { dish ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFEAD9B4)),
                    modifier = Modifier.width(200.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FoodImage(
                            imageRes = dish.imageRes,
                            imageUrl = dish.imageUrl,
                            iconType = dish.iconType,
                            contentDescription = dish.getName(currentLanguage),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = dish.getName(currentLanguage),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${dish.price.toInt()} ETB",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = HotelOrange
                            )
                        }

                        IconButton(
                            onClick = { onReorderClick(dish) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Replay,
                                contentDescription = "Reorder",
                                tint = HotelOrange,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// EMPTY SEARCH RESULTS STATE
// -----------------------------------------------------------------------------
@Composable
fun EmptySearchState(
    query: String,
    currentLanguage: AppLanguage
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFEAD9B4)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = HotelOrange,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (currentLanguage == AppLanguage.AMHARIC)
                    "ከ '$query' ጋር የሚመሳሰል ምግብ አልተገኘም"
                else
                    "No food matches '$query'",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (currentLanguage == AppLanguage.AMHARIC)
                    "እባክዎን ሌላ የምግብ ስም ይፈልጉ"
                else
                    "Try searching for Pasta, Pizza, Burger, Injera, or Juice!",
                fontSize = 11.sp,
                color = TextSecondaryDark
            )
        }
    }
}

// -----------------------------------------------------------------------------
// HELPER FUNCTIONS FOR FILTERING & TIME GREETING
// -----------------------------------------------------------------------------
private fun rememberPopularDishes(searchQuery: String, selectedCategoryId: String): List<MenuItem> {
    return SampleData.menuItems.filter { item ->
        val matchesCategory = if (selectedCategoryId == "all") true else item.categoryId == selectedCategoryId
        val matchesSearch = searchQuery.isBlank() ||
                item.name.contains(searchQuery, ignoreCase = true) ||
                item.nameAm.contains(searchQuery, ignoreCase = true) ||
                item.category.contains(searchQuery, ignoreCase = true)

        matchesCategory && matchesSearch
    }
}

private fun rememberRecommendedDishes(): List<MenuItem> {
    return SampleData.menuItems.filter { it.isRecommended || it.rating >= 4.8 }
}

private fun rememberRecentlyOrderedDishes(): List<MenuItem> {
    return SampleData.menuItems.take(4)
}

private fun getTimeGreeting(lang: AppLanguage): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour in 5..11 -> if (lang == AppLanguage.AMHARIC) "እንደምን አደሩ" else "Good Morning"
        hour in 12..16 -> if (lang == AppLanguage.AMHARIC) "እንደምን ዋሉ" else "Good Afternoon"
        else -> if (lang == AppLanguage.AMHARIC) "እንደምን አመሹ" else "Good Evening"
    }
}
