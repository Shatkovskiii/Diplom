package com.example.student.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.student.data.Grade
import com.example.student.ui.theme.BackgroundDesign
import com.example.student.ui.viewmodels.ScheduleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradesScreen(navController: NavController, viewModel: ScheduleViewModel = viewModel()) {
    val grades by viewModel.allGrades.collectAsState(initial = emptyList())
    val averageGrade by viewModel.averageGrade.collectAsState(initial = 0.0)
    var showAddDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        BackgroundDesign(
            primaryColor = MaterialTheme.colorScheme.primaryContainer,
            secondaryColor = MaterialTheme.colorScheme.secondaryContainer,
            accentColor = MaterialTheme.colorScheme.tertiaryContainer
        )

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Оценки")
                            averageGrade?.let {
                                Text(
                                    text = "Средний балл: ${String.format("%.2f", it)}",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Добавить оценку")
                }
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(grades) { grade ->
                    GradeItem(
                        grade = grade,
                        onDelete = { viewModel.deleteGrade(grade) }
                    )
                }
            }
        }

        if (showAddDialog) {
            AddGradeDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { name, score ->
                    viewModel.addGrade(Grade(subjectName = name, score = score))
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun GradeItem(grade: Grade, onDelete: () -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium
    ) {
        ListItem(
            headlineContent = { Text(grade.subjectName) },
            trailingContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = grade.score.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Удалить")
                    }
                }
            }
        )
    }
}

@Composable
fun AddGradeDialog(onDismiss: () -> Unit, onConfirm: (String, Int) -> Unit) {
    var name by remember { mutableStateOf("") }
    var score by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новая оценка") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Предмет") }
                )
                TextField(
                    value = score,
                    onValueChange = { if (it.all { char -> char.isDigit() }) score = it },
                    label = { Text("Оценка") }
                )
            }
        },
        confirmButton = {
            Button(onClick = { 
                val scoreInt = score.toIntOrNull()
                if (name.isNotBlank() && scoreInt != null) {
                    onConfirm(name, scoreInt)
                }
            }) {
                Text("Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}
