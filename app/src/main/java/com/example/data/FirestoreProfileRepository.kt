package com.example.data

import android.content.Context
import com.example.R
import com.example.model.CompanyTrack
import com.example.model.DailyCheckInMilestone
import com.example.model.FirestorePeerSession
import com.example.model.FirestoreScorecard
import com.example.model.FirestoreUserProfile
import com.example.model.PeerSession
import com.example.model.ReadinessScorecard
import com.example.model.RoadmapTimeline
import com.example.model.TechDomain
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.TimeZone

class FirestoreProfileRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun currentLocalEpochDay(): Long {
        val now = System.currentTimeMillis()
        val offset = TimeZone.getDefault().getOffset(now)
        return ((now + offset) / 86_400_000L).coerceAtLeast(0L)
    }

    fun observeUserProfile(userId: String): Flow<FirestoreUserProfile?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        FirestoreUserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeScorecards(userId: String): Flow<List<ReadinessScorecard>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/scorecards"
        emitAll(
            db.collection("users").document(userId).collection("scorecards")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreScorecard::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.toDomain() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePeerSessions(userId: String): Flow<List<PeerSession>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/peerSessions"
        emitAll(
            db.collection("users").document(userId).collection("peerSessions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestorePeerSession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.toDomain() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileAndTrackDailyCheckIn(
        uid: String,
        displayName: String,
        email: String?,
        photoUrl: String?,
        localSeed: UserPreferencesState? = null
    ): Result<DailyCheckInMilestone> {
        val docRef = db.collection("users").document(uid)
        val path = docRef.path
        return try {
            require(uid == requireUserId()) { "Authenticated UID mismatch." }
            val safeName = displayName.trim().ifBlank { "ITCrack Learner" }.take(100)
            val safeEmail = email?.trim()?.takeIf { it.isNotBlank() }?.take(160)
            val safePhoto = photoUrl?.trim()?.takeIf { it.isNotBlank() }?.take(500)
            val today = currentLocalEpochDay()

            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val seed = localSeed
                val createPayload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "photoUrl" to safePhoto,
                    "selectedDomain" to (seed?.selectedDomain?.name ?: TechDomain.SALESFORCE.name),
                    "timeline" to (seed?.timeline?.name ?: RoadmapTimeline.PLAN_15.name),
                    "companyTrack" to (seed?.companyTrack?.name ?: CompanyTrack.CONSULTING_BIG4.name),
                    "completedTaskIds" to (seed?.completedTaskIds?.take(100)?.toList() ?: emptyList<String>()),
                    "masteredCardIds" to (seed?.masteredCardIds?.take(150)?.toList() ?: emptyList<String>()),
                    "practicedPeerPromptIds" to (seed?.practicedPeerPromptIds?.take(100)?.toList() ?: emptyList<String>()),
                    "streakDays" to 1L,
                    "lastStreakEpochDay" to today,
                    "totalActiveDays" to 1L,
                    "aptitudeSolved" to (seed?.aptitudeSolved?.toLong()?.coerceIn(0L, 100000L) ?: 0L),
                    "aptitudeCorrect" to (seed?.aptitudeCorrect?.toLong()?.coerceIn(0L, 100000L) ?: 0L),
                    "techSolved" to (seed?.techSolved?.toLong()?.coerceIn(0L, 100000L) ?: 0L),
                    "techCorrect" to (seed?.techCorrect?.toLong()?.coerceIn(0L, 100000L) ?: 0L),
                    "savedResume" to (seed?.savedResume?.take(6000) ?: ""),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }

                docRef.set(createPayload).await()

                // Seed any local peer sessions or scorecards from before first login
                seed?.peerSessions?.take(10)?.forEach { session ->
                    val psRef = docRef.collection("peerSessions").document()
                    psRef.set(
                        mapOf(
                            "userId" to uid,
                            "partnerName" to session.partnerName.trim().ifBlank { "Study Partner" }.take(100),
                            "domainTitle" to session.domainTitle.trim().ifBlank { "General IT" }.take(80),
                            "formatLabel" to session.formatLabel.trim().ifBlank { "1:1 Peer Swap" }.take(60),
                            "slotLabel" to session.slotLabel.trim().ifBlank { "Today" }.take(60),
                            "roleLabel" to session.roleLabel.trim().ifBlank { "Swap" }.take(60),
                            "completed" to session.isCompleted,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                seed?.savedScorecards?.take(5)?.forEach { sc ->
                    val scRef = docRef.collection("scorecards").document()
                    scRef.set(
                        mapOf(
                            "userId" to uid,
                            "overallScore" to sc.overallScore.coerceIn(0, 100),
                            "technicalDepth" to sc.technicalDepth.coerceIn(0, 100),
                            "communicationScore" to sc.communicationScore.coerceIn(0, 100),
                            "problemSolvingScore" to sc.problemSolvingScore.coerceIn(0, 100),
                            "verdict" to sc.verdict.take(1000),
                            "strengths" to sc.strengths.take(10),
                            "improvements" to sc.improvements.take(10),
                            "nextAction" to sc.nextAction.take(500),
                            "domainLabel" to sc.domainLabel.take(80),
                            "personaLabel" to sc.personaLabel.take(80),
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }

                Result.success(
                    DailyCheckInMilestone(
                        isNewAccount = true,
                        streakDays = 1,
                        totalActiveDays = 1,
                        displayName = safeName,
                        shouldShowPopup = true
                    )
                )
            } else {
                val existing = snapshot.toObject(
                    FirestoreUserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                val lastDay = existing?.lastStreakEpochDay ?: today
                val prevStreak = (existing?.streakDays ?: 1L).toInt().coerceIn(1, 3650)
                val prevTotal = (existing?.totalActiveDays ?: 1L).toInt().coerceIn(1, 3650)

                val (newStreak, newTotal, isNewDay) = when {
                    lastDay <= 0L -> Triple(1, 1, true)
                    today == lastDay + 1L -> Triple((prevStreak + 1).coerceAtMost(3650), (prevTotal + 1).coerceAtMost(3650), true)
                    today > lastDay + 1L -> Triple(1, (prevTotal + 1).coerceAtMost(3650), true)
                    else -> Triple(prevStreak, prevTotal, false)
                }

                val checkInPayload = mutableMapOf<String, Any?>(
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "photoUrl" to safePhoto,
                    "streakDays" to newStreak.toLong(),
                    "lastStreakEpochDay" to today,
                    "totalActiveDays" to newTotal.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }

                docRef.update(checkInPayload).await()

                Result.success(
                    DailyCheckInMilestone(
                        isNewAccount = false,
                        streakDays = newStreak,
                        totalActiveDays = newTotal,
                        displayName = safeName,
                        shouldShowPopup = isNewDay
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDomain(domain: TechDomain): Result<Unit> =
        updateUserFields(mapOf("selectedDomain" to domain.name))

    suspend fun updateTimeline(timeline: RoadmapTimeline): Result<Unit> =
        updateUserFields(mapOf("timeline" to timeline.name))

    suspend fun updateCompanyTrack(track: CompanyTrack): Result<Unit> =
        updateUserFields(mapOf("companyTrack" to track.name))

    suspend fun updateCompletedTasks(taskIds: Set<String>): Result<Unit> =
        updateUserFields(mapOf("completedTaskIds" to taskIds.take(100)))

    suspend fun updateMasteredCards(cardIds: Set<String>): Result<Unit> =
        updateUserFields(mapOf("masteredCardIds" to cardIds.take(150)))

    suspend fun updatePracticedPeerPrompts(promptIds: Set<String>): Result<Unit> =
        updateUserFields(mapOf("practicedPeerPromptIds" to promptIds.take(100)))

    suspend fun recordAptitudeAttempt(isCorrect: Boolean): Result<Unit> {
        val fields = mutableMapOf<String, Any>("aptitudeSolved" to FieldValue.increment(1L))
        if (isCorrect) {
            fields["aptitudeCorrect"] = FieldValue.increment(1L)
        }
        return updateUserFields(fields)
    }

    suspend fun recordTechAttempt(isCorrect: Boolean): Result<Unit> {
        val fields = mutableMapOf<String, Any>("techSolved" to FieldValue.increment(1L))
        if (isCorrect) {
            fields["techCorrect"] = FieldValue.increment(1L)
        }
        return updateUserFields(fields)
    }

    suspend fun saveResume(resume: String): Result<Unit> =
        updateUserFields(mapOf("savedResume" to resume.take(6000)))

    suspend fun updateStudentProfileDetails(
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
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val safeName = displayName.trim().ifBlank { "ITCrack Learner" }.take(100)
            if (age != null) {
                require(age in 15..85) { "Age must be between 15 and 85." }
            }
            val cleanCourse = course.trim().take(120)
            val cleanCollege = collegeName.trim().take(160)
            val cleanPhone = phoneNumber.trim().take(24)
            val cleanLocation = location.trim().take(120)
            val cleanGradYear = graduationYear.trim().take(24)
            val cleanCareerGoal = careerGoal.trim().take(200)
            val cleanSkills = skillsSummary.trim().take(240)
            val completed = cleanCourse.isNotBlank() &&
                cleanCollege.isNotBlank() &&
                cleanPhone.isNotBlank() &&
                cleanLocation.isNotBlank() &&
                age != null

            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val payload = mutableMapOf<String, Any>(
                "displayName" to safeName,
                "course" to cleanCourse,
                "collegeName" to cleanCollege,
                "phoneNumber" to cleanPhone,
                "location" to cleanLocation,
                "graduationYear" to cleanGradYear,
                "careerGoal" to cleanCareerGoal,
                "skillsSummary" to cleanSkills,
                "privacyAccepted" to privacyAccepted,
                "profileCompleted" to completed,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (age != null) {
                payload["age"] = age.toLong()
            }
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun updateUserFields(fields: Map<String, Any>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val payload = fields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveScorecard(scorecard: ReadinessScorecard): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/scorecards"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("scorecards").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "overallScore" to scorecard.overallScore.coerceIn(0, 100),
                "technicalDepth" to scorecard.technicalDepth.coerceIn(0, 100),
                "communicationScore" to scorecard.communicationScore.coerceIn(0, 100),
                "problemSolvingScore" to scorecard.problemSolvingScore.coerceIn(0, 100),
                "verdict" to scorecard.verdict.take(1000),
                "strengths" to scorecard.strengths.take(10),
                "improvements" to scorecard.improvements.take(10),
                "nextAction" to scorecard.nextAction.take(500),
                "domainLabel" to scorecard.domainLabel.take(80),
                "personaLabel" to scorecard.personaLabel.take(80),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addPeerSession(
        partnerName: String,
        domainTitle: String,
        formatLabel: String,
        slotLabel: String,
        roleLabel: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/peerSessions"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("peerSessions").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "partnerName" to partnerName.trim().ifBlank { "Study Partner" }.take(100),
                "domainTitle" to domainTitle.trim().ifBlank { "General IT" }.take(80),
                "formatLabel" to formatLabel.trim().ifBlank { "1:1 Peer Swap" }.take(60),
                "slotLabel" to slotLabel.trim().ifBlank { "Today" }.take(60),
                "roleLabel" to roleLabel.trim().ifBlank { "Swap" }.take(60),
                "completed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun togglePeerSessionCompleted(sessionId: String, completed: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/peerSessions/$sessionId"
        return try {
            val uid = requireUserId()
            require(sessionId.isNotBlank()) { "Session ID must not be blank" }
            val docRef = db.collection("users").document(uid)
                .collection("peerSessions").document(sessionId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePeerSession(sessionId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/peerSessions/$sessionId"
        return try {
            val uid = requireUserId()
            require(sessionId.isNotBlank()) { "Session ID must not be blank" }
            val docRef = db.collection("users").document(uid)
                .collection("peerSessions").document(sessionId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
