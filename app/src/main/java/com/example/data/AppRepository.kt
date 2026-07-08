package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class AppRepository(private val appDao: AppDao) {
    val allVoters: Flow<List<Voter>> = appDao.getAllVoters()
    val allIssues: Flow<List<Issue>> = appDao.getAllIssues()
    val allCampaigns: Flow<List<Campaign>> = appDao.getAllCampaigns()
    val appSettings: Flow<AppSetting?> = appDao.getSettings()

    fun getVoterById(id: Int): Flow<Voter?> = appDao.getVoterById(id)
    fun getCommsLogsForVoter(voterId: Int): Flow<List<CommsLog>> = appDao.getCommsLogsForVoter(voterId)

    suspend fun insertVoter(voter: Voter): Long = appDao.insertVoter(voter)
    suspend fun updateVoter(voter: Voter) = appDao.updateVoter(voter)
    suspend fun deleteVoter(voter: Voter) = appDao.deleteVoter(voter)

    suspend fun insertIssue(issue: Issue): Long = appDao.insertIssue(issue)
    suspend fun updateIssue(issue: Issue) = appDao.updateIssue(issue)
    suspend fun deleteIssue(issue: Issue) = appDao.deleteIssue(issue)

    suspend fun insertCommsLog(log: CommsLog): Long = appDao.insertCommsLog(log)
    suspend fun insertCampaign(campaign: Campaign): Long = appDao.insertCampaign(campaign)
    suspend fun updateSettings(settings: AppSetting) = appDao.insertSettings(settings)

    suspend fun seedDatabaseIfEmpty() {
        val existingVoters = allVoters.firstOrNull() ?: emptyList()
        if (existingVoters.isNotEmpty()) {
            return // Database already has data
        }

        // Seed settings
        appDao.insertSettings(AppSetting(id = 1, isDarkMode = false))

        // Seed voters
        val voters = listOf(
            Voter(family = "Malik Family", name = "Muhammad Ali", village = "Village A", cnic = "42101-1234567-8", phone = "0300-1234567", status = "Lead", tags = "VIP,Influencer", serial = "A-0042"),
            Voter(family = "Khan Family", name = "Ahmed Khan", village = "Village B", cnic = "42101-2345678-9", phone = "0301-2345678", status = "Confirmed", tags = "Swing Voter", serial = "B-0017"),
            Voter(family = "Malik Family", name = "Fatima Bibi", village = "Village A", cnic = "42101-3456789-0", phone = "0302-3456789", status = "Lead", tags = "First Time", serial = "A-0043"),
            Voter(family = "Raza Family", name = "Usman Raza", village = "Village C", cnic = "42101-4567890-1", phone = "0303-4567890", status = "Opponent", tags = "Business Owner", serial = "C-0028"),
            Voter(family = "Malik Family", name = "Zainab Ali", village = "Village A", cnic = "42101-5678901-2", phone = "0304-5678901", status = "Undecided", tags = "Need Transport", serial = "A-0051"),
            Voter(family = "Ahmed Family", name = "Ali Ahmed", village = "Village B", cnic = "42101-6789012-3", phone = "0305-6789012", status = "Confirmed", tags = "VIP,Influencer", serial = "B-0022"),
            Voter(family = "Khan Family", name = "Sara Khan", village = "Village D", cnic = "42101-7890123-4", phone = "0306-7890123", status = "Lead", tags = "Student", serial = "D-0009"),
            Voter(family = "Hussain Family", name = "Imran Hussain", village = "Village C", cnic = "42101-8901234-5", phone = "0307-8901234", status = "Not Reachable", tags = "Elderly", serial = "C-0034"),
            Voter(family = "Noor Family", name = "Ayesha Noor", village = "Village A", cnic = "42101-9012345-6", phone = "0308-9012345", status = "Confirmed", tags = "Swing Voter", serial = "A-0060"),
            Voter(family = "Ahmed Family", name = "Bilal Ahmed", village = "Village B", cnic = "42101-0123456-7", phone = "0309-0123456", status = "Lead", tags = "VIP", serial = "B-0031")
        )

        val insertedIds = mutableMapOf<String, Int>()
        for (v in voters) {
            val id = appDao.insertVoter(v)
            insertedIds[v.name] = id.toInt()
        }

        // Seed issues
        val issues = listOf(
            // UC Level
            Issue(title = "Main bazaar drainage overflow", level = "uc", cat = "Infrastructure", priority = "High", status = "Pending", area = "UC-12 Market Area", voterName = "", date = "3 Apr 2026"),
            Issue(title = "Street lights non-functional on main road", level = "uc", cat = "Infrastructure", priority = "Medium", status = "In Progress", area = "UC-12 Block C", voterName = "", date = "15 Mar 2026"),
            Issue(title = "UC office staff unresponsive", level = "uc", cat = "Other", priority = "Low", status = "Pending", area = "UC-12 Office", voterName = "", date = "20 Feb 2026"),
            Issue(title = "Public park requires urgent repair", level = "uc", cat = "Infrastructure", priority = "Medium", status = "Resolved", area = "UC-12 Park", voterName = "", date = "10 Jan 2026"),
            Issue(title = "Waste collection schedule disrupted", level = "uc", cat = "Infrastructure", priority = "High", status = "Pending", area = "UC-12 All Sectors", voterName = "", date = "1 Apr 2026"),
            // District Level
            Issue(title = "District hospital lacks ambulances", level = "district", cat = "Healthcare", priority = "High", status = "Pending", area = "DHQ Hospital", voterName = "", date = "20 Mar 2026"),
            Issue(title = "Main highway potholes – safety hazard", level = "district", cat = "Infrastructure", priority = "High", status = "In Progress", area = "GT Road near Chowk", voterName = "", date = "5 Feb 2026"),
            Issue(title = "District school board slow approvals", level = "district", cat = "Education", priority = "Medium", status = "Pending", area = "District HQ", voterName = "", date = "12 Jan 2026"),
            // Village Level
            Issue(title = "Tube well broken – no water supply", level = "village", cat = "Water", priority = "High", status = "Pending", area = "Village A, Sector 3", voterName = "", date = "2 Apr 2026"),
            Issue(title = "Village school needs boundary wall", level = "village", cat = "Education", priority = "Medium", status = "In Progress", area = "Village B School", voterName = "", date = "18 Feb 2026"),
            Issue(title = "No street lights in old quarter", level = "village", cat = "Infrastructure", priority = "Medium", status = "Pending", area = "Village C Old Quarter", voterName = "", date = "7 Mar 2026"),
            Issue(title = "Gas supply interrupted for 2 weeks", level = "village", cat = "Energy", priority = "High", status = "Pending", area = "Village D", voterName = "", date = "1 Apr 2026"),
            // Town Level
            Issue(title = "Town committee ignoring complaints", level = "town", cat = "Other", priority = "Medium", status = "Pending", area = "Town Office", voterName = "", date = "14 Feb 2026"),
            Issue(title = "Commercial area encroachment on road", level = "town", cat = "Infrastructure", priority = "High", status = "In Progress", area = "Main Market Road", voterName = "", date = "22 Mar 2026"),
            // Personal
            Issue(title = "Road repair in Mohalla Nawan", level = "person", cat = "Infrastructure", priority = "High", status = "Pending", area = "Village A", voterName = "Muhammad Ali", date = "12 Jan 2026"),
            Issue(title = "Solar panels for home", level = "person", cat = "Energy", priority = "Low", status = "Resolved", area = "Village B", voterName = "Ahmed Khan", date = "10 Dec 2025"),
            Issue(title = "School admission for daughter", level = "person", cat = "Education", priority = "Medium", status = "In Progress", area = "Village A", voterName = "Fatima Bibi", date = "5 Feb 2026"),
            Issue(title = "Water supply issue", level = "person", cat = "Water", priority = "High", status = "Pending", area = "Village C", voterName = "Usman Raza", date = "20 Jan 2026"),
            Issue(title = "Job opportunity for son", level = "person", cat = "Employment", priority = "Medium", status = "Pending", area = "Village A", voterName = "Zainab Ali", date = "08 Feb 2026"),
            Issue(title = "Street light repair", level = "person", cat = "Infrastructure", priority = "Low", status = "Resolved", area = "Village B", voterName = "Ali Ahmed", date = "15 Nov 2025"),
            Issue(title = "Medical aid needed", level = "person", cat = "Healthcare", priority = "High", status = "Pending", area = "Village D", voterName = "Sara Khan", date = "3 Mar 2026"),
            Issue(title = "Road construction", level = "person", cat = "Infrastructure", priority = "High", status = "Pending", area = "Village C", voterName = "Imran Hussain", date = "20 Mar 2026")
        )

        for (iss in issues) {
            appDao.insertIssue(iss)
        }

        // Seed comms log for Muhammad Ali (voterId = 1 or the actual inserted ID)
        val aliId = insertedIds["Muhammad Ali"] ?: 1
        val logs = listOf(
            CommsLog(voterId = aliId, type = "SMS", title = "SMS Sent — Eid Mubarak", sub = "Delivered ✓", dateTime = "12 Apr 2026, 10:34 AM"),
            CommsLog(voterId = aliId, type = "WhatsApp", title = "WhatsApp — Road Issue Update", sub = "Read ✓", dateTime = "03 Apr 2026, 02:15 PM"),
            CommsLog(voterId = aliId, type = "Phone", title = "Phone Call — Follow up", sub = "4m 22s · Willing to support", dateTime = "28 Mar 2026, 11:00 AM")
        )

        for (l in logs) {
            appDao.insertCommsLog(l)
        }

        // Seed campaigns
        val campaigns = listOf(
            Campaign(name = "Eid Mubarak", channel = "SMS", audience = "All Voters (247)", message = "Eid Mubarak! Best wishes from Ali Ahmed MNA.", date = "12 Apr 2026", status = "Delivered"),
            Campaign(name = "Token Reminder", channel = "SMS", audience = "All Voters (247)", message = "Dear voters, please retrieve your polling card serial details.", date = "05 Mar 2026", status = "Delivered"),
            Campaign(name = "Road Update", channel = "WhatsApp", audience = "Village A Voters (45)", message = "Great news! Road repair work has started.", date = "28 Feb 2026", status = "Delivered"),
            Campaign(name = "Scheme Launch", channel = "SMS", audience = "120 Eligible Voters", message = "PM Solar Scheme registrations are open.", date = "15 Feb 2026", status = "Failed")
        )

        for (c in campaigns) {
            appDao.insertCampaign(c)
        }
    }
}
