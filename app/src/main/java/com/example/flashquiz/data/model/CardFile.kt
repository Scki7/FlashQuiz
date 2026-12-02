package com.example.flashquiz.data.model

data class CardFile(
    val question: String,
    val answer: String,
    val wrongAnswers: List<String> = emptyList()
)