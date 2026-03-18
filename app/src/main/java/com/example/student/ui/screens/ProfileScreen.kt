package com.example.student.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Профиль") },
                actions = {
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Default.Settings, contentDescription = "Настройки")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("today_schedule") },
                    icon = { Icon(Icons.Default.Today, "Сегодня") },
                    label = { Text("Сегодня") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("week_schedule") },
                    icon = { Icon(Icons.Default.DateRange, "Неделя") },
                    label = { Text("Неделя") }
                )
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Default.Person, "Профиль") },
                    label = { Text("Профиль") }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "Фото профиля",
                    modifier = Modifier
                        .padding(24.dp)
                        .size(72.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "Иван Иванов",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                "Группа: ИС-31",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            ListItem(
                headlineContent = { Text("Факультет") },
                supportingContent = { Text("Информационные системы") },
                leadingContent = { Icon(Icons.Default.School, contentDescription = null) }
            )

            ListItem(
                headlineContent = { Text("Курс") },
                supportingContent = { Text("3 курс") },
                leadingContent = { Icon(Icons.Default.Grade, contentDescription = null) }
            )

            ListItem(
                headlineContent = { Text("Электронная почта") },
                supportingContent = { Text("student@example.com") },
                leadingContent = { Icon(Icons.Default.Email, contentDescription = null) }
            )
        }
    }
} 