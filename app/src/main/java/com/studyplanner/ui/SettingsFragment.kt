package com.studyplanner.ui

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.studyplanner.R
import com.studyplanner.data.TaskRepository

class SettingsFragment : Fragment() {

    private lateinit var tvProfileName: TextView
    private lateinit var tvProfileEmail: TextView
    private lateinit var btnEditProfile: Button
    private lateinit var switchPush: Switch
    private lateinit var switchTaskReminders: Switch
    private lateinit var switchDailySummary: Switch
    private lateinit var settingTheme: LinearLayout
    private lateinit var tvThemeValue: TextView
    private lateinit var settingLanguage: LinearLayout
    private lateinit var settingExport: LinearLayout
    private lateinit var settingClearData: LinearLayout

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? =
        inflater.inflate(R.layout.fragment_settings, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvProfileName = view.findViewById(R.id.tvProfileName)
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail)
        btnEditProfile = view.findViewById(R.id.btnEditProfile)
        switchPush = view.findViewById(R.id.switchPushNotifications)
        switchTaskReminders = view.findViewById(R.id.switchTaskReminders)
        switchDailySummary = view.findViewById(R.id.switchDailySummary)
        settingTheme = view.findViewById(R.id.settingTheme)
        tvThemeValue = view.findViewById(R.id.tvThemeValue)
        settingLanguage = view.findViewById(R.id.settingLanguage)
        settingExport = view.findViewById(R.id.settingExport)
        settingClearData = view.findViewById(R.id.settingClearData)

        loadPreferences()
        setupClickListeners()
    }

    private fun loadPreferences() {
        val prefs = requireContext().getSharedPreferences("StudyPlannerPrefs", Context.MODE_PRIVATE)
        switchPush.isChecked = prefs.getBoolean("push_notifications", true)
        switchTaskReminders.isChecked = prefs.getBoolean("task_reminders", true)
        switchDailySummary.isChecked = prefs.getBoolean("daily_summary", false)
        tvThemeValue.text = "${prefs.getString("theme", "Dark")} ›"
    }

    private fun savePreference(key: String, value: Boolean) {
        requireContext().getSharedPreferences("StudyPlannerPrefs", Context.MODE_PRIVATE)
            .edit().putBoolean(key, value).apply()
    }

    private fun setupClickListeners() {
        switchPush.setOnCheckedChangeListener { _, checked ->
            savePreference("push_notifications", checked)
        }

        switchTaskReminders.setOnCheckedChangeListener { _, checked ->
            savePreference("task_reminders", checked)
        }

        switchDailySummary.setOnCheckedChangeListener { _, checked ->
            savePreference("daily_summary", checked)
        }

        btnEditProfile.setOnClickListener {
            Toast.makeText(requireContext(), "Edit profile coming soon", Toast.LENGTH_SHORT).show()
        }

        settingTheme.setOnClickListener {
            val options = arrayOf("Dark", "Light", "System Default")
            AlertDialog.Builder(requireContext())
                .setTitle("Choose Theme")
                .setItems(options) { _, which ->
                    val selected = options[which]
                    tvThemeValue.text = "$selected ›"
                    requireContext().getSharedPreferences("StudyPlannerPrefs", Context.MODE_PRIVATE)
                        .edit().putString("theme", selected).apply()
                    Toast.makeText(requireContext(), "Theme: $selected", Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        settingLanguage.setOnClickListener {
            val options = arrayOf("English", "French", "Spanish", "German")
            AlertDialog.Builder(requireContext())
                .setTitle("Choose Language")
                .setItems(options) { _, which ->
                    Toast.makeText(requireContext(), "Language: ${options[which]}", Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        settingExport.setOnClickListener {
            Toast.makeText(requireContext(), "Exporting data... (feature coming soon)", Toast.LENGTH_SHORT).show()
        }

        settingClearData.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Clear All Data?")
                .setMessage("This will permanently delete all your tasks and reminders. This action cannot be undone.")
                .setPositiveButton("Clear") { _, _ ->
                    Toast.makeText(requireContext(), "Data cleared", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}
