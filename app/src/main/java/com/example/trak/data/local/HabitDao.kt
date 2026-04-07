package com.example.trak.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY createdAt DESC, id DESC")
    fun getHabits(): Flow<List<Habit>>

    @Query("SELECT * FROM habit_checkins")
    fun getCheckIns(): Flow<List<HabitCheckIn>>

    @Insert
    suspend fun insertHabit(habit: Habit)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCheckIn(checkIn: HabitCheckIn)

    @Query("DELETE FROM habit_checkins WHERE habitId = :habitId AND epochDay = :epochDay")
    suspend fun deleteCheckInForDay(habitId: Long, epochDay: Long)

    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun deleteHabitById(habitId: Long)
}
