package com.nihongo.jlpt.ui.nav

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nihongo.jlpt.ui.home.HomeScreen
import com.nihongo.jlpt.ui.lesson.LessonScreen
import com.nihongo.jlpt.ui.quiz.QuizScreen
import com.nihongo.jlpt.ui.review.ReviewScreen

@Composable
fun AppNav() {
    val nav = rememberNavController()
    val lessonArg = listOf(navArgument("lessonId") { type = NavType.IntType })

    NavHost(navController = nav, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onOpenLesson = { nav.navigate("lesson/$it") },
                onOpenReview = { nav.navigate("review") }
            )
        }
        composable("lesson/{lessonId}", arguments = lessonArg) {
            LessonScreen(
                onBack = { nav.popBackStack() },
                onQuiz = { nav.navigate("quiz/$it") }
            )
        }
        composable("quiz/{lessonId}", arguments = lessonArg) {
            QuizScreen(onBack = { nav.popBackStack() })
        }
        composable("review") {
            ReviewScreen(onBack = { nav.popBackStack() })
        }
    }
}
