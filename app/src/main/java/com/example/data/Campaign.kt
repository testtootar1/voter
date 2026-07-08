package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "campaigns")
data class Campaign(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val channel: String,  // "SMS", "WhatsApp"
    val audience: String, // e.g. "All Voters (247)"
    val message: String,
    val date: String,
    val status: String    // "Delivered", "Failed"
)
