package com.sliit.healsync


data class MoodEntry(
    val emoji: String,
    val timestamp: Long = System.currentTimeMillis() // Store date/time as a timestamp
)