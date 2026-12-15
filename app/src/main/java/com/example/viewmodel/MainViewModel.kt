package com.example.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiTutorEngine
import com.example.data.CurriculumRepository
import com.example.data.FirestoreProfileRepository
import com.example.data.PreferencesRepository
import com.example.data.UserPreferencesState
import com.example.export.PdfReportGenerator
import com.example.model.AiProviderMode
import com.example.model.AiUiState
import com.example.model.AptitudeQuestion
import com.example.model.ChatMessage
import com.example.model.CodingChallenge
import com.example.model.CompanyTrack
import com.example.model.DailyCheckInMilestone
import com.example.model.MockPersona
import com.example.model.PeerSessionFormat
import com.example.model.ReadinessScorecard
import com.example.model.RoadmapTask
import com.example.model.RoadmapTimeline
import com.example.model.TechDomain
import com.example.notifications.StreakNotificationHelper
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

private const val TAG = "MainViewModel"

sealed interface ScorecardUiState {
    data object Idle : ScorecardUiState
    data object Loading : ScorecardUiState
    data class Success(val scorecard: ReadinessScorecard) : ScorecardUiState
    data class Error(val message: String) : ScorecardUiState
}

sealed interface ProfileSyncUiState {
    data object Loading : ProfileSyncUiState
    data object Synced : ProfileSyncUiState
    data class Error(val message: String) : ProfileSyncUiState
}

class MainViewModel(
    private val appContext: Context,
    private val profileRepo: FirestoreProfileRepository,
    private val prefsRepo: PreferencesRepository,
    val currentUserId: String,
    val accountDisplayName: String,
    val accountEmail: String?,
    val accountPhotoUrl: String?
) : ViewModel() {

    private val aiEngine = AiTutorEngine()

    private val _profileSyncState = MutableStateFlow<ProfileSyncUiState>(ProfileSyncUiState.Loading)
    val profileSyncState: StateFlow<ProfileSyncUiState> = _profileSyncState.asStateFlow()

    private val _streakMilestonePopup = MutableStateFlow<DailyCheckInMilestone?>(null)
    val streakMilestonePopup: StateFlow<DailyCheckInMilestone?> = _streakMilestonePopup.asStateFlow()

    val prefsState: StateFlow<UserPreferencesState> = combine(
        profileRepo.observeUserProfile(currentUserId),
        profileRepo.observeScorecards(currentUserId),
        profileRepo.observePeerSessions(currentUserId),
        prefsRepo.stateFlow
    ) { profile, scorecards, peerSessions, localPrefs ->
        if (profile == null) {
            localPrefs.copy(
                userId = currentUserId,
                displayName = accountDisplayName,
                email = accountEmail.orEmpty()
            )
        } else {
            UserPreferencesState(
                userId = currentUserId,
                displayName = profile.displayName.ifBlank { accountDisplayName },
                email = profile.email ?: accountEmail.orEmpty(),
                age = profile.age?.toInt(),
                course = profile.course,
                collegeName = profile.collegeName,
                phoneNumber = profile.phoneNumber,
                location = profile.location,
                graduationYear = profile.graduationYear,
                careerGoal = profile.careerGoal,
                skillsSummary = profile.skillsSummary,
                privacyAccepted = profile.privacyAccepted,
                profileCompleted = profile.profileCompleted,
                selectedDomain = enumValues<TechDomain>().firstOrNull { it.name == profile.selectedDomain }
                    ?: TechDomain.FRONTEND,
                timeline = enumValues<RoadmapTimeline>().firstOrNull { it.name == profile.timeline }
                    ?: RoadmapTimeline.PLAN_15,
                companyTrack = enumValues<CompanyTrack>().firstOrNull { it.name == profile.companyTrack }
                    ?: CompanyTrack.CONSULTING_BIG4,
                completedTaskIds = profile.completedTaskIds.toSet(),
                masteredCardIds = profile.masteredCardIds.toSet(),
                streakDays = profile.streakDays.toInt().coerceAtLeast(1),
                totalActiveDays = profile.totalActiveDays.toInt().coerceAtLeast(1),
                memberSinceMillis = profile.createdAt?.toDate()?.time,
                aptitudeSolved = profile.aptitudeSolved.toInt().coerceAtLeast(0),
                aptitudeCorrect = profile.aptitudeCorrect.toInt().coerceAtLeast(0),
                techSolved = profile.techSolved.toInt().coerceAtLeast(0),
                techCorrect = profile.techCorrect.toInt().coerceAtLeast(0),
                savedResume = profile.savedResume,
                isDarkTheme = localPrefs.isDarkTheme,
                aiProviderMode = localPrefs.aiProviderMode,
                byokApiKey = localPrefs.byokApiKey,
                savedScorecards = scorecards,
                peerSessions = peerSessions,
                practicedPeerPromptIds = profile.practicedPeerPromptIds.toSet()
            )
        }
    }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            _profileSyncState.value = ProfileSyncUiState.Error(
                rootError.localizedMessage ?: "Failed to sync profile with cloud backend."
            )
            emit(
                UserPreferencesState(
                    userId = currentUserId,
                    displayName = accountDisplayName,
                    email = accountEmail.orEmpty()
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferencesState(
                userId = currentUserId,
                displayName = accountDisplayName,
                email = accountEmail.orEmpty()
            )
        )

    val roadmapTasks: StateFlow<List<RoadmapTask>> = prefsState
        .map { CurriculumRepository.buildRoadmap(it.selectedDomain, it.timeline, it.companyTrack) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CurriculumRepository.buildRoadmap(
                TechDomain.SALESFORCE,
                RoadmapTimeline.PLAN_15,
                CompanyTrack.CONSULTING_BIG4
            )
        )

    // Round 1: Pitch Timer
    private val _pitchDurationSec = MutableStateFlow(60)
    val pitchDurationSec: StateFlow<Int> = _pitchDurationSec.asStateFlow()

    private val _pitchRemainingSec = MutableStateFlow(60)
    val pitchRemainingSec: StateFlow<Int> = _pitchRemainingSec.asStateFlow()

    private val _isPitchTimerRunning = MutableStateFlow(false)
    val isPitchTimerRunning: StateFlow<Boolean> = _isPitchTimerRunning.asStateFlow()

    private var timerJob: Job? = null

    private val _pitchAiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val pitchAiState: StateFlow<AiUiState> = _pitchAiState.asStateFlow()

    private val _explainerAiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val explainerAiState: StateFlow<AiUiState> = _explainerAiState.asStateFlow()

    private val _emailAiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val emailAiState: StateFlow<AiUiState> = _emailAiState.asStateFlow()

    // Round 2: Aptitude AI explanation
    private val _aptitudeAiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aptitudeAiState: StateFlow<AiUiState> = _aptitudeAiState.asStateFlow()

    // Round 3: Persistent Beginner AI Tutor
    private val _tutorMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "welcome_tutor",
                isUser = false,
                text = "Hi ${accountDisplayName.substringBefore(" ")}! I am your 'Explain Like I'm a Beginner' AI Tutor. Ask any concept across Salesforce, Web, Java/DSA, Cloud, Networking, SQL, or QA and I will break it down using simple everyday analogies."
            )
        )
    )
    val tutorMessages: StateFlow<List<ChatMessage>> = _tutorMessages.asStateFlow()

    private val _tutorState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val tutorState: StateFlow<AiUiState> = _tutorState.asStateFlow()

    // Round 4: Coding Sandbox AI Code Review
    private val _codeReviewState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val codeReviewState: StateFlow<AiUiState> = _codeReviewState.asStateFlow()

    // Round 5: Mock Interviewer
    private val _mockPersona = MutableStateFlow(MockPersona.TECH_PANEL)
    val mockPersona: StateFlow<MockPersona> = _mockPersona.asStateFlow()

    private val _mockMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val mockMessages: StateFlow<List<ChatMessage>> = _mockMessages.asStateFlow()

    private val _mockTurnState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val mockTurnState: StateFlow<AiUiState> = _mockTurnState.asStateFlow()

    private val _scorecardState = MutableStateFlow<ScorecardUiState>(ScorecardUiState.Idle)
    val scorecardState: StateFlow<ScorecardUiState> = _scorecardState.asStateFlow()

    // Peer Board Coordinated Timer
    private val _peerDurationSec = MutableStateFlow(120)
    val peerDurationSec: StateFlow<Int> = _peerDurationSec.asStateFlow()

    private val _peerRemainingSec = MutableStateFlow(120)
    val peerRemainingSec: StateFlow<Int> = _peerRemainingSec.asStateFlow()

    private val _isPeerTimerRunning = MutableStateFlow(false)
    val isPeerTimerRunning: StateFlow<Boolean> = _isPeerTimerRunning.asStateFlow()

    private val _peerTurnPhase = MutableStateFlow("Candidate Speaking")
    val peerTurnPhase: StateFlow<String> = _peerTurnPhase.asStateFlow()

    private var peerTimerJob: Job? = null

    // Snackbar / Status banner message
    private val _exportStatusMessage = MutableStateFlow<String?>(null)
    val exportStatusMessage: StateFlow<String?> = _exportStatusMessage.asStateFlow()

    private val _isSavingProfile = MutableStateFlow(false)
    val isSavingProfile: StateFlow<Boolean> = _isSavingProfile.asStateFlow()

    init {
        syncUserProfileOnOpen()
    }

    fun syncUserProfileOnOpen() {
        viewModelScope.launch {
            _profileSyncState.value = ProfileSyncUiState.Loading
            val localSeed = runCatching { prefsRepo.stateFlow.first() }.getOrNull()
            val result = profileRepo.ensureProfileAndTrackDailyCheckIn(
                uid = currentUserId,
                displayName = accountDisplayName,
                email = accountEmail,
                photoUrl = accountPhotoUrl,
                localSeed = localSeed
            )
            result.fold(
                onSuccess = { milestone ->
                    _profileSyncState.value = ProfileSyncUiState.Synced
                    if (milestone.shouldShowPopup) {
                        _streakMilestonePopup.value = milestone
                        StreakNotificationHelper.showDailyStreakNotification(
                            context = appContext,
                            displayName = milestone.displayName,
                            dayNumber = milestone.streakDays,
                            isNewAccount = milestone.isNewAccount
                        )
                    }
                },
                onFailure = { err ->
                    _profileSyncState.value = ProfileSyncUiState.Error(
                        err.localizedMessage ?: "Cloud profile sync failed."
                    )
                    _exportStatusMessage.value = "Cloud sync warning: ${err.localizedMessage ?: "offline"}"
                }
            )
        }
    }

    fun openStreakPopupManually() {
        val current = prefsState.value
        _streakMilestonePopup.value = DailyCheckInMilestone(
            isNewAccount = false,
            streakDays = current.streakDays.coerceAtLeast(1),
            totalActiveDays = current.totalActiveDays.coerceAtLeast(1),
            displayName = current.displayName.ifBlank { accountDisplayName },
            shouldShowPopup = true
        )
    }

    fun dismissStreakPopup() {
        _streakMilestonePopup.value = null
    }

    fun postStreakNotification() {
        val current = prefsState.value
        val milestone = _streakMilestonePopup.value
        val day = milestone?.streakDays ?: current.streakDays.coerceAtLeast(1)
        val isNew = milestone?.isNewAccount ?: false
        val name = milestone?.displayName ?: current.displayName.ifBlank { accountDisplayName }
        val sent = StreakNotificationHelper.showDailyStreakNotification(
            context = appContext,
            displayName = name,
            dayNumber = day,
            isNewAccount = isNew
        )
        _exportStatusMessage.value = if (sent) {
            "Day $day streak notification sent!"
        } else {
            "Notification permission not granted — in-app streak alerts remain active."
        }
    }

    private fun handleMutationResult(result: Result<Unit>, actionLabel: String) {
        result.onFailure { err ->
            _exportStatusMessage.value = "$actionLabel failed: ${err.localizedMessage ?: "check connection"}"
        }
    }

    fun saveStudentProfile(
        displayName: String,
        age: Int?,
        course: String,
        collegeName: String,
        phoneNumber: String,
        location: String,
        graduationYear: String,
        careerGoal: String,
        skillsSummary: String,
        privacyAccepted: Boolean
    ) {
        viewModelScope.launch {
            _isSavingProfile.value = true
            val res = profileRepo.updateStudentProfileDetails(
                displayName = displayName,
                age = age,
                course = course,
                collegeName = collegeName,
                phoneNumber = phoneNumber,
                location = location,
                graduationYear = graduationYear,
                careerGoal = careerGoal,
                skillsSummary = skillsSummary,
                privacyAccepted = privacyAccepted
            )
            _isSavingProfile.value = false
            res.fold(
                onSuccess = {
                    _exportStatusMessage.value = "Student profile saved securely!"
                },
                onFailure = { err ->
                    _exportStatusMessage.value = "Save profile failed: ${err.localizedMessage ?: "check connection"}"
                }
            )
        }
    }

    // Cloud-backed Profile & Study Progress actions
    fun selectDomain(domain: TechDomain) {
        viewModelScope.launch {
            handleMutationResult(profileRepo.updateDomain(domain), "Update domain")
        }
        _explainerAiState.value = AiUiState.Idle
        _codeReviewState.value = AiUiState.Idle
    }

    fun selectTimeline(timeline: RoadmapTimeline) {
        viewModelScope.launch {
            handleMutationResult(profileRepo.updateTimeline(timeline), "Update timeline")
        }
    }

    fun selectCompanyTrack(track: CompanyTrack) {
        viewModelScope.launch {
            handleMutationResult(profileRepo.updateCompanyTrack(track), "Update company track")
        }
    }

    fun toggleTask(taskId: String) {
        val updated = prefsState.value.completedTaskIds.toMutableSet().apply {
            if (taskId in this) remove(taskId) else add(taskId)
        }
        viewModelScope.launch {
            handleMutationResult(profileRepo.updateCompletedTasks(updated), "Save task progress")
        }
    }

    fun toggleCardMastered(cardId: String, mastered: Boolean) {
        val updated = prefsState.value.masteredCardIds.toMutableSet().apply {
            if (mastered) add(cardId) else remove(cardId)
        }
        viewModelScope.launch {
            handleMutationResult(profileRepo.updateMasteredCards(updated), "Save flashcard mastery")
        }
    }

    fun recordAptitudeAttempt(isCorrect: Boolean) {
        viewModelScope.launch {
            handleMutationResult(profileRepo.recordAptitudeAttempt(isCorrect), "Save aptitude score")
        }
    }

    fun recordTechAttempt(isCorrect: Boolean) {
        viewModelScope.launch {
            handleMutationResult(profileRepo.recordTechAttempt(isCorrect), "Save tech quiz score")
        }
    }

    fun saveResume(resume: String) {
        viewModelScope.launch {
            handleMutationResult(profileRepo.saveResume(resume), "Save resume")
        }
    }

    // Client-only UI theme & BYOK key settings stay in local DataStore
    fun toggleTheme() {
        val next = !prefsState.value.isDarkTheme
        viewModelScope.launch { prefsRepo.setDarkTheme(next) }
    }

    fun updateAiSettings(mode: AiProviderMode, apiKey: String) {
        viewModelScope.launch { prefsRepo.setAiSettings(mode, apiKey) }
    }

    // Peer Scheduler & Challenge Board Actions
    fun schedulePeerSession(
        partnerName: String,
        format: PeerSessionFormat,
        slotLabel: String,
        roleLabel: String
    ) {
        val domainTitle = prefsState.value.selectedDomain.shortTitle
        viewModelScope.launch {
            handleMutationResult(
                profileRepo.addPeerSession(
                    partnerName = partnerName,
                    domainTitle = domainTitle,
                    formatLabel = format.label,
                    slotLabel = slotLabel,
                    roleLabel = roleLabel
                ),
                "Schedule peer session"
            )
        }
    }

    fun togglePeerSessionCompleted(sessionId: String) {
        val current = prefsState.value.peerSessions.firstOrNull { it.id == sessionId } ?: return
        viewModelScope.launch {
            handleMutationResult(
                profileRepo.togglePeerSessionCompleted(sessionId, !current.isCompleted),
                "Update peer session"
            )
        }
    }

    fun deletePeerSession(sessionId: String) {
        viewModelScope.launch {
            handleMutationResult(profileRepo.deletePeerSession(sessionId), "Delete peer session")
        }
    }

    fun togglePeerPromptPracticed(promptId: String) {
        val updated = prefsState.value.practicedPeerPromptIds.toMutableSet().apply {
            if (promptId in this) remove(promptId) else add(promptId)
        }
        viewModelScope.launch {
            handleMutationResult(profileRepo.updatePracticedPeerPrompts(updated), "Save peer prompt")
        }
    }

    fun setPeerTimerDuration(seconds: Int, phaseLabel: String = "Candidate Speaking") {
        peerTimerJob?.cancel()
        _isPeerTimerRunning.value = false
        _peerDurationSec.value = seconds
        _peerRemainingSec.value = seconds
        _peerTurnPhase.value = phaseLabel
    }

    fun togglePeerTimer() {
        if (_isPeerTimerRunning.value) {
            peerTimerJob?.cancel()
            _isPeerTimerRunning.value = false
        } else {
            if (_peerRemainingSec.value <= 0) {
                _peerRemainingSec.value = _peerDurationSec.value
            }
            _isPeerTimerRunning.value = true
            peerTimerJob = viewModelScope.launch {
                while (_peerRemainingSec.value > 0) {
                    delay(1_000L)
                    _peerRemainingSec.value -= 1
                }
                _isPeerTimerRunning.value = false
                if (_peerTurnPhase.value == "Candidate Speaking") {
                    _peerTurnPhase.value = "Peer Feedback (60s)"
                    _peerDurationSec.value = 60
                    _peerRemainingSec.value = 60
                }
            }
        }
    }

    fun resetPeerTimer() {
        peerTimerJob?.cancel()
        _isPeerTimerRunning.value = false
        _peerRemainingSec.value = _peerDurationSec.value
    }

    fun swapPeerPhase() {
        if (_peerTurnPhase.value == "Candidate Speaking") {
            setPeerTimerDuration(60, "Peer Feedback (60s)")
        } else {
            setPeerTimerDuration(120, "Candidate Speaking")
        }
    }

    // PDF Export
    fun exportSummaryPdf(uri: Uri) {
        val currentPrefs = prefsState.value
        val tasks = roadmapTasks.value
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                PdfReportGenerator.writeSummaryReportPdf(
                    context = appContext,
                    uri = uri,
                    prefs = currentPrefs,
                    roadmapTasks = tasks
                )
            }
            _exportStatusMessage.value = result.fold(
                onSuccess = { "PDF Readiness Report saved successfully!" },
                onFailure = { err -> "PDF export failed: ${err.localizedMessage ?: "unknown error"}" }
            )
        }
    }

    fun clearExportMessage() {
        _exportStatusMessage.value = null
    }

    // Pitch Timer
    fun setPitchDuration(seconds: Int) {
        timerJob?.cancel()
        _isPitchTimerRunning.value = false
        _pitchDurationSec.value = seconds
        _pitchRemainingSec.value = seconds
    }

    fun togglePitchTimer() {
        if (_isPitchTimerRunning.value) {
            timerJob?.cancel()
            _isPitchTimerRunning.value = false
        } else {
            if (_pitchRemainingSec.value <= 0) {
                _pitchRemainingSec.value = _pitchDurationSec.value
            }
            _isPitchTimerRunning.value = true
            timerJob = viewModelScope.launch {
                while (_pitchRemainingSec.value > 0) {
                    delay(1_000L)
                    _pitchRemainingSec.value -= 1
                }
                _isPitchTimerRunning.value = false
            }
        }
    }

    fun resetPitchTimer() {
        timerJob?.cancel()
        _isPitchTimerRunning.value = false
        _pitchRemainingSec.value = _pitchDurationSec.value
    }

    // Round 1 AI actions
    fun polishPitch(pitchScript: String) {
        val domain = prefsState.value.selectedDomain
        val company = prefsState.value.companyTrack
        val prompt = """
            Polish this ${_pitchDurationSec.value}-second IT interview elevator pitch for a ${domain.title} candidate targeting ${company.label}.
            Provide:
            1) Crisp spoken script (under 110 words)
            2) 2 delivery/confidence tips
            Candidate Draft:
            $pitchScript
        """.trimIndent()
        runStreamingTask(_pitchAiState, prompt) {
            "Sample Polished Pitch (${domain.shortTitle}):\n\"Hello! I am a ${domain.shortTitle} developer focused on ${domain.keySkills.take(2).joinToString(" and ")}. Recently, I built a scalable project improving reliability and turnaround time. I am excited to bring this hands-on engineering mindset to your ${company.label} team.\"\n\nDelivery Tips:\n• Pause 1 second after your opening hook.\n• Quantify one measurable result."
        }
    }

    fun evaluateFourSentenceExplainer(concept: String, userExplanation: String) {
        val domain = prefsState.value.selectedDomain
        val prompt = """
            Grade this candidate's 4-sentence technical explanation of "$concept" (${domain.title}).
            Give:
            - Clarity Score (/10) & Confidence/Structure Score (/10)
            - What worked well (1 bullet)
            - How to sharpen it in 4 crisp sentences (provide an improved 4-sentence example).
            Candidate Answer:
            $userExplanation
        """.trimIndent()
        runStreamingTask(_explainerAiState, prompt) {
            "Practice Feedback for $concept:\n• Clarity: 8/10 | Structure: 7.5/10\n• Strength: Good core definition.\n• Sharper 4-Sentence Version: Start with the 'why' in sentence 1, define the core mechanism in sentence 2, give a concrete ${domain.shortTitle} example in sentence 3, and finish with a best practice in sentence 4."
        }
    }

    fun evaluateBusinessEmail(emailBody: String) {
        val prompt = """
            Evaluate this corporate IT email for tone, clarity, professionalism, and actionability.
            Give a Tone Score (/10), 2 specific fixes, and a crisp rewritten version ready to send.
            Email Draft:
            $emailBody
        """.trimIndent()
        runStreamingTask(_emailAiState, prompt) {
            "Sample Email Evaluation:\n• Tone Score: 8/10 (Polite & direct)\n• Tip 1: Add a clear Subject line with status tag.\n• Tip 2: Put the revised ETA and next owner in bold or bullet form for busy stakeholders."
        }
    }

    // Round 2 Aptitude AI Breakdown
    fun explainAptitudeDeeply(question: AptitudeQuestion) {
        val prompt = """
            Explain this IT placement aptitude question step-by-step for a student aiming for speed (<45 seconds):
            Topic: ${question.topic.label}
            Question: ${question.question}
            Correct Option: ${question.options[question.correctIndex]}
            Show: (1) Traditional step-by-step math, and (2) 15-second mental shortcut.
        """.trimIndent()
        runStreamingTask(_aptitudeAiState, prompt) {
            "Step-by-Step Breakdown (${question.topic.label}):\n${question.shortcutExplanation}\n\nSpeed Tip: Always test option elimination or fraction equivalents (e.g., 20% = 1/5) to save 20 seconds."
        }
    }

    fun clearAptitudeAi() {
        _aptitudeAiState.value = AiUiState.Idle
    }

    // Round 3 Beginner AI Tutor
    fun askBeginnerTutor(question: String) {
        if (question.isBlank()) return
        val domain = prefsState.value.selectedDomain
        val userMsg = ChatMessage(id = UUID.randomUUID().toString(), isUser = true, text = question.trim())
        _tutorMessages.value = _tutorMessages.value + userMsg

        val prompt = """
            Explain this technical doubt like I am a complete beginner ("Explain Like I'm a Beginner"):
            Student's Active Track: ${domain.title}
            Question: ${question.trim()}
            Format:
            1) Real-world analogy in 2 sentences
            2) Simple technical truth in 2–3 sentences
            3) 1-sentence interview soundbite they can say aloud.
        """.trimIndent()

        viewModelScope.launch {
            _tutorState.value = AiUiState.Loading
            try {
                val currentPrefs = prefsState.value
                val reply = aiEngine.streamPrompt(
                    prompt = prompt,
                    providerMode = currentPrefs.aiProviderMode,
                    byokKey = currentPrefs.byokApiKey,
                    offlineSampleFallback = {
                        "Analogy: Think of this like a restaurant waiter taking orders between your table (client) and the kitchen (server).\n\nTech Truth: In ${domain.shortTitle}, separating responsibilities keeps systems safe, fast, and easy to debug.\n\nInterview Soundbite: \"We decouple components so each layer scales and fails independently.\""
                    },
                    onPartial = { partial ->
                        _tutorState.value = AiUiState.Streaming(partial)
                    }
                )
                _tutorMessages.value = _tutorMessages.value + ChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = reply
                )
                _tutorState.value = AiUiState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Tutor timed out", e)
                _tutorState.value = AiUiState.Error("Request timed out. Please tap send to retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tutor failed", e)
                _tutorState.value = AiUiState.Error(e.localizedMessage ?: "Failed to reach AI Tutor.")
            }
        }
    }

    // Round 4 AI Code Review
    fun reviewCode(challenge: CodingChallenge, userCode: String) {
        val domain = prefsState.value.selectedDomain
        val prompt = """
            Perform a senior-engineer Code Review for this ${challenge.category.label} challenge (${domain.title}):
            Problem: ${challenge.title} — ${challenge.problemStatement}
            Candidate Code:
            ```
            $userCode
            ```
            Check:
            1) Correctness & bugs
            2) Missing edge cases (nulls, empty input, bulk limits, SQL nulls, etc.)
            3) Time & Space Big-O Complexity
            4) One concise improvement tip.
        """.trimIndent()
        runStreamingTask(_codeReviewState, prompt) {
            "Practice Code Review (${challenge.title}):\n• Logic Check: Verify empty/null inputs and boundary indices.\n• Complexity Target: ${challenge.complexityNote}\n• Tip: Compare your approach with the Reference Solution tab to verify optimal readability."
        }
    }

    // Round 5 AI Mock Interviewer
    fun selectMockPersona(persona: MockPersona) {
        _mockPersona.value = persona
    }

    fun startMockInterview(resumeText: String) {
        val trimmedResume = resumeText.trim()
        saveResume(trimmedResume)
        _mockMessages.value = emptyList()
        _scorecardState.value = ScorecardUiState.Idle

        val domain = prefsState.value.selectedDomain
        val persona = _mockPersona.value
        val openerPrompt = "Start the ${persona.label} interview now. Greet the candidate briefly and ask Question 1 based on their resume and the ${domain.title} domain."

        viewModelScope.launch {
            _mockTurnState.value = AiUiState.Loading
            try {
                val currentPrefs = prefsState.value
                val reply = aiEngine.runMockInterviewTurn(
                    domain = domain,
                    persona = persona,
                    resumeText = trimmedResume,
                    history = emptyList(),
                    userTurn = openerPrompt,
                    providerMode = currentPrefs.aiProviderMode,
                    byokKey = currentPrefs.byokApiKey,
                    onPartial = { partial ->
                        _mockTurnState.value = AiUiState.Streaming(partial)
                    }
                )
                _mockMessages.value = listOf(
                    ChatMessage(id = UUID.randomUUID().toString(), isUser = false, text = reply)
                )
                _mockTurnState.value = AiUiState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Mock opener timed out", e)
                _mockTurnState.value = AiUiState.Error("Mock interview timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Mock opener failed", e)
                _mockTurnState.value = AiUiState.Error(e.localizedMessage ?: "Failed to start mock interview.")
            }
        }
    }

    fun sendMockAnswer(answer: String) {
        if (answer.isBlank()) return
        val currentHistory = _mockMessages.value
        val userMsg = ChatMessage(id = UUID.randomUUID().toString(), isUser = true, text = answer.trim())
        _mockMessages.value = currentHistory + userMsg

        val domain = prefsState.value.selectedDomain
        val persona = _mockPersona.value
        val resume = prefsState.value.savedResume

        viewModelScope.launch {
            _mockTurnState.value = AiUiState.Loading
            try {
                val currentPrefs = prefsState.value
                val reply = aiEngine.runMockInterviewTurn(
                    domain = domain,
                    persona = persona,
                    resumeText = resume,
                    history = currentHistory,
                    userTurn = answer.trim(),
                    providerMode = currentPrefs.aiProviderMode,
                    byokKey = currentPrefs.byokApiKey,
                    onPartial = { partial ->
                        _mockTurnState.value = AiUiState.Streaming(partial)
                    }
                )
                _mockMessages.value = _mockMessages.value + ChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = reply
                )
                _mockTurnState.value = AiUiState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Mock turn timed out", e)
                _mockTurnState.value = AiUiState.Error("Turn timed out. Please send again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Mock turn failed", e)
                _mockTurnState.value = AiUiState.Error(e.localizedMessage ?: "Mock interview turn failed.")
            }
        }
    }

    fun generateMockScorecard() {
        val history = _mockMessages.value
        if (history.count { it.isUser } == 0) {
            _scorecardState.value = ScorecardUiState.Error("Answer at least 1 interview question before generating your scorecard.")
            return
        }
        viewModelScope.launch {
            _scorecardState.value = ScorecardUiState.Loading
            try {
                val currentPrefs = prefsState.value
                val rawCard = aiEngine.generateReadinessScorecard(
                    domain = currentPrefs.selectedDomain,
                    persona = _mockPersona.value,
                    history = history,
                    providerMode = currentPrefs.aiProviderMode,
                    byokKey = currentPrefs.byokApiKey
                )
                val card = rawCard.copy(
                    domainLabel = currentPrefs.selectedDomain.shortTitle,
                    personaLabel = _mockPersona.value.label,
                    timestampMillis = System.currentTimeMillis()
                )
                handleMutationResult(profileRepo.saveScorecard(card), "Save scorecard")
                _scorecardState.value = ScorecardUiState.Success(card)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Scorecard timed out", e)
                _scorecardState.value = ScorecardUiState.Error("Scorecard generation timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Scorecard failed", e)
                _scorecardState.value = ScorecardUiState.Error(e.localizedMessage ?: "Failed to generate scorecard.")
            }
        }
    }

    private fun runStreamingTask(
        targetState: MutableStateFlow<AiUiState>,
        prompt: String,
        offlineFallback: () -> String
    ) {
        viewModelScope.launch {
            targetState.value = AiUiState.Loading
            try {
                val currentPrefs = prefsState.value
                val finalText = aiEngine.streamPrompt(
                    prompt = prompt,
                    providerMode = currentPrefs.aiProviderMode,
                    byokKey = currentPrefs.byokApiKey,
                    offlineSampleFallback = offlineFallback,
                    onPartial = { partial ->
                        targetState.value = AiUiState.Streaming(partial)
                    }
                )
                targetState.value = AiUiState.Success(finalText)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out", e)
                targetState.value = AiUiState.Error("Generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                targetState.value = AiUiState.Error(e.localizedMessage ?: "AI request failed.")
            }
        }
    }
}
