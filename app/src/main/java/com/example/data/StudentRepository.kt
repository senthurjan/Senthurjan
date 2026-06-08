package com.example.data

import kotlinx.coroutines.flow.Flow

class StudentRepository(private val studentDao: StudentDao) {
    val allStudents: Flow<List<Student>> = studentDao.getAllStudents()

    fun getStudentByIndex(indexNumber: String): Flow<Student?> =
        studentDao.getStudentByIndex(indexNumber)

    suspend fun getStudentByIndexOneShot(indexNumber: String): Student? =
        studentDao.getStudentByIndexOneShot(indexNumber)

    suspend fun insertStudent(student: Student) {
        studentDao.insertStudent(student)
    }

    suspend fun deleteStudent(student: Student) {
        studentDao.deleteStudent(student)
    }

    suspend fun deleteStudentByIndex(indexNumber: String) {
        studentDao.deleteStudentByIndex(indexNumber)
    }
}
