package com.example.registrasi.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.registrasi.viewmodel.StudentViewModel
import com.example.registrasi.viewmodel.toStudentUiState
import kotlinx.coroutines.flow.take

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStudentScreen(
    viewModel: StudentViewModel,
    studentId: Int,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.studentUiState

    LaunchedEffect(studentId) {
        if (studentId != -1) {
            viewModel.getStudent(studentId).take(1).collect { student ->
                if (student != null) {
                    viewModel.updateUiState(student.toStudentUiState(isEntryValid = true))
                }
            }
        } else {
            viewModel.resetUiState()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        if (studentId == -1) "Tambah Mahasiswa" else "Edit Mahasiswa",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // NIM Input
            OutlinedTextField(
                value = uiState.nim,
                onValueChange = { viewModel.updateUiState(uiState.copy(nim = it)) },
                label = { Text("NIM *") },
                placeholder = { Text("Masukkan NIM") },
                isError = uiState.nimError != null,
                supportingText = uiState.nimError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Nama Input
            OutlinedTextField(
                value = uiState.nama,
                onValueChange = { viewModel.updateUiState(uiState.copy(nama = it)) },
                label = { Text("Nama Lengkap *") },
                placeholder = { Text("Masukkan nama lengkap") },
                isError = uiState.namaError != null,
                supportingText = uiState.namaError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Jenis Kelamin Input (Radio Buttons)
            Text(
                text = "Jenis Kelamin",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = uiState.jenisKelamin == "Laki-laki",
                        onClick = { viewModel.updateUiState(uiState.copy(jenisKelamin = "Laki-laki")) }
                    )
                    Text("Laki-laki", style = MaterialTheme.typography.bodyLarge)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = uiState.jenisKelamin == "Perempuan",
                        onClick = { viewModel.updateUiState(uiState.copy(jenisKelamin = "Perempuan")) }
                    )
                    Text("Perempuan", style = MaterialTheme.typography.bodyLarge)
                }
            }

            // Program Studi Input
            OutlinedTextField(
                value = uiState.prodi,
                onValueChange = { viewModel.updateUiState(uiState.copy(prodi = it)) },
                label = { Text("Program Studi") },
                placeholder = { Text("Masukkan program studi") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Fakultas Input
            OutlinedTextField(
                value = uiState.fakultas,
                onValueChange = { viewModel.updateUiState(uiState.copy(fakultas = it)) },
                label = { Text("Fakultas") },
                placeholder = { Text("Masukkan fakultas") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Email Input
            OutlinedTextField(
                value = uiState.email,
                onValueChange = { viewModel.updateUiState(uiState.copy(email = it)) },
                label = { Text("Email *") },
                placeholder = { Text("Masukkan alamat email") },
                isError = uiState.emailError != null,
                supportingText = uiState.emailError?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            // Nomor Telepon Input
            OutlinedTextField(
                value = uiState.telepon,
                onValueChange = { viewModel.updateUiState(uiState.copy(telepon = it)) },
                label = { Text("Nomor Telepon") },
                placeholder = { Text("Masukkan nomor telepon") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            // Alamat Input
            OutlinedTextField(
                value = uiState.alamat,
                onValueChange = { viewModel.updateUiState(uiState.copy(alamat = it)) },
                label = { Text("Alamat") },
                placeholder = { Text("Masukkan alamat lengkap") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            // Tahun Masuk Input
            OutlinedTextField(
                value = uiState.tahunMasuk,
                onValueChange = { viewModel.updateUiState(uiState.copy(tahunMasuk = it)) },
                label = { Text("Tahun Masuk") },
                placeholder = { Text("Masukkan tahun masuk (misal: 2023)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Save Button
            Button(
                onClick = {
                    viewModel.saveStudent()
                    onNavigateBack()
                },
                enabled = uiState.isEntryValid,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = if (studentId == -1) "Simpan Data" else "Perbarui Data",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
