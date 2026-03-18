package com.example.student.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GradeDao {
    @Query("SELECT * FROM grades ORDER BY date DESC")
    fun getAllGrades(): Flow<List<Grade>>

    @Query("SELECT AVG(CAST(score AS FLOAT)) FROM grades")
    fun getAverageGrade(): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrade(grade: Grade)

    @Delete
    suspend fun deleteGrade(grade: Grade)
}
