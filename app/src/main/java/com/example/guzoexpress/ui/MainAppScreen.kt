package com.example.guzoexpress.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import com.example.guzoexpress.data.FirebaseRepository
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.model.CartItem
import com.example.guzoexpress.model.MenuItem
import com.example.guzoexpress.ui.components.CartSummaryBar
import com.example.guzoexpress.ui.components.FilterDialog
import com.example.guzoexpress.ui.components.FoodDetailDialog
import com.example.guzoexpress.ui.components.HotelBottomNavigation
import com.example.guzoexpress.ui.components.HotelTopBar
import com.example.guzoexpress.ui.components.NavTab
import com.example.guzoexpress.ui.screens.CartScreen
import com.example.guzoexpress.ui.screens.CategoriesScreen
import com.example.guzoexpress.ui.screens.ChapaPaymentScreen
import com.example.guzoexpress.ui.screens.CheckoutPricing
import com.example.guzoexpress.ui.screens.CheckoutScreen
import com.example.guzoexpress.ui.screens.DefaultChapaPaymentBackend
import com.example.guzoexpress.ui.screens.DeliveryAddressDetails
import com.example.guzoexpress.ui.screens.DeliveryAddressScreen
import com.example.guzoexpress.ui.screens.FavoritesScreen
import com.example.guzoexpress.ui.screens.HomeScreen
import com.example.guzoexpress.ui.screens.LoginScreen
import com.example.guzoexpress.ui.screens.MenuScreen
import com.example.guzoexpress.ui.screens.OrderHistoryScreen
import com.example.guzoexpress.ui.screens.OrderTrackingScreen
import com.example.guzoexpress.ui.screens.ProfileScreen
import com.example.guzoexpress.ui.screens.RegisterScreen
import com.example.guzoexpress.ui.screens.WelcomeScreen
import com.example.guzoexpress.ui.theme.BackgroundCream
import kotlinx.coroutines.launch

enum class ScreenView {
    WELCOME,
    LOGIN,
    REGISTER,
    HOME,
    CATEGORIES,
    MENU,
    CART,
    CHECKOUT,
    ADDRESS_DETAILS,
    CHAPA_PAYMENT,
    TRACKING,
    PROFILE,
    FAVORITES,
    ORDER_HISTORY
}

@Composable
fun MainAppScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Persistent User Session
    val prefs = remember { context.getSharedPreferences("guzo_user_prefs", Context.MODE_PRIVATE) }
    val savedLoggedIn = prefs.getBoolean("is_logged_in", false)

    // State Variables
    var currentLanguage by remember { mutableStateOf(AppLanguage.ENGLISH) }
    var currentScreenView by remember { mutableStateOf(if (savedLoggedIn) ScreenView.HOME else ScreenView.WELCOME) }
    var selectedNavTab by remember { mutableStateOf(NavTab.HOME) }

    var userEmailState by remember { mutableStateOf(prefs.getString("user_email", "guest@guzoexpress.com") ?: "guest@guzoexpress.com") }
    var userPhoneState by remember { mutableStateOf(prefs.getString("user_phone", "+251 91 123 4567") ?: "+251 91 123 4567") }
    var userNameState by remember { mutableStateOf(prefs.getString("user_name", "GuzoExpress VIP Customer") ?: "GuzoExpress VIP Customer") }

    var selectedDeliveryAddressDetails by remember { mutableStateOf(DeliveryAddressDetails()) }
    var checkoutDeliveryOption by remember { mutableStateOf("Standard") }
    var checkoutPricing by remember { mutableStateOf(CheckoutPricing(0.0, 50.0, 0.0, 50.0)) }

    fun saveUserSession(email: String, phone: String) {
        val cleanEmail = if (email.isNotBlank()) email.trim() else "guest@guzoexpress.com"
        val cleanPhone = if (phone.isNotBlank() && phone != "+251 ") phone.trim() else "+251 91 123 4567"
        val derivedName = if (cleanEmail.contains("@")) {
            cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
        } else if (cleanPhone.isNotBlank()) {
            "Customer (${cleanPhone.takeLast(4)})"
        } else {
            "GuzoExpress Customer"
        }

        userEmailState = cleanEmail
        userPhoneState = cleanPhone
        userNameState = derivedName

        prefs.edit()
            .putBoolean("is_logged_in", true)
            .putString("user_email", cleanEmail)
            .putString("user_phone", cleanPhone)
            .putString("user_name", derivedName)
            .apply()

        val userId = if (cleanEmail.contains("@")) cleanEmail.replace(".", "_") else cleanPhone.replace("+", "")
        FirebaseRepository.saveUserProfile(userId, derivedName, cleanEmail, cleanPhone)
    }

    fun logoutUser() {
        prefs.edit().clear().apply()
        userEmailState = "guest@guzoexpress.com"
        userPhoneState = "+251 91 123 4567"
        userNameState = "GuzoExpress VIP Customer"
        selectedNavTab = NavTab.HOME
        currentScreenView = ScreenView.HOME
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf("all") }
    var activeDeliveryAddress by remember { mutableStateOf("Room 304, Ayele Degu Hotel") }

    val favorites = remember { mutableStateListOf("1", "2", "10") } // Sample default favorites
    val cartItems = remember { mutableStateListOf<CartItem>() }

    var selectedDetailItem by remember { mutableStateOf<MenuItem?>(null) }
    var isFilterDialogOpen by remember { mutableStateOf(false) }

    // Add to Cart Helper Function
    fun addToCart(item: MenuItem, qty: Int = 1) {
        val existingIndex = cartItems.indexOfFirst { it.menuItem.id == item.id }
        if (existingIndex >= 0) {
            val oldItem = cartItems[existingIndex]
            cartItems[existingIndex] = oldItem.copy(quantity = oldItem.quantity + qty)
        } else {
            cartItems.add(CartItem(menuItem = item, quantity = qty))
        }
        scope.launch {
            val message = if (currentLanguage == AppLanguage.AMHARIC)
                "ወደ አየለ ደጉ ትዕዛዝ ተጨምሯል፡ ${item.getName(currentLanguage)}"
            else
                "Added ${item.name} to Ayele Degu Order"
            snackbarHostState.showSnackbar(message)
        }
    }

    // Navigation Tab Change Handler (Home, Cart, Orders, Profile)
    fun onTabSelect(tab: NavTab) {
        selectedNavTab = tab
        currentScreenView = when (tab) {
            NavTab.HOME -> ScreenView.HOME
            NavTab.CART -> ScreenView.CART
            NavTab.ORDERS -> ScreenView.TRACKING
            NavTab.PROFILE -> ScreenView.PROFILE
        }
    }

    // 1. WELCOME PAGE
    if (currentScreenView == ScreenView.WELCOME) {
        WelcomeScreen(
            currentLanguage = currentLanguage,
            onLanguageToggle = {
                currentLanguage = currentLanguage.toggle()
            },
            onNavigateToLogin = {
                selectedNavTab = NavTab.HOME
                currentScreenView = ScreenView.HOME
            },
            onNavigateToRegister = {
                selectedNavTab = NavTab.HOME
                currentScreenView = ScreenView.HOME
            }
        )
        return
    }

    // 2. SEPARATE LOGIN PAGE
    if (currentScreenView == ScreenView.LOGIN) {
        LoginScreen(
            currentLanguage = currentLanguage,
            onLanguageToggle = {
                currentLanguage = currentLanguage.toggle()
            },
            onBackClick = {
                selectedNavTab = NavTab.HOME
                currentScreenView = ScreenView.HOME
            },
            onNavigateToRegister = {
                currentScreenView = ScreenView.REGISTER
            },
            onLoginSuccess = { loginEmail ->
                saveUserSession(loginEmail, "+251 91 123 4567")
                if (cartItems.isNotEmpty()) {
                    currentScreenView = ScreenView.CHECKOUT
                } else {
                    selectedNavTab = NavTab.HOME
                    currentScreenView = ScreenView.HOME
                }
            }
        )
        return
    }

    // 3. SEPARATE REGISTER / VERIFICATION PAGE
    if (currentScreenView == ScreenView.REGISTER) {
        RegisterScreen(
            currentLanguage = currentLanguage,
            onLanguageToggle = {
                currentLanguage = currentLanguage.toggle()
            },
            onBackClick = {
                selectedNavTab = NavTab.HOME
                currentScreenView = ScreenView.HOME
            },
            onNavigateToLogin = {
                currentScreenView = ScreenView.LOGIN
            },
            onRegisterSuccess = { regEmail, regPhone ->
                saveUserSession(regEmail, regPhone)
                if (cartItems.isNotEmpty()) {
                    currentScreenView = ScreenView.CHECKOUT
                } else {
                    selectedNavTab = NavTab.HOME
                    currentScreenView = ScreenView.HOME
                }
            }
        )
        return
    }

    // 4. MAIN APP EXPERIENCE (Home, Menu, Checkout, Tracking, Profile, etc.)
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column(modifier = Modifier.background(BackgroundCream)) {
                HotelTopBar(
                    currentLanguage = currentLanguage,
                    onLanguageToggle = {
                        currentLanguage = currentLanguage.toggle()
                        val msg = if (currentLanguage == AppLanguage.AMHARIC)
                            "ቋንቋ ወደ አማርኛ ተቀይሯል"
                        else
                            "Language switched to English"
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    },
                    cartCount = cartItems.sumOf { it.quantity },
                    onProfileClick = {
                        selectedNavTab = NavTab.PROFILE
                        currentScreenView = ScreenView.PROFILE
                    },
                    onNotificationClick = {
                        val msg = if (currentLanguage == AppLanguage.AMHARIC)
                            "ልዩ 20% ቅናሽ በሮያል ሜኑ ላይ ተተግብሯል!"
                        else
                            "Special 20% discount applied on Royal Menu!"
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    }
                )
            }
        },
        bottomBar = {
            Column(modifier = Modifier.background(BackgroundCream)) {
                val isAuthView = currentScreenView == ScreenView.WELCOME ||
                        currentScreenView == ScreenView.LOGIN ||
                        currentScreenView == ScreenView.REGISTER

                val isCheckoutOrCartView = currentScreenView == ScreenView.CHECKOUT ||
                        currentScreenView == ScreenView.CHAPA_PAYMENT ||
                        currentScreenView == ScreenView.CART ||
                        ((currentScreenView == ScreenView.HOME || currentScreenView == ScreenView.MENU) && cartItems.isNotEmpty())

                val hasCartItemsOnHome = (currentScreenView == ScreenView.HOME || currentScreenView == ScreenView.MENU) && cartItems.isNotEmpty()

                if (!isAuthView) {
                    if (hasCartItemsOnHome) {
                        // Show Checkout Summary Bar & Hide Navigation Bar
                        CartSummaryBar(
                            cartItems = cartItems,
                            currentLanguage = currentLanguage,
                            onCheckoutClick = {
                                selectedNavTab = NavTab.CART
                                currentScreenView = ScreenView.CART
                            }
                        )
                    } else if (!isCheckoutOrCartView) {
                        // Show Bottom Navigation Bar only when not on checkout/cart/auth flows
                        HotelBottomNavigation(
                            selectedTab = selectedNavTab,
                            onTabSelected = { onTabSelect(it) },
                            currentLanguage = currentLanguage,
                            cartCount = cartItems.sumOf { it.quantity },
                            orderCount = if (cartItems.isNotEmpty()) 1 else 0
                        )
                    }
                }
            }
        },
        containerColor = BackgroundCream
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (currentScreenView) {
                ScreenView.WELCOME, ScreenView.LOGIN, ScreenView.REGISTER -> {
                    // Handled above
                }

                ScreenView.HOME -> {
                    HomeScreen(
                        selectedCategoryId = selectedCategoryId,
                        searchQuery = searchQuery,
                        favorites = favorites,
                        currentLanguage = currentLanguage,
                        userName = userNameState,
                        deliveryAddress = activeDeliveryAddress,
                        cartCount = cartItems.sumOf { it.quantity },
                        onCartClick = {
                            selectedNavTab = NavTab.CART
                            currentScreenView = ScreenView.CART
                        },
                        onSearchQueryChange = { searchQuery = it },
                        onCategorySelected = { catId ->
                            selectedCategoryId = catId
                            currentScreenView = ScreenView.MENU
                        },
                        onFavoriteToggle = { dish ->
                            if (favorites.contains(dish.id)) favorites.remove(dish.id)
                            else favorites.add(dish.id)
                        },
                        onAddToCart = { dish -> addToCart(dish) },
                        onCardClick = { dish -> selectedDetailItem = dish },
                        onSeeAllCategoriesClick = {
                            currentScreenView = ScreenView.CATEGORIES
                        },
                        onSeeAllMenuClick = {
                            currentScreenView = ScreenView.MENU
                        },
                        onFilterClick = { isFilterDialogOpen = true },
                        onDeliveryAddressClick = {
                            currentScreenView = ScreenView.ADDRESS_DETAILS
                        }
                    )
                }

                ScreenView.CATEGORIES -> {
                    CategoriesScreen(
                        currentLanguage = currentLanguage,
                        onBackClick = {
                            selectedNavTab = NavTab.HOME
                            currentScreenView = ScreenView.HOME
                        },
                        onCategoryClick = { cat ->
                            selectedCategoryId = cat.id
                            currentScreenView = ScreenView.MENU
                        }
                    )
                }

                ScreenView.MENU -> {
                    MenuScreen(
                        initialCategoryId = selectedCategoryId,
                        favorites = favorites,
                        currentLanguage = currentLanguage,
                        onBackClick = {
                            selectedNavTab = NavTab.HOME
                            currentScreenView = ScreenView.HOME
                        },
                        onFavoriteToggle = { dish ->
                            if (favorites.contains(dish.id)) favorites.remove(dish.id)
                            else favorites.add(dish.id)
                        },
                        onAddToCart = { dish -> addToCart(dish) },
                        onCardClick = { dish -> selectedDetailItem = dish }
                    )
                }

                ScreenView.CART -> {
                    CartScreen(
                        cartItems = cartItems,
                        currentLanguage = currentLanguage,
                        onBackClick = {
                            selectedNavTab = NavTab.HOME
                            currentScreenView = ScreenView.HOME
                        },
                        onQuantityChange = { item, qty ->
                            val index = cartItems.indexOfFirst { it.menuItem.id == item.menuItem.id }
                            if (index >= 0) {
                                cartItems[index] = item.copy(quantity = qty)
                            }
                        },
                        onRemoveItem = { item ->
                            cartItems.removeAll { it.menuItem.id == item.menuItem.id }
                        },
                        onProceedToCheckout = {
                            val isLoggedIn = prefs.getBoolean("is_logged_in", false)
                            if (isLoggedIn) {
                                currentScreenView = ScreenView.CHECKOUT
                            } else {
                                currentScreenView = ScreenView.REGISTER
                            }
                        },
                        onStartOrdering = {
                            selectedNavTab = NavTab.HOME
                            currentScreenView = ScreenView.HOME
                        }
                    )
                }

                ScreenView.CHECKOUT -> {
                    CheckoutScreen(
                        cartItems = cartItems,
                        currentLanguage = currentLanguage,
                        selectedAddress = selectedDeliveryAddressDetails,
                        savedUserEmail = userEmailState,
                        savedUserPhone = userPhoneState,
                        savedUserName = userNameState,
                        isUserLoggedIn = prefs.getBoolean("is_logged_in", false),
                        onBackClick = {
                            selectedNavTab = NavTab.HOME
                            currentScreenView = ScreenView.HOME
                        },
                        onSelectDeliveryAddress = {
                            currentScreenView = ScreenView.ADDRESS_DETAILS
                        },
                        onNavigateToChapaPayment = { address, option, pricing ->
                            selectedDeliveryAddressDetails = address
                            checkoutDeliveryOption = option
                            checkoutPricing = pricing
                            currentScreenView = ScreenView.CHAPA_PAYMENT
                        },
                        onConfirmOrder = { name, phone, address, paymentMethod ->
                            activeDeliveryAddress = address
                            cartItems.clear()
                            selectedNavTab = NavTab.ORDERS
                            currentScreenView = ScreenView.TRACKING
                            Toast.makeText(
                                context,
                                if (currentLanguage == AppLanguage.AMHARIC) "ትዕዛዝዎ በቻፓ ተረጋግጧል!" else "Order Verified & Confirmed via Chapa!",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    )
                }

                ScreenView.ADDRESS_DETAILS -> {
                    DeliveryAddressScreen(
                        initialAddress = selectedDeliveryAddressDetails,
                        currentLanguage = currentLanguage,
                        onBackClick = {
                            currentScreenView = ScreenView.CHECKOUT
                        },
                        onSaveAddress = { savedAddress ->
                            selectedDeliveryAddressDetails = savedAddress
                            activeDeliveryAddress = savedAddress.addressLine
                            currentScreenView = ScreenView.CHECKOUT
                        }
                    )
                }

                ScreenView.CHAPA_PAYMENT -> {
                    ChapaPaymentScreen(
                        cartItems = cartItems,
                        deliveryAddress = selectedDeliveryAddressDetails,
                        deliveryOption = checkoutDeliveryOption,
                        pricing = checkoutPricing,
                        currentLanguage = currentLanguage,
                        initialFullName = userNameState,
                        initialPrimaryPhone = userPhoneState,
                        paymentBackend = DefaultChapaPaymentBackend(),
                        onBackClick = {
                            currentScreenView = ScreenView.CHECKOUT
                        },
                        onChangeAddressClick = {
                            currentScreenView = ScreenView.ADDRESS_DETAILS
                        },
                        onPaymentVerified = { txRef, name, phone ->
                            activeDeliveryAddress = selectedDeliveryAddressDetails.addressLine
                            cartItems.clear()
                            selectedNavTab = NavTab.ORDERS
                            currentScreenView = ScreenView.TRACKING
                            Toast.makeText(
                                context,
                                if (currentLanguage == AppLanguage.AMHARIC) "ክፍያዎ በቻፓ በስኬት ተረጋግጧል! (TxRef: $txRef)" else "Payment Verified via Chapa! (TxRef: $txRef)",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    )
                }

                ScreenView.TRACKING -> {
                    OrderTrackingScreen(
                        currentLanguage = currentLanguage,
                        deliveryAddress = activeDeliveryAddress,
                        onBackClick = {
                            selectedNavTab = NavTab.HOME
                            currentScreenView = ScreenView.HOME
                        }
                    )
                }

                ScreenView.PROFILE -> {
                    ProfileScreen(
                        currentLanguage = currentLanguage,
                        userName = userNameState,
                        userEmail = userEmailState,
                        userPhone = userPhoneState,
                        onBackClick = {
                            selectedNavTab = NavTab.HOME
                            currentScreenView = ScreenView.HOME
                        },
                        onLanguageToggle = {
                            currentLanguage = currentLanguage.toggle()
                        },
                        onNavigateToFavorites = {
                            currentScreenView = ScreenView.FAVORITES
                        },
                        onNavigateToOrders = {
                            currentScreenView = ScreenView.ORDER_HISTORY
                        },
                        onSaveProfileDetails = { newName, newEmail, newPhone ->
                            saveUserSession(newEmail, newPhone)
                            userNameState = newName
                        },
                        onLogoutClick = {
                            logoutUser()
                        }
                    )
                }

                ScreenView.FAVORITES -> {
                    FavoritesScreen(
                        favoriteIds = favorites,
                        currentLanguage = currentLanguage,
                        onBackClick = {
                            currentScreenView = ScreenView.PROFILE
                        },
                        onFavoriteToggle = { dish ->
                            if (favorites.contains(dish.id)) favorites.remove(dish.id)
                            else favorites.add(dish.id)
                        },
                        onAddToCart = { dish -> addToCart(dish) },
                        onCardClick = { dish -> selectedDetailItem = dish }
                    )
                }

                ScreenView.ORDER_HISTORY -> {
                    OrderHistoryScreen(
                        currentLanguage = currentLanguage,
                        onBackClick = {
                            currentScreenView = ScreenView.PROFILE
                        },
                        onReorderClick = { order ->
                            order.items.forEach { addToCart(it.menuItem, it.quantity) }
                            selectedNavTab = NavTab.CART
                            currentScreenView = ScreenView.CART
                        }
                    )
                }
            }
        }
    }

    // Modal Food Detail Dialog
    selectedDetailItem?.let { item ->
        FoodDetailDialog(
            item = item,
            currentLanguage = currentLanguage,
            onDismiss = { selectedDetailItem = null },
            onAddToCart = { menuItem, qty ->
                addToCart(menuItem, qty)
                selectedNavTab = NavTab.CART
                currentScreenView = ScreenView.CART
            }
        )
    }

    // Filter Dialog
    if (isFilterDialogOpen) {
        FilterDialog(
            currentLanguage = currentLanguage,
            selectedCategoryId = selectedCategoryId,
            onApplyFilter = { catId ->
                selectedCategoryId = catId
                currentScreenView = ScreenView.MENU
            },
            onDismiss = { isFilterDialogOpen = false }
        )
    }
}
