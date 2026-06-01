package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // --- Chat ---
    @Query("SELECT * FROM chat_sessions ORDER BY isPinned DESC, timestamp DESC")
    fun getAllSessions(): Flow<List<ChatSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ChatSession)

    @Update
    suspend fun updateSession(session: ChatSession)

    @Query("DELETE FROM chat_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)

    @Query("DELETE FROM chat_messages WHERE sessionId = :sessionId")
    suspend fun deleteMessagesForSession(sessionId: String)

    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun getMessagesForSession(sessionId: String): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    // --- Coding Workspace ---
    @Query("SELECT * FROM coding_projects ORDER BY timestamp DESC")
    fun getAllProjects(): Flow<List<CodingProject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: CodingProject)

    @Query("DELETE FROM coding_projects WHERE id = :id")
    suspend fun deleteProject(id: String)

    // --- Deep Research ---
    @Query("SELECT * FROM research_reports ORDER BY timestamp DESC")
    fun getAllResearch(): Flow<List<ResearchReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResearch(report: ResearchReport)

    // --- Game Scores ---
    @Query("SELECT * FROM game_scores ORDER BY timestamp DESC")
    fun getAllScores(): Flow<List<GameScore>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScore(score: GameScore)

    @Query("DELETE FROM game_scores")
    suspend fun deleteAllScores()

    @Query("DELETE FROM game_scores WHERE id = :id")
    suspend fun deleteScore(id: String)

    // --- Preferences/Memory/Settings ---
    @Query("SELECT * FROM user_memory ORDER BY timestamp DESC")
    fun getAllMemory(): Flow<List<MemoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(item: MemoryItem)

    @Query("DELETE FROM user_memory WHERE id = :id")
    suspend fun deleteMemory(id: String)

    @Query("SELECT * FROM app_settings WHERE scope = :scope")
    suspend fun getSetting(scope: String): AppSetting?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSetting(setting: AppSetting)
}
