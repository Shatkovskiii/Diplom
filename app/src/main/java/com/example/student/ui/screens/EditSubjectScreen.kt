package com.example.student.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.student.data.Subject
import com.example.student.ui.theme.BackgroundDesign
import com.example.student.ui.viewmodels.ScheduleViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class SubjectData(
    var name: String = "",
    var teacher: String = "",
    var classroom: String = "",
    var startTime: String = "",
    var endTime: String = "",
    var weekType: Int = 0,
    var notes: String = "",
    var cabinet: String = "",
    var teacherEmail: String = "",
    var teacherPhone: String = "",
    var classroomError: Boolean = false,
    var startTimeError: Boolean = false,
    var endTimeError: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditSubjectScreen(
    navController: NavController,
    viewModel: ScheduleViewModel = viewModel(),
    dayOfWeek: Int?
) {
    var selectedDay by remember { mutableStateOf(dayOfWeek?.takeIf { it in 1..7 } ?: 1) }
    var subjects by remember { mutableStateOf(List(9) { SubjectData() }) }
    var visibleForms by remember { mutableStateOf(1) }
    val days = listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье")
    var expanded by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(selectedDay) {
        val existingSubjects = viewModel.getSubjectsForDay(selectedDay).first()
        val newSubjects = List(9) { index ->
            existingSubjects.getOrNull(index)?.let {
                SubjectData(
                    it.name, it.teacher, it.classroom, it.startTime, it.endTime,
                    it.weekType, it.notes, it.cabinet, it.teacherEmail, it.teacherPhone
                )
            } ?: SubjectData()
        }
        subjects = newSubjects
        visibleForms = existingSubjects.size.coerceAtLeast(1)
    }

    fun validateTime(time: String) = time.matches(Regex("^([01]?[0-9]|2[0-3])[.:-][0-5][0-9]$"))
    fun validateClassroom(classroom: String) = classroom.isEmpty() || classroom.matches(Regex("^[0-9]+$"))

    Box(modifier = Modifier.fillMaxSize()) {
        BackgroundDesign(
            primaryColor = MaterialTheme.colorScheme.primaryContainer,
            secondaryColor = MaterialTheme.colorScheme.secondaryContainer,
            accentColor = MaterialTheme.colorScheme.tertiaryContainer
        )

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Редактировать расписание") },
                    navigationIcon = {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                            OutlinedTextField(
                                value = days[selectedDay - 1],
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("День недели") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor()
                            )
                            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                days.forEachIndexed { index, day ->
                                    DropdownMenuItem(text = { Text(day) }, onClick = {
                                        selectedDay = index + 1
                                        expanded = false
                                    })
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        subjects.take(visibleForms).forEachIndexed { index, subject ->
                            SubjectRow(
                                index = index + 1,
                                subject = subject,
                                onSubjectChanged = { newSubject ->
                                    subjects = subjects.toMutableList().also { it[index] = newSubject }
                                    if (newSubject.name.isNotBlank() && visibleForms < 9) {
                                        if (visibleForms == index + 1) visibleForms++
                                    }
                                },
                                validateTime = ::validateTime,
                                validateClassroom = ::validateClassroom
                            )
                            if (index < visibleForms - 1) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { 
                            subjects = List(9) { SubjectData() }
                            visibleForms = 1
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Очистить")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Очистить")
                    }

                    Button(
                        onClick = {
                            var hasErrors = false
                            subjects = subjects.take(visibleForms).map {
                                if (it.name.isNotBlank()) {
                                    it.copy(
                                        classroomError = !validateClassroom(it.classroom),
                                        startTimeError = it.startTime.isNotBlank() && !validateTime(it.startTime),
                                        endTimeError = it.endTime.isNotBlank() && !validateTime(it.endTime)
                                    ).also { updated -> hasErrors = hasErrors || updated.classroomError || updated.startTimeError || updated.endTimeError }
                                } else it
                            }

                            if (!hasErrors) {
                                coroutineScope.launch {
                                    viewModel.clearDaySchedule(selectedDay)
                                    subjects.take(visibleForms).filter { it.name.isNotBlank() }.forEach {
                                        viewModel.addSubject(Subject(
                                            name = it.name,
                                            teacher = it.teacher,
                                            classroom = it.classroom,
                                            dayOfWeek = selectedDay,
                                            startTime = it.startTime,
                                            endTime = it.endTime,
                                            weekType = it.weekType,
                                            notes = it.notes,
                                            cabinet = it.cabinet,
                                            teacherEmail = it.teacherEmail,
                                            teacherPhone = it.teacherPhone
                                        ))
                                    }
                                    navController.navigateUp()
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Сохранить")
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectRow(
    index: Int,
    subject: SubjectData,
    onSubjectChanged: (SubjectData) -> Unit,
    validateTime: (String) -> Boolean,
    validateClassroom: (String) -> Boolean
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Предмет $index", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 8.dp))

        OutlinedTextField(
            value = subject.name,
            onValueChange = { onSubjectChanged(subject.copy(name = it)) },
            label = { Text("Название предмета") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = subject.startTime,
                onValueChange = { if (it.length <= 5) onSubjectChanged(subject.copy(startTime = it)) },
                label = { Text("Начало") },
                placeholder = { Text("08:00") },
                isError = subject.startTimeError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = subject.endTime,
                onValueChange = { if (it.length <= 5) onSubjectChanged(subject.copy(endTime = it)) },
                label = { Text("Конец") },
                placeholder = { Text("09:30") },
                isError = subject.endTimeError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        
        Text("Тип недели", style = MaterialTheme.typography.labelMedium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = subject.weekType == 0,
                onClick = { onSubjectChanged(subject.copy(weekType = 0)) },
                label = { Text("Всегда") }
            )
            FilterChip(
                selected = subject.weekType == 1,
                onClick = { onSubjectChanged(subject.copy(weekType = 1)) },
                label = { Text("Нечет") }
            )
            FilterChip(
                selected = subject.weekType == 2,
                onClick = { onSubjectChanged(subject.copy(weekType = 2)) },
                label = { Text("Чет") }
            )
        }

        var showDetails by remember { mutableStateOf(false) }
        TextButton(onClick = { showDetails = !showDetails }) {
            Text(if (showDetails) "Скрыть детали" else "Дополнительно (преподаватель, заметки)")
        }

        if (showDetails) {
            OutlinedTextField(
                value = subject.teacher,
                onValueChange = { onSubjectChanged(subject.copy(teacher = it)) },
                label = { Text("ФИО Преподавателя") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = subject.cabinet,
                    onValueChange = { onSubjectChanged(subject.copy(cabinet = it)) },
                    label = { Text("Кабинет") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = subject.classroom,
                    onValueChange = { onSubjectChanged(subject.copy(classroom = it)) },
                    label = { Text("Аудитория") },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = subject.teacherEmail,
                onValueChange = { onSubjectChanged(subject.copy(teacherEmail = it)) },
                label = { Text("Email преподавателя") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = subject.notes,
                onValueChange = { onSubjectChanged(subject.copy(notes = it)) },
                label = { Text("Заметки к предмету") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
        }
    }
}
