package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String, // phone or username identifier
    val name: String,
    val email: String,
    val role: String, // "Super Admin", "Sub Admin", "Buyer", "Seller", "Rider", "Driver", "Doctor", "Business Owner"
    val phone: String,
    val isVerified: Boolean = false,
    val verificationStatus: String = "None", // "None", "Pending", "Approved", "Rejected"
    val idDocumentUri: String? = null,
    val selfieUri: String? = null,
    val trustScore: Int = 50,
    val walletBalance: Double = 500.0,
    val isBlockedByAdmin: Boolean = false
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // "Electronics", "Groceries", "Vehicles", "Healthcare", "Services", "Freelance"
    val price: Double,
    val description: String,
    val sellerId: String,
    val imageUrl: String = "",
    val rating: Double = 4.5,
    val isSponsored: Boolean = false,
    val inventoryCount: Int = 50
)

@Entity(tableName = "smart_requests")
data class SmartRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val buyerId: String,
    val text: String,
    val category: String,
    val voiceMock: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "seller_responses")
data class SellerResponseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val requestId: Int,
    val sellerId: String,
    val offerDetails: String,
    val price: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Pending" // "Pending", "Accepted", "Rejected"
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val buyerId: String,
    val sellerId: String,
    val amount: Double,
    val commission: Double = amount * 0.01,
    val status: String = "Held in Escrow", // "Held in Escrow", "Released", "Disputed", "Refunded"
    val timestamp: Long = System.currentTimeMillis(),
    val bankAccount: String = "",
    val details: String = ""
)

@Entity(tableName = "disputes")
data class DisputeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val transactionId: Int,
    val openedBy: String,
    val reason: String,
    val evidence: String,
    val sellerResponse: String? = null,
    val status: String = "Open", // "Open", "Resolved"
    val resolution: String? = null // "Buyer Refunded" or "Seller Paid"
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderId: String,
    val receiverId: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val reporterId: String,
    val targetType: String, // "Profile", "Product", "Message", "Ad"
    val targetId: String,  // Target ID of product, profile, message
    val reason: String,
    val evidence: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Pending" // "Pending", "Warning", "Suspended", "Permanent Ban", "Dismissed"
)

@Entity(tableName = "user_blocks")
data class UserBlockEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val blockerId: String,
    val blockedId: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val category: String = "All", // "All", "Sellers", "Riders", "Doctors"
    val timestamp: Long = System.currentTimeMillis()
)
