package com.dma.studentapplication.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
                start = 16.dp,
                end = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                ScoreHeader(topicName = topicName, score = score, total = total)
            }

            items(items = results, key = { it.question.questionText }) { answered ->
                AnswerBreakdownCard(answered)
            }

            item(key = "restart") {
                Button(
                    onClick = onRestart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    Text("Back to Topics")
                }
            }
        }
    }
}

@Composable
private fun ScoreHeader(topicName: String, score: Int, total: Int) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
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
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }
}

@Composable
private fun AnswerBreakdownCard(answered: AnsweredQuestion) {
    val containerColor =
        if (answered.isCorrect) CorrectGreenContainer else IncorrectRedContainer
    val accentColor =
        if (answered.isCorrect) CorrectGreenAccent else IncorrectRedAccent

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = answered.question.questionText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = accentColor
            )

            val userAnswerText =
                answered.question.options.getOrNull(answered.selectedIndex).orEmpty()

            Text(
                text = if (answered.isCorrect) "✓ Your answer: $userAnswerText"
                else "✗ Your answer: $userAnswerText",
                style = MaterialTheme.typography.bodyMedium,
                color = accentColor,
                fontWeight = FontWeight.Medium
            )

            if (!answered.isCorrect) {
                val correctText =
                    answered.question.options.getOrNull(answered.question.correctAnswerIndex)
                        .orEmpty()
                Text(
                    text = "Correct answer: $correctText",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = CorrectGreenAccent
                )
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

private val CorrectGreenContainer = Color(0xFFD7F5DC)
private val CorrectGreenAccent = Color(0xFF1B5E20)
private val IncorrectRedContainer = Color(0xFFFADBD8)
private val IncorrectRedAccent = Color(0xFFB71C1C)