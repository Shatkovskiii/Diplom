package com.example.student.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val teacher: String,
    val classroom: String,
    val dayOfWeek: Int,
    val startTime: String,
    val endTime: String,
    val weekType: Int = 0,
    val notes: String = "",
    val cabinet: String = "",
    val teacherEmail: String = "",
    val teacherPhone: String = ""
)
