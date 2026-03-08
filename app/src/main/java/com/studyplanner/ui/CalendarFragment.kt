package com.studyplanner.ui

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.gridlayout.widget.GridLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.studyplanner.R
import com.studyplanner.adapter.TaskAdapter
import com.studyplanner.data.TaskRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class CalendarFragment : Fragment() {

    private lateinit var tvCurrentMonth: TextView
    private lateinit var btnPrev: ImageButton
    private lateinit var btnNext: ImageButton
    private lateinit var calendarGrid: GridLayout
    private lateinit var tvSelectedDate: TextView
    private lateinit var tvTaskCount: TextView
    private lateinit var rvCalendarTasks: RecyclerView
    private lateinit var taskAdapter: TaskAdapter

    private val displayCal = Calendar.getInstance()
    private var selectedDate: Date = Date()
    private val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    private val dayFormat = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? =
        inflater.inflate(R.layout.fragment_calendar, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvCurrentMonth = view.findViewById(R.id.tvCurrentMonth)
        btnPrev = view.findViewById(R.id.btnPrevMonth)
        btnNext = view.findViewById(R.id.btnNextMonth)
        calendarGrid = view.findViewById(R.id.calendarGrid)
        tvSelectedDate = view.findViewById(R.id.tvSelectedDate)
        tvTaskCount = view.findViewById(R.id.tvTaskCountBadge)
        rvCalendarTasks = view.findViewById(R.id.rvCalendarTasks)

        setupRecyclerView()
        renderCalendar()

        btnPrev.setOnClickListener {
            displayCal.add(Calendar.MONTH, -1)
            renderCalendar()
        }

        btnNext.setOnClickListener {
            displayCal.add(Calendar.MONTH, 1)
            renderCalendar()
        }
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            tasks = TaskRepository.getTasksForDate(selectedDate),
            onCheckedChanged = { task, _ ->
                TaskRepository.toggleTaskCompletion(task.id)
                refreshTaskList()
            }
        )
        rvCalendarTasks.layoutManager = LinearLayoutManager(requireContext())
        rvCalendarTasks.adapter = taskAdapter
        updateTasksForDate(selectedDate)
    }

    private fun renderCalendar() {
        tvCurrentMonth.text = monthFormat.format(displayCal.time)
        calendarGrid.removeAllViews()

        val tempCal = displayCal.clone() as Calendar
        tempCal.set(Calendar.DAY_OF_MONTH, 1)
        val firstDayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK) - 1
        val daysInMonth = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)

        val today = Calendar.getInstance()

        // Add empty cells before first day
        repeat(firstDayOfWeek) {
            addDayCell("", null, false, false)
        }

        for (day in 1..daysInMonth) {
            tempCal.set(Calendar.DAY_OF_MONTH, day)
            val isToday = tempCal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                    tempCal.get(Calendar.MONTH) == today.get(Calendar.MONTH) &&
                    tempCal.get(Calendar.DAY_OF_MONTH) == today.get(Calendar.DAY_OF_MONTH)
            val hasTasks = TaskRepository.getTasksForDate(tempCal.time).isNotEmpty()
            val dateCopy = tempCal.time.clone() as Date
            addDayCell(day.toString(), dateCopy, isToday, hasTasks)
        }
    }

    private fun addDayCell(label: String, date: Date?, isToday: Boolean, hasTasks: Boolean) {
        val tv = TextView(requireContext()).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = 14f
            val size = (48 * resources.displayMetrics.density).toInt()
            layoutParams = GridLayout.LayoutParams().apply {
                width = 0
                height = size
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            }

            when {
                isToday -> {
                    setTextColor(Color.WHITE)
                    setBackgroundColor(Color.parseColor("#E94560"))
                }
                hasTasks -> {
                    setTextColor(Color.parseColor("#E94560"))
                    setTypeface(null, android.graphics.Typeface.BOLD)
                }
                else -> setTextColor(Color.parseColor("#8A9BB8"))
            }

            if (date != null) {
                setOnClickListener {
                    selectedDate = date
                    updateTasksForDate(date)
                }
            }
        }
        calendarGrid.addView(tv)
    }

    private fun updateTasksForDate(date: Date) {
        val tasks = TaskRepository.getTasksForDate(date)
        tvSelectedDate.text = dayFormat.format(date)
        tvTaskCount.text = "${tasks.size} task${if (tasks.size != 1) "s" else ""}"
        taskAdapter.updateTasks(tasks)
    }

    private fun refreshTaskList() {
        updateTasksForDate(selectedDate)
    }
}
