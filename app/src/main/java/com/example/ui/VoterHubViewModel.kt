package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class VoterHubViewModel(application: Application, private val repository: AppRepository) : AndroidViewModel(application) {

    // Login State
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _loginPhoneNumber = MutableStateFlow("")
    val loginPhoneNumber: StateFlow<String> = _loginPhoneNumber.asStateFlow()

    // UI States
    val voters: StateFlow<List<Voter>> = repository.allVoters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val issues: StateFlow<List<Issue>> = repository.allIssues
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val campaigns: StateFlow<List<Campaign>> = repository.allCampaigns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<AppSetting> = repository.appSettings
        .map { it ?: AppSetting() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSetting())

    init {
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }
    }

    // Authentication Actions
    fun requestOtp(phoneNumber: String) {
        _loginPhoneNumber.value = phoneNumber
    }

    fun verifyOtp(code: String): Boolean {
        if (code.length == 6) {
            _isLoggedIn.value = true
            return true
        }
        return false
    }

    fun logout() {
        _isLoggedIn.value = false
        _loginPhoneNumber.value = ""
    }

    // Voter CRUD
    fun addVoter(
        family: String,
        name: String,
        village: String,
        cnic: String,
        phone: String,
        status: String,
        tagsList: List<String>,
        serial: String
    ) {
        viewModelScope.launch {
            val tagsString = tagsList.joinToString(",")
            val newVoter = Voter(
                family = family.ifBlank { "Family" },
                name = name.ifBlank { "Unknown" },
                village = village,
                cnic = cnic,
                phone = phone,
                status = status,
                tags = tagsString,
                serial = serial.ifBlank { "A-XXXX" }
            )
            repository.insertVoter(newVoter)
        }
    }

    fun updateVoter(voter: Voter) {
        viewModelScope.launch {
            repository.updateVoter(voter)
        }
    }

    fun deleteVoter(voter: Voter) {
        viewModelScope.launch {
            repository.deleteVoter(voter)
        }
    }

    // Issue CRUD
    fun addIssue(
        title: String,
        level: String,
        cat: String,
        priority: String,
        status: String,
        area: String,
        voterName: String,
        description: String = ""
    ) {
        viewModelScope.launch {
            val dateStr = "8 Jul 2026" // Current mockup date
            val newIssue = Issue(
                title = title.ifBlank { "Untitled Issue" },
                level = level,
                cat = cat,
                priority = priority,
                status = status,
                area = area.ifBlank { "Constituency Area" },
                voterName = voterName,
                date = dateStr,
                description = description
            )
            repository.insertIssue(newIssue)
        }
    }

    fun updateIssueStatus(issue: Issue, newStatus: String) {
        viewModelScope.launch {
            repository.updateIssue(issue.copy(status = newStatus))
        }
    }

    fun deleteIssue(issue: Issue) {
        viewModelScope.launch {
            repository.deleteIssue(issue)
        }
    }

    // Comms Logs
    fun getCommsLogsForVoter(voterId: Int): Flow<List<CommsLog>> {
        return repository.getCommsLogsForVoter(voterId)
    }

    fun addCommsLog(voterId: Int, type: String, title: String, sub: String) {
        viewModelScope.launch {
            val dateTimeStr = "08 Jul 2026, 11:53 AM"
            val newLog = CommsLog(
                voterId = voterId,
                type = type,
                title = title,
                sub = sub,
                dateTime = dateTimeStr
            )
            repository.insertCommsLog(newLog)
        }
    }

    // Campaign Actions
    fun sendCampaign(name: String, channel: String, audience: String, message: String) {
        viewModelScope.launch {
            val dateStr = "08 Jul 2026"
            val newCampaign = Campaign(
                name = name.ifBlank { "Broadcast Campaign" },
                channel = channel,
                audience = audience,
                message = message,
                date = dateStr,
                status = "Delivered"
            )
            repository.insertCampaign(newCampaign)
        }
    }

    // Settings Toggle
    fun toggleDarkMode() {
        viewModelScope.launch {
            val currentSettings = settings.value
            repository.updateSettings(currentSettings.copy(isDarkMode = !currentSettings.isDarkMode))
        }
    }

    fun updateSmsGateway(gateway: String) {
        viewModelScope.launch {
            val currentSettings = settings.value
            repository.updateSettings(currentSettings.copy(smsGateway = gateway))
        }
    }
}

class VoterHubViewModelFactory(
    private val application: Application,
    private val repository: AppRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VoterHubViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VoterHubViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
