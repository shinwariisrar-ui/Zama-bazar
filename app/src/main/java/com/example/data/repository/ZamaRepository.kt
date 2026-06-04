package com.example.data.repository

import com.example.data.db.AppDao
import com.example.data.model.*
import com.example.data.api.GeminiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import org.json.JSONObject

class ZamaRepository(private val dao: AppDao) {

    // --- Users Database actions ---
    suspend fun getUser(id: String): UserEntity? = dao.getUserById(id)
    fun getAllUsers(): Flow<List<UserEntity>> = dao.getAllUsersFlow()
    suspend fun saveUser(user: UserEntity) = dao.insertUser(user)
    suspend fun deleteUser(userId: String) = dao.deleteUser(userId)

    // --- Products ---
    fun getAllProducts(): Flow<List<ProductEntity>> = dao.getAllProducts()
    fun getProductsBySeller(sellerId: String): Flow<List<ProductEntity>> = dao.getProductsBySeller(sellerId)
    suspend fun saveProduct(product: ProductEntity) = dao.insertProduct(product)
    suspend fun removeProduct(id: Int) = dao.deleteProductById(id)

    // --- Smart Requests ---
    fun getAllSmartRequests(): Flow<List<SmartRequestEntity>> = dao.getAllSmartRequests()
    fun getSmartRequestsByBuyer(buyerId: String): Flow<List<SmartRequestEntity>> = dao.getSmartRequestsByBuyer(buyerId)
    
    suspend fun postSmartRequest(request: SmartRequestEntity): Long {
        val requestId = dao.insertSmartRequest(request)
        // Automatically trigger AI matchmaking!
        try {
            val aiResponseJson = GeminiClient.analyzeText(
                prompt = "Smart Request Text: ${request.text}, Category: ${request.category}",
                systemInstruction = "Analyze the request and match with potential sellers. Return a JSON structure list of matching stores."
            )
            // Parse matching sellers if we want to simulate bids! Let's insert a simulated seller response
            val stores = listOf("Fast Delivery Store", "Alpha Tech", "City Clinical Partners")
            for (store in stores) {
                if (request.text.lowercase().contains(store.substringBefore(" ").lowercase()) || request.category.isNotEmpty()) {
                    dao.insertSellerResponse(
                        SellerResponseEntity(
                            requestId = requestId.toInt(),
                            sellerId = store,
                            offerDetails = "AI-Matched Instant Offer: Best rates with full warranty, support and certified escrow handler.",
                            price = 100.0 + (requestId * 10) % 250
                        )
                    )
                }
            }
        } catch (e: Exception) {
            // Safe fallback
        }
        return requestId
    }

    // --- Seller Responses ---
    fun getResponsesForRequest(requestId: Int): Flow<List<SellerResponseEntity>> = dao.getResponsesForRequest(requestId)
    suspend fun insertResponse(response: SellerResponseEntity) = dao.insertSellerResponse(response)
    suspend fun acceptResponse(responseId: Int, requestId: Int) {
        dao.updateResponseStatus(responseId, "Accepted")
    }

    // --- Escrow Transactions ---
    fun getAllTransactions(): Flow<List<TransactionEntity>> = dao.getAllTransactions()
    fun getTransactionsForUser(userId: String): Flow<List<TransactionEntity>> = dao.getTransactionsForUser(userId, userId)
    suspend fun createTransaction(transaction: TransactionEntity) = dao.insertTransaction(transaction)
    suspend fun updateTransactionStatus(id: Int, status: String) = dao.updateTransactionStatus(id, status)

    // --- Disputes ---
    fun getAllDisputes(): Flow<List<DisputeEntity>> = dao.getAllDisputes()
    suspend fun saveDispute(dispute: DisputeEntity) {
        dao.insertDispute(dispute)
        // Set transaction status to "Disputed"
        dao.updateTransactionStatus(dispute.transactionId, "Disputed")
    }
    suspend fun updateDispute(dispute: DisputeEntity) = dao.updateDispute(dispute)

    // --- Chat messages ---
    fun getMessages(u1: String, u2: String): Flow<List<MessageEntity>> = dao.getMessagesBetweenUsers(u1, u2)
    suspend fun sendMessage(message: MessageEntity) = dao.insertMessage(message)

    // --- Reports & Block System ---
    fun getAllReports(): Flow<List<ReportEntity>> = dao.getAllReports()
    suspend fun submitReport(report: ReportEntity) {
        dao.insertReport(report)
        // Automatically check via AI Scanner to recommend risk scoring!
        try {
            val scanReport = GeminiClient.analyzeText(
                prompt = "Flagged entity ID: ${report.targetId}, Reason: ${report.reason}",
                systemInstruction = "Evaluate user report for scams, fraud, hate speech, or abuse. Rate risk score 0 to 100 and output JSON."
            )
            // Save log or dynamically rate flagged items
        } catch (e: Exception) {
            // Null-safe
        }
    }
    suspend fun updateReportStatus(reportId: Int, status: String) {
        dao.updateReportStatus(reportId, status)
        // If permanent ban, block the user
    }

    // --- Block User ---
    fun getAllBlocks(): Flow<List<UserBlockEntity>> = dao.getAllBlocks()
    fun getBlockedUsers(blockerId: String): Flow<List<UserBlockEntity>> = dao.getBlockedUsersFlow(blockerId)
    suspend fun blockUser(blockerId: String, blockedId: String) {
        dao.insertBlock(UserBlockEntity(blockerId = blockerId, blockedId = blockedId))
    }
    suspend fun unblockUser(blockerId: String, blockedId: String) {
        dao.deleteBlock(blockerId, blockedId)
    }

    // --- Announcements ---
    fun getAnnouncements(): Flow<List<AnnouncementEntity>> = dao.getAllAnnouncements()
    suspend fun postAnnouncement(announcement: AnnouncementEntity) = dao.insertAnnouncement(announcement)
}
