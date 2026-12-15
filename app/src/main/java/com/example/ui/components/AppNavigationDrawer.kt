package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Web
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.AppRoutes
import com.example.data.UserPreferencesState
import com.example.model.TechDomain
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.EmeraldAccent

fun iconForDomain(domain: TechDomain): ImageVector = when (domain) {
    TechDomain.FRONTEND -> Icons.Filled.Web
    TechDomain.BACKEND -> Icons.Filled.Dns
    TechDomain.SALESFORCE -> Icons.Filled.Hub
    TechDomain.FULLSTACK -> Icons.Filled.Layers
    TechDomain.CORE_SWE -> Icons.Filled.Terminal
    TechDomain.CLOUD_DEVOPS -> Icons.Filled.Cloud
    TechDomain.NETWORKING_CYBER -> Icons.Filled.Security
    TechDomain.DATA_AIML -> Icons.Filled.QueryStats
    TechDomain.TESTING_QA -> Icons.Filled.BugReport
}

@Composable
fun AppNavigationDrawerSheet(
    prefs: UserPreferencesState,
    currentRoute: String,
    completedTasksCount: Int,
    totalTasksCount: Int,
    onNavigateRoute: (String) -> Unit,
    onNavigateToMockSection: (Int) -> Unit,
    onNavigateToTechSection: (Int) -> Unit,
    onSelectDomain: (TechDomain) -> Unit,
    onExportPdf: () -> Unit,
    onOpenBeginnerTutor: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onOpenPrivacyHelp: () -> Unit
) {
    val avatarInitial = prefs.displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "U"

    ModalDrawerSheet(
        modifier = Modifier.width(316.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp)
        ) {
            // Gmail-style Brand + Account Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(9.dp))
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
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "ITCrack AI",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AmberStreak.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = AmberStreak,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "Day ${prefs.streakDays}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = AmberStreak
                        )
                    }
                }
            }

            // Active Student Identity Card in Drawer
            Surface(
                onClick = { onNavigateRoute(AppRoutes.PROFILE) },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .testTag("drawer_profile_header_card")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = avatarInitial,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prefs.displayName.ifBlank { "ITCrack Student" },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (prefs.course.isNotBlank()) {
                                "${prefs.course} • View / Edit Profile"
                            } else {
                                "Tap to View & Submit Profile"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Primary Hub Section (like Gmail All Inboxes / Primary)
            DrawerSectionLabel("DASHBOARD & PROFILE")
            NavigationDrawerItem(
                label = { Text("Career Dashboard") },
                icon = { Icon(Icons.Filled.Dashboard, contentDescription = null) },
                badge = {
                    Text(
                        text = "$completedTasksCount/$totalTasksCount",
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                selected = currentRoute == AppRoutes.ROADMAP,
                onClick = { onNavigateRoute(AppRoutes.ROADMAP) },
                modifier = Modifier
                    .padding(NavigationDrawerItemDefaults.ItemPadding)
                    .testTag("drawer_nav_dashboard")
            )
            NavigationDrawerItem(
                label = { Text("Student Profile (View & Edit)") },
                icon = { Icon(Icons.Filled.Person, contentDescription = null) },
                badge = {
                    Text(
                        text = if (prefs.profileCompleted) "Saved" else "Setup",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (prefs.profileCompleted) EmeraldAccent else AmberStreak,
                        fontWeight = FontWeight.Bold
                    )
                },
                selected = currentRoute == AppRoutes.PROFILE,
                onClick = { onNavigateRoute(AppRoutes.PROFILE) },
                modifier = Modifier
                    .padding(NavigationDrawerItemDefaults.ItemPadding)
                    .testTag("drawer_nav_profile")
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Interview Prep Categories (Mock Interview, Aptitude, Communication, Tech, Calendar)
            DrawerSectionLabel("INTERVIEW PREP ROUNDS")
            NavigationDrawerItem(
                label = { Text("Communication Skill & Pitch") },
                icon = { Icon(Icons.Filled.RecordVoiceOver, contentDescription = null) },
                selected = currentRoute == AppRoutes.VERBAL,
                onClick = { onNavigateRoute(AppRoutes.VERBAL) },
                modifier = Modifier
                    .padding(NavigationDrawerItemDefaults.ItemPadding)
                    .testTag("drawer_nav_verbal")
            )
            NavigationDrawerItem(
                label = { Text("Quantitative & Aptitude Arena") },
                icon = { Icon(Icons.Filled.Calculate, contentDescription = null) },
                badge = {
                    if (prefs.aptitudeSolved > 0) {
                        Text("${prefs.aptitudeCorrect}/${prefs.aptitudeSolved}", style = MaterialTheme.typography.labelSmall)
                    }
                },
                selected = currentRoute == AppRoutes.APTITUDE,
                onClick = { onNavigateRoute(AppRoutes.APTITUDE) },
                modifier = Modifier
                    .padding(NavigationDrawerItemDefaults.ItemPadding)
                    .testTag("drawer_nav_aptitude")
            )
            NavigationDrawerItem(
                label = { Text("Tech Academy & Coding") },
                icon = { Icon(Icons.Filled.Code, contentDescription = null) },
                selected = currentRoute == AppRoutes.TECH_CODE,
                onClick = { onNavigateToTechSection(0) },
                modifier = Modifier
                    .padding(NavigationDrawerItemDefaults.ItemPadding)
                    .testTag("drawer_nav_tech")
            )
            NavigationDrawerItem(
                label = { Text("AI Mock Interview Panel") },
                icon = { Icon(Icons.Filled.Mic, contentDescription = null) },
                badge = {
                    if (prefs.savedScorecards.isNotEmpty()) {
                        Text("${prefs.savedScorecards.size}", style = MaterialTheme.typography.labelSmall)
                    }
                },
                selected = currentRoute == AppRoutes.MOCK,
                onClick = { onNavigateToMockSection(0) },
                modifier = Modifier
                    .padding(NavigationDrawerItemDefaults.ItemPadding)
                    .testTag("drawer_nav_mock")
            )
            NavigationDrawerItem(
                label = { Text("Peer Calendar & Contacts") },
                icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) },
                badge = {
                    if (prefs.peerSessions.isNotEmpty()) {
                        Text("${prefs.peerSessions.size}", style = MaterialTheme.typography.labelSmall)
                    }
                },
                selected = false,
                onClick = { onNavigateToMockSection(1) },
                modifier = Modifier
                    .padding(NavigationDrawerItemDefaults.ItemPadding)
                    .testTag("drawer_nav_calendar")
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Courses / Career Goals (like Gmail Labels)
            DrawerSectionLabel("CHOOSE YOUR COURSE TRACK")
            TechDomain.entries.forEach { domain ->
                val isSelected = prefs.selectedDomain == domain
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = domain.title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = iconForDomain(domain),
                            contentDescription = null
                        )
                    },
                    badge = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Active course",
                                tint = EmeraldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else null,
                    selected = isSelected,
                    onClick = { onSelectDomain(domain) },
                    modifier = Modifier
                        .padding(NavigationDrawerItemDefaults.ItemPadding)
                        .testTag("drawer_course_${domain.id}")
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Tools, Settings & Help (Gmail bottom section)
            DrawerSectionLabel("TOOLS, SETTINGS & HELP")
            NavigationDrawerItem(
                label = { Text("Export Readiness Report (PDF)") },
                icon = { Icon(Icons.Filled.PictureAsPdf, contentDescription = null) },
                selected = false,
                onClick = onExportPdf,
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
            NavigationDrawerItem(
                label = { Text("Explain Like Beginner AI") },
                icon = { Icon(Icons.Filled.Psychology, contentDescription = null) },
                selected = false,
                onClick = onOpenBeginnerTutor,
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
            NavigationDrawerItem(
                label = { Text(if (prefs.isDarkTheme) "Dark Theme On" else "Light Theme On") },
                icon = {
                    Icon(
                        imageVector = if (prefs.isDarkTheme) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                        contentDescription = null
                    )
                },
                badge = {
                    Switch(
                        checked = prefs.isDarkTheme,
                        onCheckedChange = { onToggleTheme() }
                    )
                },
                selected = false,
                onClick = onToggleTheme,
                modifier = Modifier
                    .padding(NavigationDrawerItemDefaults.ItemPadding)
                    .testTag("drawer_theme_toggle")
            )
            NavigationDrawerItem(
                label = { Text("AI Engine & Settings") },
                icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                selected = false,
                onClick = onOpenAiSettings,
                modifier = Modifier
                    .padding(NavigationDrawerItemDefaults.ItemPadding)
                    .testTag("drawer_ai_settings")
            )
            NavigationDrawerItem(
                label = { Text("Help, Privacy & Security") },
                icon = { Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null) },
                selected = false,
                onClick = onOpenPrivacyHelp,
                modifier = Modifier
                    .padding(NavigationDrawerItemDefaults.ItemPadding)
                    .testTag("drawer_help_privacy")
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DrawerSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
    )
}
