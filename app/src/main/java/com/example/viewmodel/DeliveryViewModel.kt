package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.DeliveryRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

class DeliveryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: DeliveryRepository

    // Database Flows
    val allProducts: StateFlow<List<Product>>
    val allCategories: StateFlow<List<Category>>
    val allOrders: StateFlow<List<OrderRecord>>
    val allSettings: StateFlow<List<SystemSetting>>

    // Current State
    val currentUser = MutableStateFlow<UserAccount?>(null)
    val currentRole = MutableStateFlow<String>("Customer") // Customer, Admin, DeliveryBoy
    val activeScreen = MutableStateFlow<String>("auth") // auth, home, cart, checkout, tracking, admin, delivery, settings, product_details, reports, reviews

    // Shopping Cart (Product to Quantity Map)
    private val _cart = MutableStateFlow<Map<Product, Int>>(emptyMap())
    val cart: StateFlow<Map<Product, Int>> = _cart.asStateFlow()

    // Coupon / Promo Code
    val appliedCoupon = MutableStateFlow<String>("")
    val discountPercent = MutableStateFlow(0)

    // Search and Filters
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow<Category?>(null)
    val maxPriceFilter = MutableStateFlow<Float?>(null)
    val selectedBrand = MutableStateFlow<String?>(null)

    // Selected Product for Details Screen
    val selectedProduct = MutableStateFlow<Product?>(null)

    // Current Active Order for Tracking Screen
    val activeTrackingOrder = MutableStateFlow<OrderRecord?>(null)

    // Notifications List
    private val _notifications = MutableStateFlow<List<String>>(emptyList())
    val notifications: StateFlow<List<String>> = _notifications.asStateFlow()

    // GPS Location States
    val hasGpsPermission = MutableStateFlow<Boolean?>(null) // null = not asked, true = granted, false = denied
    val currentLatitude = MutableStateFlow(0.0)
    val currentLongitude = MutableStateFlow(0.0)
    val currentAccuracy = MutableStateFlow(0.0)
    val isLocationInsideHaluaghat = MutableStateFlow<Boolean?>(null)
    val locationErrorMsg = MutableStateFlow<String>("")

    // GPS Simulation helper
    val isSimulatedLocation = MutableStateFlow(true)

    // Order Live Delivery Boy Simulation Status
    val deliveryBoyLat = MutableStateFlow(25.1200)
    val deliveryBoyLng = MutableStateFlow(90.3400)
    val distanceRemainingKm = MutableStateFlow(2.4)
    val trackingEtaMinutes = MutableStateFlow(25)

    init {
        val database = AppDatabase.getDatabase(application)
        repository = DeliveryRepository(database)

        // Seed DB on launch
        viewModelScope.launch {
            repository.seedDatabase()
        }

        // Initialize flows from database
        allProducts = repository.allProducts.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allCategories = repository.allCategories.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allOrders = repository.allOrders.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allSettings = repository.allSettings.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Add initial system notification
        addNotification("হালুয়াঘাট হোম ডেলিভারিতে স্বাগতম! আমাদের নতুন কুুপন HALUA10 ব্যবহার করে ১০% ডিসকাউন্ট পান।")
    }

    // Role switcher helper (for testing purposes)
    fun switchRoleAndUser(role: String) {
        currentRole.value = role
        viewModelScope.launch {
            when (role) {
                "Admin" -> {
                    currentUser.value = repository.getUserById("admin")
                    activeScreen.value = "admin"
                }
                "DeliveryBoy" -> {
                    currentUser.value = repository.getUserById("delivery1")
                    activeScreen.value = "delivery"
                }
                "Customer" -> {
                    currentUser.value = repository.getUserById("customer_demo")
                    activeScreen.value = "home"
                }
            }
        }
    }

    // Auth functions
    fun login(phone: String, role: String) {
        viewModelScope.launch {
            val user = if (role == "Admin") {
                repository.getUserById("admin")
            } else if (role == "DeliveryBoy") {
                repository.getUserById("delivery1")
            } else {
                repository.getUserById("customer_demo")
            }

            currentUser.value = user ?: UserAccount(
                id = if (role == "Admin") "admin" else if (role == "DeliveryBoy") "delivery1" else "customer_demo",
                name = if (role == "Admin") "সাকিব আল হাসান" else if (role == "DeliveryBoy") "রাশেদুল হাসান" else "মো: ইলিয়াস হোসেন",
                phone = phone,
                role = role,
                address = "হালুয়াঘাট"
            )
            currentRole.value = role
            activeScreen.value = when (role) {
                "Admin" -> "admin"
                "DeliveryBoy" -> "delivery"
                else -> "home"
            }
            addNotification("${currentUser.value?.name} হিসেবে সফলভাবে লগইন করেছেন।")
        }
    }

    fun logout() {
        currentUser.value = null
        currentRole.value = "Customer"
        _cart.value = emptyMap()
        appliedCoupon.value = ""
        discountPercent.value = 0
        activeScreen.value = "auth"
    }

    fun registerCustomer(name: String, phone: String, village: String, union: String, notes: String) {
        viewModelScope.launch {
            val newUser = UserAccount(
                id = "cust_" + UUID.randomUUID().toString().take(6),
                name = name,
                phone = phone,
                village = village,
                unionName = union,
                landmark = notes,
                role = "Customer",
                address = "$village, $union, হালুয়াঘাট"
            )
            repository.insertUser(newUser)
            currentUser.value = newUser
            currentRole.value = "Customer"
            activeScreen.value = "home"
            addNotification("আপনার অ্যাকাউন্ট সফলভাবে তৈরি হয়েছে। স্বাগতম, $name!")
        }
    }

    // Shopping Cart Operations
    fun addToCart(product: Product) {
        val currentMap = _cart.value.toMutableMap()
        val currentQty = currentMap[product] ?: 0
        if (currentQty < product.stock) {
            currentMap[product] = currentQty + 1
            _cart.value = currentMap
            addNotification("${product.nameBn} কার্টে যোগ করা হয়েছে।")
        } else {
            addNotification("দুঃখিত, স্টক সীমাবদ্ধতা! মাত্র ${product.stock} টি পণ্য আছে।")
        }
    }

    fun updateCartQuantity(product: Product, quantity: Int) {
        val currentMap = _cart.value.toMutableMap()
        if (quantity <= 0) {
            currentMap.remove(product)
        } else if (quantity <= product.stock) {
            currentMap[product] = quantity
        } else {
            addNotification("দুঃখিত, স্টক সীমাবদ্ধতা! সর্বোচ্চ ${product.stock} টি নিতে পারবেন।")
        }
        _cart.value = currentMap
    }

    fun removeFromCart(product: Product) {
        val currentMap = _cart.value.toMutableMap()
        currentMap.remove(product)
        _cart.value = currentMap
    }

    fun clearCart() {
        _cart.value = emptyMap()
    }

    fun applyCoupon(code: String): Boolean {
        if (code.uppercase() == "HALUA10") {
            appliedCoupon.value = code.uppercase()
            discountPercent.value = 10
            addNotification("কুপন কোড সফলভাবে প্রয়োগ করা হয়েছে! ১০% ডিসকাউন্ট পেয়েছেন।")
            return true
        }
        addNotification("দুঃখিত, ভুল কুপন কোড!")
        return false
    }

    // Calculation properties
    val cartSubtotal: Double
        get() = _cart.value.entries.sumOf { (product, qty) ->
            val price = if (product.offerPrice > 0) product.offerPrice else product.price
            price * qty
        }

    val cartDiscount: Double
        get() = (cartSubtotal * discountPercent.value) / 100.0

    val deliveryCharge: Double
        get() = if (_cart.value.isEmpty()) 0.0 else 30.0 // Default 30 BDT

    val cartTotal: Double
        get() = cartSubtotal - cartDiscount + deliveryCharge

    // Notifications Manager
    fun addNotification(message: String) {
        val currentList = _notifications.value.toMutableList()
        currentList.add(0, message)
        _notifications.value = currentList
    }

    fun clearNotifications() {
        _notifications.value = emptyList()
    }

    // GPS & Service Area Check (MANDATORY)
    fun requestLocationCheck(simulateSuccess: Boolean) {
        isSimulatedLocation.value = true
        if (simulateSuccess) {
            hasGpsPermission.value = true
            currentLatitude.value = 25.1244 // Inside Haluaghat Upazila
            currentLongitude.value = 90.3475
            currentAccuracy.value = 8.5
            isLocationInsideHaluaghat.value = true
            locationErrorMsg.value = ""
        } else {
            // Simulated failure or outside location
            hasGpsPermission.value = true
            currentLatitude.value = 24.3745 // Mymensingh Sadar (Outside Haluaghat)
            currentLongitude.value = 90.4125
            currentAccuracy.value = 12.0
            isLocationInsideHaluaghat.value = false
            locationErrorMsg.value = "দুঃখিত, বর্তমানে আপনার এলাকায় ডেলিভারি দেওয়া হয় না।"
        }
    }

    fun denyGpsPermission() {
        hasGpsPermission.value = false
        isLocationInsideHaluaghat.value = false
        locationErrorMsg.value = "লাইভ লোকেশন না দিলে অর্ডার করা যাবে না"
    }

    // Checkout and Order Placement
    fun placeOrder(
        alternativePhone: String,
        division: String,
        district: String,
        upazila: String,
        union: String,
        village: String,
        landmark: String,
        notes: String,
        paymentMethod: String
    ) {
        viewModelScope.launch {
            val user = currentUser.value ?: return@launch
            val orderId = "HHD-${1000 + Random().nextInt(9000)}"
            val invoiceNo = "INV-2026-${100000 + Random().nextInt(900000)}"

            // Serialize cart items to string
            val itemsString = _cart.value.entries.joinToString("|") { (prod, qty) ->
                val finalPrice = if (prod.offerPrice > 0) prod.offerPrice else prod.price
                "${prod.nameBn}:$qty:$finalPrice"
            }

            val fullAddress = "$village, $union, $upazila, $district, $division. (ল্যান্ডমার্ক: $landmark)"

            val newOrder = OrderRecord(
                orderIdStr = orderId,
                invoiceNumber = invoiceNo,
                customerId = user.id,
                customerName = user.name,
                customerPhone = user.phone,
                customerAddress = fullAddress,
                itemsSummary = itemsString,
                subtotal = cartSubtotal,
                discountAmount = cartDiscount,
                deliveryCharge = deliveryCharge,
                total = cartTotal,
                status = "Pending",
                paymentMethod = paymentMethod,
                paymentStatus = if (paymentMethod == "Cash On Delivery") "Unpaid" else "Paid",
                latitude = currentLatitude.value,
                longitude = currentLongitude.value,
                accuracy = currentAccuracy.value,
                mapsLink = "https://maps.google.com/?q=${currentLatitude.value},${currentLongitude.value}",
                deviceModel = android.os.Build.MODEL,
                browserName = "Android Native App",
                notes = notes
            )

            // Deduct stock
            for ((prod, qty) in _cart.value) {
                val updatedProd = prod.copy(stock = (prod.stock - qty).coerceAtLeast(0))
                repository.updateProduct(updatedProd)
            }

            // Insert to DB
            val insertedId = repository.insertOrder(newOrder)
            val insertedOrder = repository.getOrderById(insertedId)

            activeTrackingOrder.value = insertedOrder
            clearCart()
            appliedCoupon.value = ""
            discountPercent.value = 0

            activeScreen.value = "tracking"
            addNotification("আপনার অর্ডার সফলভাবে প্লেস করা হয়েছে! অর্ডার আইডি: $orderId")

            // Start delivery tracking simulation
            startTrackingSimulation(insertedId)
        }
    }

    // Realtime Order Status Simulator (from Store to Customer)
    private fun startTrackingSimulation(orderDbId: Long) {
        viewModelScope.launch {
            // Step 1: Confirm order after 10 seconds
            delay(10000)
            repository.updateOrderStatus(orderDbId, "Confirmed")
            updateActiveTrackingOrder(orderDbId)
            addNotification("আপনার অর্ডারটি কনফার্ম করা হয়েছে। প্রস্তুতি চলছে।")

            // Step 2: Preparing order after 15 seconds
            delay(12000)
            repository.updateOrderStatus(orderDbId, "Preparing")
            updateActiveTrackingOrder(orderDbId)
            addNotification("আপনার অর্ডার করা পণ্য প্রস্তুত করা হচ্ছে।")

            // Step 3: Packing order
            delay(10000)
            repository.updateOrderStatus(orderDbId, "Packed")
            updateActiveTrackingOrder(orderDbId)
            addNotification("পণ্য সুন্দরভাবে প্যাকেট করা সম্পন্ন হয়েছে।")

            // Step 4: Assigning Delivery Boy
            delay(8000)
            repository.assignDeliveryBoy(orderDbId, "delivery1", "রাশেদুল হাসান", "Assigned")
            updateActiveTrackingOrder(orderDbId)
            addNotification("ডেলিভারি চালক রাশেদুল হাসান-কে আপনার অর্ডার অ্যাসাইন করা হয়েছে।")

            // Step 5: Picked Up and On the Way
            delay(10000)
            repository.updateOrderStatus(orderDbId, "OnTheWay")
            updateActiveTrackingOrder(orderDbId)
            addNotification("ডেলিভারি চালক পণ্য নিয়ে আপনার ঠিকানার দিকে রওনা হয়েছেন।")

            // Start GPS live tracking simulation on Map
            simulateDeliveryBoyMovement(orderDbId)
        }
    }

    private suspend fun updateActiveTrackingOrder(id: Long) {
        val o = repository.getOrderById(id)
        if (activeTrackingOrder.value?.id == id) {
            activeTrackingOrder.value = o
        }
    }

    private suspend fun simulateDeliveryBoyMovement(orderDbId: Long) {
        // Haluaghat coordinates
        // Customer location (Nuton Bazar): 25.1242, 90.3478
        // Store location (Upazila Mor): 25.1180, 90.3420
        val custLat = 25.1242
        val custLng = 90.3478
        var startLat = 25.1180
        var startLng = 90.3420

        val steps = 8
        for (i in 1..steps) {
            delay(6000)
            val ratio = i.toDouble() / steps
            val currentLat = startLat + (custLat - startLat) * ratio
            val currentLng = startLng + (custLng - startLng) * ratio

            deliveryBoyLat.value = currentLat
            deliveryBoyLng.value = currentLng
            distanceRemainingKm.value = (2.4 * (1.0 - ratio)).coerceAtLeast(0.0)
            trackingEtaMinutes.value = (15 * (1.0 - ratio)).toInt().coerceAtLeast(1)

            if (i == steps - 2) {
                repository.updateOrderStatus(orderDbId, "NearYou")
                updateActiveTrackingOrder(orderDbId)
                addNotification("ডেলিভারি চালক আপনার খুব কাছাকাছি পৌঁছে গেছেন!")
            }
        }

        // Deliver Order (requires OTP verify in delivery panel, but auto-simulate for customer if they just watch)
        delay(8000)
        repository.updateOrderStatus(orderDbId, "Delivered")
        repository.updatePaymentStatus(orderDbId, "Paid")
        updateActiveTrackingOrder(orderDbId)
        addNotification("আপনার অর্ডারটি সফলভাবে ডেলিভারি দেওয়া হয়েছে। আমাদের সাথে থাকার জন্য ধন্যবাদ!")
    }

    // Delivery Boy Panel Actions
    fun deliveryBoyUpdateStatus(orderId: Long, nextStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, nextStatus)
            updateActiveTrackingOrder(orderId)
            addNotification("ডেলিভারি চালক অর্ডার স্ট্যাটাস পরিবর্তন করেছেন: $nextStatus")
        }
    }

    fun verifyDeliveryOtp(orderId: Long, otp: String): Boolean {
        if (otp == "1234" || otp == "5678") {
            viewModelScope.launch {
                repository.updateOrderStatus(orderId, "Delivered")
                repository.updatePaymentStatus(orderId, "Paid")
                updateActiveTrackingOrder(orderId)
                addNotification("ডেলিভারি চালক ওটিপি যাচাই করে অর্ডার ডেলিভারি নিশ্চিত করেছেন।")
            }
            return true
        }
        return false
    }

    // Admin product list alterations
    fun addNewProduct(product: Product) {
        viewModelScope.launch {
            repository.insertProduct(product)
            addNotification("পণ্য ${product.nameBn} সফলভাবে যুক্ত করা হয়েছে।")
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            addNotification("পণ্য ${product.nameBn} সফলভাবে মুছে ফেলা হয়েছে।")
        }
    }

    fun duplicateProduct(product: Product) {
        viewModelScope.launch {
            val dup = product.copy(
                id = 0,
                nameBn = "${product.nameBn} (কপি)",
                nameEn = "${product.nameEn} (Copy)",
                sku = "${product.sku}-COPY"
            )
            repository.insertProduct(dup)
            addNotification("পণ্য ${product.nameBn} ডুপ্লিকেট করা হয়েছে।")
        }
    }

    fun updateSettings(key: String, value: String) {
        viewModelScope.launch {
            repository.insertSetting(SystemSetting(key, value))
            addNotification("সেটিং $key আপডেট করা হয়েছে।")
        }
    }

    // Add Review
    fun addProductReview(productId: Long, customerName: String, rating: Int, text: String) {
        viewModelScope.launch {
            val r = ProductReview(
                productId = productId,
                customerName = customerName,
                rating = rating,
                reviewTextBn = text
            )
            repository.insertReview(r)
            addNotification("আপনার মূল্যবান রিভিউ সফলভাবে প্রকাশ করা হয়েছে। ধন্যবাদ!")
        }
    }

    fun getReviewsForProduct(productId: Long): Flow<List<ProductReview>> {
        return repository.getReviewsForProduct(productId)
    }
}
