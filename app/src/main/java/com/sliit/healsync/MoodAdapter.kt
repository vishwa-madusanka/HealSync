package com.sliit.healsync

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class MoodAdapter(private var moods: List<MoodEntry>) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val emojiTextView: TextView = itemView.findViewById(R.id.moodEmojiTextView)
        val dateTextView: TextView = itemView.findViewById(R.id.moodDateTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mood, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val mood = moods[position]
        holder.emojiTextView.text = mood.emoji
        val sdf = SimpleDateFormat("MMM dd, yyyy, h:mm a", Locale.getDefault())
        holder.dateTextView.text = sdf.format(Date(mood.timestamp))
    }

    override fun getItemCount() = moods.size

    fun updateMoods(newMoods: List<MoodEntry>) {
        moods = newMoods.sortedByDescending { it.timestamp }
        notifyDataSetChanged()
    }
}