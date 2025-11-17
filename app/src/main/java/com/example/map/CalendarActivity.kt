package com.example.map

import android.content.Intent
import android.os.Bundle
import android.widget.CalendarView
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class CalendarActivity : AppCompatActivity() {

    private lateinit var calendarView: CalendarView
    private lateinit var tvMonthYear: TextView
    private lateinit var tvSelectedDate: TextView
    private lateinit var btnPrevMonth: ImageButton
    private lateinit var btnNextMonth: ImageButton
    private lateinit var calendar: Calendar
    private lateinit var monthYearFormat: SimpleDateFormat
    private lateinit var dateFormat: SimpleDateFormat

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            setContentView(R.layout.activity_calendar)

            initializeViews()
            setupCalendar()
            setupListeners()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error loading calendar: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun initializeViews() {
        calendarView = findViewById(R.id.calendarView)
        tvMonthYear = findViewById(R.id.tvMonthYear)
        tvSelectedDate = findViewById(R.id.tvSelectedDate)
        btnPrevMonth = findViewById(R.id.btnPrevMonth)
        btnNextMonth = findViewById(R.id.btnNextMonth)

        calendar = Calendar.getInstance()
        monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        dateFormat = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault())
    }

    private fun setupCalendar() {
        updateMonthYearDisplay()
        calendarView.date = calendar.timeInMillis
    }

    private fun setupListeners() {
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            calendar.set(year, month, dayOfMonth)
            val selectedDate = dateFormat.format(calendar.time)
            tvSelectedDate.text = selectedDate

            // Open diary entry for this date
            openDiaryEntry(year, month, dayOfMonth)
        }

        btnPrevMonth.setOnClickListener {
            calendar.add(Calendar.MONTH, -1)
            updateCalendarDisplay()
        }

        btnNextMonth.setOnClickListener {
            calendar.add(Calendar.MONTH, 1)
            updateCalendarDisplay()
        }
    }

    private fun updateCalendarDisplay() {
        calendarView.date = calendar.timeInMillis
        updateMonthYearDisplay()
    }

    private fun updateMonthYearDisplay() {
        val monthYear = monthYearFormat.format(calendar.time)
        tvMonthYear.text = monthYear
    }

    private fun openDiaryEntry(year: Int, month: Int, dayOfMonth: Int) {
        val intent = Intent(this, DiaryEntryActivity::class.java)
        intent.putExtra("year", year)
        intent.putExtra("month", month)
        intent.putExtra("day", dayOfMonth)
        startActivity(intent)
    }
}