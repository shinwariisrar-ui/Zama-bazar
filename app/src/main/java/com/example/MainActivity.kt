package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.ZamaViewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.Flow

class MainActivity : ComponentActivity() {

    private val viewModel: ZamaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkTheme by viewModel.themeDark.collectAsState()
            MyApplicationTheme(darkTheme = isDarkTheme) {
                ZamaBazarMainApp(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZamaBazarMainApp(viewModel: ZamaViewModel) {
    val currentRole by viewModel.currentRole.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val notifications by viewModel.testNotifications.collectAsState()
    val allProducts by viewModel.allProducts.collectAsState()
    val allRequests by viewModel.allSmartRequests.collectAsState()
    val allTransactions by viewModel.allTransactions.collectAsState()
    val allDisputes by viewModel.allDisputes.collectAsState()
    val allReports by viewModel.allReports.collectAsState()
    val allAnnouncements by viewModel.allAnnouncements.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()

    var selectedTab by remember { mutableStateOf("marketplace") } // "marketplace", "roles", "escrow", "moderation", "profile"
    var showReportDialog by remember { mutableStateOf<Pair<String, String>?>(null) } // TargetType, TargetId
    var showBlockDialog by remember { mutableStateOf<String?>(null) } // TargetUserId
    var showRoleSwitcherDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.zama_logo),
                            contentDescription = "Zama Bazar logo Icon",
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column {
                            Text(
                                text = "Zama Bazar",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                            Text(
                                text = "Secure Escrow & Services",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                },
                actions = {
                    // Quick Role Badge Clicker
                    IconButton(
                        onClick = { showRoleSwitcherDialog = true },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("role_switcher_button")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountBox,
                                    contentDescription = "Switch Roles Button",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = currentRole,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationBarItem(
                    selected = selectedTab == "marketplace",
                    onClick = { selectedTab = "marketplace" },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Marketplace") },
                    label = { Text("Bazar", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    modifier = Modifier.testTag("tab_marketplace")
                )
                NavigationBarItem(
                    selected = selectedTab == "roles",
                    onClick = { selectedTab = "roles" },
                    icon = { Icon(Icons.Default.List, contentDescription = "Role Services Panel") },
                    label = { Text("Dash", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    modifier = Modifier.testTag("tab_roles")
                )
                NavigationBarItem(
                    selected = selectedTab == "escrow",
                    onClick = { selectedTab = "escrow" },
                    icon = { Icon(Icons.Default.Lock, contentDescription = "Escrow Ledger Board") },
                    label = { Text("Escrow", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    modifier = Modifier.testTag("tab_escrow")
                )
                NavigationBarItem(
                    selected = selectedTab == "moderation",
                    onClick = { selectedTab = "moderation" },
                    icon = { Icon(Icons.Default.Build, contentDescription = "Moderation Panel") },
                    label = { Text("Safety", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    modifier = Modifier.testTag("tab_moderation")
                )
                NavigationBarItem(
                    selected = selectedTab == "profile",
                    onClick = { selectedTab = "profile" },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Verification & Profile Settings") },
                    label = { Text("Verification", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    modifier = Modifier.testTag("tab_profile")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Announcements Indicator Popup Row (Dynamic and Auto dismissing preview)
                if (notifications.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Alert Badge",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = notifications.first(),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { viewModel.depositDemoWalletFunds(0.0) /* just triggers UI update and keeps list unchanged */ },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss Note",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Main Views switcher
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "tab_fade",
                    modifier = Modifier.weight(1f)
                ) { targetTab ->
                    when (targetTab) {
                        "marketplace" -> MarketplaceView(
                            viewModel = viewModel,
                            allProducts = allProducts,
                            allRequests = allRequests,
                            allAnnouncements = allAnnouncements,
                            onRequestReport = { type, id -> showReportDialog = Pair(type, id) },
                            onRequestBlock = { showBlockDialog = it }
                        )

                        "roles" -> SpecialRolesDashboardView(
                            viewModel = viewModel,
                            currentRole = currentRole,
                            currentUser = currentUser,
                            allProducts = allProducts,
                            allRequests = allRequests,
                            onRequestReport = { type, id -> showReportDialog = Pair(type, id) },
                            onRequestBlock = { showBlockDialog = it }
                        )

                        "escrow" -> EscrowLedgerView(
                            viewModel = viewModel,
                            allTransactions = allTransactions,
                            allDisputes = allDisputes,
                            currentUser = currentUser
                        )

                        "moderation" -> SecurityModerationDashboardView(
                            viewModel = viewModel,
                            allReports = allReports,
                            allDisputes = allDisputes,
                            allUsers = allUsers,
                            currentUser = currentUser
                        )

                        "profile" -> ProfileVerificationView(
                            viewModel = viewModel,
                            currentUser = currentUser
                        )
                    }
                }
            }

            // --- Report dialog ---
            showReportDialog?.let { (type, id) ->
                var reasonText by remember { mutableStateOf("") }
                var selectedReasonCategory by remember { mutableStateOf("Fraud & Scam") }
                val categories = listOf("Fraud & Scam", "Fake Listing", "Abusive Behavior", "Spam", "Illegal Content")

                AlertDialog(
                    onDismissRequest = { showReportDialog = null },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                viewModel.reportContent(type, id, "$selectedReasonCategory: $reasonText")
                                showReportDialog = null
                            },
                            modifier = Modifier.testTag("submit_report_confirm")
                        ) { Text("Submit Complaint") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showReportDialog = null }) { Text("Cancel") }
                    },
                    title = { Text("Report Flagged $type") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Help secure Zama Bazar by detailing violation parameters relative to ID [$id]. Approved complaints instantly inform sub-admins.", fontSize = 13.sp)
                            Text("Select Category:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(categories) { category ->
                                    FilterChip(
                                        selected = selectedReasonCategory == category,
                                        onClick = { selectedReasonCategory = category },
                                        label = { Text(category, fontSize = 11.sp) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = reasonText,
                                onValueChange = { reasonText = it },
                                label = { Text("Detailed Evidence") },
                                modifier = Modifier.fillMaxWidth().testTag("report_evidence_field")
                            )
                        }
                    }
                )
            }

            // --- Block user dialog ---
            showBlockDialog?.let { targetId ->
                AlertDialog(
                    onDismissRequest = { showBlockDialog = null },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.submitBlockUser(targetId)
                                showBlockDialog = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.testTag("submit_block_confirm")
                        ) { Text("Block User") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showBlockDialog = null }) { Text("Cancel") }
                    },
                    title = { Text("Block User?") },
                    text = {
                        Text("Are you sure you want to block '$targetId'? You will no longer receive any messages, private offers, or transport queries from them.")
                    }
                )
            }

            // --- Shift Roles Overlay ---
            if (showRoleSwitcherDialog) {
                val rolesList = listOf("Buyer", "Seller", "Rider", "Driver", "Doctor", "Super Admin", "Sub Admin")
                AlertDialog(
                    onDismissRequest = { showRoleSwitcherDialog = false },
                    confirmButton = {
                        TextButton(onClick = { showRoleSwitcherDialog = false }) { Text("Close") }
                    },
                    title = { Text("Simulate User Role") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Instantly swap contexts to verify customized workspace modules, permission restrictions, and payment workflows:", fontSize = 13.sp)
                            LazyColumn {
                                items(rolesList) { r ->
                                    Card(
                                        onClick = {
                                            viewModel.loginAsRole(r)
                                            showRoleSwitcherDialog = false
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .testTag("role_pill_$r"),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (currentRole == r) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = when(r) {
                                                    "Super Admin" -> Icons.Default.Settings
                                                    "Sub Admin" -> Icons.Default.AccountBox
                                                    "Buyer" -> Icons.Default.ShoppingCart
                                                    "Seller" -> Icons.Default.ShoppingCart
                                                    "Rider" -> Icons.Default.LocationOn
                                                    "Driver" -> Icons.Default.LocationOn
                                                    else -> Icons.Default.Add
                                                },
                                                contentDescription = r,
                                                tint = if (currentRole == r) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = r,
                                                fontWeight = FontWeight.Bold,
                                                color = if (currentRole == r) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}

// ==========================================
// VIEW 1: HOME CATALOG & SMART REQUEST FEED
// ==========================================
@Composable
fun MarketplaceView(
    viewModel: ZamaViewModel,
    allProducts: List<ProductEntity>,
    allRequests: List<SmartRequestEntity>,
    allAnnouncements: List<AnnouncementEntity>,
    onRequestReport: (String, String) -> Unit,
    onRequestBlock: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var voiceRecordingSimulated by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("All") }
    var smartRequestText by remember { mutableStateOf("") }
    var smartRequestCat by remember { mutableStateOf("Electronics") }

    val categoriesList = listOf("All", "Electronics", "Healthcare", "Vehicles", "Services", "Freelance")

    val filteredProducts = allProducts.filter {
        (selectedCategory == "All" || it.category == selectedCategory) &&
                (searchQuery.isEmpty() || it.name.lowercase().contains(searchQuery.lowercase()) || it.description.lowercase().contains(searchQuery.lowercase()))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI Compliance Scan Tool section
        item {
            AiScannerWidget(viewModel)
        }

        // Header announcements carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Announcements Desk",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (allAnnouncements.isEmpty()) {
                    Text("No announcements.", color = Color.Gray, fontSize = 12.sp)
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(allAnnouncements) { ann ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.width(280.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                            Text(ann.category, fontSize = 9.sp, color = Color.Black)
                                        }
                                        Text(
                                            text = "Verified Broadcaster",
                                            fontSize = 9.sp,
                                            color = Color.LightGray
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = ann.text,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Search options: Voice search and text search
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Interactive Smart Search", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search products, rides, services...") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("marketplace_search_input"),
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear Seach")
                                    }
                                }
                            }
                        )

                        // Voice Search Simulation Button
                        IconButton(
                            onClick = {
                                voiceRecordingSimulated = true
                                searchQuery = "iPhone 15 Pro Max"
                            },
                            modifier = Modifier
                                .background(
                                    if (voiceRecordingSimulated) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                                    CircleShape
                                )
                                .testTag("voice_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Voice Speech Search Input Indicator",
                                tint = if (voiceRecordingSimulated) Color.Black else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (voiceRecordingSimulated) {
                        Text(
                            text = "🎤 Voice recognized: 'iPhone 15 Pro Max' (Results filtered)",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        // Category Quick Filters Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categoriesList) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 12.sp) }
                    )
                }
            }
        }

        // Products Catalog
        item {
            Text(
                text = "Featured Catalog Listings",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (filteredProducts.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Warning, contentDescription = "Empty", modifier = Modifier.size(48.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("No products match filters.", color = Color.Gray)
                }
            }
        } else {
            items(filteredProducts) { item ->
                ProductListCard(
                    product = item,
                    viewModel = viewModel,
                    onRequestReport = { onRequestReport("Product", item.id.toString()) },
                    onRequestBlock = { onRequestBlock(item.sellerId) }
                )
            }
        }

        // Smart Buyer category-base broadcasting request generator
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Smart Request Broadcaster",
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Need a custom taxi quote, doctor consult, grocery delivery, or specific parts? Describe it! Relevant verified sellers bid on your request instantly.",
                        fontSize = 11.sp,
                        color = Color.LightGray
                    )

                    OutlinedTextField(
                        value = smartRequestText,
                        onValueChange = { smartRequestText = it },
                        label = { Text("Describe specific needs with voice or images...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("smart_request_input"),
                        maxLines = 3
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Category:", fontSize = 11.sp, color = Color.Gray)
                            Box {
                                var expanded by remember { mutableStateOf(false) }
                                Button(
                                    onClick = { expanded = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.background)
                                ) {
                                    Text(smartRequestCat, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                }
                                DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false }
                                ) {
                                    categoriesList.filter { it != "All" }.forEach { c ->
                                        DropdownMenuItem(
                                            text = { Text(c) },
                                            onClick = {
                                                smartRequestCat = c
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (smartRequestText.isNotEmpty()) {
                                    viewModel.postSmartRequest(smartRequestText, smartRequestCat)
                                    smartRequestText = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.testTag("submit_smart_request_button")
                        ) {
                            Text("Broadcast", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // List of Active Broadcaster requests to show comparative bidding
        item {
            Text(
                text = "Zama Broadcast Requests Ledger",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (allRequests.isEmpty()) {
            item {
                Text("No broadcasts active currently.", color = Color.Gray, fontSize = 12.sp)
            }
        } else {
            items(allRequests) { request ->
                BroadcasterRequestCard(viewModel, request, onRequestBlock, onRequestReport)
            }
        }
    }
}

@Composable
fun AiScannerWidget(viewModel: ZamaViewModel) {
    var descToScan by remember { mutableStateOf("") }
    val scannerResult by viewModel.aiRiskAnalysis.collectAsState()
    val loading by viewModel.aiLoading.collectAsState()

    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.Star, contentDescription = "AI Scanner", tint = MaterialTheme.colorScheme.primary)
                Text("Gemini AI Compliance Scanner", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Text("Paste suspicious messages or listings to evaluate spam or escrow scam risk scores instantly.", fontSize = 11.sp, color = Color.LightGray)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = descToScan,
                    onValueChange = { descToScan = it },
                    placeholder = { Text("e.g., 'Transfer model via private card outside escrow...'", fontSize = 11.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_scanner_input")
                )
                Button(
                    onClick = {
                        if (descToScan.isNotEmpty()) {
                            viewModel.runAiComplianceScan(descToScan)
                        }
                    },
                    enabled = !loading,
                    modifier = Modifier.testTag("run_scan_pushed")
                ) {
                    if (loading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Scan", fontSize = 12.sp)
                    }
                }
            }

            scannerResult?.let { result ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Scan Verdict Assessment:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        Text(result, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ProductListCard(
    product: ProductEntity,
    viewModel: ZamaViewModel,
    onRequestReport: () -> Unit,
    onRequestBlock: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}"),
        border = if (product.isSponsored) BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary) else null
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = product.name,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                    if (product.isSponsored) {
                        Badge(containerColor = MaterialTheme.colorScheme.tertiary) {
                            Text("SPONSORED", fontSize = 8.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(
                    text = "$${product.price}",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 15.sp
                )
            }

            Text(
                text = "Merchant ID: ${product.sellerId} • Category: ${product.category}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 2.dp)
            )

            Text(
                text = product.description,
                style = MaterialTheme.typography.bodySmall,
                color = Color.LightGray,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Interactive buttons for Buy (Escrow) and Safety (Report/Block)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = {
                            viewModel.startEscrowTransaction(
                                product.sellerId,
                                product.price,
                                "Purchase of ${product.name} under Escrow safety hold."
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("buy_escrow_${product.id}")
                    ) {
                        Text("Buy with Escrow", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    }

                    // Direct message simulation
                    IconButton(
                        onClick = {
                            viewModel.activeChatPartner.value = product.sellerId
                            viewModel.sendChatMessage(product.sellerId, "Hi! I am interested in your listing: '${product.name}'")
                        },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.background, RoundedCornerShape(8.dp))
                            .testTag("p2p_message_${product.sellerId}")
                    ) {
                        Icon(Icons.Default.Email, contentDescription = "P2P Chat Button", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onRequestReport,
                        modifier = Modifier.testTag("report_listing_${product.id}")
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = "Report Listing Button", tint = Color.Red, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = onRequestBlock,
                        modifier = Modifier.testTag("block_seller_${product.sellerId}")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Block Seller Button", tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun BroadcasterRequestCard(
    viewModel: ZamaViewModel,
    request: SmartRequestEntity,
    onRequestBlock: (String) -> Unit,
    onRequestReport: (String, String) -> Unit
) {
    val responsesList by viewModel.getResponsesForRequest(request.id).collectAsState(initial = emptyList())
    var offerText by remember { mutableStateOf("") }
    var offerPrice by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("request_card_${request.id}"),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Request from [${request.buyerId}]",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                    Text(request.category, fontSize = 9.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Text(
                text = request.text,
                fontSize = 12.sp,
                color = Color.White
            )

            // Dynamic Seller Bid Inputs
            Divider(color = Color.DarkGray)
            Text(
                text = "Offers & Quick Bids (${responsesList.size}):",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.tertiary
            )

            responsesList.forEach { response ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Column {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Store: ${response.sellerId}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "$${response.price}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(response.offerDetails, fontSize = 10.sp, color = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (response.status == "Accepted") {
                                Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                    Text("Accepted", fontSize = 9.sp, color = Color.Black)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        viewModel.startEscrowTransaction(response.sellerId, response.price, "Accepted smart request bid.")
                                        viewModel.acceptResponse(response.id, request.id)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                    modifier = Modifier.testTag("accept_bid_${response.id}")
                                ) {
                                    Text("Accept Bidding", fontSize = 9.sp)
                                }
                            }

                            Row {
                                IconButton(onClick = { onRequestReport("Message", response.id.toString()) }) {
                                    Icon(Icons.Default.Warning, "Report bid", modifier = Modifier.size(12.dp), tint = Color.Red)
                                }
                                IconButton(onClick = { onRequestBlock(response.sellerId) }) {
                                    Icon(Icons.Default.Delete, "Block seller", modifier = Modifier.size(12.dp), tint = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }

            // Quick bid submission block for sellers / drivers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = offerText,
                    onValueChange = { offerText = it },
                    placeholder = { Text("Your custom bid proposal...", fontSize = 10.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("custom_bid_details_${request.id}")
                )
                OutlinedTextField(
                    value = offerPrice,
                    onValueChange = { offerPrice = it },
                    placeholder = { Text("Price", fontSize = 10.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .width(70.dp)
                        .testTag("custom_bid_price_${request.id}")
                )
                IconButton(
                    onClick = {
                        val p = offerPrice.toDoubleOrNull() ?: 50.0
                        if (offerText.isNotEmpty()) {
                            viewModel.offerBidding(request.id, offerText, p)
                            offerText = ""
                            offerPrice = ""
                        }
                    },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                        .testTag("submit_bid_${request.id}")
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.Black, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}


// ==========================================
// VIEW 2: MULTI-ROLE MODULAR DASHBOARD PANELS
// ==========================================
@Composable
fun SpecialRolesDashboardView(
    viewModel: ZamaViewModel,
    currentRole: String,
    currentUser: UserEntity?,
    allProducts: List<ProductEntity>,
    allRequests: List<SmartRequestEntity>,
    onRequestReport: (String, String) -> Unit,
    onRequestBlock: (String) -> Unit
) {
    val messages by viewModel.chatMessages.collectAsState()
    val partner by viewModel.activeChatPartner.collectAsState()
    var inputMessage by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Role Mode Identifier Badge",
                        modifier = Modifier.size(28.dp),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Module Workspace: $currentRole",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Acting as user '${currentUser?.name ?: "Demo User"}' under absolute biometric trust framework.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Module contents switcher
        when (currentRole) {
            "Seller" -> {
                item {
                    SellerSection(viewModel, allProducts)
                }
            }
            "Rider" -> {
                item {
                    RiderDeliveryTrackingSection(viewModel)
                }
            }
            "Driver" -> {
                item {
                    TaxiDriverDispatchBiddingSection(viewModel, allRequests)
                }
            }
            "Doctor" -> {
                item {
                    DoctorClinicAppointmentsSection(viewModel)
                }
            }
            else -> {
                // Default fallback if Buyer or others
                item {
                    BuyerSocialP2PSection(viewModel)
                }
            }
        }

        // --- Integrated Live P2P Chat Module ---
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, Color.DarkGray)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Email, contentDescription = "P2P Chats Client", tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = if (partner != null) "Chat Room with $partner" else "Secured P2P Chat",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        partner?.let {
                            IconButton(onClick = { viewModel.activeChatPartner.value = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Exit Chat Client", tint = Color.Gray)
                            }
                        }
                    }

                    if (partner == null) {
                        Text(
                            text = "No active conversation selected. Tap any merchant's chat icon in listings to initiate transaction parameters safely.",
                            fontSize = 11.sp,
                            color = Color.LightGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .height(160.dp)
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (messages.isEmpty()) {
                                item {
                                    Text("Live chat initiated. Enter message with standard escrow safeguards.", color = Color.Gray, fontSize = 10.sp)
                                }
                            } else {
                                items(messages) { msg ->
                                    val isMe = msg.senderId == viewModel.currentUser.value?.id
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                                    ) {
                                        Surface(
                                            color = if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Column(modifier = Modifier.weight(1f, fill = false)) {
                                                    Text(
                                                        text = msg.text,
                                                        fontSize = 11.sp,
                                                        color = if (isMe) Color.Black else Color.White
                                                    )
                                                }
                                                // Report & Block in chats
                                                if (!isMe) {
                                                    IconButton(
                                                        onClick = { onRequestReport("Message", msg.id.toString()) },
                                                        modifier = Modifier.size(16.dp).padding(start = 4.dp)
                                                    ) {
                                                        Icon(Icons.Default.Warning, contentDescription = "Report chat msg inline", tint = Color.Red, modifier = Modifier.size(12.dp))
                                                    }
                                                    IconButton(
                                                        onClick = { onRequestBlock(msg.senderId) },
                                                        modifier = Modifier.size(16.dp)
                                                    ) {
                                                        Icon(Icons.Default.Delete, contentDescription = "Block chat sender inline", tint = Color.Gray, modifier = Modifier.size(12.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = inputMessage,
                                onValueChange = { inputMessage = it },
                                placeholder = { Text("Type safe credentials here", fontSize = 11.sp) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_input_text_pushed")
                            )
                            IconButton(
                                onClick = {
                                    if (inputMessage.isNotEmpty()) {
                                        viewModel.sendChatMessage(partner!!, inputMessage)
                                        inputMessage = ""
                                    }
                                },
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                                    .testTag("chat_send_button_pushed")
                            ) {
                                Icon(Icons.Default.Send, contentDescription = "Send UI message push", tint = Color.Black, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SellerSection(viewModel: ZamaViewModel, allProducts: List<ProductEntity>) {
    var prodName by remember { mutableStateOf("") }
    var prodPrice by remember { mutableStateOf("") }
    var prodDesc by remember { mutableStateOf("") }
    var prodCat by remember { mutableStateOf("Electronics") }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Store Inventory Uploader", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            OutlinedTextField(
                value = prodName,
                onValueChange = { prodName = it },
                label = { Text("Product name") },
                modifier = Modifier.fillMaxWidth().testTag("add_product_name")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = prodPrice,
                    onValueChange = { prodPrice = it },
                    label = { Text("Price ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).testTag("add_product_price")
                )
                OutlinedTextField(
                    value = prodCat,
                    onValueChange = { prodCat = it },
                    label = { Text("Category") },
                    modifier = Modifier.weight(1f).testTag("add_product_cat")
                )
            }

            OutlinedTextField(
                value = prodDesc,
                onValueChange = { prodDesc = it },
                label = { Text("Marketing details / Escrow guidelines") },
                modifier = Modifier.fillMaxWidth().testTag("add_product_desc")
            )

            Button(
                onClick = {
                    val priceVal = prodPrice.toDoubleOrNull() ?: 200.0
                    if (prodName.isNotEmpty()) {
                        viewModel.addProduct(prodName, prodCat, priceVal, prodDesc)
                        prodName = ""
                        prodPrice = ""
                        prodDesc = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("submit_uploaded_product_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Launch Listing & Save to Database", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RiderDeliveryTrackingSection(viewModel: ZamaViewModel) {
    var activeRiderState by remember { mutableStateOf("Idle (Awaiting delivery dispatcher invite...)") }
    var demoGpsLat by remember { mutableStateOf(34.555) }
    var demoGpsLng by remember { mutableStateOf(69.203) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Verified Rider Dashboard (GPS & Routes)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("Active status: $activeRiderState", fontSize = 12.sp, fontWeight = FontWeight.Bold)

            // Simulated Google Map indicator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(Color.DarkGray, RoundedCornerShape(10.dp))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.LocationOn, contentDescription = "Mock Map Routes", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                    Text("Live GPS Server Core (Google Maps API)", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("Kabul Central Coordinates: Lat $demoGpsLat, Lng $demoGpsLng", fontSize = 10.sp, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Recommended Route: Pul-e-Charkhi highway to Shahr-e-Naw (optimized for multi-drop)", fontSize = 9.sp, color = MaterialTheme.colorScheme.primary)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        activeRiderState = "ACTIVE (Delivering Order #1042)"
                        demoGpsLat = 34.567
                        demoGpsLng = 69.221
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1f).testTag("rider_set_delivering_order")
                ) {
                    Text("Accept Dispatch Run", fontSize = 10.sp, color = Color.Black)
                }

                Button(
                    onClick = {
                        activeRiderState = "Arrived • Order Delivered (Awaiting Escrow release approval)"
                        demoGpsLat = 34.555
                        demoGpsLng = 69.203
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.weight(1f).testTag("rider_set_finished_trip")
                ) {
                    Text("Complete Run & Claim", fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
fun TaxiDriverDispatchBiddingSection(viewModel: ZamaViewModel, allRequests: List<SmartRequestEntity>) {
    val transportRequests = allRequests.filter { it.category == "Vehicles" || it.text.lowercase().contains("driver") || it.text.lowercase().contains("taxi") }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.LocationOn, contentDescription = "Taxi rides dispatch integration module", tint = MaterialTheme.colorScheme.primary)
                Text("Taxi / Ride Hailing Workspace", fontWeight = FontWeight.Bold)
            }
            Text("Fare Bidding Algorithm: Place quick proposals directly on active transit requests nearby.", fontSize = 11.sp, color = Color.LightGray)

            if (transportRequests.isEmpty()) {
                Text("No transport or driver requests active currently near you. (Broadcasters will appear once posted)", color = Color.Gray, fontSize = 11.sp)
            } else {
                transportRequests.forEach { req ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Transit Query from: ${req.buyerId}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text(req.text, fontSize = 12.sp)
                            Button(
                                onClick = {
                                    viewModel.offerBidding(req.id, "Taxi Fare Bid: Luxury Private Sedan, safe transit.", 45.0)
                                },
                                modifier = Modifier.testTag("driver_place_bid_${req.id}")
                            ) {
                                Text("Bid $45.0 on Trip", fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DoctorClinicAppointmentsSection(viewModel: ZamaViewModel) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.Add, contentDescription = "Doctor consultations framework", tint = MaterialTheme.colorScheme.primary)
                Text("Doctor & Clinic Consult Desk", fontWeight = FontWeight.Bold)
            }
            Text("Manage active tele-consult appointment requests. Clinical credentials verified under platform rules.", fontSize = 11.sp, color = Color.LightGray)

            listOf(
                "Appt #1: Ahmad Ali (Reason: Heart Rate Stethoscope Consult Request) • Confirmed",
                "Appt #2: Zarmina Khan (Reason: Pharmacy Prescription Dispatch Verify) • Pending"
            ).forEach { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(item, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun BuyerSocialP2PSection(viewModel: ZamaViewModel) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Verified Buyer Activity Feed", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("Verify addresses, track reviews, or browse custom matched offers on your smart requests.", fontSize = 12.sp, color = Color.White)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background, RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Saved Delivery Points (Smart GPS)", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("• Ahmad Ali, Apt 4B, Jadeed Tower, Shahr-e-Naw, Kabul", fontSize = 11.sp)
                }
            }
        }
    }
}




// ==========================================
// VIEW 3: LEDGER, ESCROW PAYMENTS & FILE DISPUTES
// ==========================================
@Composable
fun EscrowLedgerView(
    viewModel: ZamaViewModel,
    allTransactions: List<TransactionEntity>,
    allDisputes: List<DisputeEntity>,
    currentUser: UserEntity?
) {
    var sendTargetMerchant by remember { mutableStateOf("seller_demo") }
    var sendEscrowAmt by remember { mutableStateOf("") }
    var sendPurposeDetails by remember { mutableStateOf("") }

    var disputeTargetTx by remember { mutableStateOf("") }
    var disputeReasonInput by remember { mutableStateOf("") }
    var disputeEvidenceInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Core Escrow explanation Banner
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Escrow Account System Explained (Platform Fee: 1%)", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                    Text("Funds are securely held by Zama Bazar smart backend database upon purchase initialization. Money is ONLY credited to the merchant's balance block AFTER the buyer validates item satisfaction. Either party can initiate real-time arbitration in case of disputes.", fontSize = 11.sp, color = Color.LightGray)
                }
            }
        }

        // Active Wallet Simulator balance card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("My Zama Wallet Vault Balances", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(
                            text = "$${String.format("%.2f", currentUser?.walletBalance ?: 0.0)}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Button(
                        onClick = { viewModel.depositDemoWalletFunds(500.0) },
                        modifier = Modifier.testTag("add_funds_wallet")
                    ) {
                        Text("Add $500")
                    }
                }
            }
        }

        // Custom Escrow Builder form
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Direct Escrow Payment Contract Builder", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                    OutlinedTextField(
                        value = sendTargetMerchant,
                        onValueChange = { sendTargetMerchant = it },
                        label = { Text("Enter Merchant Username ID") },
                        modifier = Modifier.fillMaxWidth().testTag("escrow_recipient_id")
                    )

                    OutlinedTextField(
                        value = sendEscrowAmt,
                        onValueChange = { sendEscrowAmt = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text("Direct Funds Amount ($)") },
                        modifier = Modifier.fillMaxWidth().testTag("escrow_amount_id")
                    )

                    OutlinedTextField(
                        value = sendPurposeDetails,
                        onValueChange = { sendPurposeDetails = it },
                        label = { Text("Details of agreement under 1% escrow fee") },
                        modifier = Modifier.fillMaxWidth().testTag("escrow_details_id")
                    )

                    Button(
                        onClick = {
                            val amt = sendEscrowAmt.toDoubleOrNull() ?: 100.0
                            if (sendTargetMerchant.isNotEmpty()) {
                                viewModel.startEscrowTransaction(sendTargetMerchant, amt, sendPurposeDetails)
                                sendEscrowAmt = ""
                                sendPurposeDetails = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth().testTag("initialize_escrow_contract")
                    ) {
                        Text("Lock Funds in secure escrow ledger", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Active Escrow Statements List
        item {
            Text(
                text = "My Active Escrow Transactions Ledger",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (allTransactions.isEmpty()) {
            item {
                Text("No escrow records found.", color = Color.Gray, fontSize = 11.sp)
            }
        } else {
            items(allTransactions) { tx ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Contract ID: #${tx.id} (${tx.status})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = when(tx.status) {
                                    "Held in Escrow" -> MaterialTheme.colorScheme.tertiary
                                    "Released" -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.error
                                }
                            )
                            Text(
                                text = "$${tx.amount}",
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(tx.details, fontSize = 11.sp, color = Color.White)
                        Text("Buyer: [${tx.buyerId}] • Merchant: [${tx.sellerId}] (commission 1%: $${tx.commission})", fontSize = 10.sp, color = Color.LightGray)

                        // If Held, show Release or File Dispute
                        if (tx.status == "Held in Escrow") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { viewModel.releaseEscrowPayment(tx.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.testTag("release_escrow_${tx.id}")
                                ) {
                                    Text("Release funds", fontSize = 10.sp, color = Color.Black)
                                }
                                Button(
                                    onClick = { 
                                        disputeTargetTx = tx.id.toString()
                                        disputeReasonInput = "Package arrived damaged / missing components."
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.testTag("file_dispute_${tx.id}")
                                ) {
                                    Text("Dispute contract", fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dispute generator widget form
        if (disputeTargetTx.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Open Dispute on Agreement Block", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)

                        OutlinedTextField(
                            value = disputeTargetTx,
                            onValueChange = { disputeTargetTx = it },
                            label = { Text("Target Contract ID") },
                            modifier = Modifier.fillMaxWidth().testTag("dispute_target_tx_input")
                        )

                        OutlinedTextField(
                            value = disputeReasonInput,
                            onValueChange = { disputeReasonInput = it },
                            label = { Text("Reasons of dispute/violation") },
                            modifier = Modifier.fillMaxWidth().testTag("dispute_reason_input")
                        )

                        OutlinedTextField(
                            value = disputeEvidenceInput,
                            onValueChange = { disputeEvidenceInput = it },
                            label = { Text("Add Verification Screen URI or Evidence links") },
                            modifier = Modifier.fillMaxWidth().testTag("dispute_evidence_input")
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val txId = disputeTargetTx.toIntOrNull()
                                    if (txId != null) {
                                        viewModel.openDispute(txId, disputeReasonInput, disputeEvidenceInput)
                                        disputeTargetTx = ""
                                        disputeReasonInput = ""
                                        disputeEvidenceInput = ""
                                    }
                                },
                                modifier = Modifier.weight(1f).testTag("lodge_dispute_complain"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text("Lodge Dispute", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { disputeTargetTx = "" },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel")
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// VIEW 4: ADMIN SAFETY PANEL & AUDIT LOGS
// ==========================================
@Composable
fun SecurityModerationDashboardView(
    viewModel: ZamaViewModel,
    allReports: List<ReportEntity>,
    allDisputes: List<DisputeEntity>,
    allUsers: List<UserEntity>,
    currentUser: UserEntity?
) {
    var globalAnnouncementText by remember { mutableStateOf("") }
    var globalAnnouncementCat by remember { mutableStateOf("All") }
    var dynamicCommCat by remember { mutableStateOf("Electronics") }
    var dynamicCommRate by remember { mutableStateOf("1.5") }

    val userCommissions by viewModel.customCommissions.collectAsState()

    // Determine permissions (Sub Admin or Super Admin get layout controls)
    val hasAdminRights = currentUser?.role == "Super Admin" || currentUser?.role == "Sub Admin"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!hasAdminRights) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Settings, contentDescription = "Security restricted badge alert", tint = MaterialTheme.colorScheme.error)
                            Text("Security Permission Required", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                        Text("You must be logged in as a Super Admin or Sub Admin to access report lists, unban/ban profiles review forms, dispute decision buttons, or change commission configurations dynamically. Click 'Switch' at the top to adapt permissions.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }
        } else {
            // Admin control widgets
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings Icon Admin", tint = MaterialTheme.colorScheme.primary)
                            Text("Admin Dynamic Commission Override", fontWeight = FontWeight.Bold)
                        }
                        Text("Override standard default 1% fee configuration instantly across user types and stores without releasing app updates:", fontSize = 11.sp, color = Color.LightGray)

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = dynamicCommCat,
                                onValueChange = { dynamicCommCat = it },
                                label = { Text("Category", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f).testTag("admin_commission_cat_field")
                            )
                            OutlinedTextField(
                                value = dynamicCommRate,
                                onValueChange = { dynamicCommRate = it },
                                label = { Text("New Rate %", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f).testTag("admin_commission_rate_field")
                            )
                        }

                        Button(
                            onClick = {
                                val rateNum = (dynamicCommRate.toDoubleOrNull() ?: 1.0) / 100.0
                                viewModel.updatePlatformCommission(dynamicCommCat, rateNum)
                            },
                            modifier = Modifier.fillMaxWidth().testTag("admin_submit_commission_overrides"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Apply Dynamic Pricing Override", color = Color.Black, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Active commissions schema catalog:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        userCommissions.forEach { (cat, pct) ->
                            Text("• $cat: ${pct * 100}% platform charges", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            // Global Announcement Sender
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Send Global Emergency Announcements", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                        OutlinedTextField(
                            value = globalAnnouncementText,
                            onValueChange = { globalAnnouncementText = it },
                            label = { Text("Emergency Popup Announcement Text") },
                            modifier = Modifier.fillMaxWidth().testTag("admin_announcement_input")
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Target Segment:", fontSize = 11.sp)
                                Row {
                                    listOf("All", "Sellers", "Riders").forEach { tag ->
                                        FilterChip(
                                            selected = globalAnnouncementCat == tag,
                                            onClick = { globalAnnouncementCat = tag },
                                            label = { Text(tag, fontSize = 9.sp) },
                                            modifier = Modifier.padding(horizontal = 2.dp)
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    if (globalAnnouncementText.isNotEmpty()) {
                                        viewModel.postGlobalAnnouncement(globalAnnouncementText, globalAnnouncementCat)
                                        globalAnnouncementText = ""
                                    }
                                },
                                modifier = Modifier.testTag("admin_broadcast_announcement")
                            ) {
                                Text("Broadcast", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Moderation User Badge List Approver (super admin exclusive)
            if (currentUser?.role == "Super Admin") {
                item {
                    Text(
                        text = "National ID & Selfie Verification Queue",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                val pendingVerificationUsers = allUsers.filter { it.verificationStatus == "Pending" || it.verificationStatus == "None" }
                if (pendingVerificationUsers.isEmpty()) {
                    item { Text("All verified. Verification queue empty.", color = Color.Gray, fontSize = 11.sp) }
                } else {
                    items(pendingVerificationUsers) { usr ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Column {
                                        Text("${usr.name} [${usr.id}]", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text("Role: ${usr.role} • Registered: ${usr.phone}", fontSize = 11.sp)
                                    }
                                    Badge(
                                        containerColor = if (usr.isVerified) MaterialTheme.colorScheme.primary else Color.Red
                                    ) {
                                        Text(usr.verificationStatus, fontSize = 9.sp, color = Color.Black)
                                    }
                                }
                                Text("Submitted ID File URI Mock: ${usr.idDocumentUri ?: "Pending Document Upload"}", fontSize = 10.sp, color = Color.LightGray)
                                Text("Submitted Biometric Selfie Mock: ${usr.selfieUri ?: "Pending Selfie photo"}", fontSize = 10.sp, color = Color.LightGray)

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = { viewModel.approveUserVerification(usr.id, true) },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        modifier = Modifier.testTag("verify_approve_button_${usr.id}")
                                    ) {
                                        Text("Approve Badge", fontSize = 10.sp, color = Color.Black)
                                    }
                                    Button(
                                        onClick = { viewModel.approveUserVerification(usr.id, false) },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                        modifier = Modifier.testTag("verify_reject_button_${usr.id}")
                                    ) {
                                        Text("Reject", fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Reports queue List
            item {
                Text(
                    text = "Incoming Safety Complaints Reports Queue",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (allReports.isEmpty()) {
                item {
                    Text("No safety reports filed. Pure high-integrity catalog.", color = Color.Gray, fontSize = 11.sp)
                }
            } else {
                items(allReports) { report ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Report File #${report.id} on type ${report.targetType}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                    Text(report.status, fontSize = 8.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                            Text("Reporter User ID: [${report.reporterId}]", fontSize = 10.sp, color = Color.Gray)
                            Text("Flagged Target ID: [${report.targetId}]", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Detail Complain rationale: ${report.reason}", fontSize = 11.sp, color = Color.White)

                            // Moderation Action triggers
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.moderateReportAction(report.id, "Warning") },
                                    modifier = Modifier.testTag("action_warn_${report.id}"),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                                ) {
                                    Text("Warn profile", fontSize = 8.sp)
                                }
                                Button(
                                    onClick = { viewModel.moderateReportAction(report.id, "Product Removal") },
                                    modifier = Modifier.testTag("action_remove_prod_${report.id}"),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                                ) {
                                    Text("Delete product", fontSize = 8.sp)
                                }
                                Button(
                                    onClick = { viewModel.moderateReportAction(report.id, "Permanent Ban") },
                                    modifier = Modifier.testTag("action_perm_ban_${report.id}"),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Text("Ban User Account", fontSize = 8.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Disputes Arbitration Queue list
            item {
                Text(
                    text = "Escrow Disputes Arbitration Queue",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            val unsolvedDisputes = allDisputes.filter { it.status == "Open" }
            if (unsolvedDisputes.isEmpty()) {
                item {
                    Text("No pending escrow disputes. Payments stream cleanly.", color = Color.Gray, fontSize = 11.sp)
                }
            } else {
                items(unsolvedDisputes) { dispute ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Audit Dispute #${dispute.id} corresponding Agreement Contract ID: #${dispute.transactionId}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text("Raised by: ${dispute.openedBy}", fontSize = 11.sp, color = Color.Gray)
                            Text("Rationale details: ${dispute.reason}", fontSize = 11.sp, color = Color.White)
                            Text("Evidence files/links: ${dispute.evidence}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { viewModel.resolveDispute(dispute.id, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.weight(1f).testTag("arbitrate_buyer_refund_${dispute.id}")
                                ) {
                                    Text("Refund Buyer", fontSize = 10.sp, color = Color.Black)
                                }
                                Button(
                                    onClick = { viewModel.resolveDispute(dispute.id, false) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                    modifier = Modifier.weight(1f).testTag("arbitrate_seller_pay_${dispute.id}")
                                ) {
                                    Text("Release to Seller", fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// VIEW 5: SECURITY, OTP LOGINS, KYC BADGES
// ==========================================
@Composable
fun ProfileVerificationView(
    viewModel: ZamaViewModel,
    currentUser: UserEntity?
) {
    var regPhone by remember { mutableStateOf("") }
    var regName by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regRole by remember { mutableStateOf("Buyer") }

    var stepVerifyOtp by remember { mutableStateOf(false) }
    var otpSmsCode by remember { mutableStateOf("") }

    var uploadDocUri by remember { mutableStateOf("https://zamabazar.io/kyc/national_id_card.png") }
    var uploadSelfieUri by remember { mutableStateOf("https://zamabazar.io/kyc/selfie_scanned_verified.png") }

    var show2faConfigured by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Biometric National ID Badge info status block
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Biometric KYC Identification Badges",
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Zama Bazar enforces strict biometric identity check. Sellers, Riders, Drivers, and Doctors receive custom Verification Badges. Secure escrow funds are unlocked instantly for certified high-trust score players.",
                        fontSize = 11.sp,
                        color = Color.LightGray
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    if (currentUser == null) {
                        Text("Not authenticated. Please perform verified phone signup below.", color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Acount Name: ${currentUser.name}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                if (currentUser.isVerified) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Active certified verify badge", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text("Account Identifier ID: [${currentUser.id}]", fontSize = 11.sp)
                            Text("OTP Phone Registered: ${currentUser.phone}", fontSize = 11.sp)
                            Text("Trust Score Level Indicator: ${currentUser.trustScore}/100", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Badge Status Code: ${currentUser.verificationStatus}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                }
            }
        }

        // OTP Phone Registration signup Simulator form
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("P2P Biometric OTP Sign-Up Station", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                    if (!stepVerifyOtp) {
                        OutlinedTextField(
                            value = regName,
                            onValueChange = { regName = it },
                            label = { Text("Display full name") },
                            modifier = Modifier.fillMaxWidth().testTag("reg_name_input")
                        )
                        OutlinedTextField(
                            value = regPhone,
                            onValueChange = { regPhone = it },
                            label = { Text("OTP Phone Number (+93...)") },
                            modifier = Modifier.fillMaxWidth().testTag("reg_phone_input")
                        )
                        OutlinedTextField(
                            value = regEmail,
                            onValueChange = { regEmail = it },
                            label = { Text("Credentials Email list") },
                            modifier = Modifier.fillMaxWidth().testTag("reg_email_input")
                        )

                        // Role picker Row
                        Text("Pick Custom Profile Workspace Segment:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf("Buyer", "Seller", "Rider", "Driver", "Doctor")) { role ->
                                FilterChip(
                                    selected = regRole == role,
                                    onClick = { regRole = role },
                                    label = { Text(role, fontSize = 11.sp) }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (regPhone.isNotEmpty()) {
                                    stepVerifyOtp = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth().testTag("reg_submit_phone")
                        ) {
                            Text("Generate Biometric OTP Verification", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text("Biometric SMS Verification Pin Code sent to '$regPhone'.", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        OutlinedTextField(
                            value = otpSmsCode,
                            onValueChange = { otpSmsCode = it },
                            label = { Text("6-Digit OTP Code (MOCK: '223344')") },
                            modifier = Modifier.fillMaxWidth().testTag("otp_code_pushed")
                        )

                        Button(
                            onClick = {
                                viewModel.performDemoSignUp(regPhone, regName, regEmail, regRole)
                                stepVerifyOtp = false
                                otpSmsCode = ""
                                regPhone = ""
                                regName = ""
                                regEmail = ""
                            },
                            modifier = Modifier.fillMaxWidth().testTag("otp_confirm_signed"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Text("Verify Credentials & Authenticate Profile", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Complete Verification Upload checklist Form (KYC selfie upload document)
        if (currentUser != null && currentUser.verificationStatus != "Approved") {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Submit Biometric KYC verification Files", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("Configure scanner and submit high contrast National ID and verified selfie verification images to unlock unrestricted escrow releases:", fontSize = 11.sp, color = Color.LightGray)

                        OutlinedTextField(
                            value = uploadDocUri,
                            onValueChange = { uploadDocUri = it },
                            label = { Text("National ID Photo (Document Link)") },
                            modifier = Modifier.fillMaxWidth().testTag("kyc_doc_field")
                        )

                        OutlinedTextField(
                            value = uploadSelfieUri,
                            onValueChange = { uploadSelfieUri = it },
                            label = { Text("Biometric Selfie Photo Link") },
                            modifier = Modifier.fillMaxWidth().testTag("kyc_selfie_field")
                        )

                        Button(
                            onClick = {
                                viewModel.submitVerificationDetails(uploadDocUri, uploadSelfieUri)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth().testTag("kyc_submit_verification_payload")
                        ) {
                            Text("Submit payload to super admin database", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Two-Factor Authentication (2FA) Toggle switch
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Profile Account Security: Two-Factor (2FA)", fontWeight = FontWeight.Bold)
                        Text("Enforce SMS token confirmation before each escrow debit transaction.", fontSize = 10.sp, color = Color.LightGray)
                    }
                    Switch(
                        checked = show2faConfigured,
                        onCheckedChange = { show2faConfigured = it },
                        modifier = Modifier.testTag("2fa_toggle_switch_pushed")
                    )
                }
            }
        }

        // Block User History desk logs
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Refresh, "Block user log lists and history tracker", tint = MaterialTheme.colorScheme.error)
                        Text("My Blocked Users History", fontWeight = FontWeight.Bold)
                    }
                    Text("Toggle configurations to freeze spam accounts, prevent unsolicited bidding rates, and secure private metrics:", fontSize = 11.sp, color = Color.LightGray)

                    viewModel.currentUser.value?.let { user ->
                        val blockedList by viewModel.getBlockedUsers(user.id).collectAsState(initial = emptyList())
                        if (blockedList.isEmpty()) {
                            Text("Your blocked directory is empty. Tap any catalog block button to secure settings.", color = Color.Gray, fontSize = 11.sp)
                        } else {
                            blockedList.forEach { block ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Blocked Account ID: [${block.blockedId}]", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    TextButton(onClick = { viewModel.submitUnblockUser(block.blockedId) }) {
                                        Text("Unblock", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
