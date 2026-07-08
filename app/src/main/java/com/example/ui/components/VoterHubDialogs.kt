package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.Voter
import com.example.ui.theme.*

// ── ADD VOTER DIALOG ──
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddVoterDialog(
    onDismiss: () -> Unit,
    onSave: (
        family: String,
        name: String,
        village: String,
        cnic: String,
        phone: String,
        status: String,
        tags: List<String>,
        serial: String
    ) -> Unit
) {
    var family by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var fatherName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("Village A") }
    var ucWard by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var cnic by remember { mutableStateOf("") }
    var serialNo by remember { mutableStateOf("") }
    var rollNo by remember { mutableStateOf("") }
    var pollingStation by remember { mutableStateOf("") }
    var voterStatus by remember { mutableStateOf("Lead") }

    val statusOptions = listOf("Lead", "Confirmed", "Opponent", "Undecided", "Not Reachable")

    val availableTags = listOf(
        "VIP", "Influencer", "Swing Voter", "First Time",
        "Need Transport", "Student", "Elderly", "Business"
    )
    val selectedTags = remember { mutableStateListOf<String>() }

    var demandCategory by remember { mutableStateOf("Infrastructure") }
    var demandPriority by remember { mutableStateOf("High") }
    var demandDesc by remember { mutableStateOf("") }

    val categories = listOf("Infrastructure", "Education", "Healthcare", "Employment", "Energy", "Water", "Security", "Other")
    val priorities = listOf("High", "Medium", "Low")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VoterNavy)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Register Voter",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    // 1. Personal Information Section
                    SectionHeader(icon = Icons.Default.Person, title = "Personal Information", color = VoterBlue)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = family,
                            onValueChange = { family = it },
                            label = { Text("Family Name *") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name *") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = fatherName,
                        onValueChange = { fatherName = it },
                        label = { Text("Father's Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2. Contact Details Section
                    SectionHeader(icon = Icons.Default.Phone, title = "Contact Details", color = VoterGreen)
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Mobile Number") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = whatsapp,
                        onValueChange = { whatsapp = it },
                        label = { Text("WhatsApp Number") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3. Location Section
                    SectionHeader(icon = Icons.Default.Map, title = "Location", color = VoterAccent)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Simple custom dropdown or picker
                        Box(modifier = Modifier.weight(1f)) {
                            var expanded by remember { mutableStateOf(false) }
                            OutlinedTextField(
                                value = village,
                                onValueChange = {},
                                label = { Text("Village *") },
                                readOnly = true,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Expand",
                                        modifier = Modifier.clickable { expanded = true }
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )
                            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                listOf("Village A", "Village B", "Village C", "Village D").forEach { v ->
                                    DropdownMenuItem(
                                        text = { Text(v) },
                                        onClick = {
                                            village = v
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = ucWard,
                            onValueChange = { ucWard = it },
                            label = { Text("UC / Ward") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Full Address") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        maxLines = 2
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 4. ID & Electoral Info Section
                    SectionHeader(icon = Icons.Default.Badge, title = "ID & Electoral Info", color = VoterPurple)
                    OutlinedTextField(
                        value = cnic,
                        onValueChange = { cnic = it },
                        label = { Text("CNIC (Format: 42101-1234567-8)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = serialNo,
                            onValueChange = { serialNo = it },
                            label = { Text("Serial No.") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = rollNo,
                            onValueChange = { rollNo = it },
                            label = { Text("Roll No.") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pollingStation,
                        onValueChange = { pollingStation = it },
                        label = { Text("Polling Station") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 5. Status & Tags Section
                    SectionHeader(icon = Icons.Default.Label, title = "Status & Tags", color = Color(0xFF0D9488))
                    Text(text = "Voter Status", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        statusOptions.forEach { opt ->
                            val isSelected = voterStatus == opt
                            val badgeColor = when (opt) {
                                "Lead" -> if (isSelected) VoterBlue else VoterBlue.copy(alpha = 0.1f)
                                "Confirmed" -> if (isSelected) VoterGreen else VoterGreen.copy(alpha = 0.1f)
                                "Opponent" -> if (isSelected) VoterRed else VoterRed.copy(alpha = 0.1f)
                                "Undecided" -> if (isSelected) VoterYellow else VoterYellow.copy(alpha = 0.1f)
                                else -> if (isSelected) Color.Gray else Color.Gray.copy(alpha = 0.1f)
                            }
                            val textColor = if (isSelected) Color.White else when (opt) {
                                "Lead" -> Color(0xFF1D4ED8)
                                "Confirmed" -> Color(0xFF065F46)
                                "Opponent" -> Color(0xFF991B1B)
                                "Undecided" -> Color(0xFF92400E)
                                else -> Color.DarkGray
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(badgeColor)
                                    .clickable { voterStatus = opt }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = opt,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Tags", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availableTags.forEach { tag ->
                            val isSelected = selectedTags.contains(tag)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelected) VoterNavy else MaterialTheme.colorScheme.secondaryContainer)
                                    .clickable {
                                        if (isSelected) selectedTags.remove(tag) else selectedTags.add(tag)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = tag,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 6. Demands/Issues Section
                    SectionHeader(icon = Icons.Default.Flag, title = "Demands / Issues", color = VoterRed)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(modifier = Modifier.weight(1f)) {
                                    var expCat by remember { mutableStateOf(false) }
                                    OutlinedTextField(
                                        value = demandCategory,
                                        onValueChange = {},
                                        label = { Text("Category") },
                                        readOnly = true,
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.ArrowDropDown,
                                                contentDescription = "Expand",
                                                modifier = Modifier.clickable { expCat = true }
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    DropdownMenu(expanded = expCat, onDismissRequest = { expCat = false }) {
                                        categories.forEach { c ->
                                            DropdownMenuItem(text = { Text(c) }, onClick = {
                                                demandCategory = c
                                                expCat = false
                                            })
                                        }
                                    }
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    var expPri by remember { mutableStateOf(false) }
                                    OutlinedTextField(
                                        value = demandPriority,
                                        onValueChange = {},
                                        label = { Text("Priority") },
                                        readOnly = true,
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.ArrowDropDown,
                                                contentDescription = "Expand",
                                                modifier = Modifier.clickable { expPri = true }
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    DropdownMenu(expanded = expPri, onDismissRequest = { expPri = false }) {
                                        priorities.forEach { p ->
                                            DropdownMenuItem(text = { Text(p) }, onClick = {
                                                demandPriority = p
                                                expPri = false
                                            })
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = demandDesc,
                                onValueChange = { demandDesc = it },
                                label = { Text("Issue Description") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                placeholder = { Text("Describe the voter's concern...") }
                            )
                        }
                    }
                }

                // Footer Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onSave(
                                    family,
                                    name,
                                    village,
                                    cnic,
                                    phone,
                                    voterStatus,
                                    selectedTags.toList(),
                                    serialNo
                                )
                                onDismiss()
                            }
                        },
                        modifier = Modifier.weight(2f),
                        colors = ButtonDefaults.buttonColors(containerColor = VoterAccent, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Save, contentDescription = "Save")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Voter")
                        }
                    }
                }
            }
        }
    }
}

// ── ADD ISSUE DIALOG ──
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddIssueDialog(
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        level: String,
        cat: String,
        priority: String,
        status: String,
        area: String,
        voterName: String,
        description: String
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("uc") }
    var category by remember { mutableStateOf("Infrastructure") }
    var priority by remember { mutableStateOf("High") }
    var description by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var voterName by remember { mutableStateOf("") }

    val levels = listOf(
        LevelOpt("uc", "🏛️\nUC", "UC-level: Union Council drainage, local roads, parks"),
        LevelOpt("district", "🏙️\nDistrict", "District-level: Highways, hospitals, large infrastructure"),
        LevelOpt("village", "🌾\nVillage", "Village-level: Tube wells, local paths, sub-schools"),
        LevelOpt("town", "🏘️\nTown", "Town-level: Encroachments, municipal markets, committee affairs"),
        LevelOpt("person", "👤\nPersonal", "Personal: Linked to a voter (jobs, medical aid, custom requests)")
    )

    val categories = listOf("Infrastructure", "Education", "Healthcare", "Employment", "Energy", "Water", "Security", "Other")
    val priorities = listOf("High", "Medium", "Low")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VoterNavy)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Report an Issue",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    // Level Selector
                    Text(text = "Issue Level", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        levels.forEach { item ->
                            val isSelected = level == item.id
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) VoterNavy else MaterialTheme.colorScheme.secondaryContainer)
                                    .clickable { level = item.id }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = item.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    val helpText = levels.find { it.id == level }?.help ?: ""
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(VoterBlue.copy(alpha = 0.12f))
                            .padding(10.dp)
                    ) {
                        Text(text = helpText, fontSize = 11.sp, color = VoterBlue, fontWeight = FontWeight.Medium)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Title
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title / Summary *") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        placeholder = { Text("Brief title of the issue") }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Description
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        placeholder = { Text("Describe the issue in detail...") },
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Category and Priority dropdowns
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            var expCat by remember { mutableStateOf(false) }
                            OutlinedTextField(
                                value = category,
                                onValueChange = {},
                                label = { Text("Category") },
                                readOnly = true,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Expand",
                                        modifier = Modifier.clickable { expCat = true }
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )
                            DropdownMenu(expanded = expCat, onDismissRequest = { expCat = false }) {
                                categories.forEach { c ->
                                    DropdownMenuItem(text = { Text(c) }, onClick = {
                                        category = c
                                        expCat = false
                                    })
                                }
                            }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            var expPri by remember { mutableStateOf(false) }
                            OutlinedTextField(
                                value = priority,
                                onValueChange = {},
                                label = { Text("Priority") },
                                readOnly = true,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Expand",
                                        modifier = Modifier.clickable { expPri = true }
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )
                            DropdownMenu(expanded = expPri, onDismissRequest = { expPri = false }) {
                                priorities.forEach { p ->
                                    DropdownMenuItem(text = { Text(p) }, onClick = {
                                        priority = p
                                        expPri = false
                                    })
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (level == "person") {
                        OutlinedTextField(
                            value = voterName,
                            onValueChange = { voterName = it },
                            label = { Text("Link to Voter Name *") },
                            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            placeholder = { Text("E.g. Muhammad Ali") }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    OutlinedTextField(
                        value = area,
                        onValueChange = { area = it },
                        label = { Text("Location / Area") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        placeholder = { Text("Mohalla, street or area name") }
                    )
                }

                // Footer Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(
                                    title,
                                    level,
                                    category,
                                    priority,
                                    "Pending",
                                    area,
                                    voterName,
                                    description
                                )
                                onDismiss()
                            }
                        },
                        modifier = Modifier.weight(2f),
                        colors = ButtonDefaults.buttonColors(containerColor = VoterAccent, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Flag, contentDescription = "Submit")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Submit Issue")
                        }
                    }
                }
            }
        }
    }
}

private data class LevelOpt(val id: String, val label: String, val help: String)


// ── BULK TOKEN PRINT DIALOG ──
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BulkTokenPrintDialog(
    voters: List<Voter>,
    onDismiss: () -> Unit,
    onPrintSelected: (Set<Int>) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedVillage by remember { mutableStateOf("") }
    val selectedVotersSet = remember { mutableStateListOf<Int>() }

    val filteredVoters = voters.filter { voter ->
        val matchesSearch = searchQuery.isBlank() ||
                voter.name.contains(searchQuery, ignoreCase = true) ||
                voter.serial.contains(searchQuery, ignoreCase = true) ||
                voter.cnic.contains(searchQuery, ignoreCase = true)

        val matchesVillage = selectedVillage.isBlank() || voter.village == selectedVillage

        matchesSearch && matchesVillage
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VoterNavy)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Bulk Token Printing",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }

                // Controls & Selections
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${selectedVotersSet.size} of ${filteredVoters.size} selected",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = {
                                filteredVoters.forEach {
                                    if (!selectedVotersSet.contains(it.id)) selectedVotersSet.add(it.id)
                                }
                            }) {
                                Text("Select All", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = { selectedVotersSet.clear() }) {
                                Text("Clear", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Search bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Filter voters...") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Village Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("", "Village A", "Village B", "Village C", "Village D").forEach { vName ->
                            val isSelected = selectedVillage == vName
                            val label = if (vName.isEmpty()) "All" else vName
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelected) VoterNavy else MaterialTheme.colorScheme.secondaryContainer)
                                    .clickable { selectedVillage = vName }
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

                // Voter List with Checkboxes
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredVoters, key = { it.id }) { voter ->
                        val isChecked = selectedVotersSet.contains(voter.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isChecked) VoterBlue.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface)
                                .clickable {
                                    if (isChecked) selectedVotersSet.remove(voter.id) else selectedVotersSet.add(voter.id)
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    if (checked == true) {
                                        if (!selectedVotersSet.contains(voter.id)) selectedVotersSet.add(voter.id)
                                    } else {
                                        selectedVotersSet.remove(voter.id)
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            // Avatar Circle
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(VoterNavy),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials(voter.name),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = voter.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "${voter.serial} • ${voter.village}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }

                    if (filteredVoters.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Not Found",
                                        modifier = Modifier.size(40.dp),
                                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "No matching voters found",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            if (selectedVotersSet.isNotEmpty()) {
                                onPrintSelected(selectedVotersSet.toSet())
                            }
                        },
                        modifier = Modifier.weight(2.dp.value),
                        colors = ButtonDefaults.buttonColors(containerColor = VoterAccent, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        enabled = selectedVotersSet.isNotEmpty()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Print, contentDescription = "Print")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Print Selected (${selectedVotersSet.size})")
                        }
                    }
                }
            }
        }
    }
}


// ── SHARED COMPOSABLE HELPERS ──
@Composable
private fun SectionHeader(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = VoterNavyLight
        )
    }
}

private fun initials(name: String): String {
    val words = name.split(" ").filter { it.isNotBlank() }
    if (words.isEmpty()) return ""
    if (words.size == 1) return words[0].take(2).uppercase()
    return (words[0].take(1) + words[1].take(1)).uppercase()
}

// Custom flow row layout helper
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    // A simplified wrapping row layout
    Box(modifier = modifier) {
        androidx.compose.ui.layout.Layout(content = content) { measurables, constraints ->
            val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0)) }
            val layoutWidth = constraints.maxWidth
            var currentX = 0
            var currentY = 0
            var maxRowHeight = 0
            val positionList = mutableListOf<Pair<Int, Int>>()

            placeables.forEach { placeable ->
                if (currentX + placeable.width > layoutWidth) {
                    currentX = 0
                    currentY += maxRowHeight + verticalArrangement.let { 6.dp.roundToPx() }
                    maxRowHeight = 0
                }
                positionList.add(Pair(currentX, currentY))
                maxRowHeight = maxOf(maxRowHeight, placeable.height)
                currentX += placeable.width + horizontalArrangement.let { 6.dp.roundToPx() }
            }

            layout(layoutWidth, currentY + maxRowHeight) {
                placeables.forEachIndexed { index, placeable ->
                    val (x, y) = positionList[index]
                    placeable.placeRelative(x, y)
                }
            }
        }
    }
}
