package com.example.student.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.student.ui.components.SubjectCard
import com.example.student.ui.theme.BackgroundDesign
import com.example.student.ui.viewmodels.ScheduleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeekScheduleScreen(
    navController: NavController,
    viewModel: ScheduleViewModel = viewModel()
) {
    val days = listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота")

    Box(modifier = Modifier.fillMaxSize()) {
        BackgroundDesign(
            primaryColor = MaterialTheme.colorScheme.primaryContainer,
            secondaryColor = MaterialTheme.colorScheme.secondaryContainer,
            accentColor = MaterialTheme.colorScheme.tertiaryContainer
        )

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Расписание на неделю") },
                    navigationIcon = {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                        }
                    },
                    actions = {
                        IconButton(onClick = { navController.navigate("edit_subject") }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Редактировать")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp)
            ) {
                itemsIndexed(days) { index, day ->
                    DayScheduleCard(
                        day = day,
                        dayIndex = index + 1,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
private fun DayScheduleCard(
    day: String,
    dayIndex: Int,
    viewModel: ScheduleViewModel
) {
    val daySubjects by viewModel.getSubjectsForDay(dayIndex).collectAsState(initial = emptyList())

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
    ) { 
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = day,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (daySubjects.isEmpty()) {
                Text(
                    text = "Занятий нет",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    daySubjects.sortedBy { it.startTime }.forEach { subject ->
                        SubjectCard(subject)
                    }
                }
            }
        }
    }
}