package com.sliit.healsync


import java.util.UUID

data class Habit(
    val id: String = UUID.randomUUID().toString(), // Unique ID for each habit
    var name: String,
    var isCompleted: Boolean = false
)