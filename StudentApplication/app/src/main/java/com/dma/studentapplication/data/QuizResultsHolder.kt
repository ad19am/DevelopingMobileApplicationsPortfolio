package com.dma.studentapplication.data

import com.dma.studentapplication.ui.quiz.AnsweredQuestion

object QuizResultsHolder {

    var topicDisplayName: String = ""
        private set

    var lastResults: List<AnsweredQuestion> = emptyList()
        private set

    fun store(topicDisplayName: String, results: List<AnsweredQuestion>) {
        this.topicDisplayName = topicDisplayName
        this.lastResults = results
    }

    fun clear() {
        topicDisplayName = ""
        lastResults = emptyList()
    }
}