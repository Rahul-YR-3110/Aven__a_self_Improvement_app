package com.example.anchor.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.anchor.data.local.entities.HabitEntity
import com.example.anchor.data.local.entities.HabitRecordEntity
import com.example.anchor.data.repository.AnchorRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.UUID

data class HabitItemUiState(
    val habit: HabitEntity,
    val recordsByDate: Map<String, HabitRecordEntity> = emptyMap()
)

data class HabitUiState(
    val habits: List<HabitItemUiState> = emptyList(),
    val currentWeekMonday: LocalDate = LocalDate.now().with(DayOfWeek.MONDAY)
)

class HabitViewModel(private val repository: AnchorRepository) : ViewModel() {

    private val currentWeekMonday = LocalDate.now().with(DayOfWeek.MONDAY)
    private val currentWeekSunday = currentWeekMonday.plusDays(6)

    init {
        viewModelScope.launch {
            repository.deleteRecordsOlderThan(currentWeekMonday.toString())
        }
    }

    val habitUiState: StateFlow<HabitUiState> = combine(
        repository.getAllHabitsStream(),
        repository.getRecordsForDateRange(currentWeekMonday.toString(), currentWeekSunday.toString())
    ) { habits, records ->
        val recordsByHabitAndDate = records.groupBy { it.habitId }
            .mapValues { entry -> entry.value.associateBy { it.date } }

        val habitItems = habits.map { habit ->
            HabitItemUiState(
                habit = habit,
                recordsByDate = recordsByHabitAndDate[habit.id] ?: emptyMap()
            )
        }

        HabitUiState(
            habits = habitItems,
            currentWeekMonday = currentWeekMonday
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HabitUiState()
    )

    fun addHabit(title: String, dailyTarget: Int = 1) {
        viewModelScope.launch {
            repository.insertHabit(HabitEntity(title = title, dailyTarget = dailyTarget))
        }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
        }
    }

    fun onDayTapped(habit: HabitEntity, date: LocalDate) {
        viewModelScope.launch {
            val dateString = date.toString()
            val currentWeekRecords = habitUiState.value.habits
                .find { it.habit.id == habit.id }
                ?.recordsByDate
            val existingRecord = currentWeekRecords?.get(dateString)

            val currentCount = existingRecord?.completedCount ?: 0
            val target = habit.dailyTarget

            val newCount = if (currentCount < target) currentCount + 1 else 0
            val isCompletedNow = newCount >= target

            val updatedRecord = HabitRecordEntity(
                id = existingRecord?.id ?: UUID.randomUUID().toString(),
                habitId = habit.id,
                date = dateString,
                completedCount = newCount,
                isCompleted = isCompletedNow
            )
            repository.upsertHabitRecord(updatedRecord)

            // Increment streak if completed today
            if (isCompletedNow && currentCount < target && date == LocalDate.now()) {
                repository.incrementStreak(habit.id)
            }
        }
    }
}
