package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY indexNumber ASC")
    fun getAllStudents(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE indexNumber = :indexNumber LIMIT 1")
    fun getStudentByIndex(indexNumber: String): Flow<Student?>

    @Query("SELECT * FROM students WHERE indexNumber = :indexNumber LIMIT 1")
    suspend fun getStudentByIndexOneShot(indexNumber: String): Student?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student)

    @Delete
    suspend fun deleteStudent(student: Student)

    @Query("DELETE FROM students WHERE indexNumber = :indexNumber")
    suspend fun deleteStudentByIndex(indexNumber: String)
}
