package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CommsLog
import com.example.data.Issue
import com.example.data.Voter
import com.example.ui.VoterHubViewModel
import com.example.ui.components.AddIssueDialog
import com.example.ui.components.AddVoterDialog
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoterProfileScreen(
    voterId: Int,
    viewModel: VoterHubViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToToken: (Int) -> Unit
) {
    val voters by viewModel.voters.collectAsState()
    val voter = voters.find { it.id == voterId }

    if (voter == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Voter not found", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Button(onClick = onNavigateBack) { Text("Go Back") }
            }
        }
        return
    }

    val issues by viewModel.issues.collectAsState()
    // Find issues linked to this voter's name
    val voterIssues = issues.filter { it.voterName.equals(voter.name, ignoreCase = true) }

    val commsLogs by viewModel.getCommsLogsForVoter(voterId).collectAsState(initial = emptyList())

    var selectedTab by remember { mutableStateOf("issues") }

    var showEditVoterDialog by remember { mutableStateOf(false) }
    var showAddIssueDialog by remember { mutableStateOf(false) }

    var toastMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            kotlinx.coroutines.delay(2500)
            toastMessage = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Voter Profile", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigateToToken(voterId) }) {
                        Icon(imageVector = Icons.Default.Print, contentDescription = "Print Token", tint = Color.White)
                    }
                    IconButton(onClick = { showEditVoterDialog = true }) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Voter", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = VoterNavy)
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Profile Hero Header Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(VoterNavy, VoterNavyLight)
                            )
                        )
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.18f))
                            .border(2.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials(voter.name),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = voter.name,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = voter.family,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Status Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                when (voter.status) {
                                    "Lead" -> VoterBlueBgLight
                                    "Confirmed" -> VoterGreenBgLight
                                    "Opponent" -> VoterRedBgLight
                                    "Undecided" -> VoterYellowBgLight
                                    else -> Color.LightGray
                                }
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = voter.status,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (voter.status) {
                                "Lead" -> Color(0xFF1D4ED8)
                                "Confirmed" -> Color(0xFF065F46)
                                "Opponent" -> Color(0xFF991B1B)
                                "Undecided" -> Color(0xFF92400E)
                                else -> Color.DarkGray
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Tags row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        voter.getTagsList().forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                                    .padding(horizontal = 9.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = tag,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Metadata Grid (2x2 background table look)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.outline)
                ) {
                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        GridCell(modifier = Modifier.weight(1f), label = "Village", value = voter.village)
                        Spacer(modifier = Modifier.width(1.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outline))
                        GridCell(modifier = Modifier.weight(1f), label = "Phone", value = voter.phone)
                    }
                    Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(MaterialTheme.colorScheme.outline))
                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        GridCell(modifier = Modifier.weight(1f), label = "CNIC", value = voter.cnic.take(5) + "-···-" + voter.cnic.takeLast(1))
                        Spacer(modifier = Modifier.width(1.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outline))
                        GridCell(modifier = Modifier.weight(1f), label = "Serial No.", value = voter.serial)
                    }
                    Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(MaterialTheme.colorScheme.outline))
                    Box(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(12.dp)) {
                        Column {
                            Text(text = "POLLING STATION", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), letterSpacing = 0.5.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "Govt. Primary School, Village A, Sector 3", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                }

                // Tabs: Issues vs Comms Log
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    TabHeader(modifier = Modifier.weight(1f), label = "Issues (${voterIssues.size})", active = selectedTab == "issues", onClick = { selectedTab = "issues" })
                    TabHeader(modifier = Modifier.weight(1f), label = "Comms Log (${commsLogs.size})", active = selectedTab == "comms", onClick = { selectedTab = "comms" })
                }

                // Tab panes
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    if (selectedTab == "issues") {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Button(
                                    onClick = { showAddIssueDialog = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = VoterAccent, contentColor = Color.White),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Report Issue", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }

                            items(voterIssues, key = { it.id }) { iss ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                    shape = RoundedCornerShape(24.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(text = iss.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(20.dp))
                                                    .background(VoterRedBgLight)
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(text = iss.priority, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = VoterRed)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(20.dp))
                                                    .background(VoterBlueBgLight)
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(text = iss.cat, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = VoterBlue)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(20.dp))
                                                    .background(if (iss.status == "Resolved") VoterGreenBgLight else VoterYellowBgLight)
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = iss.status,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (iss.status == "Resolved") VoterGreen else VoterYellow
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (voterIssues.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 40.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = "No issues reported by this voter", fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    } else {
                        // Timeline of Comms Logs
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(commsLogs, key = { it.id }) { log ->
                                CommsLogTimelineItem(log)
                            }

                            if (commsLogs.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 40.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = "No communication history logs", fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Floating Toast notification
            toastMessage?.let { msg ->
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onBackground)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = VoterGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = msg, color = MaterialTheme.colorScheme.background, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Dialog overlay renderings
            if (showEditVoterDialog) {
                AddVoterDialog(
                    onDismiss = { showEditVoterDialog = false },
                    onSave = { family, name, village, cnic, phone, status, tags, serial ->
                        viewModel.updateVoter(
                            voter.copy(
                                family = family.ifBlank { voter.family },
                                name = name.ifBlank { voter.name },
                                village = village,
                                cnic = cnic,
                                phone = phone,
                                status = status,
                                tags = tags.joinToString(","),
                                serial = serial.ifBlank { voter.serial }
                            )
                        )
                        toastMessage = "Voter updated successfully!"
                    }
                )
            }

            if (showAddIssueDialog) {
                AddIssueDialog(
                    onDismiss = { showAddIssueDialog = false },
                    onSave = { title, level, cat, priority, status, area, _, desc ->
                        viewModel.addIssue(title, level, cat, priority, status, area, voter.name, desc)
                        // Log a follow-up action
                        viewModel.addCommsLog(voterId, "Phone", "Reported Issue: $title", "Added to records")
                        toastMessage = "Issue reported and linked successfully!"
                    }
                )
            }
        }
    }
}

@Composable
private fun GridCell(modifier: Modifier = Modifier, label: String, value: String) {
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp)
    ) {
        Column {
            Text(text = label.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), letterSpacing = 0.5.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun TabHeader(modifier: Modifier = Modifier, label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (active) VoterNavy else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .height(2.5.dp)
                    .width(44.dp)
                    .background(if (active) VoterNavy else Color.Transparent)
            )
        }
    }
}

@Composable
private fun CommsLogTimelineItem(log: CommsLog) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // Icon circular dot
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    when (log.type) {
                        "SMS" -> VoterBlueBgLight
                        "WhatsApp" -> VoterGreenBgLight
                        else -> VoterYellowBgLight
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when (log.type) {
                    "SMS" -> Icons.Default.Sms
                    "WhatsApp" -> Icons.Default.ChatBubble
                    else -> Icons.Default.Phone
                },
                contentDescription = null,
                tint = when (log.type) {
                    "SMS" -> VoterBlue
                    "WhatsApp" -> VoterGreen
                    else -> VoterYellow
                },
                modifier = Modifier.size(14.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = log.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text(text = log.sub, fontSize = 10.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(3.dp))
            Text(text = log.dateTime, fontSize = 10.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f), fontWeight = FontWeight.Bold)
        }
    }
}

private fun initials(name: String): String {
    val words = name.split(" ").filter { it.isNotBlank() }
    if (words.isEmpty()) return ""
    if (words.size == 1) return words[0].take(2).uppercase()
    return (words[0].take(1) + words[1].take(1)).uppercase()
}
