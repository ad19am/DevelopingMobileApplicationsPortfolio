package com.dma.studentapplication.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dma.studentapplication.ui.topics.TopicsScreen

object Routes {
    const val TOPICS = "topics"
    const val QUIZ = "quiz/{topicFile}"
    const val SUMMARY = "summary"
    fun quizFor(topicFile: String) = "quiz/$topicFile"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.TOPICS
    ) {
        composable(Routes.TOPICS) {
            TopicsScreen(
                onTopicSelected = { topic ->
                    navController.navigate(Routes.quizFor(topic.fileName))
                }
            )
        }

        composable(
            route = Routes.QUIZ,
            arguments = listOf(navArgument("topicFile") { type = NavType.StringType })
        ) { backStackEntry ->
            val topicFile = backStackEntry.arguments?.getString("topicFile").orEmpty()
            PlaceholderScreen("Quiz for: $topicFile\n(implementation next commit)")
        }

        composable(Routes.SUMMARY) {
            PlaceholderScreen("Summary\n(implementation later)")
        }
    }
}
@Composable
private fun PlaceholderScreen(label: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}