package com.example.ui.screens

import android.app.TimePickerDialog
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.TextStyle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entities.*
import com.example.ui.theme.ColorHighPriority
import com.example.ui.theme.ColorLowPriority
import com.example.ui.theme.ColorMediumPriority
import com.example.ui.theme.SlateGray
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.InprepViewModel
import java.text.SimpleDateFormat
import java.util.*

// --- MAIN WRAPPER CONTAINER SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InprepMainApp(viewModel: InprepViewModel) {
    val progress by viewModel.progressState.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.appThemeDarkMode.collectAsStateWithLifecycle()
    val activeAlarm by viewModel.alarmActiveNotification.collectAsStateWithLifecycle()

    val isOnline by viewModel.isNetworkAvailable.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncingCloud.collectAsStateWithLifecycle()
    val cachedOfflineCount by viewModel.cachedOfflineActionsCount.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("dashboard") }
    var showGoogleConnectDialogInApp by remember { mutableStateOf(false) }

    // --- HOISTED COIN ECONOMY & INTEGRATIONS HUB STATE FOR NAVIGATION AND HEADER SYNC ---
    var selectedAvatarByStudent by remember { mutableStateOf("Classic Scholar") }
    var purchasedAvatars by remember { mutableStateOf(setOf("Classic Scholar")) }
    var purchasedBadges by remember { mutableStateOf(setOf<String>()) }
    var purchasedBatches by remember { mutableStateOf(setOf<String>()) }
    var expandedInteractivePanel by remember { mutableStateOf("Shop & Avatars") }

    val initials = progress?.displayName?.split(" ")
        ?.mapNotNull { it.firstOrNull()?.toString() }
        ?.joinToString("")?.take(2)?.uppercase() ?: "IP"

    MyApplicationTheme(darkTheme = isDarkTheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Scaffold(
                topBar = {
                    Column(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.background)
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Rounded dynamic avatar indicating equipped emojis & premium unlocked gold border
                                val avatarEmoji = when (selectedAvatarByStudent) {
                                    "Classic Scholar" -> "🎓"
                                    "Brainy Newton" -> "🔬"
                                    "Quantum Curie" -> "⚛️"
                                    "Astro Galileo" -> "🔭"
                                    else -> "🎓"
                                }

                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (purchasedBadges.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .border(BorderStroke(2.dp, Color(0xFFFFB300)), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = avatarEmoji,
                                                fontSize = 20.sp
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = avatarEmoji,
                                            fontSize = 20.sp
                                        )
                                    }
                                }

                                Column {
                                    Text(
                                        text = "Inprep",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        lineHeight = 18.sp
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (isSyncing) "SYNCING..." 
                                                   else if (!isOnline) "OFFLINE FALLBACK ($cachedOfflineCount)" 
                                                   else "ONLINE | SYNC ACTIVE",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (!isOnline) Color(0xFFFF9800) else MaterialTheme.colorScheme.primary,
                                            letterSpacing = 0.5.sp
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(if (isSyncing) Color(0xFFFFEB3B) else if (!isOnline) Color(0xFFFF9800) else Color(0xFF4CAF50))
                                        )
                                    }
                                }
                            }

                            // High density Top Right Actions (Theme, Offline switch, google/manual sync)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Offline Simulation Toggle Switch
                                IconButton(
                                    onClick = { viewModel.toggleOfflineSimulation() },
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(if (!isOnline) Color(0xFFFF9800).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant)
                                        .border(BorderStroke(1.dp, if (!isOnline) Color(0xFFFF9800) else Color.Transparent), CircleShape)
                                        .testTag("toggle_offline_button")
                                ) {
                                    Icon(
                                        imageVector = if (isOnline) Icons.Default.CloudQueue else Icons.Default.CloudOff,
                                        contentDescription = "Simulate Offline Mode",
                                        tint = if (!isOnline) Color(0xFFFF9800) else MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // Manual Google Cloud Sync
                                IconButton(
                                    onClick = { viewModel.triggerManualCloudSync() },
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .testTag("manual_sync_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Sync,
                                        contentDescription = "Google Drive & Calendar Sync",
                                        tint = if (isSyncing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // Theme Mode Toggle
                                IconButton(
                                    onClick = { viewModel.toggleDarkMode() },
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .testTag("dark_mode_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = "Toggle Theme Mode",
                                        tint = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // Google Account profile
                                IconButton(
                                    onClick = { showGoogleConnectDialogInApp = true },
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .border(BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)), CircleShape)
                                        .background(Color.Transparent)
                                        .testTag("connect_google_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccountCircle,
                                        contentDescription = "Sync Cloud Config",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 6.dp
                    ) {
                        NavigationBarItem(
                            selected = activeTab == "dashboard",
                            onClick = { activeTab = "dashboard" },
                            label = { Text("Study Hub") },
                            icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier.testTag("nav_dashboard")
                        )
                        NavigationBarItem(
                            selected = activeTab == "timer",
                            onClick = { activeTab = "timer" },
                            label = { Text("Timer") },
                            icon = { Icon(Icons.Default.Timer, contentDescription = "Focus Timer") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier.testTag("nav_timer")
                        )
                        NavigationBarItem(
                            selected = activeTab == "syllabus",
                            onClick = { activeTab = "syllabus" },
                            label = { Text("Syllabus") },
                            icon = { Icon(Icons.Default.School, contentDescription = "Syllabus Quizzes & Games") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier.testTag("nav_syllabus")
                        )
                        NavigationBarItem(
                            selected = activeTab == "social",
                            onClick = { activeTab = "social" },
                            label = { Text("Leaderboard") },
                            icon = { Icon(Icons.Default.Groups, contentDescription = "Social Board") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier.testTag("nav_social")
                        )
                        NavigationBarItem(
                            selected = activeTab == "resources",
                            onClick = { activeTab = "resources" },
                            label = { Text("Materials") },
                            icon = { Icon(Icons.Default.CloudDownload, contentDescription = "Media Resources") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier.testTag("nav_resources")
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (activeTab) {
                        "dashboard" -> DashboardScreen(
                            viewModel = viewModel,
                            selectedAvatarByStudent = selectedAvatarByStudent,
                            onSelectedAvatarChanged = { selectedAvatarByStudent = it },
                            purchasedAvatars = purchasedAvatars,
                            onPurchasedAvatarsChanged = { purchasedAvatars = it },
                            purchasedBadges = purchasedBadges,
                            onPurchasedBadgesChanged = { purchasedBadges = it },
                            purchasedBatches = purchasedBatches,
                            onPurchasedBatchesChanged = { purchasedBatches = it },
                            expandedInteractivePanel = expandedInteractivePanel,
                            onExpandedInteractivePanelChanged = { expandedInteractivePanel = it }
                        )
                        "timer" -> TimerScreen(viewModel = viewModel)
                        "syllabus" -> SyllabusPlayScreen(viewModel = viewModel)
                        "social" -> SocialLeaderboardScreen(viewModel = viewModel)
                        "resources" -> ResourcesHubScreen(viewModel = viewModel)
                    }

                    // Floating Alarms notification sheet mapping
                    activeAlarm?.let { alarmText ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                .padding(16.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.95f))
                                .border(1.dp, MaterialTheme.colorScheme.onTertiary, RoundedCornerShape(12.dp))
                                .padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Campaign,
                                        contentDescription = "Speaker Alarm",
                                        tint = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Reminder Triggered!",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                            text = alarmText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            viewModel.dismissAlarm()
                                            activeTab = "timer"
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayCircleFilled,
                                            contentDescription = "Start Study Now",
                                            tint = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                    IconButton(onClick = { viewModel.dismissAlarm() }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Dismiss Alarm",
                                            tint = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (showGoogleConnectDialogInApp) {
                        GoogleConnectDialog(
                            onDismiss = { showGoogleConnectDialogInApp = false },
                            onConfirm = { email, name ->
                                viewModel.connectGoogleAccount(email, name)
                                showGoogleConnectDialogInApp = false
                            }
                        )
                    }
                }
            }
        }
    }
}


// --- 1. DASHBOARD STUDY HUB SCREEN ---
@Composable
fun DashboardScreen(
    viewModel: InprepViewModel,
    selectedAvatarByStudent: String,
    onSelectedAvatarChanged: (String) -> Unit,
    purchasedAvatars: Set<String>,
    onPurchasedAvatarsChanged: (Set<String>) -> Unit,
    purchasedBadges: Set<String>,
    onPurchasedBadgesChanged: (Set<String>) -> Unit,
    purchasedBatches: Set<String>,
    onPurchasedBatchesChanged: (Set<String>) -> Unit,
    expandedInteractivePanel: String,
    onExpandedInteractivePanelChanged: (String) -> Unit
) {
    val progress by viewModel.progressState.collectAsStateWithLifecycle()
    val tasks by viewModel.activeTasksState.collectAsStateWithLifecycle()
    val allTasks by viewModel.tasksState.collectAsStateWithLifecycle()
    val sessions by viewModel.sessionsState.collectAsStateWithLifecycle()
    val aiRecommendation by viewModel.geminiRecommendation.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.recommendationLoading.collectAsStateWithLifecycle()

    var showAddTaskDialog by remember { mutableStateOf(false) }
    var showGoogleConnectDialog by remember { mutableStateOf(false) }
    var showAchievementsDialog by remember { mutableStateOf(false) }

    val completedCount = tasks.count { it.isCompleted }
    val totalCount = tasks.size
    val dailyGoalProgress = if (totalCount > 0) {
        (completedCount.toFloat() / totalCount.toFloat() * 100).toInt()
    } else {
        84 // Exact fallback percentage matching our requested high-density theme mockup
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Header Section: High Density Momentum Card ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header Momentum & Level pill row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TODAY'S MOMENTUM",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD0BCFF),
                                letterSpacing = 1.5.sp
                            )
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .background(Color(0xFF49454F))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Level ${progress?.level ?: 14}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE6E1E5)
                            )
                        }
                    }

                    // Main stats display row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "$dailyGoalProgress%",
                                fontSize = 36.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = (-1.5).sp
                            )
                            Text(
                                text = "Daily Study Goal Reached",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF938F99)
                            )
                        }

                        // Main right side stats block
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // XP Points Column
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = String.format("%,d XP", progress?.totalPoints ?: 1240),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = String.format("%,d 🪙", progress?.coins ?: 100),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFFBBF24)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MilitaryTech,
                                    contentDescription = "Leader badge",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    // Micro-Leaderboard Segmented indicator capsules
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (i in 0 until 4) {
                            val opacity = if (i < 3 || (totalCount > 0 && i < (dailyGoalProgress / 25))) 1f else 0.3f
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = opacity))
                            )
                        }
                    }
                }
            }
        }

        // --- Standalone Achievements Trigger Card ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showAchievementsDialog = true }
                    .testTag("card_achievements_launcher"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🏆", fontSize = 20.sp)
                        }
                        Column {
                            Text(
                                text = "Milestones & Achievements",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Tap to track and share unlock rewards!",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateGray
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "View Achievements",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // --- Gemini Personalized recommendation: Rich Purple Gradient ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                ),
                border = BorderStroke(1.dp, Color(0xFFD0BCFF).copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF4F378B), Color(0xFF381E72))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Gemini Spark Icon",
                                    tint = Color(0xFFD0BCFF),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "AI PERSONAL COACH",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.5.sp,
                                    color = Color(0xFFD0BCFF)
                                )
                            }

                            Button(
                                onClick = { viewModel.fetchAiStudyRecommendations() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White.copy(alpha = 0.15f),
                                    contentColor = Color.White
                                ),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .height(32.dp)
                                    .testTag("btn_ask_gemini")
                            ) {
                                Text("Audit Now", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        if (isAiLoading) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.5.dp,
                                    color = Color(0xFFD0BCFF)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Optimizing via Gemini AI...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                        } else if (aiRecommendation.isNotBlank()) {
                            Text(
                                text = aiRecommendation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                textAlign = TextAlign.Start,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Text(
                                text = "Focus on Quantum Physics next. Your recall speed is dropping in Chapter 4.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // --- Tasks Checklist Section Header: Styled list header ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Rule,
                        contentDescription = "Active tasks icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "PRIORITY FOCUS",
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF938F99),
                            letterSpacing = 1.5.sp
                        )
                    )
                }

                FilledTonalButton(
                    onClick = { showAddTaskDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Color(0xFF49454F),
                        contentColor = Color(0xFFE6E1E5)
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("btn_add_task")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Task", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // --- Active Tasks List items ---
        if (tasks.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.SentimentSatisfied,
                            contentDescription = "Inbox Zero",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No pending exam preps!",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Keep track of upcoming deadlines by clicking 'Add Task'. Earn points, level up, and lead the community ranking!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(tasks) { task ->
                TaskCardItem(
                    task = task,
                    onComplete = { viewModel.completeTask(task) },
                    onDelete = { viewModel.deleteTask(task.id) }
                )
            }
        }

        // --- MULTI-FUNCTIONAL INTEGRATIONS HUB (Shop, Parent, Teacher Admin) ---
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth().testTag("integrations_hub_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "INTEGRATED EXPANSIONS HUB",
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.5.sp
                        ),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Tab choices
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val panels = listOf("Shop & Avatars", "Academic Batches", "Parent Oversight", "Teacher Admin Panel")
                        panels.forEach { panel ->
                            val isChosen = expandedInteractivePanel == panel
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isChosen) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    .clickable { onExpandedInteractivePanelChanged(panel) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = panel,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isChosen) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (expandedInteractivePanel == "Shop & Avatars") {
                        // Coin Shop UI
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Premium Shop", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🪙 ${progress?.coins ?: 100} Coins", fontWeight = FontWeight.Black, color = Color(0xFFFFB300), fontSize = 13.sp)
                                }
                            }
                            Text(
                                "Unlock premium student avatars or claim academic title badges using your study coins!",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateGray
                            )

                            // Avatars List
                            Text("Select Avatar", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val shopAvatars = listOf(
                                    Triple("Classic Scholar", "🎓", 0),
                                    Triple("Brainy Newton", "🔬", 50),
                                    Triple("Quantum Curie", "⚛️", 100),
                                    Triple("Astro Galileo", "🔭", 150)
                                )
                                shopAvatars.forEach { (avatarName, emoji, price) ->
                                    val isPurchased = purchasedAvatars.contains(avatarName)
                                    val isEquipped = selectedAvatarByStudent == avatarName
                                    Card(
                                        modifier = Modifier
                                            .width(130.dp)
                                            .border(
                                                BorderStroke(
                                                    2.dp,
                                                    if (isEquipped) MaterialTheme.colorScheme.primary 
                                                    else if (isPurchased) MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f) 
                                                    else Color.Transparent
                                                ),
                                                RoundedCornerShape(12.dp)
                                            ),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(emoji, fontSize = 28.sp)
                                            Text(avatarName, fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1)
                                            if (isEquipped) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(MaterialTheme.colorScheme.primary)
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text("EQUIPPED", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Black)
                                                }
                                            } else if (isPurchased) {
                                                Button(
                                                    onClick = { onSelectedAvatarChanged(avatarName) },
                                                    modifier = Modifier.height(24.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                ) {
                                                    Text("USE", fontSize = 9.sp, color = Color.White)
                                                }
                                            } else {
                                                Button(
                                                    onClick = {
                                                        val currentCoins = progress?.coins ?: 100
                                                        if (currentCoins >= price) {
                                                            viewModel.spendCoins(price) { success ->
                                                                if (success) {
                                                                    onPurchasedAvatarsChanged(purchasedAvatars + avatarName)
                                                                    onSelectedAvatarChanged(avatarName)
                                                                }
                                                            }
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB300)),
                                                    modifier = Modifier.height(24.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                ) {
                                                    Text("🪙 $price", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Badges list
                            Text("Special Badges", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val shopBadges = listOf(
                                    Triple("Equation Slayer", "⚡", 40),
                                    Triple("Historical Voyager", "⚓", 60),
                                    Triple("Vedic Master", "🌌", 80),
                                    Triple("Arcade Legend", "🕹️", 200)
                                )
                                shopBadges.forEach { (badgeName, symbol, price) ->
                                    val isPurchased = purchasedBadges.contains(badgeName)
                                    Card(
                                        modifier = Modifier.width(140.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isPurchased) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f) 
                                                             else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(symbol, fontSize = 20.sp)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(badgeName, fontWeight = FontWeight.Bold, fontSize = 10.sp, maxLines = 1)
                                                if (isPurchased) {
                                                    Text("UNLOCKED", fontSize = 8.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Black)
                                                } else {
                                                    Text(
                                                        text = "🪙 $price",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFFFFB300),
                                                        modifier = Modifier.clickable {
                                                            val currentCoins = progress?.coins ?: 100
                                                            if (currentCoins >= price) {
                                                                viewModel.spendCoins(price) { success ->
                                                                    if (success) {
                                                                        onPurchasedBadgesChanged(purchasedBadges + badgeName)
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else if (expandedInteractivePanel == "Academic Batches") {
                        // CBSE / State Board Live Batches section
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Academic Coaching Batches", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("🪙 ${progress?.coins ?: 100} Coins", fontWeight = FontWeight.Black, color = Color(0xFFFFB300), fontSize = 13.sp)
                            }
                            Text(
                                "Unlock premium topic batches. Spend your hard earned study coins to enroll, access custom offline notes, and start live tests!",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateGray
                            )

                            val courseBatches = listOf(
                                Triple("Class 9th Foundation Victory Batch", "Full year NCERT science and math booster syllabus.", 100),
                                Triple("Class 10th Super Board Warriors Batch", "Intensive CBSE boards strategies to guarantee 95% answers.", 120),
                                Triple("Class 11th Elite Science Batch", "Comprehensive JEE/NEET prep focusing on core derivations.", 150),
                                Triple("Class 12th Pinnacle Board Ace Batch", "Extensive boards revision with full solved integration sheets.", 180),
                                Triple("Vedic Mathematics Speed Tricks Batch", "Unlock lightning calculation skills to solve equations fast.", 80),
                                Triple("AI Prompting & Python Academy Batch", "Prompt design patterns, automation loops and structures.", 90),
                                Triple("Web Development Foundations Course Batch", "Design responsive offline components & dashboard files.", 100),
                                Triple("Creative Writing & Elocution Mastery Batch", "Refine vocabulary and speak persuasively at youth parliaments.", 70)
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                courseBatches.forEach { (batchTitle, desc, price) ->
                                    val isEnrolled = purchasedBatches.contains(batchTitle)
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isEnrolled) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                                                             else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                        ),
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (isEnrolled) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                                    else Color.Transparent
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = batchTitle,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        color = if (isEnrolled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    if (isEnrolled) {
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("⚡ ENROLLED", fontSize = 8.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(desc, fontSize = 10.sp, color = SlateGray)
                                            }

                                            if (isEnrolled) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(MaterialTheme.colorScheme.primary)
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text("ACTIVE", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                                }
                                            } else {
                                                Button(
                                                    onClick = {
                                                        val currentCoins = progress?.coins ?: 100
                                                        if (currentCoins >= price) {
                                                            viewModel.spendCoins(price) { success ->
                                                                if (success) {
                                                                    onPurchasedBatchesChanged(purchasedBatches + batchTitle)
                                                                }
                                                            }
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB300)),
                                                    modifier = Modifier.height(28.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                                ) {
                                                    Text("🪙 $price", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else if (expandedInteractivePanel == "Parent Oversight") {
                        // Helper states for simulated Guardian interactions
                        var parentWeeklyReportEnabled by remember { mutableStateOf(true) }
                        var parentSponsorGoalCoinsRewarded by remember { mutableStateOf(false) }

                        // Parent Dashboard UI
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Guardian Portal", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("Connected child: ${progress?.displayName ?: "Scholar Student"}", fontSize = 11.sp, color = SlateGray)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFE8F5E9))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("PARENTS PORTAL ACTIVE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                }
                            }

                            // Child study stats
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Card(
                                    modifier = Modifier.weight(1f),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("ACCURACY %", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SlateGray)
                                        Text("88.4%", fontSize = 16.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                                        Text("CBSE State Benchmark", fontSize = 8.sp, color = SlateGray)
                                    }
                                }
                                Card(
                                    modifier = Modifier.weight(1f),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("STUDY ATTENDANCE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SlateGray)
                                        Text("96.2%", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF4CAF50))
                                        Text("Daily logs streak intact", fontSize = 8.sp, color = SlateGray)
                                    }
                                }
                            }

                            // Attendance Tracker
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("DAILY PROGRESS & ATTENDANCE CALENDAR", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SlateGray)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        val weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                                        val attendanceStatus = listOf(true, true, true, true, true, true, false)
                                        weekDays.zip(attendanceStatus).forEach { (day, attended) ->
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(day, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SlateGray)
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(CircleShape)
                                                        .background(if (attended) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = if (attended) "✔" else "✖",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (attended) Color(0xFF2E7D32) else Color(0xFFC62828)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Interactive Parent Oversight controls
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("GUARDIAN REMEDIAL & INCENTIVE ACTIONS", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                    
                                    // Row 1: Weekly report email switch
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Email Weekly Audit Report Summary", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                        Switch(
                                            checked = parentWeeklyReportEnabled,
                                            onCheckedChange = { parentWeeklyReportEnabled = it }
                                        )
                                    }

                                    // Row 2: Sponsor coin gift
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Incentivize: Gift child +50 Study Coins", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                        Button(
                                            onClick = {
                                                if (!parentSponsorGoalCoinsRewarded) {
                                                    viewModel.addCoins(50)
                                                    parentSponsorGoalCoinsRewarded = true
                                                }
                                            },
                                            enabled = !parentSponsorGoalCoinsRewarded,
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB300)),
                                            modifier = Modifier.height(30.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (parentSponsorGoalCoinsRewarded) "GIFTED ✔" else "GIFT 🪙",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }

                                    // Row 3: Assign custom homework task
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Assign Weekend Mock Exam Drill", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                        Button(
                                            onClick = {
                                                viewModel.addNewTask(
                                                    "Weekend Guardian Practice Drill",
                                                    "Assigned by Guardian: Complete 4 chapter modules of mathematics or science reviews.",
                                                    "High",
                                                    "Mathematics",
                                                    3
                                                )
                                            },
                                            modifier = Modifier.height(30.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                        ) {
                                            Text("ASSIGN TASK", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Teacher Admin Panel UI
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Teacher & Admin Console", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("ADMIN ACCESS", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                            Text(
                                "Simulate curriculum adjustments, upload real mock notes, manage user incentives, or trigger a study-streak alert notification to all students.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateGray
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.addCoins(100) },
                                    modifier = Modifier.weight(1f).height(36.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB300))
                                ) {
                                    Text("Grant +100 Coins Incentives", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Button(
                                    onClick = { 
                                        viewModel.addNewTask(
                                            "Admin mock test practice question",
                                            "Solve the extra practice questions uploaded by CBSE NCERT global experts.",
                                            "High",
                                            "Mathematics",
                                            4
                                        )
                                    },
                                    modifier = Modifier.weight(1f).height(36.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Upload Custom Chapter Task", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Add Task Dialog
    if (showAddTaskDialog) {
        AddTaskModalDialog(
            onDismiss = { showAddTaskDialog = false },
            onConfirm = { title, description, priority, subject, slices ->
                viewModel.addNewTask(title, description, priority, subject, slices)
                showAddTaskDialog = false
            }
        )
    }

    // Modal Google Sign In Dialog
    if (showGoogleConnectDialog) {
        GoogleConnectDialog(
            onDismiss = { showGoogleConnectDialog = false },
            onConfirm = { email, name ->
                viewModel.connectGoogleAccount(email, name)
                showGoogleConnectDialog = false
            }
        )
    }

    // Modal Achievements Dialog
    if (showAchievementsDialog) {
        AchievementsDialog(
            progress = progress,
            tasks = allTasks,
            sessionsEmpty = sessions.isEmpty(),
            onDismiss = { showAchievementsDialog = false }
        )
    }
}

@Composable
fun TaskCardItem(
    task: Task,
    onComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val highlightColor = when (task.priority) {
        "High" -> ColorHighPriority
        "Medium" -> ColorMediumPriority
        else -> ColorLowPriority
    }

    val priorityLabel = when (task.priority) {
        "High" -> "Urgent"
        "Medium" -> "Medium"
        else -> "Regular"
    }

    val coinsLabel = when (task.priority) {
        "High" -> "+60 🪙"
        "Medium" -> "+35 🪙"
        else -> "+15 🪙"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_item_${task.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Priority Tag line (w-2 h-10 bg-[#FFB4AB] rounded-full)
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(highlightColor)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = task.subject.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = highlightColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(highlightColor.copy(alpha = 0.12f))
                            .border(BorderStroke(1.dp, highlightColor.copy(alpha = 0.3f)), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "${task.points} PTS",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                    Text(
                        text = coinsLabel,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFBBF24), // Bright gold color
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFBBF24).copy(alpha = 0.12f))
                            .border(BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.3f)), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = task.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = task.description,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Priority Label Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)), RoundedCornerShape(100.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = priorityLabel,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = highlightColor
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Checkbox(
                        checked = task.isCompleted,
                        onCheckedChange = { if (it) onComplete() },
                        modifier = Modifier
                            .scale(0.85f)
                            .testTag("task_check_${task.id}")
                    )

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("task_delete_${task.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete task",
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}


// --- 2. FOCUS TIMER & ACTIVE SESSION CENTER SCREEN ---
@Composable
fun TimerScreen(viewModel: InprepViewModel) {
    val timerSubject by viewModel.timerSubject.collectAsStateWithLifecycle()
    val timerTotalSecs by viewModel.timerTotalSeconds.collectAsStateWithLifecycle()
    val timerLeftSecs by viewModel.timerSecondsLeft.collectAsStateWithLifecycle()
    val isRunning by viewModel.isTimerRunning.collectAsStateWithLifecycle()
    val pendingSessionSaveMins by viewModel.sessionFinishedPendingSave.collectAsStateWithLifecycle()
    val sessionsHistory by viewModel.sessionsState.collectAsStateWithLifecycle()

    var showConfigModal by remember { mutableStateOf(false) }

    // Session feedback dialog states
    var feedbackFocusScore by remember { mutableStateOf(5) }
    var feedbackNotes by remember { mutableStateOf("") }

    val formattedTime = remember(timerLeftSecs) {
        val m = timerLeftSecs / 60
        val s = timerLeftSecs % 60
        String.format("%02d:%02d", m, s)
    }

    val progressFraction = remember(timerLeftSecs, timerTotalSecs) {
        if (timerTotalSecs > 0) timerLeftSecs.toFloat() / timerTotalSecs.toFloat() else 1f
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Active Study target subjects banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocalLibrary,
                            contentDescription = "Library Book",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Current Topic",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                            Text(
                                text = timerSubject,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    IconButton(
                        onClick = { if (!isRunning) showConfigModal = true },
                        enabled = !isRunning,
                        modifier = Modifier.testTag("btn_config_timer")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Change subject or duration",
                            tint = if (isRunning) SlateGray else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Circular Timer Canvas Visual
        item {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(240.dp)
                    .padding(16.dp)
            ) {
                // Background Track
                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                val primaryColor = MaterialTheme.colorScheme.primary
                val secondaryColor = MaterialTheme.colorScheme.secondary

                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = trackColor,
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.linearGradient(listOf(primaryColor, secondaryColor)),
                        startAngle = -90f,
                        sweepAngle = progressFraction * 360f,
                        useCenter = false,
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formattedTime,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isRunning) "FOCUS BLOCKS IN PROGRESS" else "STANDBY SESSION",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isRunning) MaterialTheme.colorScheme.secondary else SlateGray,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        // Timer actions controls
        item {
            Row(
                modifier = Modifier.fillMaxWidth(0.9f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.resetTimer() },
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .testTag("btn_timer_reset")
                ) {
                    Icon(
                        imageVector = Icons.Default.Replay,
                        contentDescription = "Reset Timer",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = {
                        if (isRunning) {
                            viewModel.pauseTimer()
                        } else {
                            viewModel.startTimer()
                        }
                    },
                    modifier = Modifier
                        .height(56.dp)
                        .widthIn(min = 140.dp)
                        .testTag("btn_timer_toggle"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(28.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isRunning) "Pause" else "Start",
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isRunning) "PAUSE STUDY" else "START STUDY",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        // Completed Sesssion Score survey Card triggers
        pendingSessionSaveMins?.let { minutes ->
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Log and Save Session Stats (+${minutes + feedbackFocusScore * 5} XP)",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )

                        Text(
                            text = "Rate your focus concentration standard for this session:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                        )

                        // Stars row rating
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (i in 1..5) {
                                Icon(
                                    imageVector = if (i <= feedbackFocusScore) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "Star rating $i",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clickable { feedbackFocusScore = i }
                                        .testTag("survey_star_$i")
                                )
                            }
                        }

                        // Notes text field
                        OutlinedTextField(
                            value = feedbackNotes,
                            onValueChange = { feedbackNotes = it },
                            placeholder = { Text("What did you accomplish? (e.g., Solved derivatives worksheet)") },
                            textStyle = TextStyle(fontSize = 12.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("survey_notes_input"),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Button(
                            onClick = {
                                viewModel.saveStudySessionWithRating(feedbackFocusScore, feedbackNotes)
                                feedbackNotes = ""
                                feedbackFocusScore = 5
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_save_survey"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Record Academic Logs", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // History logs header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Timeline,
                    contentDescription = "",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Recent Performance Analytics",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Sessions list output
        if (sessionsHistory.isEmpty()) {
            item {
                Text(
                    text = "No study sessions recorded yet. Build an academic streak today!",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            items(sessionsHistory) { session ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = "",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = session.subject,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (session.notes.isNotBlank()) session.notes else "Completed preparation block",
                                    fontSize = 11.sp,
                                    color = SlateGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${session.durationMinutes} mins",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row {
                                for (star in 1..session.focusScore) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "",
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showConfigModal) {
        ConfigureTimerDialog(
            currentSubject = timerSubject,
            currentMinutes = timerTotalSecs / 60,
            onDismiss = { showConfigModal = false },
            onSave = { selectedSubj, selectionMins ->
                viewModel.configureTimer(selectedSubj, selectionMins)
                showConfigModal = false
            }
        )
    }
}


// --- 3. LEADERBOARD & SOCIAL STUDY GROUPS SCREEN ---
@Composable
fun SocialLeaderboardScreen(viewModel: InprepViewModel) {
    val progress by viewModel.progressState.collectAsStateWithLifecycle()
    val groups by viewModel.groupsState.collectAsStateWithLifecycle()
    val groupTasks by viewModel.groupTasksState.collectAsStateWithLifecycle()
    val sharedMedia by viewModel.mediaState.collectAsStateWithLifecycle()

    var activeSocialTab by remember { mutableStateOf("leaderboard") }
    var inputPostText by remember { mutableStateOf("") }
    var inputJoinCode by remember { mutableStateOf("") }
    var inputReferralCode by remember { mutableStateOf("") }
    var referralMessage by remember { mutableStateOf<String?>(null) }
    var joinCodeMessage by remember { mutableStateOf<String?>(null) }

    // Dialog state variables
    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var showInvitePeerDialog by remember { mutableStateOf(false) }
    var showAddGroupTaskDialog by remember { mutableStateOf(false) }

    // Hardcoded high-incentive community participants list for gamified social dashboard feel
    val academicPeers = remember(progress) {
        val userPoints = progress?.totalPoints ?: 0
        val baseList = listOf(
            Triple("Aria Vance", 360, 4),
            Triple("Lucas Sterling", 280, 2),
            Triple("Sophia Martinez", 195, 2),
            Triple("Ishant Jain (You)", userPoints, progress?.level ?: 1),
            Triple("Alex Vance", 120, 1),
            Triple("Tina Patel", 55, 1)
        )
        // Sort dynamically based on latest XP
        baseList.sortedByDescending { it.second }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tab header chooser styled to match High Density
        TabRow(
            selectedTabIndex = if (activeSocialTab == "leaderboard") 0 else 1,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)), RoundedCornerShape(12.dp)),
            indicator = {},
            divider = {}
        ) {
            Tab(
                selected = activeSocialTab == "leaderboard",
                onClick = { activeSocialTab = "leaderboard" },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (activeSocialTab == "leaderboard") Color(0xFF4F378B) else Color.Transparent)
                            .padding(vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "",
                            modifier = Modifier.size(16.dp),
                            tint = if (activeSocialTab == "leaderboard") Color.White else Color(0xFFE6E1E5)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Leaderboard",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (activeSocialTab == "leaderboard") Color.White else Color(0xFFE6E1E5)
                        )
                    }
                },
                modifier = Modifier.testTag("tab_ranks")
            )
            Tab(
                selected = activeSocialTab == "groups",
                onClick = { activeSocialTab = "groups" },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (activeSocialTab == "groups") Color(0xFF4F378B) else Color.Transparent)
                            .padding(vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Diversity3,
                            contentDescription = "",
                            modifier = Modifier.size(16.dp),
                            tint = if (activeSocialTab == "groups") Color.White else Color(0xFFE6E1E5)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Study Rooms",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (activeSocialTab == "groups") Color.White else Color(0xFFE6E1E5)
                        )
                    }
                },
                modifier = Modifier.testTag("tab_groups")
            )
        }

        if (activeSocialTab == "leaderboard") {
            // Rankings list container
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "GLOBAL LEADERBOARD",
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD0BCFF),
                            letterSpacing = 1.5.sp
                        )
                    )
                    Text(
                        text = "Participate offline/online. Gain points by finishing tasks or using the focus clock to overtake your study partners!",
                        style = TextStyle(
                            fontSize = 11.sp,
                            color = Color(0xFF938F99)
                        ),
                        modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                    )
                }

                items(academicPeers.size) { index ->
                    val peer = academicPeers[index]
                    val isUser = peer.first.contains("You")

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUser) Color(0xFF4F378B).copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = if (isUser) 1.5.dp else 1.dp,
                            color = if (isUser) Color(0xFFD0BCFF) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (index) {
                                                0 -> Color(0xFFFFD700) // Gold
                                                1 -> Color(0xFFC0C0C0) // Silver
                                                2 -> Color(0xFFCD7F32) // Bronze
                                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = if (index <= 2) Color.Black else MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = peer.first,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (isUser) Color(0xFFD0BCFF) else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Scholar Level ${peer.third}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF938F99)
                                    )
                                }
                            }

                            Text(
                                text = "${peer.second} XP",
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = if (isUser) Color(0xFFD0BCFF) else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        } else {
            // Study Groups Section
            val joinedGroup = groups.firstOrNull { it.isJoined }

            if (joinedGroup == null) {
                // Not in any group - display list to join
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().testTag("referral_join_card"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CardMembership, contentDescription = "", tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Invite & Referral Rewards", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                Text(
                                    "Share your academic circles or redeem referral codes from other scholars. Applying code adds 🪙 100 Coins to your balance!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateGray
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = inputReferralCode,
                                        onValueChange = { inputReferralCode = it },
                                        placeholder = { Text("Enter Referral Code (e.g. ISHANT10)") },
                                        singleLine = true,
                                        textStyle = TextStyle(fontSize = 12.sp),
                                        modifier = Modifier.weight(1f).height(50.dp).testTag("input_referral_code_apply"),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    Button(
                                        onClick = {
                                            viewModel.redeemReferralCode(inputReferralCode) { err, coinsAwarded ->
                                                if (err != null) {
                                                    referralMessage = "❌ $err"
                                                } else {
                                                    referralMessage = "🎉 Successfully redeemed! Gained 🪙 $coinsAwarded coins."
                                                    inputReferralCode = ""
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.height(44.dp).testTag("btn_redeem_referral_code")
                                    ) {
                                        Text("Apply", fontSize = 11.sp, color = Color.White)
                                    }
                                }
                                referralMessage?.let { msg ->
                                    Text(msg, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (msg.contains("Successfully")) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error)
                                }

                                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Group, contentDescription = "", tint = MaterialTheme.colorScheme.secondary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Direct Room Join Code", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                                Text(
                                    "Paste a scholar's Circle invitation code (e.g. INPREP-GP-1) to instantly bypass lists and enter their group chat room!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateGray
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = inputJoinCode,
                                        onValueChange = { inputJoinCode = it },
                                        placeholder = { Text("E.g. INPREP-GP-1") },
                                        singleLine = true,
                                        textStyle = TextStyle(fontSize = 12.sp),
                                        modifier = Modifier.weight(1f).height(50.dp).testTag("input_invite_group_join_code"),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    Button(
                                        onClick = {
                                            viewModel.joinGroupByCode(inputJoinCode) { err ->
                                                if (err != null) {
                                                    joinCodeMessage = "❌ $err"
                                                } else {
                                                    joinCodeMessage = "🎉 Joined room successfully! Entering study room..."
                                                    inputJoinCode = ""
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.height(44.dp).testTag("btn_join_group_by_code")
                                    ) {
                                        Text("Join", fontSize = 11.sp, color = Color.White)
                                    }
                                }
                                joinCodeMessage?.let { msg ->
                                    Text(msg, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (msg.contains("Joined")) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Diversity3,
                                    contentDescription = "",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(38.dp)
                                )
                                Text(
                                    text = "Ready to Study Collaboratively?",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Create a custom Academic Circle to challenge your friends, share downloaded local videos, images, and track achievements together!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateGray,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = { showCreateGroupDialog = true },
                                    modifier = Modifier.testTag("btn_show_create_group_dialog"),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Create Custom Circle", color = Color.White)
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Explore Active Academic Group Rooms",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Text(
                            text = "Join study circles to view peer progress alerts and exchange resource advice.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateGray
                        )
                    }

                    items(groups) { group ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = group.name,
                                        fontWeight = FontWeight.ExtraBold,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "${group.memberCount} members",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = group.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateGray
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = { viewModel.joinOrLeaveGroup(group) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(36.dp)
                                        .testTag("btn_join_group_${group.id}"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Enter Study Circle", fontSize = 12.sp, color = Color.White)
                                }
                            }
                        }
                    }
                }
            } else {
                // Displays active Joined Study Circle Board
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Active Circle: ${joinedGroup.name}",
                                        fontWeight = FontWeight.ExtraBold,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = "${joinedGroup.memberCount} Scholars Learning Collaboratively",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { showInvitePeerDialog = true },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        modifier = Modifier.height(36.dp).testTag("btn_invite_peers_icon")
                                    ) {
                                        Icon(Icons.Default.PersonAdd, contentDescription = "Invite Partner", modifier = Modifier.size(16.dp), tint = Color.White)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Invite", fontSize = 11.sp, color = Color.White)
                                    }

                                    IconButton(
                                        onClick = { viewModel.joinOrLeaveGroup(joinedGroup) },
                                        modifier = Modifier.testTag("btn_leave_group")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Logout,
                                            contentDescription = "Leave Study Group",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().testTag("referral_sharing_details_card"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Share, contentDescription = "", tint = MaterialTheme.colorScheme.secondary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Invite Peers & Claim Rewards", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                                Text(
                                    "Your Group invite Join Code: INPREP-GP-${joinedGroup.id}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                                Text(
                                    "Provide this unique code to friends so they can bypass filters and join your group directly! You both will receive 🪙 100 extra coins instantly once matched.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateGray
                                )
                                Button(
                                    onClick = { 
                                        viewModel.awardPoints(10, "Shared Referral Invite Code to friends")
                                        referralMessage = "Copied circle invite link with Ref Code (+10 XP bonus!)"
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("btn_share_peer_referral_direct_link"),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "", modifier = Modifier.size(16.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Copy Install & Circle Join Link", fontSize = 12.sp, color = Color.White)
                                }
                                referralMessage?.let { msg ->
                                    Text(msg, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50), modifier = Modifier.padding(top = 4.dp))
                                }
                            }
                        }
                    }

                    // peer live feeds ticker item
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Campaign,
                                    contentDescription = "Announce icon",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Live Community Activity Feed",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = joinedGroup.recentActivity,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // --- ADDED: Group Task management and progress tracker within group ---
                    item {
                        val filteredGroupTasks = groupTasks.filter { it.groupId == joinedGroup.id }
                        val totalGt = filteredGroupTasks.size
                        val completedGt = filteredGroupTasks.count { it.isCompleted }
                        val groupProgressPercent = if (totalGt > 0) (completedGt.toFloat() / totalGt * 100).toInt() else 0

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.PlaylistAddCheck, contentDescription = "", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Joint Circle Milestones & Goals",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                    }
                                    IconButton(
                                        onClick = { showAddGroupTaskDialog = true },
                                        modifier = Modifier.size(32.dp).testTag("btn_add_group_task")
                                    ) {
                                        Icon(Icons.Default.AddCircle, contentDescription = "Add Goal to Circle", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }

                                // Interactive Progress Track Bar
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Group Completion Speed", fontSize = 11.sp, color = SlateGray)
                                        Text("$completedGt of $totalGt goals ($groupProgressPercent%)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                    LinearProgressIndicator(
                                        progress = if (totalGt > 0) completedGt.toFloat() / totalGt else 0f,
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    )
                                }

                                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                                if (filteredGroupTasks.isEmpty()) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "No milestones registered yet. Click the '+' button to assign a co-study challenge!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SlateGray,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        filteredGroupTasks.forEach { gt ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (gt.isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.04f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                                    .padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = gt.title,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = if (gt.isCompleted) SlateGray else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    if (gt.description.isNotBlank()) {
                                                        Text(gt.description, fontSize = 11.sp, color = SlateGray)
                                                    }
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Box(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(4.dp))
                                                                .background(MaterialTheme.colorScheme.primaryContainer)
                                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                                        ) {
                                                            Text("Assignee: ${gt.assignedTo}", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                                        }
                                                        Text("+${gt.pointsReward} Group XP", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
                                                    }
                                                }

                                                if (!gt.isCompleted) {
                                                    IconButton(
                                                        onClick = { viewModel.completeGroupTask(gt) },
                                                        modifier = Modifier.testTag("btn_complete_gt_${gt.id}")
                                                    ) {
                                                        Icon(Icons.Default.CheckCircle, contentDescription = "Complete Assignment", tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(24.dp))
                                                    }
                                                } else {
                                                    Icon(Icons.Default.CheckCircle, contentDescription = "Challenge Complete", tint = Color(0xFF4CAF50), modifier = Modifier.size(24.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // --- ADDED: Collaborative Shared Study Material Cabinet ---
                    item {
                        val groupCabinetResources = sharedMedia.filter { it.sharedByGroupId == joinedGroup.id }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.FolderOpen, contentDescription = "", tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Shared Circle Material Trunk",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }

                                Text(
                                    text = "Access and synchronize offline folders, PDFs, notes, downloaded videos or reference pictures posted by circle peers.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateGray
                                )

                                if (groupCabinetResources.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                            .padding(12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Circle storage trunk is clean. Head to 'Materials' tab to upload & share study files!",
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.Center,
                                            color = SlateGray
                                        )
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        groupCabinetResources.forEach { mat ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                                    .padding(8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                    Icon(
                                                        imageVector = if (mat.type == "Video") Icons.Default.VideoLibrary else Icons.Default.PictureAsPdf,
                                                        contentDescription = "",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Column {
                                                        Text(mat.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, overflow = TextOverflow.Ellipsis, maxLines = 1)
                                                        Text("${mat.subject} • ${mat.fileSizeMb} MB", fontSize = 10.sp, color = SlateGray)
                                                    }
                                                }

                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    if (!mat.isDownloaded) {
                                                        TextButton(onClick = { viewModel.downloadMediaResource(mat) }) {
                                                            Text("Download", fontSize = 11.sp)
                                                        }
                                                    } else {
                                                        Text(
                                                            text = "Ready offline ✅",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF4CAF50)
                                                        )
                                                    }
                                                    if (mat.type == "Image") {
                                                        IconButton(onClick = { /* simulated image saving visual feedback */ }) {
                                                            Icon(Icons.Default.Save, contentDescription = "Save image", modifier = Modifier.size(16.dp))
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

                    // Pinned Note whiteboard board posting
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.PushPin,
                                        contentDescription = "",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Shared Whiteboard Pinned Note",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = if (joinedGroup.pinnedNotes.isNotBlank()) joinedGroup.pinnedNotes else "No shared announcements yet. Write key objectives below to pin them!",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = inputPostText,
                                        onValueChange = { inputPostText = it },
                                        placeholder = { Text("Post exam tips, notes or questions...") },
                                        textStyle = TextStyle(fontSize = 12.sp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("grp_post_input"),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    IconButton(
                                        onClick = {
                                            if (inputPostText.isNotBlank()) {
                                                viewModel.postGroupNote(joinedGroup, inputPostText)
                                                inputPostText = ""
                                            }
                                        },
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.primary)
                                            .testTag("grp_post_send"),
                                        enabled = inputPostText.isNotBlank()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Send,
                                            contentDescription = "Send post",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- POPUP DIALOG SUBSYSTEMS FOR COLLABORATION HUB ---
    if (showCreateGroupDialog) {
        var groupName by remember { mutableStateOf("") }
        var groupDesc by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showCreateGroupDialog = false }) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Create Collaborative Circle", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = groupName,
                        onValueChange = { groupName = it },
                        label = { Text("Circle Name") },
                        modifier = Modifier.fillMaxWidth().testTag("input_create_group_name")
                    )
                    OutlinedTextField(
                        value = groupDesc,
                        onValueChange = { groupDesc = it },
                        label = { Text("Focus Topic / Subject") },
                        modifier = Modifier.fillMaxWidth().testTag("input_create_group_desc")
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showCreateGroupDialog = false }) { Text("Cancel") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (groupName.isNotBlank()) {
                                    viewModel.createStudyGroup(groupName, groupDesc)
                                    showCreateGroupDialog = false
                                }
                            },
                            enabled = groupName.isNotBlank(),
                            modifier = Modifier.testTag("btn_confirm_create_group")
                        ) {
                            Text("Create", color = Color.White)
                        }
                    }
                }
            }
        }
    }

    if (showInvitePeerDialog) {
        var friendName by remember { mutableStateOf("") }
        val jointGroup = groups.firstOrNull { it.isJoined }

        Dialog(onDismissRequest = { showInvitePeerDialog = false }) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Invite Partner", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text("Share the circle code or enter peer's display name to add their profile to live challenge boards.", style = MaterialTheme.typography.bodySmall, color = SlateGray)
                    OutlinedTextField(
                        value = friendName,
                        onValueChange = { friendName = it },
                        label = { Text("Partner Name") },
                        modifier = Modifier.fillMaxWidth().testTag("input_invite_peer_name")
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showInvitePeerDialog = false }) { Text("Cancel") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (friendName.isNotBlank() && jointGroup != null) {
                                    viewModel.invitePeerToGroup(jointGroup, friendName)
                                    showInvitePeerDialog = false
                                }
                            },
                            enabled = friendName.isNotBlank(),
                            modifier = Modifier.testTag("btn_confirm_invite_peer")
                        ) {
                            Text("Send Invite", color = Color.White)
                        }
                    }
                }
            }
        }
    }

    if (showAddGroupTaskDialog) {
        var gtName by remember { mutableStateOf("") }
        var gtDesc by remember { mutableStateOf("") }
        var gtAssignee by remember { mutableStateOf("Everyone") }
        val jointGroup = groups.firstOrNull { it.isJoined }

        Dialog(onDismissRequest = { showAddGroupTaskDialog = false }) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Circle Co-Goal Milestone", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = gtName,
                        onValueChange = { gtName = it },
                        label = { Text("Goal Title") },
                        modifier = Modifier.fillMaxWidth().testTag("input_gt_title")
                    )
                    OutlinedTextField(
                        value = gtDesc,
                        onValueChange = { gtDesc = it },
                        label = { Text("Goal Specifics (e.g. solve 10 questions)") },
                        modifier = Modifier.fillMaxWidth().testTag("input_gt_desc")
                    )
                    OutlinedTextField(
                        value = gtAssignee,
                        onValueChange = { gtAssignee = it },
                        label = { Text("Assignee (e.g. Aria, Sophia or Everyone)") },
                        modifier = Modifier.fillMaxWidth().testTag("input_gt_assignee")
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAddGroupTaskDialog = false }) { Text("Cancel") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (gtName.isNotBlank() && jointGroup != null) {
                                    viewModel.addNewGroupTask(jointGroup.id, gtName, gtDesc, gtAssignee)
                                    showAddGroupTaskDialog = false
                                }
                            },
                            enabled = gtName.isNotBlank(),
                            modifier = Modifier.testTag("btn_confirm_add_gt")
                        ) {
                            Text("Assign Goal", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}


// --- 4. ALARMS REMINDERS & MEDIA RESOURCE HUB SCREEN ---
@Composable
fun ResourcesHubScreen(viewModel: InprepViewModel) {
    val reminders by viewModel.remindersState.collectAsStateWithLifecycle()
    val mediaResources by viewModel.mediaState.collectAsStateWithLifecycle()
    val activeDownloadId by viewModel.activeDownloadingId.collectAsStateWithLifecycle()
    val downloadPercent by viewModel.downloadProgress.collectAsStateWithLifecycle()
    val groups by viewModel.groupsState.collectAsStateWithLifecycle()
    val joinedGroup = groups.firstOrNull { it.isJoined }

    var showAlarmCreator by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Alarms head
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Alarm,
                    contentDescription = "",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Automated Study Reminders",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            IconButton(
                onClick = { showAlarmCreator = true },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .testTag("btn_alarm_creator")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create Reminder Alarm",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Reminders mapping list box
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                if (reminders.isEmpty()) {
                    Text(
                        text = "No study reminders schedule built. Create one above!",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateGray,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                } else {
                    reminders.forEach { reminder ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (reminder.isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = "",
                                        tint = if (reminder.isActive) MaterialTheme.colorScheme.primary else SlateGray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column {
                                    Text(
                                        text = reminder.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (reminder.isActive) MaterialTheme.colorScheme.onSurface else SlateGray
                                    )
                                    Text(
                                        text = String.format("%02d:%02d • %s • %s", reminder.hour, reminder.minute, reminder.subject, reminder.daysOfWeek),
                                        fontSize = 11.sp,
                                        color = SlateGray
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = reminder.isActive,
                                    onCheckedChange = { viewModel.toggleReminderActive(reminder) },
                                    modifier = Modifier
                                        .scale(0.8f)
                                        .testTag("alarm_switch_${reminder.id}")
                                )
                                IconButton(
                                    onClick = { viewModel.deleteReminder(reminder) },
                                    modifier = Modifier.testTag("alarm_delete_${reminder.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete alarm",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Offline storage section head
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.OfflinePin,
                contentDescription = "",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Offline Lecture Materials Store",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Media Resources Downloading mapping
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(mediaResources) { media ->
                val isCurrentDownloading = activeDownloadId == media.id

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (media.type == "Video") Icons.Default.VideoLibrary else Icons.Default.PictureAsPdf,
                                        contentDescription = "",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column {
                                    Text(
                                        text = media.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${media.subject} • ${media.type} • ${media.fileSizeMb} MB",
                                        fontSize = 11.sp,
                                        color = SlateGray
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Action download buttons
                            if (media.isDownloaded) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Downloaded Successfully",
                                        tint = ColorLowPriority,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    IconButton(
                                        onClick = { viewModel.removeMediaDownload(media) },
                                        modifier = Modifier.testTag("btn_remove_download_${media.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Remove offline cache",
                                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            } else if (isCurrentDownloading) {
                                CircularProgressIndicator(
                                    progress = downloadPercent / 100f,
                                    modifier = Modifier.size(28.dp),
                                    color = MaterialTheme.colorScheme.secondary,
                                    strokeWidth = 3.dp
                                )
                            } else {
                                IconButton(
                                    onClick = { viewModel.downloadMediaResource(media) },
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                                        .testTag("btn_download_${media.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FileDownload,
                                        contentDescription = "Download resource for offline access",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Simulated download percentage feedback banner
                        if (isCurrentDownloading) {
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = downloadPercent / 100f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        // Row of Google Drive upload & Group share controls
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Google Drive Integration Status & Action
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (media.isSyncedDrive) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { viewModel.uploadResourceToGoogleDrive(media) }
                                    .padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (media.isSyncedDrive) Icons.Default.CloudDone else Icons.Default.CloudUpload,
                                    contentDescription = "",
                                    tint = if (media.isSyncedDrive) Color(0xFF2E7D32) else SlateGray,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (media.isSyncedDrive) "Synced with G-Drive" else "Upload to G-Drive",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (media.isSyncedDrive) Color(0xFF2E7D32) else SlateGray
                                )
                            }

                            // Share with Academic Group Circle Action
                            if (joinedGroup != null) {
                                val isShared = media.sharedByGroupId == joinedGroup.id
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (isShared) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { viewModel.shareMaterialWithGroup(media, joinedGroup.id) }
                                        .padding(horizontal = 6.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isShared) Icons.Default.Check else Icons.Default.Share,
                                        contentDescription = "",
                                        tint = if (isShared) MaterialTheme.colorScheme.primary else SlateGray,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = if (isShared) "Shared with Circle" else "Share with Circle",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isShared) MaterialTheme.colorScheme.primary else SlateGray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAlarmCreator) {
        CreateReminderModalDialog(
            onDismiss = { showAlarmCreator = false },
            onConfirm = { alarmTitle, alarmSubj, selectedHour, selectedMin, selectedDays ->
                viewModel.addReminder(alarmTitle, alarmSubj, selectedHour, selectedMin, selectedDays)
                showAlarmCreator = false
            }
        )
    }
}


// --- 5. DETAILED ASSISTANCE DIALOG SUB-SYSTEMS ---

// Add Task Dialog
@Composable
fun AddTaskModalDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("High") }
    var subject by remember { mutableStateOf("Daily Task") }
    var slices by remember { mutableStateOf(2) }

    val subjects = listOf("Daily Task", "Productivity", "Skill Learning", "Study")
    val priorities = listOf("High", "Medium", "Low")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Add Daily & Focus Tasks",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title (e.g., Read book or Daily workout)") },
                    textStyle = TextStyle(fontSize = 13.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_task_title"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Activity Details / Additional Subtasks") },
                    textStyle = TextStyle(fontSize = 13.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_task_desc")
                )

                // Choose Task Category
                Text("Task category:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subjects.forEach { subj ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (subject == subj) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { subject = subj }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = subj,
                                fontSize = 10.sp,
                                color = if (subject == subj) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Choose Priority
                Text("Task Rank Priority Level:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    priorities.forEach { rowPri ->
                        val textCol = when (rowPri) {
                            "High" -> ColorHighPriority
                            "Medium" -> ColorMediumPriority
                            else -> ColorLowPriority
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (priority == rowPri) textCol.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant)
                                .border(width = 1.dp, color = if (priority == rowPri) textCol else Color.Transparent, shape = RoundedCornerShape(4.dp))
                                .clickable { priority = rowPri }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = rowPri,
                                fontSize = 11.sp,
                                color = textCol,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Estimated slices Pomodoro blocks counter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Target Focus Slots (25 min blocks):", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (slices > 1) slices-- }) {
                            Icon(Icons.Default.Remove, contentDescription = "", modifier = Modifier.size(16.dp))
                        }
                        Text("$slices", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        IconButton(onClick = { if (slices < 8) slices++ }) {
                            Icon(Icons.Default.Add, contentDescription = "", modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { if (title.isNotBlank()) onConfirm(title, desc, priority, subject, slices) },
                        enabled = title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("input_task_confirm")
                    ) {
                        Text("Add Priority", color = Color.White)
                    }
                }
            }
        }
    }
}


// Configure Duration & Subject for focus timer Dialog
@Composable
fun ConfigureTimerDialog(
    currentSubject: String,
    currentMinutes: Int,
    onDismiss: () -> Unit,
    onSave: (String, Int) -> Unit
) {
    var subject by remember { mutableStateOf(currentSubject) }
    var minutes by remember { mutableStateOf(currentMinutes) }

    val subjects = listOf("Math", "Physics", "Chemistry", "Biology", "History", "Literature")
    val intervals = listOf(15, 25, 45, 60)

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Configure Study Focus Session",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text("Focus Target Subject Topic:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subjects.take(4).forEach { subj ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (subject == subj) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { subject = subj }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = subj,
                                fontSize = 11.sp,
                                color = if (subject == subj) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Text("Target Duration (Minutes):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    intervals.forEach { mins ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (minutes == mins) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { minutes = mins }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "$mins min",
                                fontSize = 11.sp,
                                color = if (minutes == mins) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(subject, minutes) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Apply Session", color = Color.White)
                    }
                }
            }
        }
    }
}


// Create Reminder Alarm Dialog
@Composable
fun CreateReminderModalDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int, Int, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedSubj by remember { mutableStateOf("Math") }
    var hour by remember { mutableStateOf(9) }
    var minute by remember { mutableStateOf(0) }
    var selectedDays by remember { mutableStateOf("Mon,Wed,Fri") }

    val context = LocalContext.current
    val subjects = listOf("Math", "Physics", "Chemistry", "Biology", "History", "Literature")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Add Customized Reminder Alarm",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Alarm Label (e.g., Physics Practice Drill)") },
                    textStyle = TextStyle(fontSize = 13.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("alarm_input_title"),
                    singleLine = true
                )

                Text("Class Target Subject:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    subjects.take(4).forEach { sub ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (selectedSubj == sub) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { selectedSubj = sub }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = sub,
                                fontSize = 11.sp,
                                color = if (selectedSubj == sub) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Time picker triggers
                Button(
                    onClick = {
                        val tpd = TimePickerDialog(context, { _, h, m ->
                            hour = h
                            minute = m
                        }, hour, minute, true)
                        tpd.show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = "", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = String.format("Set Alarm Time: %02d:%02d (Click to adjustment)", hour, minute),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }

                OutlinedTextField(
                    value = selectedDays,
                    onValueChange = { selectedDays = it },
                    label = { Text("Days Scheduled (e.g. Mon,Wed,Fri)") },
                    textStyle = TextStyle(fontSize = 13.sp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { if (title.isNotBlank()) onConfirm(title, selectedSubj, hour, minute, selectedDays) },
                        enabled = title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("alarm_input_save")
                    ) {
                        Text("Add Reminder", color = Color.White)
                    }
                }
            }
        }
    }
}


// Google account synchronization simulation Dialog
@Composable
fun GoogleConnectDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var email by remember { mutableStateOf("ishantjain9897@gmail.com") }
    var name by remember { mutableStateOf("Ishant Jain") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.CloudQueue,
                    contentDescription = "",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp)
                )

                Text(
                    text = "Sign In with Google Account",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Synchronize your levels, study points accomplishments, personalized routine parameters, and offline resource structures automatically over cloud devices config.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateGray,
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Google Display Name") },
                    textStyle = TextStyle(fontSize = 13.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("google_input_name")
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Google Email Address") },
                    textStyle = TextStyle(fontSize = 13.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("google_input_email")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { if (email.contains("@")) onConfirm(email, name) },
                        enabled = email.contains("@"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("google_btn_confirm")
                    ) {
                        Text("Connect", color = Color.White)
                    }
                }
            }
        }
    }
}

// =========================================================================
// === NEW ADDITION: SYLLABUS, INTERACTIVE QUIZZES & ACADEMY GAMES ===
// =========================================================================

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

data class MatchItem(
    val id: Int,
    val text: String,
    val matchId: Int
)

data class UnscrambleWord(
    val jumbled: String,
    val solution: String,
    val hint: String,
    val academicSubject: String
)

data class ChapterPractice(
    val title: String,
    val classLevel: String,
    val subject: String,
    val keyOutline: String,
    val textbook: String,
    val mcqQuestion: String,
    val mcqOptions: List<String>,
    val mcqCorrect: Int,
    val shortQuestion: String,
    val shortAnswer: String,
    val longQuestion: String,
    val longAnswer: String
)

data class BoardEvent(
    val id: Int,
    val month: String,
    val title: String,
    val details: String,
    val classTarget: String,
    val coinsReward: Int = 100,
    val questions: List<QuizQuestion>
)

@Composable
fun ChapterPrepItemCard(
    chapter: ChapterPractice,
    viewModel: InprepViewModel,
    onActiveTabChange: (String) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    var userMcqSelection by remember { mutableStateOf<Int?>(null) }
    var isMcqChecked by remember { mutableStateOf(false) }
    var mcqScoreText by remember { mutableStateOf("") }
    
    var userShortAnswerInput by remember { mutableStateOf("") }
    var showShortAnswerFeedbackState by remember { mutableStateOf(false) }
    var isLongAnswerVisible by remember { mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (isExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
    ) {
        Column(modifier = Modifier.clickable { 
            isExpanded = !isExpanded
            userMcqSelection = null
            isMcqChecked = false
            mcqScoreText = ""
            userShortAnswerInput = ""
            showShortAnswerFeedbackState = false
        }.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = chapter.textbook,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Expand details",
                    tint = SlateGray,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = chapter.title,
                fontWeight = FontWeight.Black,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Outline: ${chapter.keyOutline}",
                style = MaterialTheme.typography.bodySmall,
                color = SlateGray
            )
            
            if (isExpanded) {
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 4.dp))
                
                // Recommended Resources Title
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LibraryBooks, contentDescription = "", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Recommended Material (NCERT, BYJUS, PW & LearnInsta)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                }
                
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val referencesList = listOf(
                        "NCERT core chapter pages & exemplars" to "Cached PDF",
                        "Detailed CBSE solution outline guides" to "Local Solutions",
                        "Formula sheets & mock practice exams" to "Quick Cheat Sheet",
                        "Smart revision notes & explanations" to "Offline Revision Deck"
                    )
                    referencesList.forEach { (desc, site) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("• $desc", fontSize = 11.sp, color = SlateGray)
                            Text(
                                text = "⚡ $site",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
                
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), modifier = Modifier.padding(vertical = 4.dp))
                
                // --- WORKSTATION: MCQ PRACTICE (+15 COINS) ---
                Text("✍️ Active Prep Practice & Quizzes", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                
                Card(
                     modifier = Modifier.fillMaxWidth(),
                     colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)),
                     border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("PART A: Interactive CBSE MCQ Quiz", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        Text(chapter.mcqQuestion, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        
                        chapter.mcqOptions.forEachIndexed { optIdx, option ->
                            val isSelected = userMcqSelection == optIdx
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent)
                                    .clickable { 
                                        if (!isMcqChecked) {
                                            userMcqSelection = optIdx 
                                        }
                                    }
                                    .padding(vertical = 6.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { 
                                        if (!isMcqChecked) {
                                            userMcqSelection = optIdx 
                                        }
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(option, fontSize = 12.sp)
                            }
                        }
                        
                        if (!isMcqChecked) {
                            Button(
                                onClick = {
                                    if (userMcqSelection != null) {
                                        isMcqChecked = true
                                        if (userMcqSelection == chapter.mcqCorrect) {
                                            viewModel.addCoins(15)
                                            viewModel.awardPoints(10, "Solved MCQ for ${chapter.title}")
                                            mcqScoreText = "🎉 Correct! You earned +15 Coins & +10 XP!"
                                        } else {
                                            mcqScoreText = "❌ Incorrect. The correct answer was: ${chapter.mcqOptions[chapter.mcqCorrect]}"
                                        }
                                    }
                                },
                                enabled = (userMcqSelection != null),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.align(Alignment.End),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Submit MCQ", fontSize = 11.sp, color = Color.White)
                            }
                        } else {
                            Text(mcqScoreText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (mcqScoreText.contains("Correct")) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error)
                        }
                    }
                }
                
                // --- PART B: SHORT QUESTION ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.15f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("PART B: Short Answer Question", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                        Text(chapter.shortQuestion, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        
                        OutlinedTextField(
                            value = userShortAnswerInput,
                            onValueChange = { userShortAnswerInput = it },
                            placeholder = { Text("Draft your response here...") },
                            textStyle = TextStyle(fontSize = 12.sp),
                            modifier = Modifier.fillMaxWidth().height(70.dp),
                            shape = RoundedCornerShape(8.dp)
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Button(
                                onClick = {
                                    viewModel.solveStudentDoubt(
                                        "Compare my short answer: \"$userShortAnswerInput\" with the ideal NCERT answer of \"${chapter.shortAnswer}\" for the question: \"${chapter.shortQuestion}\". Grade my answer out of 5 and give brief feedback.",
                                        chapter.subject,
                                        chapter.classLevel
                                    )
                                    onActiveTabChange("doubt")
                                    userShortAnswerInput = ""
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(34.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Text("Analyze with AI 🤖", fontSize = 10.sp, color = Color.White)
                            }
                            
                            Button(
                                onClick = { showShortAnswerFeedbackState = !showShortAnswerFeedbackState },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(34.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Text(if (showShortAnswerFeedbackState) "Hide Key" else "Reveal Answer Key", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        
                        if (showShortAnswerFeedbackState) {
                            Text("LearnInsta Model Key Answer:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                            Text(chapter.shortAnswer, fontSize = 11.sp, color = SlateGray)
                        }
                    }
                }
                
                // --- PART C: LONG BOARD QUESTION ---
                Card(
                     modifier = Modifier.fillMaxWidth().testTag("long_quest_con_${chapter.title}"),
                     colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                     border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("PART C: Analytical Long Board Question (5 Marks)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(chapter.longQuestion, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        
                        Button(
                            onClick = { isLongAnswerVisible = !isLongAnswerVisible },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text(if (isLongAnswerVisible) "Hide Exemplar Proof" else "Reveal Step-by-Step Exemplar Proof", fontSize = 11.sp, color = Color.White)
                        }
                        
                        if (isLongAnswerVisible) {
                            Text("Board Exam Derivation Steps & Guidelines:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text(chapter.longAnswer, fontSize = 11.sp, color = SlateGray, modifier = Modifier.background(Color.Black.copy(alpha = 0.05f)).padding(8.dp).clip(RoundedCornerShape(4.dp)))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SyllabusPlayScreen(viewModel: InprepViewModel) {
    val progress by viewModel.progressState.collectAsStateWithLifecycle()

    var activePlayTab by remember { mutableStateOf("syllabus") } // "syllabus" or "games", "events", "doubt", "skills"
    var activeFilter by remember { mutableStateOf("All") } // "All", "Math", "Physics", "Chemistry", "Biology"

    // --- CURRICULUM STATES ---
    var selectedClassByStudent by remember { mutableStateOf("Class 10th") }
    var selectedStreamByStudent by remember { mutableStateOf("Science Stream") }
    var selectedSubjectByStudent by remember { mutableStateOf("Mathematics") }
    var expandedChapterIndex by remember { mutableStateOf<Int?>(null) }
    var userMcqSelection by remember { mutableStateOf<Int?>(null) }
    var isMcqChecked by remember { mutableStateOf(false) }
    var mcqScoreText by remember { mutableStateOf("") }
    
    var userShortAnswerInput by remember { mutableStateOf("") }
    var showShortAnswerFeedbackState by remember { mutableStateOf(false) }
    
    // --- AI DOUBT STATES ---
    var chatDoubtQuery by remember { mutableStateOf("") }
    var chatDoubtSubject by remember { mutableStateOf("Mathematics") }
    var chatDoubtClass by remember { mutableStateOf("Class 10th") }
    val aiDoubtText by viewModel.aiDoubtAnswer.collectAsStateWithLifecycle()
    val aiDoubtLoading by viewModel.aiDoubtLoading.collectAsStateWithLifecycle()

    // --- BOARD EVENTS STATES ---
    var activeEventQuiz by remember { mutableStateOf<BoardEvent?>(null) }
    var currentEventQuizIndex by remember { mutableStateOf(0) }
    var selectedEventQuizOption by remember { mutableStateOf<Int?>(null) }
    var isEventQuizAnswerChecked by remember { mutableStateOf(false) }
    var eventQuizCorrectCount by remember { mutableStateOf(0) }
    var isEventQuizFinished by remember { mutableStateOf(false) }

    // --- SKILLS PROGRESS STATES ---
    val skillsStatusMap = remember { mutableStateMapOf<String, Int>() }
    var activeSkillTutorialTitle by remember { mutableStateOf<String?>(null) }
    var activeSkillTutorialContent by remember { mutableStateOf<String?>(null) }

    val skillCourses = remember {
        listOf(
            Triple(
                "Intro to Python Programming & AI Prompting",
                "Master variables, coding loops, algorithms, and prompt engineering parameters. Built by Google Academy.",
                "Lesson 1: Intro to Python Syntax & variables.\nLesson 2: Control flow, if-else, while-for loops.\nLesson 3: String manipulation & arrays.\nLesson 4: AI Prompting & Gemini API fundamentals."
            ),
            Triple(
                "Speed Math & Vedic Mathematics Hacks",
                "Learn high-speed mental arithmetic hacks to multiply and divide 10x faster during competitive Board Exams.",
                "Lesson 1: Base 100 multiplication shortcuts.\nLesson 2: Squaring numbers ending with 5.\nLesson 3: Ekadhikena Purvena Vedic Sutra.\nLesson 4: Fast division estimation hacks."
            ),
            Triple(
                "Web Development Foundations (HTML, CSS, JS)",
                "Construct full responsive layout study planners, build clock tickers, and interact with web resources.",
                "Lesson 1: HTML5 Document structure & semantics.\nLesson 2: CSS styling, colors & responsive layouts.\nLesson 3: JavaScript Variables & basic click events.\nLesson 4: Connecting HTML UI with state storage."
            ),
            Triple(
                "Creative Writing & Public Speaking Mastery",
                "Structure your debate arguments, overcome state jitters, and write highly persuasive educational articles.",
                "Lesson 1: Structuring persuasive arguments.\nLesson 2: Public speaking body language tips.\nLesson 3: Thesis formulation & introductory hooks.\nLesson 4: Effective tone, pace, & voice modulation."
            )
        )
    }

    val syllabusTopicsList = remember {
        listOf(
            Triple("Mathematics - Calculus Limits", "Math", "Continuity definitions, standard trigonometric limits, and limit as x approaches infinity calculations."),
            Triple("Physics - Optics & Light Reflection", "Physics", "Laws of reflection, Snell's equation, planar mirrors, refractive metrics, and focal lengths."),
            Triple("Biology - Cellular Architecture", "Biology", "Eukaryotic cytoplasm, DNA structural instructions, mitochondria ATP cycle, and cell division processes."),
            Triple("Chemistry - Organic Molecular Bonding", "Chemistry", "Covalent molecular bonds, valence properties of Carbon, and basic alkane formulas like Methane.")
        )
    }

    val itemsFiltered = remember(activeFilter) {
        if (activeFilter == "All") syllabusTopicsList else syllabusTopicsList.filter { it.second == activeFilter }
    }

    val syllabusChaptersNew = remember {
        listOf(
            // === Class 9th ===
            ChapterPractice(
                title = "Number Systems",
                classLevel = "Class 9th",
                subject = "Mathematics",
                keyOutline = "Rational and irrational numbers, representing real numbers on number line, laws of exponents for real numbers.",
                textbook = "NCERT Math Class 9 - Chapter 1",
                mcqQuestion = "The decimal representation of an irrational number is always:",
                mcqOptions = listOf("Terminating", "Recurring", "Non-terminating recurring", "Non-terminating non-recurring"),
                mcqCorrect = 3,
                shortQuestion = "Simplify: (3 + √3)(2 + √2).",
                shortAnswer = "Multiplying term-by-term: 3 * 2 + 3 * √2 + √3 * 2 + √3 * √2 = 6 + 3√2 + 2√3 + √6.",
                longQuestion = "Express 0.2353535... (0.2[35] bar) in p/q form where p and q are integers and q is not zero.",
                longAnswer = "Let x = 0.2353535... (1). Since two digits recur, multiply by 100: 100x = 23.5353535... (2). Subtracting (1) from (2): 99x = 23.3, which means x = 233/990. Therefore, 0.235 bar is 233/990."
            ),
            ChapterPractice(
                title = "Motion",
                classLevel = "Class 9th",
                subject = "Science / Physics",
                keyOutline = "Distance and displacement, velocity, uniform & non-uniform motion, acceleration, graphical derivation of motion equations.",
                textbook = "NCERT Science Class 9 - Chapter 8",
                mcqQuestion = "The rate of change of displacement is definition of:",
                mcqOptions = listOf("Speed", "Velocity", "Acceleration", "Distance"),
                mcqCorrect = 1,
                shortQuestion = "Distinguish between speed and velocity.",
                shortAnswer = "Speed is the scalar distance covered per unit time. Velocity is the vector displacement covered per unit time with a specific direction.",
                longQuestion = "Derive the second equation of motion s = ut + 0.5 at² graphically.",
                longAnswer = "From a velocity-time graph, the displacement s is the area under the curve. For uniform acceleration from initial speed u to final speed v: Area of trapezoid = Area of rectangle (u * t) + Area of triangle (0.5 * t * (v - u)). Since v - u = at, substituting gives v - u = at, hence Area = u * t + 0.5 * t * (at) = ut + 0.5 at²."
            ),
            ChapterPractice(
                title = "The French Revolution",
                classLevel = "Class 9th",
                subject = "Social Science",
                keyOutline = "French society in late 18th century, outbreak of revolution, abolition of monarchy, rise of Napoleon Bonaparte.",
                textbook = "NCERT History Class 9 - Chapter 1",
                mcqQuestion = "On which date was the fortress-prison Bastille stormed by revolutionaries?",
                mcqOptions = listOf("14 July 1789", "5 May 1789", "20 June 1791", "21 September 1792"),
                mcqCorrect = 0,
                shortQuestion = "Who belonged to the Three Estates of pre-revolution France?",
                shortAnswer = "Pre-revolution France was divided into: First Estate (Clergy), Second Estate (Nobility), and Third Estate (Peasants, merchants, and professionals who paid all taxes).",
                longQuestion = "What were the primary social, economic, and political causes of the French Revolution?",
                longAnswer = "(1) Social: Division of estates where 90% of the population (Third Estate) paid all royal taxes. (2) Economic: Desperate treasury budget due to wars, leading to severe bread pricing crises. (3) Political: Autocratic rule of Louis XVI and absolute neglect of the Estates General assemblies."
            ),
            ChapterPractice(
                title = "Matter in Our Surroundings",
                classLevel = "Class 9th",
                subject = "Chemistry",
                keyOutline = "Physical nature of matter, states of matter (solid, liquid, gas), effect of change of temperature & pressure, evaporation elements.",
                textbook = "NCERT Science Class 9 - Chapter 1",
                mcqQuestion = "Evaporation of a liquid causes:",
                mcqOptions = listOf("Cooling effect", "Heating effect", "Freezing state", "No change at all"),
                mcqCorrect = 0,
                shortQuestion = "Why does a desert cooler cool better on a hot dry day?",
                shortAnswer = "On a hot dry day, high temperature and low humidity increase the rate of evaporation, which absorbs heat and produces solid cooling.",
                longQuestion = "Define latent heat of fusion and latent heat of vaporization with a scientific explanation.",
                longAnswer = "Latent heat of fusion is the amount of heat energy required to change 1 kg of a solid into a liquid at atmospheric pressure at its melting point. Latent heat of vaporization is the heat energy required to change 1 kg of a liquid into a gas at its boiling point without temperature change."
            ),
            ChapterPractice(
                title = "The Fundamental Unit of Life",
                classLevel = "Class 9th",
                subject = "Biology",
                keyOutline = "Discovery of cell, plasma membrane, cell wall, nucleus, cytoplasm, cellular organelles (mitochondria, plastids, vacuoles).",
                textbook = "NCERT Science Class 9 - Chapter 5",
                mcqQuestion = "Which cell organelle is known as the powerhouse of the cell?",
                mcqOptions = listOf("Lysosome", "Mitochondria", "Golgi Apparatus", "Ribosome"),
                mcqCorrect = 1,
                shortQuestion = "What is osmosis?",
                shortAnswer = "Osmosis is the passage of water from a region of high water concentration through a semi-permeable membrane to a region of low water concentration.",
                longQuestion = "Differentiate between plant cells and animal cells.",
                longAnswer = "Plant cells have a rigid cellulose cell wall, large central vacuoles, and plastids (like chloroplasts) for photosynthesis, with nucleus placed on the side. Animal cells lack a cell wall and plastids, have multiple tiny vacuoles, and the nucleus is centered."
            ),
            ChapterPractice(
                title = "Is Matter Around Us Pure",
                classLevel = "Class 9th",
                subject = "Chemistry",
                keyOutline = "Mixtures and substances, solutions, suspensions, colloidal systems, separation techniques, physical vs chemical changes.",
                textbook = "NCERT Science Class 9 - Chapter 2",
                mcqQuestion = "A mixture of common salt and ammonium chloride can be separated by:",
                mcqOptions = listOf("Filtration", "Sublimation", "Distillation", "Crystallization"),
                mcqCorrect = 1,
                shortQuestion = "What is a colloidal solution? Give an example.",
                shortAnswer = "A colloid is a heterogeneous mixture in which particle sizes are intermediate between true solutions and suspensions (e.g., Milk).",
                longQuestion = "Explain the difference between physical change and chemical change with examples.",
                longAnswer = "Physical changes only alter physical properties (like state, shape, size) without creating new chemical substances (e.g. melting of ice). Chemical changes create entirely new substances with different chemical properties (e.g. burning of paper)."
            ),
            ChapterPractice(
                title = "Tissues",
                classLevel = "Class 9th",
                subject = "Biology",
                keyOutline = "Plant tissues (Meristematic & Permanent), animal tissues (Epithelial, Connective, Muscular, Nervous).",
                textbook = "NCERT Science Class 9 - Chapter 6",
                mcqQuestion = "Which tissue conducts water and dissolved minerals upwards inside plants?",
                mcqOptions = listOf("Phloem", "Xylem", "Parenchyma", "Sclerenchyma"),
                mcqCorrect = 1,
                shortQuestion = "What is the main function of nervous tissue?",
                shortAnswer = "Nervous tissue is composed of neurons which receive and transmit electrical impulses rapidly across the body.",
                longQuestion = "Describe the structure and location of different types of muscle tissues in animals.",
                longAnswer = "(1) Striated muscles: Voluntary, cylindrical, unbranched, multinucleated, present in limbs. (2) Smooth muscles: Involuntary, spindle-shaped, uninucleated, located in walls of internal organs. (3) Cardiac muscles: Involuntary, branched, striated, uninucleated, found exclusively in heart walls."
            ),
            ChapterPractice(
                title = "The Lost Child",
                classLevel = "Class 9th",
                subject = "English",
                keyOutline = "A sweet child goes to a spring fair with his parents, gets fascinated by toys, sweets, and flowers, but loses his way and only wants his parents back when offered those same attractions.",
                textbook = "NCERT English Moments Class 9 - Chapter 1",
                mcqQuestion = "What is the first thing that attracted the lost child at the fair entrance?",
                mcqOptions = listOf("Sweetmeat shop", "Toy shop", "Garland of Gulmohar", "Roundabout swing"),
                mcqCorrect = 1,
                shortQuestion = "What was the child's reaction when the kind stranger tried to soothe him?",
                shortAnswer = "The child rejected the toys, balloons, and sweets, crying only for his lost mother and father.",
                longQuestion = "Write a character sketch of the child and explain the moral of the story.",
                longAnswer = "The story depicts the innocence of a child whose absolute security and happiness come from his parents' presence. At first, he is endlessly enticed by worldly desires, but once separated, everything loses value compared to his core bond."
            ),
            ChapterPractice(
                title = "Kabir ki Saakhian",
                classLevel = "Class 9th",
                subject = "Hindi Course A",
                keyOutline = "कबीर की साखियों में ज्ञान का महत्व, ढोंग-दिखावे का विरोध और सच्चे ईश-प्रेम का वर्णन है।",
                textbook = "NCERT Hindi Kshitiz Class 9 - Chapter 9",
                mcqQuestion = "कबीर के अनुसार 'मानसरोवर' किसका प्रतीक है?",
                mcqOptions = listOf("हिमालय की झील", "पवित्र मन या हृदय", "समुद्र", "तीर्थ स्थल"),
                mcqCorrect = 1,
                shortQuestion = "कबीर ने निंदा करने वालों (निंदक) के संबंध में क्या कहा है?",
                shortAnswer = "कबीर के अनुसार निंदक को सदैव अपने पास रखना चाहिए क्योंकि वह बिना पानी और साबुन के हमारे स्वभाव को निर्मल बना देता है।",
                longQuestion = "कबीर के धार्मिक और सामाजिक विचारों का परिचय दीजिए।",
                longAnswer = "कबीर एक महान समाज सुधारक और संत कवि थे। उन्होंने बाह्य आडंबरों, मूर्तिपूजा, तीर्थयात्रा और जाति-पाति के भेदभाव का तीव्र विरोध किया। वे प्रत्येक मनुष्य के भीतर घट-घट व्यापी राम (ईश्वर) की एकता में विश्वास रखते थे और सादगी, प्रेम, सहिष्णुता तथा सच्चे ज्ञान की साधना पर बल देते थे।"
            ),
            ChapterPractice(
                title = "Basics of Information Technology",
                classLevel = "Class 9th",
                subject = "Information Technology",
                keyOutline = "Computer systems parts, input/output structures, operating systems types, GUI elements, folder directory configuration.",
                textbook = "NCERT IT Class 9 - Unit 1",
                mcqQuestion = "Which of the following is an example of open-source system software?",
                mcqOptions = listOf("MS Windows", "macOS", "Linux", "iOS"),
                mcqCorrect = 2,
                shortQuestion = "Define system software.",
                shortAnswer = "System software controls and manages the hardware of the computer and coordinates other application softwares (e.g. Operating Systems).",
                longQuestion = "Explain the block diagram and essential components of a Computer System.",
                longAnswer = "A computer system consists of: (1) Input Unit (Keyboard, Mouse) to receive instructions. (2) Central Processing Unit (CPU) comprising Control Unit (CU), Arithmetic Logic Unit (ALU), and Memory/Registers. (3) Output Unit (Monitor, Printer) to present results."
            ),

            // === Class 10th ===
            // Mathematics
            ChapterPractice(
                title = "Real Numbers",
                classLevel = "Class 10th",
                subject = "Mathematics",
                keyOutline = "Fundamental Theorem of Arithmetic, Rational and Irrational proofs, decimal expansions of real numbers, prime factorization LCM and HCF relation.",
                textbook = "NCERT Math Class 10 - Chapter 1",
                mcqQuestion = "If two positive integers a and b are written as a = x³y² and b = xy³, where x, y are prime numbers, then HCF(a, b) is:",
                mcqOptions = listOf("xy", "xy²", "x³y³", "x²y²"),
                mcqCorrect = 1,
                shortQuestion = "Prove that √5 is an irrational number.",
                shortAnswer = "Assume √5 is rational, so √5 = p/q where p, q are co-prime integers and q != 0. Squaring gives 5 = p²/q² => 5q² = p². Thus 5 divides p², so 5 divides p. Let p = 5c. Then 5q² = 25c² => q² = 5c². Thus 5 divides q² and so divides q. Therefore 5 is a common factor of p and q, which contradicts that p and q are co-prime, proving √5 is irrational.",
                longQuestion = "State the Fundamental Theorem of Arithmetic. Express 5005 as a product of its prime factors.",
                longAnswer = "Fundamental Theorem of Arithmetic states that every composite number can be uniquely expressed (factorised) as a product of prime numbers, apart from the order in which the prime factors occur. Applying prime factorization to 5005: 5005 is divisible by 5: 5005 = 5 * 1001. Now, 1001 is divisible by 7: 1001 = 7 * 143. 143 is divisible by 11: 143 = 11 * 13. Therefore, 5005 = 5 * 7 * 11 * 13 as a unique product of primes."
            ),
            ChapterPractice(
                title = "Polynomials",
                classLevel = "Class 10th",
                subject = "Mathematics",
                keyOutline = "Geometrical meaning of zeroes, relation between zeroes and coefficients of quadratic polynomials.",
                textbook = "NCERT Math Class 10 - Chapter 2",
                mcqQuestion = "The number of zeroes a cubic polynomial can have is at most:",
                mcqOptions = listOf("1", "2", "3", "4"),
                mcqCorrect = 2,
                shortQuestion = "Find the zeroes of the quadratic polynomial f(x) = 6x² - 3 - 7x.",
                shortAnswer = "Rearranging terms: 6x² - 7x - 3 = 0. Splitting the middle term: 6x² - 9x + 2x - 3 = 0 => 3x(2x - 3) + 1(2x - 3) = 0 => (3x + 1)(2x - 3) = 0. So the zeroes are x = -1/3 and x = 3/2.",
                longQuestion = "Find a quadratic polynomial, the sum and product of whose zeroes are -3 and 2, respectively. Verify the relationship between zeroes and coefficients.",
                longAnswer = "Let zeroes be α and β. Sum (α + β) = -3, and Product (α * β) = 2. The quadratic polynomial formula is x² - (α + β)x + (α * β). Placing values: x² - (-3)x + 2 = x² + 3x + 2. Verification: Let coefficients be a=1, b=3, c=2. Zeroes of x² + 3x + 2 = (x+1)(x+2) are α=-1, β=-2. Sum α+β = -3, which matches -b/a = -3/1 = -3. Product α*β = (-1)*(-2) = 2, which matches c/a = 2/1 = 2. Verifications are fully satisfied."
            ),
            ChapterPractice(
                title = "Pair of Linear Equations in Two Variables",
                classLevel = "Class 10th",
                subject = "Mathematics",
                keyOutline = "Graphical method of solution of pair of linear equations, consistency/inconsistency criteria, algebraic methods (substitution, elimination).",
                textbook = "NCERT Math Class 10 - Chapter 3",
                mcqQuestion = "If the lines given by 3x + 2ky = 2 and 2x + 5y + 1 = 0 are parallel, then the value of k is:",
                mcqOptions = listOf("5/4", "2/5", "15/4", "3/2"),
                mcqCorrect = 2,
                shortQuestion = "Solve the following pair of linear equations by substitution: x + y = 14 and x - y = 4.",
                shortAnswer = "From the second equation, x = y + 4. Substitute x into the first equation: (y + 4) + y = 14 => 2y + 4 = 14 => 2y = 10 => y = 5. Substituting back: x = 5 + 4 = 9. So the solutions are x = 9 and y = 5.",
                longQuestion = "A fraction becomes 9/11 if 2 is added to both numerator and denominator. If 3 is added to both, it becomes 5/6. Find the fraction.",
                longAnswer = "Let the fraction be x/y. According to first condition: (x + 2)/(y + 2) = 9/11 => 11x + 22 = 9y + 18 => 11x - 9y = -4 (Eq 1). According to second condition: (x + 3)/(y + 3) = 5/6 => 6x + 18 = 5y + 15 => 6x - 5y = -3 (Eq 2). Multiply Eq 1 by 5 and Eq 2 by 9: 55x - 45y = -20 and 54x - 45y = -27. Subtracting gives: x = 7. Substituting x = 7 in Eq 2: 6(7) - 5y = -3 => 42 - 5y = -3 => -5y = -45 => y = 9. Hence, the fraction is 7/9."
            ),
            ChapterPractice(
                title = "Quadratic Equations",
                classLevel = "Class 10th",
                subject = "Mathematics",
                keyOutline = "Standard form ax² + bx + c = 0, factorization method, quadratic formula derivation, nature of roots based on discriminant.",
                textbook = "NCERT Math Class 10 - Chapter 4",
                mcqQuestion = "The quadratic equation 2x² - √5x + 1 = 0 has:",
                mcqOptions = listOf("Two distinct real roots", "Two equal real roots", "No real roots", "More than two real roots"),
                mcqCorrect = 2,
                shortQuestion = "Find the roots of the quadratic equation x² - 3x - 10 = 0 by factorization.",
                shortAnswer = "f(x) = x² - 5x + 2x - 10 = 0 => x(x - 5) + 2(x - 5) = 0 => (x - 5)(x + 2) = 0. Therefore, the roots are x = 5 and x = -2.",
                longQuestion = "Find the values of k for which the quadratic equation kx(x - 2) + 6 = 0 has two equal roots.",
                longAnswer = "Rewriting the equation: kx² - 2kx + 6 = 0 here a = k, b = -2k, c = 6. For two equal real roots, the discriminant D = b² - 4ac must be zero. (-2k)² - 4(k)(6) = 0 => 4k² - 24k = 0 => 4k(k - 6) = 0. This gives k = 0 or k = 6. Since a = k cannot be 0 for a quadratic equation, we accept k = 6."
            ),
            ChapterPractice(
                title = "Arithmetic Progressions",
                classLevel = "Class 10th",
                subject = "Mathematics",
                keyOutline = "Derivation of the nth term and sum of first n terms of AP, real world application problems.",
                textbook = "NCERT Math Class 10 - Chapter 5",
                mcqQuestion = "In an AP, if d = -4, n = 7, an = 4, then a is:",
                mcqOptions = listOf("6", "7", "20", "28"),
                mcqCorrect = 3,
                shortQuestion = "Find the summation of first 15 multiples of 8.",
                shortAnswer = "The AP is 8, 16, 24, ... here a = 8, d = 4, n = 15. S15 = n/2 * [2a + (n-1)d] = 15/2 * [2(8) + (14)8] = 15/2 * [16 + 112] = 15/2 * 128 = 15 * 64 = 960.",
                longQuestion = "The sum of the 4th and 8th terms of an AP is 24 and the sum of the 6th and 10th terms is 44. Find the first three terms of this AP.",
                longAnswer = "Let first term be a and common difference be d. T4 + T8 = 24 => (a + 3d) + (a + 7d) = 24 => 2a + 10d = 24 => a + 5d = 12 (Eq 1). T6 + T10 = 44 => (a + 5d) + (a + 9d) = 44 => 2a + 14d = 44 => a + 7d = 22 (Eq 2). Subtracting Eq 1 from Eq 2: 2d = 10 => d = 5. Substituting d = 5 in Eq 1: a + 5(5) = 12 => a + 25 = 12 => a = -13. The first three terms are: a = -13, a+d = -8, a+2d = -3."
            ),
            ChapterPractice(
                title = "Triangles & Coordinate Geometry",
                classLevel = "Class 10th",
                subject = "Mathematics",
                keyOutline = "Basic Proportionality Theorem (BPT/Thales), criteria for similarity of triangles, distance formula, section formula, midpoint ratios.",
                textbook = "NCERT Math Class 10 - Chapter 6 & 7",
                mcqQuestion = "The distance of point P(2, 3) from the x-axis is:",
                mcqOptions = listOf("2 units", "3 units", "√13 units", "5 units"),
                mcqCorrect = 1,
                shortQuestion = "Find the coordinates of the point which divides the join of (-1, 7) and (4, -3) in the ratio 2:3.",
                shortAnswer = "Using the section formula: x = (m1x2 + m2x1)/(m1+m2) = (2*4 + 3*(-1))/(2+3) = (8 - 3)/5 = 1. y = (m1y2 + m2y1)/(m1+m2) = (2*(-3) + 3*7)/(2+3) = (-6 + 21)/5 = 15/5 = 3. So coordinates are (1, 3).",
                longQuestion = "State and prove Thales Theorem (Basic Proportionality Theorem) in a triangle.",
                longAnswer = "Statement: If a line is drawn parallel to one side of a triangle to intersect the other two sides in distinct points, the other two sides are divided in the same ratio. Proof: In triangle ABC, line DE is parallel to BC. Join BE and CD, draw DM perpendicular to AC and EN perpendicular to AB. Area(ADE) = 0.5 * AD * EN. Area(BDE) = 0.5 * DB * EN. Ratio: Area(ADE)/Area(BDE) = AD/DB. Similarly, Area(ADE)/Area(DEC) = AE/EC (using DM as height). But triangles BDE and DEC are on the same base DE and between same parallel lines DE and BC, so Area(BDE) = Area(DEC). Thus, AD/DB = AE/EC. QED."
            ),
            ChapterPractice(
                title = "Trigonometry & Applications",
                classLevel = "Class 10th",
                subject = "Mathematics",
                keyOutline = "Trigonometric ratios of acute angle, trigonometric identities like sin²θ + cos²θ = 1, Heights and Distances, angle of elevation, angle of depression.",
                textbook = "NCERT Math Class 10 - Chapter 8 & 9",
                mcqQuestion = "The value of (9 sec²A - 9 tan²A) is:",
                mcqOptions = listOf("1", "9", "8", "0"),
                mcqCorrect = 1,
                shortQuestion = "If sin A = 3/4, calculate cos A and tan A.",
                shortAnswer = "Since sin A = Opposite/Hypotenuse = 3/4, let opposite = 3k, hypotenuse = 4k. By Pythagoras Theorem: Adjacent = √(Hypotenuse² - Opposite²) = √(16k² - 9k²) = k√7. Therefore, cos A = Adjacent/Hypotenuse = √7/4, and tan A = Opposite/Adjacent = 3/√7.",
                longQuestion = "As observed from the top of a 75m high lighthouse from sea-level, the angles of depression of two ships are 30° and 45°. If one ship is exactly behind the other on the same side, find the distance between the two ships.",
                longAnswer = "Let AB be the lighthouse of height 75m. Let C and D be the two ships. In right-angled triangle ABC (with 45° angle at C): tan(45°) = AB/BC => 1 = 75/BC => BC = 75m. In right-angled triangle ABD (with 30° angle at D): tan(30°) = AB/BD => 1/√3 = 75/BD => BD = 75√3m. The distance between the ships is CD = BD - BC = 75√3 - 75 = 75(√3 - 1) meters."
            ),
            ChapterPractice(
                title = "Statistics & Probability",
                classLevel = "Class 10th",
                subject = "Mathematics",
                keyOutline = "Mean, median and mode of grouped data, cumulative frequency, classical and experimental probability, compound events.",
                textbook = "NCERT Math Class 10 - Chapter 14 & 15",
                mcqQuestion = "Which of the following cannot be the probability of an event?",
                mcqOptions = listOf("2/3", "-1.5", "15%", "0.7"),
                mcqCorrect = 1,
                shortQuestion = "If P(E) = 0.05, what is the probability of 'not E'?",
                shortAnswer = "We know that P(E) + P(not E) = 1. Therefore, P(not E) = 1 - P(E) = 1 - 0.05 = 0.95.",
                longQuestion = "Explain the empirical relationship between the three measures of central tendency (Mean, Median, Mode). Calculate Mode if Mean is 24 and Median is 26.",
                longAnswer = "The empirical relationship between mean, median and mode is given by the formula: Mode = 3 * Median - 2 * Mean. Given: Mean = 24, Median = 26. Substituting the values into the relationship: Mode = 3 * (26) - 2 * (24) = 78 - 48 = 30. Therefore, the Mode is 30."
            ),

            // Science / Physics
            ChapterPractice(
                title = "Light Reflection and Refraction",
                classLevel = "Class 10th",
                subject = "Science / Physics",
                keyOutline = "Reflection of light, spherical mirrors, mirror formula, refractive index, lens formula, power of Lens.",
                textbook = "NCERT Science Class 10 - Chapter 10",
                mcqQuestion = "The focal length of a concave mirror of radius of curvature 30 cm is:",
                mcqOptions = listOf("30 cm", "15 cm", "-15 cm", "-30 cm"),
                mcqCorrect = 2,
                shortQuestion = "State Snell's Law of refraction of light.",
                shortAnswer = "Snell's Law: The ratio of the sine of the angle of incidence to the sine of the angle of refraction is constant for a given pair of media: sin(i) / sin(r) = constant = µ.",
                longQuestion = "Derive the mirror formula 1/f = 1/v + 1/u for a spherical concave mirror.",
                longAnswer = "Using a concave mirror ray diagram forming a real image: From similar triangles ABC and A'B'C, and similar triangles ABF and A'B'F, we establish equivalent ratios of height and distance. Substituting coordinate values containing f, v, and u, and simplifying, we derive 1/f = 1/v + 1/u."
            ),
            ChapterPractice(
                title = "The Human Eye & Colorful World",
                classLevel = "Class 10th",
                subject = "Science / Physics",
                keyOutline = "Refraction of light through a prism, dispersion of light, scattering of light (Tyndall effect), defects of vision (myopia, hypermetropia, presbyopia) and corrections.",
                textbook = "NCERT Science Class 10 - Chapter 11",
                mcqQuestion = "The danger signals installed at the top of tall buildings are red in color because among all other colors, red light is:",
                mcqOptions = listOf("Scattered the most by smoke or fog", "Scattered the least by smoke or fog", "Absorbed the most by air", "Moves fastest in air"),
                mcqCorrect = 1,
                shortQuestion = "What is modern 'power of accommodation' of the human eye?",
                shortAnswer = "The ability of the eye lens to adjust its focal length to clearly see both nearby and distant objects is called the power of accommodation, regulated by the ciliary muscles.",
                longQuestion = "Explain myopia (near-sightedness) defect with ray diagrams. What are its causes and how is it corrected using lenses?",
                longAnswer = "Myopia is a defect where a person can see nearby objects clearly but cannot see distant objects distinctly. Rays from infinity focus in front of the retina. Causes: (1) Excessive curvature of the eye lens. (2) Elongation of the eyeball. Correction: A concave lens of suitable focal length is used to diverge the incoming parallel rays so that they focus precisely on the retina."
            ),
            ChapterPractice(
                title = "Electricity",
                classLevel = "Class 10th",
                subject = "Science / Physics",
                keyOutline = "Electric current, potential difference, Ohm's law, resistance, factors on which resistance depends, series and parallel combination of resistors, heating effects of electric current.",
                textbook = "NCERT Science Class 10 - Chapter 12",
                mcqQuestion = "The resistivity of a certain electrical conductor wire depends primarily on:",
                mcqOptions = listOf("Its length", "Its thickness", "Its shape", "Nature of its material"),
                mcqCorrect = 3,
                shortQuestion = "State Ohm's Law and write its mathematical representation.",
                shortAnswer = "Ohm's Law states that the current flowing through a conductor is directly proportional to the potential difference across its ends, provided temperature remains constant: V = IR.",
                longQuestion = "Derive the formula for equivalent resistance when three resistors R1, R2, and R3 are connected in parallel.",
                longAnswer = "When connected in parallel, potential difference (V) remains same across each resistor. The total current (I) is the sum of currents: I = I1 + I2 + I3. Applying Ohm's law (I = V/R) to each: V/Rp = V/R1 + V/R2 + V/R3. Factoring out V: 1/Rp = 1/R1 + 1/R2 + 1/R3. This proves the reciprocating rule."
            ),
            ChapterPractice(
                title = "Magnetic Effects of Electric Current",
                classLevel = "Class 10th",
                subject = "Science / Physics",
                keyOutline = "Magnetic field lines, field due to current carrying conductor, solenoid fields, force on current carrying conductor, Fleming's Left-Hand Rule, domestic electric circuits.",
                textbook = "NCERT Science Class 10 - Chapter 13",
                mcqQuestion = "The device used for detecting the flow of electric current in a circuit is called a:",
                mcqOptions = listOf("Voltmeter", "Ammeter", "Galvanometer", "Motor"),
                mcqCorrect = 2,
                shortQuestion = "State Fleming's Left Hand Rule.",
                shortAnswer = "Stretch the thumb, forefinger, and middle finger of the left hand mutually perpendicular. If the forefinger points in the direction of the magnetic field and middle finger in direction of current, the thumb points in direction of force/motion on the conductor.",
                longQuestion = "What is an electromagnet? Outline the factors which affect its strength, and explain how a solenoid acts as an electromagnet.",
                longAnswer = "An electromagnet is a temporary strong magnet made by winding insulated copper wire around a soft iron core. Factors: (1) Number of turns. (2) Magnitude of current. (3) Nature of core material. A solenoid acts as an electromagnet when current passes through it, creating strong parallel magnetic lines inside. Inserting soft iron intensifies this magnetic field."
            ),

            // Chemistry
            ChapterPractice(
                title = "Chemical Reactions & Equations",
                classLevel = "Class 10th",
                subject = "Chemistry",
                keyOutline = "Chemical equation balance, types of chemical reactions (combination, decomposition, displacement, double displacement).",
                textbook = "NCERT Science Class 10 - Chapter 1",
                mcqQuestion = "The reaction Fe₂O₃ + 2Al -> Al₂O₃ + 2Fe is an example of a:",
                mcqOptions = listOf("Combination", "Double displacement", "Decomposition", "Displacement reaction"),
                mcqCorrect = 3,
                shortQuestion = "Why should a magnesium ribbon be cleaned before burning in air?",
                shortAnswer = "Magnesium ribbon is cleaned to remove the protective layer of basic magnesium carbonate from its surface so that it can burn readily in oxygen.",
                longQuestion = "Define Redox reaction. Identify the substance oxidized and reduced in: CuO + H₂ -> Cu + H₂O.",
                longAnswer = "Redox: A reaction in which both oxidation (gain of oxygen/loss of electrons) and reduction (loss of oxygen/gain of electrons) take place simultaneously. In CuO + H₂ -> Cu + H₂O, H₂ is oxidized to H₂O, and CuO is reduced to Cu."
            ),
            ChapterPractice(
                title = "Acids, Bases and Salts",
                classLevel = "Class 10th",
                subject = "Chemistry",
                keyOutline = "Definitions based on H+ and OH- ions, general properties of acids and bases, pH scale concept, importance of pH, preparation of sodium hydroxide, bleaching powder, baking soda, washing soda, plaster of paris.",
                textbook = "NCERT Science Class 10 - Chapter 2",
                mcqQuestion = "What is the pH level of a solution that turns red litmus paper to blue?",
                mcqOptions = listOf("1", "4", "5", "10"),
                mcqCorrect = 3,
                shortQuestion = "Why does an aqueous solution of acid conduct electricity?",
                shortAnswer = "An acid dissociates in water to release hydrogen ions (H+ or H3O+ ions) which act as charge carriers to conduct electric current through the aqueous solution.",
                longQuestion = "Give chemical formulas and one key application for Bleaching Powder, Baking Soda, and Plaster of Paris.",
                longAnswer = "(1) Bleaching Powder: CaOCl₂, used for disinfecting drinking water. (2) Baking Soda: NaHCO₃, used in bakery to release CO₂ and make cakes fluffy. (3) Plaster of Paris: CaSO₄·0.5H₂O, used by doctors to support fractured bones in correct position."
            ),
            ChapterPractice(
                title = "Metals and Non-metals",
                classLevel = "Class 10th",
                subject = "Chemistry",
                keyOutline = "Physical and chemical properties of metals and nonmetals, reactivity series, formation of ionic compounds, basic metallurgy extraction, corrosion and prevention.",
                textbook = "NCERT Science Class 10 - Chapter 3",
                mcqQuestion = "While extracting metals from their ores, which metal can be reduced easily by heating its sulphide ore alone in air?",
                mcqOptions = listOf("Sodium", "Mercury", "Iron", "Zinc"),
                mcqCorrect = 1,
                shortQuestion = "Explain why ionic compounds have high melting points.",
                shortAnswer = "Ionic compounds have high melting points because of the strong electrostatic force of attraction between oppositely charged ions, requiring high thermal energy to break.",
                longQuestion = "Outline the process of electrolytic refining of copper with a neat summary of reactions at cathode and anode.",
                longAnswer = "Refining is done in an electrolytic tank with acidified copper sulphate solution. Anode: Thick block of impure copper. Cathode: Thin strip of pure copper. When current passes: At Anode: Cu gets oxidised (Cu -> Cu²⁺ + 2e⁻) and dissolves. At Cathode: Cu²⁺ ions receive electrons and get reduced (Cu²⁺ + 2e⁻ -> Cu), depositing pure copper on cathode. Impurities settle down as anode mud."
            ),
            ChapterPractice(
                title = "Carbon and its Compounds",
                classLevel = "Class 10th",
                subject = "Chemistry",
                keyOutline = "Covalent bonding in carbon, versatile nature of carbon, homologous series, nomenclature, chemical properties (combustion, oxidation, addition, substitution), ethanol and ethanoic acid.",
                textbook = "NCERT Science Class 10 - Chapter 4",
                mcqQuestion = "The molecular formula of butane is C₄H₁₀. It consists of how many covalent bonds?",
                mcqOptions = listOf("10 covalent bonds", "13 covalent bonds", "14 covalent bonds", "16 covalent bonds"),
                mcqCorrect = 1,
                shortQuestion = "What is a homologous series? Show with an example.",
                shortAnswer = "A homologous series is a family of organic compounds sharing the same functional group and chemical properties, where successive members differ by a -CH₂- unit (14 mass units). Example: Alkanes (Methane CH₄, Ethane C₂H₆).",
                longQuestion = "Explain the cleansing action of soaps. Distinguish between soaps and synthetic detergents.",
                longAnswer = "Soap molecules have two parts: a hydrophilic (water-loving) ionic head and a hydrophobic (water-fearing) hydrocarbon tail. When dirty fabric is soaked: Tails attach to grease/dirt, heads stay pointing outward in water, forming spherical clusters called micelles. Rubbing/agitation pulls the dirt-trapped micelles into water, cleaning the fabric. Difference: Soaps form insoluble scum in hard water (with calcium and magnesium ions), while detergents work perfectly in both soft and hard water without scum."
            ),

            // Biology
            ChapterPractice(
                title = "Life Processes",
                classLevel = "Class 10th",
                subject = "Biology",
                keyOutline = "Autotrophic nutrition, anaerobic respiration, double circulation in humans, excretory system structures.",
                textbook = "NCERT Science Class 10 - Chapter 6",
                mcqQuestion = "The xylem in plants are responsible for:",
                mcqOptions = listOf("Transport of water", "Transport of food", "Transport of amino acids", "Transport of oxygen"),
                mcqCorrect = 0,
                shortQuestion = "What is the role of acid in our stomach?",
                shortAnswer = "Hydrochloric acid (HCl) in the stomach kills harmful bacteria entering with food and creates an acidic environment that activates pepsin enzyme to digest proteins.",
                longQuestion = "Explain the step-by-step mechanism of double circulation in human beings.",
                longAnswer = "Double circulation means blood flows through the heart twice during a full cycle: (1) Pulmonary Circulation: Deoxygenated blood from right ventricle goes to lungs for oxygenation and returns oxygenated to left atrium. (2) Systemic Circulation: Oxygenated blood from left ventricle goes to body tissues and returns deoxygenated to right atrium. This prevents oxygenated and deoxygenated blood from mixing, maximizing efficiency."
            ),
            ChapterPractice(
                title = "Control and Coordination",
                classLevel = "Class 10th",
                subject = "Biology",
                keyOutline = "Tropic movements in plants, plant hormones (auxin, gibberellin, cytokinin, abscisic acid), nervous system in animals, reflex arc, endocrine glands and animal hormones.",
                textbook = "NCERT Science Class 10 - Chapter 7",
                mcqQuestion = "Which plant hormone is primarily responsible for inhibiting growth and causing wilting of leaves?",
                mcqOptions = listOf("Auxin", "Gibberellin", "Cytokinin", "Abscisic acid"),
                mcqCorrect = 3,
                shortQuestion = "What is a reflex arc? Show its structural sequence.",
                shortAnswer = "A reflex arc is the neural pathway that controls an automatic reflex response: Receptor -> Sensory Neuron -> Spinal Cord -> Motor Neuron -> Effector Muscle.",
                longQuestion = "Explain how auxin coordinates phototropism in growing plant shoots.",
                longAnswer = "Phototropism is the growth movement of plants towards light. When light comes from one side, auxin hormone synthesised at the shoot tip diffuses towards the shaded side of the shoot. High concentration of auxin on the shaded side stimulates cells there to grow and elongate faster than on the illuminated side. This unequal cell growth causes the stem to bend towards the source of light."
            ),
            ChapterPractice(
                title = "How do Organisms Reproduce?",
                classLevel = "Class 10th",
                subject = "Biology",
                keyOutline = "Asexual reproduction modes (binary fission, budding, spore formation, regeneration), sexual reproduction in flowering plants, human male and female reproductive systems, reproductive health.",
                textbook = "NCERT Science Class 10 - Chapter 8",
                mcqQuestion = "In vegetative propagation, potato plants are propagated primarily using:",
                mcqOptions = listOf("Roots", "Stems (Tubers with eyes)", "Leaves", "Seeds"),
                mcqCorrect = 1,
                shortQuestion = "Explain the process of double fertilization in flowering plants.",
                shortAnswer = "In angiosperms, one male gamete fuses with the egg cell to form a diploid zygote (Syngamy). Another male gamete fuses with the polar nuclei to form a triploid endosperm (Triple Fusion). Since two fertilizations happen, it is called double fertilization.",
                longQuestion = "What is contraception? Detail the primary barrier, chemical, and surgical contraceptive methods.",
                longAnswer = "Contraception is the prevention of unwanted pregnancy using artificial methods. Methods: (1) Barrier: Condoms or diaphragms prevent sperm from meeting the egg. (2) Chemical: Oral pills alter hormone balance to obstruct ovulation. (3) Surgical: Vasectomy in males (carrying tubes cut) and Tubectomy in females (fallopian tubes blocked) to prevent sperm/egg transport safely. Surgical methods offer permanent contraception."
            ),
            ChapterPractice(
                title = "Heredity and Evolution",
                classLevel = "Class 10th",
                subject = "Biology",
                keyOutline = "Mendel's contribution, laws for inheritance of traits, monohybrid and dihybrid crosses, sex determination in humans.",
                textbook = "NCERT Science Class 10 - Chapter 9",
                mcqQuestion = "According to Mendel's experiments, a cross between a pure tall pea plant (TT) and a pure dwarf pea plant (tt) results in an F1 generation tall percentage of:",
                mcqOptions = listOf("25%", "50%", "75%", "100%"),
                mcqCorrect = 3,
                shortQuestion = "How is the sex of a child determined in human beings?",
                shortAnswer = "Sperm carries either an X or a Y chromosome, while the egg always carries an X chromosome. If an X-carrying sperm fertilizes the egg, the child is female (XX). If a Y-carrying sperm fertilizes, the child is male (XY). Thus, the father's gamete determines the sex.",
                longQuestion = "Perform a genetic cross diagrammatic explanation for a monohybrid cross of tall (TT) and dwarf (tt) pea plants up to F2 generation.",
                longAnswer = "P Generation: Tall (TT) x Dwarf (tt). Gametes: T and t. F1 Generation: All offspring are heterozygous tall (Tt). F1 Selfing: Tt x Tt. Gametes: T and t for both. Punnett Square matches: TT (Tall), Tt (Tall), Tt (Tall), tt (Dwarf). Phenotypic ratio: 3 Tall : 1 Dwarf. Genotypic ratio: 1 TT : 2 Tt : 1 tt."
            ),
            ChapterPractice(
                title = "Our Environment",
                classLevel = "Class 10th",
                subject = "Biology",
                keyOutline = "Eco-system components, food chains and webs, ozone layer depletion, waste management.",
                textbook = "NCERT Science Class 10 - Chapter 15",
                mcqQuestion = "In an ecosystem, what percentage of energy is transferred from one trophic level to the next higher level?",
                mcqOptions = listOf("1%", "10%", "50%", "90%"),
                mcqCorrect = 1,
                shortQuestion = "Why is ozone layer ozone critical, and what caused its depletion?",
                shortAnswer = "Ozone layer shields earth from solar Ultraviolet (UV) radiation which causes skin cancer. Depletion is caused by Chlorofluorocarbons (CFCs) used in refrigerators.",
                longQuestion = "Explain biological magnification with a clear, structured food-chain example.",
                longAnswer = "Biological magnification is the progressive increase in concentration of non-biodegradable toxic substances (like DDT or mercury) at each successive trophic level in a food chain. Example: Water weeds sprayed with pesticide -> Small Fish eats weeds -> Big Fish eats small fish -> Hawk eats big fish. Because the chemical cannot be excreted or metabolized, it accumulates at higher ratios, leaving the top predator (Hawk) with the highest toxic loads."
            ),

            // Social Science
            ChapterPractice(
                title = "The Rise of Nationalism in Europe",
                classLevel = "Class 10th",
                subject = "Social Science",
                keyOutline = "French Revolution and idea of Nation, making of nationalism, Italian and German unification, visualising the nation.",
                textbook = "NCERT History Class 10 - Chapter 1",
                mcqQuestion = "Who was proclaimed the Emperor of unified Germany in January 1871?",
                mcqOptions = listOf("Kaiser William I", "Otto von Bismarck", "Victor Emmanuel II", "Napoleon Bonaparte"),
                mcqCorrect = 0,
                shortQuestion = "What was the Civil Code of 1804 (Napoleonic Code)?",
                shortAnswer = "A unified code introduced by Napoleon which abolished all feudal privileges based on birth, established equality before law, and secured the right to property across French annexed territories.",
                longQuestion = "Describe the role of Giuseppe Mazzini and Count Camillo de Cavour in the unification of Italy.",
                longAnswer = "Italy was divided into seven states: (1) Giuseppe Mazzini was a revolutionary who formed 'Young Italy' secret society and organized insurrections for a unified republic. (2) Count Cavour, the Chief Minister of Sardinia-Piedmont, led the diplomatic alliance with France to defeat Austrian forces in 1859, tactfully uniting northern states under Victor Emmanuel II."
            ),
            ChapterPractice(
                title = "Nationalism in India",
                classLevel = "Class 10th",
                subject = "Social Science",
                keyOutline = "First World War, Non-Cooperation movement, Civil Disobedience movement, Salt Satyagraha, sense of collective belonging.",
                textbook = "NCERT History Class 10 - Chapter 2",
                mcqQuestion = "In which city did the tragic Jallianwala Bagh massacre take place on 13 April 1919?",
                mcqOptions = listOf("Amritsar", "Lahore", "Gorakhpur", "Ahmedabad"),
                mcqCorrect = 0,
                shortQuestion = "Why did Mahatma Gandhi decide to withdraw the Non-Cooperation Movement in 1922?",
                shortAnswer = "Mahatma Gandhi withdrew the movement due to the violent Chauri Chaura incident in February 1922, where a peaceful crowd set fire to a police station, killing 22 policemen.",
                longQuestion = "Why did Gandhiji launch the Salt Satyagraha and what made it an effective symbol of anti-colonial resistance?",
                longAnswer = "Salt was selected because it was consumed by both rich and poor, and tax on salt affected everyone. On 12 March 1930, Gandhiji started the Dandi March from Sabarmati Ashram to Dandi. On 6 April, he broke the salt law, launching the Civil Disobedience Movement. It united diverse groups since salt represented basic human needs, defying British monopolies."
            ),
            ChapterPractice(
                title = "Resources and Development",
                classLevel = "Class 10th",
                subject = "Social Science",
                keyOutline = "Resource classification, land degradation, soil classification types in India (Alluvial, Black, Red and Yellow, Laterite soil).",
                textbook = "NCERT Geography Class 10 - Chapter 1",
                mcqQuestion = "Black soil, ideal for growing cotton, is also known by which local Indian term?",
                mcqOptions = listOf("Bangar", "Regur soil", "Khadar", "Late"),
                mcqCorrect = 1,
                shortQuestion = "What is sustainable development and where was the first Earth Summit held?",
                shortAnswer = "Sustainable development means development which meets present needs without compromising future resources. First Earth Summit was held in Rio de Janeiro, Brazil in 1992.",
                longQuestion = "State the difference between Bangar soil and Khadar soil of alluvial plains.",
                longAnswer = "(1) Bangar represents old alluvial soil deposited far from river basins. It contains high concentration of 'kankar' nodules (calcium carbonated) and is less fertile. (2) Khadar soil represents new alluvial soil deposited frequently near floodplains. It is fine-grained, rich in minerals, highly fertile, and ideal for intensive agriculture."
            ),
            ChapterPractice(
                title = "Power Sharing",
                classLevel = "Class 10th",
                subject = "Social Science",
                keyOutline = "Belgian model of accommodation, Sri Lankan majoritarian crisis, necessity of power sharing, forms of power sharing in democracy.",
                textbook = "NCERT Civics Class 10 - Chapter 1",
                mcqQuestion = "Which language was declared as the only official language of Sri Lanka by the Act of 1956?",
                mcqOptions = listOf("Tamil", "Sinhala", "English", "Bud"),
                mcqCorrect = 1,
                shortQuestion = "What are Prudential and Moral reasons for power sharing?",
                shortAnswer = "Prudential reasons claim power sharing reduces social conflict and maintains political stability. Moral reasons claim power sharing is the very spirit of a democratic society.",
                longQuestion = "Explain the four horizontal and vertical forms of power sharing in modern democratic governments.",
                longAnswer = "Forms: (1) Horizontal distribution: Power shared among different organs of government like Legislature, Executive, and Judiciary, creating checks and balances. (2) Vertical sharing: Shared between governments at different levels like Union/Federal and State/Regional. (3) Among social groups: Reserving seats for weaker sections and linguistic minorities. (4) Among political parties: Through coalition systems, pressure groups, and movements."
            ),
            ChapterPractice(
                title = "Sectors of the Indian Economy",
                classLevel = "Class 10th",
                subject = "Social Science",
                keyOutline = "Primary, Secondary, and Tertiary sectors, historical shifts in sectors, GDP estimation, employment generation, rural employment acts.",
                textbook = "NCERT Economics Class 10 - Chapter 2",
                mcqQuestion = "The Mahatma Gandhi National Rural Employment Guarantee Act (MGNREGA) guarantees how many days of employment annually?",
                mcqOptions = listOf("50 days", "100 days", "150 days", "200 days"),
                mcqCorrect = 1,
                shortQuestion = "What is disguised unemployment? Give a brief rural example.",
                shortAnswer = "Disguised unemployment is a situation where more people are working than required, with near-zero marginal productivity. Example: An agricultural plot where 5 family members work, but 3 could easily manage, meaning 2 are disguisedly unemployed.",
                longQuestion = "Define the Tertiary Sector and explain why it is becoming highly critical for Indian economic growth.",
                longAnswer = "Tertiary sector (or service sector) encompasses activities that aid development of primary and secondary sectors like banking, transport, and IT. It has grown rapidly because of: (1) Basic services like schools, hospitals, and post offices are state-supported. (2) Primary and industrial sector growth requires corresponding transport, storage, and trade facilities, creating secondary employment demand. (3) Rise in income levels boosts demand for dining out, tourism, and private security."
            ),

            // English
            ChapterPractice(
                title = "A Letter to God & Nelson Mandela",
                classLevel = "Class 10th",
                subject = "English",
                keyOutline = "Lencho's faith, hailstorm devastation, postmaster's kindness, apartheid struggles in South Africa, inauguration of democratic republic.",
                textbook = "NCERT First Flight Class 10",
                mcqQuestion = "Why did Lencho describe the post office employees as a 'bunch of crooks'?",
                mcqOptions = listOf("They stole his crops", "He received only 70 pesos instead of 100", "They were rude to him", "They did not deliver his letter"),
                mcqCorrect = 1,
                shortQuestion = "What did freedom mean to Nelson Mandela during his childhood versus adulthood?",
                shortAnswer = "In childhood, freedom meant running in fields and swimming in streams. In adulthood, he realized it meant the fundamental right of self-determination, living with dignity, and ending apartheid.",
                longQuestion = "How does 'A Letter to God' highlight conflict between humans and nature, as well as among humans?",
                longAnswer = "(1) Conflict between humans and nature: Lencho's entire year of agricultural hard work is ruined in an hour by a massive hailstorm, illustrating human helplessness before nature's power. (2) Conflict among humans: When Lencho sees only 70 pesos, he instantly suspects the post office staff of stealing, failing to imagine that these same kind-hearted employees pool their own salaries to help him as active anonymous benefactors."
            ),
            ChapterPractice(
                title = "Dust of Snow & Fire and Ice",
                classLevel = "Class 10th",
                subject = "English",
                keyOutline = "Poems by Robert Frost, symbolic meanings of hemlock and crow, dual interpretations of fire and ice as human desire and hatred.",
                textbook = "NCERT First Flight Class 10",
                mcqQuestion = "In Robert Frost's poem 'Fire and Ice', 'Ice' stands as a metaphor for which human emotion?",
                mcqOptions = listOf("Desire and greed", "Love and affection", "Hatred and cold indifference", "Anger and fury"),
                mcqCorrect = 2,
                shortQuestion = "How did a simple crow change Robert Frost's gloomy mood in 'Dust of Snow'?",
                shortAnswer = "The crow shook down fine snow dust from a hemlock tree onto the poet, whose sudden cold touch broke his gloomy thoughts, saving the remaining part of his day from regret.",
                longQuestion = "Analyse the key theme and end predictions of Robert Frost in his classic poem 'Fire and Ice'.",
                longAnswer = "The poem presents two potential scenarios for the world's destruction: (1) Fire: Symbolising intense passions, uncontrollable desires, and greed which burns everything. (2) Ice: Representing extreme hatred, icy indifference, and lack of empathy. Frost concludes that both are highly destructive, and if the earth had to perish twice, cold hatred (Ice) is just as powerful as fire to bring total destruction."
            ),

            // Hindi Course A
            ChapterPractice(
                title = "नेताजी का चश्मा - गद्य खंड",
                classLevel = "Class 10th",
                subject = "Hindi Course A",
                keyOutline = "स्वयं प्रकाश जी की कहानी, देशप्रेम की भावना, कैप्टन चश्मेवाले का राष्ट्रप्रेम, नेताजी की संगमरमर की मूर्ति का चश्मा बदलना।",
                textbook = "NCERT क्षितिज भाग-2 - पाठ 10",
                mcqQuestion = "मूर्तिकार द्वारा नेताजी सुभाषचंद्र बोस की मूर्ति का चश्मा भूलने पर कैप्टन क्या करता था?",
                mcqOptions = listOf("वह मूर्ति हटा देता था", "वह रोज असली नया चश्मा बदल देता था", "वह मूर्ति को ढक देता था", "वह हँसता था"),
                mcqCorrect = 1,
                shortQuestion = "हलदार साहब कैप्टन की मृत्यु की बात सुनकर दुखी और निराश क्यों हो गए थे?",
                shortAnswer = "हलदार साहब चिंतित थे कि कैप्टन देशप्रेम का सच्चा प्रतीक था। उसकी मृत्यु के बाद अब कस्बे के लोगों और आने वाली पीढ़ी में देशभक्तों व देश के शहीदों के प्रति सम्मान की भावना समाप्त होने का उन्हें डर था।",
                longQuestion = "‘नेताजी का चश्मा’ कहानी के माध्यम से लेखक स्वयं प्रकाश क्या संदेश देना चाहते हैं?",
                longAnswer = "लेखक संदेश देना चाहते हैं कि देश का निर्माण केवल भूभाग, नदियों और पहाड़ों से नहीं, बल्कि वहाँ रहने वाले नागरिकों, देशभक्तों और जीव-जंतुओं से होता है। कैप्टन जैसे साधारण, शारीरिक रूप से निर्बल व्यक्ति में भी राष्ट्रभक्ति की अटूट भावना थी। देशभक्ति बड़े या अमीर होने की मोहताज नहीं है; छोटे-छोटे बच्चे भी सरकंडे का चश्मा पहनाकर अपनी भावना व्यक्त कर सकते हैं। हमें देश के शहीदों व सच्चे सेवकों का अनादर करने के बजाय सम्मान करना चाहिए।"
            ),
            ChapterPractice(
                title = "बालगोबिन भगत - गद्य खंड",
                classLevel = "Class 10th",
                subject = "Hindi Course A",
                keyOutline = "रामवृक्ष बेनीपुरी का रेखाचित्र, कबीरपंथी गृहस्थ साधु बालगोबिन भगत, रुढ़ियों का विरोध, आषाढ़ की रिमझिम में संगीत।",
                textbook = "NCERT क्षितिज भाग-2 - पाठ 11",
                mcqQuestion = "बालगोबिन भगत के संगीत को लेखक ने किसकी संज्ञा दी है?",
                mcqOptions = listOf("जादू की", "शोर की", "गीत की", "कविता की"),
                mcqCorrect = 0,
                shortQuestion = "भगत जी ने अपने पुत्र की मृत्यु पर अपनी पुत्रवधू से क्या करने को कहा?",
                shortAnswer = "भगत ने पुत्र की मृत्यु पर विलाप करने वाली पतोहू से कहा कि यह समय रोने का नहीं, बल्कि उत्सव मनाने का है, क्योंकि आत्मा परमात्मा से मिल गई है। उन्होंने उसका पुनर्विवाह कराने का भी दृढ़ निश्चय किया।",
                longQuestion = "साधु की पहचान बाह्य वेशभूषा से नहीं बल्कि आंतरिक आचरण से होती है। बालगोबिन भगत के आधार पर स्पष्ट कीजिए।",
                longAnswer = "बालगोबिन भगत सिर पर कबीरपंथी टोपी पहनते थे, कमर में लंगोटी और माथे पर चंदन लगाते थे, पर वे कोई संन्यासी नहीं बल्कि एक गृहस्थ थे। उनका एक बेटा और सुंदर पतोहू थी। वे कबीर के आदर्शों पर चलते हुए कभी झूठ नहीं बोलते थे, किसी की चीज बिना पूछे नहीं छूते थे और खेतों की सारी पैदावार कबीरमठ में दान कर देते थे। उन्होंने पुत्र की मृत्यु पर पतोहू से ही मुखाग्नि दिलवाकर और विधवा विवाह के आदेश देकर सामाजिक रुढ़ियों को तोड़ा। इस प्रकार उनका आचरण पूरी तरह सात्विक और साधु समान था।"
            ),
            ChapterPractice(
                title = "सूरदास के पद - काव्य खंड",
                classLevel = "Class 10th",
                subject = "Hindi Course A",
                keyOutline = "क्रोधित गोपियों का उलाहना, उधव के योग संदेश का विरोध, कृष्ण के प्रति अनन्य प्रेम का प्रकटीकरण।",
                textbook = "NCERT क्षितिज भाग-2 - पाठ 1",
                mcqQuestion = "गोपियों ने उद्धव के योग संदेश की तुलना किससे की है?",
                mcqOptions = listOf("गुड़ से", "कड़वी ककड़ी से", "मीठे फल से", "फूल से"),
                mcqCorrect = 1,
                shortQuestion = "गोपियों द्वारा उद्धव को 'बड़भागी' (भाग्यशाली) कहने में क्या व्यंग्य निहित है?",
                shortAnswer = "गोपियों द्वारा उद्धव को बड़भागी कहना अत्यंत व्यंग्यात्मक है। वास्तव में वे उन्हें अभागा कह रही हैं क्योंकि वे प्रेम के सागर श्रीकृष्ण के अत्यंत निकट रहकर भी प्रेम की अनुभूति और विरह की वेदना से पूरी तरह अछूते हैं।",
                longQuestion = "गोपियों ने अपने प्रेम को 'हारिल की लकड़ी' के समान क्यों बताया है? स्पष्ट कीजिए।",
                longAnswer = "हारिल एक ऐसा पक्षी है जो उड़ते समय अपने पंजों में सदैव एक सूखी लकड़ी को कसकर पकड़े रहता है और उसे किसी भी परिस्थिति में नहीं छोड़ता। गोपियों का मानना है कि उन्होंने भी अपने मन, वचन और कर्म से नंद के नंदन श्रीकृष्ण को अपने हृदय में कसकर स्थापित कर लिया है। वे सोते, जागते, सपने में भी केवल 'कान्ह-कान्ह' रटती रहती हैं। इसलिए उद्धव का ज्ञानमार्ग या योग साधना उन्हें कड़वी ककड़ी के समान लगती है। वे कृष्ण के अनन्य प्रेम के समक्ष योग को ग्रहण नहीं कर सकतीं।"
            ),

            // Computer Applications
            ChapterPractice(
                title = "Networking & Cyber Ethics",
                classLevel = "Class 10th",
                subject = "Computer Applications",
                keyOutline = "Web services, HTTP, FTP, secure protocols (HTTPS), Cyber ethics, intellectual property rights, open source software concepts.",
                textbook = "NCERT Computer Applications Class 10",
                mcqQuestion = "Which protocol is used for secure transmission of private data over the World Wide Web using cryptographic encryption?",
                mcqOptions = listOf("HTTP", "FTP", "HTTPS", "SMTP"),
                mcqCorrect = 2,
                shortQuestion = "State the difference between open source software and proprietary software.",
                shortAnswer = "Open-source software provides public access to its source code, allowing anyone to modify and distribute it (e.g. Linux). Proprietary software source code is kept secret and copyrighted by the owner (e.g. MS Windows).",
                longQuestion = "What is Plagiarism? Suggest three primary mechanisms or online practices to avoid plagiarism while submitting school resources and projects.",
                longAnswer = "Plagiarism is the act of copying another person's literary work, ideas, or coding blocks and presenting them as one's own without giving proper original credit. Mechanisms to avoid: (1) Always quote the original source of info clearly. (2) Rephrase and summarize the concepts in your own unique words instead of straight copying. (3) Provide a bibliography/credits section acknowledging original authors, books, or publishers."
            ),

            // Information Technology
            ChapterPractice(
                title = "Digital Documentation & Spreadsheet",
                classLevel = "Class 10th",
                subject = "Information Technology",
                keyOutline = "Advanced word processing styles, mail merge, electronic spreadsheets, using scenarios and goal seek, macro operations.",
                textbook = "NCERT Information Technology Class 10 - Unit 1 & 2",
                mcqQuestion = "Which feature in electronic spreadsheets is used to solve for an input value that yields a specific targeted calculation outcome?",
                mcqOptions = listOf("Scenario manager", "Goal Seek", "Macro recorder", "Consolidation"),
                mcqCorrect = 1,
                shortQuestion = "What is Mail Merge in digital word processors?",
                shortAnswer = "Mail Merge is a tool used to combine a main document (like a letter) with a database data source (like names and addresses of candidates) to automatically generate personalized letters in bulk.",
                longQuestion = "Explain the concept, benefits, and steps to write or record a Macro in modern spreadsheet applications.",
                longAnswer = "A Macro is a saved sequence of keystrokes, selections, or commands recorded so that they can be played back instantly to automate repetitive tasks. Benefits: Saves time, eliminates human speed errors, simplifies complex formatting tasks. Steps to record: (1) Navigate to Tools -> Macros -> Record Macro. (2) Perform the layout formatting or calculations on the sheet. (3) Click Stop Recording, name the macro, and assign a shortcut key."
            ),

            // === Class 11th ===
            ChapterPractice(
                title = "Sets and Relations",
                classLevel = "Class 11th",
                subject = "Mathematics",
                keyOutline = "Empty set, subset relationships, power sets, Venn Diagrams, union and intersection of sets.",
                textbook = "NCERT Math Class 11 - Unit 1",
                mcqQuestion = "If set A has n elements, the power set P(A) contains how many elements?",
                mcqOptions = listOf("n", "2n", "n^2", "2^n"),
                mcqCorrect = 3,
                shortQuestion = "Define equal sets.",
                shortAnswer = "Two sets A and B are equal if they have exactly the same elements: every element of A is also in B, and every element of B is also in A.",
                longQuestion = "In a survey of 60 people, 25 read Newspaper H, 26 read Newspaper T, 26 read Newspaper I, 9 read H and I, 11 read H and T, 8 read T and I, and 3 read all. Find how many read at least one.",
                longAnswer = "Using formula: n(H U T U I) = n(H) + n(T) + n(I) - n(H ∩ T) - n(H ∩ I) - n(T ∩ I) + n(H ∩ T ∩ I) = 25 + 26 + 26 - 11 - 9 - 8 + 3 = 52. So 52 people read at least one newspaper."
            ),
            ChapterPractice(
                title = "Introduction to Microeconomics",
                classLevel = "Class 11th",
                subject = "Economics",
                keyOutline = "Scarcity, central problems of an economy, production possibility frontier (PPF), microeconomics vs macroeconomics.",
                textbook = "NCERT Economics Class 11 - Chapter 1",
                mcqQuestion = "The fundamental economic problem faced by all societies is:",
                mcqOptions = listOf("Unemployment", "Inflation", "Scarcity of resources", "Overproduction"),
                mcqCorrect = 2,
                shortQuestion = "Why does a Production Possibility Curve slope downwards?",
                shortAnswer = "A PPC slopes downwards because in a fully employed economy, producing more of one good requires sacrificing some units of another good due to scarce resources.",
                longQuestion = "Explain the three central problems of an economy: What, How, and For Whom to produce.",
                longAnswer = "(1) What to produce: Deciding which goods and services to produce and in what quantities. (2) How to produce: Selecting the technique of production—Labor Intensive vs Capital Intensive. (3) For whom to produce: Determining the distribution of the final output among different segments of society."
            ),
            ChapterPractice(
                title = "Theory of Consumer Behaviour",
                classLevel = "Class 11th",
                subject = "Economics",
                keyOutline = "Utility concepts, law of diminishing marginal utility, budget sets and constraints, indifference curves equilibrium.",
                textbook = "NCERT Economics Class 11 - Microeconomics Chapter 2",
                mcqQuestion = "At the point of consumer equilibrium, the marginal rate of substitution (MRS_xy) equals:",
                mcqOptions = listOf("P_x / P_y", "P_y / P_x", "Total Utility maximum", "Budget line slope squared"),
                mcqCorrect = 0,
                shortQuestion = "State the Law of Diminishing Marginal Utility.",
                shortAnswer = "The law states that as a consumer consumes more units of a continuous commodity, the marginal utility derived from each successive unit decreases.",
                longQuestion = "Explain the properties of an Indifference Curve (IC) with economic rationales.",
                longAnswer = "(1) Slopes downward from left to right: To remain on the same utility level, consuming more of one good requires reducing consumption of the other. (2) Convex to the origin: Due to the diminishing marginal rate of substitution, as a consumer gets more of good X, they are willing to give up less of good Y. (3) Higher IC represents higher utility: Higher curves contain larger bundles of goods, which are preferred under monotonic preferences."
            ),
            ChapterPractice(
                title = "Relations and Functions",
                classLevel = "Class 12th",
                subject = "Mathematics",
                keyOutline = "Types of relations reflexive symmetric transitive, equivalence relations, one-one and onto bijective mappings.",
                textbook = "NCERT Math Class 12 - Chapter 1",
                mcqQuestion = "A function f: R -> R defined by f(x) = 2x is which of the following?",
                mcqOptions = listOf("One-one but not onto", "Onto but not one-one", "Both one-one and onto (Bijective)", "Neither one-one nor onto"),
                mcqCorrect = 2,
                shortQuestion = "Define an equivalence relation.",
                shortAnswer = "A relation R on set A is an equivalence relation if and only if it is reflexive (aRa), symmetric (aRb implies bRa), and transitive (aRb and bRc implies aRc).",
                longQuestion = "Let T be the set of all triangles in a Euclidean plane with R a relation in T given by R = {(T1, T2) : T1 is congruent to T2}. Prove that R is an equivalence relation.",
                longAnswer = "(1) Reflexive: Every triangle T1 is congruent to itself, hence (T1, T1) ∈ R. (2) Symmetric: If (T1, T2) ∈ R, then T1 is congruent to T2, meaning T2 is congruent to T1, so (T2, T1) ∈ R. (3) Transitive: If (T1, T2) ∈ R and (T2, T3) ∈ R, then T1 is congruent to T2 and T2 is congruent to T3. Consequently, T1 is congruent to T3, so (T1, T3) ∈ R. Thus R is reflex, sym, and trans, making it an equivalence relation."
            ),
            ChapterPractice(
                title = "Laws of Motion",
                classLevel = "Class 11th",
                subject = "Science / Physics",
                keyOutline = "Concept of force, inertia, Newton's first, second and third laws, friction coefficients, circular motion banking.",
                textbook = "NCERT Physics Class 11 - Chapter 5",
                mcqQuestion = "A vehicle travels on a curved flat road of radius r with coefficient µ. The maximum safe speed is:",
                mcqOptions = listOf("√(µrg)", "µrg", "√(rg/µ)", "rg"),
                mcqCorrect = 0,
                shortQuestion = "State the law of conservation of linear momentum.",
                shortAnswer = "Law of Conservation of Linear Momentum: In the absence of an external force, the total linear momentum of an isolated system remains constant in magnitude and direction.",
                longQuestion = "What is safe banking velocity? Derive expression for optimum safe speed on a banked road of angle θ.",
                longAnswer = "Banking refers to raising the outer edge of a road above the inner edge. Resolving normal reaction N and friction force f horizontally and vertically: N cosθ - f sinθ = mg, and N sinθ + f cosθ = mv²/r. optimum speed occurs when friction f = 0: v = √(rg tanθ)."
            ),
            ChapterPractice(
                title = "Chemical Bonding & Shapes",
                classLevel = "Class 11th",
                subject = "Chemistry",
                keyOutline = "Kossel-Lewis approach, ionic and covalent bonds, VSEPR theory rules, hybridization types (sp, sp2, sp3).",
                textbook = "NCERT Chemistry Class 11 - Chapter 4",
                mcqQuestion = "What is the hybridization state of Carbon in carbonate ion (CO₃²⁻)?",
                mcqOptions = listOf("sp", "sp²", "sp³", "dsp²"),
                mcqCorrect = 1,
                shortQuestion = "Why is water molecule bent/V-shaped eventhough oxygen is sp3 hybridized?",
                shortAnswer = "In water, oxygen has 2 bond pairs and 2 lone pairs. According to VSEPR theory, lone pair-lone pair repulsions exceed bond pair-bond pair repulsions, squeezing the bond angle down from 109.5° to 104.5°.",
                longQuestion = "Explain the postulates of VSEPR theory and predict the geometry of SF₄ and PCl₅.",
                longAnswer = "Postulates: Electron pairs around a central atom repel and coordinate themselves to minimize repulsion. Order of repulsion: lp-lp > lp-bp > bp-bp. (1) PCl₅ has 5 bond pairs, hence trigonal bipyramidal. (2) SF₄ has 4 bond pairs and 1 lone pair, adopting a distorted tetrahedral (seesaw) shape."
            ),
            ChapterPractice(
                title = "Cell: The Unit of Life",
                classLevel = "Class 11th",
                subject = "Biology",
                keyOutline = "Prokaryotic vs Eukaryotic cells, Fluid Mosaic Model of cell membrane, endomembrane architecture.",
                textbook = "NCERT Biology Class 11 - Chapter 8",
                mcqQuestion = "Which scientist proposed the cell theory stating 'Omnis cellula-e cellula'?",
                mcqOptions = listOf("Robert Hooke", "Theodor Schwann", "Rudolf Virchow", "Anton van Leeuwenhoek"),
                mcqCorrect = 2,
                shortQuestion = "Describe the function of ribosomes.",
                shortAnswer = "Ribosomes are granular structures composed of RNA and proteins. They serve as the workbench site for cellular protein synthesis (translation).",
                longQuestion = "Explain the Fluid Mosaic Model of cell membrane with a labeled description.",
                longAnswer = "Proposed by Singer and Nicolson in 1972: The membrane is a quasi-fluid lipid bilayer (primarily phospholipids) with intrinsic and extrinsic proteins scattered like a mosaic. Head groups are polar (hydrophilic) and face outward; tails are non-polar (hydrophobic) and face inward. This fluid property is vital for cell growth, active transport, and cell division."
            ),

            // === Class 12th ===
            ChapterPractice(
                title = "Integrals",
                classLevel = "Class 12th",
                subject = "Mathematics",
                keyOutline = "Integration as inverse of differentiation, substitution methods, integration by parts, definite integral properties.",
                textbook = "NCERT Math Class 12 - Unit 7",
                mcqQuestion = "Evaluate substitution integral ∫ x * sin(x²) dx:",
                mcqOptions = listOf("-cos(x²) + C", "-0.5 cos(x²) + C", "x cos(x) + C", "cos(x²) + C"),
                mcqCorrect = 1,
                shortQuestion = "Evaluate ∫ ln(x) dx using integration by parts.",
                shortAnswer = "Using integration by parts (∫ u dv = uv - ∫ v du), let u = ln(x), dv = 1 dx. Then du = (1/x) dx, v = x. Hence: x * ln(x) - ∫ x * (1/x) dx = x * ln(x) - x + C.",
                longQuestion = "State and prove the fundamental property: ∫[a to b] f(x) dx = ∫[a to b] f(a+b-x) dx.",
                longAnswer = "Let t = a + b - x. Then dt = -dx. When x = a, t = b; when x = b, t = a. Substituting into the left side: ∫[a to b] f(x) dx = ∫[b to a] f(a+b-t) * (-dt). Reversing limits absorbs the negative sign: ∫[a to b] f(a+b-t) dt = ∫[a to b] f(a+b-x) dx."
            ),
            ChapterPractice(
                title = "Electrostatics & Fields",
                classLevel = "Class 12th",
                subject = "Science / Physics",
                keyOutline = "Electric charge, Coulomb's Law, electric field lines, electric dipole properties, Gauss's Theorem applications.",
                textbook = "NCERT Physics Class 12 - Chapter 1",
                mcqQuestion = "The electric field inside a perfectly conducting hollow spherical shell is:",
                mcqOptions = listOf("Zero", "Variable", "Maximum", "Infinite"),
                mcqCorrect = 0,
                shortQuestion = "State Gauss's Law in electrostatics.",
                shortAnswer = "Gauss's Law: The net electric flux through any closed surface is equal to 1/ε₀ times the net charge enclosed by that surface: Φ = ∮ E · dA = q_enclosed / ε₀.",
                longQuestion = "Using Gauss's Law, derive the electric field due to an infinitely long straight charged wire.",
                longAnswer = "Consider an infinitely long wire of linear charge density λ. Use a cylindrical Gaussian surface of radius r and length L. Inside charge q = λL. flux runs only through the curved area: Φ = E * (2πrL). Applying Gauss's Law: E * 2πrL = λL / ε₀ => E = λ / (2πε₀r)."
            ),
            ChapterPractice(
                title = "Electrochemistry",
                classLevel = "Class 12th",
                subject = "Chemistry",
                keyOutline = "Galvanic cells, Nernst equation, electrolytic conductivity, Kohlrausch's law, fuel cells details.",
                textbook = "NCERT Chemistry Class 12 - Chapter 3",
                mcqQuestion = "The unit of equivalent molar conductivity is:",
                mcqOptions = listOf("S cm² mol⁻¹", "S m⁻¹", "ohm cm", "S cm mol"),
                mcqCorrect = 0,
                shortQuestion = "State Faraday's First Law of Electrolysis.",
                shortAnswer = "Faraday's First Law: The mass (m) of a substance deposited at any electrode during electrolysis is directly proportional to the quantity of electricity (Q) passed: m = zQ = zIt.",
                longQuestion = "Derive the Nernst Equation for a general cell reaction: aA + bB -> cC + dD.",
                longAnswer = "From thermodynamics, free energy change is ΔG = ΔG° + RT ln(Q). Since ΔG = -nFE and ΔG° = -nFE°, dividing by -nF yields: E = E° - (RT/nF) ln([C]^c [D]^d / [A]^a [B]^b). At 298K, E = E° - (0.0591/n) log(Q)."
            ),
            ChapterPractice(
                title = "Principles of Inheritance",
                classLevel = "Class 12th",
                subject = "Biology",
                keyOutline = "Mendelian inheritance laws, monohybrid & dihybrid cross, incomplete dominance, chromosomal disorders.",
                textbook = "NCERT Biology Class 12 - Chapter 5",
                mcqQuestion = "What is the phenotypic dihybrid cross ratio under Mendel's Law of Independent Assortment?",
                mcqOptions = listOf("3:1", "1:2:1", "9:3:3:1", "9:7"),
                mcqCorrect = 2,
                shortQuestion = "What is test cross? Why is it conducted?",
                shortAnswer = "A test cross is a cross of an individual with an unknown dominant phenotype with a homozygous recessive individual. It is conducted to determine the genotype (homozygous vs heterozygous) of the dominant parent.",
                longQuestion = "Explain Mendel's three laws of inheritance with suitable cross descriptions.",
                longAnswer = "(1) Law of Dominance: In a heterozygous pair of alleles, one dominates and masks another. (2) Law of Segregation: Alleles separate during gamete formation so each gamete has one allele. (3) Law of Independent Assortment: Separation of alleles of one gene is independent of other genes (illustrated by dihybrid cross yielding 9:3:3:1 ratio)."
            ),
            ChapterPractice(
                title = "Introduction to Microeconomics",
                classLevel = "Class 11th",
                subject = "Economics",
                keyOutline = "Scarcity, central problems of an economy, production possibility frontier (PPF), microeconomics vs macroeconomics.",
                textbook = "NCERT Economics Class 11 - Chapter 1",
                mcqQuestion = "The fundamental economic problem faced by all societies is:",
                mcqOptions = listOf("Unemployment", "Inflation", "Scarcity of resources", "Overproduction"),
                mcqCorrect = 2,
                shortQuestion = "Why does a Production Possibility Curve slope downwards?",
                shortAnswer = "A PPC slopes downwards because in a fully employed economy, producing more of one good requires sacrificing some units of another good due to scarce resources.",
                longQuestion = "Explain the three central problems of an economy: What, How, and For Whom to produce.",
                longAnswer = "(1) What to produce: Deciding which goods and services to produce and in what quantities. (2) How to produce: Selecting the technique of production—Labor Intensive vs Capital Intensive. (3) For whom to produce: Determining the distribution of the final output among different segments of society."
            ),
            ChapterPractice(
                title = "Partnership Accounts",
                classLevel = "Class 12th",
                subject = "Accountancy",
                keyOutline = "Partnership deed, profit & loss appropriation account, capital accounts, calculation of sacrificing ratio and gaining ratio.",
                textbook = "NCERT Accountancy Class 12 - Unit 1",
                mcqQuestion = "In the absence of a Partnership Deed, the rate of interest allowed on partner's loan is:",
                mcqOptions = listOf("5% per annum", "6% per annum", "12% per annum", "No interest is allowed"),
                mcqCorrect = 1,
                shortQuestion = "What is a Profit and Loss Appropriation Account?",
                shortAnswer = "P&L Appropriation Account is an extension of the P&L Account prepared to show how net profits are distributed among partners as salary, commission, interest on capital, and shares of profit.",
                longQuestion = "What is a Partnership Deed? List four crucial provisions contained in it.",
                longAnswer = "A Partnership Deed is a written agreement among partners detailing rules, rights, duties, and terms of partnership. Four crucial provisions are: (1) Profit-sharing ratio, (2) Interest rate on partners' capital and drawings, (3) Salaries or commissions payable to partners, (4) Treatment of goodwill and asset revaluation during admission or retirement."
            ),
            ChapterPractice(
                title = "The Cold War Era",
                classLevel = "Class 12th",
                subject = "Political Science",
                keyOutline = "Emergence of two power blocs, Cuban Missile Crisis, arenas of Cold War, Non-Aligned Movement (NAM) role.",
                textbook = "NCERT Political Science Class 12 - Chapter 1",
                mcqQuestion = "The Cuban Missile Crisis occurred in which year?",
                mcqOptions = listOf("1952", "1960", "1962", "1968"),
                mcqCorrect = 2,
                shortQuestion = "What was the Non-Aligned Movement (NAM)?",
                shortAnswer = "NAM was a forum of 120 developing countries that chose not to align with either of the major power blocs (USA or Soviet Union) during the Cold War, promoting peace and self-determination.",
                longQuestion = "Describe the significance and key events of the Cuban Missile Crisis.",
                longAnswer = "In October 1962, the Soviet Union secretively installed nuclear missiles in Cuba, directly threatening the US mainland. President Kennedy ordered a naval blockade around Cuba. After intense negotiations, Soviet Premier Khrushchev agreed to withdraw missiles in exchange for US pledges not to invade Cuba. This was the peak climax of the Cold War and came closest to initiating a global nuclear war."
            )
        )
    }

    val simulatedYearEvents = remember {
        listOf(
            BoardEvent(
                id = 1,
                month = "June 2026",
                title = "Class 10th Algebra Grand Challenge",
                details = "Tests your command over Real Numbers, Polynomials & Pair of Linear Equations (NCERT Ch 1-3). Entry free.",
                classTarget = "Class 10th",
                questions = listOf(
                    QuizQuestion("For what value of k do the equations 3x - y + 8 = 0 and 6x - ky = -16 represent coincident lines?", listOf("1/2", "-1/2", "3", "2"), 3),
                    QuizQuestion("If HCF(306, 657) is 9, what is their LCM?", listOf("22338", "12338", "33228", "22558"), 0)
                )
            ),
            BoardEvent(
                id = 2,
                month = "July 2026",
                title = "Class 11th Mechanics Derby",
                details = "Live challenge testing Units, Measurements, Laws of Motion & Friction. Required for Physics Wallah rankings.",
                classTarget = "Class 11th",
                questions = listOf(
                    QuizQuestion("A body is projected vertically upwards. At maximum height, what is its acceleration?", listOf("9.8 m/s² down", "0", "9.8 m/s² up", "Depends on height"), 0),
                    QuizQuestion("What is the dimension of Coefficient of Viscosity?", listOf("[ML⁻¹T⁻¹]", "[MLT⁻¹]", "[ML⁻²T⁻²]", "[M⁰L⁰T⁰]"), 0)
                )
            ),
            BoardEvent(
                id = 3,
                month = "August 2026",
                title = "Class 12th Optics & Charges Derby",
                details = "Topics: Electrostatics, Capacitance & Gauss Law applications. Perfect for BYJUS board mock rankings.",
                classTarget = "Class 12th",
                questions = listOf(
                    QuizQuestion("The capacitance is quadrupled when dielectric constant k replaces air. What is k?", listOf("2", "4", "8", "16"), 1),
                    QuizQuestion("Two charges +1μC and +5μC are spaced. What is the ratio of force acting from each on the other?", listOf("1:5", "5:1", "1:1", "1:25"), 2)
                )
            ),
            BoardEvent(
                id = 4,
                month = "September 2026",
                title = "Class 10th Life Processes Bowl",
                details = "Biological systems, autotrophic systems, respiration, double blood flow circuits and lymph fluids.",
                classTarget = "Class 10th",
                questions = listOf(
                    QuizQuestion("Which element is essential for synthesis of thyroid hormones?", listOf("Iron", "Iodine", "Sodium", "Calcium"), 1),
                    QuizQuestion("The mode of nutrition in amoeba is:", listOf("Saprophytic", "Holozoic", "Parasitic", "Autotrophic"), 1)
                )
            ),
            BoardEvent(
                id = 5,
                month = "October 2026",
                title = "Class 11th Chemical Bonding Cup",
                details = "CBSE board-aligned live mock containing chemical bonding orbitals, Hybridization, and VSEPR shapes.",
                classTarget = "Class 11th",
                questions = listOf(
                    QuizQuestion("Which molecule has zero dipole moment despite polar bonds?", listOf("H₂O", "NH₃", "CO₂", "HCl"), 2),
                    QuizQuestion("Total number of sigma and pi bonds in Ethene (C₂H₄) is:", listOf("5 σ and 1 π", "4 σ and 2 π", "3 σ and 1 π", "6 σ and 0 π"), 0)
                )
            ),
            BoardEvent(
                id = 6,
                month = "November 2026",
                title = "Class 12th Integrals & Calculus Cup",
                details = "Differentiability, limits & Definite Integrals board-level test containing extreme derivations.",
                classTarget = "Class 12th",
                questions = listOf(
                    QuizQuestion("What is the degree of differential equation (dy/dx)² + 3y = 0?", listOf("1", "2", "3", "Not defined"), 1),
                    QuizQuestion("Evaluate ∫[0 to π/2] cos²(x) dx:", listOf("π/2", "π/4", "π", "0"), 1)
                )
            )
        )
    }

    // --- QUIZ DIALOG STATE ENGINE ---
    var showQuizDialog by remember { mutableStateOf(false) }
    var activeQuizTopic by remember { mutableStateOf("") }
    var activeQuestionsList by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var isAnswerChecked by remember { mutableStateOf(false) }
    var quizPointsAccumulated by remember { mutableStateOf(0) }
    var quizCorrectCount by remember { mutableStateOf(0) }
    var isQuizCompletedResultScreen by remember { mutableStateOf(false) }

    // --- GAME 1: FORMULA MATCH BLITZ STATE ENGINE ---
    var isMatchBlitzActive by remember { mutableStateOf(false) }
    var blitzTerms by remember { mutableStateOf<List<MatchItem>>(emptyList()) }
    var blitzEquations by remember { mutableStateOf<List<MatchItem>>(emptyList()) }
    var selectedTerm by remember { mutableStateOf<MatchItem?>(null) }
    var selectedEquation by remember { mutableStateOf<MatchItem?>(null) }
    var matchedPairIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var blitzRemainingSeconds by remember { mutableStateOf(45) }
    var showBlitzFinishResult by remember { mutableStateOf(false) }
    var blitzFinalPointsAwarded by remember { mutableStateOf(0) }

    // --- GAME 2: CONCEPT WORD UNSCRAMBLE STATE ENGINE ---
    var isUnscrambleActive by remember { mutableStateOf(false) }
    var unscrambleList by remember { mutableStateOf<List<UnscrambleWord>>(emptyList()) }
    var currentUnscrambleIndex by remember { mutableStateOf(0) }
    var unscrambleInputGuess by remember { mutableStateOf("") }
    var unscrambleHasSubmitted by remember { mutableStateOf(false) }
    var unscrambleIsCorrectGlow by remember { mutableStateOf(false) }
    var unscramblePointsAccumulated by remember { mutableStateOf(0) }
    var showUnscrambleFinishResult by remember { mutableStateOf(false) }
    var showInsufficientCoinsDialog by remember { mutableStateOf(false) }

    val staticTopicQuizzes = remember {
        mapOf(
            "Mathematics - Calculus Limits" to listOf(
                QuizQuestion("What is the limit of sin(x)/x as x approaches 0?", listOf("0", "1", "Infinity", "Undefined"), 1),
                QuizQuestion("What does the derivative of a function represent?", listOf("Area under curve", "Instantaneous rate of change", "Y-intercept", "Average value"), 1),
                QuizQuestion("Evaluate the limit as x approaches infinity of (3x^2 + 2) / (x^2 - 5):", listOf("3", "2", "0", "Infinity"), 0)
            ),
            "Physics - Optics & Light Reflection" to listOf(
                QuizQuestion("Which law states that angle of incidence equals angle of reflection?", listOf("Snell's Law", "Law of Reflection", "Fermat's Principle", "Brewster's Law"), 1),
                QuizQuestion("What type of lens is utilized to correct hyperopia (farsightedness)?", listOf("Concave", "Convex", "Plano-concave", "Adjuvant"), 1),
                QuizQuestion("What is the speed of light in a vacuum?", listOf("1.5 x 10^8 m/s", "3.0 x 10^8 m/s", "4.5 x 10^8 m/s", "2.9 x 10^6 m/s"), 1)
            ),
            "Biology - Cellular Architecture" to listOf(
                QuizQuestion("Which organelle is renowned as the powerhouse of the cell?", listOf("Nucleus", "Ribosome", "Mitochondrion", "Lysosome"), 2),
                QuizQuestion("What is the primary site of photosynthesis in plant cells?", listOf("Mitochondria", "Chloroplast", "Golgi Body", "Central Vacuole"), 1),
                QuizQuestion("Which structure regulates passage of substances in/out of the cell?", listOf("Cell Wall", "Plasma Membrane", "Nuclear Envelope", "Ribosomal Matrix"), 1)
            ),
            "Chemistry - Organic Molecular Bonding" to listOf(
                QuizQuestion("How many valence electrons does a carbon atom possess in ground state?", listOf("2", "4", "6", "8"), 1),
                QuizQuestion("What type of chemical bond is formed by mutual sharing of electron pairs?", listOf("Ionic", "Covalent", "Hydrogen", "Metallic"), 1),
                QuizQuestion("What is the simplest alkane compound, forming the bulk of natural gas?", listOf("Methane", "Ethane", "Propane", "Butane"), 0)
            )
        )
    }

    val staticUnscramblePool = remember {
        listOf(
            UnscrambleWord("MTOIOCHNIDRA", "MITOCHONDRIA", "Vital eukaryotic double-layered organelle responsible for ATP synthesis cycle.", "Biology"),
            UnscrambleWord("PEHOOSTYSNIHTS", "PHOTOSYNTHESIS", "Biochemical system plants use to capture sunlight and synthesise carbohydrate molecular food.", "Biology"),
            UnscrambleWord("TRHEOMDNACMYS", "THERMODYNAMICS", "Physics division discussing relations of thermal heat energy transfer and work.", "Physics"),
            UnscrambleWord("GIARVTTINOA", "GRAVITATION", "Universal fundamental force drawing masses of physical matter toward one another.", "Physics"),
            UnscrambleWord("CVOLNTAE", "COVALENT", "Strong interatomic chemical bond established through sharing of outer shell electrons.", "Chemistry")
        )
    }

    // --- GAME 1 TIMER LOOP ---
    LaunchedEffect(isMatchBlitzActive, blitzRemainingSeconds) {
        if (isMatchBlitzActive && blitzRemainingSeconds > 0 && !showBlitzFinishResult) {
            kotlinx.coroutines.delay(1000)
            blitzRemainingSeconds -= 1
            if (blitzRemainingSeconds == 0) {
                showBlitzFinishResult = true
                blitzFinalPointsAwarded = matchedPairIds.size * 10
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Header Academy Banner Card ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "INPREP ACADEMY HUB",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 2.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Master Your Syllabus",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Solve curated syllabus challenge quizzes & play fast game modules to gather XP, boost levels, and build momentum!",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateGray,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = "",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Lvl ${progress?.level ?: 14}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // --- Custom Sub Tab switcher row styled for High-Density ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tabs = listOf(
                        "syllabus" to "📖 Board Syllabus",
                        "games" to "🎮 Study Games",
                        "events" to "📅 1-Year Tests",
                        "doubt" to "🤖 AI Doubt Solver",
                        "skills" to "🎓 Skills Courses"
                    )
                    tabs.forEach { (tabId, label) ->
                        val isSelected = activePlayTab == tabId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { activePlayTab = tabId }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("tab_sub_$tabId")
                        ) {
                            Text(
                                text = label,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // --- SUB CONTENT: INTERACTIVE SYLLABUS LIST & QUIZZES ---
        if (activePlayTab == "syllabus") {
            // Class Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Select Class Level", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val classes = listOf("Class 9th", "Class 10th", "Class 11th", "Class 12th")
                        classes.forEach { cls ->
                            val isSelected = selectedClassByStudent == cls
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { 
                                        selectedClassByStudent = cls
                                        expandedChapterIndex = null
                                        userMcqSelection = null
                                        isMcqChecked = false
                                        mcqScoreText = ""
                                        userShortAnswerInput = ""
                                        showShortAnswerFeedbackState = false
                                        if (cls == "Class 9th" || cls == "Class 10th") {
                                            selectedSubjectByStudent = "Mathematics"
                                        } else {
                                            selectedSubjectByStudent = if (selectedStreamByStudent == "Science Stream") "Mathematics" else if (selectedStreamByStudent == "Commerce Stream") "Economics" else "History"
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                                    .testTag("btn_class_$cls")
                            ) {
                                Text(
                                    cls,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Stream Filter Chips (Visible ONLY for Class 11th and 12th)
            if (selectedClassByStudent == "Class 11th" || selectedClassByStudent == "Class 12th") {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Select Stream", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF6366F1))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val streams = listOf("Science Stream", "Commerce Stream", "Humanities Stream")
                            streams.forEach { streamOption ->
                                val isSelected = selectedStreamByStudent == streamOption
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(if (isSelected) Color(0xFF6366F1) else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { 
                                            selectedStreamByStudent = streamOption
                                            expandedChapterIndex = null
                                            userMcqSelection = null
                                            isMcqChecked = false
                                            mcqScoreText = ""
                                            userShortAnswerInput = ""
                                            showShortAnswerFeedbackState = false
                                            selectedSubjectByStudent = if (streamOption == "Science Stream") "Mathematics" else if (streamOption == "Commerce Stream") "Economics" else "History"
                                        }
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                        .testTag("btn_stream_$streamOption")
                                ) {
                                    Text(
                                        streamOption,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Subject Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Select Subject", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val subjects = if (selectedClassByStudent == "Class 9th") {
                            listOf("Mathematics", "Science / Physics", "Chemistry", "Biology", "Social Science", "English", "Hindi Course A", "Computer Applications", "Information Technology")
                        } else if (selectedClassByStudent == "Class 10th") {
                            listOf("Mathematics", "Science / Physics", "Chemistry", "Biology", "Social Science", "English", "Hindi Course A", "Computer Applications", "Information Technology")
                        } else {
                            if (selectedStreamByStudent == "Science Stream") {
                                listOf("Mathematics", "Science / Physics", "Chemistry", "Biology")
                            } else if (selectedStreamByStudent == "Commerce Stream") {
                                listOf("Economics", "Accountancy", "Business Studies", "Mathematics")
                            } else {
                                listOf("History", "Geography", "Political Science", "Economics")
                            }
                        }
                        subjects.forEach { subj ->
                            val isSelected = selectedSubjectByStudent == subj
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { 
                                        selectedSubjectByStudent = subj
                                        expandedChapterIndex = null
                                        userMcqSelection = null
                                        isMcqChecked = false
                                        mcqScoreText = ""
                                        userShortAnswerInput = ""
                                        showShortAnswerFeedbackState = false
                                    }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                                    .testTag("btn_subject_$subj")
                            ) {
                                Text(
                                    subj,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Render syllabus chapters
            val filteredChapters = syllabusChaptersNew.filter { it.classLevel == selectedClassByStudent && it.subject == selectedSubjectByStudent }

            if (filteredChapters.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No NCERT Chapters found for $selectedSubjectByStudent in $selectedClassByStudent.", color = SlateGray, fontSize = 13.sp)
                    }
                }
            } else {
                items(filteredChapters) { chapter ->
                    ChapterPrepItemCard(
                        chapter = chapter,
                        viewModel = viewModel,
                        onActiveTabChange = { activePlayTab = it }
                    )
                }
            }
        }
        else if (activePlayTab == "events") {
            // --- SUB CONTENT: 1-YEAR ACADEMIC EVENT TESTS ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("📅 LIVE 1-YEAR BOARD TEST SERIES CALENDAR", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                        Text(
                            "Participate in the live monthly board mock testing series. Answering the Board level questions successfully awards you with 🪙 100 extra coins which can be used to purchase arcade games plays!",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateGray
                        )
                    }
                }
            }
            
            items(simulatedYearEvents) { event ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("event_card_${event.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                                Text(event.month.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Text("🪙 Reward: ${event.coinsReward} Coins", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFFB300))
                        }
                        
                        Text(event.title, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                        Text(event.details, fontSize = 12.sp, color = SlateGray)
                        
                        Button(
                            onClick = {
                                activeEventQuiz = event
                                currentEventQuizIndex = 0
                                selectedEventQuizOption = null
                                isEventQuizAnswerChecked = false
                                eventQuizCorrectCount = 0
                                isEventQuizFinished = false
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth().height(40.dp).testTag("btn_participate_event_${event.id}")
                        ) {
                            Text("Participate in Live Quiz Contest", fontSize = 12.sp, color = Color.White)
                        }
                    }
                }
            }
        }
        else if (activePlayTab == "doubt") {
            // --- SUB CONTENT: AI DOUBT SOLVING CHATBOX ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("ai_doubt_solver_panel"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SmartToy, contentDescription = "", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Resolve Doubts instantly with Inprep AI", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        
                        Text(
                            "Type your specific academic question, homework problem, or concept explanation below and let Inprep tutoring agent solve it step-by-step with real equations!",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateGray
                        )
                        
                        OutlinedTextField(
                            value = chatDoubtQuery,
                            onValueChange = { chatDoubtQuery = it },
                            placeholder = { Text("How do you evaluate derivative of x*cos(x) using product rule? / What is the function of Mitochondria?") },
                            modifier = Modifier.fillMaxWidth().height(110.dp).testTag("input_doubt_query_area"),
                            textStyle = TextStyle(fontSize = 12.sp),
                            shape = RoundedCornerShape(8.dp),
                            maxLines = 5
                        )
                        
                        // Pick dropdown configs
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = chatDoubtSubject,
                                onValueChange = { chatDoubtSubject = it },
                                label = { Text("Subject (Math/Physics)", fontSize = 10.sp) },
                                textStyle = TextStyle(fontSize = 11.sp),
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(8.dp)
                            )
                            OutlinedTextField(
                                value = chatDoubtClass,
                                onValueChange = { chatDoubtClass = it },
                                label = { Text("Class (Class 10th/12th)", fontSize = 10.sp) },
                                textStyle = TextStyle(fontSize = 11.sp),
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                        
                        Button(
                            onClick = {
                                if (chatDoubtQuery.isNotBlank()) {
                                    viewModel.solveStudentDoubt(chatDoubtQuery, chatDoubtSubject, chatDoubtClass)
                                }
                            },
                            enabled = chatDoubtQuery.isNotBlank(),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().height(44.dp).testTag("btn_solve_doubt_ai_submit"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Submit Doubt to AI Tutor", fontSize = 12.sp, color = Color.White)
                        }
                    }
                }
            }
            
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("ai_doubt_output_log_card"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("🤖 AI Tutor Response Feed", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        
                        if (aiDoubtLoading) {
                            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                    Text("AI is reasoning first principles...", fontSize = 11.sp, color = SlateGray)
                                }
                            }
                        } else {
                            if (aiDoubtText.isNotBlank()) {
                                Text(
                                    text = aiDoubtText,
                                    fontSize = 13.sp,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f)).padding(10.dp)
                                )
                            } else {
                                Text("No doubt submitted yet. Ask anything to see beautiful step-by-step guidance solutions!", color = SlateGray, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
        else if (activePlayTab == "skills") {
            // --- SUB CONTENT: PRACTICAL SKILLS COURSES ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("🎓 SKILLS COURSE LIBRARY", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
                        Text(
                            "Insert real practical mastery! Tap on courses recommended by NCERT and global tutors. Watch educational sessions on YouTube, mark lessons complete and earn high coins rewards!",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateGray
                        )
                    }
                }
            }
            
            items(skillCourses) { course ->
                val courseTitle = course.first
                val currentProgress = skillsStatusMap[courseTitle] ?: 0
                val percentProgress = (currentProgress * 25)
                
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("skill_card_${courseTitle.take(5)}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(courseTitle, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(course.second, fontSize = 12.sp, color = SlateGray)
                        
                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                        
                        Text("Course Progress: $currentProgress/4 Lessons Checked ($percentProgress%)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        
                        LinearProgressIndicator(
                            progress = currentProgress / 4f,
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                        )
                        
                        // Lesson completion checkboxes row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val lessons = listOf("L1", "L2", "L3", "L4")
                            lessons.forEachIndexed { idx, les ->
                                val isChecked = idx < currentProgress
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { checked ->
                                            if (checked) {
                                                skillsStatusMap[courseTitle] = idx + 1
                                            } else {
                                                skillsStatusMap[courseTitle] = idx
                                            }
                                        }
                                    )
                                    Text(les, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    activeSkillTutorialTitle = courseTitle
                                    activeSkillTutorialContent = course.third
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(36.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Default.PlayCircle, contentDescription = "", modifier = Modifier.size(14.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Play Class", fontSize = 11.sp, color = Color.White)
                            }
                            
                            Button(
                                onClick = {
                                    viewModel.addCoins(150)
                                    viewModel.awardPoints(80, "Completed course: $courseTitle")
                                    skillsStatusMap[courseTitle] = 0 // Reset
                                },
                                enabled = currentProgress == 4,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1.2f).height(36.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                            ) {
                                Icon(Icons.Default.WorkspacePremium, contentDescription = "", modifier = Modifier.size(14.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Claim Cert (+150🪙)", fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
        else if (activePlayTab == "games") {
            // --- SUB CONTENT: ACADEMIC GAMES HUB ---
            item {
                Text(
                    text = "Play Different Gamified Study Modules",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // Card 1: Formula Match Blitz
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("card_game_formula_blitz"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer, 
                                contentDescription = "", 
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Formula Match Blitz",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFE8F5E9))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("HOT GAME", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                }
                            }
                            Text(
                                text = "A fast-paced formula connection race! Drag & pair physical definitions to equations mathematically under the clock pressure to earn points.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateGray,
                                modifier = Modifier.padding(top = 2.dp)
                            )

                            Button(
                                onClick = {
                                    if ((progress?.coins ?: 0) >= 30) {
                                        viewModel.spendCoins(30) { success ->
                                            if (success) {
                                                // Reset Match Blitz
                                                val rawTerms = listOf(
                                                    MatchItem(1, "Newton's 2nd Law", 101),
                                                    MatchItem(2, "Resistance Ohm's Law", 102),
                                                    MatchItem(3, "Mass Relative Energy", 103),
                                                    MatchItem(4, "Kinetic Energy Physics", 104),
                                                    MatchItem(5, "Ideal Gas Law Relation", 105)
                                                ).shuffled()
                                                val rawEquations = listOf(
                                                    MatchItem(6, "F = m * a", 101),
                                                    MatchItem(7, "R = V / I", 102),
                                                    MatchItem(8, "E = m * c²", 103),
                                                    MatchItem(9, "KE = 0.5 * m * v²", 104),
                                                    MatchItem(10, "P * V = n * R * T", 105)
                                                ).shuffled()
                                                blitzTerms = rawTerms
                                                blitzEquations = rawEquations
                                                selectedTerm = null
                                                selectedEquation = null
                                                matchedPairIds = emptySet()
                                                blitzRemainingSeconds = 45
                                                showBlitzFinishResult = false
                                                isMatchBlitzActive = true
                                            }
                                        }
                                    } else {
                                        showInsufficientCoinsDialog = true
                                    }
                                },
                                modifier = Modifier
                                    .padding(top = 10.dp)
                                    .height(34.dp)
                                    .testTag("btn_launch_match_blitz"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Launch Match Blitz (Entry fee: 🪙 30)", fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Card 2: Concept Unscramble
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("card_game_word_unscramble"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb, 
                                contentDescription = "", 
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Academy Word Unscramble",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MaterialTheme.colorScheme.secondaryContainer)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("BRAIN XP", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                }
                            }
                            Text(
                                text = "A fun letter rearranging workout! Unravel scrambled scientific definitions using clever conceptual hints before swapping words.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateGray,
                                modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
                            )

                            Button(
                                onClick = {
                                    if ((progress?.coins ?: 0) >= 30) {
                                        viewModel.spendCoins(30) { success ->
                                            if (success) {
                                                unscrambleList = staticUnscramblePool.shuffled()
                                                currentUnscrambleIndex = 0
                                                unscrambleInputGuess = ""
                                                unscrambleHasSubmitted = false
                                                unscrambleIsCorrectGlow = false
                                                unscramblePointsAccumulated = 0
                                                showUnscrambleFinishResult = false
                                                isUnscrambleActive = true
                                            }
                                        }
                                    } else {
                                        showInsufficientCoinsDialog = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                modifier = Modifier
                                    .padding(top = 10.dp)
                                    .height(34.dp)
                                    .testTag("btn_launch_unscramble"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Launch Unscramble (Entry fee: 🪙 30)", fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }

    // =========================================================================
    // --- DIALOG DIALOG OVERLAY: ACTIVE SYLLABUS QUIZ ENGINE ---
    // =========================================================================
    if (showQuizDialog) {
        Dialog(onDismissRequest = { showQuizDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .testTag("quiz_dialog_surface"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Quiz title block
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = activeQuizTopic.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = if (!isQuizCompletedResultScreen) "Practice Question ${currentQuestionIndex + 1} of ${activeQuestionsList.size}" else "Quiz Results",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = { showQuizDialog = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close Quiz")
                        }
                    }

                    if (!isQuizCompletedResultScreen && activeQuestionsList.isNotEmpty()) {
                        val currentQuestion = activeQuestionsList[currentQuestionIndex]

                        // Linear progress indicator
                        LinearProgressIndicator(
                            progress = (currentQuestionIndex.toFloat() / activeQuestionsList.size),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )

                        // Question Title
                        Text(
                            text = currentQuestion.question,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        // 4 Choice Options
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            currentQuestion.options.forEachIndexed { idx, optionText ->
                                val isSelected = selectedOptionIndex == idx
                                val optionColor = when {
                                    isAnswerChecked && idx == currentQuestion.correctIndex -> Color(0xFFE8F5E9) // Correct option green glow
                                    isAnswerChecked && isSelected && idx != currentQuestion.correctIndex -> Color(0xFFFFEBEE) // Wrong selection red glow
                                    isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                }

                                val borderStroke = when {
                                    isAnswerChecked && idx == currentQuestion.correctIndex -> BorderStroke(1.5.dp, Color(0xFF2E7D32))
                                    isAnswerChecked && isSelected && idx != currentQuestion.correctIndex -> BorderStroke(1.5.dp, Color(0xFFC62828))
                                    isSelected -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                    else -> BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                }

                                val labelColor = when {
                                    isAnswerChecked && idx == currentQuestion.correctIndex -> Color(0xFF2E7D32)
                                    isAnswerChecked && isSelected && idx != currentQuestion.correctIndex -> Color(0xFFC62828)
                                    else -> MaterialTheme.colorScheme.onSurface
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(optionColor)
                                        .border(borderStroke, RoundedCornerShape(12.dp))
                                        .clickable(enabled = !isAnswerChecked) { selectedOptionIndex = idx }
                                        .padding(14.dp)
                                        .testTag("quiz_option_$idx"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = ('A' + idx).toString(),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = labelColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isAnswerChecked && idx == currentQuestion.correctIndex) {
                                        Icon(Icons.Default.Check, contentDescription = "Correct Option", tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        // Bottom Dialog Action button
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            if (!isAnswerChecked) {
                                Button(
                                    onClick = {
                                        if (selectedOptionIndex != null) {
                                            isAnswerChecked = true
                                            if (selectedOptionIndex == currentQuestion.correctIndex) {
                                                quizCorrectCount += 1
                                                quizPointsAccumulated += 15
                                            }
                                        }
                                    },
                                    enabled = selectedOptionIndex != null,
                                    modifier = Modifier.testTag("btn_verify_answer")
                                ) {
                                    Text("Verify Answer", color = Color.White)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        if (currentQuestionIndex + 1 < activeQuestionsList.size) {
                                            currentQuestionIndex += 1
                                            selectedOptionIndex = null
                                            isAnswerChecked = false
                                        } else {
                                            isQuizCompletedResultScreen = true
                                        }
                                    },
                                    modifier = Modifier.testTag("btn_quiz_next")
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = if (currentQuestionIndex + 1 < activeQuestionsList.size) "Next Question" else "Reveal Results",
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.Default.ArrowForward, contentDescription = "", modifier = Modifier.size(14.dp), tint = Color.White)
                                    }
                                }
                            }
                        }
                    } else {
                        // --- QUIZ COMPLETED FINAL SCREEN ---
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = "",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(56.dp)
                            )

                            Text(
                                text = "Topic Master Complete!",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge
                            )

                            Text(
                                text = "You answered $quizCorrectCount or 3 problems correctly.",
                                fontSize = 13.sp,
                                color = SlateGray,
                                textAlign = TextAlign.Center
                            )

                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("POINTS SECURED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateGray)
                                    Text(
                                        text = "+${quizPointsAccumulated} XP",
                                        fontWeight = FontWeight.ExtraBold,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Level points successfully added to database",
                                        fontSize = 10.sp,
                                        color = SlateGray
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    // Award the points and close
                                    viewModel.awardPoints(quizPointsAccumulated, "Solved quiz on $activeQuizTopic scoring ${quizCorrectCount}/3 correct answers!")
                                    showQuizDialog = false
                                },
                                modifier = Modifier.fillMaxWidth().testTag("btn_save_quiz_rewards")
                            ) {
                                Text("Claim Rewards & Close", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }

    // =========================================================================
    // --- DIALOG OVERLAY: ACTIVE 1-YEAR ACADEMIC EVENT TESTS ---
    // =========================================================================
    activeEventQuiz?.let { event ->
        Dialog(onDismissRequest = { activeEventQuiz = null }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .testTag("event_quiz_dialog_surface"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${event.month} EVENT".uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = if (!isEventQuizFinished) "Question ${currentEventQuizIndex + 1} of ${event.questions.size}" else "Event Scorecard",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = { activeEventQuiz = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close Event")
                        }
                    }

                    if (!isEventQuizFinished && event.questions.isNotEmpty()) {
                        val currentQuestion = event.questions[currentEventQuizIndex]

                        // Progress Indicator
                        LinearProgressIndicator(
                            progress = (currentEventQuizIndex.toFloat() / event.questions.size),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )

                        // Question
                        Text(
                            text = currentQuestion.question,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        // Options list
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            currentQuestion.options.forEachIndexed { idx, optionText ->
                                val isSelected = selectedEventQuizOption == idx
                                val optionColor = when {
                                    isEventQuizAnswerChecked && idx == currentQuestion.correctIndex -> Color(0xFFE8F5E9)
                                    isEventQuizAnswerChecked && isSelected && idx != currentQuestion.correctIndex -> Color(0xFFFFEBEE)
                                    isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                }

                                val borderStroke = when {
                                    isEventQuizAnswerChecked && idx == currentQuestion.correctIndex -> BorderStroke(1.5.dp, Color(0xFF2E7D32))
                                    isEventQuizAnswerChecked && isSelected && idx != currentQuestion.correctIndex -> BorderStroke(1.5.dp, Color(0xFFC62828))
                                    isSelected -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                    else -> BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                }

                                val labelColor = when {
                                    isEventQuizAnswerChecked && idx == currentQuestion.correctIndex -> Color(0xFF2E7D32)
                                    isEventQuizAnswerChecked && isSelected && idx != currentQuestion.correctIndex -> Color(0xFFC62828)
                                    else -> MaterialTheme.colorScheme.onSurface
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(optionColor)
                                        .border(borderStroke, RoundedCornerShape(12.dp))
                                        .clickable(enabled = !isEventQuizAnswerChecked) { selectedEventQuizOption = idx }
                                        .padding(14.dp)
                                        .testTag("event_quiz_option_$idx"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = ('A' + idx).toString(),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = labelColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isEventQuizAnswerChecked && idx == currentQuestion.correctIndex) {
                                        Icon(Icons.Default.Check, contentDescription = "Correct Answer", tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        // Button Area
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            if (!isEventQuizAnswerChecked) {
                                Button(
                                    onClick = {
                                        if (selectedEventQuizOption != null) {
                                            isEventQuizAnswerChecked = true
                                            if (selectedEventQuizOption == currentQuestion.correctIndex) {
                                                eventQuizCorrectCount += 1
                                            }
                                        }
                                    },
                                    enabled = selectedEventQuizOption != null,
                                    modifier = Modifier.testTag("btn_verify_event_answer")
                                ) {
                                    Text("Verify Answer", color = Color.White)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        if (currentEventQuizIndex + 1 < event.questions.size) {
                                            currentEventQuizIndex += 1
                                            selectedEventQuizOption = null
                                            isEventQuizAnswerChecked = false
                                        } else {
                                            isEventQuizFinished = true
                                        }
                                    },
                                    modifier = Modifier.testTag("btn_event_quiz_next")
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = if (currentEventQuizIndex + 1 < event.questions.size) "Next Question" else "Reveal Scorecard",
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.Default.ArrowForward, contentDescription = "", modifier = Modifier.size(14.dp), tint = Color.White)
                                    }
                                }
                            }
                        }
                    } else {
                        // Scorecard Result View
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(56.dp)
                            )

                            Text(
                                text = "Event Grand Challenge Finished!",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "You answered $eventQuizCorrectCount out of ${event.questions.size} correct.",
                                fontSize = 13.sp,
                                color = SlateGray,
                                textAlign = TextAlign.Center
                            )

                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("REWARDS SECURED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateGray)
                                    Text(
                                        text = "🪙 ${event.coinsReward} Coins",
                                        fontWeight = FontWeight.ExtraBold,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "+50 XP Academy Points",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    val pointsToAdd = 50
                                    viewModel.addCoins(event.coinsReward)
                                    viewModel.awardPoints(pointsToAdd, "Successfully participated in ${event.title} scoring $eventQuizCorrectCount/${event.questions.size}!")
                                    activeEventQuiz = null
                                },
                                modifier = Modifier.fillMaxWidth().testTag("btn_save_event_rewards")
                            ) {
                                Text("Claim Rewards & Close", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }

    // =========================================================================
    // --- DIALOG OVERLAY: ACTIVE GAME 1: FORMULA MATCH BLITZ ---
    // =========================================================================
    if (isMatchBlitzActive) {
        Dialog(onDismissRequest = { isMatchBlitzActive = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .testTag("match_blitz_surface"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header Status Info
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("ACADEMY MINI ARCADE", style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
                            Text("Formula Match Blitz", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        }
                        IconButton(onClick = { isMatchBlitzActive = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close Game")
                        }
                    }

                    if (!showBlitzFinishResult) {
                        // Countdown gauge
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Remaining Time: ${blitzRemainingSeconds}s", fontSize = 11.sp, color = if (blitzRemainingSeconds < 10) Color.Red else SlateGray, fontWeight = FontWeight.Bold)
                                Text(text = "Matches: ${matchedPairIds.size}/5", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            LinearProgressIndicator(
                                progress = blitzRemainingSeconds.toFloat() / 45f,
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = if (blitzRemainingSeconds < 10) Color.Red else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }

                        Text(
                            text = "Tap a DEFINITION on the left, then its correct mathematical EQUATION matching on the right!",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateGray
                        )

                        // 2 Columns of pairing options
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Column 1: Terms
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                blitzTerms.forEach { item ->
                                    val isMatched = matchedPairIds.contains(item.matchId)
                                    val isChosen = selectedTerm?.id == item.id

                                    val bg = when {
                                        isMatched -> Color(0xFFC8E6C9)
                                        isChosen -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(bg)
                                            .border(
                                                width = if (isChosen) 1.5.dp else 1.dp,
                                                color = if (isChosen) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable(enabled = !isMatched) {
                                                selectedTerm = item
                                                // Check for match
                                                selectedEquation?.let { eq ->
                                                    if (item.matchId == eq.matchId) {
                                                        matchedPairIds = matchedPairIds + item.matchId
                                                        selectedTerm = null
                                                        selectedEquation = null
                                                        if (matchedPairIds.size == 5) {
                                                            showBlitzFinishResult = true
                                                            blitzFinalPointsAwarded = matchedPairIds.size * 10 + 15 // bonus for completions
                                                        }
                                                    } else {
                                                        // clear selections
                                                        selectedTerm = null
                                                        selectedEquation = null
                                                    }
                                                }
                                            }
                                            .padding(10.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Text(
                                            text = item.text,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isMatched) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            // Column 2: Equations / Formulas
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                blitzEquations.forEach { item ->
                                    val isMatched = matchedPairIds.contains(item.matchId)
                                    val isChosen = selectedEquation?.id == item.id

                                    val bg = when {
                                        isMatched -> Color(0xFFC8E6C9)
                                        isChosen -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(bg)
                                            .border(
                                                width = if (isChosen) 1.5.dp else 1.dp,
                                                color = if (isChosen) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable(enabled = !isMatched) {
                                                selectedEquation = item
                                                // Check for match
                                                selectedTerm?.let { tm ->
                                                    if (item.matchId == tm.matchId) {
                                                        matchedPairIds = matchedPairIds + item.matchId
                                                        selectedTerm = null
                                                        selectedEquation = null
                                                        if (matchedPairIds.size == 5) {
                                                            showBlitzFinishResult = true
                                                            blitzFinalPointsAwarded = matchedPairIds.size * 10 + 15 // bonus
                                                        }
                                                    } else {
                                                        selectedTerm = null
                                                        selectedEquation = null
                                                    }
                                                }
                                            }
                                            .padding(10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.text,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (isMatched) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Success finished screen
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star, 
                                contentDescription = "", 
                                tint = MaterialTheme.colorScheme.primary, 
                                modifier = Modifier.size(52.dp)
                            )
                            Text(
                                text = if (matchedPairIds.size == 5) "Perfect Matches Scored!" else "Blitz Run Time Up!",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "You successfully linked ${matchedPairIds.size} equations formulas in the blitz run.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateGray,
                                textAlign = TextAlign.Center
                            )

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("ARCADE REWARDS RECOVERED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateGray)
                                    Text("+${blitzFinalPointsAwarded} XP", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                                    Text("+${matchedPairIds.size * 8} Coins 🪙", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium, color = Color(0xFFFBBF24))
                                }
                            }

                            Button(
                                onClick = {
                                    viewModel.awardPoints(blitzFinalPointsAwarded, "Completed Formula Match Blitz arcade game with ${matchedPairIds.size}/5 equations matched!")
                                    viewModel.addCoins(matchedPairIds.size * 8)
                                    isMatchBlitzActive = false
                                },
                                modifier = Modifier.fillMaxWidth().testTag("btn_close_blitz_rewards")
                            ) {
                                Text("Claim and Return", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }

    // =========================================================================
    // --- DIALOG OVERLAY: ACTIVE GAME 2: CONCEPT WORD UNSCRAMBLE ---
    // =========================================================================
    if (isUnscrambleActive) {
        Dialog(onDismissRequest = { isUnscrambleActive = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .testTag("unscramble_dialog_surface"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("ACADEMY MINI ARCADE", style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
                            Text("Syllabus Word Unscramble", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        }
                        IconButton(onClick = { isUnscrambleActive = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close Game")
                        }
                    }

                    if (!showUnscrambleFinishResult && unscrambleList.isNotEmpty()) {
                        val activeWord = unscrambleList[currentUnscrambleIndex]

                        Text(
                            text = "Decrypt the scrambled syllabus term of subject: ${activeWord.academicSubject.uppercase()} using the clues given below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateGray
                        )

                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

                        // Render jumbled word block
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = activeWord.jumbled,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 4.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Render hint text
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Icon(
                                Icons.Default.Info, 
                                contentDescription = "", 
                                tint = MaterialTheme.colorScheme.primary, 
                                modifier = Modifier.size(16.dp).padding(top = 1.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "CLUE: ${activeWord.hint}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }

                        // Answer input field
                        OutlinedTextField(
                            value = unscrambleInputGuess,
                            onValueChange = { if (!unscrambleHasSubmitted) unscrambleInputGuess = it },
                            label = { Text("Unscrambled Academic Term") },
                            placeholder = { Text("E.g. PHOTOSYNTHESIS") },
                            textStyle = TextStyle(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                            singleLine = true,
                            enabled = !unscrambleHasSubmitted,
                            modifier = Modifier.fillMaxWidth().testTag("input_unscramble_guess")
                        )

                        // Submission visual feedback
                        if (unscrambleHasSubmitted) {
                            val alertColor = if (unscrambleIsCorrectGlow) Color(0xFF2E7D32) else Color(0xFFC62828)
                            val alertIcon = if (unscrambleIsCorrectGlow) Icons.Default.CheckCircle else Icons.Default.Cancel
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(alertIcon, contentDescription = "", tint = alertColor, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (unscrambleIsCorrectGlow) "Correct Word Cracked! (+20 XP)" else "Incorrect. Solution was: ${activeWord.solution}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = alertColor
                                )
                            }
                        }

                        // Actions block
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            if (!unscrambleHasSubmitted) {
                                Button(
                                    onClick = {
                                        unscrambleHasSubmitted = true
                                        val isCorrect = unscrambleInputGuess.trim().equals(activeWord.solution, ignoreCase = true)
                                        unscrambleIsCorrectGlow = isCorrect
                                        if (isCorrect) {
                                            unscramblePointsAccumulated += 20
                                        }
                                    },
                                    enabled = unscrambleInputGuess.isNotBlank(),
                                    modifier = Modifier.testTag("btn_verify_unscramble")
                                ) {
                                    Text("Verify Guess", color = Color.White)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        if (currentUnscrambleIndex + 1 < unscrambleList.size) {
                                            currentUnscrambleIndex += 1
                                            unscrambleInputGuess = ""
                                            unscrambleHasSubmitted = false
                                            unscrambleIsCorrectGlow = false
                                        } else {
                                            showUnscrambleFinishResult = true
                                        }
                                    },
                                    modifier = Modifier.testTag("btn_unscramble_next")
                                ) {
                                    Text(
                                        text = if (currentUnscrambleIndex + 1 < unscrambleList.size) "Next Word" else "Reveal Outcomes",
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    } else {
                        // Game final score claim screen
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.School, 
                                contentDescription = "", 
                                tint = MaterialTheme.colorScheme.primary, 
                                modifier = Modifier.size(52.dp)
                            )
                            Text(
                                text = "Concept Master complete!",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "You unscrambled terms correctly, reinforcing core knowledge.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateGray,
                                textAlign = TextAlign.Center
                            )

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("ACQUIRED ACADEMY SCORE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateGray)
                                    Text("+${unscramblePointsAccumulated} XP", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                                    val coinsEarned = (unscramblePointsAccumulated / 20) * 10
                                    Text("+${coinsEarned} Coins 🪙", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium, color = Color(0xFFFBBF24))
                                }
                            }

                            Button(
                                onClick = {
                                    val coinsEarned = (unscramblePointsAccumulated / 20) * 10
                                    viewModel.awardPoints(unscramblePointsAccumulated, "Cracked syllabus term unscramble game with score: +${unscramblePointsAccumulated} XP!")
                                    viewModel.addCoins(coinsEarned)
                                    isUnscrambleActive = false
                                },
                                modifier = Modifier.fillMaxWidth().testTag("btn_close_unscramble_rewards")
                            ) {
                                Text("Claim & Complete Run", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showInsufficientCoinsDialog) {
        AlertDialog(
            onDismissRequest = { showInsufficientCoinsDialog = false },
            title = { Text("Insufficient Coins 🪙", fontWeight = FontWeight.Bold) },
            text = { Text("Playing mini arcade games costs 30 coins. Complete daily priority tasks of low, medium or high levels to earn more coins!", fontSize = 13.sp) },
            confirmButton = {
                TextButton(onClick = { showInsufficientCoinsDialog = false }) {
                    Text("Got it")
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }

    if (activeSkillTutorialTitle != null && activeSkillTutorialContent != null) {
        AlertDialog(
            onDismissRequest = {
                activeSkillTutorialTitle = null
                activeSkillTutorialContent = null
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LibraryBooks,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = activeSkillTutorialTitle ?: "",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Explore offline reading content mapped directly from industry experts. Read and review to complete your skill checkpoint checklist!",
                        fontSize = 12.sp,
                        color = SlateGray,
                        fontWeight = FontWeight.Bold
                    )
                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    Text(
                        text = activeSkillTutorialContent ?: "",
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        activeSkillTutorialTitle = null
                        activeSkillTutorialContent = null
                    }
                ) {
                    Text("Close")
                }
                TextButton(
                    onClick = {
                        val currentProgress = skillsStatusMap[activeSkillTutorialTitle ?: ""] ?: 0
                        if (currentProgress < 4) {
                            skillsStatusMap[activeSkillTutorialTitle ?: ""] = currentProgress + 1
                        }
                        activeSkillTutorialTitle = null
                        activeSkillTutorialContent = null
                    }
                ) {
                    Text("I've Read This Lesson (+1)", fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }
}


@Composable
fun AchievementsDialog(
    progress: UserProgress?,
    tasks: List<Task>,
    sessionsEmpty: Boolean,
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    
    val completedTasksCount = tasks.count { it.isCompleted }
    val coinCount = progress?.coins ?: 120
    val level = progress?.level ?: 1
    val isGoogleConnected = progress?.email != "scholar.inprep@gmail.com" && progress?.email?.contains("@guest") != true && progress?.email?.isNotBlank() == true

    val achievements = listOf(
        AchievementItem("1", "First Milestone Completed", "Complete 1 focus task successfully.", "🎯", completedTasksCount >= 1, "Earned 20 Coins"),
        AchievementItem("2", "Elite Task Crusher", "Complete 5 focus tasks successfully in a day.", "⚡", completedTasksCount >= 5, "Unlocked premium high rank"),
        AchievementItem("3", "Focus Catalyst", "Begin a pomodoro focus session.", "⏱️", !sessionsEmpty, "Gained 50 Coins"),
        AchievementItem("4", "Coin Tycoon Milestones", "Amass 200+ total coins from tasks.", "🪙", coinCount >= 200, "Unlocked Arcade Legend title"),
        AchievementItem("5", "Google Account Bound", "Signed in with Google Cloud successfully.", "☁️", isGoogleConnected, "Synced Cloud Backup Status"),
        AchievementItem("6", "Peak Scholar Level", "Gain Level 5+ in study progress.", "👑", level >= 5, "Gained Master's Badge")
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("achievements_dialog_surface"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🏆", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Achievements Drawer",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close Achievements")
                    }
                }

                Text(
                    text = "Complete daily category tasks, earn coins, play arcade games, and level up to unlock medals! Tap any unlocked medal to share easily.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateGray
                )

                LazyColumn(
                    modifier = Modifier
                        .heightIn(max = 350.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(achievements) { ach ->
                        val alpha = if (ach.isUnlocked) 1f else 0.45f
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (ach.isUnlocked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (ach.isUnlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                    else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable(enabled = ach.isUnlocked) {
                                    // SHARING LOGIC
                                    val sendIntent = android.content.Intent().apply {
                                        action = android.content.Intent.ACTION_SEND
                                        putExtra(android.content.Intent.EXTRA_TEXT, "🏆 Woohoo! Just unlocked the '${ach.title}' Achievement on InPrep study & daily tasks planner! I completed: ${ach.description} and unlocked '${ach.rewardText}'! Play and learn with me! 🚀")
                                        type = "text/plain"
                                    }
                                    val shareIntent = android.content.Intent.createChooser(sendIntent, "Share Achievement")
                                    context.startActivity(shareIntent)
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (ach.isUnlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(ach.iconEmoji, fontSize = 20.sp, modifier = Modifier.alpha(alpha))
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = ach.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (ach.isUnlocked) MaterialTheme.colorScheme.onSurface else SlateGray
                                    )
                                    if (ach.isUnlocked) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Unlocked",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = ach.description,
                                    fontSize = 10.sp,
                                    color = SlateGray
                                )
                                if (ach.isUnlocked) {
                                    Text(
                                        text = "⚡ Click to Share easily!",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class AchievementItem(
    val id: String,
    val title: String,
    val description: String,
    val iconEmoji: String,
    val isUnlocked: Boolean,
    val rewardText: String
)

