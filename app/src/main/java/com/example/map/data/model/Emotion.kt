package com.example.map.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize


@Parcelize
data class Emotion(
    val id: String = "",
    val name: String,
    val intensity: Int, // 1-10 scale
    val color: String = "#6200EE", // Default color
    val isCustom: Boolean = false
) : Parcelable

object PredefinedEmotions {
    val emotions = listOf(
        Emotion(id = "happy", name = "Happy", intensity = 5, color = "#FFD700"),
        Emotion(id = "sad", name = "Sad", intensity = 5, color = "#4169E1"),
        Emotion(id = "anxious", name = "Anxious", intensity = 5, color = "#FF6347"),
        Emotion(id = "excited", name = "Excited", intensity = 5, color = "#FF69B4"),
        Emotion(id = "calm", name = "Calm", intensity = 5, color = "#87CEEB"),
        Emotion(id = "angry", name = "Angry", intensity = 5, color = "#DC143C"),
        Emotion(id = "grateful", name = "Grateful", intensity = 5, color = "#32CD32"),
        Emotion(id = "confused", name = "Confused", intensity = 5, color = "#9370DB"),
        Emotion(id = "energetic", name = "Energetic", intensity = 5, color = "#FFA500"),
        Emotion(id = "lonely", name = "Lonely", intensity = 5, color = "#708090")
    )
}