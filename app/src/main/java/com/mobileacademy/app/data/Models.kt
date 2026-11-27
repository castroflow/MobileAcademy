package com.mobileacademy.app.data

import androidx.room.ColumnInfo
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
    val timestamp: Long = System.currentTimeMillis(),
    // Nuevo: indica si el intento se hizo en modo contrarreloj
    @ColumnInfo(defaultValue = "0") val timed: Boolean = false,
    // Nuevo: puntos extra ganados por responder rápido en modo contrarreloj
    @ColumnInfo(defaultValue = "0") val bonus: Int = 0
)

/**
 * Nuevo: pregunta que el usuario respondió mal y tiene pendiente por repasar.
 * Se elimina de la tabla cuando la vuelve a responder correctamente.
 */
@Entity(tableName = "missed_questions")
data class MissedQuestion(
    @PrimaryKey val questionId: Int,
    val level: String,
    val timestamp: Long = System.currentTimeMillis()
)
