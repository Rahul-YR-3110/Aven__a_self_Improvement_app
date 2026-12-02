package com.example.anchor.ui.provider

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.anchor.AnchorApplication
import com.example.anchor.data.local.entity.HabitEntity
import com.example.anchor.data.local.entity.HabitRecordEntity
import com.example.anchor.data.local.entity.JournalEntity
import com.example.anchor.data.local.entity.TaskEntitiy
import com.example.anchor.data.repository.AnchorRepository
import com.example.anchor.ui.viewmodel.HabitViewModel
import com.example.anchor.ui.viewmodel.JournalViewModel
import com.example.anchor.ui.viewmodel.TaskViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Provides Factory to create instance of ViewModel for the entire Anchor app
 */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        // Initializer for JournalViewModel
        initializer {
            JournalViewModel(anchorApplication()?.container?.anchorRepository ?: PreviewAnchorRepository)
        }
        // Initializer for HabitViewModel
        initializer {
            HabitViewModel(anchorApplication()?.container?.anchorRepository ?: PreviewAnchorRepository)
        }
        // Initializer for TaskViewModel
        initializer {
            TaskViewModel(anchorApplication()?.container?.anchorRepository ?: PreviewAnchorRepository)
        }
    }
}

private object PreviewAnchorRepository : AnchorRepository {
    override fun getAllJournalsStream(): Flow<List<JournalEntity>> = flowOf(emptyList())
    override suspend fun insertJournal(journal: JournalEntity) {}
    override suspend fun deleteJournal(journal: JournalEntity) {}

    override fun getAllHabitsStream(): Flow<List<HabitEntity>> = flowOf(emptyList())
    override suspend fun insertHabit(habit: HabitEntity) {}
    override suspend fun deleteHabit(habit: HabitEntity) {}

    override suspend fun incrementStreak(habitId: String) {}

    override fun getRecordsForDateRange(startDate: String, endDate: String): Flow<List<HabitRecordEntity>> = flowOf(emptyList())
    override suspend fun upsertHabitRecord(record: HabitRecordEntity) {}
    override suspend fun deleteRecordsOlderThan(currentWeekStartDate: String) {}

    override fun getAllTasks(): Flow<List<TaskEntitiy>> = flowOf(emptyList())
    override suspend fun insertTask(task: TaskEntitiy) {}
    override suspend fun deleteTask(task: TaskEntitiy) {}
}

/**
 * Extension function that queries for [android.app.Application] object and returns an instance of
 * [AnchorApplication].
 */
fun CreationExtras.anchorApplication(): AnchorApplication? =
    this[AndroidViewModelFactory.APPLICATION_KEY] as? AnchorApplication
