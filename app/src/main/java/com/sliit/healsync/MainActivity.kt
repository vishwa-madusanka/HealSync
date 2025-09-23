package com.sliit.healsync


import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    // --- Habit Tracker Properties ---
    private lateinit var habitsRecyclerView: RecyclerView
    private lateinit var addHabitButton: Button
    private lateinit var habitAdapter: HabitAdapter
    private var habitList = mutableListOf<Habit>()

    // --- Mood Journal Properties ---
    private lateinit var moodsRecyclerView: RecyclerView
    private lateinit var moodAdapter: MoodAdapter
    private var moodList = mutableListOf<MoodEntry>()
    private lateinit var emojiHappy: TextView
    private lateinit var emojiNeutral: TextView
    private lateinit var emojiSad: TextView
    private lateinit var emojiStressed: TextView
    private lateinit var emojiExcited: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // --- Habit Tracker Setup ---
        habitsRecyclerView = findViewById(R.id.habitsRecyclerView)
        addHabitButton = findViewById(R.id.addHabitButton)
        habitList = DataStore.getHabits(this)
        setupHabitRecyclerView()
        addHabitButton.setOnClickListener {
            showAddHabitDialog()
        }

        // --- Mood Journal Setup ---
        moodsRecyclerView = findViewById(R.id.moodsRecyclerView)
        moodList = DataStore.getMoods(this)
        setupMoodRecyclerView()
        setupEmojiListeners()
    }

    // --- Habit Tracker Functions ---
    private fun setupHabitRecyclerView() {
        habitAdapter = HabitAdapter(
            habitList,
            onHabitChecked = { habit, isChecked ->
                habit.isCompleted = isChecked
                saveHabitData()
            },
            onDeleteClicked = { habit ->
                habitList.remove(habit)
                saveHabitData() // Save the updated list
                habitAdapter.notifyDataSetChanged() // Directly notify the adapter to refresh
            }
        )
        habitsRecyclerView.adapter = habitAdapter
        habitsRecyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun showAddHabitDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Add New Habit")
        val input = EditText(this)
        input.hint = "e.g., Meditate for 10 minutes"
        builder.setView(input)

        builder.setPositiveButton("Add") { dialog, _ ->
            val habitName = input.text.toString()
            if (habitName.isNotBlank()) {
                val newHabit = Habit(name = habitName)
                habitList.add(newHabit)
                saveHabitData() // Save the updated list
                habitAdapter.notifyDataSetChanged() // Directly notify the adapter to refresh
            }
            dialog.dismiss()
        }
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    private fun saveHabitData() {
        DataStore.saveHabits(this, habitList)
    }

    // --- Mood Journal Functions ---
    private fun setupMoodRecyclerView() {
        moodAdapter = MoodAdapter(moodList)
        moodsRecyclerView.adapter = moodAdapter
        moodsRecyclerView.layoutManager = LinearLayoutManager(this)
        moodAdapter.updateMoods(moodList) // Initial load
    }

    private fun setupEmojiListeners() {
        emojiHappy = findViewById(R.id.emojiHappy)
        emojiNeutral = findViewById(R.id.emojiNeutral)
        emojiSad = findViewById(R.id.emojiSad)
        emojiStressed = findViewById(R.id.emojiStressed)
        emojiExcited = findViewById(R.id.emojiExcited)

        emojiHappy.setOnClickListener { logMood(it as TextView) }
        emojiNeutral.setOnClickListener { logMood(it as TextView) }
        emojiSad.setOnClickListener { logMood(it as TextView) }
        emojiStressed.setOnClickListener { logMood(it as TextView) }
        emojiExcited.setOnClickListener { logMood(it as TextView) }
    }

    private fun logMood(emojiView: TextView) {
        val emoji = emojiView.text.toString()
        val newMood = MoodEntry(emoji = emoji)
        moodList.add(newMood)
        saveMoodData()
        moodAdapter.updateMoods(moodList)
        Toast.makeText(this, "Mood logged!", Toast.LENGTH_SHORT).show()
    }

    private fun saveMoodData() {
        DataStore.saveMoods(this, moodList)
    }
}