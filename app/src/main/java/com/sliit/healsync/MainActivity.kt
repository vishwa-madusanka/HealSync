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
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.google.android.material.switchmaterial.SwitchMaterial
import java.util.concurrent.TimeUnit
import android.graphics.Color
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    // --- Habit Tracker Properties ---
    private lateinit var habitsRecyclerView: RecyclerView
    private lateinit var addHabitButton: Button
    private lateinit var habitAdapter: HabitAdapter
    private var habitList = mutableListOf<Habit>()

    private lateinit var reminderSwitch: SwitchMaterial
    private lateinit var moodChart: LineChart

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
        setupReminderSwitch()
        setupMoodChart()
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
        setupMoodChart()
        Toast.makeText(this, "Mood logged!", Toast.LENGTH_SHORT).show()
    }

    private fun saveMoodData() {
        DataStore.saveMoods(this, moodList)
    }

    private fun setupReminderSwitch() {
        reminderSwitch = findViewById(R.id.reminderSwitch)

        // Load the saved state and set the switch accordingly
        reminderSwitch.isChecked = DataStore.getReminderState(this)

        reminderSwitch.setOnCheckedChangeListener { _, isChecked ->
            DataStore.saveReminderState(this, isChecked) // Save the new state
            if (isChecked) {
                // If the switch is turned ON, schedule the reminder
                val reminderRequest = PeriodicWorkRequestBuilder<WaterReminderWorker>(
                    2, TimeUnit.HOURS // Repeat every 2 hours
                ).build()

                WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                    "WaterReminderWork",
                    androidx.work.ExistingPeriodicWorkPolicy.KEEP,
                    reminderRequest
                )
                Toast.makeText(this, "Hydration reminders enabled!", Toast.LENGTH_SHORT).show()
            } else {
                // If the switch is turned OFF, cancel the reminder
                WorkManager.getInstance(this).cancelUniqueWork("WaterReminderWork")
                Toast.makeText(this, "Hydration reminders disabled.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupMoodChart() {
        moodChart = findViewById(R.id.moodChart)
        val moods = DataStore.getMoods(this)

        // Step 1: Filter moods to only include the last 7 days
        val sevenDaysAgo = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -7) }.timeInMillis
        val recentMoods = moods.filter { it.timestamp >= sevenDaysAgo }

        if (recentMoods.isEmpty()) {
            moodChart.clear() // Clear the chart if there is no recent data
            moodChart.invalidate() // Refresh to show an empty chart
            return
        }

        // Step 2: Convert emojis to numerical values for charting
        // We group moods by day and calculate the average mood for that day.
        val entries = recentMoods
            .groupBy {
                // This groups all moods by the day they were recorded
                val cal = Calendar.getInstance().apply { timeInMillis = it.timestamp }
                cal.get(Calendar.DAY_OF_YEAR)
            }
            .map { (_, moodsOnDay) ->
                // For each day, calculate the average mood value
                val averageMoodValue = moodsOnDay.map {
                    when (it.emoji) {
                        "🤩" -> 5f // Excited
                        "😄" -> 4f // Happy
                        "😐" -> 3f // Neutral
                        "😔" -> 2f // Sad
                        "😫" -> 1f // Stressed
                        else -> 0f
                    }
                }.average().toFloat()

                // Create a chart entry (X value = date, Y value = mood score)
                Entry(moodsOnDay.first().timestamp.toFloat(), averageMoodValue)
            }
            .sortedBy { it.x } // Sort entries by date

        // Step 3: Create and style the dataset
        val dataSet = LineDataSet(entries, "Mood Trend")
        dataSet.color = Color.MAGENTA
        dataSet.valueTextColor = Color.BLACK
        dataSet.setCircleColor(Color.MAGENTA)
        dataSet.lineWidth = 2f

        // Step 4: Configure the chart's overall appearance
        moodChart.data = LineData(dataSet)
        moodChart.description.text = "Mood over last 7 days"
        moodChart.xAxis.isEnabled = false // Hiding X-axis labels for simplicity
        moodChart.axisLeft.axisMaximum = 5.5f // Setting Y-axis range
        moodChart.axisLeft.axisMinimum = 0.5f
        moodChart.axisRight.isEnabled = false // Hiding the right-side Y-axis
        moodChart.invalidate() // Refresh the chart to display the data
    }
}