package com.sliit.healsync

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.google.android.material.switchmaterial.SwitchMaterial
import java.util.Calendar
import java.util.concurrent.TimeUnit

class HomeFragment : Fragment() {

    // --- Properties for all features ---
    private lateinit var habitsRecyclerView: RecyclerView
    private lateinit var addHabitButton: Button
    private lateinit var habitAdapter: HabitAdapter
    private var habitList = mutableListOf<Habit>()

    private lateinit var moodsRecyclerView: RecyclerView
    private lateinit var moodAdapter: MoodAdapter
    private var moodList = mutableListOf<MoodEntry>()
    private lateinit var emojiHappy: TextView
    private lateinit var emojiNeutral: TextView
    private lateinit var emojiSad: TextView
    private lateinit var emojiStressed: TextView
    private lateinit var emojiExcited: TextView

    private lateinit var reminderSwitch: SwitchMaterial
    private lateinit var moodChart: LineChart
    private lateinit var shareMoodButton: Button
    private lateinit var clearHistoryButton: ImageButton

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    // All view setup and logic happens in onViewCreated
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // --- Habit Tracker Setup ---
        habitsRecyclerView = view.findViewById(R.id.habitsRecyclerView)
        addHabitButton = view.findViewById(R.id.addHabitButton)
        habitList = DataStore.getHabits(requireContext())
        setupHabitRecyclerView()
        addHabitButton.setOnClickListener { showAddHabitDialog() }

        // --- Mood Journal Setup ---
        moodsRecyclerView = view.findViewById(R.id.moodsRecyclerView)
        moodList = DataStore.getMoods(requireContext())
        moodList.sortByDescending { it.timestamp }
        setupMoodRecyclerView()
        setupEmojiListeners(view)
        setupMoodChart(view)
        setupShareButton(view)
        setupReminderSwitch(view)

        clearHistoryButton = view.findViewById(R.id.clearHistoryButton)
        clearHistoryButton.setOnClickListener { showClearHistoryConfirmationDialog() }
    }

    // --- All functions are now inside the Fragment ---
    // Note the use of requireContext() instead of "this" for context-related operations

    private fun setupHabitRecyclerView() {
        habitAdapter = HabitAdapter(
            habitList,
            onHabitChecked = { habit, isChecked ->
                habit.isCompleted = isChecked
                saveHabitData()
            },
            onDeleteClicked = { habit ->
                if (habit.isCompleted) {
                    Toast.makeText(requireContext(), "Cannot delete a completed habit.", Toast.LENGTH_SHORT).show()
                } else {
                    habitList.remove(habit)
                    saveHabitData()
                    habitAdapter.notifyDataSetChanged()
                }
            },
            onHabitTextClicked = { habit -> showEditHabitDialog(habit) }
        )
        habitsRecyclerView.adapter = habitAdapter
        habitsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun showAddHabitDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Add New Habit")
        val input = EditText(requireContext())
        input.hint = "e.g., Meditate for 10 minutes"
        builder.setView(input)
        builder.setPositiveButton("Add") { dialog, _ ->
            val habitName = input.text.toString()
            if (habitName.isNotBlank()) {
                val newHabit = Habit(name = habitName)
                habitList.add(newHabit)
                saveHabitData()
                habitAdapter.notifyDataSetChanged()
            }
            dialog.dismiss()
        }
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    // ... (All other functions from MainActivity go here, with "this" changed to "requireContext()") ...
    // Make sure to pass the 'view' parameter to functions that use findViewById

    private fun showEditHabitDialog(habit: Habit) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Edit Habit")
        val input = EditText(requireContext())
        input.setText(habit.name)
        builder.setView(input)
        builder.setPositiveButton("Save") { dialog, _ ->
            val newHabitName = input.text.toString()
            if (newHabitName.isNotBlank()) {
                habit.name = newHabitName
                saveHabitData()
                habitAdapter.notifyDataSetChanged()
            }
            dialog.dismiss()
        }
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    private fun saveHabitData() {
        DataStore.saveHabits(requireContext(), habitList)
    }

    private fun setupMoodRecyclerView() {
        moodAdapter = MoodAdapter(moodList)
        moodsRecyclerView.adapter = moodAdapter
        moodsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun setupEmojiListeners(view: View) {
        emojiHappy = view.findViewById(R.id.emojiHappy)
        emojiNeutral = view.findViewById(R.id.emojiNeutral)
        emojiSad = view.findViewById(R.id.emojiSad)
        emojiStressed = view.findViewById(R.id.emojiStressed)
        emojiExcited = view.findViewById(R.id.emojiExcited)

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
        moodList.sortByDescending { it.timestamp }
        saveMoodData()
        moodAdapter.notifyDataSetChanged()
        setupMoodChart(requireView())
        Toast.makeText(requireContext(), "Mood logged!", Toast.LENGTH_SHORT).show()
    }

    private fun saveMoodData() {
        DataStore.saveMoods(requireContext(), moodList)
    }

    private fun showClearHistoryConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Clear History")
            .setMessage("Are you sure you want to delete all mood history? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                moodList.clear()
                saveMoodData()
                moodAdapter.notifyDataSetChanged()
                setupMoodChart(requireView())
                Toast.makeText(requireContext(), "Mood history cleared.", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setupReminderSwitch(view: View) {
        reminderSwitch = view.findViewById(R.id.reminderSwitch)
        reminderSwitch.isChecked = DataStore.getReminderState(requireContext())

        reminderSwitch.setOnCheckedChangeListener { _, isChecked ->
            DataStore.saveReminderState(requireContext(), isChecked)
            if (isChecked) {
                val reminderRequest = PeriodicWorkRequestBuilder<WaterReminderWorker>(2, TimeUnit.HOURS).build()
                WorkManager.getInstance(requireContext()).enqueueUniquePeriodicWork("WaterReminderWork", androidx.work.ExistingPeriodicWorkPolicy.KEEP, reminderRequest)
                Toast.makeText(requireContext(), "Hydration reminders enabled!", Toast.LENGTH_SHORT).show()
            } else {
                WorkManager.getInstance(requireContext()).cancelUniqueWork("WaterReminderWork")
                Toast.makeText(requireContext(), "Hydration reminders disabled.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupMoodChart(view: View) {
        moodChart = view.findViewById(R.id.moodChart)
        val moods = DataStore.getMoods(requireContext())
        moodChart.setNoDataText("No mood data from the last 7 days.")
        moodChart.setNoDataTextColor(Color.GRAY)

        val sevenDaysAgo = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -7) }.timeInMillis
        val recentMoods = moods.filter { it.timestamp >= sevenDaysAgo }

        if (recentMoods.isEmpty()) {
            moodChart.clear()
            moodChart.invalidate()
            return
        }

        val entries = recentMoods
            .groupBy { val cal = Calendar.getInstance().apply { timeInMillis = it.timestamp }; cal.get(Calendar.DAY_OF_YEAR) }
            .map { (_, moodsOnDay) ->
                val averageMoodValue = moodsOnDay.map {
                    when (it.emoji) {
                        "🤩" -> 5f; "😄" -> 4f; "😐" -> 3f; "😔" -> 2f; "😫" -> 1f else -> 0f
                    }
                }.average().toFloat()
                val cal = Calendar.getInstance().apply { timeInMillis = moodsOnDay.first().timestamp }
                Entry(cal.get(Calendar.DAY_OF_MONTH).toFloat(), averageMoodValue)
            }
            .distinctBy { it.x }.sortedBy { it.x }

        val dataSet = LineDataSet(entries, "Mood Trend")
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        dataSet.setDrawFilled(true)
        dataSet.fillColor = Color.parseColor("#9966BB6A")
        dataSet.color = Color.parseColor("#2E7D32")
        dataSet.setCircleColor(Color.parseColor("#2E7D32"))
        dataSet.lineWidth = 2.5f
        dataSet.circleRadius = 4f
        dataSet.setDrawValues(false)

        val xAxis = moodChart.xAxis
        xAxis.position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
        xAxis.granularity = 1f
        xAxis.setDrawGridLines(false)
        xAxis.valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
            private val sdf = java.text.SimpleDateFormat("MMM dd", java.util.Locale.getDefault())
            override fun getAxisLabel(value: Float, axis: com.github.mikephil.charting.components.AxisBase?): String {
                val originalTimestamp = recentMoods.find { val cal = Calendar.getInstance().apply { timeInMillis = it.timestamp }; cal.get(Calendar.DAY_OF_MONTH).toFloat() == value }?.timestamp ?: return ""
                return sdf.format(java.util.Date(originalTimestamp))
            }
        }

        val yAxisLeft = moodChart.axisLeft
        yAxisLeft.axisMaximum = 5.5f
        yAxisLeft.axisMinimum = 0.5f
        yAxisLeft.setDrawGridLines(true)

        moodChart.axisRight.isEnabled = false
        moodChart.description.isEnabled = false
        moodChart.legend.isEnabled = false

        moodChart.data = LineData(dataSet)
        moodChart.invalidate()
    }

    private fun setupShareButton(view: View) {
        shareMoodButton = view.findViewById(R.id.shareMoodButton)
        shareMoodButton.setOnClickListener {
            val latestMood = moodList.firstOrNull()
            if (latestMood != null) {
                val shareText = "I'm feeling ${latestMood.emoji} today! #HealSync"
                val sendIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, shareText)
                    type = "text/plain"
                }
                val shareIntent = Intent.createChooser(sendIntent, "Share Your Mood")
                startActivity(shareIntent)
            } else {
                Toast.makeText(requireContext(), "No mood logged yet to share.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}