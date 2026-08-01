package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class EducationLevel(val displayName: String, val code: String) {
    PRIMARY("Primary School (B1-B6)", "PRIMARY"),
    JHS("Junior High School (B7-B9)", "JHS"),
    SHS("Senior High School (SHS 1-3)", "SHS"),
    TVET("TVET & Vocational", "TVET"),
    UNIVERSITY("University / Tertiary", "UNIVERSITY")
}

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val uid: String = "local_user",
    val name: String = "Kwame Mensah",
    val email: String = "kwame.mensah@edumate.gh",
    val level: String = EducationLevel.SHS.code,
    val levelName: String = EducationLevel.SHS.displayName,
    val schoolName: String = "Achimota School, Accra",
    val streakDays: Int = 5,
    val totalStudyHours: Float = 14.5f,
    val quizzesCompleted: Int = 12,
    val averageScorePercent: Int = 88
)

@Entity(tableName = "study_tasks")
data class StudyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String,
    val dueDate: String,
    val time: String = "17:00",
    val isCompleted: Boolean = false,
    val priority: String = "High" // High, Medium, Low
)

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val topic: String,
    val score: Int,
    val totalQuestions: Int,
    val dateFormatted: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_notes")
data class SavedNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val question: String,
    val aiAnswer: String,
    val subject: String,
    val dateFormatted: String
)

data class SubjectInfo(
    val id: String,
    val name: String,
    val category: EducationLevel,
    val code: String,
    val description: String,
    val iconName: String,
    val topics: List<String>
)

data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String
)

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: MessageSender,
    val text: String,
    val imageUri: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

enum class MessageSender {
    USER, AI
}
