package com.example.student.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.student.data.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ScheduleViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val subjectDao = database.subjectDao()
    private val taskDao = database.taskDao()
    private val gradeDao = database.gradeDao()
    private val teacherDao = database.teacherDao()

    val allSubjects: Flow<List<Subject>> = subjectDao.getAllSubjects()
    val subjectCount: Flow<Int> = subjectDao.getSubjectCount()

    fun getSubjectsForDay(day: Int): Flow<List<Subject>> {
        return subjectDao.getSubjectsForDay(day)
    }

    fun addSubject(subject: Subject) {
        viewModelScope.launch {
            subjectDao.insertSubject(subject)
        }
    }

    fun deleteSubject(subject: Subject) {
        viewModelScope.launch {
            subjectDao.deleteSubject(subject)
        }
    }
    
    fun clearDaySchedule(day: Int) {
        viewModelScope.launch {
            subjectDao.deleteByDay(day)
        }
    }

    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()
    val incompleteTasks: Flow<List<Task>> = taskDao.getIncompleteTasks()

    fun addTask(task: Task) {
        viewModelScope.launch {
            taskDao.insertTask(task)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            taskDao.updateTask(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            taskDao.deleteTask(task)
        }
    }

    val allGrades: Flow<List<Grade>> = gradeDao.getAllGrades()
    val averageGrade: Flow<Double?> = gradeDao.getAverageGrade()

    fun addGrade(grade: Grade) {
        viewModelScope.launch {
            gradeDao.insertGrade(grade)
        }
    }

    fun deleteGrade(grade: Grade) {
        viewModelScope.launch {
            gradeDao.deleteGrade(grade)
        }
    }

    val allTeachers: Flow<List<Teacher>> = teacherDao.getAllTeachers()

    fun addOrUpdateTeacher(teacher: Teacher) {
        viewModelScope.launch {
            if (teacher.id == 0) {
                teacherDao.insertTeacher(teacher)
            } else {
                teacherDao.updateTeacher(teacher)
            }
        }
    }

    fun deleteTeacher(teacher: Teacher) {
        viewModelScope.launch {
            teacherDao.deleteTeacher(teacher)
        }
    }
}
