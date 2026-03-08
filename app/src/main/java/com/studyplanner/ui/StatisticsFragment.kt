package com.studyplanner.ui

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.studyplanner.R
import com.studyplanner.data.TaskRepository

class StatisticsFragment : Fragment() {

    private lateinit var tvCompletionRate: TextView
    private lateinit var tvHoursStudied: TextView
    private lateinit var tvStreakStat: TextView
    private lateinit var rvSubjectStats: RecyclerView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? =
        inflater.inflate(R.layout.fragment_statistics, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvCompletionRate = view.findViewById(R.id.tvCompletionRate)
        tvHoursStudied = view.findViewById(R.id.tvHoursStudied)
        tvStreakStat = view.findViewById(R.id.tvStreakStat)
        rvSubjectStats = view.findViewById(R.id.rvSubjectStats)

        loadStats()
        setupSubjectBreakdown()
    }

    private fun loadStats() {
        val rate = TaskRepository.getCompletionRate().toInt()
        tvCompletionRate.text = "$rate%"
        tvHoursStudied.text = "${TaskRepository.getTotalHoursThisWeek()}h"
        tvStreakStat.text = "${TaskRepository.getStudyStreak()}🔥"
    }

    private fun setupSubjectBreakdown() {
        val breakdown = TaskRepository.getSubjectBreakdown()
        val total = breakdown.values.sum().toFloat()

        rvSubjectStats.layoutManager = LinearLayoutManager(requireContext())
        rvSubjectStats.adapter = SubjectStatAdapter(breakdown, total)
    }
}

class SubjectStatAdapter(
    private val data: Map<String, Int>,
    private val total: Float
) : RecyclerView.Adapter<SubjectStatAdapter.VH>() {

    private val colors = listOf("#E94560", "#4CAF88", "#FFB347", "#6C8EBF", "#A780E8", "#FF6B6B")
    private val entries = data.entries.toList()

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvSubjectName)
        val tvCount: TextView = view.findViewById(R.id.tvSubjectCount)
        val tvPercent: TextView = view.findViewById(R.id.tvSubjectPercent)
        val progressBar: View = view.findViewById(R.id.viewSubjectProgress)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_subject_stat, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val entry = entries[position]
        val percent = if (total > 0) (entry.value / total * 100).toInt() else 0
        val color = Color.parseColor(colors[position % colors.size])

        holder.tvName.text = entry.key
        holder.tvCount.text = "${entry.value} tasks"
        holder.tvPercent.text = "$percent%"
        holder.progressBar.layoutParams.width = (holder.progressBar.parent as View)
            .let { (it.width * percent / 100) }
        holder.progressBar.setBackgroundColor(color)
        holder.tvName.setTextColor(color)
    }

    override fun getItemCount() = entries.size
}
