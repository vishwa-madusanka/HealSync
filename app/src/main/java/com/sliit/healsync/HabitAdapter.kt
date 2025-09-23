package com.sliit.healsync

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

class HabitAdapter(
    private var habits: MutableList<Habit>,
    private val onHabitChecked: (Habit, Boolean) -> Unit,
    private val onDeleteClicked: (Habit) -> Unit,
    private val onHabitTextClicked: (Habit) -> Unit // <-- ADD THIS NEW ACTION
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val checkBox: CheckBox = itemView.findViewById(R.id.habitCheckBox)
        val deleteButton: ImageView = itemView.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        holder.checkBox.text = habit.name

        // Set listener for the checkbox state change
        holder.checkBox.setOnCheckedChangeListener(null)
        holder.checkBox.isChecked = habit.isCompleted
        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            onHabitChecked(habit, isChecked)
        }

        // Set listener for the delete button
        holder.deleteButton.setOnClickListener {
            onDeleteClicked(habit)
        }

        // SET LISTENER FOR THE TEXT ITSELF TO EDIT
        holder.checkBox.setOnClickListener {
            onHabitTextClicked(habit)
        }
    }

    override fun getItemCount() = habits.size
}