package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AiProviderMode
import com.example.model.CompanyTrack
import com.example.model.PeerSession
import com.example.model.ReadinessScorecard
import com.example.model.RoadmapTimeline
import com.example.model.TechDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "itcrack_prefs")

data class UserPreferencesState(
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val age: Int? = null,
    val course: String = "",
    val collegeName: String = "",
    val phoneNumber: String = "",
    val location: String = "",
    val graduationYear: String = "",
    val careerGoal: String = "",
    val skillsSummary: String = "",
    val privacyAccepted: Boolean = false,
    val profileCompleted: Boolean = false,
    val selectedDomain: TechDomain = TechDomain.FRONTEND,
    val timeline: RoadmapTimeline = RoadmapTimeline.PLAN_15,
    val companyTrack: CompanyTrack = CompanyTrack.CONSULTING_BIG4,
    val completedTaskIds: Set<String> = emptySet(),
    val masteredCardIds: Set<String> = emptySet(),
    val streakDays: Int = 1,
    val totalActiveDays: Int = 1,
    val memberSinceMillis: Long? = null,
    val aptitudeSolved: Int = 0,
    val aptitudeCorrect: Int = 0,
    val techSolved: Int = 0,
    val techCorrect: Int = 0,
    val savedResume: String = "",
    val isDarkTheme: Boolean = true,
    val aiProviderMode: AiProviderMode = AiProviderMode.FIREBASE_GEMINI,
    val byokApiKey: String = "",
    val savedScorecards: List<ReadinessScorecard> = emptyList(),
    val peerSessions: List<PeerSession> = emptyList(),
    val practicedPeerPromptIds: Set<String> = emptySet()
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val DOMAIN = stringPreferencesKey("selected_domain")
        val TIMELINE = stringPreferencesKey("roadmap_timeline")
        val COMPANY = stringPreferencesKey("company_track")
        val COMPLETED_TASKS = stringSetPreferencesKey("completed_tasks")
        val MASTERED_CARDS = stringSetPreferencesKey("mastered_cards")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_ACTIVE_DAY = longPreferencesKey("last_active_day")
        val APTITUDE_SOLVED = intPreferencesKey("aptitude_solved")
        val APTITUDE_CORRECT = intPreferencesKey("aptitude_correct")
        val TECH_SOLVED = intPreferencesKey("tech_solved")
        val TECH_CORRECT = intPreferencesKey("tech_correct")
        val SAVED_RESUME = stringPreferencesKey("saved_resume")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val AI_PROVIDER = stringPreferencesKey("ai_provider_mode")
        val BYOK_KEY = stringPreferencesKey("byok_api_key")
        val SCORECARDS_JSON = stringPreferencesKey("saved_scorecards_json")
        val PEER_SESSIONS_JSON = stringPreferencesKey("peer_sessions_json")
        val PRACTICED_PEER_PROMPTS = stringSetPreferencesKey("practiced_peer_prompts")
    }

    val stateFlow: Flow<UserPreferencesState> = context.dataStore.data.map { prefs ->
        UserPreferencesState(
            selectedDomain = TechDomain.entries.find { it.name == prefs[Keys.DOMAIN] } ?: TechDomain.SALESFORCE,
            timeline = RoadmapTimeline.entries.find { it.name == prefs[Keys.TIMELINE] } ?: RoadmapTimeline.PLAN_15,
            companyTrack = CompanyTrack.entries.find { it.name == prefs[Keys.COMPANY] } ?: CompanyTrack.CONSULTING_BIG4,
            completedTaskIds = prefs[Keys.COMPLETED_TASKS] ?: emptySet(),
            masteredCardIds = prefs[Keys.MASTERED_CARDS] ?: emptySet(),
            streakDays = prefs[Keys.STREAK_DAYS] ?: 1,
            aptitudeSolved = prefs[Keys.APTITUDE_SOLVED] ?: 0,
            aptitudeCorrect = prefs[Keys.APTITUDE_CORRECT] ?: 0,
            techSolved = prefs[Keys.TECH_SOLVED] ?: 0,
            techCorrect = prefs[Keys.TECH_CORRECT] ?: 0,
            savedResume = prefs[Keys.SAVED_RESUME] ?: "",
            isDarkTheme = prefs[Keys.DARK_THEME] ?: true,
            aiProviderMode = AiProviderMode.entries.find { it.name == prefs[Keys.AI_PROVIDER] } ?: AiProviderMode.FIREBASE_GEMINI,
            byokApiKey = prefs[Keys.BYOK_KEY] ?: "",
            savedScorecards = decodeScorecards(prefs[Keys.SCORECARDS_JSON]),
            peerSessions = decodePeerSessions(prefs[Keys.PEER_SESSIONS_JSON]),
            practicedPeerPromptIds = prefs[Keys.PRACTICED_PEER_PROMPTS] ?: emptySet()
        )
    }

    suspend fun setDomain(domain: TechDomain) {
        context.dataStore.edit { it[Keys.DOMAIN] = domain.name }
    }

    suspend fun setTimeline(timeline: RoadmapTimeline) {
        context.dataStore.edit { it[Keys.TIMELINE] = timeline.name }
    }

    suspend fun setCompanyTrack(track: CompanyTrack) {
        context.dataStore.edit { it[Keys.COMPANY] = track.name }
    }

    suspend fun toggleTaskCompleted(taskId: String) {
        val today = System.currentTimeMillis() / 86_400_000L
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_TASKS]?.toMutableSet() ?: mutableSetOf()
            if (taskId in current) current.remove(taskId) else current.add(taskId)
            prefs[Keys.COMPLETED_TASKS] = current
            updateStreakLocked(prefs, today)
        }
    }

    suspend fun toggleCardMastered(cardId: String, mastered: Boolean) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.MASTERED_CARDS]?.toMutableSet() ?: mutableSetOf()
            if (mastered) current.add(cardId) else current.remove(cardId)
            prefs[Keys.MASTERED_CARDS] = current
        }
    }

    suspend fun recordAptitudeAttempt(isCorrect: Boolean) {
        val today = System.currentTimeMillis() / 86_400_000L
        context.dataStore.edit { prefs ->
            prefs[Keys.APTITUDE_SOLVED] = (prefs[Keys.APTITUDE_SOLVED] ?: 0) + 1
            if (isCorrect) {
                prefs[Keys.APTITUDE_CORRECT] = (prefs[Keys.APTITUDE_CORRECT] ?: 0) + 1
            }
            updateStreakLocked(prefs, today)
        }
    }

    suspend fun recordTechAttempt(isCorrect: Boolean) {
        val today = System.currentTimeMillis() / 86_400_000L
        context.dataStore.edit { prefs ->
            prefs[Keys.TECH_SOLVED] = (prefs[Keys.TECH_SOLVED] ?: 0) + 1
            if (isCorrect) {
                prefs[Keys.TECH_CORRECT] = (prefs[Keys.TECH_CORRECT] ?: 0) + 1
            }
            updateStreakLocked(prefs, today)
        }
    }

    suspend fun saveResume(resume: String) {
        context.dataStore.edit { it[Keys.SAVED_RESUME] = resume }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = isDark }
    }

    suspend fun setAiSettings(mode: AiProviderMode, apiKey: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AI_PROVIDER] = mode.name
            prefs[Keys.BYOK_KEY] = apiKey.trim()
        }
    }

    suspend fun saveScorecard(scorecard: ReadinessScorecard) {
        val today = System.currentTimeMillis() / 86_400_000L
        context.dataStore.edit { prefs ->
            val existing = decodeScorecards(prefs[Keys.SCORECARDS_JSON]).toMutableList()
            existing.add(0, scorecard)
            val trimmed = existing.take(10)
            prefs[Keys.SCORECARDS_JSON] = encodeScorecards(trimmed)
            updateStreakLocked(prefs, today)
        }
    }

    suspend fun addPeerSession(session: PeerSession) {
        context.dataStore.edit { prefs ->
            val existing = decodePeerSessions(prefs[Keys.PEER_SESSIONS_JSON]).toMutableList()
            existing.add(0, session)
            prefs[Keys.PEER_SESSIONS_JSON] = encodePeerSessions(existing.take(20))
        }
    }

    suspend fun togglePeerSessionCompleted(sessionId: String) {
        val today = System.currentTimeMillis() / 86_400_000L
        context.dataStore.edit { prefs ->
            val updated = decodePeerSessions(prefs[Keys.PEER_SESSIONS_JSON]).map {
                if (it.id == sessionId) it.copy(isCompleted = !it.isCompleted) else it
            }
            prefs[Keys.PEER_SESSIONS_JSON] = encodePeerSessions(updated)
            updateStreakLocked(prefs, today)
        }
    }

    suspend fun deletePeerSession(sessionId: String) {
        context.dataStore.edit { prefs ->
            val updated = decodePeerSessions(prefs[Keys.PEER_SESSIONS_JSON]).filterNot { it.id == sessionId }
            prefs[Keys.PEER_SESSIONS_JSON] = encodePeerSessions(updated)
        }
    }

    suspend fun markPeerPromptPracticed(promptId: String) {
        val today = System.currentTimeMillis() / 86_400_000L
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.PRACTICED_PEER_PROMPTS]?.toMutableSet() ?: mutableSetOf()
            if (promptId in current) current.remove(promptId) else current.add(promptId)
            prefs[Keys.PRACTICED_PEER_PROMPTS] = current
            updateStreakLocked(prefs, today)
        }
    }

    private fun updateStreakLocked(prefs: androidx.datastore.preferences.core.MutablePreferences, today: Long) {
        val lastDay = prefs[Keys.LAST_ACTIVE_DAY] ?: 0L
        val currentStreak = prefs[Keys.STREAK_DAYS] ?: 1
        when {
            lastDay == 0L -> {
                prefs[Keys.STREAK_DAYS] = 1
                prefs[Keys.LAST_ACTIVE_DAY] = today
            }
            today == lastDay + 1L -> {
                prefs[Keys.STREAK_DAYS] = currentStreak + 1
                prefs[Keys.LAST_ACTIVE_DAY] = today
            }
            today > lastDay + 1L -> {
                prefs[Keys.STREAK_DAYS] = 1
                prefs[Keys.LAST_ACTIVE_DAY] = today
            }
            else -> {
                prefs[Keys.LAST_ACTIVE_DAY] = today
            }
        }
    }

    private fun encodeScorecards(list: List<ReadinessScorecard>): String {
        val arr = JSONArray()
        list.forEach { sc ->
            arr.put(
                JSONObject().apply {
                    put("overallScore", sc.overallScore)
                    put("technicalDepth", sc.technicalDepth)
                    put("communicationScore", sc.communicationScore)
                    put("problemSolvingScore", sc.problemSolvingScore)
                    put("verdict", sc.verdict)
                    put("strengths", JSONArray(sc.strengths))
                    put("improvements", JSONArray(sc.improvements))
                    put("nextAction", sc.nextAction)
                    put("domainLabel", sc.domainLabel)
                    put("personaLabel", sc.personaLabel)
                    put("timestampMillis", sc.timestampMillis)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeScorecards(raw: String?): List<ReadinessScorecard> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                val sArr = obj.optJSONArray("strengths") ?: JSONArray()
                val iArr = obj.optJSONArray("improvements") ?: JSONArray()
                ReadinessScorecard(
                    overallScore = obj.optInt("overallScore", 75),
                    technicalDepth = obj.optInt("technicalDepth", 75),
                    communicationScore = obj.optInt("communicationScore", 75),
                    problemSolvingScore = obj.optInt("problemSolvingScore", 75),
                    verdict = obj.optString("verdict", ""),
                    strengths = (0 until sArr.length()).map { sArr.getString(it) },
                    improvements = (0 until iArr.length()).map { iArr.getString(it) },
                    nextAction = obj.optString("nextAction", ""),
                    domainLabel = obj.optString("domainLabel", ""),
                    personaLabel = obj.optString("personaLabel", ""),
                    timestampMillis = obj.optLong("timestampMillis", System.currentTimeMillis())
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodePeerSessions(list: List<PeerSession>): String {
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("partnerName", s.partnerName)
                    put("domainTitle", s.domainTitle)
                    put("formatLabel", s.formatLabel)
                    put("slotLabel", s.slotLabel)
                    put("roleLabel", s.roleLabel)
                    put("isCompleted", s.isCompleted)
                }
            )
        }
        return arr.toString()
    }

    private fun decodePeerSessions(raw: String?): List<PeerSession> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                PeerSession(
                    id = obj.getString("id"),
                    partnerName = obj.getString("partnerName"),
                    domainTitle = obj.getString("domainTitle"),
                    formatLabel = obj.getString("formatLabel"),
                    slotLabel = obj.getString("slotLabel"),
                    roleLabel = obj.getString("roleLabel"),
                    isCompleted = obj.optBoolean("isCompleted", false)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
