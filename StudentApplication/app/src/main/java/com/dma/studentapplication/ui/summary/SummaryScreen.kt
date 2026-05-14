package com.dma.studentapplication.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dma.studentapplication.data.QuizResultsHolder
import com.dma.studentapplication.ui.quiz.AnsweredQuestion

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(
    onRestart: () -> Unit
) {

    val results: List<AnsweredQuestion> = remember { QuizResultsHolder.lastResults }
    val topicName: String = remember { QuizResultsHolder.topicDisplayName }
    val score = results.count { it.isCorrect }
    val total = results.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Results") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = topicName.ifBlank { "Quiz Complete" },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Text(
                text = "$score / $total",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = scoreCommentary(score, total),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = onRestart,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) {
                Text("Back to Topics")
            }
        }
    }
}

private fun scoreCommentary(score: Int, total: Int): String = when {
    total == 0 -> "No questions answered."
    score == total -> "Perfect — every question correct."
    score >= total * 0.8 -> "Strong result — solid grasp of the topic."
    score >= total * 0.5 -> "Decent — worth a second pass to lock it in."
    else -> "More revision needed. Try the topic again."
}