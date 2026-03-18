package com.example.student.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.student.data.Teacher
import com.example.student.ui.theme.BackgroundDesign
import com.example.student.ui.viewmodels.ScheduleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeachersScreen(navController: NavController, viewModel: ScheduleViewModel = viewModel()) {
    val teachers by viewModel.allTeachers.collectAsState(initial = emptyList())
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTeacher by remember { mutableStateOf<Teacher?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        BackgroundDesign(
            primaryColor = MaterialTheme.colorScheme.primaryContainer,
            secondaryColor = MaterialTheme.colorScheme.secondaryContainer,
            accentColor = MaterialTheme.colorScheme.tertiaryContainer
        )

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Преподаватели") },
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
                    Icon(Icons.Default.Add, contentDescription = "Добавить преподавателя")
                }
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            if (teachers.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    Text("Список пуст. Нажмите +, чтобы добавить.")
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(teachers) { teacher ->
                        TeacherItem(
                            teacher = teacher,
                            onEdit = { editingTeacher = teacher },
                            onDelete = { viewModel.deleteTeacher(teacher) }
                        )
                    }
                }
            }
        }

        if (showAddDialog || editingTeacher != null) {
            TeacherDialog(
                teacher = editingTeacher,
                onDismiss = { 
                    showAddDialog = false
                    editingTeacher = null
                },
                onConfirm = { name, cabinet, email, phone ->
                    val teacher = editingTeacher?.copy(
                        name = name,
                        cabinet = cabinet,
                        email = email,
                        phone = phone
                    ) ?: Teacher(name = name, cabinet = cabinet, email = email, phone = phone)
                    
                    viewModel.addOrUpdateTeacher(teacher)
                    showAddDialog = false
                    editingTeacher = null
                }
            )
        }
    }
}

@Composable
fun TeacherItem(teacher: Teacher, onEdit: () -> Unit, onDelete: () -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = teacher.name, style = MaterialTheme.typography.titleLarge)
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Редактировать", modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Удалить", modifier = Modifier.size(20.dp))
                    }
                }
            }
            
            if (teacher.cabinet.isNotBlank()) {
                Text(text = "Кабинет: ${teacher.cabinet}", style = MaterialTheme.typography.bodyMedium)
            }
            
            if (teacher.email.isNotBlank() || teacher.phone.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                if (teacher.email.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = teacher.email, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (teacher.phone.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = teacher.phone, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherDialog(
    teacher: Teacher?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(teacher?.name ?: "") }
    var cabinet by remember { mutableStateOf(teacher?.cabinet ?: "") }
    var email by remember { mutableStateOf(teacher?.email ?: "") }
    var phone by remember { mutableStateOf(teacher?.phone ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (teacher == null) "Новый преподаватель" else "Редактирование") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("ФИО") })
                OutlinedTextField(value = cabinet, onValueChange = { cabinet = it }, label = { Text("Кабинет") })
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Телефон") })
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onConfirm(name, cabinet, email, phone) }) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}
