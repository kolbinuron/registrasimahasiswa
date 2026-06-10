package com.example.registrasi.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mahasiswa")
data class Student(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nim: String,
    val nama: String,
    val jenisKelamin: String,
    val prodi: String,
    val fakultas: String,
    val email: String,
    val telepon: String,
    val alamat: String,
    val tahunMasuk: Int
)
