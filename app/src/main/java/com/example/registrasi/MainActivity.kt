package com.example.registrasi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.registrasi.data.AppDatabase
import com.example.registrasi.repository.StudentRepository
import com.example.registrasi.ui.AddStudentScreen
import com.example.registrasi.ui.DetailScreen
import com.example.registrasi.ui.HomeScreen
import com.example.registrasi.ui.theme.RegistrasiTheme
import com.example.registrasi.viewmodel.StudentViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Database, Repository, and ViewModel
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = StudentRepository(database.studentDao())
        val viewModelFactory = StudentViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[StudentViewModel::class.java]

        enableEdgeToEdge()
        setContent {
            RegistrasiTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = "home"
                    ) {
                        composable("home") {
                            HomeScreen(
                                viewModel = viewModel,
                                onAddStudentClick = { navController.navigate("add_student/-1") },
                                onStudentClick = { studentId -> navController.navigate("detail/$studentId") }
                            )
                        }
                        composable(
                            route = "add_student/{studentId}",
                            arguments = listOf(navArgument("studentId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val studentId = backStackEntry.arguments?.getInt("studentId") ?: -1
                            AddStudentScreen(
                                viewModel = viewModel,
                                studentId = studentId,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            route = "detail/{studentId}",
                            arguments = listOf(navArgument("studentId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val studentId = backStackEntry.arguments?.getInt("studentId") ?: -1
                            DetailScreen(
                                viewModel = viewModel,
                                studentId = studentId,
                                onNavigateBack = { navController.popBackStack() },
                                onEditStudentClick = { id -> navController.navigate("add_student/$id") }
                            )
                        }
                    }
                }
            }
        }
    }
}

class StudentViewModelFactory(private val repository: StudentRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StudentViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StudentViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}