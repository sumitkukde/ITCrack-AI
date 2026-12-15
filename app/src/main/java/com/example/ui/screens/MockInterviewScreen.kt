package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TechBankRepository
import com.example.model.AiUiState
import com.example.model.ChatMessage
import com.example.model.MockPersona
import com.example.model.PeerSession
import com.example.model.PeerSessionFormat
import com.example.model.ReadinessScorecard
import com.example.model.TechDomain
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.EmeraldAccent
import com.example.viewmodel.ScorecardUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MockInterviewScreen(
    domain: TechDomain,
    initialTab: Int,
    savedResume: String,
    savedScorecards: List<ReadinessScorecard>,
    persona: MockPersona,
    messages: List<ChatMessage>,
    turnState: AiUiState,
    scorecardState: ScorecardUiState,
    peerSessions: List<PeerSession>,
    practicedPeerPromptIds: Set<String>,
    peerDurationSec: Int,
    peerRemainingSec: Int,
    isPeerTimerRunning: Boolean,
    peerTurnPhase: String,
    onSelectPersona: (MockPersona) -> Unit,
    onStartInterview: (String) -> Unit,
    onSendAnswer: (String) -> Unit,
    onGenerateScorecard: () -> Unit,
    onExportPdf: () -> Unit,
    onSchedulePeerSession: (String, PeerSessionFormat, String, String) -> Unit,
    onTogglePeerSessionCompleted: (String) -> Unit,
    onDeletePeerSession: (String) -> Unit,
    onTogglePeerPromptPracticed: (String) -> Unit,
    onSetPeerTimer: (Int, String) -> Unit,
    onTogglePeerTimer: () -> Unit,
    onResetPeerTimer: () -> Unit,
    onSwapPeerPhase: () -> Unit
) {
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    val tabs = listOf("AI Mock Panel", "Peer Challenge Board")

    var resumeInput by remember(savedResume) { mutableStateOf(savedResume) }
    var answerInput by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Segmented Switcher: AI Mock Panel vs Peer Challenge Board
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = activeTab == idx,
                            onClick = { activeTab = idx },
                            shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                            modifier = Modifier.testTag("mock_mode_tab_$idx")
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }
            }

            if (activeTab == 1) {
                item {
                    PeerChallengeBoardSection(
                        domain = domain,
                        peerSessions = peerSessions,
                        practicedPromptIds = practicedPeerPromptIds,
                        peerDurationSec = peerDurationSec,
                        peerRemainingSec = peerRemainingSec,
                        isPeerTimerRunning = isPeerTimerRunning,
                        peerTurnPhase = peerTurnPhase,
                        onScheduleSession = onSchedulePeerSession,
                        onToggleSessionCompleted = onTogglePeerSessionCompleted,
                        onDeleteSession = onDeletePeerSession,
                        onTogglePromptPracticed = onTogglePeerPromptPracticed,
                        onSetPeerTimer = onSetPeerTimer,
                        onTogglePeerTimer = onTogglePeerTimer,
                        onResetPeerTimer = onResetPeerTimer,
                        onSwapPeerPhase = onSwapPeerPhase
                    )
                }
                item { Spacer(Modifier.height(16.dp)) }
                return@LazyColumn
            }

            // Studio Hero Header
            item {
                Card(shape = MaterialTheme.shapes.large) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_mock_panel),
                            contentDescription = stringResource(R.string.cd_mock_panel),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xAA070C18), Color(0xEC080F22))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF818CF8).copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = "Round 5 • ${domain.shortTitle}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFE0E7FF),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "AI Mock Interview Studio",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )
                                Text(
                                    text = "Resume-aware multi-turn panel ending with a calibrated Readiness Scorecard.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFCBD5E1)
                                )
                            }
                        }
                    }
                }
            }

            // Persona Picker + Resume Box
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("1. Interviewer Persona", style = MaterialTheme.typography.titleMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(MockPersona.entries, key = { it.name }) { p ->
                                FilterChip(
                                    selected = persona == p,
                                    onClick = { onSelectPersona(p) },
                                    label = { Text(p.label) },
                                    modifier = Modifier.testTag("persona_${p.name}")
                                )
                            }
                        }
                        Text(
                            text = persona.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("2. Resume Summary", style = MaterialTheme.typography.titleMedium)
                            FilledTonalButton(
                                onClick = { resumeInput = TechBankRepository.getSampleResume(domain) },
                                modifier = Modifier.testTag("fill_sample_resume")
                            ) {
                                Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Sample ${domain.shortTitle}")
                            }
                        }

                        OutlinedTextField(
                            value = resumeInput,
                            onValueChange = { resumeInput = it },
                            placeholder = { Text("Paste your projects, skills & internship bullets...") },
                            minLines = 3,
                            maxLines = 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mock_resume_input")
                        )

                        Button(
                            onClick = { onStartInterview(resumeInput) },
                            enabled = turnState !is AiUiState.Loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_mock_interview_button")
                        ) {
                            Icon(Icons.Filled.Mic, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (messages.isEmpty()) "Start Mock Interview" else "Restart Interview")
                        }
                    }
                }
            }

            // Conversation Turns
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (msg.isUser) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = if (msg.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (msg.isUser) "You" else persona.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (msg.isUser) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isUser) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            }

            // Streaming / Loading / Error for active turn
            when (turnState) {
                is AiUiState.Loading -> item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Interviewer is preparing next question...", style = MaterialTheme.typography.bodySmall)
                    }
                }
                is AiUiState.Streaming -> item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        Text(
                            text = turnState.text,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                is AiUiState.Error -> item {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                            Spacer(Modifier.width(8.dp))
                            Text(turnState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }
                else -> Unit
            }

            // Candidate Reply Bar & Scorecard Action
            if (messages.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = answerInput,
                                onValueChange = { answerInput = it },
                                placeholder = { Text("Type your structured answer (use STAR or examples)...") },
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mock_answer_input")
                            )
                            Spacer(Modifier.width(8.dp))
                            FilledTonalIconButton(
                                onClick = {
                                    if (answerInput.isNotBlank() && turnState !is AiUiState.Loading) {
                                        onSendAnswer(answerInput)
                                        answerInput = ""
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("mock_send_answer")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Submit answer")
                            }
                        }

                        OutlinedButton(
                            onClick = onGenerateScorecard,
                            enabled = scorecardState !is ScorecardUiState.Loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("generate_scorecard_button")
                        ) {
                            Icon(Icons.Filled.Assessment, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("End & Generate Readiness Scorecard")
                        }
                    }
                }
            }

            // Active or Saved Scorecard Display
            when (scorecardState) {
                is ScorecardUiState.Idle -> {
                    val latestSaved = savedScorecards.firstOrNull()
                    if (latestSaved != null) {
                        item {
                            ScorecardResultCard(
                                scorecard = latestSaved,
                                headerPrefix = "Latest Saved Scorecard",
                                onExportPdf = onExportPdf
                            )
                        }
                    }
                }
                is ScorecardUiState.Loading -> item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                            Spacer(Modifier.width(12.dp))
                            Text("Compiling Readiness Scorecard...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                is ScorecardUiState.Error -> item {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = scorecardState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                is ScorecardUiState.Success -> item {
                    ScorecardResultCard(
                        scorecard = scorecardState.scorecard,
                        headerPrefix = "Interview Readiness Scorecard",
                        onExportPdf = onExportPdf
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ScorecardResultCard(
    scorecard: ReadinessScorecard,
    headerPrefix: String,
    onExportPdf: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        ),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(headerPrefix, style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    text = "${scorecard.overallScore}%",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (scorecard.overallScore >= 75) EmeraldAccent else AmberStreak
                )
            }

            if (scorecard.domainLabel.isNotBlank()) {
                Text(
                    text = "${scorecard.domainLabel} • ${scorecard.personaLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(text = scorecard.verdict, style = MaterialTheme.typography.bodyMedium)

            ScoreMetricBar("Technical Depth", scorecard.technicalDepth)
            ScoreMetricBar("Communication Clarity", scorecard.communicationScore)
            ScoreMetricBar("Problem Solving", scorecard.problemSolvingScore)

            if (scorecard.strengths.isNotEmpty()) {
                Text("Observed Strengths", style = MaterialTheme.typography.titleSmall, color = EmeraldAccent)
                scorecard.strengths.forEach { item ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(item, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            if (scorecard.improvements.isNotEmpty()) {
                Text("Polish Before Real Panel", style = MaterialTheme.typography.titleSmall, color = AmberStreak)
                scorecard.improvements.forEach { item ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = AmberStreak, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(item, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Next Action: ${scorecard.nextAction}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Button(
                onClick = onExportPdf,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("scorecard_export_pdf_button")
            ) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Download PDF Summary Report")
            }
        }
    }
}

@Composable
private fun ScoreMetricBar(label: String, score: Int) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text("$score%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { score / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp)),
            strokeCap = StrokeCap.Round
        )
    }
}
