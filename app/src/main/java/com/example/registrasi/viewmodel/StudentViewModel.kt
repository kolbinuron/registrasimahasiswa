package com.example.registrasi.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.registrasi.data.Student
import com.example.registrasi.repository.StudentRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StudentUiState(
    val id: Int = 0,
    val nim: String = "",
    val nama: String = "",
    val jenisKelamin: String = "Laki-laki",
    val prodi: String = "",
    val fakultas: String = "",
    val email: String = "",
    val telepon: String = "",
    val alamat: String = "",
    val tahunMasuk: String = "",
    val isEntryValid: Boolean = false,
    val nimError: String? = null,
    val namaError: String? = null,
    val emailError: String? = null
)

fun StudentUiState.toStudent(): Student = Student(
    id = id,
    nim = nim,
    nama = nama,
    jenisKelamin = jenisKelamin,
    prodi = prodi,
    fakultas = fakultas,
    email = email,
    telepon = telepon,
    alamat = alamat,
    tahunMasuk = tahunMasuk.toIntOrNull() ?: 0
)

fun Student.toStudentUiState(isEntryValid: Boolean = false): StudentUiState = StudentUiState(
    id = id,
    nim = nim,
    nama = nama,
    jenisKelamin = jenisKelamin,
    prodi = prodi,
    fakultas = fakultas,
    email = email,
    telepon = telepon,
    alamat = alamat,
    tahunMasuk = tahunMasuk.toString(),
    isEntryValid = isEntryValid
)

class StudentViewModel(private val repository: StudentRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    var studentUiState by mutableStateOf(StudentUiState())
        private set

    @OptIn(ExperimentalCoroutinesApi::class)
    val studentList: StateFlow<List<Student>> = _searchQuery
        .debounce(100)
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.getAllStudentsStream()
            } else {
                repository.searchStudentsStream(query)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun getStudent(id: Int) = repository.getStudentStream(id)

    fun updateUiState(newUiState: StudentUiState) {
        val nimError = if (newUiState.nim.isBlank()) "NIM tidak boleh kosong" else null
        val namaError = if (newUiState.nama.isBlank()) "Nama tidak boleh kosong" else null
        val emailError = when {
            newUiState.email.isBlank() -> "Email tidak boleh kosong"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(newUiState.email).matches() -> "Format email tidak valid"
            else -> null
        }

        val isEntryValid = nimError == null &&
                namaError == null &&
                emailError == null &&
                newUiState.nim.isNotBlank() &&
                newUiState.nama.isNotBlank() &&
                newUiState.email.isNotBlank()

        studentUiState = newUiState.copy(
            nimError = nimError,
            namaError = namaError,
            emailError = emailError,
            isEntryValid = isEntryValid
        )
    }

    fun resetUiState() {
        studentUiState = StudentUiState()
    }

    fun saveStudent() {
        if (studentUiState.isEntryValid) {
            viewModelScope.launch {
                if (studentUiState.id == 0) {
                    repository.insertStudent(studentUiState.toStudent())
                } else {
                    repository.updateStudent(studentUiState.toStudent())
                }
            }
        }
    }

    fun deleteStudent(student: Student) {
        viewModelScope.launch {
            repository.deleteStudent(student)
        }
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5000L
    }
}
