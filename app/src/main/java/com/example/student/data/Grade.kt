package com.example.student.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "grades")
data class Grade(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val subjectName: String,
    val score: Int,
    val maxScore: Int = 5,
    val date: Long = System.currentTimeMillis(),
    val comment: String = ""
)
