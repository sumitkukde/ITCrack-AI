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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserPreferencesState
import com.example.model.CompanyTrack
import com.example.model.RoadmapTask
import com.example.model.RoadmapTimeline
import com.example.model.TechDomain
import com.example.ui.components.iconForDomain
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.EmeraldAccent

@Composable
fun DashboardScreen(
    prefs: UserPreferencesState,
    roadmapTasks: List<RoadmapTask>,
    onSelectDomain: (TechDomain) -> Unit,
    onSelectTimeline: (RoadmapTimeline) -> Unit,
    onSelectCompany: (CompanyTrack) -> Unit,
    onToggleTask: (String) -> Unit,
    onNavigateToRound: (Int) -> Unit,
    onExportPdf: () -> Unit,
    onOpenStreakPopup: () -> Unit,
    onOpenAccountProfile: () -> Unit
) {
    val completedCount = roadmapTasks.count { it.id in prefs.completedTaskIds }
    val progress = if (roadmapTasks.isEmpty()) 0f else completedCount.toFloat() / roadmapTasks.size
    val firstName = prefs.displayName.trim().substringBefore(" ").ifBlank { "Candidate" }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Career Launchpad Hero Banner Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(206.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_banner),
                            contentDescription = stringResource(R.string.cd_hero_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0xB8070C18),
                                            Color(0xEE080F22)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = onOpenAccountProfile,
                                    shape = RoundedCornerShape(20.dp),
                                    color = Color(0xFF22D3EE).copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, Color(0xFF22D3EE).copy(alpha = 0.5f)),
                                    modifier = Modifier.testTag("hero_account_pill")
                                ) {
                                    Text(
                                        text = "Goal: ${prefs.selectedDomain.title}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFA5F3FC),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    onClick = onOpenStreakPopup,
                                    shape = RoundedCornerShape(20.dp),
                                    color = AmberStreak.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, AmberStreak.copy(alpha = 0.45f)),
                                    modifier = Modifier.testTag("hero_streak_pill")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocalFireDepartment,
                                            contentDescription = "Day ${prefs.streakDays} Streak",
                                            tint = AmberStreak,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "Day ${prefs.streakDays} Streak",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = AmberStreak
                                        )
                                    }
                                }
                            }

                            Column {
                                Text(
                                    text = "Welcome back, $firstName",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                val subtitle = if (prefs.careerGoal.isNotBlank()) {
                                    "${prefs.careerGoal} • ${prefs.timeline.label}"
                                } else {
                                    "${prefs.timeline.label} • ${prefs.companyTrack.label}"
                                }
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFCBD5E1),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = Color(0xFF22D3EE),
                                        trackColor = Color.White.copy(alpha = 0.18f),
                                        strokeCap = StrokeCap.Round
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = "$completedCount/${roadmapTasks.size} Done",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFA5F3FC)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Student Profile Banner Strip
            item {
                Card(
                    onClick = onOpenAccountProfile,
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = if (prefs.profileCompleted) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            AmberStreak.copy(alpha = 0.12f)
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (prefs.profileCompleted) {
                            MaterialTheme.colorScheme.outlineVariant
                        } else {
                            AmberStreak.copy(alpha = 0.55f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_profile_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (prefs.profileCompleted) {
                                    Icons.Filled.VerifiedUser
                                } else {
                                    Icons.Filled.Person
                                },
                                contentDescription = null,
                                tint = if (prefs.profileCompleted) EmeraldAccent else AmberStreak,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (prefs.profileCompleted) {
                                        "${prefs.displayName.ifBlank { firstName }} • ${prefs.course}"
                                    } else {
                                        "Complete Your Student Profile"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (prefs.profileCompleted) {
                                        listOfNotNull(
                                            prefs.collegeName.takeIf { it.isNotBlank() },
                                            prefs.location.takeIf { it.isNotBlank() }
                                        ).joinToString(" • ").ifBlank { "View, edit or manage security settings" }
                                    } else {
                                        "Add Age, Course, College, Private Phone & Location"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Profile Page",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // 3. What Do You Want to Become? (Choose Course / Career Role)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "What Do You Want to Become?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Pick your target developer course to tailor quizzes, coding, and AI mock rounds",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(TechDomain.entries, key = { it.id }) { domain ->
                            val isSelected = prefs.selectedDomain == domain
                            CareerCourseCard(
                                domain = domain,
                                isSelected = isSelected,
                                onClick = { onSelectDomain(domain) }
                            )
                        }
                    }
                }
            }

            // 4. Interview Practice Studio (2-Column Bento Cards)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Interview Prep Workspace",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StudioActionCard(
                            title = "Communication Skill",
                            subtitle = "Pitch timer & AI verbal review",
                            tag = "Round 1",
                            icon = Icons.Filled.RecordVoiceOver,
                            accent = MaterialTheme.colorScheme.primary,
                            onClick = { onNavigateToRound(1) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_round_1")
                        )
                        StudioActionCard(
                            title = "Aptitude Arena",
                            subtitle = if (prefs.aptitudeSolved == 0) "Timed Quant & Logic" else "${prefs.aptitudeCorrect}/${prefs.aptitudeSolved} solved",
                            tag = "Round 2",
                            icon = Icons.Filled.Calculate,
                            accent = MaterialTheme.colorScheme.secondary,
                            onClick = { onNavigateToRound(2) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_round_2")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StudioActionCard(
                            title = "Tech Academy",
                            subtitle = "${prefs.masteredCardIds.size} flashcards mastered",
                            tag = "Round 3",
                            icon = Icons.Filled.School,
                            accent = EmeraldAccent,
                            onClick = { onNavigateToRound(3) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_round_3")
                        )
                        StudioActionCard(
                            title = "Coding Sandbox",
                            subtitle = "DSA, SQL & ${prefs.selectedDomain.shortTitle}",
                            tag = "Round 4",
                            icon = Icons.Filled.Code,
                            accent = AmberStreak,
                            onClick = { onNavigateToRound(4) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_round_4")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StudioActionCard(
                            title = "AI Mock Interview",
                            subtitle = if (prefs.savedScorecards.isEmpty()) "Resume + Panel AI" else "${prefs.savedScorecards.size} scorecards saved",
                            tag = "Round 5",
                            icon = Icons.Filled.Mic,
                            accent = MaterialTheme.colorScheme.primary,
                            onClick = { onNavigateToRound(5) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_round_5")
                        )
                        StudioActionCard(
                            title = "Peer Calendar",
                            subtitle = "${prefs.peerSessions.size} sessions scheduled",
                            tag = "Schedule",
                            icon = Icons.Filled.CalendarMonth,
                            accent = MaterialTheme.colorScheme.secondary,
                            onClick = { onNavigateToRound(6) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_round_6")
                        )
                    }
                }
            }

            // 5. Export PDF Summary Banner
            item {
                Card(
                    onClick = onExportPdf,
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_export_pdf_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PictureAsPdf,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Download Readiness Report (PDF)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Exports scorecards, completed rounds, streak & peer stats",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Export PDF",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // 6. Timeline & Company Track Selectors
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Study Timeline & Company Target",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(RoadmapTimeline.entries, key = { it.id }) { tl ->
                                FilterChip(
                                    selected = prefs.timeline == tl,
                                    onClick = { onSelectTimeline(tl) },
                                    label = { Text(tl.label) },
                                    modifier = Modifier.testTag("timeline_${tl.id}")
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CompanyTrack.entries, key = { it.id }) { track ->
                                FilterChip(
                                    selected = prefs.companyTrack == track,
                                    onClick = { onSelectCompany(track) },
                                    label = { Text(track.label) },
                                    modifier = Modifier.testTag("company_${track.id}")
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Target firms: ${prefs.companyTrack.focusNote}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 7. Interactive Study Roadmap Checklist
            item {
                Text(
                    text = "Custom Study Checklist (${prefs.selectedDomain.title})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(roadmapTasks, key = { it.id }) { task ->
                val isDone = task.id in prefs.completedTaskIds
                Card(
                    onClick = { onToggleTask(task.id) },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDone) {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isDone) EmeraldAccent.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("roadmap_task_${task.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = if (isDone) "Completed" else "Incomplete",
                            tint = if (isDone) EmeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${task.dayLabel} • ${task.roundTag}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleSmall,
                                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = task.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun CareerCourseCard(
    domain: TechDomain,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .width(184.dp)
            .testTag("dash_domain_${domain.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconForDomain(domain),
                        contentDescription = null,
                        tint = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Active course",
                        tint = EmeraldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = domain.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Text(
                text = domain.keySkills.take(2).joinToString(" • "),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
private fun StudioActionCard(
    title: String,
    subtitle: String,
    tag: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = tag,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
