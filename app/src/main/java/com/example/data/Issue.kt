package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "issues")
data class Issue(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val level: String,     // "uc", "district", "village", "town", "person"
    val cat: String,       // "Infrastructure", "Education", "Healthcare", etc.
    val priority: String,  // "High", "Medium", "Low"
    val status: String,    // "Pending", "In Progress", "Resolved", "Rejected"
    val area: String,      // Location/Area
    val voterName: String, // Linked voter (optional)
    val date: String,      // Date of issue
    val description: String = ""
)
