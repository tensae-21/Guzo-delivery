package com.example.guzoexpress.data

import android.net.Uri
import android.util.Log
import com.example.guzoexpress.model.FoodCategory
import com.example.guzoexpress.model.MenuItem
import com.example.guzoexpress.model.OrderHistoryRecord
import com.example.guzoexpress.model.SampleData
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.storage

object FirebaseRepository {
    private const val TAG = "FirebaseRepository"

    private const val COLLECTION_CATEGORIES = "menu_categories"
    private const val COLLECTION_ITEMS = "menu_items"
    private const val COLLECTION_ORDERS = "orders"

    // Safe lazy initialization to prevent crashes if google-services.json is missing
    private val isFirebaseInitialized: Boolean
        get() = try {
            FirebaseApp.getApps(FirebaseApp.getInstance().applicationContext).isNotEmpty()
        } catch (e: Exception) {
            false
        }

    /**
     * 1. Synchronize All Local Sample Menu Items & Categories to Cloud Firestore
     */
    fun syncSampleDataToFirestore(onComplete: (Boolean) -> Unit) {
        if (!isFirebaseInitialized) {
            Log.w(TAG, "Firestore unavailable, using local sample data.")
            onComplete(false)
            return
        }

        try {
            val firestore = Firebase.firestore
            val categoryBatch = firestore.batch()
            SampleData.categories.forEach { category ->
                val docRef = firestore.collection(COLLECTION_CATEGORIES).document(category.id)
                val map = hashMapOf(
                    "id" to category.id,
                    "name" to category.name,
                    "nameAm" to category.nameAm,
                    "iconName" to category.iconName,
                    "iconType" to category.iconType,
                    "imageUrl" to (category.imageUrl ?: ""),
                    "dishCount" to category.dishCount
                )
                categoryBatch.set(docRef, map, SetOptions.merge())
            }

            categoryBatch.commit().addOnSuccessListener {
                val itemBatch = firestore.batch()
                SampleData.menuItems.forEach { item ->
                    val docRef = firestore.collection(COLLECTION_ITEMS).document(item.id)
                    val itemMap = hashMapOf(
                        "id" to item.id,
                        "name" to item.name,
                        "nameAm" to item.nameAm,
                        "category" to item.category,
                        "categoryAm" to item.categoryAm,
                        "categoryId" to item.categoryId,
                        "description" to item.description,
                        "descriptionAm" to item.descriptionAm,
                        "price" to item.price,
                        "currency" to item.currency,
                        "rating" to item.rating,
                        "reviewCount" to item.reviewCount,
                        "prepTime" to item.prepTime,
                        "calories" to item.calories,
                        "isPopular" to item.isPopular,
                        "isChefSpecial" to item.isChefSpecial,
                        "isRecommended" to item.isRecommended,
                        "badge" to (item.badge ?: ""),
                        "iconType" to item.iconType,
                        "imageUrl" to (item.imageUrl ?: "")
                    )
                    itemBatch.set(docRef, itemMap, SetOptions.merge())
                }

                itemBatch.commit().addOnSuccessListener {
                    onComplete(true)
                }.addOnFailureListener {
                    onComplete(false)
                }
            }.addOnFailureListener {
                onComplete(false)
            }
        } catch (e: Exception) {
            onComplete(false)
        }
    }

    /**
     * 2. Fetch Food Categories from Cloud Firestore with Local Fallback
     */
    fun fetchCategories(
        onSuccess: (List<FoodCategory>) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!isFirebaseInitialized) {
            onSuccess(SampleData.categories)
            return
        }

        try {
            Firebase.firestore.collection(COLLECTION_CATEGORIES)
                .get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot == null || snapshot.isEmpty) {
                        onSuccess(SampleData.categories)
                    } else {
                        val list = snapshot.documents.mapNotNull { doc ->
                            try {
                                FoodCategory(
                                    id = doc.getString("id") ?: doc.id,
                                    name = doc.getString("name") ?: "",
                                    nameAm = doc.getString("nameAm") ?: "",
                                    iconName = doc.getString("iconName") ?: "restaurant",
                                    iconType = doc.getString("iconType") ?: "default",
                                    imageUrl = doc.getString("imageUrl")?.takeIf { it.isNotBlank() },
                                    dishCount = doc.getLong("dishCount")?.toInt() ?: 10
                                )
                            } catch (e: Exception) {
                                null
                            }
                        }
                        onSuccess(if (list.isNotEmpty()) list else SampleData.categories)
                    }
                }
                .addOnFailureListener {
                    onSuccess(SampleData.categories)
                }
        } catch (e: Exception) {
            onSuccess(SampleData.categories)
        }
    }

    /**
     * 3. Fetch Menu Items from Cloud Firestore with Local Fallback
     */
    fun fetchMenuItems(
        onSuccess: (List<MenuItem>) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!isFirebaseInitialized) {
            onSuccess(SampleData.menuItems)
            return
        }

        try {
            Firebase.firestore.collection(COLLECTION_ITEMS)
                .get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot == null || snapshot.isEmpty) {
                        onSuccess(SampleData.menuItems)
                    } else {
                        val list = snapshot.documents.mapNotNull { doc ->
                            try {
                                MenuItem(
                                    id = doc.getString("id") ?: doc.id,
                                    name = doc.getString("name") ?: "",
                                    nameAm = doc.getString("nameAm") ?: "",
                                    category = doc.getString("category") ?: "",
                                    categoryAm = doc.getString("categoryAm") ?: "",
                                    categoryId = doc.getString("categoryId") ?: "all",
                                    description = doc.getString("description") ?: "",
                                    descriptionAm = doc.getString("descriptionAm") ?: "",
                                    price = doc.getDouble("price") ?: 0.0,
                                    currency = doc.getString("currency") ?: "ETB",
                                    rating = doc.getDouble("rating") ?: 4.8,
                                    reviewCount = doc.getLong("reviewCount")?.toInt() ?: 100,
                                    prepTime = doc.getString("prepTime") ?: "20-30 min",
                                    calories = doc.getString("calories") ?: "450 kcal",
                                    isPopular = doc.getBoolean("isPopular") ?: false,
                                    isChefSpecial = doc.getBoolean("isChefSpecial") ?: false,
                                    isRecommended = doc.getBoolean("isRecommended") ?: false,
                                    badge = doc.getString("badge")?.takeIf { it.isNotBlank() },
                                    iconType = doc.getString("iconType") ?: "default",
                                    imageUrl = doc.getString("imageUrl")?.takeIf { it.isNotBlank() }
                                )
                            } catch (e: Exception) {
                                null
                            }
                        }
                        onSuccess(if (list.isNotEmpty()) list else SampleData.menuItems)
                    }
                }
                .addOnFailureListener {
                    onSuccess(SampleData.menuItems)
                }
        } catch (e: Exception) {
            onSuccess(SampleData.menuItems)
        }
    }

    /**
     * 4. Upload Food Image to Firebase Cloud Storage
     */
    fun uploadFoodImageToStorage(
        imageUri: Uri,
        imageName: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!isFirebaseInitialized) {
            onError("Firebase Storage not initialized.")
            return
        }

        try {
            val ref = Firebase.storage.reference.child("food_images/$imageName")
            ref.putFile(imageUri)
                .addOnSuccessListener {
                    ref.downloadUrl.addOnSuccessListener { uri ->
                        onSuccess(uri.toString())
                    }.addOnFailureListener { e ->
                        onError("Failed getting download URL: ${e.message}")
                    }
                }
                .addOnFailureListener { e ->
                    onError("Failed uploading image: ${e.message}")
                }
        } catch (e: Exception) {
            onError(e.message ?: "Upload exception")
        }
    }

    /**
     * 5. Save Customer Order into Cloud Firestore
     */
    fun placeOrderInFirestore(
        order: OrderHistoryRecord,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!isFirebaseInitialized) {
            onSuccess()
            return
        }

        try {
            val orderMap = hashMapOf(
                "orderId" to order.orderId,
                "date" to order.date,
                "totalETB" to order.totalETB,
                "status" to order.status,
                "statusAm" to order.statusAm,
                "deliveryAddress" to order.deliveryAddress,
                "itemCount" to order.items.size
            )

            Firebase.firestore.collection(COLLECTION_ORDERS)
                .document(order.orderId)
                .set(orderMap)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { e -> onError(e.message ?: "Failed placing order") }
        } catch (e: Exception) {
            onSuccess()
        }
    }

    /**
     * 6. Save Registered User Profile into Cloud Firestore
     */
    fun saveUserProfile(
        userId: String,
        name: String,
        email: String,
        phone: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        if (!isFirebaseInitialized) {
            onComplete(true)
            return
        }

        try {
            val userMap = hashMapOf(
                "uid" to userId,
                "name" to name,
                "email" to email,
                "phone" to phone,
                "createdAt" to System.currentTimeMillis()
            )

            Firebase.firestore.collection("users")
                .document(userId)
                .set(userMap, SetOptions.merge())
                .addOnSuccessListener {
                    Log.d(TAG, "User profile saved to Firestore successfully.")
                    onComplete(true)
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Error saving user profile: ${e.message}")
                    onComplete(false)
                }
        } catch (e: Exception) {
            onComplete(false)
        }
    }

    /**
     * 7. Fetch User Profile from Cloud Firestore
     */
    fun fetchUserProfile(
        userId: String,
        onSuccess: (name: String, email: String, phone: String) -> Unit,
        onError: (String) -> Unit = {}
    ) {
        if (!isFirebaseInitialized) return

        try {
            Firebase.firestore.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener { doc ->
                    if (doc != null && doc.exists()) {
                        val name = doc.getString("name") ?: "GuzoExpress Guest"
                        val email = doc.getString("email") ?: ""
                        val phone = doc.getString("phone") ?: ""
                        onSuccess(name, email, phone)
                    }
                }
                .addOnFailureListener { e ->
                    onError(e.message ?: "Failed fetching profile")
                }
        } catch (e: Exception) {
            onError(e.message ?: "Exception fetching profile")
        }
    }
}
