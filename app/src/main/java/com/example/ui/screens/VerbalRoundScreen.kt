package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumRepository
import com.example.model.AiUiState
import com.example.model.TechDomain
import com.example.ui.components.AiResponsePanel
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.EmeraldAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerbalRoundScreen(
    domain: TechDomain,
    pitchDurationSec: Int,
    pitchRemainingSec: Int,
    isTimerRunning: Boolean,
    pitchAiState: AiUiState,
    explainerAiState: AiUiState,
    emailAiState: AiUiState,
    onSelectPitchDuration: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onPolishPitch: (String) -> Unit,
    onEvaluateExplainer: (String, String) -> Unit,
    onEvaluateEmail: (String) -> Unit
) {
    var selectedSection by remember { mutableIntStateOf(0) }
    val sections = listOf("Pitch Timer", "4-Sentence", "Email & Verbal")

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Round 1: Communication & Verbal Coach",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Practice crisp elevator pitches, 4-sentence ${domain.shortTitle} explanations, and corporate email tone.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        sections.forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = selectedSection == idx,
                                onClick = { selectedSection = idx },
                                shape = SegmentedButtonDefaults.itemShape(idx, sections.size),
                                modifier = Modifier.testTag("verbal_tab_$idx")
                            ) {
                                Text(label, maxLines = 1)
                            }
                        }
                    }
                }
            }

            when (selectedSection) {
                0 -> item {
                    PitchSection(
                        domain = domain,
                        durationSec = pitchDurationSec,
                        remainingSec = pitchRemainingSec,
                        isRunning = isTimerRunning,
                        aiState = pitchAiState,
                        onSelectDuration = onSelectPitchDuration,
                        onToggleTimer = onToggleTimer,
                        onResetTimer = onResetTimer,
                        onPolishPitch = onPolishPitch
                    )
                }
                1 -> item {
                    FourSentenceExplainerSection(
                        domain = domain,
                        aiState = explainerAiState,
                        onEvaluate = onEvaluateExplainer
                    )
                }
                else -> item {
                    VerbalAndEmailSection(
                        aiState = emailAiState,
                        onEvaluateEmail = onEvaluateEmail
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PitchSection(
    domain: TechDomain,
    durationSec: Int,
    remainingSec: Int,
    isRunning: Boolean,
    aiState: AiUiState,
    onSelectDuration: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onPolishPitch: (String) -> Unit
) {
    var whoYouAre by remember(domain) { mutableStateOf("Final-year CS student specializing in ${domain.shortTitle}") }
    var coreStack by remember(domain) { mutableStateOf(domain.keySkills.take(3).joinToString(", ")) }
    var impactLine by remember { mutableStateOf("Built an end-to-end capstone cutting manual effort by 35%") }
    var whyCompany by remember { mutableStateOf("Excited to contribute fast learning and clean engineering") }

    val assembledScript = remember(whoYouAre, coreStack, impactLine, whyCompany) {
        "Hi, I'm a $whoYouAre. My core strengths include $coreStack. Recently, I $impactLine. I'm $whyCompany to your engineering team."
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Mirror Pitch Timer", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = durationSec == 45,
                        onClick = { onSelectDuration(45) },
                        label = { Text("45s Crisp") }
                    )
                    FilterChip(
                        selected = durationSec == 60,
                        onClick = { onSelectDuration(60) },
                        label = { Text("60s Standard") }
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = String.format("00:%02d", remainingSec),
                    style = MaterialTheme.typography.displayLarge,
                    color = if (remainingSec <= 10) AmberStreak else MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onToggleTimer,
                        modifier = Modifier.testTag("pitch_timer_toggle")
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isRunning) "Pause" else "Start Mirror")
                    }
                    OutlinedButton(
                        onClick = onResetTimer,
                        modifier = Modifier.testTag("pitch_timer_reset")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Reset")
                    }
                }
            }
        }

        Card(shape = MaterialTheme.shapes.medium) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Structured Pitch Builder", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = whoYouAre,
                    onValueChange = { whoYouAre = it },
                    label = { Text("1. Who You Are") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = coreStack,
                    onValueChange = { coreStack = it },
                    label = { Text("2. Core Tech Stack") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = impactLine,
                    onValueChange = { impactLine = it },
                    label = { Text("3. Measurable Project Impact") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = whyCompany,
                    onValueChange = { whyCompany = it },
                    label = { Text("4. Why This Company / Role") },
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = assembledScript,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Button(
                    onClick = { onPolishPitch(assembledScript) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("polish_pitch_button")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("AI Polish & Delivery Tips")
                }
            }
        }

        AiResponsePanel(title = "Pitch Coach Feedback", state = aiState)
    }
}

@Composable
private fun FourSentenceExplainerSection(
    domain: TechDomain,
    aiState: AiUiState,
    onEvaluate: (String, String) -> Unit
) {
    val concepts = remember(domain) { CurriculumRepository.getExplainerConcepts(domain) }
    var conceptIdx by remember(domain) { mutableIntStateOf(0) }
    val (conceptTitle, promptHint) = concepts[conceptIdx % concepts.size]
    var userAnswer by remember(conceptTitle) { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${domain.shortTitle} Topic",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = { conceptIdx = (conceptIdx + 1) % concepts.size },
                        modifier = Modifier.testTag("shuffle_explainer_topic")
                    ) {
                        Icon(Icons.Filled.Shuffle, contentDescription = "Next topic")
                    }
                }
                Text(text = conceptTitle, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = promptHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        OutlinedTextField(
            value = userAnswer,
            onValueChange = { userAnswer = it },
            label = { Text("Explain in 4 crisp sentences (What, Why, Example, Best Practice)") },
            minLines = 4,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("explainer_input")
        )

        Button(
            onClick = {
                if (userAnswer.isNotBlank()) {
                    onEvaluate(conceptTitle, userAnswer)
                }
            },
            enabled = userAnswer.isNotBlank() && aiState !is AiUiState.Loading,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("evaluate_explainer_button")
        ) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Grade Clarity & Confidence")
        }

        AiResponsePanel(title = "4-Sentence Clarity Grade", state = aiState)
    }
}

@Composable
private fun VerbalAndEmailSection(
    aiState: AiUiState,
    onEvaluateEmail: (String) -> Unit
) {
    val verbalQs = CurriculumRepository.verbalQuestions
    var qIndex by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(qIndex) { mutableStateOf<Int?>(null) }
    val currentQ = verbalQs[qIndex]

    var emailDraft by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Verbal Grammar & Corporate Precision MCQ
        Card(shape = MaterialTheme.shapes.medium) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${currentQ.category} (${qIndex + 1}/${verbalQs.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FilledTonalButton(onClick = { qIndex = (qIndex + 1) % verbalQs.size }) {
                        Text("Next Q")
                    }
                }
                Text(text = currentQ.prompt, style = MaterialTheme.typography.titleSmall)

                currentQ.options.forEachIndexed { idx, opt ->
                    val isPicked = selectedOpt == idx
                    val isRight = idx == currentQ.correctIndex
                    val borderColor = when {
                        selectedOpt == null -> MaterialTheme.colorScheme.outlineVariant
                        isRight -> EmeraldAccent
                        isPicked -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }
                    Surface(
                        onClick = { selectedOpt = idx },
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.2.dp, borderColor),
                        color = when {
                            selectedOpt != null && isRight -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                            selectedOpt != null && isPicked && !isRight -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                if (selectedOpt != null) {
                    Text(
                        text = currentQ.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Business Email Evaluator
        Card(shape = MaterialTheme.shapes.medium) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Business Email Tone Evaluator", style = MaterialTheme.typography.titleMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CurriculumRepository.sampleEmailScenarios.forEach { (title, body) ->
                        FilterChip(
                            selected = emailDraft == body,
                            onClick = { emailDraft = body },
                            label = { Text(title) }
                        )
                    }
                }
                OutlinedTextField(
                    value = emailDraft,
                    onValueChange = { emailDraft = it },
                    label = { Text("Write or paste your corporate email") },
                    minLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("email_draft_input")
                )
                Button(
                    onClick = { if (emailDraft.isNotBlank()) onEvaluateEmail(emailDraft) },
                    enabled = emailDraft.isNotBlank() && aiState !is AiUiState.Loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("evaluate_email_button")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Evaluate Tone & Rewrite")
                }
            }
        }

        AiResponsePanel(title = "Email Tone & Rewrite", state = aiState)
    }
}
