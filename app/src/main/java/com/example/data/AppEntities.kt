package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_sessions")
data class ChatSession(
    @PrimaryKey val id: String,
    val title: String,
    val isPinned: Boolean = false,
    val folderName: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey val id: String,
    val sessionId: String,
    val sender: String, // "user" or "ai"
    val text: String,
    val thinkingText: String? = null,
    val mediaUrl: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "coding_projects")
data class CodingProject(
    @PrimaryKey val id: String,
    val name: String,
    val language: String,
    val codeContent: String,
    val isGenerated: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "research_reports")
data class ResearchReport(
    @PrimaryKey val id: String,
    val query: String,
    val summary: String,
    val mdReport: String,
    val sources: String, // Comma-separated domain names or links
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "game_scores")
data class GameScore(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val gameName: String,
    val mode: String, // "single" or "multi"
    val diffLevel: String, // "easy", "medium", "hard", "extreme"
    val score: Int,
    val isWinner: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_memory")
data class MemoryItem(
    @PrimaryKey val id: String,
    val key: String,
    val value: String,
    val category: String = "general",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSetting(
    @PrimaryKey val scope: String,
    val value: String
)
