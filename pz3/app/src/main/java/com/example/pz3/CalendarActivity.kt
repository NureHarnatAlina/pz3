package com.example.pz3

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.pz3.databinding.ActivityCalendarBinding
import com.example.pz3.databinding.CalendarDayBinding
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import com.kizitonwose.calendar.core.nextMonth
import com.kizitonwose.calendar.core.previousMonth
import com.kizitonwose.calendar.view.MonthDayBinder
import com.kizitonwose.calendar.view.ViewContainer
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

class CalendarActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCalendarBinding

    private val eventsByDate = mutableMapOf<LocalDate, MutableList<String>>()
    private var selectedDate: LocalDate = LocalDate.now()

    private lateinit var adapter: ArrayAdapter<String>
    private val shownEvents = mutableListOf<String>()

    private val uk = Locale("uk")
    private val titleFormatter = DateTimeFormatter.ofPattern("LLLL yyyy", uk)
    private val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy", uk)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCalendarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        title = getString(R.string.menu_calendar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, shownEvents)
        binding.listEvents.adapter = adapter

        setupWeekdayTitles()
        setupCalendar()
        setupControls()

        showEventsForSelectedDate()
    }

    private fun setupWeekdayTitles() {
        binding.weekdayTitles.removeAllViews()
        for (dayOfWeek in daysOfWeek()) {
            val tv = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
                gravity = Gravity.CENTER
                text = dayOfWeek.getDisplayName(TextStyle.SHORT, uk)
            }
            binding.weekdayTitles.addView(tv)
        }
    }

    private fun setupCalendar() {
        val currentMonth = YearMonth.now()
        binding.calendarView.setup(
            currentMonth.minusMonths(12),
            currentMonth.plusMonths(12),
            firstDayOfWeekFromLocale()
        )
        binding.calendarView.scrollToMonth(currentMonth)

        binding.calendarView.dayBinder = object : MonthDayBinder<DayViewContainer> {
            override fun create(view: View) = DayViewContainer(view)

            override fun bind(container: DayViewContainer, data: CalendarDay) {
                container.day = data
                val dayText = container.binding.dayText
                val eventDot = container.binding.eventDot

                dayText.text = data.date.dayOfMonth.toString()

                if (data.position == DayPosition.MonthDate) {
                    dayText.visibility = View.VISIBLE
                    val hasEvents = eventsByDate[data.date]?.isNotEmpty() == true

                    if (data.date == selectedDate) {
                        dayText.setBackgroundResource(R.drawable.bg_selected_day)
                        dayText.setTextColor(Color.WHITE)
                    } else {
                        dayText.background = null
                        dayText.setTextColor(Color.BLACK)
                    }

                    eventDot.visibility = if (hasEvents) View.VISIBLE else View.INVISIBLE
                } else {
                    dayText.visibility = View.INVISIBLE
                    eventDot.visibility = View.INVISIBLE
                }
            }
        }

        binding.calendarView.monthScrollListener = { month ->
            binding.textMonthTitle.text =
                month.yearMonth.format(titleFormatter).replaceFirstChar { it.uppercase(uk) }
        }
    }

    private fun setupControls() {
        binding.btnPrevMonth.setOnClickListener {
            binding.calendarView.findFirstVisibleMonth()?.let {
                binding.calendarView.smoothScrollToMonth(it.yearMonth.previousMonth)
            }
        }
        binding.btnNextMonth.setOnClickListener {
            binding.calendarView.findFirstVisibleMonth()?.let {
                binding.calendarView.smoothScrollToMonth(it.yearMonth.nextMonth)
            }
        }
        binding.btnAdd.setOnClickListener { addEvent() }
    }

    private fun selectDate(date: LocalDate) {
        if (selectedDate == date) return
        val previous = selectedDate
        selectedDate = date
        binding.calendarView.notifyDateChanged(previous)
        binding.calendarView.notifyDateChanged(date)
        showEventsForSelectedDate()
    }

    private fun addEvent() {
        val text = binding.editEvent.text.toString().trim()
        if (text.isEmpty()) {
            binding.editEvent.error = getString(R.string.error_event_empty)
            return
        }

        eventsByDate.getOrPut(selectedDate) { mutableListOf() }.add(text)
        binding.editEvent.text.clear()
        binding.calendarView.notifyDateChanged(selectedDate)
        showEventsForSelectedDate()
    }

    private fun showEventsForSelectedDate() {
        binding.textSelectedDate.text =
            getString(R.string.events_for, selectedDate.format(dateFormatter))

        val events = eventsByDate[selectedDate] ?: emptyList()
        shownEvents.clear()
        shownEvents.addAll(events)
        adapter.notifyDataSetChanged()

        binding.textEmpty.visibility = if (events.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    inner class DayViewContainer(view: View) : ViewContainer(view) {
        val binding = CalendarDayBinding.bind(view)
        lateinit var day: CalendarDay

        init {
            view.setOnClickListener {
                if (day.position == DayPosition.MonthDate) {
                    selectDate(day.date)
                }
            }
        }
    }
}
