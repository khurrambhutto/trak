package com.example.trak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.trak.data.local.AppDatabase
import com.example.trak.data.local.Habit
import com.example.trak.data.local.HabitCheckIn
import com.example.trak.data.local.TodoItem
import com.example.trak.ui.theme.NothingRed
import com.example.trak.ui.theme.TrakTheme
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class HomeScreen(val title: String) {
    Tasks("Tasks"),
    Habits("Habits")
}

private data class HabitItem(
    val id: Long,
    val name: String,
    val streakCount: Int,
    val isCompletedToday: Boolean
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TrakTheme {
                TodoApp(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TodoApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val database = remember(context) { AppDatabase.getDatabase(context) }
    val todoDao = remember(database) { database.todoDao() }
    val habitDao = remember(database) { database.habitDao() }
    val todos by todoDao.getTodos().collectAsState(initial = emptyList())
    val habits by habitDao.getHabits().collectAsState(initial = emptyList())
    val habitCheckIns by habitDao.getCheckIns().collectAsState(initial = emptyList())
    val todayEpochDay by rememberCurrentEpochDay()
    val coroutineScope = rememberCoroutineScope()
    var selectedScreen by remember { mutableStateOf(HomeScreen.Tasks) }
    var showCreateCard by remember { mutableStateOf(false) }
    var createText by remember { mutableStateOf("") }
    val habitItems = buildHabitItems(
        habits = habits,
        checkIns = habitCheckIns,
        todayEpochDay = todayEpochDay
    )
    val createBottomPadding = if (showCreateCard) 84.dp else 24.dp

    fun dismissCreateCard() {
        showCreateCard = false
        createText = ""
    }

    fun submitCreate() {
        val trimmedText = createText.trim()
        if (trimmedText.isEmpty()) {
            return
        }

        if (selectedScreen == HomeScreen.Tasks) {
            coroutineScope.launch {
                todoDao.insertTodo(TodoItem(text = trimmedText))
            }
        } else {
            coroutineScope.launch {
                habitDao.insertHabit(
                    Habit(
                        name = trimmedText,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
        }

        dismissCreateCard()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = selectedScreen.title.uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            if (!showCreateCard) {
                NothingDock(
                    selectedScreen = selectedScreen,
                    onTasksClick = { selectedScreen = HomeScreen.Tasks },
                    onHabitsClick = { selectedScreen = HomeScreen.Habits },
                    onAddClick = { showCreateCard = true }
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedScreen) {
                HomeScreen.Tasks -> {
                    TasksScreen(
                        todos = todos,
                        modifier = Modifier.fillMaxSize(),
                        bottomPadding = createBottomPadding,
                        onCheckedChange = { todo, checked ->
                            coroutineScope.launch {
                                todoDao.updateTodo(todo.copy(isChecked = checked))
                            }
                        },
                        onDelete = { todo ->
                            coroutineScope.launch {
                                todoDao.deleteTodo(todo)
                            }
                        }
                    )
                }

                HomeScreen.Habits -> {
                    HabitsScreen(
                        habits = habitItems,
                        modifier = Modifier.fillMaxSize(),
                        bottomPadding = createBottomPadding,
                        onCheckedChange = { habit, checked ->
                            coroutineScope.launch {
                                if (checked) {
                                    habitDao.insertCheckIn(
                                        HabitCheckIn(
                                            habitId = habit.id,
                                            epochDay = todayEpochDay
                                        )
                                    )
                                } else {
                                    habitDao.deleteCheckInForDay(
                                        habitId = habit.id,
                                        epochDay = todayEpochDay
                                    )
                                }
                            }
                        },
                        onDelete = { habit ->
                            coroutineScope.launch {
                                habitDao.deleteHabitById(habit.id)
                            }
                        }
                    )
                }
            }

            AnimatedVisibility(
                visible = showCreateCard,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
                    .imePadding()
            ) {
                QuickCreateCard(
                    screen = selectedScreen,
                    text = createText,
                    onTextChange = { createText = it },
                    onDismiss = ::dismissCreateCard,
                    onSubmit = ::submitCreate
                )
            }
        }
    }
}

@Composable
private fun NothingDock(
    selectedScreen: HomeScreen,
    onTasksClick: () -> Unit,
    onHabitsClick: () -> Unit,
    onAddClick: () -> Unit
) {
    val divider = MaterialTheme.colorScheme.outline
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HorizontalDivider(thickness = 1.dp, color = divider)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                DockTab(
                    label = "TASKS",
                    icon = Icons.Outlined.FormatListBulleted,
                    selected = selectedScreen == HomeScreen.Tasks,
                    onClick = onTasksClick
                )
            }
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                FloatingActionButton(
                    onClick = onAddClick,
                    modifier = Modifier.size(52.dp),
                    shape = CircleShape,
                    containerColor = NothingRed,
                    contentColor = Color.White,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 4.dp
                    )
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Create")
                }
            }
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                DockTab(
                    label = "HABITS",
                    icon = Icons.Outlined.Repeat,
                    selected = selectedScreen == HomeScreen.Habits,
                    onClick = onHabitsClick
                )
            }
        }
    }
}

@Composable
private fun DockTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val active = MaterialTheme.colorScheme.onBackground
    val idle = MaterialTheme.colorScheme.onSurfaceVariant
    val color = if (selected) active else idle
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .size(if (selected) 4.dp else 0.dp, 4.dp)
                .background(if (selected) NothingRed else Color.Transparent, CircleShape)
        )
    }
}

@Composable
private fun TasksScreen(
    todos: List<TodoItem>,
    modifier: Modifier = Modifier,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onCheckedChange: (TodoItem, Boolean) -> Unit,
    onDelete: (TodoItem) -> Unit
) {
    LazyColumn(
        modifier = modifier.padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(todos, key = { it.id }) { todo ->
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Checkbox(
                            checked = todo.isChecked,
                            onCheckedChange = { checked ->
                                onCheckedChange(todo, checked)
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = NothingRed,
                                uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                checkmarkColor = Color.White
                            )
                        )
                        Text(
                            text = todo.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (todo.isChecked) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            textDecoration = if (todo.isChecked) {
                                TextDecoration.LineThrough
                            } else {
                                null
                            }
                        )
                    }
                    IconButton(
                        onClick = { onDelete(todo) },
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Delete")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HabitsScreen(
    habits: List<HabitItem>,
    modifier: Modifier = Modifier,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onCheckedChange: (HabitItem, Boolean) -> Unit,
    onDelete: (HabitItem) -> Unit
) {
    var pendingDeleteHabit by remember { mutableStateOf<HabitItem?>(null) }

    LazyColumn(
        modifier = modifier.padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (habits.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "NO HABITS YET",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "TAP THE RED BUTTON TO ADD ONE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
            }
        } else {
            items(habits, key = { it.id }) { habit ->
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { value ->
                        if (value == SwipeToDismissBoxValue.StartToEnd) {
                            pendingDeleteHabit = habit
                        }
                        false
                    }
                )

                SwipeToDismissBox(
                    state = dismissState,
                    enableDismissFromStartToEnd = true,
                    enableDismissFromEndToStart = false,
                    backgroundContent = {
                        HabitDeleteBackground()
                    }
                ) {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Checkbox(
                                    checked = habit.isCompletedToday,
                                    onCheckedChange = { checked ->
                                        onCheckedChange(habit, checked)
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = NothingRed,
                                        uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        checkmarkColor = Color.White
                                    )
                                )
                                Column {
                                    Text(
                                        text = habit.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (habit.streakCount == 1) {
                                            "1 day streak"
                                        } else {
                                            "${habit.streakCount} day streak"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = habit.streakCount.toString().padStart(2, '0'),
                                style = MaterialTheme.typography.titleMedium,
                                color = NothingRed
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDeleteHabit?.let { habit ->
        HabitDeleteDialog(
            habitName = habit.name,
            onConfirm = {
                onDelete(habit)
                pendingDeleteHabit = null
            },
            onDismiss = { pendingDeleteHabit = null }
        )
    }
}

@Composable
private fun HabitDeleteBackground() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(NothingRed.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Delete,
            contentDescription = null,
            tint = NothingRed
        )
        Spacer(modifier = Modifier.size(10.dp))
        Text(
            text = "DELETE",
            style = MaterialTheme.typography.labelMedium,
            color = NothingRed
        )
    }
}

@Composable
private fun HabitDeleteDialog(
    habitName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        title = {
            Text(
                text = "DELETE HABIT",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                text = "Remove \"$habitName\" permanently? This also deletes its streak history.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Start
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = "DELETE",
                    color = NothingRed,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "CANCEL",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    )
}

@Composable
private fun QuickCreateCard(
    screen: HomeScreen,
    text: String,
    onTextChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    val placeholder = if (screen == HomeScreen.Tasks) "New task" else "New habit"

    LaunchedEffect(screen) {
        focusRequester.requestFocus()
    }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onDismiss,
                colors = IconButtonDefaults.iconButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Icon(Icons.Outlined.Close, contentDescription = "Close")
            }
            BasicTextField(
                value = text,
                onValueChange = onTextChange,
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = MaterialTheme.typography.bodyLarge.fontSize
                ),
                cursorBrush = SolidColor(NothingRed),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (text.isNotBlank()) {
                            onSubmit()
                        }
                    }
                ),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
                decorationBox = { innerTextField ->
                    if (text.isBlank()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    innerTextField()
                }
            )
            IconButton(
                onClick = {
                    if (text.isBlank()) {
                        return@IconButton
                    }
                    onSubmit()
                },
                colors = IconButtonDefaults.iconButtonColors(
                    contentColor = if (text.isBlank()) {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                    } else {
                        NothingRed
                    }
                )
            ) {
                Icon(Icons.Outlined.Check, contentDescription = "Add")
            }
        }
    }
}

@Composable
private fun rememberCurrentEpochDay(): State<Long> {
    return produceState(initialValue = LocalDate.now().toEpochDay()) {
        while (true) {
            val now = ZonedDateTime.now()
            val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay(now.zone)
            val delayMillis = Duration.between(now, nextMidnight).toMillis().coerceAtLeast(1_000L)
            delay(delayMillis)
            value = LocalDate.now().toEpochDay()
        }
    }
}

private fun buildHabitItems(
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

private fun calculateStreak(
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
