package com.example.registrasi.repository

import com.example.registrasi.data.Student
import com.example.registrasi.data.StudentDao
import kotlinx.coroutines.flow.Flow

class StudentRepository(private val studentDao: StudentDao) {
    fun getAllStudentsStream(): Flow<List<Student>> = studentDao.getAllStudents()

    fun getStudentStream(id: Int): Flow<Student?> = studentDao.getStudentById(id)

    fun searchStudentsStream(query: String): Flow<List<Student>> = studentDao.searchStudents(query)

    suspend fun insertStudent(student: Student) = studentDao.insertStudent(student)

    suspend fun updateStudent(student: Student) = studentDao.updateStudent(student)

    suspend fun deleteStudent(student: Student) = studentDao.deleteStudent(student)
}
