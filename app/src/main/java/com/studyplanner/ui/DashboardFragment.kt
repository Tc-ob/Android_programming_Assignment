package com.studyplanner.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.studyplanner.R
import com.studyplanner.adapter.TaskAdapter
import com.studyplanner.data.TaskRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DashboardFragment : Fragment() {

    private lateinit var tvGreeting: TextView
    private lateinit var tvTaskCount: TextView
    private lateinit var tvStreakCount: TextView
    private lateinit var tvProgressPercent: TextView
    private lateinit var progressToday: ProgressBar
    private lateinit var rvUpcomingTasks: RecyclerView
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_dashboard, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvGreeting = view.findViewById(R.id.tvGreeting)
        tvTaskCount = view.findViewById(R.id.tvTaskCount)
        tvStreakCount = view.findViewById(R.id.tvStreakCount)
        tvProgressPercent = view.findViewById(R.id.tvProgressPercent)
        progressToday = view.findViewById(R.id.progressToday)
        rvUpcomingTasks = view.findViewById(R.id.rvUpcomingTasks)

        setupGreeting()
        setupStats()
        setupRecyclerView()
    }

    override fun onResume() {
        super.onResume()
        refreshData()
    }

    private fun setupGreeting() {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greeting = when {
            hour < 12 -> "Good Morning ☀️"
            hour < 17 -> "Good Afternoon 👋"
            else -> "Good Evening 🌙"
        }
        tvGreeting.text = greeting
    }

    private fun setupStats() {
        val todayTasks = TaskRepository.getTodayTasks()
        val completed = TaskRepository.getCompletedTodayCount()
        val total = todayTasks.size
        val progress = if (total > 0) (completed * 100) / total else 0

        tvTaskCount.text = total.toString()
        tvStreakCount.text = "${TaskRepository.getStudyStreak()}🔥"
        tvProgressPercent.text = "$progress%"
        progressToday.progress = progress
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            tasks = TaskRepository.getUpcomingTasks(),
            onCheckedChanged = { task, isChecked ->
                if (task.isCompleted != isChecked) {
                    TaskRepository.toggleTaskCompletion(task.id)
                    refreshData()
                }
            },
            onTaskClick = { task ->
                // Navigate to task detail / edit
            }
        )
        rvUpcomingTasks.layoutManager = LinearLayoutManager(requireContext())
        rvUpcomingTasks.adapter = taskAdapter
    }

    private fun refreshData() {
        setupStats()
        taskAdapter.updateTasks(TaskRepository.getUpcomingTasks())
    }
}
