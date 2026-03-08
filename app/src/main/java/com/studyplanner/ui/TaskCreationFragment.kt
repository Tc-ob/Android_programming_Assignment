package com.studyplanner.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ImageButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.textfield.TextInputEditText
import com.studyplanner.R
import com.studyplanner.data.TaskRepository
import com.studyplanner.model.Priority
import com.studyplanner.model.Task
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TaskCreationFragment : Fragment() {

    private lateinit var etTitle: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var actvSubject: AutoCompleteTextView
    private lateinit var btnPickDate: Button
    private lateinit var btnPickTime: Button
    private lateinit var rgPriority: RadioGroup
    private lateinit var btnSave: Button
    private lateinit var btnBack: ImageButton

    private val calendar = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    private val subjects = listOf(
        "Mathematics", "Physics", "Chemistry", "Biology",
        "History", "Geography", "English", "French",
        "Computer Science", "Art", "Music", "Physical Education"
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_task_creation, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Bind views
        etTitle = view.findViewById(R.id.etTaskTitle)
        etDescription = view.findViewById(R.id.etDescription)
        actvSubject = view.findViewById(R.id.actvSubject)
        btnPickDate = view.findViewById(R.id.btnPickDate)
        btnPickTime = view.findViewById(R.id.btnPickTime)
        rgPriority = view.findViewById(R.id.rgPriority)
        btnSave = view.findViewById(R.id.btnSaveTask)
        btnBack = view.findViewById(R.id.btnBack)

        setupSubjectDropdown()
        setupDateTimePickers()
        setupSaveButton()

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun setupSubjectDropdown() {
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, subjects)
        actvSubject.setAdapter(adapter)
    }

    private fun setupDateTimePickers() {
        // Default: tomorrow at 3pm
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 15)
        calendar.set(Calendar.MINUTE, 0)
        updateDateTimeButtons()

        btnPickDate.setOnClickListener {
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    calendar.set(year, month, day)
                    updateDateTimeButtons()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        btnPickTime.setOnClickListener {
            TimePickerDialog(
                requireContext(),
                { _, hour, minute ->
                    calendar.set(Calendar.HOUR_OF_DAY, hour)
                    calendar.set(Calendar.MINUTE, minute)
                    updateDateTimeButtons()
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
            ).show()
        }
    }

    private fun updateDateTimeButtons() {
        btnPickDate.text = dateFormat.format(calendar.time)
        btnPickTime.text = timeFormat.format(calendar.time)
    }

    private fun setupSaveButton() {
        btnSave.setOnClickListener {
            val title = etTitle.text?.toString()?.trim()
            val subject = actvSubject.text?.toString()?.trim()

            if (title.isNullOrEmpty()) {
                etTitle.error = "Title is required"
                return@setOnClickListener
            }

            if (subject.isNullOrEmpty()) {
                actvSubject.error = "Subject is required"
                return@setOnClickListener
            }

            val priority = when (rgPriority.checkedRadioButtonId) {
                R.id.rbLow -> Priority.LOW
                R.id.rbHigh -> Priority.HIGH
                else -> Priority.MEDIUM
            }

            val task = Task(
                title = title,
                description = etDescription.text?.toString()?.trim() ?: "",
                subject = subject,
                dueDate = calendar.time,
                priority = priority
            )

            TaskRepository.addTask(task)
            Toast.makeText(requireContext(), "Task saved!", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }
    }
}
