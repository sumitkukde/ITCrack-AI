package com.example.ai

import android.util.Log
import com.example.model.AiProviderMode
import com.example.model.ChatMessage
import com.example.model.MockPersona
import com.example.model.ReadinessScorecard
import com.example.model.TechDomain
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private const val TAG = "AiTutorEngine"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AiTutorEngine {

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .build()
    }

    private fun createTextModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstruction: Content? = null
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = systemInstruction
    )

    private val primaryTextModel by lazy {
        createTextModel(
            modelName = "gemini-4-hydrogen",
            level = ThinkingLevel.LOW,
            systemInstruction = content {
                text(
                    "You are ITCrack AI, an encouraging senior IT career mentor and technical architect. " +
                        "Give crisp, structured, practical interview guidance tailored to the user's tech domain."
                )
            }
        )
    }

    private val fallbackTextModel by lazy {
        createTextModel(
            modelName = "gemini-3.5-flash-lite",
            level = ThinkingLevel.MINIMAL,
            systemInstruction = content {
                text(
                    "You are ITCrack AI, an encouraging senior IT career mentor and technical architect. " +
                        "Give crisp, structured, practical interview guidance tailored to the user's tech domain."
                )
            }
        )
    }

    private val scorecardSchema = Schema.obj(
        properties = mapOf(
            "overallScore" to Schema.integer(description = "Overall interview readiness percentage 0-100"),
            "technicalDepth" to Schema.integer(description = "Technical depth score 0-100"),
            "communicationScore" to Schema.integer(description = "Communication clarity score 0-100"),
            "problemSolvingScore" to Schema.integer(description = "Problem solving & structure score 0-100"),
            "verdict" to Schema.string(description = "Short 1-sentence hiring readiness verdict"),
            "strengths" to Schema.array(
                items = Schema.string(),
                description = "2 to 3 concrete observed strengths"
            ),
            "improvements" to Schema.array(
                items = Schema.string(),
                description = "2 to 3 specific gaps or areas to polish"
            ),
            "nextAction" to Schema.string(description = "Immediate next study step for the candidate")
        )
    )

    private fun scorecardConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = scorecardSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryScorecardModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = scorecardConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackScorecardModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = scorecardConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryTextModel,
        fallback: GenerativeModel = fallbackTextModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamPrompt(
        prompt: String,
        providerMode: AiProviderMode,
        byokKey: String,
        offlineSampleFallback: () -> String,
        onPartial: (String) -> Unit
    ): String {
        if (providerMode == AiProviderMode.OFFLINE_SAMPLE) {
            val sample = offlineSampleFallback()
            onPartial(sample)
            return sample
        }
        if (providerMode != AiProviderMode.FIREBASE_GEMINI) {
            if (byokKey.isBlank()) {
                throw IllegalStateException("Please enter your API key in AI Settings or switch to Firebase Gemini AI.")
            }
            val result = callByokProvider(providerMode, byokKey, prompt)
            onPartial(result)
            return result
        }

        val fullText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartial(buffer.toString())
                }
            }
            buffer.toString()
        }
        if (fullText.isBlank()) {
            throw IllegalStateException("Model returned an empty response.")
        }
        return fullText
    }

    suspend fun runMockInterviewTurn(
        domain: TechDomain,
        persona: MockPersona,
        resumeText: String,
        history: List<ChatMessage>,
        userTurn: String,
        providerMode: AiProviderMode,
        byokKey: String,
        onPartial: (String) -> Unit
    ): String {
        if (providerMode == AiProviderMode.OFFLINE_SAMPLE) {
            val sample = buildOfflineMockTurn(domain, persona, history.size)
            onPartial(sample)
            return sample
        }

        val systemBrief = """
            Role: ${persona.systemRole}
            Target Tech Domain: ${domain.title} (${domain.subtitle})
            Candidate Resume Summary: ${resumeText.ifBlank { "Entry-level IT graduate preparing for ${domain.shortTitle} roles." }}
            Instructions:
            - Conduct a realistic 1-question-at-a-time interview.
            - Briefly acknowledge the candidate's previous answer (1 sentence of constructive feedback), then ask ONE sharp, domain-relevant follow-up question.
            - Keep your response concise (under 110 words) and natural.
        """.trimIndent()

        if (providerMode != AiProviderMode.FIREBASE_GEMINI) {
            if (byokKey.isBlank()) {
                throw IllegalStateException("Enter your BYOK API key in AI Settings or switch to Firebase Gemini AI.")
            }
            val transcript = history.joinToString("\n") {
                "${if (it.isUser) "Candidate" else "Interviewer"}: ${it.text}"
            }
            val combinedPrompt = "$systemBrief\n\nConversation so far:\n$transcript\nCandidate: $userTurn\nInterviewer:"
            val reply = callByokProvider(providerMode, byokKey, combinedPrompt)
            onPartial(reply)
            return reply
        }

        val chatHistory = mutableListOf<Content>(
            content("user") { text(systemBrief) },
            content("model") { text("Understood. I am ready to conduct the ${persona.label} interview.") }
        )
        history.forEach { msg ->
            chatHistory.add(content(if (msg.isUser) "user" else "model") { text(msg.text) })
        }

        val replyText = runWithFallback { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userTurn).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartial(buffer.toString())
                }
            }
            buffer.toString()
        }
        if (replyText.isBlank()) {
            throw IllegalStateException("Interviewer returned an empty response.")
        }
        return replyText
    }

    suspend fun generateReadinessScorecard(
        domain: TechDomain,
        persona: MockPersona,
        history: List<ChatMessage>,
        providerMode: AiProviderMode,
        byokKey: String
    ): ReadinessScorecard {
        if (providerMode == AiProviderMode.OFFLINE_SAMPLE) {
            return ReadinessScorecard(
                overallScore = 78,
                technicalDepth = 76,
                communicationScore = 82,
                problemSolvingScore = 75,
                verdict = "Practice Mode Estimate: Solid foundation for ${domain.shortTitle}; tighten edge-case metrics.",
                strengths = listOf(
                    "Structured answers with clear domain terminology",
                    "Consistent alignment with ${persona.label} expectations"
                ),
                improvements = listOf(
                    "Quantify latency, scale, or user impact in project examples",
                    "Proactively state trade-offs before being prompted"
                ),
                nextAction = "Complete 2 Coding Sandbox challenges and retry Live Gemini Mock Round."
            )
        }

        val transcript = history.joinToString("\n") {
            "${if (it.isUser) "Candidate" else "Interviewer"}: ${it.text}"
        }
        val prompt = """
            Evaluate this ${persona.label} mock interview for the ${domain.title} track.
            Transcript:
            $transcript

            Provide honest, calibrated scores (0-100) and actionable feedback.
        """.trimIndent()

        if (providerMode != AiProviderMode.FIREBASE_GEMINI) {
            if (byokKey.isBlank()) {
                throw IllegalStateException("Enter your BYOK API key in AI Settings or switch to Firebase Gemini AI.")
            }
            val raw = callByokProvider(
                providerMode,
                byokKey,
                "$prompt\nReturn ONLY valid JSON with keys: overallScore (int), technicalDepth (int), communicationScore (int), problemSolvingScore (int), verdict (string), strengths (string[]), improvements (string[]), nextAction (string)."
            )
            return parseScorecardJson(raw)
        }

        val jsonString = runWithFallback(
            primary = primaryScorecardModel,
            fallback = fallbackScorecardModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) {
            throw IllegalStateException("Model returned empty scorecard JSON.")
        }
        return parseScorecardJson(jsonString)
    }

    private fun parseScorecardJson(raw: String): ReadinessScorecard {
        val cleaned = raw.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        val json = JSONObject(cleaned)
        val strengthsArr = json.optJSONArray("strengths") ?: JSONArray()
        val improvementsArr = json.optJSONArray("improvements") ?: JSONArray()
        return ReadinessScorecard(
            overallScore = json.optInt("overallScore", 75).coerceIn(0, 100),
            technicalDepth = json.optInt("technicalDepth", 75).coerceIn(0, 100),
            communicationScore = json.optInt("communicationScore", 75).coerceIn(0, 100),
            problemSolvingScore = json.optInt("problemSolvingScore", 75).coerceIn(0, 100),
            verdict = json.optString("verdict", "Interview evaluation complete."),
            strengths = (0 until strengthsArr.length()).map { strengthsArr.getString(it) },
            improvements = (0 until improvementsArr.length()).map { improvementsArr.getString(it) },
            nextAction = json.optString("nextAction", "Review flagged concepts in Tech Academy.")
        )
    }

    private suspend fun callByokProvider(
        mode: AiProviderMode,
        apiKey: String,
        prompt: String
    ): String = withContext(Dispatchers.IO) {
        val jsonMedia = "application/json; charset=utf-8".toMediaType()
        val request: Request = when (mode) {
            AiProviderMode.BYOK_GEMINI -> {
                val payload = JSONObject().put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", prompt))
                        )
                    )
                )
                Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey")
                    .post(payload.toString().toRequestBody(jsonMedia))
                    .build()
            }
            AiProviderMode.BYOK_OPENAI -> {
                val payload = JSONObject()
                    .put("model", "gpt-4o-mini")
                    .put(
                        "messages",
                        JSONArray().put(JSONObject().put("role", "user").put("content", prompt))
                    )
                Request.Builder()
                    .url("https://api.openai.com/v1/chat/completions")
                    .addHeader("Authorization", "Bearer $apiKey")
                    .post(payload.toString().toRequestBody(jsonMedia))
                    .build()
            }
            AiProviderMode.BYOK_CLAUDE -> {
                val payload = JSONObject()
                    .put("model", "claude-3-5-haiku-latest")
                    .put("max_tokens", 1024)
                    .put(
                        "messages",
                        JSONArray().put(JSONObject().put("role", "user").put("content", prompt))
                    )
                Request.Builder()
                    .url("https://api.anthropic.com/v1/messages")
                    .addHeader("x-api-key", apiKey)
                    .addHeader("anthropic-version", "2023-06-01")
                    .post(payload.toString().toRequestBody(jsonMedia))
                    .build()
            }
            else -> throw IllegalStateException("Unsupported BYOK provider")
        }

        httpClient.newCall(request).execute().use { resp ->
            val bodyStr = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException("BYOK API HTTP ${resp.code}: ${bodyStr.take(180)}")
            }
            val root = JSONObject(bodyStr)
            when (mode) {
                AiProviderMode.BYOK_GEMINI -> root
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
                AiProviderMode.BYOK_OPENAI -> root
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                AiProviderMode.BYOK_CLAUDE -> root
                    .getJSONArray("content")
                    .getJSONObject(0)
                    .getString("text")
                else -> ""
            }
        }
    }

    private fun buildOfflineMockTurn(
        domain: TechDomain,
        persona: MockPersona,
        turnCount: Int
    ): String = when {
        turnCount <= 1 -> "Thanks for sharing your background! Looking at your ${domain.shortTitle} profile, walk me through one challenging technical bottleneck you solved recently—what were the trade-offs?"
        turnCount <= 3 -> "Good framing. Now suppose traffic spikes 10x or a critical requirement changes mid-sprint in a ${persona.label} scenario: how would you keep ${domain.keySkills.first()} reliable?"
        else -> "Strong discussion! For our final question: how do you ensure code quality, testing, and clear stakeholder communication before shipping to production? When ready, tap 'Generate Scorecard'."
    }
}
