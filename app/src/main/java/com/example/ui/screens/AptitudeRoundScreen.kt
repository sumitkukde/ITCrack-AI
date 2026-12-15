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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.model.AptitudeQuestion
import com.example.model.AptitudeTopic
import com.example.ui.components.AiResponsePanel
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.EmeraldAccent
import kotlinx.coroutines.delay

@Composable
fun AptitudeRoundScreen(
    solvedCount: Int,
    correctCount: Int,
    aiState: AiUiState,
    onRecordAttempt: (Boolean) -> Unit,
    onAskAiBreakdown: (AptitudeQuestion) -> Unit,
    onClearAi: () -> Unit
) {
    var selectedTopic by remember { mutableStateOf(AptitudeTopic.ALL) }
    val filteredQuestions = remember(selectedTopic) {
        if (selectedTopic == AptitudeTopic.ALL) {
            CurriculumRepository.aptitudeQuestions
        } else {
            CurriculumRepository.aptitudeQuestions.filter { it.topic == selectedTopic }
        }
    }
    var currentIndex by remember(selectedTopic) { mutableIntStateOf(0) }
    val question = filteredQuestions[currentIndex % filteredQuestions.size]
    var selectedOption by remember(question.id, currentIndex) { mutableStateOf<Int?>(null) }
    var elapsedSec by remember(question.id, currentIndex) { mutableIntStateOf(0) }

    LaunchedEffect(question.id, currentIndex, selectedOption) {
        if (selectedOption == null) {
            while (true) {
                delay(1_000L)
                elapsedSec += 1
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Round 2: Aptitude Arena",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Quant, Logical & Data Interpretation speed drills",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Score: $correctCount/$solvedCount",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AptitudeTopic.entries, key = { it.name }) { topic ->
                        FilterChip(
                            selected = selectedTopic == topic,
                            onClick = {
                                selectedTopic = topic
                                onClearAi()
                            },
                            label = { Text(topic.label) }
                        )
                    }
                }
            }

            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                            Text(
                                text = "${question.topic.label} • Q${(currentIndex % filteredQuestions.size) + 1}/${filteredQuestions.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Surface(
                                shape = MaterialTheme.shapes.extraSmall,
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Timer,
                                        contentDescription = "Elapsed time",
                                        tint = if (elapsedSec > 45) AmberStreak else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.width(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "${elapsedSec}s",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Text(
                            text = question.question,
                            style = MaterialTheme.typography.titleMedium
                        )

                        question.options.forEachIndexed { idx, opt ->
                            val isPicked = selectedOption == idx
                            val isCorrect = idx == question.correctIndex
                            val border = when {
                                selectedOption == null -> MaterialTheme.colorScheme.outlineVariant
                                isCorrect -> EmeraldAccent
                                isPicked -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                            Surface(
                                onClick = {
                                    if (selectedOption == null) {
                                        selectedOption = idx
                                        onRecordAttempt(idx == question.correctIndex)
                                    }
                                },
                                shape = MaterialTheme.shapes.small,
                                border = BorderStroke(1.3.dp, border),
                                color = when {
                                    selectedOption != null && isCorrect -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                                    selectedOption != null && isPicked && !isCorrect -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("aptitude_option_$idx")
                            ) {
                                Text(
                                    text = "${('A' + idx)}. $opt",
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }

                        if (selectedOption != null) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = if (selectedOption == question.correctIndex) {
                                            "Correct in ${elapsedSec}s!"
                                        } else {
                                            "Shortcut Formula"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selectedOption == question.correctIndex) EmeraldAccent else MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = question.shortcutExplanation,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onAskAiBreakdown(question) },
                                enabled = aiState !is AiUiState.Loading,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("aptitude_ai_explain")
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("AI Breakdown")
                            }
                            Button(
                                onClick = {
                                    currentIndex = (currentIndex + 1) % filteredQuestions.size
                                    onClearAi()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("aptitude_next_button")
                            ) {
                                Text("Next")
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                            }
                        }
                    }
                }
            }

            item {
                AiResponsePanel(title = "Step-by-Step AI Explanation", state = aiState)
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
