package com.example.student.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "teachers")
data class Teacher(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val cabinet: String = "",
    val email: String = "",
    val phone: String = "",
    val subjects: String = "" // Optional: comma-separated list of subjects they teach
)
