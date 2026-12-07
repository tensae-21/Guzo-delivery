package com.example.guzoexpress.model

enum class AppLanguage(val code: String, val displayName: String, val flag: String) {
    ENGLISH("en", "English", "🇬🇧"),
    AMHARIC("am", "አማርኛ", "🇪🇹");

    fun toggle(): AppLanguage = if (this == ENGLISH) AMHARIC else ENGLISH
}

object AppStrings {
    fun get(en: String, am: String, language: AppLanguage): String {
        return if (language == AppLanguage.AMHARIC) am else en
    }

    // Top Navigation & Branding
    fun hotelName(lang: AppLanguage) = get("GuzoExpress Delivery", "ጉዞኤክስፕረስ ደሊቨሪ", lang)
    fun hotelSubtitle(lang: AppLanguage) = get("Express Food & Hotel Delivery", "ፈጣን ምግብ እና ሆቴል ማድረሻ", lang)
    fun location(lang: AppLanguage) = get("Dilla, Ethiopia", "ዲላ፣ ኢትዮጵያ", lang)
    fun starRating(lang: AppLanguage) = get("5-STAR EXPRESS", "ባለ 5-ኮከብ ፈጣን", lang)

    // Homepage Hero & Welcome
    fun welcomeMsg(lang: AppLanguage) = get("Welcome to GuzoExpress Delivery", "እንኳን ወደ ጉዞኤክስፕረስ ደሊቨሪ በደህና መጡ", lang)
    fun luxuryTagline(lang: AppLanguage) = get("A Taste of Quality, Delivered to You", "ጣፋጭ ምግብ፣ እስከ እርስዎ ደጃፍ", lang)
    fun featureDeliciousFood(lang: AppLanguage) = get("Delicious Food", "ጣፋጭ ምግቦች", lang)
    fun featureFastDelivery(lang: AppLanguage) = get("Fast Delivery", "ፈጣን ማድረሻ", lang)
    fun featureSafeSecure(lang: AppLanguage) = get("Safe & Secure", "አስተማማኝ", lang)

    fun welcomeBack(lang: AppLanguage) = get("Welcome Back to GuzoExpress!", "እንኳን ወደ ጉዞኤክስፕረስ ደሊቨሪ በደህና መጡ!", lang)
    fun rememberMe(lang: AppLanguage) = get("Remember Me", "አስታውሰኝ", lang)
    fun agreeTerms(lang: AppLanguage) = get("I agree to the Terms & Conditions", "በአገልግሎት ውሉ ተስማምቻለሁ", lang)

    fun heroHeading(lang: AppLanguage) = get("Delicious Food, Delivered with Love!", "ጣፋጭ ምግብ፣ በፍቅር የተዘጋጀ!", lang)
    fun heroSubheading(lang: AppLanguage) = get("Welcome to GuzoExpress Delivery", "እንኳን ወደ ጉዞኤክስፕረስ ደሊቨሪ በደህና መጡ", lang)
    fun welcomeDescription(lang: AppLanguage) = get(
        "Experience delicious food, exceptional service, and premium dining. Order your favorite meals and enjoy fast delivery directly to your doorstep.",
        "ጣፋጭ ምግቦችን፣ ድንቅ አገልግሎት እና የላቀ መስተንግዶን ይለማመዱ። የሚወዱትን ምግብ ይዘዙ እና ፈጣን ማድረሻ ድረስ ያግኙ።",
        lang
    )
    fun professionalHotelDesc(lang: AppLanguage) = get(
        "Located in the vibrant heart of Dilla, Ethiopia, GuzoExpress Delivery is renowned for its world-class express service, masterfully prepared Ethiopian cultural dishes, international gourmet cuisine, and 24/7 express delivery.",
        "በዲላ ከተማ እምብርት ላይ የሚገኘው ጉዞኤክስፕረስ ደሊቨሪ በከፍተኛ ደረጃ መስተንግዶው፣ በባህላዊ እና የአለም አቀፍ ጣፋጭ ምግቦቹ እና በ24/7 ፈጣን ማድረሻ አገልግሎቱ ይታወቃል።",
        lang
    )
    fun orderNow(lang: AppLanguage) = get("Order Now", "አሁኑኑ ይዘዙ", lang)
    fun exploreMenu(lang: AppLanguage) = get("Explore Menu", "ሜኑ ይመልከቱ", lang)
    fun code(lang: AppLanguage) = get("Code", "ኮድ", lang)

    // Search
    fun searchPlaceholder(lang: AppLanguage) = get("Search food, drinks, desserts...", "ምግብ፣ መጠጥ፣ ጣፋጭ ይፈልጉ...", lang)
    fun filter(lang: AppLanguage) = get("Filter", "አጣራ", lang)

    // Headings
    fun foodCategories(lang: AppLanguage) = get("Food Categories", "የምግብ ዓይነቶች", lang)
    fun popularDishes(lang: AppLanguage) = get("Popular Dishes", "ተወዳጅ ምግቦች", lang)
    fun specialOffers(lang: AppLanguage) = get("Special Offers & Discounts", "ልዩ ቅናሾች እና ስጦታዎች", lang)
    fun recommended(lang: AppLanguage) = get("Recommended for You", "ለእርስዎ የተመረጡ", lang)
    fun seeAll(lang: AppLanguage) = get("See All", "ሁሉንም ይመልከቱ", lang)

    // Bottom Navigation
    fun navHome(lang: AppLanguage) = get("Home", "መነሻ", lang)
    fun navCategories(lang: AppLanguage) = get("Categories", "ዓይነቶች", lang)
    fun navCart(lang: AppLanguage) = get("Cart", "ካርት", lang)
    fun navOrders(lang: AppLanguage) = get("Orders", "ትዕዛዞች", lang)
    fun navProfile(lang: AppLanguage) = get("Profile", "ፕሮፋይል", lang)

    // Common Buttons & Labels
    fun addToCart(lang: AppLanguage) = get("Add to Cart", "ወደ ካርት ጨምር", lang)
    fun checkout(lang: AppLanguage) = get("Checkout", "ክፍያ ፈጽም", lang)
    fun total(lang: AppLanguage) = get("Total", "ጠቅላላ", lang)
    fun currency(lang: AppLanguage) = get("ETB", "ብር", lang)
    fun prepTime(lang: AppLanguage) = get("20-30 min", "ከ20-30 ደቂቃ", lang)
    fun rating(lang: AppLanguage) = get("Rating", "ደረጃ", lang)

    // Cart & Checkout
    fun myCart(lang: AppLanguage) = get("Shopping Cart", "የእርስዎ ካርት", lang)
    fun emptyCart(lang: AppLanguage) = get("Your cart is empty", "ካርትዎ ባዶ ነው", lang)
    fun startOrdering(lang: AppLanguage) = get("Start Ordering Food", "ምግብ ማዘዝ ይጀምሩ", lang)
    fun subtotal(lang: AppLanguage) = get("Subtotal", "ንዑስ ጠቅላላ", lang)
    fun deliveryFee(lang: AppLanguage) = get("Delivery Fee", "የማድረሻ ክፍያ", lang)
    fun discount(lang: AppLanguage) = get("Discount (20% OFF)", "ቅናሽ (20%)", lang)
    fun promoCodeHint(lang: AppLanguage) = get("Enter promo code (e.g. GUZO20)", "የፕሮሞ ኮድ ያስገቡ (ምሳሌ፡ GUZO20)", lang)
    fun apply(lang: AppLanguage) = get("Apply", "ተግብር", lang)
    fun proceedToCheckout(lang: AppLanguage) = get("Proceed to Checkout", "ወደ ክፍያ ቀጥል", lang)

    // Checkout Details
    fun checkoutTitle(lang: AppLanguage) = get("Checkout & Payment", "ክፍያ እና ማድረሻ", lang)
    fun deliveryOption(lang: AppLanguage) = get("Delivery Destination", "የማድረሻ ቦታ", lang)
    fun hotelRoomDelivery(lang: AppLanguage) = get("GuzoExpress Express Delivery", "የጉዞኤክስፕረስ ፈጣን ማድረሻ", lang)
    fun cityDelivery(lang: AppLanguage) = get("Dilla City Home/Office Delivery", "ዲላ ከተማ ቤት/ቢሮ ማድረሻ", lang)
    fun roomNumber(lang: AppLanguage) = get("Room / Suite Number", "የክፍል ቁጥር", lang)
    fun roomPlaceholder(lang: AppLanguage) = get("e.g. Room 304, VIP Suite 2", "ምሳሌ፡ ክፍል 304፣ ቪአይፒ 2", lang)
    fun addressLabel(lang: AppLanguage) = get("Delivery Address / Landmark", "የማድረሻ አድራሻ / ምልክት", lang)
    fun addressPlaceholder(lang: AppLanguage) = get("e.g. Near Dilla University Main Campus", "ምሳሌ፡ ዲላ ዩኒቨርሲቲ ዋና ጊቢ አጠገብ", lang)
    fun phoneLabel(lang: AppLanguage) = get("Phone Number", "ስልክ ቁጥር", lang)
    fun phonePlaceholder(lang: AppLanguage) = get("+251 9... or 09...", "+251 9... ወይም 09...", lang)
    fun paymentMethod(lang: AppLanguage) = get("Payment Method", "የክፍያ መንገድ", lang)
    fun telebirr(lang: AppLanguage) = get("Telebirr (ቴሌብር)", "ቴሌብር (Telebirr)", lang)
    fun cbeBirr(lang: AppLanguage) = get("CBE Birr (ሲቢኢ ብር)", "ሲቢኢ ብር (CBE Birr)", lang)
    fun cashOnDelivery(lang: AppLanguage) = get("Cash on Delivery", "በእጅ ላይ ክፍያ", lang)
    fun placeOrder(lang: AppLanguage) = get("Place Order Now", "ትዕዛዝ አስተላልፍ", lang)

    // Order Tracking
    fun trackOrder(lang: AppLanguage) = get("Order Status & Tracking", "የትዕዛዝ ሁኔታ መከታተያ", lang)
    fun orderPlaced(lang: AppLanguage) = get("Order Placed", "ትዕዛዝ ተቀብለናል", lang)
    fun kitchenPreparing(lang: AppLanguage) = get("Kitchen Preparing", "ወጥ ቤት እየተዘጋጀ ነው", lang)
    fun outForDelivery(lang: AppLanguage) = get("Out for Delivery", "በማድረስ ላይ ነው", lang)
    fun delivered(lang: AppLanguage) = get("Delivered with Love", "በደስታ ደርሷል", lang)
    fun estimatedTime(lang: AppLanguage) = get("Est. Arrival: 25 Mins", "የሚደርስበት ጊዜ: 25 ደቂቃ", lang)
    fun callHotel(lang: AppLanguage) = get("Call GuzoExpress Support (+251 46 331 2233)", "ደውል (+251 46 331 2233)", lang)

    // Profile & Orders
    fun guestProfile(lang: AppLanguage) = get("GuzoExpress Guest Profile", "የጉዞኤክስፕረስ እንግዳ ፕሮፋይል", lang)
    fun languagePreference(lang: AppLanguage) = get("App Language", "የመተግበሪያ ቋንቋ", lang)
    fun orderHistory(lang: AppLanguage) = get("Order History", "የቀደሙ ትዕዛዞች", lang)
    fun favorites(lang: AppLanguage) = get("My Favorite Dishes", "የምወዳቸው ምግቦች", lang)
    fun support(lang: AppLanguage) = get("Customer Support & Front Desk", "የደብዳቤና የእንግዳ ተቀባይ ስልክ", lang)
    fun logout(lang: AppLanguage) = get("Log Out", "ውጣ", lang)
}
