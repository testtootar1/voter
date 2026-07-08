package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "comms_logs")
data class CommsLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val voterId: Int,
    val type: String, // "SMS", "WhatsApp", "Phone"
    val title: String,
    val sub: String,
    val dateTime: String
)
