@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
package com.example.ui.screens

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Campaign
import com.example.data.Issue
import com.example.data.Voter
import com.example.ui.VoterHubViewModel
import com.example.ui.components.AddIssueDialog
import com.example.ui.components.AddVoterDialog
import com.example.ui.components.BulkTokenPrintDialog
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MainAppScreen(
    viewModel: VoterHubViewModel,
    onNavigateToProfile: (Int) -> Unit,
    onNavigateToToken: (Int) -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("home") }

    val voters by viewModel.voters.collectAsState()
    val issues by viewModel.issues.collectAsState()
    val campaigns by viewModel.campaigns.collectAsState()
    val settings by viewModel.settings.collectAsState()

    // Dialog state controllers
    var showAddVoterDialog by remember { mutableStateOf(false) }
    var showAddIssueDialog by remember { mutableStateOf(false) }
    var showBulkTokenDialog by remember { mutableStateOf(false) }

    // Toast Notification Controller
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var toastType by remember { mutableStateOf("info") }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            kotlinx.coroutines.delay(3000)
            toastMessage = null
        }
    }

    fun triggerToast(msg: String, type: String = "info") {
        toastMessage = msg
        toastType = type
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                val tabsList = listOf(
                    NavigationTab("home", "Home", Icons.Default.GridView),
                    NavigationTab("issues", "Issues", Icons.Default.ReportProblem),
                    NavigationTab("voters", "Voters", Icons.Default.People),
                    NavigationTab("messaging", "Messages", Icons.Default.Send),
                    NavigationTab("reports", "Reports", Icons.Default.BarChart),
                    NavigationTab("settings", "Settings", Icons.Default.Settings)
                )

                tabsList.forEach { tab ->
                    val isSelected = selectedTab == tab.id
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTab = tab.id },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = Color(0xFFE8DEF8),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen switching logic
            when (selectedTab) {
                "home" -> HomeTabContent(
                    voters = voters,
                    onNavigateToTab = { selectedTab = it },
                    onOpenAddVoter = { showAddVoterDialog = true },
                    onOpenAddIssue = { showAddIssueDialog = true },
                    onOpenBulkPrint = { showBulkTokenDialog = true },
                    triggerToast = { msg, type -> triggerToast(msg, type) },
                    onToggleDarkMode = { viewModel.toggleDarkMode() },
                    isDarkMode = settings.isDarkMode
                )
                "voters" -> VotersTabContent(
                    voters = voters,
                    onNavigateToProfile = onNavigateToProfile,
                    onOpenAddVoter = { showAddVoterDialog = true },
                    onOpenBulkPrint = { showBulkTokenDialog = true }
                )
                "issues" -> IssuesTabContent(
                    issues = issues,
                    onOpenAddIssue = { showAddIssueDialog = true },
                    onResolveIssue = { issue ->
                        viewModel.updateIssueStatus(issue, "Resolved")
                        triggerToast("Issue marked as Resolved!", "success")
                    },
                    onRejectIssue = { issue ->
                        viewModel.updateIssueStatus(issue, "Rejected")
                        triggerToast("Issue rejected", "error")
                    }
                )
                "messaging" -> MessagingTabContent(
                    votersCount = voters.size,
                    campaigns = campaigns,
                    onSendCampaign = { name, chan, aud, msg ->
                        viewModel.sendCampaign(name, chan, aud, msg)
                        triggerToast("Campaign Sent Successfully!", "success")
                    }
                )
                "reports" -> ReportsTabContent(
                    voters = voters,
                    triggerToast = { msg, type -> triggerToast(msg, type) }
                )
                "settings" -> SettingsTabContent(
                    settings = settings,
                    onToggleDarkMode = { viewModel.toggleDarkMode() },
                    onLogout = {
                        viewModel.logout()
                        onLogout()
                    },
                    onUpdateGateway = { viewModel.updateSmsGateway(it) }
                )
            }

            // Floating Toast notification
            toastMessage?.let { msg ->
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onBackground)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val icon = when (toastType) {
                            "success" -> Icons.Default.CheckCircle
                            "error" -> Icons.Default.Error
                            else -> Icons.Default.Info
                        }
                        val tintColor = when (toastType) {
                            "success" -> VoterGreen
                            "error" -> VoterRed
                            else -> VoterAccent
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = tintColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = msg,
                            color = MaterialTheme.colorScheme.background,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Dialog overlay renderings
            if (showAddVoterDialog) {
                AddVoterDialog(
                    onDismiss = { showAddVoterDialog = false },
                    onSave = { family, name, village, cnic, phone, status, tags, serial ->
                        viewModel.addVoter(family, name, village, cnic, phone, status, tags, serial)
                        triggerToast("Voter registered successfully!", "success")
                    }
                )
            }

            if (showAddIssueDialog) {
                AddIssueDialog(
                    onDismiss = { showAddIssueDialog = false },
                    onSave = { title, level, cat, priority, status, area, voterName, description ->
                        viewModel.addIssue(title, level, cat, priority, status, area, voterName, description)
                        triggerToast("Issue submitted successfully!", "success")
                    }
                )
            }

            if (showBulkTokenDialog) {
                BulkTokenPrintDialog(
                    voters = voters,
                    onDismiss = { showBulkTokenDialog = false },
                    onPrintSelected = { ids ->
                        showBulkTokenDialog = false
                        triggerToast("Sent ${ids.size} cards to printer!", "success")
                    }
                )
            }
        }
    }
}

private data class NavigationTab(val id: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)


// ── TAB 1: HOME TAB ──
@Composable
private fun HomeTabContent(
    voters: List<Voter>,
    onNavigateToTab: (String) -> Unit,
    onOpenAddVoter: () -> Unit,
    onOpenAddIssue: () -> Unit,
    onOpenBulkPrint: () -> Unit,
    triggerToast: (String, String) -> Unit,
    onToggleDarkMode: () -> Unit,
    isDarkMode: Boolean
) {
    val familiesCount = voters.map { it.family }.distinct().size
    val villagesCount = voters.map { it.village }.distinct().size

    Column(modifier = Modifier.fillMaxSize()) {
        // Gradient Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(VoterNavyDark, VoterNavy, VoterNavyLight)
                    )
                )
                .statusBarsPadding()
                .padding(bottom = 20.dp, top = 16.dp, start = 16.dp, end = 16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Good morning,",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "Ali Ahmed MNA 👋",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = (-0.4).sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { triggerToast("3 Notifications Pending", "info") },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                        ) {
                            Icon(imageVector = Icons.Default.Notifications, contentDescription = "Alerts", tint = Color.White, modifier = Modifier.size(15.dp))
                        }
                        IconButton(
                            onClick = onToggleDarkMode,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                        ) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Mode Toggle",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Mini Stats Cards Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniStatItem(modifier = Modifier.weight(1f), value = voters.size.toString(), label = "Voters")
                    MiniStatItem(modifier = Modifier.weight(1f), value = familiesCount.toString(), label = "Families")
                    MiniStatItem(modifier = Modifier.weight(1f), value = villagesCount.toString(), label = "Villages")
                    MiniStatItem(modifier = Modifier.weight(1f), value = "34", label = "Tags")
                }
            }
        }

        // Scrollable content body
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
        ) {
            // Quick Actions section
            Text(
                text = "QUICK ACTIONS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            // Grid of Actions
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.People,
                        color = Color(0xFFEFF6FF),
                        tint = Color(0xFF1D4ED8),
                        title = "Voters",
                        subtitle = "Manage & register",
                        onClick = { onNavigateToTab("voters") }
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.ReportProblem,
                        color = Color(0xFFFEF3C7),
                        tint = Color(0xFF92400E),
                        title = "Issues",
                        subtitle = "UC, District, Village...",
                        onClick = { onNavigateToTab("issues") }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Send,
                        color = Color(0xFFF0FDF4),
                        tint = Color(0xFF065F46),
                        title = "Messaging",
                        subtitle = "SMS & campaigns",
                        onClick = { onNavigateToTab("messaging") }
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Print,
                        color = Color(0xFFFDF4FF),
                        tint = Color(0xFF7E22CE),
                        title = "Print Tokens",
                        subtitle = "Bulk print voter cards",
                        onClick = onOpenBulkPrint
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.BarChart,
                        color = Color(0xFFFFF1F2),
                        tint = Color(0xFF9F1239),
                        title = "Reports",
                        subtitle = "Aesthetic stats",
                        onClick = { onNavigateToTab("reports") }
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.PersonAdd,
                        color = Color(0xFFFEF3C7),
                        tint = Color(0xFFB45309),
                        title = "Add Voter",
                        subtitle = "Register new",
                        onClick = onOpenAddVoter
                    )
                }

                // Full Width action
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenAddIssue() },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(VoterRedBgLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Flag,
                                contentDescription = null,
                                tint = VoterRed,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Report an Issue",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "UC • District • Village • Town • Personal",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Recent activity feed
            Text(
                text = "RECENT ACTIVITY",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 14.dp)
            ) {
                RecentActivityItem(
                    icon = Icons.Default.PersonAdd,
                    color = VoterGreenBgLight,
                    tint = VoterGreen,
                    title = "New voter added — Muhammad Ali",
                    subtitle = "Village A • Lead • VIP tag",
                    time = "2m"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                RecentActivityItem(
                    icon = Icons.AutoMirrored.Filled.Comment,
                    color = VoterBlueBgLight,
                    tint = VoterBlue,
                    title = "SMS Campaign sent to 89 voters",
                    subtitle = "Eid Mubarak • Village B & C",
                    time = "1h"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                RecentActivityItem(
                    icon = Icons.Default.Flag,
                    color = VoterYellowBgLight,
                    tint = VoterYellow,
                    title = "Issue resolved — Road in Mohalla Nawan",
                    subtitle = "Village A • Infrastructure • UC Level",
                    time = "3h"
                )
            }
        }
    }
}

@Composable
private fun MiniStatItem(modifier: Modifier = Modifier, value: String, label: String) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, letterSpacing = (-0.8).sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = label.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.55f))
        }
    }
}

@Composable
private fun QuickActionCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(110.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RecentActivityItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    tint: Color,
    title: String,
    subtitle: String,
    time: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text(text = subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
        }
        Text(text = time, fontSize = 10.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f))
    }
}


// ── TAB 2: VOTERS LIST TAB ──
@Composable
private fun VotersTabContent(
    voters: List<Voter>,
    onNavigateToProfile: (Int) -> Unit,
    onOpenAddVoter: () -> Unit,
    onOpenBulkPrint: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("") }

    val statusOptions = listOf("", "Lead", "Confirmed", "Opponent", "Undecided", "Not Reachable")

    val filteredVoters = voters.filter { voter ->
        val matchesSearch = searchQuery.isBlank() ||
                voter.name.contains(searchQuery, ignoreCase = true) ||
                voter.cnic.contains(searchQuery, ignoreCase = true) ||
                voter.village.contains(searchQuery, ignoreCase = true)

        val matchesFilter = selectedFilter.isBlank() || voter.status == selectedFilter

        matchesSearch && matchesFilter
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Voters (${filteredVoters.size})",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = VoterNavy
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenBulkPrint,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Icon(imageVector = Icons.Default.Print, contentDescription = "Bulk print", tint = VoterNavyLight)
                }
                Button(
                    onClick = onOpenAddVoter,
                    colors = ButtonDefaults.buttonColors(containerColor = VoterAccent, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Search & Filter
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search name, CNIC, village...") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search icon") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(8.dp),
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Filtering Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                statusOptions.forEach { opt ->
                    val isSelected = selectedFilter == opt
                    val label = if (opt.isEmpty()) "All" else opt
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) VoterNavy else MaterialTheme.colorScheme.secondaryContainer)
                            .clickable { selectedFilter = opt }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredVoters, key = { it.id }) { voter ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToProfile(voter.id) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(VoterNavy),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials(voter.name),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(11.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = voter.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "Village",
                                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = voter.village,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                    )
                                }
                                Text(
                                    text = "•",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
                                )
                                Text(
                                    text = voter.cnic.take(5) + "-···-" + voter.cnic.takeLast(1),
                                    fontSize = 10.sp,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                voter.getTagsList().forEach { t ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(VoterNavy.copy(alpha = 0.09f))
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = t, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = VoterNavy)
                                    }
                                }
                            }
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            StatusBadge(voter.status)
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Profile Link",
                                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            if (filteredVoters.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(imageVector = Icons.Default.PeopleOutline, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(text = "No voters found", fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}


// ── TAB 3: ISSUES TAB CONTENT ──
@Composable
private fun IssuesTabContent(
    issues: List<Issue>,
    onOpenAddIssue: () -> Unit,
    onResolveIssue: (Issue) -> Unit,
    onRejectIssue: (Issue) -> Unit
) {
    var selectedLevel by remember { mutableStateOf("uc") }

    val levels = listOf(
        LevelTabItem("uc", "🏛️ UC", issues.filter { it.level == "uc" }.size),
        LevelTabItem("district", "🏙️ District", issues.filter { it.level == "district" }.size),
        LevelTabItem("village", "🌾 Village", issues.filter { it.level == "village" }.size),
        LevelTabItem("town", "🏘️ Town", issues.filter { it.level == "town" }.size),
        LevelTabItem("person", "👤 Personal", issues.filter { it.level == "person" }.size)
    )

    val currentIssues = issues.filter { it.level == selectedLevel }

    Column(modifier = Modifier.fillMaxSize()) {
        // Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Issues Dashboard",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = VoterNavy
            )
            Button(
                onClick = onOpenAddIssue,
                colors = ButtonDefaults.buttonColors(containerColor = VoterAccent, contentColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add issue", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Report", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Horizontal tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            levels.forEach { tab ->
                val isSelected = selectedLevel == tab.id
                Column(
                    modifier = Modifier
                        .clickable { selectedLevel = tab.id }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = tab.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) VoterNavy else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) VoterBlueBgLight else MaterialTheme.colorScheme.secondaryContainer)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = tab.count.toString(),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) VoterBlue else MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .height(2.5.dp)
                            .width(44.dp)
                            .background(if (isSelected) VoterNavy else Color.Transparent)
                    )
                }
            }
        }

        // Issues cards list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(currentIssues, key = { it.id }) { iss ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = iss.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Category and Status Badges
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Category Badge
                            BadgeItem(text = iss.cat, color = when (iss.cat) {
                                "Infrastructure" -> VoterBlue
                                "Education" -> VoterPurple
                                "Healthcare" -> VoterRed
                                "Employment" -> VoterGreen
                                "Energy" -> VoterOrange
                                else -> Color.Gray
                            })
                            // Priority Badge
                            BadgeItem(text = iss.priority, color = when (iss.priority) {
                                "High" -> VoterRed
                                "Medium" -> VoterOrange
                                else -> VoterBlue
                            })
                            // Status Badge
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        when (iss.status) {
                                            "Resolved" -> VoterGreenBgLight
                                            "In Progress" -> VoterBlueBgLight
                                            "Rejected" -> MaterialTheme.colorScheme.secondaryContainer
                                            else -> VoterYellowBgLight
                                        }
                                    )
                                    .padding(horizontal = 9.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = iss.status,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (iss.status) {
                                        "Resolved" -> VoterGreen
                                        "In Progress" -> VoterBlue
                                        "Rejected" -> Color.DarkGray
                                        else -> VoterYellow
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Meta details
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (iss.voterName.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f), modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(text = iss.voterName, fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                                }
                            }
                            if (iss.area.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f), modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(text = iss.area, fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f), modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(text = iss.date, fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                            }
                        }

                        if (iss.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = iss.description,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Actions Row
                        if (iss.status != "Resolved" && iss.status != "Rejected") {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(
                                    onClick = { onResolveIssue(iss) },
                                    colors = ButtonDefaults.buttonColors(containerColor = VoterGreen, contentColor = Color.White),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                                ) {
                                    Text("Resolve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { onRejectIssue(iss) },
                                    colors = ButtonDefaults.buttonColors(containerColor = VoterRed, contentColor = Color.White),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                                ) {
                                    Text("Reject", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            if (currentIssues.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(imageVector = Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(text = "No issues reported at this level", fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}

private data class LevelTabItem(val id: String, val label: String, val count: Int)

@Composable
private fun BadgeItem(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}


// ── TAB 4: MESSAGING TAB CONTENT ──
@Composable
private fun MessagingTabContent(
    votersCount: Int,
    campaigns: List<Campaign>,
    onSendCampaign: (name: String, chan: String, aud: String, msg: String) -> Unit
) {
    var campaignName by remember { mutableStateOf("") }
    var selectedChannel by remember { mutableStateOf("SMS") }
    var messageBody by remember { mutableStateOf("") }
    var expandedAudience by remember { mutableStateOf(false) }
    var selectedAudience by remember { mutableStateOf("All Voters ($votersCount)") }

    val charLimit = 160

    val templates = mapOf(
        "Choose template..." to "",
        "Eid Mubarak" to "{{name}} صاحب، آپ کو عید مبارک ہو! - Ali Ahmed MNA",
        "Voter Reminder" to "Dear {{name}}, your serial no. is {{serial}}. Vote on election day! - VoterHub",
        "Issue Update" to "Dear {{name}} from {{village}}, update on your issue is available. Call 0300-1234567."
    )
    var selectedTemplate by remember { mutableStateOf("Choose template...") }

    Column(modifier = Modifier.fillMaxSize()) {
        // Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Messaging Campaigns",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = VoterNavy
            )
        }

        // Main Messaging Scrollable
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // New Campaign Form Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "New Campaign", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        Spacer(modifier = Modifier.height(14.dp))

                        // Campaign Name
                        Text(text = "Campaign Name", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(5.dp))
                        OutlinedTextField(
                            value = campaignName,
                            onValueChange = { campaignName = it },
                            placeholder = { Text("e.g. Eid Mubarak 2026") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            maxLines = 1
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Channel Toggle
                        Text(text = "Channel", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(5.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .padding(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (selectedChannel == "SMS") MaterialTheme.colorScheme.surface else Color.Transparent)
                                    .clickable { selectedChannel = "SMS" }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(14.dp), tint = if (selectedChannel == "SMS") VoterNavy else Color.Gray)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("SMS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (selectedChannel == "SMS") VoterNavy else Color.Gray)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (selectedChannel == "WhatsApp") MaterialTheme.colorScheme.surface else Color.Transparent)
                                    .clickable { selectedChannel = "WhatsApp" }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.AutoMirrored.Filled.Comment, contentDescription = null, modifier = Modifier.size(14.dp), tint = if (selectedChannel == "WhatsApp") VoterGreen else Color.Gray)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (selectedChannel == "WhatsApp") VoterGreen else Color.Gray)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Audience Selection
                        Text(text = "Audience", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(5.dp))
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = selectedAudience,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Dropdown",
                                        modifier = Modifier.clickable { expandedAudience = true }
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )
                            DropdownMenu(expanded = expandedAudience, onDismissRequest = { expandedAudience = false }) {
                                listOf("All Voters ($votersCount)", "By Tags", "By Status", "Custom").forEach { opt ->
                                    DropdownMenuItem(text = { Text(opt) }, onClick = {
                                        selectedAudience = opt
                                        expandedAudience = false
                                    })
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Text Area & Placeholders
                        Text(text = "Message Body", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(5.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            listOf("{{name}}", "{{family}}", "{{village}}", "{{serial}}").forEach { ph ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(VoterBlueBgLight)
                                        .clickable { messageBody += " $ph" }
                                        .padding(horizontal = 11.dp, vertical = 5.dp)
                                ) {
                                    Text(text = ph, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D4ED8))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = messageBody,
                            onValueChange = { messageBody = it },
                            placeholder = { Text("Type your message...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            shape = RoundedCornerShape(8.dp),
                            maxLines = 5
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "160 char limit per SMS", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                            Text(
                                text = "${messageBody.length}/$charLimit",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (messageBody.length > charLimit) VoterRed else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Template Selector
                        Text(text = "Template", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(5.dp))
                        var expandedTemplate by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = selectedTemplate,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Dropdown",
                                        modifier = Modifier.clickable { expandedTemplate = true }
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )
                            DropdownMenu(expanded = expandedTemplate, onDismissRequest = { expandedTemplate = false }) {
                                templates.keys.forEach { tKey ->
                                    DropdownMenuItem(text = { Text(tKey) }, onClick = {
                                        selectedTemplate = tKey
                                        messageBody = templates[tKey] ?: ""
                                        expandedTemplate = false
                                    })
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Send Button
                        Button(
                            onClick = {
                                if (messageBody.isNotBlank()) {
                                    onSendCampaign(campaignName, selectedChannel, selectedAudience, messageBody)
                                    // Reset inputs
                                    campaignName = ""
                                    messageBody = ""
                                    selectedTemplate = "Choose template..."
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VoterAccent, contentColor = Color.White),
                            enabled = messageBody.isNotBlank()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Send, contentDescription = "Send")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Send Message")
                            }
                        }
                    }
                }
            }

            // Historical Campaigns Section
            item {
                Text(
                    text = "CAMPAIGN HISTORY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                )
            }

            items(campaigns, key = { it.id }) { camp ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (camp.channel == "SMS") VoterBlueBgLight else VoterGreenBgLight
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (camp.channel == "SMS") Icons.Default.Sms else Icons.AutoMirrored.Filled.Comment,
                                contentDescription = null,
                                tint = if (camp.channel == "SMS") VoterBlue else VoterGreen,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = camp.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                            Text(text = "${camp.audience} • ${camp.date}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (camp.status == "Delivered") VoterGreenBgLight else VoterRedBgLight
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = camp.status,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (camp.status == "Delivered") VoterGreen else VoterRed
                            )
                        }
                    }
                }
            }
        }
    }
}


// ── TAB 5: REPORTS TAB CONTENT ──
@Composable
private fun ReportsTabContent(
    voters: List<Voter>,
    triggerToast: (String, String) -> Unit
) {
    // Dynamic groupings calculation for high fidelity
    val totalVoters = voters.size
    val confirmedCount = voters.filter { it.status == "Confirmed" }.size
    val leadCount = voters.filter { it.status == "Lead" }.size
    val undecidedCount = voters.filter { it.status == "Undecided" }.size
    val opponentCount = voters.filter { it.status == "Opponent" }.size

    Column(modifier = Modifier.fillMaxSize()) {
        // Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Reports & Demographics",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = VoterNavy
            )
            IconButton(
                onClick = { triggerToast("Exporting reports to PDF...", "success") },
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Icon(imageVector = Icons.Default.Download, contentDescription = "Export report", tint = VoterNavyLight)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(text = "VOTER STATUS DISTRIBUTION", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), letterSpacing = 0.8.sp)

            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                ReportStatCard(icon = Icons.Default.CheckCircle, color = VoterGreen, value = confirmedCount.toString(), label = "Confirmed Voters", total = totalVoters)
                ReportStatCard(icon = Icons.Default.TrackChanges, color = VoterBlue, value = leadCount.toString(), label = "Lead Voters", total = totalVoters)
                ReportStatCard(icon = Icons.Default.Help, color = VoterYellow, value = undecidedCount.toString(), label = "Undecided Voters", total = totalVoters)
                ReportStatCard(icon = Icons.Default.Cancel, color = VoterRed, value = opponentCount.toString(), label = "Opponent Voters", total = totalVoters)
            }

            Text(text = "ACTIVE OPPORTUNITIES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), letterSpacing = 0.8.sp, modifier = Modifier.padding(top = 10.dp))

            // PM Solar panel scheme mockup card
            val matchedSolar = voters.filter { it.getTagsList().contains("Need Transport") || it.getTagsList().contains("First Time") }.size
            OpportunityCard(
                category = "Energy",
                status = "Active",
                badgeColor = VoterYellow,
                title = "PM Solar Panel Scheme",
                amount = "PKR 500,000",
                matchedCount = matchedSolar,
                percent = 32
            )

            // Village road project mockup card
            val matchedRoad = voters.filter { it.village == "Village A" || it.village == "Village C" }.size
            OpportunityCard(
                category = "Infrastructure",
                status = "Active",
                badgeColor = VoterBlue,
                title = "Village Road Project 2026",
                amount = "PKR 2,000,000",
                matchedCount = matchedRoad,
                percent = 45
            )
        }
    }
}

@Composable
private fun ReportStatCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    value: String,
    label: String,
    total: Int
) {
    val progress = if (total > 0) value.toFloat() / total.toFloat() else 0f
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
                        Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    }
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = color,
                    trackColor = MaterialTheme.colorScheme.secondaryContainer
                )
            }
        }
    }
}

@Composable
private fun OpportunityCard(
    category: String,
    status: String,
    badgeColor: Color,
    title: String,
    amount: String,
    matchedCount: Int,
    percent: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                BadgeItem(text = category, color = badgeColor)
                BadgeItem(text = status, color = VoterGreen)
            }
            Spacer(modifier = Modifier.height(7.dp))
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(3.dp))
            Text(text = amount, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = VoterGreen)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Group, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "$matchedCount matched", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), fontWeight = FontWeight.SemiBold)
                }
                Text(text = "$percent%", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(5.dp))
            LinearProgressIndicator(
                progress = percent.toFloat() / 100f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = VoterNavy,
                trackColor = MaterialTheme.colorScheme.secondaryContainer
            )
        }
    }
}


// ── TAB 6: SETTINGS TAB CONTENT ──
@Composable
private fun SettingsTabContent(
    settings: com.example.data.AppSetting,
    onToggleDarkMode: () -> Unit,
    onLogout: () -> Unit,
    onUpdateGateway: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Settings",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = VoterNavy
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Profile Card Header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.linearGradient(listOf(VoterNavy, VoterNavyLight))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "AA", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Ali Ahmed MNA", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    Text(text = "NA-123 Lahore Central", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                }
            }

            // Section 1: Account
            SettingsSectionHeader("Account")
            SettingsListItem(icon = Icons.Default.Person, iconBg = VoterBlueBgLight, iconTint = VoterBlue, label = "Profile Info", sub = "Name, phone, constituency")
            SettingsListItem(icon = Icons.Default.Notifications, iconBg = VoterYellowBgLight, iconTint = VoterYellow, label = "Notifications", sub = "SMS, push alerts")
            SettingsListItem(icon = Icons.Default.Shield, iconBg = VoterGreenBgLight, iconTint = VoterGreen, label = "Security", sub = "PIN, biometrics")

            // Section 2: App Preferences
            SettingsSectionHeader("App")
            SettingsToggleItem(
                icon = Icons.Default.DarkMode,
                iconBg = VoterPurpleBgLight,
                iconTint = VoterPurple,
                label = "Dark Mode",
                sub = "Easier on the eyes",
                checked = settings.isDarkMode,
                onCheckedChange = { onToggleDarkMode() }
            )
            SettingsListItem(icon = Icons.Default.Language, iconBg = VoterOrangeBgLight, iconTint = VoterOrange, label = "Language", sub = settings.language)

            // SMS Gateway Configuration Selector
            var expGateway by remember { mutableStateOf(false) }
            Box(modifier = Modifier.fillMaxWidth()) {
                SettingsListItem(
                    icon = Icons.Default.Sms,
                    iconBg = VoterBlueBgLight,
                    iconTint = VoterBlue,
                    label = "SMS Gateway",
                    sub = settings.smsGateway,
                    onClick = { expGateway = true }
                )
                DropdownMenu(expanded = expGateway, onDismissRequest = { expGateway = false }) {
                    listOf("Telenor Bulk SMS", "Jazz Bulk SMS", "Zong Bulk SMS", "Twilio Gateway").forEach { gw ->
                        DropdownMenuItem(text = { Text(gw) }, onClick = {
                            onUpdateGateway(gw)
                            expGateway = false
                        })
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Logout Button
            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VoterRed, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Exit")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sign Out", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingsSectionHeader(text: String) {
    Text(
        text = text.uppercase(),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
        letterSpacing = 0.8.sp,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun SettingsListItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBg: Color,
    iconTint: Color,
    label: String,
    sub: String,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(15.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text(text = sub, fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
        }
        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f), modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun SettingsToggleItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBg: Color,
    iconTint: Color,
    label: String,
    sub: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(15.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text(text = sub, fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = VoterAccent,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = MaterialTheme.colorScheme.secondaryContainer
            )
        )
    }
}


// ── COMPOSE COMMON RENDERING PARTS ──
@Composable
private fun StatusBadge(status: String) {
    val isSelected = true
    val badgeColor = when (status) {
        "Lead" -> VoterBlueBgLight
        "Confirmed" -> VoterGreenBgLight
        "Opponent" -> VoterRedBgLight
        "Undecided" -> VoterYellowBgLight
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    val textColor = when (status) {
        "Lead" -> Color(0xFF1D4ED8)
        "Confirmed" -> Color(0xFF065F46)
        "Opponent" -> Color(0xFF991B1B)
        "Undecided" -> Color(0xFF92400E)
        else -> Color.DarkGray
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(badgeColor)
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(
            text = status,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

private fun initials(name: String): String {
    val words = name.split(" ").filter { it.isNotBlank() }
    if (words.isEmpty()) return ""
    if (words.size == 1) return words[0].take(2).uppercase()
    return (words[0].take(1) + words[1].take(1)).uppercase()
}
