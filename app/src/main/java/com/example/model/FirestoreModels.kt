package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "ITCrack Learner",
    val email: String? = null,
    val photoUrl: String? = null,
    val selectedDomain: String = TechDomain.SALESFORCE.name,
    val timeline: String = RoadmapTimeline.PLAN_15.name,
    val companyTrack: String = CompanyTrack.CONSULTING_BIG4.name,
    val completedTaskIds: List<String> = emptyList(),
    val masteredCardIds: List<String> = emptyList(),
    val practicedPeerPromptIds: List<String> = emptyList(),
    val streakDays: Long = 1L,
    val lastStreakEpochDay: Long = 0L,
    val totalActiveDays: Long = 1L,
    val aptitudeSolved: Long = 0L,
    val aptitudeCorrect: Long = 0L,
    val techSolved: Long = 0L,
    val techCorrect: Long = 0L,
    val savedResume: String = "",
    val age: Long? = null,
    val course: String = "",
    val collegeName: String = "",
    val phoneNumber: String = "",
    val location: String = "",
    val graduationYear: String = "",
    val careerGoal: String = "",
    val skillsSummary: String = "",
    val privacyAccepted: Boolean = false,
    val profileCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreScorecard(
    @DocumentId val id: String = "",
    val userId: String = "",
    val overallScore: Long = 75L,
    val technicalDepth: Long = 75L,
    val communicationScore: Long = 75L,
    val problemSolvingScore: Long = 75L,
    val verdict: String = "",
    val strengths: List<String> = emptyList(),
    val improvements: List<String> = emptyList(),
    val nextAction: String = "",
    val domainLabel: String = "",
    val personaLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toDomain(): ReadinessScorecard = ReadinessScorecard(
        overallScore = overallScore.toInt().coerceIn(0, 100),
        technicalDepth = technicalDepth.toInt().coerceIn(0, 100),
        communicationScore = communicationScore.toInt().coerceIn(0, 100),
        problemSolvingScore = problemSolvingScore.toInt().coerceIn(0, 100),
        verdict = verdict,
        strengths = strengths,
        improvements = improvements,
        nextAction = nextAction,
        domainLabel = domainLabel,
        personaLabel = personaLabel,
        timestampMillis = createdAt?.toDate()?.time ?: System.currentTimeMillis()
    )
}

@Keep
@IgnoreExtraProperties
data class FirestorePeerSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val partnerName: String = "",
    val domainTitle: String = "",
    val formatLabel: String = "",
    val slotLabel: String = "",
    val roleLabel: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): PeerSession = PeerSession(
        id = id,
        partnerName = partnerName,
        domainTitle = domainTitle,
        formatLabel = formatLabel,
        slotLabel = slotLabel,
        roleLabel = roleLabel,
        isCompleted = completed
    )
}

data class DailyCheckInMilestone(
    val isNewAccount: Boolean,
    val streakDays: Int,
    val totalActiveDays: Int,
    val displayName: String,
    val shouldShowPopup: Boolean
)
