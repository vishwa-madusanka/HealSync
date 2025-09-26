package com.sliit.healsync


import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object DataStore {
    private const val REMINDER_KEY = "reminder_key"

    private const val PREFS_NAME = "WellnessAppPrefs"
    private const val HABITS_KEY = "habits_key"
    private const val MOODS_KEY = "moods_key"

    private const val USER_EMAIL_KEY = "user_email_key"
    private const val USER_PASSWORD_KEY = "user_password_key"

    private const val LOGGED_IN_KEY = "logged_in_key"

    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // --- Habit Functions ---
    fun saveHabits(context: Context, habits: List<Habit>) {
        val editor = getPreferences(context).edit()
        val json = Gson().toJson(habits)
        editor.putString(HABITS_KEY, json)
        editor.apply()
    }

    fun getHabits(context: Context): MutableList<Habit> {
        val json = getPreferences(context).getString(HABITS_KEY, null)
        return if (json != null) {
            val type = object : TypeToken<MutableList<Habit>>() {}.type
            Gson().fromJson(json, type)
        } else {
            mutableListOf()
        }
    }

    // --- Mood Functions ---
    fun saveMoods(context: Context, moods: List<MoodEntry>) {
        val editor = getPreferences(context).edit()
        val json = Gson().toJson(moods)
        editor.putString(MOODS_KEY, json)
        editor.apply()
    }

    fun getMoods(context: Context): MutableList<MoodEntry> {
        val json = getPreferences(context).getString(MOODS_KEY, null)
        return if (json != null) {
            val type = object : TypeToken<MutableList<MoodEntry>>() {}.type
            Gson().fromJson(json, type)
        } else {
            mutableListOf()
        }
    }

    fun saveReminderState(context: Context, isEnabled: Boolean) {
        val editor = getPreferences(context).edit()
        editor.putBoolean(REMINDER_KEY, isEnabled)
        editor.apply()
    }

    fun getReminderState(context: Context): Boolean {
        return getPreferences(context).getBoolean(REMINDER_KEY, false)
    }

    // --- User Functions ---
    fun saveUser(context: Context, email: String, password: String) {
        val editor = getPreferences(context).edit()
        editor.putString(USER_EMAIL_KEY, email)
        editor.putString(USER_PASSWORD_KEY, password)
        editor.apply()
    }
    fun getUserEmail(context: Context): String? {
        return getPreferences(context).getString(USER_EMAIL_KEY, null)
    }

    fun getUserPassword(context: Context): String? {
        return getPreferences(context).getString(USER_PASSWORD_KEY, null)
    }

    fun setLoggedInState(context: Context, isLoggedIn: Boolean) {
        val editor = getPreferences(context).edit()
        editor.putBoolean(LOGGED_IN_KEY, isLoggedIn)
        editor.apply()
    }

    fun getLoggedInState(context: Context): Boolean {
        return getPreferences(context).getBoolean(LOGGED_IN_KEY, false)
    }

}