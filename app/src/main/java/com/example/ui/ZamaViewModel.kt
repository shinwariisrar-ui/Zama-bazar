package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.*
import com.example.data.repository.ZamaRepository
import com.example.data.api.GeminiClient
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ZamaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = ZamaRepository(db.appDao())

    // --- Active State ---
    val currentRole = MutableStateFlow("Buyer") // "Super Admin", "Sub Admin", "Buyer", "Seller", "Rider", "Driver", "Doctor", "Business Owner"
    val currentUser = MutableStateFlow<UserEntity?>(null)

    // --- Observable Flows ---
    val allProducts: StateFlow<List<ProductEntity>> = repository.getAllProducts()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allSmartRequests: StateFlow<List<SmartRequestEntity>> = repository.getAllSmartRequests()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allTransactions: StateFlow<List<TransactionEntity>> = repository.getAllTransactions()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allDisputes: StateFlow<List<DisputeEntity>> = repository.getAllDisputes()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allReports: StateFlow<List<ReportEntity>> = repository.getAllReports()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allAnnouncements: StateFlow<List<AnnouncementEntity>> = repository.getAnnouncements()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allUsers: StateFlow<List<UserEntity>> = repository.getAllUsers()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // --- UI/UX Temporary State ---
    val activeChatPartner = MutableStateFlow<String?>(null)
    val chatMessages = activeChatPartner.flatMapLatest { partner ->
        if (partner == null || currentUser.value == null) {
            flowOf(emptyList())
        } else {
            repository.getMessages(currentUser.value!!.id, partner)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val themeDark = MutableStateFlow(true) // Start with premium luxury dark mode as requested

    // --- AI Status ---
    val aiRiskAnalysis = MutableStateFlow<String?>(null)
    val aiLoading = MutableStateFlow(false)

    // --- Notification Triggers ---
    val testNotifications = MutableStateFlow<List<String>>(
        listOf(
            "Welcome to Zama Bazar: Your Escrow funds are fully secured under Platform Code-1.",
            "Super Admin Announcement: platform default commission rate is set at 1%."
        )
    )

    init {
        // Pre-populate Database with stunning starter data under test if empty!
        viewModelScope.launch {
            val users = repository.getAllUsers().firstOrNull() ?: emptyList()
            if (users.isEmpty()) {
                prePopulateData()
            }
            // Auto login first user (Buyer)
            loginAsRole("Buyer")
        }
    }

    private suspend fun prePopulateData() {
        val superAdmin = UserEntity("admin", "Israr Shinwari", "shinwariisrar@gmail.com", "Super Admin", "+1 (555) 0199", true, "Approved", trustScore = 100, walletBalance = 50000.0)
        val buyer = UserEntity("buyer_demo", "Ahmad Ali", "ahmad@zama.io", "Buyer", "+93 789 123 456", true, "Approved", trustScore = 95, walletBalance = 1500.0)
        val seller = UserEntity("seller_demo", "Kabul Tech Plaza", "shop@kabultech.com", "Seller", "+93 700 987 654", true, "Approved", trustScore = 98, walletBalance = 4300.0)
        val rider = UserEntity("rider_demo", "Kamran Transport", "kamran@fastride.com", "Rider", "+93 799 111 222", true, "Approved", trustScore = 92, walletBalance = 80.0)
        val driver = UserEntity("driver_demo", "Sediqi Kabul Taxi", "taxi@kabul.com", "Driver", "+93 766 555 444", true, "Approved", trustScore = 90, walletBalance = 120.0)
        val doctor = UserEntity("doctor_demo", "Dr. Latif (Kabul Clinic)", "latif.clinic@healthcare.com", "Doctor", "+93 20 123 456", true, "Approved", trustScore = 99, walletBalance = 8500.0)
        val subAdmin = UserEntity("sub_admin", "Moderate Admin", "moderate@zama.io", "Sub Admin", "+93 744 333 222", true, "Approved", trustScore = 95, walletBalance = 200.0)

        repository.saveUser(superAdmin)
        repository.saveUser(buyer)
        repository.saveUser(seller)
        repository.saveUser(rider)
        repository.saveUser(driver)
        repository.saveUser(doctor)
        repository.saveUser(subAdmin)

        // Products
        repository.saveProduct(ProductEntity(name = "iPhone 15 Pro Max (Seal Pack)", category = "Electronics", price = 1199.0, description = "Factory unlocked, original with complete international warranty. Buyer protection enabled.", sellerId = "seller_demo", rating = 4.8, isSponsored = true, inventoryCount = 10))
        repository.saveProduct(ProductEntity(name = "Premium Stethoscope Series III", category = "Healthcare", price = 150.0, description = "High sound sensitivty, official clinic grade stethoscope.", sellerId = "doctor_demo", rating = 4.9, inventoryCount = 15))
        repository.saveProduct(ProductEntity(name = "Express Freight Kabul to Herat", category = "Services", price = 85.0, description = "Safe transport, verified active rider GPS with quick arrival support.", sellerId = "rider_demo", rating = 4.6, inventoryCount = 100))
        repository.saveProduct(ProductEntity(name = "Fast Web App Development", category = "Freelance", price = 450.0, description = "Responsive UI, secure backend API, custom analytics. 100% Escrow safe.", sellerId = "seller_demo", rating = 4.7, inventoryCount = 5))

        // Smart Requests
        val reqId = repository.postSmartRequest(SmartRequestEntity(buyerId = "buyer_demo", text = "I am looking for a reliable driver who can transport urgent parcels from Kabul to Jalalabad with live GPS tracking", category = "Vehicles"))
        repository.insertResponse(SellerResponseEntity(requestId = reqId.toInt(), sellerId = "driver_demo", offerDetails = "Verified VIP Sedan taxi service, arrival within 2 hours. Escrow accepted.", price = 65.0))

        // Announcements
        repository.postAnnouncement(AnnouncementEntity(text = "Zama Bazar App Release v1.0 is live! Explore peer-to-peer commerce under absolute escrow protection."))
        repository.postAnnouncement(AnnouncementEntity(text = "Merchants Notice: Verified badge requests receive priority sorting and higher buyer trust scores.", category = "Sellers"))
    }

    fun loginAsRole(role: String) {
        viewModelScope.launch {
            currentRole.value = role
            val expectedId = when (role) {
                "Super Admin" -> "admin"
                "Sub Admin" -> "sub_admin"
                "Buyer" -> "buyer_demo"
                "Seller" -> "seller_demo"
                "Rider" -> "rider_demo"
                "Driver" -> "driver_demo"
                "Doctor" -> "doctor_demo"
                "Business Owner" -> "seller_demo"
                else -> "buyer_demo"
            }
            val user = repository.getUser(expectedId)
            currentUser.value = user
        }
    }

    // --- Simulated OTP verification --
    fun performDemoSignUp(phone: String, name: String, email: String, role: String) {
        viewModelScope.launch {
            val newUser = UserEntity(
                id = "user_${System.currentTimeMillis()}",
                name = name,
                email = email,
                role = role,
                phone = phone,
                isVerified = false,
                verificationStatus = "None",
                trustScore = 60,
                walletBalance = 1000.0
            )
            repository.saveUser(newUser)
            currentUser.value = newUser
            currentRole.value = role
            addNotification("Registered successfully! Verify your Profile Badge with ID Document uploading.")
        }
    }

    // --- Custom Document verification ---
    fun submitVerificationDetails(idDoc: String, selfie: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val updated = user.copy(
                verificationStatus = "Pending",
                idDocumentUri = idDoc,
                selfieUri = selfie
            )
            repository.saveUser(updated)
            currentUser.value = updated
            addNotification("Verification documents submitted! Super Admin has been notified for review.")
        }
    }

    fun approveUserVerification(userId: String, approve: Boolean) {
        viewModelScope.launch {
            val user = repository.getUser(userId) ?: return@launch
            val updated = user.copy(
                verificationStatus = if (approve) "Approved" else "Rejected",
                isVerified = approve,
                trustScore = if (approve) 90 else 40
            )
            repository.saveUser(updated)
            if (currentUser.value?.id == userId) {
                currentUser.value = updated
            }
            addNotification("User verification for '${user.name}' updated to: ${if (approve) "Approved Badge" else "Rejected"}.")
        }
    }

    // --- Products listing --
    fun addProduct(name: String, cat: String, price: Double, desc: String, inventory: Int = 10) {
        val sellerId = currentUser.value?.id ?: "seller_demo"
        viewModelScope.launch {
            repository.saveProduct(
                ProductEntity(
                    name = name,
                    category = cat,
                    price = price,
                    description = desc,
                    sellerId = sellerId,
                    inventoryCount = inventory
                )
            )
            addNotification("New item '$name' is now live on Zama Bazar catalog.")
        }
    }

    fun removeProduct(productId: Int) {
        viewModelScope.launch {
            repository.removeProduct(productId)
            addNotification("Product ID: $productId has been successfully moderated and removed.")
        }
    }

    // --- Smart Buyer Request system ---
    fun postSmartRequest(text: String, cat: String, isVoice: Boolean = false) {
        val buyerId = currentUser.value?.id ?: "buyer_demo"
        viewModelScope.launch {
            repository.postSmartRequest(
                SmartRequestEntity(
                    buyerId = buyerId,
                    text = text,
                    category = cat,
                    voiceMock = isVoice
                )
            )
            addNotification("Smart request broadcasted! Recommending matched merchants automatically.")
        }
    }

    fun offerBidding(requestId: Int, details: String, price: Double) {
        val sellerId = currentUser.value?.id ?: "seller_demo"
        viewModelScope.launch {
            repository.insertResponse(
                SellerResponseEntity(
                    requestId = requestId,
                    sellerId = sellerId,
                    offerDetails = details,
                    price = price
                )
            )
            addNotification("Custom offer of $$price sent to Buyer successfully.")
        }
    }

    // --- Escrow & Payment module ---
    fun startEscrowTransaction(merchantId: String, amount: Double, purpose: String) {
        val buyer = currentUser.value ?: return
        if (buyer.walletBalance < amount) {
            addNotification("Payment Error: Insufficient Wallet Balance. Add funds or transfer.")
            return
        }
        viewModelScope.launch {
            // Deduct from buyer
            val updatedBuyer = buyer.copy(walletBalance = buyer.walletBalance - amount)
            repository.saveUser(updatedBuyer)
            currentUser.value = updatedBuyer

            // Create Escrow Held Transaction
            repository.createTransaction(
                TransactionEntity(
                    buyerId = buyer.id,
                    sellerId = merchantId,
                    amount = amount,
                    details = purpose
                )
            )
            addNotification("Escrow Active: $$amount securely held by Zama Bazar. Platform Fee: 1% ($${amount * 0.01}).")
        }
    }

    fun releaseEscrowPayment(transactionId: Int) {
        viewModelScope.launch {
            val transactions = allTransactions.value
            val tx = transactions.find { it.id == transactionId } ?: return@launch
            if (tx.status != "Held in Escrow" && tx.status != "Disputed") return@launch

            // Update state
            repository.updateTransactionStatus(transactionId, "Released")
            
            // Pay seller (less platform commission 1%)
            val sellerUser = repository.getUser(tx.sellerId)
            if (sellerUser != null) {
                val netAmount = tx.amount - tx.commission
                repository.saveUser(sellerUser.copy(walletBalance = sellerUser.walletBalance + netAmount))
            }
            addNotification("Payment Released: Merchant [${tx.sellerId}] received net $${tx.amount - tx.commission} (1% commission deducted).")
        }
    }

    fun openDispute(transactionId: Int, reason: String, evidence: String) {
        val buyer = currentUser.value ?: return
        viewModelScope.launch {
            repository.saveDispute(
                DisputeEntity(
                    transactionId = transactionId,
                    openedBy = buyer.id,
                    reason = reason,
                    evidence = evidence
                )
            )
            addNotification("Dispute Filed: Funds are strictly frozen. Arbitrators will review your submitted files.")
        }
    }

    fun resolveDispute(disputeId: Int, buyerRefund: Boolean) {
        viewModelScope.launch {
            val dispute = allDisputes.value.find { it.id == disputeId } ?: return@launch
            val tx = allTransactions.value.find { it.id == dispute.transactionId } ?: return@launch

            val updatedDispute = dispute.copy(
                status = "Resolved",
                resolution = if (buyerRefund) "Buyer Refunded" else "Seller Paid"
            )
            repository.updateDispute(updatedDispute)

            if (buyerRefund) {
                repository.updateTransactionStatus(tx.id, "Refunded")
                val buyerUser = repository.getUser(tx.buyerId)
                if (buyerUser != null) {
                    repository.saveUser(buyerUser.copy(walletBalance = buyerUser.walletBalance + tx.amount))
                }
                addNotification("Dispute Arbitrated: Refunded $$tx.amount back to Buyer.")
            } else {
                repository.updateTransactionStatus(tx.id, "Released")
                val sellerUser = repository.getUser(tx.sellerId)
                if (sellerUser != null) {
                    repository.saveUser(sellerUser.copy(walletBalance = sellerUser.walletBalance + (tx.amount - tx.commission)))
                }
                addNotification("Dispute Arbitrated: Funds released to Merchant ${tx.sellerId}.")
            }
        }
    }

    // --- Chat Room ---
    fun sendChatMessage(receiver: String, text: String) {
        val sender = currentUser.value?.id ?: "buyer_demo"
        viewModelScope.launch {
            // Check if blocked first
            val blocks = repository.getAllBlocks().first()
            val blocked = blocks.any { 
                (it.blockerId == sender && it.blockedId == receiver) || 
                (it.blockerId == receiver && it.blockedId == sender) 
            }
            if (blocked) {
                addNotification("Message Blocked: Conversation is restricted by active block preferences.")
                return@launch
            }

            repository.sendMessage(
                MessageEntity(
                    senderId = sender,
                    receiverId = receiver,
                    text = text
                )
            )
        }
    }

    // --- Content reporting / block system ---
    fun reportContent(type: String, targetId: String, reason: String) {
        val reporter = currentUser.value?.id ?: "buyer_demo"
        viewModelScope.launch {
            repository.submitReport(
                ReportEntity(
                    reporterId = reporter,
                    targetType = type,
                    targetId = targetId,
                    reason = reason
                )
            )
            addNotification("Report submitted: Zama moderation panel notified for investigation.")
        }
    }

    fun moderateReportAction(reportId: Int, actionStatus: String) {
        viewModelScope.launch {
            repository.updateReportStatus(reportId, actionStatus)
            val report = allReports.value.find { it.id == reportId } ?: return@launch
            
            // If permanent ban, block/suspend user
            if (actionStatus == "Permanent Ban" && report.targetType == "Profile") {
                val badUser = repository.getUser(report.targetId)
                if (badUser != null) {
                    repository.saveUser(badUser.copy(isBlockedByAdmin = true))
                }
            } else if (actionStatus == "Product Removal" && report.targetType == "Product") {
                repository.removeProduct(report.targetId.toIntOrNull() ?: 0)
            }
            addNotification("Moderation action applied: Status set to $actionStatus.")
        }
    }

    fun submitBlockUser(targetId: String) {
        val sender = currentUser.value?.id ?: return
        viewModelScope.launch {
            repository.blockUser(sender, targetId)
            addNotification("User [$targetId] is successfully blocked. Private messages frozen.")
        }
    }

    fun submitUnblockUser(targetId: String) {
        val sender = currentUser.value?.id ?: return
        viewModelScope.launch {
            repository.unblockUser(sender, targetId)
            addNotification("User [$targetId] unblocked.")
        }
    }

    // --- AI Anti-Fraud Scanner tool ---
    fun runAiComplianceScan(text: String) {
        viewModelScope.launch {
            aiLoading.value = true
            try {
                val scanResult = GeminiClient.analyzeText(
                    prompt = text,
                    systemInstruction = "Analyze this seller text, chat excerpt, or product for scams, fake items, abusive phrasing or off-platform payment phishing. Give a risk score 0 to 100 and risk verdict."
                )
                aiRiskAnalysis.value = scanResult
            } catch (e: Exception) {
                aiRiskAnalysis.value = "Scanner Error: ${e.message}"
            } finally {
                aiLoading.value = false
            }
        }
    }

    // --- Wallet Funds simulator ---
    fun depositDemoWalletFunds(amount: Double) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val updated = user.copy(walletBalance = user.walletBalance + amount)
            repository.saveUser(updated)
            currentUser.value = updated
            addNotification("Deposited $$amount successfully. Current balance: $$${updated.walletBalance}")
        }
    }

    // --- Admin Platform commission updater ---
    val customCommissions = MutableStateFlow<Map<String, Double>>(
        mapOf("Electronics" to 0.01, "Healthcare" to 0.005, "Freelance" to 0.015, "Services" to 0.01)
    )
    fun updatePlatformCommission(category: String, rate: Double) {
        val current = customCommissions.value.toMutableMap()
        current[category] = rate
        customCommissions.value = current
        addNotification("Platform Commission for '$category' dynamically updated to ${rate * 100}%.")
    }

    // --- Admin Announcements ---
    fun postGlobalAnnouncement(text: String, tag: String = "All") {
        viewModelScope.launch {
            repository.postAnnouncement(AnnouncementEntity(text = text, category = tag))
            addNotification("Announcement broadcasted successfully to segment: $tag.")
        }
    }

    fun getResponsesForRequest(requestId: Int): Flow<List<SellerResponseEntity>> = repository.getResponsesForRequest(requestId)
    fun getBlockedUsers(blockerId: String): Flow<List<UserBlockEntity>> = repository.getBlockedUsers(blockerId)

    fun acceptResponse(responseId: Int, requestId: Int) {
        viewModelScope.launch {
            repository.acceptResponse(responseId, requestId)
            addNotification("Bid proposal Accepted! Secure escrow transaction initiated.")
        }
    }

    private fun addNotification(msg: String) {
        val list = testNotifications.value.toMutableList()
        list.add(0, msg)
        testNotifications.value = list
    }
}
