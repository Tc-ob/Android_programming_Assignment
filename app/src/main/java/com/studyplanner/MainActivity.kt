package com.studyplanner

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.studyplanner.ui.CalendarFragment
import com.studyplanner.ui.DashboardFragment
import com.studyplanner.ui.SettingsFragment
import com.studyplanner.ui.StatisticsFragment
import com.studyplanner.ui.TaskCreationFragment

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView
    private lateinit var fabAddTask: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bottomNav = findViewById(R.id.bottomNavigation)
        fabAddTask = findViewById(R.id.fabAddTask)

        // Show Dashboard by default
        if (savedInstanceState == null) {
            showFragment(DashboardFragment(), addToBackStack = false)
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> {
                    showFragment(DashboardFragment(), addToBackStack = false)
                    true
                }
                R.id.nav_tasks -> {
                    showFragment(TaskCreationFragment(), addToBackStack = false)
                    true
                }
                R.id.nav_calendar -> {
                    showFragment(CalendarFragment(), addToBackStack = false)
                    true
                }
                R.id.nav_stats -> {
                    showFragment(StatisticsFragment(), addToBackStack = false)
                    true
                }
                R.id.nav_settings -> {
                    showFragment(SettingsFragment(), addToBackStack = false)
                    true
                }
                else -> false
            }
        }

        fabAddTask.setOnClickListener {
            showFragment(TaskCreationFragment(), addToBackStack = true)
        }
    }

    private fun showFragment(fragment: androidx.fragment.app.Fragment, addToBackStack: Boolean) {
        val transaction = supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )
            .replace(R.id.fragmentContainer, fragment)

        if (addToBackStack) {
            transaction.addToBackStack(null)
        }

        transaction.commit()
    }
}
