package com.example.trak.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.trak.habits.ui.HabitsScreen
import com.example.trak.home.HomeScreen
import com.example.trak.home.HomeViewModel
import com.example.trak.shared.ui.NothingDock
import com.example.trak.shared.ui.QuickCreateCard
import com.example.trak.tasks.ui.TasksScreen

@Composable
fun TrakApp(
    modifier: Modifier = Modifier,
    homeViewModel: HomeViewModel = viewModel()
) {
    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val createBottomPadding = if (uiState.isCreateCardVisible) 84.dp else 24.dp

    TrakApp(
        selectedScreen = uiState.selectedScreen,
        isCreateCardVisible = uiState.isCreateCardVisible,
        createText = uiState.createText,
        tasksContent = {
            TasksScreen(
                todos = uiState.todos,
                modifier = Modifier.fillMaxSize(),
                bottomPadding = createBottomPadding,
                onCheckedChange = homeViewModel::setTodoChecked,
                onDelete = homeViewModel::deleteTodo
            )
        },
        habitsContent = {
            HabitsScreen(
                habits = uiState.habits,
                modifier = Modifier.fillMaxSize(),
                bottomPadding = createBottomPadding,
                onCheckedChange = homeViewModel::setHabitChecked,
                onDelete = homeViewModel::deleteHabit
            )
        },
        onTasksClick = { homeViewModel.selectScreen(HomeScreen.Tasks) },
        onHabitsClick = { homeViewModel.selectScreen(HomeScreen.Habits) },
        onAddClick = homeViewModel::showCreateCard,
        onCreateTextChange = homeViewModel::updateCreateText,
        onDismissCreate = homeViewModel::dismissCreateCard,
        onSubmitCreate = homeViewModel::submitCreate,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TrakApp(
    selectedScreen: HomeScreen,
    isCreateCardVisible: Boolean,
    createText: String,
    tasksContent: @Composable () -> Unit,
    habitsContent: @Composable () -> Unit,
    onTasksClick: () -> Unit,
    onHabitsClick: () -> Unit,
    onAddClick: () -> Unit,
    onCreateTextChange: (String) -> Unit,
    onDismissCreate: () -> Unit,
    onSubmitCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            if (!isCreateCardVisible) {
                NothingDock(
                    selectedScreen = selectedScreen,
                    onTasksClick = onTasksClick,
                    onHabitsClick = onHabitsClick,
                    onAddClick = onAddClick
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
                HomeScreen.Tasks -> tasksContent()
                HomeScreen.Habits -> habitsContent()
            }

            AnimatedVisibility(
                visible = isCreateCardVisible,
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
                    onTextChange = onCreateTextChange,
                    onDismiss = onDismissCreate,
                    onSubmit = onSubmitCreate
                )
            }
        }
    }
}
