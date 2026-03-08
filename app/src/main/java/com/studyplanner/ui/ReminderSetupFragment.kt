package com.studyplanner.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.studyplanner.R
import com.studyplanner.data.TaskRepository
import com.studyplanner.model.Reminder
import com.studyplanner.model.ReminderType
import java.util.Calendar

class ReminderSetupFragment : Fragment() {

    companion object {
        const val ARG_TASK_ID = "task_id"

        fun newInstance(taskId: Long) = ReminderSetupFragment().apply {
            arguments = Bundle().apply { putLong(ARG_TASK_ID, taskId) }
        }
    }

    private var taskId: Long = -1L
    private var selectedType = ReminderType.NOTIFICATION
    private var minutesBefore = 30
    private val reminderCal = Calendar.getInstance()

    private lateinit var tvLinkedTask: TextView
    private lateinit var btnNotification: Button
    private lateinit var btnAlarm: Button
    private lateinit var btnSilent: Button
    private lateinit var btn15: Button
    private lateinit var btn30: Button
    private lateinit var btn1h: Button
    private lateinit var btn1d: Button
    private lateinit var switchCustom: Switch
    private lateinit var btnCustomTime: Button
    private lateinit var switchRepeat: Switch
    private lateinit var btnSetReminder: Button
    private lateinit var btnBack: ImageButton

    private val typeButtons get() = listOf(btnNotification, btnAlarm, btnSilent)
    private val timeButtons get() = listOf(btn15, btn30, btn1h, btn1d)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? =
        inflater.inflate(R.layout.fragment_reminder_setup, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        taskId = arguments?.getLong(ARG_TASK_ID) ?: -1L

        tvLinkedTask = view.findViewById(R.id.tvLinkedTask)
        btnNotification = view.findViewById(R.id.btnTypeNotification)
        btnAlarm = view.findViewById(R.id.btnTypeAlarm)
        btnSilent = view.findViewById(R.id.btnTypeSilent)
        btn15 = view.findViewById(R.id.btn15min)
        btn30 = view.findViewById(R.id.btn30min)
        btn1h = view.findViewById(R.id.btn1hour)
        btn1d = view.findViewById(R.id.btn1day)
        switchCustom = view.findViewById(R.id.switchCustomTime)
        btnCustomTime = view.findViewById(R.id.btnPickReminderTime)
        switchRepeat = view.findViewById(R.id.switchRepeat)
        btnSetReminder = view.findViewById(R.id.btnSetReminder)
        btnBack = view.findViewById(R.id.btnBackReminder)

        // Show linked task info
        if (taskId != -1L) {
            val task = TaskRepository.getAllTasks().find { it.id == taskId }
            task?.let { tvLinkedTask.text = it.title }
        }

        setupTypeButtons()
        setupTimeButtons()
        setupCustomSwitch()
        setupSaveButton()

        btnBack.setOnClickListener { parentFragmentManager.popBackStack() }
    }

    private fun setupTypeButtons() {
        val highlight = android.graphics.Color.parseColor("#E94560")
        val normal = android.graphics.Color.parseColor("#0F3460")

        fun updateTypeSelection(selected: Button) {
            typeButtons.forEach { it.backgroundTintList = android.content.res.ColorStateList.valueOf(normal) }
            selected.backgroundTintList = android.content.res.ColorStateList.valueOf(highlight)
        }

        btnNotification.setOnClickListener {
            selectedType = ReminderType.NOTIFICATION
            updateTypeSelection(btnNotification)
        }
        btnAlarm.setOnClickListener {
            selectedType = ReminderType.ALARM
            updateTypeSelection(btnAlarm)
        }
        btnSilent.setOnClickListener {
            selectedType = ReminderType.SILENT
            updateTypeSelection(btnSilent)
        }
        updateTypeSelection(btnNotification)
    }

    private fun setupTimeButtons() {
        val highlight = android.graphics.Color.parseColor("#E94560")
        val normal = android.graphics.Color.parseColor("#243356")

        fun updateTimeSelection(selected: Button, minutes: Int) {
            timeButtons.forEach { it.backgroundTintList = android.content.res.ColorStateList.valueOf(normal) }
            selected.backgroundTintList = android.content.res.ColorStateList.valueOf(highlight)
            minutesBefore = minutes
        }

        btn15.setOnClickListener { updateTimeSelection(btn15, 15) }
        btn30.setOnClickListener { updateTimeSelection(btn30, 30) }
        btn1h.setOnClickListener { updateTimeSelection(btn1h, 60) }
        btn1d.setOnClickListener { updateTimeSelection(btn1d, 1440) }
        // Default 30 min
        btn30.backgroundTintList = android.content.res.ColorStateList.valueOf(highlight)
    }

    private fun setupCustomSwitch() {
        switchCustom.setOnCheckedChangeListener { _, isChecked ->
            btnCustomTime.visibility = if (isChecked) View.VISIBLE else View.GONE
        }

        btnCustomTime.setOnClickListener {
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    reminderCal.set(year, month, day)
                    TimePickerDialog(
                        requireContext(),
                        { _, hour, min ->
                            reminderCal.set(Calendar.HOUR_OF_DAY, hour)
                            reminderCal.set(Calendar.MINUTE, min)
                            btnCustomTime.text = "Set: ${reminderCal.time}"
                        },
                        reminderCal.get(Calendar.HOUR_OF_DAY),
                        reminderCal.get(Calendar.MINUTE),
                        false
                    ).show()
                },
                reminderCal.get(Calendar.YEAR),
                reminderCal.get(Calendar.MONTH),
                reminderCal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun setupSaveButton() {
        btnSetReminder.setOnClickListener {
            val task = if (taskId != -1L) {
                TaskRepository.getAllTasks().find { it.id == taskId }
            } else {
                TaskRepository.getUpcomingTasks().firstOrNull()
            }

            if (task == null) {
                Toast.makeText(requireContext(), "No task linked", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val cal = Calendar.getInstance().apply { time = task.dueDate }
            if (!switchCustom.isChecked) {
                cal.add(Calendar.MINUTE, -minutesBefore)
            }

            val reminder = Reminder(
                taskId = task.id,
                reminderTime = cal.time,
                type = selectedType,
                repeat = switchRepeat.isChecked
            )

            TaskRepository.addReminder(reminder)
            Toast.makeText(requireContext(), "Reminder set! ⏰", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }
    }
}
