package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.UserPreferencesState
import com.example.model.DailyCheckInMilestone
import com.example.notifications.StreakNotificationHelper
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.EmeraldAccent
import com.example.viewmodel.ProfileSyncUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StreakMilestoneDialog(
    milestone: DailyCheckInMilestone,
    completedTasksCount: Int,
    totalTasksCount: Int,
    profileCompleted: Boolean = true,
    onOpenProfile: (() -> Unit)? = null,
    onSendNotification: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSendNotification()
        }
    }

    val pulse = rememberInfiniteTransition(label = "streak_flame_pulse")
    val flameScale by pulse.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_scale"
    )

    val day = milestone.streakDays.coerceAtLeast(1)
    val firstName = milestone.displayName.trim().substringBefore(" ").ifBlank { "Builder" }

    val headline = when {
        milestone.isNewAccount -> "Account Created! Welcome to Day 1"
        day == 1 -> "Day 1 Check-In Complete!"
        day == 2 -> "Day 2 Streak! Keep Rolling!"
        day == 3 -> "3-Day Streak Unlocked!"
        else -> "Day $day Streak on Fire!"
    }

    val encouragement = when {
        milestone.isNewAccount -> "Hey $firstName, your cloud profile is saved in Firestore. Complete today's first task to lock in Day 1!"
        day == 2 -> "Welcome back, $firstName! Showing up on Day 2 separates top candidates from casual browsers."
        day == 3 -> "Three consecutive days of prep, $firstName! Your tech clarity and confidence are compounding."
        else -> "$day consecutive days active (${milestone.totalActiveDays} total days), $firstName! Keep your interview readiness sharp."
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, AmberStreak.copy(alpha = 0.55f)),
            modifier = Modifier.testTag("streak_milestone_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .scale(flameScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    AmberStreak.copy(alpha = 0.38f),
                                    AmberStreak.copy(alpha = 0.08f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = "Day $day Streak Flame",
                        tint = AmberStreak,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = AmberStreak.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, AmberStreak.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "DAY $day STREAK • ${milestone.totalActiveDays} TOTAL DAYS",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberStreak,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Text(
                    text = headline,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = encouragement,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                // 7-Day Duolingo-style flame tracker strip
                val filledCount = ((day - 1) % 7) + 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (slot in 1..7) {
                        val reached = slot <= filledCount
                        val labelDay = if (day <= 7) slot else (day - filledCount + slot)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (reached) AmberStreak else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (reached) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Day $labelDay active",
                                        tint = Color(0xFF0F172A),
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Text(
                                        text = "$labelDay",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "D$labelDay",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (reached) AmberStreak else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Roadmap Progress",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$completedTasksCount / $totalTasksCount Tasks Done",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !StreakNotificationHelper.hasNotificationPermission(context)
                        ) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onSendNotification()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("streak_notify_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Send Day $day Push Notification")
                }

                if (!profileCompleted && onOpenProfile != null) {
                    Button(
                        onClick = onOpenProfile,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberStreak,
                            contentColor = Color(0xFF0F172A)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("streak_complete_profile_button")
                    ) {
                        Text(
                            text = "Complete Student Profile",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("streak_continue_button")
                    ) {
                        Text(
                            text = "Continue to ITCrack AI",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberStreak,
                            contentColor = Color(0xFF0F172A)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("streak_continue_button")
                    ) {
                        Text(
                            text = "Continue to ITCrack AI",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AccountProfileDialog(
    prefs: UserPreferencesState,
    syncState: ProfileSyncUiState,
    completedTasksCount: Int,
    totalTasksCount: Int,
    onOpenStreakCard: () -> Unit,
    onRetrySync: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val initial = prefs.displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "U"
    val joinedText = prefs.memberSinceMillis?.let { millis ->
        SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(millis))
    } ?: "Just joined"

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.testTag("account_profile_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = prefs.displayName.ifBlank { "ITCrack Learner" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = "Verified Account",
                                tint = EmeraldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        if (prefs.email.isNotBlank()) {
                            Text(
                                text = prefs.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "Profile ID: ${prefs.userId.take(12)}... • Joined $joinedText",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Sync status pill
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when (syncState) {
                        is ProfileSyncUiState.Synced -> EmeraldAccent.copy(alpha = 0.14f)
                        is ProfileSyncUiState.Loading -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        is ProfileSyncUiState.Error -> MaterialTheme.colorScheme.errorContainer
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = when (syncState) {
                                    is ProfileSyncUiState.Synced -> Icons.Filled.CloudDone
                                    is ProfileSyncUiState.Loading -> Icons.Filled.CloudSync
                                    is ProfileSyncUiState.Error -> Icons.Filled.ErrorOutline
                                },
                                contentDescription = null,
                                tint = when (syncState) {
                                    is ProfileSyncUiState.Synced -> EmeraldAccent
                                    is ProfileSyncUiState.Loading -> MaterialTheme.colorScheme.primary
                                    is ProfileSyncUiState.Error -> MaterialTheme.colorScheme.onErrorContainer
                                },
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when (syncState) {
                                    is ProfileSyncUiState.Synced -> "All progress synced to cloud backend"
                                    is ProfileSyncUiState.Loading -> "Syncing profile & streak..."
                                    is ProfileSyncUiState.Error -> syncState.message
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (syncState is ProfileSyncUiState.Error) {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                        if (syncState is ProfileSyncUiState.Error) {
                            TextButton(onClick = onRetrySync) {
                                Text("Retry")
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileStatBox(
                        label = "Current Streak",
                        value = "Day ${prefs.streakDays}",
                        accent = AmberStreak,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatBox(
                        label = "Active Days",
                        value = "${prefs.totalActiveDays}",
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatBox(
                        label = "Roadmap",
                        value = "$completedTasksCount/$totalTasksCount",
                        accent = EmeraldAccent,
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider()

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenStreakCard()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_day_streak_card_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = AmberStreak,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("View Day ${prefs.streakDays} Milestone & Alert")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            onDismiss()
                            onSignOut()
                        },
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Sign Out")
                    }

                    Button(onClick = onDismiss) {
                        Text("Done")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
