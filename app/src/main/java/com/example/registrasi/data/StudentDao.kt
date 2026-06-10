package com.example.registrasi.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student)

    @Update
    suspend fun updateStudent(student: Student)

    @Delete
    suspend fun deleteStudent(student: Student)

    @Query("SELECT * FROM mahasiswa ORDER BY nama ASC")
    fun getAllStudents(): Flow<List<Student>>

    @Query("SELECT * FROM mahasiswa WHERE id = :id")
    fun getStudentById(id: Int): Flow<Student?>

    @Query("SELECT * FROM mahasiswa WHERE nama LIKE '%' || :query || '%' OR nim LIKE '%' || :query || '%' OR prodi LIKE '%' || :query || '%' ORDER BY nama ASC")
    fun searchStudents(query: String): Flow<List<Student>>
}
