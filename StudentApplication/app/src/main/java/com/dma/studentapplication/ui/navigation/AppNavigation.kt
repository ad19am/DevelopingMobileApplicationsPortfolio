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
import com.dma.studentapplication.data.QuizResultsHolder
import com.dma.studentapplication.data.TopicSummary
import com.dma.studentapplication.ui.quiz.QuizScreen
import com.dma.studentapplication.ui.topics.TopicsScreen

object Routes {
    const val TOPICS = "topics"
    const val QUIZ = "quiz/{topicFile}/{topicDisplay}"
    const val SUMMARY = "summary"

    fun quizFor(topic: TopicSummary): String =
        "quiz/${topic.fileName}/${topic.displayName.urlSafe()}"

    private fun String.urlSafe() = replace(" ", "%20").replace("&", "%26")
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
                    navController.navigate(Routes.quizFor(topic))
                }
            )
        }

        composable(
            route = Routes.QUIZ,
            arguments = listOf(
                navArgument("topicFile") { type = NavType.StringType },
                navArgument("topicDisplay") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val topicDisplay = backStackEntry.arguments
                ?.getString("topicDisplay")
                ?.replace("%20", " ")
                ?.replace("%26", "&")
                .orEmpty()

            QuizScreen(
                onQuizFinished = { answers ->
                    QuizResultsHolder.store(topicDisplay, answers)
                    navController.navigate(Routes.SUMMARY) {
                        popUpTo(Routes.TOPICS) { inclusive = false }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SUMMARY) {
            PlaceholderScreen("Summary\nScore: implementation next commit")
        }
    }
}

@Composable
private fun PlaceholderScreen(label: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
    }
}