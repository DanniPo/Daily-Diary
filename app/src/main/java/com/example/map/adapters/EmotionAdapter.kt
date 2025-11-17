package com.example.map.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.map.R
import com.example.map.models.Emotion
import com.google.android.material.slider.Slider

class EmotionAdapter(
    private val emotions: MutableList<Emotion>,
    private val onEmotionUpdated: (Int, Emotion) -> Unit,
    private val onEmotionDeleted: (Int) -> Unit
) : RecyclerView.Adapter<EmotionAdapter.EmotionViewHolder>() {

    inner class EmotionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.emotionCard)
        val tvEmotionName: TextView = itemView.findViewById(R.id.tvEmotionName)
        val tvIntensity: TextView = itemView.findViewById(R.id.tvIntensity)
        val sliderIntensity: Slider = itemView.findViewById(R.id.sliderIntensity)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteEmotion)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EmotionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_emotion, parent, false)
        return EmotionViewHolder(view)
    }

    override fun onBindViewHolder(holder: EmotionViewHolder, position: Int) {
        val emotion = emotions[position]

        holder.tvEmotionName.text = emotion.name
        holder.tvIntensity.text = "${emotion.intensity}/10"
        holder.sliderIntensity.value = emotion.intensity.toFloat()

        // Set card background color
        val backgroundColor = try {
            Color.parseColor(emotion.color)
        } catch (e: Exception) {
            Color.parseColor("#6200EE")
        }
        holder.cardView.setCardBackgroundColor(backgroundColor)

        // Calculate appropriate text color (black or white) based on background brightness
        val textColor = getContrastingTextColor(backgroundColor)
        holder.tvEmotionName.setTextColor(textColor)
        holder.tvIntensity.setTextColor(textColor)
        holder.btnDelete.setColorFilter(textColor)

        // Set slider colors
        holder.sliderIntensity.thumbTintList = android.content.res.ColorStateList.valueOf(textColor)
        holder.sliderIntensity.trackActiveTintList = android.content.res.ColorStateList.valueOf(textColor)
        holder.sliderIntensity.trackInactiveTintList = android.content.res.ColorStateList.valueOf(
            adjustAlpha(textColor, 0.5f)
        )

        // Handle intensity slider changes
        holder.sliderIntensity.clearOnChangeListeners()
        holder.sliderIntensity.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                val updatedEmotion = emotion.copy(intensity = value.toInt())
                emotions[position] = updatedEmotion
                holder.tvIntensity.text = "${value.toInt()}/10"
                onEmotionUpdated(position, updatedEmotion)
            }
        }

        // Handle delete button
        holder.btnDelete.setOnClickListener {
            onEmotionDeleted(position)
        }
    }

    override fun getItemCount(): Int = emotions.size

    fun addEmotion(emotion: Emotion) {
        emotions.add(emotion)
        notifyItemInserted(emotions.size - 1)
    }

    fun removeEmotion(position: Int) {
        emotions.removeAt(position)
        notifyItemRemoved(position)
    }

    /**
     * Calculate whether white or black text provides better contrast
     * Based on relative luminance calculation
     */
    private fun getContrastingTextColor(backgroundColor: Int): Int {
        val red = Color.red(backgroundColor)
        val green = Color.green(backgroundColor)
        val blue = Color.blue(backgroundColor)

        // Calculate relative luminance
        val luminance = (0.299 * red + 0.587 * green + 0.114 * blue) / 255

        // If background is light, use dark text; if dark, use light text
        return if (luminance > 0.5) {
            Color.BLACK
        } else {
            Color.WHITE
        }
    }

    /**
     * Adjust color alpha (transparency)
     */
    private fun adjustAlpha(color: Int, alpha: Float): Int {
        val alphaInt = (255 * alpha).toInt()
        val red = Color.red(color)
        val green = Color.green(color)
        val blue = Color.blue(color)
        return Color.argb(alphaInt, red, green, blue)
    }
}