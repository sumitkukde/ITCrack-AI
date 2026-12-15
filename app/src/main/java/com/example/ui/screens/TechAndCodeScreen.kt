package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TechBankRepository
import com.example.model.AiUiState
import com.example.model.ChallengeCategory
import com.example.model.TechDomain
import com.example.ui.components.AiResponsePanel
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TechAndCodeScreen(
    domain: TechDomain,
    initialSection: Int,
    masteredCardIds: Set<String>,
    codeReviewState: AiUiState,
    onToggleCardMastered: (String, Boolean) -> Unit,
    onRecordTechAttempt: (Boolean) -> Unit,
    onReviewCode: (com.example.model.CodingChallenge, String) -> Unit,
    onOpenBeginnerTutor: () -> Unit
) {
    var activeSection by remember(initialSection) { mutableIntStateOf(initialSection.coerceIn(0, 1)) }
    val sectionLabels = listOf("Round 3: Tech Academy", "Round 4: Coding Sandbox")

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    sectionLabels.forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = activeSection == idx,
                            onClick = { activeSection = idx },
                            shape = SegmentedButtonDefaults.itemShape(idx, sectionLabels.size),
                            modifier = Modifier.testTag("tech_code_tab_$idx")
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }
            }

            if (activeSection == 0) {
                item {
                    TechAcademySection(
                        domain = domain,
                        masteredCardIds = masteredCardIds,
                        onToggleCardMastered = onToggleCardMastered,
                        onRecordTechAttempt = onRecordTechAttempt,
                        onOpenBeginnerTutor = onOpenBeginnerTutor
                    )
                }
            } else {
                item {
                    CodingSandboxSection(
                        domain = domain,
                        codeReviewState = codeReviewState,
                        onReviewCode = onReviewCode,
                        onOpenBeginnerTutor = onOpenBeginnerTutor
                    )
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun TechAcademySection(
    domain: TechDomain,
    masteredCardIds: Set<String>,
    onToggleCardMastered: (String, Boolean) -> Unit,
    onRecordTechAttempt: (Boolean) -> Unit,
    onOpenBeginnerTutor: () -> Unit
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = Flashcards, 1 = Scenario Quizzes
    val flashcards = remember(domain) { TechBankRepository.getFlashcardsForDomain(domain) }
    var cardIdx by remember(domain) { mutableIntStateOf(0) }
    val card = flashcards[cardIdx % flashcards.size]
    var isFlipped by remember(card.id) { mutableStateOf(false) }

    val quizzes = remember(domain) { TechBankRepository.getQuizForDomain(domain) }
    var quizIdx by remember(domain) { mutableIntStateOf(0) }
    val quiz = quizzes[quizIdx % quizzes.size]
    var selectedQuizOpt by remember(quiz.id) { mutableStateOf<Int?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Persistent Beginner Tutor Callout
        Card(
            onClick = onOpenBeginnerTutor,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("open_beginner_tutor_banner")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Psychology,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "\"Explain Like I'm a Beginner\" AI Tutor",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Stuck on OOPS, DBMS, Networking, or ${domain.shortTitle}? Tap to ask any doubt.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                    )
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = mode == 0,
                onClick = { mode = 0 },
                label = { Text("Flashcards (${flashcards.size})") },
                modifier = Modifier.testTag("academy_mode_flashcards")
            )
            FilterChip(
                selected = mode == 1,
                onClick = { mode = 1 },
                label = { Text("Scenario Quizzes (${quizzes.size})") },
                modifier = Modifier.testTag("academy_mode_quizzes")
            )
        }

        if (mode == 0) {
            val isMastered = card.id in masteredCardIds
            Card(
                onClick = { isFlipped = !isFlipped },
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = if (isFlipped) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ),
                border = BorderStroke(
                    1.5.dp,
                    if (isMastered) EmeraldAccent else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("flashcard_surface")
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${card.category} • ${(cardIdx % flashcards.size) + 1}/${flashcards.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Flip,
                                contentDescription = "Flip card",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isFlipped) "Answer" else "Tap to flip",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!isFlipped) {
                        Text(
                            text = card.frontQuestion,
                            style = MaterialTheme.typography.headlineSmall
                        )
                    } else {
                        Text(
                            text = card.backAnswer,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lightbulb,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Interview Tip: ${card.interviewTip}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onToggleCardMastered(card.id, !isMastered) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("flashcard_master_button")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (isMastered) "Mastered" else "Mark Got It")
                }
                Button(
                    onClick = { cardIdx = (cardIdx + 1) % flashcards.size },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("flashcard_next_button")
                ) {
                    Text("Next Card")
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        } else {
            Card(shape = MaterialTheme.shapes.large) {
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
                            text = "${quiz.category} (${(quizIdx % quizzes.size) + 1}/${quizzes.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        FilledTonalButton(onClick = { quizIdx = (quizIdx + 1) % quizzes.size }) {
                            Text("Next Scenario")
                        }
                    }
                    Text(text = quiz.scenario, style = MaterialTheme.typography.titleMedium)

                    quiz.options.forEachIndexed { idx, opt ->
                        val picked = selectedQuizOpt == idx
                        val right = idx == quiz.correctIndex
                        Surface(
                            onClick = {
                                if (selectedQuizOpt == null) {
                                    selectedQuizOpt = idx
                                    onRecordTechAttempt(idx == quiz.correctIndex)
                                }
                            },
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(
                                1.2.dp,
                                when {
                                    selectedQuizOpt == null -> MaterialTheme.colorScheme.outlineVariant
                                    right -> EmeraldAccent
                                    picked -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            color = when {
                                selectedQuizOpt != null && right -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                                selectedQuizOpt != null && picked && !right -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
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

                    if (selectedQuizOpt != null) {
                        Text(
                            text = quiz.rationale,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CodingSandboxSection(
    domain: TechDomain,
    codeReviewState: AiUiState,
    onReviewCode: (com.example.model.CodingChallenge, String) -> Unit,
    onOpenBeginnerTutor: () -> Unit
) {
    val allChallenges = remember(domain) { TechBankRepository.getChallengesForDomain(domain) }
    var filterCat by remember { mutableStateOf<ChallengeCategory?>(null) }
    val filtered = remember(allChallenges, filterCat) {
        if (filterCat == null) allChallenges else allChallenges.filter { it.category == filterCat }
    }
    var selectedChallengeIdx by remember(domain, filterCat) { mutableIntStateOf(0) }
    val challenge = filtered[selectedChallengeIdx % filtered.size]
    var codeText by remember(challenge.id) { mutableStateOf(challenge.starterCode) }
    var showSolution by remember(challenge.id) { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = filterCat == null,
                    onClick = { filterCat = null },
                    label = { Text("All (${allChallenges.size})") }
                )
            }
            items(ChallengeCategory.entries, key = { it.name }) { cat ->
                FilterChip(
                    selected = filterCat == cat,
                    onClick = { filterCat = cat },
                    label = { Text(cat.label) }
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered.indices.toList(), key = { filtered[it].id }) { idx ->
                val item = filtered[idx]
                FilterChip(
                    selected = selectedChallengeIdx % filtered.size == idx,
                    onClick = { selectedChallengeIdx = idx },
                    label = { Text("${item.category.label}: ${item.title.take(18)}") }
                )
            }
        }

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
                        text = challenge.difficulty,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(Icons.Filled.Code, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(4.dp))
                Text(text = challenge.title, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Text(text = challenge.problemStatement, style = MaterialTheme.typography.bodyMedium)
            }
        }

        OutlinedTextField(
            value = codeText,
            onValueChange = { codeText = it },
            label = { Text("Your Code / SQL / Apex Solution") },
            textStyle = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 13.sp,
                lineHeight = 19.sp
            ),
            minLines = 7,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("coding_sandbox_editor")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { onReviewCode(challenge, codeText) },
                enabled = codeText.isNotBlank() && codeReviewState !is AiUiState.Loading,
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_code_review_button")
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("AI Code Review")
            }
            OutlinedButton(
                onClick = { showSolution = !showSolution },
                modifier = Modifier
                    .weight(1f)
                    .testTag("toggle_solution_button")
            ) {
                Icon(
                    imageVector = if (showSolution) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = null
                )
                Spacer(Modifier.width(6.dp))
                Text(if (showSolution) "Hide Solution" else "Reference")
            }
        }

        AnimatedVisibility(visible = showSolution) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Reference Solution • ${challenge.complexityNote}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldAccent
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = challenge.referenceSolution,
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    )
                }
            }
        }

        AiResponsePanel(title = "AI Code Review (Logic, Edge Cases & Big-O)", state = codeReviewState)

        FilledTonalButton(
            onClick = onOpenBeginnerTutor,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Psychology, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Still confused? Ask Beginner AI Tutor")
        }
    }
}
