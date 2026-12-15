package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.PeerBoardRepository
import com.example.model.PeerPromptCategory
import com.example.model.PeerSession
import com.example.model.PeerSessionFormat
import com.example.model.TechDomain
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.EmeraldAccent

@Composable
fun PeerChallengeBoardSection(
    domain: TechDomain,
    peerSessions: List<PeerSession>,
    practicedPromptIds: Set<String>,
    peerDurationSec: Int,
    peerRemainingSec: Int,
    isPeerTimerRunning: Boolean,
    peerTurnPhase: String,
    onScheduleSession: (String, PeerSessionFormat, String, String) -> Unit,
    onToggleSessionCompleted: (String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onTogglePromptPracticed: (String) -> Unit,
    onSetPeerTimer: (Int, String) -> Unit,
    onTogglePeerTimer: () -> Unit,
    onResetPeerTimer: () -> Unit,
    onSwapPeerPhase: () -> Unit
) {
    val allPrompts = remember(domain) { PeerBoardRepository.getPromptsForDomain(domain) }
    var promptCategory by remember { mutableStateOf(PeerPromptCategory.ALL) }
    val filteredPrompts = remember(allPrompts, promptCategory) {
        if (promptCategory == PeerPromptCategory.ALL) {
            allPrompts
        } else {
            allPrompts.filter { it.category == promptCategory }
        }
    }
    var promptIdx by remember(domain, promptCategory) { mutableIntStateOf(0) }
    val activePrompt = filteredPrompts[promptIdx % filteredPrompts.size]

    val rubricChecked = remember(activePrompt.id) { mutableStateListOf(false, false, false, false) }

    var partnerName by remember { mutableStateOf("") }
    var selectedFormat by remember { mutableStateOf(PeerSessionFormat.ONE_ON_ONE) }
    val timeSlots = listOf("Today 7:00 PM", "Tomorrow 10:00 AM", "Sat 11:00 AM", "Sun 5:00 PM")
    var selectedSlot by remember { mutableStateOf(timeSlots.first()) }
    var selectedRole by remember { mutableStateOf("Swap (Both Roles)") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Coordinated Peer Turn Timer + Randomized Challenge Board
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Coordinated Peer Timer", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Phase: $peerTurnPhase",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    OutlinedButton(
                        onClick = onSwapPeerPhase,
                        modifier = Modifier.testTag("peer_swap_phase")
                    ) {
                        Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Swap Turn")
                    }
                }

                val mins = peerRemainingSec / 60
                val secs = peerRemainingSec % 60
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = String.format("%02d:%02d", mins, secs),
                        style = MaterialTheme.typography.displaySmall,
                        color = if (peerRemainingSec <= 15) AmberStreak else MaterialTheme.colorScheme.primary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(120 to "2m", 180 to "3m", 300 to "5m").forEach { (sec, label) ->
                            FilterChip(
                                selected = peerDurationSec == sec,
                                onClick = { onSetPeerTimer(sec, "Candidate Speaking") },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = {
                        if (peerDurationSec == 0) 0f else peerRemainingSec.toFloat() / peerDurationSec
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    strokeCap = StrokeCap.Round
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onTogglePeerTimer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("peer_timer_toggle")
                    ) {
                        Icon(if (isPeerTimerRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isPeerTimerRunning) "Pause" else "Start Turn")
                    }
                    OutlinedButton(
                        onClick = onResetPeerTimer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("peer_timer_reset")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Reset")
                    }
                }
            }
        }

        // 2. Randomized Peer Challenge Deck + Rubric
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Peer Challenge Prompt Deck", style = MaterialTheme.typography.titleMedium)
                    FilledTonalButton(
                        onClick = {
                            val next = if (filteredPrompts.size <= 1) 0 else {
                                ((promptIdx + (1 until filteredPrompts.size).random()) % filteredPrompts.size)
                            }
                            promptIdx = next
                            onSetPeerTimer(filteredPrompts[next].suggestedSeconds, "Candidate Speaking")
                        },
                        modifier = Modifier.testTag("shuffle_peer_prompt")
                    ) {
                        Icon(Icons.Filled.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Randomize")
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PeerPromptCategory.entries, key = { it.name }) { cat ->
                        FilterChip(
                            selected = promptCategory == cat,
                            onClick = { promptCategory = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${activePrompt.category.label} • Target ${activePrompt.suggestedSeconds / 60}m ${activePrompt.suggestedSeconds % 60}s",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(text = activePrompt.title, style = MaterialTheme.typography.titleMedium)
                        Text(text = activePrompt.promptText, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "Peer Follow-Up Cue: ${activePrompt.peerFollowUp}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text("Peer Feedback Rubric", style = MaterialTheme.typography.titleSmall)
                PeerBoardRepository.peerRubricChecklist.forEachIndexed { idx, criterion ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = rubricChecked[idx],
                            onCheckedChange = { rubricChecked[idx] = it }
                        )
                        Text(text = criterion, style = MaterialTheme.typography.bodySmall)
                    }
                }

                val isPracticed = activePrompt.id in practicedPromptIds
                OutlinedButton(
                    onClick = { onTogglePromptPracticed(activePrompt.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mark_peer_prompt_practiced")
                ) {
                    Icon(
                        imageVector = if (isPracticed) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (isPracticed) EmeraldAccent else MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (isPracticed) "Practiced (${practicedPromptIds.size} total)" else "Mark Prompt Practiced")
                }
            }
        }

        // 3. Peer Mock Interview Scheduler
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Peer Mock Interview Scheduler", style = MaterialTheme.typography.titleMedium)
                }

                OutlinedTextField(
                    value = partnerName,
                    onValueChange = { partnerName = it },
                    label = { Text("Peer / Study Partner Name or Handle") },
                    placeholder = { Text("e.g., Alex (Alumni) or Campus Peer Group") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("peer_partner_input")
                )

                Text("Session Format", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PeerSessionFormat.entries, key = { it.name }) { fmt ->
                        FilterChip(
                            selected = selectedFormat == fmt,
                            onClick = { selectedFormat = fmt },
                            label = { Text(fmt.label) }
                        )
                    }
                }

                Text("Coordinate Slot & Role", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(timeSlots, key = { it }) { slot ->
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = { selectedSlot = slot },
                            label = { Text(slot) }
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Swap (Both Roles)", "Candidate", "Interviewer"), key = { it }) { role ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = { selectedRole = role },
                            label = { Text(role) }
                        )
                    }
                }

                Button(
                    onClick = {
                        onScheduleSession(partnerName, selectedFormat, selectedSlot, selectedRole)
                        partnerName = ""
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("schedule_peer_session_button")
                ) {
                    Icon(Icons.Filled.Groups, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Schedule ${domain.shortTitle} Peer Session")
                }

                if (peerSessions.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text("Scheduled Sessions (${peerSessions.size})", style = MaterialTheme.typography.titleSmall)
                    peerSessions.forEach { session ->
                        Card(
                            shape = MaterialTheme.shapes.small,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { onToggleSessionCompleted(session.id) }) {
                                    Icon(
                                        imageVector = if (session.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                        contentDescription = "Toggle session completed",
                                        tint = if (session.isCompleted) EmeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${session.slotLabel} • ${session.partnerName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        textDecoration = if (session.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Text(
                                        text = "${session.formatLabel} • ${session.roleLabel} • ${session.domainTitle}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteSession(session.id) }) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Remove session",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
