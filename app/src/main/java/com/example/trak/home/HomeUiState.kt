package com.example.trak.home

import com.example.trak.data.local.TodoItem
import com.example.trak.habits.domain.HabitItem

enum class HomeScreen(val title: String) {
    Tasks("Tasks"),
    Habits("Habits")
}

data class HomeUiState(
    val selectedScreen: HomeScreen = HomeScreen.Tasks,
    val isCreateCardVisible: Boolean = false,
    val createText: String = "",
    val todos: List<TodoItem> = emptyList(),
    val habits: List<HabitItem> = emptyList()
)
