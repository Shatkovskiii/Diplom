package com.example.student.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String = "",
    val deadline: Long = 0,
    val isCompleted: Boolean = false,
    val subjectId: Int? = null,
    val priority: Int = 0 // 0 - Low, 1 - Medium, 2 - High
)
