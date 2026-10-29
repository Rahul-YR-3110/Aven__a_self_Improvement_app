package com.example.anchor.data.local.daos

import androidx.room.*
import com.example.anchor.data.local.entities.HabitEntity
import com.example.anchor.data.local.entities.HabitRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY createdAt DESC")
    fun getAllHabits(): Flow<List<HabitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity)

    @Delete
    suspend fun deleteHabit(habit: HabitEntity)

    @Query("UPDATE habits SET streak = :streak WHERE id = :habitId")
    suspend fun updateStreak(habitId: String, streak: Int)

    @Query("UPDATE habits SET streak = streak + 1 WHERE id = :habitId")
    suspend fun incrementStreak(habitId: String)


    // --- DAILY HABIT RECORDS QUERIES ---
    @Query("SELECT * FROM habit_records WHERE date BETWEEN :startDate AND :endDate")
    fun getRecordsForDateRange(startDate: String, endDate: String): Flow<List<HabitRecordEntity>>

    @Query("SELECT * FROM habit_records WHERE habitId = :habitId AND date BETWEEN :startDate AND :endDate")
    fun getRecordsForHabit(habitId: String, startDate: String, endDate: String): Flow<List<HabitRecordEntity>>

    @Upsert
    suspend fun upsertRecord(record: HabitRecordEntity)
    @Query("DELETE FROM habit_records WHERE date < :currentWeekStartDate")
    suspend fun deleteRecordsOlderThan(currentWeekStartDate: String)
}
