package com.example.trak.habits.domain

import com.example.trak.data.local.Habit
import com.example.trak.data.local.HabitCheckIn

fun buildHabitItems(
    habits: List<Habit>,
    checkIns: List<HabitCheckIn>,
    todayEpochDay: Long
): List<HabitItem> {
    val completedDaysByHabit = checkIns
        .groupBy { it.habitId }
        .mapValues { (_, entries) -> entries.map { it.epochDay }.toSet() }

    return habits.map { habit ->
        val completedDays = completedDaysByHabit[habit.id].orEmpty()
        HabitItem(
            id = habit.id,
            name = habit.name,
            streakCount = calculateStreak(
                completedDays = completedDays,
                todayEpochDay = todayEpochDay
            ),
            isCompletedToday = todayEpochDay in completedDays
        )
    }
}

fun calculateStreak(
    completedDays: Set<Long>,
    todayEpochDay: Long
): Int {
    if (completedDays.isEmpty()) {
        return 0
    }

    var streak = 0
    var day = if (todayEpochDay in completedDays) {
        todayEpochDay
    } else {
        todayEpochDay - 1
    }

    while (day in completedDays) {
        streak += 1
        day -= 1
    }

    return streak
}
