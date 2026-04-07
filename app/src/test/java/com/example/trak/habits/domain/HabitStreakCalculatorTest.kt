package com.example.trak.habits.domain

import com.example.trak.data.local.Habit
import com.example.trak.data.local.HabitCheckIn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HabitStreakCalculatorTest {
    @Test
    fun calculateStreak_returnsZeroWhenThereAreNoCheckIns() {
        assertEquals(0, calculateStreak(emptySet(), todayEpochDay = 20))
    }

    @Test
    fun calculateStreak_countsConsecutiveDaysIncludingToday() {
        val completedDays = setOf(18L, 19L, 20L)

        assertEquals(3, calculateStreak(completedDays, todayEpochDay = 20))
    }

    @Test
    fun calculateStreak_countsConsecutiveDaysUpToYesterdayWhenTodayIsMissing() {
        val completedDays = setOf(17L, 18L, 19L)

        assertEquals(3, calculateStreak(completedDays, todayEpochDay = 20))
    }

    @Test
    fun calculateStreak_stopsAtTheFirstGap() {
        val completedDays = setOf(15L, 17L, 18L, 20L)

        assertEquals(1, calculateStreak(completedDays, todayEpochDay = 20))
    }

    @Test
    fun buildHabitItems_mapsCompletionAndStreakPerHabit() {
        val habits = listOf(
            Habit(id = 1, name = "Read", createdAt = 100),
            Habit(id = 2, name = "Walk", createdAt = 200)
        )
        val checkIns = listOf(
            HabitCheckIn(habitId = 1, epochDay = 19),
            HabitCheckIn(habitId = 1, epochDay = 20),
            HabitCheckIn(habitId = 2, epochDay = 18)
        )

        val items = buildHabitItems(
            habits = habits,
            checkIns = checkIns,
            todayEpochDay = 20
        )

        assertEquals(2, items.size)
        assertEquals("Read", items[0].name)
        assertEquals(2, items[0].streakCount)
        assertTrue(items[0].isCompletedToday)
        assertEquals("Walk", items[1].name)
        assertEquals(0, items[1].streakCount)
        assertFalse(items[1].isCompletedToday)
    }
}
