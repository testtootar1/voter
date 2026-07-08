package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSetting(
    @PrimaryKey val id: Int = 1,
    val isDarkMode: Boolean = false,
    val language: String = "English",
    val smsGateway: String = "Telenor Bulk SMS"
)
