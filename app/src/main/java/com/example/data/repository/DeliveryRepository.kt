package com.example.data.repository

import com.example.data.local.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class DeliveryRepository(private val db: AppDatabase) {
    private val productDao = db.productDao()
    private val categoryDao = db.categoryDao()
    private val userDao = db.userDao()
    private val orderDao = db.orderDao()
    private val reviewDao = db.reviewDao()
    private val settingsDao = db.settingsDao()

    // Products
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
    fun getProductsByCategory(categoryId: Long): Flow<List<Product>> = productDao.getProductsByCategory(categoryId)
    fun searchProducts(query: String): Flow<List<Product>> = productDao.searchProducts("%$query%")
    suspend fun getProductById(id: Long): Product? = productDao.getProductById(id)
    suspend fun insertProduct(product: Product): Long = productDao.insertProduct(product)
    suspend fun updateProduct(product: Product) = productDao.updateProduct(product)
    suspend fun deleteProduct(product: Product) = productDao.deleteProduct(product)
    suspend fun deleteProductById(id: Long) = productDao.deleteProductById(id)

    // Categories
    val allCategories: Flow<List<Category>> = categoryDao.getAllCategories()
    suspend fun insertCategory(category: Category): Long = categoryDao.insertCategory(category)
    suspend fun updateCategory(category: Category) = categoryDao.updateCategory(category)
    suspend fun deleteCategory(category: Category) = categoryDao.deleteCategory(category)

    // Users
    suspend fun getUserById(id: String): UserAccount? = userDao.getUserById(id)
    fun getUsersByRole(role: String): Flow<List<UserAccount>> = userDao.getUsersByRole(role)
    suspend fun insertUser(user: UserAccount) = userDao.insertUser(user)
    suspend fun deleteUserById(id: String) = userDao.deleteUserById(id)

    // Orders
    val allOrders: Flow<List<OrderRecord>> = orderDao.getAllOrders()
    fun getOrdersForCustomer(customerId: String): Flow<List<OrderRecord>> = orderDao.getOrdersForCustomer(customerId)
    fun getOrdersForDeliveryBoy(deliveryBoyId: String): Flow<List<OrderRecord>> = orderDao.getOrdersForDeliveryBoy(deliveryBoyId)
    suspend fun getOrderById(id: Long): OrderRecord? = orderDao.getOrderById(id)
    suspend fun insertOrder(order: OrderRecord): Long = orderDao.insertOrder(order)
    suspend fun updateOrderStatus(id: Long, status: String) = orderDao.updateOrderStatus(id, status)
    suspend fun assignDeliveryBoy(id: Long, deliveryBoyId: String, deliveryBoyName: String, status: String) =
        orderDao.assignDeliveryBoy(id, deliveryBoyId, deliveryBoyName, status)
    suspend fun updatePaymentStatus(id: Long, paymentStatus: String) = orderDao.updatePaymentStatus(id, paymentStatus)

    // Reviews
    fun getReviewsForProduct(productId: Long): Flow<List<ProductReview>> = reviewDao.getReviewsForProduct(productId)
    suspend fun insertReview(review: ProductReview): Long = reviewDao.insertReview(review)

    // Settings
    val allSettings: Flow<List<SystemSetting>> = settingsDao.getAllSettings()
    suspend fun getSettingByKey(key: String): String? = settingsDao.getSettingByKey(key)
    suspend fun insertSetting(setting: SystemSetting) = settingsDao.insertSetting(setting)

    // Seeding DB with rich local Haluaghat content
    suspend fun seedDatabase() {
        // Only seed if empty
        val existingCats = allCategories.first()
        if (existingCats.isNotEmpty()) return

        // Seed Categories
        val cats = listOf(
            Category(id = 1, nameBn = "চাল ও ডাল", nameEn = "Rice & Lentils", iconName = "grocery", sortOrder = 1),
            Category(id = 2, nameBn = "শাক-সবজি", nameEn = "Vegetables", iconName = "spa", sortOrder = 2),
            Category(id = 3, nameBn = "মাছ ও মাংস", nameEn = "Fish & Meat", iconName = "restaurant", sortOrder = 3),
            Category(id = 4, nameBn = "দুধ ও ডিম", nameEn = "Dairy & Eggs", iconName = "egg", sortOrder = 4),
            Category(id = 5, nameBn = "তেল ও মসলা", nameEn = "Oil & Spices", iconName = "opacity", sortOrder = 5),
            Category(id = 6, nameBn = "মেডিসিন ও হেলথ", nameEn = "Medicine", iconName = "healing", sortOrder = 6),
            Category(id = 7, nameBn = "স্ন্যাকস ও বেকারি", nameEn = "Snacks & Bakery", iconName = "cake", sortOrder = 7),
            Category(id = 8, nameBn = "গৃহস্থালী ও ক্লিনিং", nameEn = "Home & Cleaning", iconName = "home", sortOrder = 8)
        )
        for (cat in cats) {
            categoryDao.insertCategory(cat)
        }

        // Seed Products
        val products = listOf(
            Product(
                id = 1,
                nameBn = "মিনিকেট চাল (প্রিমিয়াম)",
                nameEn = "Miniket Rice Premium",
                categoryId = 1,
                brandBn = "রশিদ রাইস মিল",
                sku = "RICE-MINI-01",
                barcode = "890123456001",
                price = 78.0,
                offerPrice = 72.0,
                discountPercent = 8,
                stock = 150,
                weight = "১ কেজি",
                descriptionBn = "হালুয়াঘাটের স্থানীয় রশিদ রাইস মিল থেকে সংগৃহীত অত্যন্ত ঝরঝরে ও সুস্বাদু মিনিকেট চাল। কোনো ধরনের কৃত্রিম কেমিক্যাল বা পলিশিং ছাড়া প্রক্রিয়াজাতকৃত।",
                imageKey = "rice",
                isFeatured = true,
                isPopular = true,
                isRecommended = true
            ),
            Product(
                id = 2,
                nameBn = "দেশী মসুর ডাল (চিকন)",
                nameEn = "Local Lentil (Masoor)",
                categoryId = 1,
                brandBn = "হালুয়াঘাট আড়ত",
                sku = "LENTIL-MASOOR-01",
                barcode = "890123456002",
                price = 140.0,
                offerPrice = 135.0,
                discountPercent = 4,
                stock = 80,
                weight = "১ কেজি",
                descriptionBn = "দেশী চিকন দানার মসুর ডাল। দ্রুত সেদ্ধ হয় এবং রান্নার পর চমৎকার সুঘ্রাণ ও স্বাদ পাওয়া যায়। পুষ্টিগুণে ভরপুর।",
                imageKey = "lentil",
                isPopular = true,
                isTrending = true
            ),
            Product(
                id = 3,
                nameBn = "খাঁটি সরিষার তেল (ঘানি ভাঙ্গা)",
                nameEn = "Pure Mustard Oil",
                categoryId = 5,
                brandBn = "হালুয়াঘাট ঘানি",
                sku = "OIL-MUSTARD-01",
                barcode = "890123456003",
                price = 280.0,
                offerPrice = 260.0,
                discountPercent = 7,
                stock = 45,
                weight = "১ লিটার",
                descriptionBn = "কাষ্ঠ ঘানিতে ভাঙ্গানো ১০০% খাঁটি সরিষার তেল। ঝাঁঝালো সুবাস যা আপনার ভর্তা ও রান্নায় আনবে আসল স্বাদ।",
                imageKey = "oil",
                isFeatured = true,
                isTrending = true
            ),
            Product(
                id = 4,
                nameBn = "ব্রয়লার মুরগি (জীবন্ত ওজন)",
                nameEn = "Broiler Chicken (Live)",
                categoryId = 3,
                brandBn = "আলী খামার",
                sku = "MEAT-CHICK-01",
                barcode = "890123456004",
                price = 210.0,
                offerPrice = 195.0,
                discountPercent = 7,
                stock = 30,
                weight = "১ কেজি",
                descriptionBn = "সম্পূর্ণ প্রাকৃতিক উপায়ে উৎপাদিত সুস্থ ব্রয়লার মুরগি। অর্ডার অনুযায়ী লাইভ ওজন করে নিজস্ব তত্ত্বাবধানে জবাই ও পরিষ্কার করে ডেলিভারি দেওয়া হয়।",
                imageKey = "chicken",
                isFeatured = true,
                isPopular = false,
                isRecommended = true
            ),
            Product(
                id = 5,
                nameBn = "খাঁটি গরুর দুধ (সরাসরি খামার)",
                nameEn = "Pure Cow Milk",
                categoryId = 4,
                brandBn = "সাদাফ ডেইরি খামার",
                sku = "DAIRY-MILK-01",
                barcode = "890123456005",
                price = 90.0,
                offerPrice = 85.0,
                discountPercent = 6,
                stock = 4, // LOW STOCK to trigger warnings
                weight = "১ লিটার",
                descriptionBn = "হালুয়াঘাটের সাদাফ খামার থেকে প্রতিদিন সকালে ও বিকেলে দোয়ানো খাঁটি গরুর কাঁচা দুধ। কোনো পানি বা প্রিজারভেটিভ মিশ্রিত নেই।",
                imageKey = "milk",
                isPopular = true,
                isRecommended = true
            ),
            Product(
                id = 6,
                nameBn = "দেশী লাল ডিম (প্যাকেট)",
                nameEn = "Local Farm Eggs",
                categoryId = 4,
                brandBn = "হালুয়াঘাট পোল্ট্রি",
                sku = "EGG-RED-01",
                barcode = "890123456006",
                price = 145.0,
                offerPrice = 140.0,
                discountPercent = 3,
                stock = 60,
                weight = "১ ডজন (১২টি)",
                descriptionBn = "তাজা ও পুষ্টিকর খামারের লাল ডিম। প্রতিটি ডিম যত্ন সহকারে বাছাইকৃত এবং কোনো ভাঙা বা নষ্ট ডিম ডেলিভারি দেওয়া হয় না।",
                imageKey = "egg",
                isFeatured = true,
                isTrending = true
            ),
            Product(
                id = 7,
                nameBn = "দেশী আলু (লাল ও গোল)",
                nameEn = "Fresh Potato Local",
                categoryId = 2,
                brandBn = "চাষী সরাসরি",
                sku = "VEG-POTATO-01",
                barcode = "890123456007",
                price = 60.0,
                offerPrice = 54.0,
                discountPercent = 10,
                stock = 200,
                weight = "১ কেজি",
                descriptionBn = "হালুয়াঘাটের চরাঞ্চলের বেলে-দোআঁশ মাটিতে উৎপাদিত চমৎকার দেশী লাল আলু। তরকারিতে দেয় অসাধারণ স্বাদ।",
                imageKey = "potato",
                isPopular = true,
                isRecommended = true
            ),
            Product(
                id = 8,
                nameBn = "দেশী পেঁয়াজ (বাছাইকৃত)",
                nameEn = "Fresh Onion Local",
                categoryId = 2,
                brandBn = "আড়তদার সরাসরি",
                sku = "VEG-ONION-01",
                barcode = "890123456008",
                price = 95.0,
                offerPrice = 88.0,
                discountPercent = 7,
                stock = 150,
                weight = "১ কেজি",
                descriptionBn = "শুকনো ও ভালো মানের মাঝারি সাইজের দেশী পেঁয়াজ। রান্নার জন্য একদম উপযোগী এবং পচনমুক্ত।",
                imageKey = "onion",
                isFeatured = true,
                isTrending = true
            ),
            Product(
                id = 9,
                nameBn = "কাঁচামরিচ (তাজা ও ঝাল)",
                nameEn = "Green Chili Local",
                categoryId = 2,
                brandBn = "হালুয়াঘাট আড়ত",
                sku = "VEG-CHILI-01",
                barcode = "890123456009",
                price = 160.0,
                offerPrice = 140.0,
                discountPercent = 12,
                stock = 3, // LOW STOCK to trigger warnings
                weight = "২৫০ গ্রাম",
                descriptionBn = "হালুয়াঘাটের স্থানীয় ক্ষেত থেকে সকালে তোলা তাজা ও তীব্র ঝালযুক্ত কাঁচামরিচ। অত্যন্ত আকর্ষণীয় সুঘ্রাণ।",
                imageKey = "chili",
                isRecommended = true
            ),
            Product(
                id = 10,
                nameBn = "নাপা এক্সটেন্ড ৫৬৫ মি.গ্রা.",
                nameEn = "Napa Extend Tablet",
                categoryId = 6,
                brandBn = "বেক্সিমকো ফার্মাসিউটিক্যালস",
                sku = "MED-NAPA-01",
                barcode = "890123456010",
                price = 20.0,
                offerPrice = 20.0,
                discountPercent = 0,
                stock = 500,
                weight = "১ পাতা (১০টি)",
                descriptionBn = "জ্বর, মাথাব্যথা এবং দীর্ঘস্থায়ী ব্যথানাশক হিসেবে বহুল ব্যবহৃত প্যারাসিটামল ট্যাবলেট। রেজিস্টার্ড চিকিৎসকের পরামর্শ অনুযায়ী সেব্য।",
                imageKey = "medicine",
                isPopular = true
            ),
            Product(
                id = 11,
                nameBn = "রসগোল্লা (স্পেশাল)",
                nameEn = "Premium Rasgulla",
                categoryId = 7,
                brandBn = "ঘোষ মিষ্টান্ন ভান্ডার",
                sku = "SWEET-GULLA-01",
                barcode = "890123456011",
                price = 320.0,
                offerPrice = 299.0,
                discountPercent = 7,
                stock = 25,
                weight = "১ কেজি (১০-১২টি)",
                descriptionBn = "হালুয়াঘাটের ঐতিহ্যবাহী ঘোষ কেবিনের স্পেশাল স্পঞ্জ রসগোল্লা। খাঁটি ছানা এবং পারফেক্ট মিষ্টির রসে ভেজানো নরম ও তুলতুলে মিষ্টি।",
                imageKey = "sweet",
                isFeatured = true,
                isRecommended = true
            )
        )
        for (prod in products) {
            productDao.insertProduct(prod)
        }

        // Seed Default Users (for testing various roles)
        val defaultUsers = listOf(
            UserAccount(
                id = "admin",
                name = "সাকিব আল হাসান (সুপার এডমিন)",
                phone = "01712345678",
                role = "Admin",
                address = "উপজেলা মোড়, হালুয়াঘাট সদর"
            ),
            UserAccount(
                id = "manager",
                name = "রফিকুল ইসলাম (ম্যানেজার)",
                phone = "01812345678",
                role = "Manager",
                address = "উত্তর বাজার, হালুয়াঘাট"
            ),
            UserAccount(
                id = "delivery1",
                name = "রাশেদুল হাসান (ডেলিভারি বয়)",
                phone = "01912345678",
                role = "DeliveryBoy",
                address = "খাসপাড়া, হালুয়াঘাট"
            ),
            UserAccount(
                id = "delivery2",
                name = "মিনহাজুর রহমান (ডেলিভারি বয়)",
                phone = "01512345678",
                role = "DeliveryBoy",
                address = "কুটিপাড়া, হালুয়াঘাট"
            ),
            UserAccount(
                id = "customer_demo",
                name = "মো: ইলিয়াস হোসেন",
                phone = "01787654321",
                role = "Customer",
                address = "নুটন বাজার, হালুয়াঘাট",
                division = "Mymensingh",
                district = "Mymensingh",
                upazila = "Haluaghat",
                unionName = "Haluaghat Union",
                village = "Nuton Bazar",
                landmark = "পৌরসভা ভবনের পাশে",
                latitude = 25.1242, // Accurate Haluaghat coordinates
                longitude = 90.3478
            )
        )
        for (u in defaultUsers) {
            userDao.insertUser(u)
        }

        // Seed Settings
        val settings = listOf(
            SystemSetting("base_delivery_charge", "30"),
            SystemSetting("service_area_bounds", "Haluaghat Upazila Only"),
            SystemSetting("store_status", "Open"),
            SystemSetting("opening_hours", "সকাল ০৮:০০ - রাত ১০:০০"),
            SystemSetting("contact_phone", "01711223344"),
            SystemSetting("welcome_banner", "হালুয়াঘাটের সেরা ও দ্রুততম অনলাইন শপিং ও হোম ডেলিভারি সার্ভিসে আপনাকে স্বাগতম!"),
            SystemSetting("coupon_code", "HALUA10"),
            SystemSetting("coupon_discount", "10") // Percentage
        )
        for (s in settings) {
            settingsDao.insertSetting(s)
        }

        // Seed some reviews
        val reviews = listOf(
            ProductReview(productId = 1, customerName = "মো: আকাশ মিয়া", rating = 5, reviewTextBn = "অসাধারণ চাল! ভাত খুবই ঝরঝরে হয় এবং সত্যি কোনো কেমিক্যাল ছাড়াই এটি পরিষ্কার।"),
            ProductReview(productId = 1, customerName = "লতিফা বেগম", rating = 4, reviewTextBn = "ভাল চাল, ৩০ মিনিটেই ডেলিভারি পেয়েছি। ধন্যবাদ হালুয়াঘাট ডেলিভারি সার্ভিসকে।"),
            ProductReview(productId = 5, customerName = "আবুল কালাম", rating = 5, reviewTextBn = "দুধে কোনো জল নেই, ১০০% খাঁটি গরুর দুধ। বাচ্চার জন্য নিয়মিত নিচ্ছি।"),
            ProductReview(productId = 8, customerName = "কামাল হোসেন", rating = 4, reviewTextBn = "পেঁয়াজগুলো ফ্রেশ ও শুকনো ছিল।")
        )
        for (r in reviews) {
            reviewDao.insertReview(r)
        }

        // Seed default historical orders to populate charts
        val orders = listOf(
            OrderRecord(
                id = 1,
                orderIdStr = "HHD-2026-0001",
                invoiceNumber = "INV-20260715-01",
                customerId = "customer_demo",
                customerName = "মো: ইলিয়াস হোসেন",
                customerPhone = "01787654321",
                customerAddress = "নুটন বাজার, হালুয়াঘাট",
                itemsSummary = "মিনিকেট চাল (প্রিমিয়াম):২:৭২.০|খাঁটি সরিষার তেল:১:২৬০.০",
                subtotal = 404.0,
                discountAmount = 40.0,
                deliveryCharge = 30.0,
                total = 394.0,
                status = "Delivered",
                paymentMethod = "bKash",
                paymentStatus = "Paid",
                deliveryBoyId = "delivery1",
                deliveryBoyName = "রাশেদুল হাসান (ডেলিভারি বয়)",
                latitude = 25.1245,
                longitude = 90.3475,
                mapsLink = "https://maps.google.com/?q=25.1245,90.3475",
                notes = "তাড়াতাড়ি নিয়ে আসুন",
                dateTimestamp = System.currentTimeMillis() - 86400000 * 2 // 2 days ago
            ),
            OrderRecord(
                id = 2,
                orderIdStr = "HHD-2026-0002",
                invoiceNumber = "INV-20260716-01",
                customerId = "customer_demo",
                customerName = "মো: ইলিয়াস হোসেন",
                customerPhone = "01787654321",
                customerAddress = "নুটন বাজার, হালুয়াঘাট",
                itemsSummary = "দেশী লাল ডিম (প্যাকেট):১:১৪০.০|রসগোল্লা (স্পেশাল):১:২৯৯.০",
                subtotal = 439.0,
                discountAmount = 0.0,
                deliveryCharge = 30.0,
                total = 469.0,
                status = "Pending",
                paymentMethod = "Cash On Delivery",
                paymentStatus = "Unpaid",
                latitude = 25.1250,
                longitude = 90.3480,
                mapsLink = "https://maps.google.com/?q=25.1250,90.3480",
                dateTimestamp = System.currentTimeMillis() - 3600000 * 4 // 4 hours ago
            )
        )
        for (o in orders) {
            orderDao.insertOrder(o)
        }
    }
}
