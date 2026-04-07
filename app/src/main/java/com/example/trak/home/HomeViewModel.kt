package com.example.trak.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.trak.data.local.AppDatabase
import com.example.trak.data.local.Habit
import com.example.trak.data.local.HabitCheckIn
import com.example.trak.data.local.TodoItem
import com.example.trak.habits.domain.HabitItem
import com.example.trak.habits.domain.buildHabitItems
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val todoDao = database.todoDao()
    private val habitDao = database.habitDao()

    private val selectedScreen = MutableStateFlow(HomeScreen.Tasks)
    private val isCreateCardVisible = MutableStateFlow(false)
    private val createText = MutableStateFlow("")
    private val todayEpochDay = MutableStateFlow(currentEpochDay())

    private val habits: StateFlow<List<HabitItem>> = combine(
        habitDao.getHabits(),
        habitDao.getCheckIns(),
        todayEpochDay
    ) { habits, checkIns, currentEpochDay ->
        buildHabitItems(
            habits = habits,
            checkIns = checkIns,
            todayEpochDay = currentEpochDay
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val uiState: StateFlow<HomeUiState> = combine(
        todoDao.getTodos(),
        habits,
        selectedScreen,
        isCreateCardVisible,
        createText
    ) { todos, habitItems, currentScreen, createCardVisible, currentCreateText ->
        HomeUiState(
            selectedScreen = currentScreen,
            isCreateCardVisible = createCardVisible,
            createText = currentCreateText,
            todos = todos,
            habits = habitItems
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    init {
        observeEpochDay()
    }

    fun selectScreen(screen: HomeScreen) {
        selectedScreen.value = screen
    }

    fun showCreateCard() {
        isCreateCardVisible.value = true
    }

    fun dismissCreateCard() {
        isCreateCardVisible.value = false
        createText.value = ""
    }

    fun updateCreateText(text: String) {
        createText.value = text
    }

    fun submitCreate() {
        val trimmedText = createText.value.trim()
        if (trimmedText.isEmpty()) {
            return
        }

        val currentScreen = selectedScreen.value
        dismissCreateCard()

        viewModelScope.launch {
            if (currentScreen == HomeScreen.Tasks) {
                todoDao.insertTodo(TodoItem(text = trimmedText))
            } else {
                habitDao.insertHabit(
                    Habit(
                        name = trimmedText,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun setTodoChecked(todo: TodoItem, checked: Boolean) {
        viewModelScope.launch {
            todoDao.updateTodo(todo.copy(isChecked = checked))
        }
    }

    fun deleteTodo(todo: TodoItem) {
        viewModelScope.launch {
            todoDao.deleteTodo(todo)
        }
    }

    fun setHabitChecked(habit: HabitItem, checked: Boolean) {
        val epochDay = todayEpochDay.value
        viewModelScope.launch {
            if (checked) {
                habitDao.insertCheckIn(
                    HabitCheckIn(
                        habitId = habit.id,
                        epochDay = epochDay
                    )
                )
            } else {
                habitDao.deleteCheckInForDay(
                    habitId = habit.id,
                    epochDay = epochDay
                )
            }
        }
    }

    fun deleteHabit(habit: HabitItem) {
        viewModelScope.launch {
            habitDao.deleteHabitById(habit.id)
        }
    }

    private fun observeEpochDay() {
        viewModelScope.launch {
            while (true) {
                delay(millisUntilNextLocalMidnight())
                todayEpochDay.value = currentEpochDay()
            }
        }
    }
}
