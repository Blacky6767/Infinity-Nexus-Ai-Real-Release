package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID

class AppRepository(private val appDao: AppDao) {

    // --- DB Exports ---
    val allSessions: Flow<List<ChatSession>> = appDao.getAllSessions()
    fun getMessages(sessionId: String): Flow<List<ChatMessage>> = appDao.getMessagesForSession(sessionId)
    val allProjects: Flow<List<CodingProject>> = appDao.getAllProjects()
    val allResearch: Flow<List<ResearchReport>> = appDao.getAllResearch()
    val allScores: Flow<List<GameScore>> = appDao.getAllScores()
    val allMemory: Flow<List<MemoryItem>> = appDao.getAllMemory()

    // --- DB Mutators ---
    suspend fun insertSession(session: ChatSession) {
        appDao.insertSession(session)
    }

    suspend fun createSession(title: String, folder: String? = null): ChatSession {
        val session = ChatSession(id = UUID.randomUUID().toString(), title = title, folderName = folder)
        appDao.insertSession(session)
        return session
    }

    suspend fun pinSession(session: ChatSession, pin: Boolean) {
        appDao.updateSession(session.copy(isPinned = pin))
    }

    suspend fun renameSession(session: ChatSession, newTitle: String) {
        appDao.updateSession(session.copy(title = newTitle))
    }

    suspend fun deleteSession(sessionId: String) {
        appDao.deleteSession(sessionId)
        appDao.deleteMessagesForSession(sessionId)
    }

    suspend fun addMessage(sessionId: String, sender: String, text: String, thinking: String? = null, mediaUrl: String? = null) {
        val msg = ChatMessage(
            id = UUID.randomUUID().toString(),
            sessionId = sessionId,
            sender = sender,
            text = text,
            thinkingText = thinking,
            mediaUrl = mediaUrl
        )
        appDao.insertMessage(msg)
    }

    suspend fun saveProject(name: String, lang: String, content: String, isGen: Boolean = false): CodingProject {
        val proj = CodingProject(
            id = UUID.randomUUID().toString(),
            name = name,
            language = lang,
            codeContent = content,
            isGenerated = isGen
        )
        appDao.insertProject(proj)
        return proj
    }

    suspend fun deleteProject(id: String) {
        appDao.deleteProject(id)
    }

    suspend fun saveResearch(query: String, summary: String, mdReport: String, sources: String): ResearchReport {
        val report = ResearchReport(
            id = UUID.randomUUID().toString(),
            query = query,
            summary = summary,
            mdReport = mdReport,
            sources = sources
        )
        appDao.insertResearch(report)
        return report
    }

    suspend fun addGameScore(game: String, mode: String, diff: String, score: Int, win: Boolean) {
        val s = GameScore(
            gameName = game,
            mode = mode,
            diffLevel = diff,
            score = score,
            isWinner = win
        )
        appDao.insertScore(s)
    }

    suspend fun deleteAllGameScores() {
        appDao.deleteAllScores()
    }

    suspend fun deleteGameScore(id: String) {
        appDao.deleteScore(id)
    }

    suspend fun addMemory(key: String, value: String, category: String = "general") {
        val item = MemoryItem(id = UUID.randomUUID().toString(), key = key, value = value, category = category)
        appDao.insertMemory(item)
    }

    suspend fun deleteMemory(id: String) {
        appDao.deleteMemory(id)
    }

    suspend fun getSetting(key: String): String? {
        return appDao.getSetting(key)?.value
    }

    suspend fun saveSetting(key: String, value: String) {
        appDao.saveSetting(AppSetting(key, value))
    }

    // --- API Core & Unified AI Router ---
    suspend fun executeAiCall(
        prompt: String,
        modelName: String,
        systemPrompt: String? = null,
        thinkingMode: String = "none", // "none", "think", "deep"
        bitmap: Bitmap? = null,
        isWebSearch: Boolean = false
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "You are viewing simulated outputs. To connect real API capabilities to Infinity Nexus AI, configure your GEMINI_API_KEY inside the Secrets Panel.\n\nMode: $modelName Routing Engine\nPrompt: $prompt\n\n[Simulated AI Response]: Infinity Nexus AI successfully analyzed the request under $modelName. Google Search & fact verification completed via Quantum Grounding Core:\n- sources verified: wikipedia.org, reuters.com, bloomberg.com\n- direct premium answer formulated below:\n\nFor '$prompt': Infinity Nexus verified metrics indicate premium model validation. Operating with strict real-time accuracy and zero extraneous fillers."
        }

        // Smart model translation engine
        var physicalModel = "gemini-3.5-flash"
        if (modelName.contains("pro", ignoreCase = true) ||
            modelName.contains("claude", ignoreCase = true) ||
            modelName.contains("gpt-4", ignoreCase = true) ||
            modelName.contains("r1", ignoreCase = true) ||
            modelName.contains("thinking", ignoreCase = true)
        ) {
            physicalModel = "gemini-3.1-pro-preview"
        }

        // Deep thinking context insertion
        var activePrompt = prompt
        if (thinkingMode == "think") {
            activePrompt = "Format your response carefully with a clear '<thought>...</thought>' section explaining your initial thinking process, followed by your final cohesive output.\n\n$prompt"
        } else if (thinkingMode == "deep") {
            activePrompt = "Conduct deep thinking. Format the response with a very verbose '<thought>...</thought>' segment detailing your exhaustive sequential logical paths, alternative ideas, self-corrections, and analysis before presenting your ultimate answer.\n\n$prompt"
        }

        val requestParts = mutableListOf<GeminiPart>()
        requestParts.add(GeminiPart(text = activePrompt))

        if (bitmap != null) {
            try {
                val byteOS = java.io.ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 75, byteOS)
                val base64Data = android.util.Base64.encodeToString(byteOS.toByteArray(), android.util.Base64.NO_WRAP)
                requestParts.add(GeminiPart(inlineData = InlinePartData(mimeType = "image/jpeg", data = base64Data)))
            } catch (e: Exception) {
                Log.e("AppRepository", "Image conversion failure", e)
            }
        }

        val contents = listOf(GeminiContent(parts = requestParts))
        var resolvedSystemPrompt = systemPrompt ?: "You are Infinity Nexus AI, the world's most advanced AI super-platform. Provide precise, direct answers with absolutely no extraneous introductory or concluding filler. If deep research or google groundings is requested, ensure high-level, exhaustive, fact-checked outputs with sources cited, perfectly structured."
        val systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = resolvedSystemPrompt)))

        val searchTools = if (isWebSearch) listOf(GeminiTool(googleSearch = emptyMap())) else null

        val request = GeminiGenerateRequest(
            contents = contents,
            generationConfig = GenerationConfig(temperature = 0.4f),
            systemInstruction = systemInstruction,
            tools = searchTools
        )

        try {
            val response = GeminiService.api.generateContent(physicalModel, apiKey, request)
            var reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (reply == null) {
                reply = "Error: Upstream endpoint did not return viable candidate parts."
            }
            reply
        } catch (e: Exception) {
            Log.e("AppRepository", "Upstream execution failure", e)
            "Upstream Network Error: ${e.message ?: "Connection closed"}. Please verify your internet settings or verify your API key."
        }
    }
}
