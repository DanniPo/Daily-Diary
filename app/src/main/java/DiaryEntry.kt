package com.example.map

data class DiaryEntry(
    val date: String,        // Format: "yyyy-MM-dd"
    var title: String,
    var content: String,
    val timestamp: Long = System.currentTimeMillis()
)