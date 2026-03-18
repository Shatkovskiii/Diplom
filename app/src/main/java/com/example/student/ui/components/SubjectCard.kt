package com.example.student.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.student.data.Subject

@Composable
fun SubjectCard(subject: Subject) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = subject.name,
                    style = MaterialTheme.typography.titleMedium
                )
                if (subject.weekType != 0) {
                    val weekText = if (subject.weekType == 1) "Нечет" else "Чет"
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text(
                            text = weekText,
                            modifier = Modifier.padding(horizontal = 4.dp),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
            
            Text(
                text = "${subject.startTime} - ${subject.endTime}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
            
            if (subject.teacher.isNotBlank()) {
                Text(
                    text = subject.teacher,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            
            if (subject.classroom.isNotBlank()) {
                Text(
                    text = "Аудитория: ${subject.classroom}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
