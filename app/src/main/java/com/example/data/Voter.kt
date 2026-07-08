package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "voters")
data class Voter(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val family: String,
    val name: String,
    val village: String,
    val cnic: String,
    val phone: String,
    val status: String, // "Lead", "Confirmed", "Opponent", "Undecided", "Not Reachable"
    val tags: String,   // Comma-separated tags, e.g. "VIP,Influencer"
    val serial: String
) {
    fun getTagsList(): List<String> {
        if (tags.isBlank()) return emptyList()
        return tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
}
