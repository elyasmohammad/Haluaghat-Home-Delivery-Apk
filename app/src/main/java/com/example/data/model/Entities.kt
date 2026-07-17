package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nameBn: String,
    val nameEn: String,
    val categoryId: Long,
    val brandBn: String,
    val sku: String,
    val barcode: String,
    val price: Double,
    val offerPrice: Double, // Discounted price, if 0 then use price
    val discountPercent: Int = 0,
    val stock: Int,
    val weight: String, // e.g., "১ কেজি", "৫০০ গ্রাম"
    val color: String = "",
    val size: String = "",
    val descriptionBn: String,
    val descriptionEn: String = "",
    val imageKey: String, // SVG-like draw path key or drawable description
    val isFeatured: Boolean = false,
    val isPopular: Boolean = false,
    val isTrending: Boolean = false,
    val isRecommended: Boolean = false,
    val deliveryCharge: Double = 30.0,
    val returnPolicyBn: String = "৭ দিনের মধ্যে রিটার্ন প্রযোজ্য",
    val warrantyBn: String = "কোন ওয়ারেন্টি নেই"
)

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nameBn: String,
    val nameEn: String,
    val iconName: String, // Icon key used to resolve Material icons
    val sortOrder: Int = 0,
    val parentId: Long = 0
)

@Entity(tableName = "users")
data class UserAccount(
    @PrimaryKey val id: String, // Matches firebase UID or locally generated UUID
    val name: String,
    val phone: String,
    val altPhone: String = "",
    val address: String = "",
    val division: String = "Mymensingh",
    val district: String = "Mymensingh",
    val upazila: String = "Haluaghat",
    val unionName: String = "",
    val village: String = "",
    val landmark: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val role: String = "Customer", // Customer, Admin, Manager, DeliveryBoy
    val profileImageKey: String = ""
)

@Entity(tableName = "orders")
data class OrderRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderIdStr: String, // e.g., "HHD-2026-1004"
    val invoiceNumber: String, // e.g., "INV-20261004"
    val customerId: String,
    val customerName: String,
    val customerPhone: String,
    val customerAddress: String,
    val itemsSummary: String, // Format: "Name:Qty:Price|Name:Qty:Price"
    val subtotal: Double,
    val discountAmount: Double,
    val deliveryCharge: Double,
    val total: Double,
    val status: String, // Pending, Confirmed, Preparing, Packed, Assigned, PickedUp, OnTheWay, NearYou, Delivered, Cancelled
    val paymentMethod: String, // bKash, Nagad, Rocket, Cash On Delivery
    val paymentStatus: String, // Unpaid, Paid
    val deliveryBoyId: String = "",
    val deliveryBoyName: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val accuracy: Double = 0.0,
    val mapsLink: String = "",
    val deviceModel: String = "",
    val browserName: String = "",
    val notes: String = "",
    val dateTimestamp: Long = System.currentTimeMillis(),
    val estimatedDeliveryTimeBn: String = "৩০-৪৫ মিনিট"
)

@Entity(tableName = "reviews")
data class ProductReview(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val customerName: String,
    val rating: Int, // 1 to 5
    val reviewTextBn: String,
    val reviewTextEn: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "settings")
data class SystemSetting(
    @PrimaryKey val keyStr: String,
    val valueStr: String
)
