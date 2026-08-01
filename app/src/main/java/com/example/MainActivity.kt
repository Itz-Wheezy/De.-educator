package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.AiHomeworkHelperScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ScanHomeworkScreen
import com.example.ui.screens.SignUpScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudyPlannerScreen
import com.example.ui.screens.SubjectsScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.EduMateTheme
import com.example.ui.viewmodels.AiHelperViewModel
import com.example.ui.viewmodels.AuthViewModel
import com.example.ui.viewmodels.QuizViewModel
import com.example.ui.viewmodels.StudyPlannerViewModel
import com.example.ui.viewmodels.SubjectsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EduMateTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    EduMateAppNavHost()
                }
            }
        }
    }
}

@Composable
fun EduMateAppNavHost() {
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = viewModel()
    val aiHelperViewModel: AiHelperViewModel = viewModel()
    val subjectsViewModel: SubjectsViewModel = viewModel()
    val quizViewModel: QuizViewModel = viewModel()
    val studyPlannerViewModel: StudyPlannerViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "splash",
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() }
    ) {
        composable("splash") {
            SplashScreen(
                authViewModel = authViewModel,
                onNavigateNext = { isLoggedIn ->
                    if (isLoggedIn) {
                        navController.navigate("home") {
                            popUpTo("splash") { inclusive = true }
                        }
                    } else {
                        navController.navigate("welcome") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                }
            )
        }

        composable("welcome") {
            WelcomeScreen(
                onNavigateLogin = { navController.navigate("login") },
                onNavigateSignUp = { navController.navigate("signup") },
                onGuestLogin = {
                    authViewModel.loginAsGuest {
                        navController.navigate("home") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    }
                }
            )
        }

        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateSignUp = { navController.navigate("signup") },
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
            )
        }

        composable("signup") {
            SignUpScreen(
                authViewModel = authViewModel,
                onNavigateLogin = { navController.navigate("login") },
                onSignUpSuccess = {
                    navController.navigate("home") {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
            )
        }

        composable("home") {
            HomeScreen(
                authViewModel = authViewModel,
                onNavigateCard = { route ->
                    navController.navigate(route)
                }
            )
        }

        composable("subjects") {
            SubjectsScreen(
                subjectsViewModel = subjectsViewModel,
                onNavigate = { route -> navController.navigate(route) },
                onAskAiAboutTopic = { subjectName, topicName ->
                    val prompt = "Explain $topicName under $subjectName according to Ghana GES / WASSCE syllabus step by step."
                    aiHelperViewModel.sendQuestion(prompt, subject = subjectName)
                    navController.navigate("ai_helper")
                }
            )
        }

        composable("ai_helper") {
            AiHomeworkHelperScreen(
                aiHelperViewModel = aiHelperViewModel,
                onNavigate = { route -> navController.navigate(route) },
                onOpenScanHomework = { navController.navigate("scan_homework") }
            )
        }

        composable("scan_homework") {
            ScanHomeworkScreen(
                aiHelperViewModel = aiHelperViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAi = {
                    navController.navigate("ai_helper") {
                        popUpTo("scan_homework") { inclusive = true }
                    }
                }
            )
        }

        composable("quiz") {
            QuizScreen(
                quizViewModel = quizViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("study_planner") {
            StudyPlannerScreen(
                studyPlannerViewModel = studyPlannerViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("progress") {
            ProgressScreen(
                authViewModel = authViewModel,
                quizViewModel = quizViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("profile") {
            ProfileScreen(
                authViewModel = authViewModel,
                onNavigate = { route -> navController.navigate(route) },
                onLogoutDone = {
                    navController.navigate("welcome") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
    }
}
