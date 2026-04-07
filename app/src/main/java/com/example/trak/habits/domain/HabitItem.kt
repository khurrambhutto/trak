package com.example.trak.habits.domain

data class HabitItem(
    val id: Long,
    val name: String,
    val streakCount: Int,
    val isCompletedToday: Boolean
)
