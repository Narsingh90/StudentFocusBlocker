package com.example.studentfocusblocker

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)

        findViewById<Button>(R.id.btnPermission).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(this, "Student Focus Blocker ko ON karein", Toast.LENGTH_LONG).show()
        }

        findViewById<Button>(R.id.btnTest).setOnClickListener { startFocusTimer(2) }
        findViewById<Button>(R.id.btn25Min).setOnClickListener { startFocusTimer(25) }
        findViewById<Button>(R.id.btn50Min).setOnClickListener { startFocusTimer(50) }
        findViewById<Button>(R.id.btn120Min).setOnClickListener { startFocusTimer(120) }

        updateStatusText()
    }

    override fun onResume() {
        super.onResume()
        updateStatusText()
    }

    private fun startFocusTimer(minutes: Int) {
        val endTime = System.currentTimeMillis() + (minutes * 60 * 1000L)
        val prefs = getSharedPreferences("FocusPrefs", Context.MODE_PRIVATE)
        prefs.edit().putLong("end_time", endTime).apply()

        updateStatusText()
        Toast.makeText(this, "$minutes min ka Focus Mode shuru ho gaya!", Toast.LENGTH_SHORT).show()
    }

    private fun updateStatusText() {
        val prefs = getSharedPreferences("FocusPrefs", Context.MODE_PRIVATE)
        val endTime = prefs.getLong("end_time", 0L)
        if (System.currentTimeMillis() < endTime) {
            val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
            tvStatus.text = "Focus Active: ${sdf.format(Date(endTime))} tak block hai"
        } else {
            tvStatus.text = "Status: Inactive (Koi timer nahi chal raha)"
        }
    }
}
