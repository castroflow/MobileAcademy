package com.mobileacademy.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

data class QuizQuestion(
    val id: Int,
    val level: String,
    val topic: String,
    val prompt: String,
    val visual: String,
    val code: String? = null,
    val options: List<String>,
    val answer: Int,
    val explanation: String
)

@Entity(tableName = "attempts")
data class Attempt(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val level: String,
    val correct: Int,
    val total: Int,
    val score: Int,
    val timestamp: Long = System.currentTimeMillis()
)
