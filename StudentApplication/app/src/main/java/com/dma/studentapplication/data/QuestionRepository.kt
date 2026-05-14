package com.dma.studentapplication.data

import android.content.Context
import com.dma.studentapplication.model.Question
import com.dma.studentapplication.model.QuestionList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

data class TopicSummary(
    val fileName: String,
    val displayName: String,
    val description: String
)

class QuestionRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun loadTopics(): List<TopicSummary> = withContext(Dispatchers.IO) {
        context.assets.list("")
            ?.filter { it.endsWith(".json", ignoreCase = true) }
            ?.map { fileName ->
                TopicSummary(
                    fileName = fileName,
                    displayName = fileName.toDisplayName(),
                    description = fileName.toDescription()
                )
            }
            ?.sortedBy { it.displayName }
            ?: emptyList()
    }

    suspend fun loadQuestionsForTopic(fileName: String): List<Question> =
        withContext(Dispatchers.IO) {
            val raw = context.assets.open(fileName).bufferedReader().use { it.readText() }
            json.decodeFromString<QuestionList>(raw).questions
        }

    private fun String.toDisplayName(): String =
        removeSuffix(".json")
            .replace('_', ' ')
            .replace('-', ' ')
            .split(' ')
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                if (word == "&") word
                else word.replaceFirstChar { c ->
                    if (c.isLowerCase()) c.titlecase() else c.toString()
                }
            }
    private fun String.toDescription(): String = when (removeSuffix(".json").lowercase()) {
        "activity_&_intent" -> "Lifecycle callbacks and inter-component navigation"
        "jetpack_compose"   -> "Declarative UI, state, and composables"
        "kotlin"            -> "Language fundamentals and idioms"
        "viewmodel_&_room"  -> "State holders and local persistence"
        else                -> "Ten multiple-choice questions"
    }
}